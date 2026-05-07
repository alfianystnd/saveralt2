package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.PeriodicExporter;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.RecordedDataTypes;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class IntentApiReceiver extends BroadcastReceiver {
    public static final String COMMAND_ACTIVITY_SYNC = "id.icapps.savera.command.ACTIVITY_SYNC";
    public static final String COMMAND_DEBUG_END_CALL = "id.icapps.savera.command.DEBUG_END_CALL";
    public static final String COMMAND_DEBUG_INCOMING_CALL = "id.icapps.savera.command.DEBUG_INCOMING_CALL";
    public static final String COMMAND_DEBUG_SEND_NOTIFICATION = "id.icapps.savera.command.DEBUG_SEND_NOTIFICATION";
    public static final String COMMAND_DEBUG_SET_DEVICE_ADDRESS = "id.icapps.savera.command.DEBUG_SET_DEVICE_ADDRESS";
    public static final String COMMAND_DEBUG_TEST_NEW_FUNCTION = "id.icapps.savera.command.DEBUG_TEST_NEW_FUNCTION";
    public static final String COMMAND_TRIGGER_EXPORT = "id.icapps.savera.command.TRIGGER_EXPORT";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) IntentApiReceiver.class);
    private static final String MAC_ADDR_PATTERN = "^([0-9A-F]{2}:){5}[0-9A-F]{2}$";
    private static final String msgDebugNotAllowed = "Intent API Allow Debug Commands not allowed";

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        char c;
        int dataTypes;
        if (intent.getAction() == null) {
            LOG.warn("Action is null");
            return;
        }
        Prefs prefs = GBApplication.getPrefs();
        String action = intent.getAction();
        switch (action.hashCode()) {
            case -1979242044:
                if (action.equals(COMMAND_DEBUG_END_CALL)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1845290479:
                if (action.equals(COMMAND_TRIGGER_EXPORT)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -626438112:
                if (action.equals(COMMAND_DEBUG_SEND_NOTIFICATION)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 317311082:
                if (action.equals(COMMAND_DEBUG_SET_DEVICE_ADDRESS)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 374043957:
                if (action.equals(COMMAND_ACTIVITY_SYNC)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 946129333:
                if (action.equals(COMMAND_DEBUG_INCOMING_CALL)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 1643381282:
                if (action.equals(COMMAND_DEBUG_TEST_NEW_FUNCTION)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                if (!prefs.getBoolean("intent_api_allow_activity_sync", false)) {
                    LOG.warn("Intent API activity sync trigger not allowed");
                    return;
                }
                String dataTypesHex = intent.getStringExtra("dataTypesHex");
                if (dataTypesHex != null) {
                    Matcher matcher = Pattern.compile("^0[xX]([0-9a-fA-F]+)$").matcher(dataTypesHex);
                    if (!matcher.find()) {
                        LOG.warn("Failed to parse dataTypesHex '{}' as hex", dataTypesHex);
                        return;
                    }
                    dataTypes = Integer.parseInt(matcher.group(1), 16);
                } else {
                    dataTypes = RecordedDataTypes.TYPE_SYNC;
                }
                LOG.info("Triggering activity sync for data types {}", String.format("0x%08x", Integer.valueOf(dataTypes)));
                GBApplication.deviceService().onFetchRecordedData(dataTypes);
                return;
            case 1:
                if (!prefs.getBoolean("intent_api_allow_trigger_export", false)) {
                    LOG.warn("Intent API export trigger not allowed");
                    return;
                }
                LOG.info("Triggering export");
                Intent exportIntent = new Intent(context, (Class<?>) PeriodicExporter.class);
                context.sendBroadcast(exportIntent);
                return;
            case 2:
                if (!prefs.getBoolean("intent_api_allow_debug_commands", false)) {
                    LOG.warn(msgDebugNotAllowed);
                    return;
                }
                LOG.info("Triggering Debug Send notification message");
                NotificationSpec notificationSpec = new NotificationSpec();
                notificationSpec.sender = intent.getStringExtra("sender");
                if (notificationSpec.sender == null) {
                    notificationSpec.sender = "DEBUG Sender";
                }
                notificationSpec.phoneNumber = intent.getStringExtra("phoneNumber");
                if (notificationSpec.phoneNumber == null) {
                    notificationSpec.phoneNumber = "DEBUG PhoneNumber";
                }
                notificationSpec.subject = intent.getStringExtra("subject");
                if (notificationSpec.subject == null) {
                    notificationSpec.subject = "DEBUG Subject";
                }
                notificationSpec.body = intent.getStringExtra("body");
                if (notificationSpec.body == null) {
                    notificationSpec.body = "DEBUG Body";
                }
                notificationSpec.type = NotificationType.GENERIC_SMS;
                if (intent.getStringExtra("type") != null) {
                    try {
                        notificationSpec.type = NotificationType.valueOf(intent.getStringExtra("type"));
                    } catch (IllegalArgumentException e) {
                    }
                }
                if (notificationSpec.type != NotificationType.GENERIC_SMS) {
                    notificationSpec.sourceAppId = BuildConfig.APPLICATION_ID;
                }
                notificationSpec.sourceName = context.getApplicationInfo().loadLabel(context.getPackageManager()).toString();
                notificationSpec.pebbleColor = notificationSpec.type.color;
                notificationSpec.attachedActions = new ArrayList<>();
                if (notificationSpec.type == NotificationType.GENERIC_SMS) {
                    NotificationSpec.Action replyAction = new NotificationSpec.Action();
                    replyAction.title = "Reply";
                    replyAction.type = 2;
                    notificationSpec.attachedActions.add(replyAction);
                }
                GBApplication.deviceService().onNotification(notificationSpec);
                return;
            case 3:
                if (!prefs.getBoolean("intent_api_allow_debug_commands", false)) {
                    LOG.warn(msgDebugNotAllowed);
                    return;
                }
                LOG.info("Triggering Debug Incoming Call");
                CallSpec callSpec = new CallSpec();
                callSpec.command = 2;
                callSpec.number = intent.getStringExtra("caller");
                if (callSpec.number == null) {
                    callSpec.number = "DEBUG_INCOMING_CALL";
                }
                GBApplication.deviceService().onSetCallState(callSpec);
                return;
            case 4:
                if (!prefs.getBoolean("intent_api_allow_debug_commands", false)) {
                    LOG.warn(msgDebugNotAllowed);
                    return;
                }
                LOG.info("Triggering Debug End Call");
                CallSpec callSpecEnd = new CallSpec();
                callSpecEnd.command = 6;
                GBApplication.deviceService().onSetCallState(callSpecEnd);
                return;
            case 5:
                if (!prefs.getBoolean("intent_api_allow_debug_commands", false)) {
                    LOG.warn(msgDebugNotAllowed);
                    return;
                } else {
                    setDeviceAddress(intent);
                    return;
                }
            case 6:
                if (!prefs.getBoolean("intent_api_allow_debug_commands", false)) {
                    LOG.warn(msgDebugNotAllowed);
                    return;
                } else {
                    LOG.info("Triggering Debug Test New Function");
                    GBApplication.deviceService().onTestNewFunction();
                    return;
                }
            default:
                return;
        }
    }

    public IntentFilter buildFilter() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(COMMAND_ACTIVITY_SYNC);
        intentFilter.addAction(COMMAND_TRIGGER_EXPORT);
        intentFilter.addAction(COMMAND_DEBUG_SEND_NOTIFICATION);
        intentFilter.addAction(COMMAND_DEBUG_INCOMING_CALL);
        intentFilter.addAction(COMMAND_DEBUG_END_CALL);
        intentFilter.addAction(COMMAND_DEBUG_SET_DEVICE_ADDRESS);
        intentFilter.addAction(COMMAND_DEBUG_TEST_NEW_FUNCTION);
        return intentFilter;
    }

    private void setDeviceAddress(Intent intent) {
        String oldAddress = intent.getStringExtra("oldAddress");
        if (!validAddress(oldAddress)) {
            return;
        }
        String newAddress = intent.getStringExtra("newAddress");
        if (!validAddress(newAddress)) {
            return;
        }
        if (oldAddress.equals(newAddress)) {
            LOG.warn("Old and new addresses are the same");
            return;
        }
        GBDevice oldDevice = GBApplication.app().getDeviceManager().getDeviceByAddress(oldAddress);
        if (oldDevice == null) {
            LOG.warn("Old device with address {} not found", oldAddress);
            return;
        }
        GBDevice newDevice = GBApplication.app().getDeviceManager().getDeviceByAddress(newAddress);
        if (newDevice != null) {
            LOG.warn("New device address {} already exists", newAddress);
            return;
        }
        LOG.info("Updating device address from {} to {}", oldAddress, newAddress);
        SharedPreferences settingsOld = GBApplication.getDeviceSpecificSharedPrefs(oldAddress);
        SharedPreferences settingsNew = GBApplication.getDeviceSpecificSharedPrefs(newAddress);
        SharedPreferences.Editor editorNew = settingsNew.edit().clear();
        Map<String, ?> allSettings = settingsOld.getAll();
        LOG.debug("Copying {} preferences to new device", Integer.valueOf(allSettings.size()));
        for (Map.Entry<String, ?> e : allSettings.entrySet()) {
            if (e.getValue().getClass().equals(Boolean.class)) {
                editorNew.putBoolean(e.getKey(), ((Boolean) e.getValue()).booleanValue());
            } else if (e.getValue().getClass().equals(Float.class)) {
                editorNew.putFloat(e.getKey(), ((Float) e.getValue()).floatValue());
            } else if (e.getValue().getClass().equals(Integer.class)) {
                editorNew.putInt(e.getKey(), ((Integer) e.getValue()).intValue());
            } else if (e.getValue().getClass().equals(Long.class)) {
                editorNew.putLong(e.getKey(), ((Long) e.getValue()).longValue());
            } else if (e.getValue().getClass().equals(String.class)) {
                editorNew.putString(e.getKey(), (String) e.getValue());
            } else if (e.getValue().getClass().equals(HashSet.class)) {
                editorNew.putStringSet(e.getKey(), (HashSet) e.getValue());
            } else {
                LOG.error("Unexpected preference type {}", e.getValue().getClass());
                return;
            }
        }
        if (!editorNew.commit()) {
            LOG.error("Failed to persist preferences for new address");
            return;
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                DBHelper.updateDeviceMacAddress(session, oldAddress, newAddress);
                if (dbHandler != null) {
                    dbHandler.close();
                }
                LOG.info("Quitting GB after device address update");
                GBApplication.quit();
            } finally {
            }
        } catch (Exception e2) {
            LOG.error("Failed to update device address", (Throwable) e2);
        }
    }

    private boolean validAddress(String address) {
        if (address == null) {
            return false;
        }
        if (!address.matches(MAC_ADDR_PATTERN)) {
            LOG.warn("Device address '{}' does not match '{}'", address, MAC_ADDR_PATTERN);
            return false;
        }
        return true;
    }
}
