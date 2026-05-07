package id.icapps.savera.service.devices.qhybrid;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.qhybrid.NotificationConfiguration;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.externalevents.NotificationListener;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapter;
import id.icapps.savera.service.devices.qhybrid.adapter.WatchAdapterFactory;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.DownloadFileRequest;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.BooleanUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class QHybridSupport extends QHybridBaseSupport {
    public static final String ITEM_ACTIVITY_POINT = "ACTIVITY_POINT";
    public static final String ITEM_EXTENDED_VIBRATION_SUPPORT = "EXTENDED_VIBRATION";
    public static final String ITEM_HAS_ACTIVITY_HAND = "HAS_ACTIVITY_HAND";
    public static final String ITEM_HEART_RATE_MEASUREMENT_MODE = "HEART_RATE_MEASUREMENT_MODE";
    public static final String ITEM_LAST_HEARTBEAT = "LAST_HEARTBEAT";
    public static final String ITEM_STEP_COUNT = "STEP_COUNT";
    public static final String ITEM_STEP_GOAL = "STEP_GOAL";
    public static final String ITEM_TIMEZONE_OFFSET = "TIMEZONE_OFFSET_COUNT";
    public static final String ITEM_USE_ACTIVITY_HAND = "USE_ACTIVITY_HAND";
    public static final String ITEM_VIBRATION_STRENGTH = "VIBRATION_STRENGTH";
    public static final String QHYBRID_ACTION_DOWNLOADED_FILE = "id.icapps.savera.Q_DOWNLOADED_FILE";
    private static final String QHYBRID_ACTION_SET_ACTIVITY_HAND = "id.icapps.savera.Q_SET_ACTIVITY_HAND";
    public static final String QHYBRID_ACTION_UPLOADED_FILE = "id.icapps.savera.Q_UPLOADED_FILE";
    public static final String QHYBRID_COMMAND_CONTROL = "qhybrid_command_control";
    public static final String QHYBRID_COMMAND_DOWNLOAD_FILE = "id.icapps.savera.Q_DOWNLOAD_FILE";
    public static final String QHYBRID_COMMAND_MOVE = "qhybrid_command_move";
    public static final String QHYBRID_COMMAND_NOTIFICATION = "qhybrid_command_notification";
    public static final String QHYBRID_COMMAND_NOTIFICATION_CONFIG_CHANGED = "id.icapps.savera.Q_NOTIFICATION_CONFIG_CHANGED";
    public static final String QHYBRID_COMMAND_OVERWRITE_BUTTONS = "id.icapps.savera.Q_OVERWRITE_BUTTONS";
    public static final String QHYBRID_COMMAND_PUSH_CONFIG = "id.icapps.savera.Q_PUSH_CONFIG";
    public static final String QHYBRID_COMMAND_SAVE_CALIBRATION = "qhybrid_command_save_calibration";
    public static final String QHYBRID_COMMAND_SEND_MENU_ITEMS = "id.icapps.savera.Q_SEND_MENU_ITEMS";
    public static final String QHYBRID_COMMAND_SET = "qhybrid_command_set";
    public static final String QHYBRID_COMMAND_SET_BACKGROUND_IMAGE = "id.icapps.savera.Q_SET_BACKGROUND_IMAGE";
    public static final String QHYBRID_COMMAND_SET_MENU_MESSAGE = "id.icapps.savera.Q_SET_MENU_MESSAGE";
    public static final String QHYBRID_COMMAND_SET_MENU_STRUCTURE = "id.icapps.savera.Q_SET_MENU_STRUCTURE";
    public static final String QHYBRID_COMMAND_SET_WIDGET_CONTENT = "id.icapps.savera.Q_SET_WIDGET_CONTENT";
    public static final String QHYBRID_COMMAND_SWITCH_WATCHFACE = "id.icapps.savera.Q_SWITCH_WATCHFACE";
    public static final String QHYBRID_COMMAND_UNCONTROL = "qhybrid_command_uncontrol";
    public static final String QHYBRID_COMMAND_UNINSTALL_APP = "id.icapps.savera.Q_UNINSTALL_APP";
    public static final String QHYBRID_COMMAND_UPDATE = "qhybrid_command_update";
    public static final String QHYBRID_COMMAND_UPDATE_SETTINGS = "id.icapps.savera.Q_UPDATE_SETTINGS";
    public static final String QHYBRID_COMMAND_UPDATE_TIMEZONE = "qhybrid_command_update_timezone";
    public static final String QHYBRID_COMMAND_UPDATE_WIDGETS = "id.icapps.savera.Q_UPDATE_WIDGETS";
    public static final String QHYBRID_COMMAND_UPLOAD_FILE = "id.icapps.savera.Q_UPLOAD_FILE";
    public static final String QHYBRID_COMMAND_VIBRATE = "qhybrid_command_vibrate";
    public static final String QHYBRID_EVENT_BUTTON_PRESS = "id.icapps.savera.Q_BUTTON_PRESSED";
    public static final String QHYBRID_EVENT_COMMUTE_MENU = "id.icapps.savera.Q_COMMUTE_MENU";
    public static final String QHYBRID_EVENT_FILE_UPLOADED = "id.icapps.savera.Q_FILE_UPLOADED";
    public static final String QHYBRID_EVENT_MULTI_BUTTON_PRESS = "id.icapps.savera.Q_MULTI_BUTTON_PRESSED";
    public static final String QHYBRID_EVENT_SETTINGS_UPDATED = "id.icapps.savera.Q_SETTINGS_UPDATED";
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) QHybridSupport.class);
    private final BroadcastReceiver commandReceiver;
    private final BroadcastReceiver globalCommandReceiver;
    private final PackageConfigHelper helper;
    public volatile boolean searchDevice;
    private long timeOffset;
    private boolean useActivityHand;
    private WatchAdapter watchAdapter;

    @Override // id.icapps.savera.service.devices.qhybrid.QHybridBaseSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public /* bridge */ /* synthetic */ boolean getImplicitCallbackModify() {
        return super.getImplicitCallbackModify();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.QHybridBaseSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public /* bridge */ /* synthetic */ boolean getSendWriteRequestResponse() {
        return super.getSendWriteRequestResponse();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.QHybridBaseSupport, id.icapps.savera.service.DeviceSupport
    public /* bridge */ /* synthetic */ boolean useAutoConnect() {
        return super.useAutoConnect();
    }

    public QHybridSupport() {
        super(logger);
        this.searchDevice = false;
        addSupportedService(UUID.fromString("108b5094-4c03-e51c-555e-105d1a1155f0"));
        addSupportedService(UUID.fromString("3dda0001-957f-7d4a-34a6-74696673696d"));
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_HEART_RATE);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        IntentFilter commandFilter = new IntentFilter(QHYBRID_COMMAND_CONTROL);
        commandFilter.addAction(QHYBRID_COMMAND_UNCONTROL);
        commandFilter.addAction(QHYBRID_COMMAND_SET);
        commandFilter.addAction(QHYBRID_COMMAND_MOVE);
        commandFilter.addAction(QHYBRID_COMMAND_SAVE_CALIBRATION);
        commandFilter.addAction(QHYBRID_COMMAND_VIBRATE);
        commandFilter.addAction(QHYBRID_COMMAND_UPDATE);
        commandFilter.addAction(QHYBRID_COMMAND_UPDATE_TIMEZONE);
        commandFilter.addAction(QHYBRID_COMMAND_NOTIFICATION);
        commandFilter.addAction(QHYBRID_COMMAND_UPDATE_SETTINGS);
        commandFilter.addAction(QHYBRID_COMMAND_OVERWRITE_BUTTONS);
        commandFilter.addAction(QHYBRID_COMMAND_NOTIFICATION_CONFIG_CHANGED);
        commandFilter.addAction(QHYBRID_COMMAND_UPDATE_WIDGETS);
        commandFilter.addAction(QHYBRID_COMMAND_SEND_MENU_ITEMS);
        commandFilter.addAction(QHYBRID_COMMAND_SET_BACKGROUND_IMAGE);
        commandFilter.addAction(QHYBRID_COMMAND_UNINSTALL_APP);
        commandFilter.addAction(QHYBRID_COMMAND_UPLOAD_FILE);
        commandFilter.addAction(QHYBRID_COMMAND_DOWNLOAD_FILE);
        this.commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.qhybrid.QHybridSupport.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Code restructure failed: missing block: B:31:0x017f, code lost:
            
                if (r4.equals(id.icapps.savera.service.devices.qhybrid.QHybridSupport.ITEM_USE_ACTIVITY_HAND) != false) goto L86;
             */
            @Override // android.content.BroadcastReceiver
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void onReceive(android.content.Context r17, android.content.Intent r18) {
                /*
                    Method dump skipped, instructions count: 952
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.qhybrid.QHybridSupport.C24261.onReceive(android.content.Context, android.content.Intent):void");
            }
        };
        LocalBroadcastManager.getInstance(GBApplication.getContext()).registerReceiver(this.commandReceiver, commandFilter);
        this.helper = new PackageConfigHelper(GBApplication.getContext());
        IntentFilter globalFilter = new IntentFilter();
        globalFilter.addAction(QHYBRID_ACTION_SET_ACTIVITY_HAND);
        globalFilter.addAction(QHYBRID_COMMAND_SET_MENU_MESSAGE);
        globalFilter.addAction(QHYBRID_COMMAND_SET_WIDGET_CONTENT);
        globalFilter.addAction(QHYBRID_COMMAND_UPLOAD_FILE);
        globalFilter.addAction(QHYBRID_COMMAND_PUSH_CONFIG);
        globalFilter.addAction(QHYBRID_COMMAND_SWITCH_WATCHFACE);
        globalFilter.addAction(QHYBRID_COMMAND_SET_MENU_STRUCTURE);
        this.globalCommandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.qhybrid.QHybridSupport.2
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                if (QHybridSupport.this.watchAdapter == null) {
                    return;
                }
                String action = intent.getAction();
                switch (action.hashCode()) {
                    case -1603739844:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_SET_WIDGET_CONTENT)) {
                            c = 2;
                            break;
                        }
                        c = 65535;
                        break;
                    case -108836903:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_UPLOAD_FILE)) {
                            c = 3;
                            break;
                        }
                        c = 65535;
                        break;
                    case 27065957:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_SET_MENU_MESSAGE)) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1033504486:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_PUSH_CONFIG)) {
                            c = 4;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1289764353:
                        if (action.equals(QHybridSupport.QHYBRID_ACTION_SET_ACTIVITY_HAND)) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1825114193:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_SET_MENU_STRUCTURE)) {
                            c = 6;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1944471746:
                        if (action.equals(QHybridSupport.QHYBRID_COMMAND_SWITCH_WATCHFACE)) {
                            c = 5;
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
                        try {
                            String extra = String.valueOf(intent.getExtras().get("EXTRA_PROGRESS"));
                            float progress = Float.parseFloat(extra);
                            QHybridSupport.this.watchAdapter.setActivityHand(progress);
                            QHybridSupport.this.watchAdapter.playNotification(new NotificationConfiguration((short) -1, (short) -1, (short) (180.0f * progress), PlayNotificationRequest.VibrationType.NO_VIBE));
                            return;
                        } catch (Exception e) {
                            C2505GB.log("wrong number format", 3, e);
                            QHybridSupport.logger.debug("trash extra should be number 0.0-1.0");
                            return;
                        }
                    case 1:
                        String message = String.valueOf(intent.getExtras().get("EXTRA_MESSAGE"));
                        boolean finished = Boolean.valueOf(String.valueOf(intent.getExtras().get("EXTRA_FINISHED"))).booleanValue();
                        QHybridSupport.this.watchAdapter.setCommuteMenuMessage(message, finished);
                        return;
                    case 2:
                        HashMap<String, String> widgetValues = new HashMap<>();
                        for (String key : intent.getExtras().keySet()) {
                            if (key.matches("^EXTRA_WIDGET_ID_.*$")) {
                                widgetValues.put(key.substring(16), String.valueOf(intent.getExtras().get(key)));
                            }
                        }
                        boolean render = intent.getBooleanExtra("EXTRA_RENDER", true);
                        if (widgetValues.size() > 0) {
                            Iterator<String> valuesIterator = widgetValues.keySet().iterator();
                            valuesIterator.next();
                            while (valuesIterator.hasNext()) {
                                String id2 = valuesIterator.next();
                                QHybridSupport.this.watchAdapter.setWidgetContent(id2, widgetValues.get(id2), false);
                            }
                            String id3 = widgetValues.keySet().iterator().next();
                            QHybridSupport.this.watchAdapter.setWidgetContent(id3, widgetValues.get(id3), render);
                            return;
                        }
                        String id4 = String.valueOf(intent.getExtras().get("EXTRA_WIDGET_ID"));
                        String content = String.valueOf(intent.getExtras().get("EXTRA_CONTENT"));
                        QHybridSupport.this.watchAdapter.setWidgetContent(id4, content, render);
                        return;
                    case 3:
                        if (QHybridSupport.this.dangerousIntentsAllowed()) {
                            QHybridSupport.this.handleFileUploadIntent(intent);
                            return;
                        }
                        return;
                    case 4:
                        QHybridSupport.this.handleConfigSetIntent(intent);
                        return;
                    case 5:
                        QHybridSupport.this.handleSwitchWatchfaceIntent(intent);
                        return;
                    case 6:
                        QHybridSupport.this.handleSetMenuStructure(intent);
                        return;
                    default:
                        return;
                }
            }
        };
        ContextCompat.registerReceiver(GBApplication.getContext(), this.globalCommandReceiver, globalFilter, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConfigSetIntent(Intent intent) {
        String configJson = intent.getExtras().getString("EXTRA_CONFIG_JSON", "{}");
        this.watchAdapter.pushConfigJson(configJson);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSwitchWatchfaceIntent(Intent intent) {
        String watchfaceName = intent.getExtras().getString("WATCHFACE_NAME", "");
        if (watchfaceName != "") {
            ((FossilHRWatchAdapter) this.watchAdapter).activateWatchface(watchfaceName);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSetMenuStructure(Intent intent) {
        if (intent == null) {
            logger.error("intent null");
            return;
        }
        String menuStructureJson = intent.getStringExtra("EXTRA_MENU_STRUCTURE_JSON");
        if (menuStructureJson == null) {
            logger.error("Menu structure json null");
            return;
        }
        if (menuStructureJson.isEmpty()) {
            logger.error("Menu structure json empty");
            return;
        }
        try {
            JSONObject menuStructure = new JSONObject(menuStructureJson);
            this.watchAdapter.handleSetMenuStructure(menuStructure);
            C2505GB.toast(getContext().getString(C1661R.string.info_menu_structure_set), 0, 1);
        } catch (JSONException e) {
            logger.error("Menu structure json empty");
            C2505GB.toast(getContext().getString(C1661R.string.error_invalid_menu_structure), 0, 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean dangerousIntentsAllowed() {
        return GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_HYBRID_HR_DANGEROUS_EXTERNAL_INTENTS, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFileUploadIntent(Intent intent) {
        boolean generateHeader = intent.getBooleanExtra("EXTRA_GENERATE_FILE_HEADER", false);
        String filePath = intent.getStringExtra("EXTRA_PATH");
        if (!generateHeader) {
            this.watchAdapter.uploadFileIncludesHeader(filePath);
            return;
        }
        Object handleObject = intent.getSerializableExtra("EXTRA_HANDLE");
        if (handleObject == null) {
            return;
        }
        if (handleObject instanceof String) {
            handleObject = FileHandle.fromName((String) handleObject);
        }
        if (handleObject instanceof FileHandle) {
            FileHandle handle = (FileHandle) handleObject;
            this.watchAdapter.uploadFileGenerateHeader(handle, filePath, intent.getBooleanExtra("EXTRA_ENCRYPTED", false));
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        super.onSetCallState(callSpec);
        this.watchAdapter.onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.commandReceiver);
        GBApplication.getContext().unregisterReceiver(this.globalCommandReceiver);
        if (this.watchAdapter != null) {
            this.watchAdapter.dispose();
        }
        super.dispose();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        super.onSetAlarms(alarms);
        if (this.watchAdapter == null) {
            C2505GB.toast("watch not connected", 1, 3);
        } else {
            this.watchAdapter.onSetAlarms(alarms);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        if (this.watchAdapter != null) {
            this.watchAdapter.onSendConfiguration(config);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadTimeOffset() {
        this.timeOffset = getContext().getSharedPreferences(getContext().getPackageName(), 0).getInt("QHYBRID_TIME_OFFSET", 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadTimezoneOffset() {
        short offset = (short) getContext().getSharedPreferences(getContext().getPackageName(), 0).getInt("QHYBRID_TIMEZONE_OFFSET", 0);
        this.watchAdapter.setTimezoneOffsetMinutes(offset);
    }

    public long getTimeOffset() {
        return this.timeOffset;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.useActivityHand = GBApplication.getPrefs().getBoolean("QHYBRID_USE_ACTIVITY_HAND", false);
        getDevice().addDeviceInfo(new GenericItem(ITEM_USE_ACTIVITY_HAND, String.valueOf(this.useActivityHand)));
        if (GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_USE_CUSTOM_DEVICEICON, true)) {
            getDevice().setNotificationIconConnected(C1661R.drawable.ic_notification_qhybrid);
            getDevice().setNotificationIconDisconnected(C1661R.drawable.ic_notification_disconnected_qhybrid);
        }
        for (int i = 2; i <= 7; i++) {
            builder.notify(getCharacteristic(UUID.fromString("3dda000" + i + "-957f-7d4a-34a6-74696673696d")), true);
        }
        builder.notify(getCharacteristic(UUID.fromString("010541ae-efe8-11c0-91c0-105d1a1155f0")), true);
        builder.notify(getCharacteristic(UUID.fromString("fef9589f-9c21-4d19-9fc0-105d1a1155f0")), true);
        builder.notify(getCharacteristic(UUID.fromString("842d2791-0d20-4ce4-1ada-105d1a1155f0")), true);
        builder.read(getCharacteristic(UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb"))).read(getCharacteristic(UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb"))).read(getCharacteristic(UUID.fromString("00002a24-0000-1000-8000-00805f9b34fb")));
        loadTimeOffset();
        return builder;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        super.onSetMusicInfo(musicSpec);
        try {
            this.watchAdapter.setMusicInfo(musicSpec);
        } catch (Exception e) {
            C2505GB.log("setMusicInfo error", 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        super.onSetMusicState(stateSpec);
        this.watchAdapter.setMusicState(stateSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if ((dataTypes & 1) != 0) {
            C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, getContext());
            getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_activity_data));
            getDevice().sendDeviceUpdateIntent(getContext());
            this.watchAdapter.onFetchActivityData();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        log("notif from " + notificationSpec.sourceAppId + "  " + notificationSpec.sender + "   " + notificationSpec.phoneNumber);
        if ((this.watchAdapter instanceof FossilHRWatchAdapter) && ((FossilHRWatchAdapter) this.watchAdapter).playRawNotification(notificationSpec)) {
            return;
        }
        String packageName = notificationSpec.sourceName;
        NotificationConfiguration config = null;
        boolean enforceActivityHandNotification = false;
        try {
            config = this.helper.getNotificationConfiguration(packageName);
        } catch (Exception e) {
            C2505GB.toast("error getting notification configuration", 0, 3, e);
        }
        if (config == null) {
            return;
        }
        log("handling notification");
        if (config.getRespectSilentMode()) {
            int mode = ((AudioManager) getContext().getApplicationContext().getSystemService("audio")).getRingerMode();
            if (mode == 0) {
                return;
            }
        }
        int mode2 = config.getHour();
        if (mode2 == -1 && config.getMin() == -1) {
            enforceActivityHandNotification = true;
        }
        playNotification(config);
        showNotificationsByAllActive(enforceActivityHandNotification);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String message) {
        logger.debug(message);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public String customStringFilter(String inputString) {
        return inputString.replaceAll("[\\x{1f3fb}-\\x{1f3ff}|\\ufe00-\\ufe0f]", "");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        super.onDeleteNotification(id2);
        this.watchAdapter.onDeleteNotification(id2);
        showNotificationsByAllActive(true);
    }

    private void showNotificationsByAllActive(boolean enforceByNotification) {
        if (this.useActivityHand) {
            double progress = calculateNotificationProgress();
            showNotificationCountOnActivityHand(progress);
            if (enforceByNotification) {
                this.watchAdapter.playNotification(new NotificationConfiguration((short) -1, (short) -1, (short) (180.0d * progress), PlayNotificationRequest.VibrationType.NO_VIBE));
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        super.onReset(flags);
        if ((flags & 2) != 0) {
            this.watchAdapter.factoryReset();
        }
    }

    public double calculateNotificationProgress() {
        HashMap<NotificationConfiguration, Boolean> configs = new HashMap<>(0);
        try {
            Iterator<NotificationConfiguration> it = this.helper.getNotificationConfigurations().iterator();
            while (it.hasNext()) {
                NotificationConfiguration config = it.next();
                configs.put(config, false);
            }
        } catch (Exception e) {
            C2505GB.toast("error getting notification configs", 0, 3, e);
        }
        double notificationProgress = 0.0d;
        Iterator<String> it2 = NotificationListener.notificationStack.iterator();
        while (it2.hasNext()) {
            String notificationPackage = it2.next();
            for (NotificationConfiguration notificationConfiguration : configs.keySet()) {
                if (!configs.get(notificationConfiguration).booleanValue() && notificationConfiguration.getPackageName().equals(notificationPackage)) {
                    notificationProgress += 0.25d;
                    configs.put(notificationConfiguration, true);
                }
            }
        }
        return notificationProgress;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
        super.onConnectionStateChange(gatt, status, newState);
        this.watchAdapter.onConnectionStateChange(gatt, status, newState);
    }

    private void showNotificationCountOnActivityHand(double progress) {
        if (this.useActivityHand) {
            this.watchAdapter.setActivityHand(progress);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        super.onMtuChanged(gatt, mtu, status);
        if (this.watchAdapter == null) {
            return;
        }
        this.watchAdapter.onMtuChanged(gatt, mtu, status);
    }

    private void playNotification(NotificationConfiguration config) {
        if (config.getMin() == -1 && config.getHour() == -1 && config.getVibration() == PlayNotificationRequest.VibrationType.NO_VIBE) {
            return;
        }
        this.watchAdapter.playNotification(config);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        this.watchAdapter.setTime();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        this.watchAdapter.onFindDevice(start);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        this.watchAdapter.onSendWeather(weatherSpecs.get(0));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        this.watchAdapter.onTestNewFunction();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        this.watchAdapter.onInstallApp(uri);
    }

    private void backupFile(DownloadFileRequest request) {
        try {
            File file = FileUtils.getExternalFile("qFiles/" + request.timeStamp);
            if (file.exists()) {
                throw new Exception("file " + file.getPath() + " exists");
            }
            logger.debug("Writing file " + file.getPath());
            FileOutputStream fos = new FileOutputStream(file);
            try {
                fos.write(request.file);
                fos.close();
                logger.debug("file written.");
                fos = new FileOutputStream(FileUtils.getExternalFile("qFiles/steps"), true);
                try {
                    fos.write(("file " + request.timeStamp + " cut\n\n").getBytes());
                    fos.close();
                } finally {
                    try {
                        fos.close();
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.log("error", 3, e);
            int i = request.fileHandle;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport
    public void handleGBDeviceEvent(GBDeviceEventBatteryInfo deviceEvent) {
        super.handleGBDeviceEvent(deviceEvent);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        this.watchAdapter.onCharacteristicWrite(gatt, characteristic, status);
        return super.onCharacteristicWrite(gatt, characteristic, status);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        char c;
        String uuid = characteristic.getUuid().toString();
        switch (uuid.hashCode()) {
            case -892660755:
                if (uuid.equals("00002a19-0000-1000-8000-00805f9b34fb")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -51885817:
                if (uuid.equals("00002a24-0000-1000-8000-00805f9b34fb")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1334317577:
                if (uuid.equals("00002a26-0000-1000-8000-00805f9b34fb")) {
                    c = 0;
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
                String firmwareVersion = characteristic.getStringValue(0);
                this.gbDevice.setFirmwareVersion(firmwareVersion);
                Matcher matcher = Pattern.compile("(?<=[A-Z]{2}[0-9]\\.[0-9]\\.)[0-9]+\\.[0-9]+").matcher(firmwareVersion);
                if (matcher.find()) {
                    this.gbDevice.setFirmwareVersion2(matcher.group());
                }
                this.watchAdapter = new WatchAdapterFactory().createWatchAdapter(firmwareVersion, this);
                this.watchAdapter.initialize();
                showNotificationsByAllActive(false);
                break;
            case 1:
                String modelNumber = characteristic.getStringValue(0);
                this.gbDevice.setModel(modelNumber);
                this.gbDevice.setName(this.watchAdapter.getModelName());
                try {
                    this.gbDevice.addDeviceInfo(new GenericItem(ITEM_EXTENDED_VIBRATION_SUPPORT, String.valueOf(this.watchAdapter.supportsExtendedVibration())));
                    this.gbDevice.addDeviceInfo(new GenericItem(ITEM_HAS_ACTIVITY_HAND, String.valueOf(this.watchAdapter.supportsActivityHand())));
                    break;
                } catch (UnsupportedOperationException e) {
                    C2505GB.log("error", 3, e);
                    this.gbDevice.addDeviceInfo(new GenericItem(ITEM_EXTENDED_VIBRATION_SUPPORT, BooleanUtils.FALSE));
                    break;
                }
            case 2:
                short level = characteristic.getValue()[0];
                this.gbDevice.setBatteryLevel(level);
                GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                batteryInfo.level = this.gbDevice.getBatteryLevel();
                batteryInfo.state = BatteryState.BATTERY_NORMAL;
                handleGBDeviceEvent(batteryInfo);
                break;
        }
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return this.watchAdapter == null ? super.onCharacteristicChanged(gatt, characteristic) : this.watchAdapter.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        if (this.watchAdapter instanceof FossilHRWatchAdapter) {
            ((FossilHRWatchAdapter) this.watchAdapter).setQuickRepliesConfiguration();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        if (this.watchAdapter instanceof FossilHRWatchAdapter) {
            ((FossilHRWatchAdapter) this.watchAdapter).listApplications();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        if (this.watchAdapter instanceof FossilHRWatchAdapter) {
            String appName = ((FossilHRWatchAdapter) this.watchAdapter).getInstalledAppNameFromUUID(uuid);
            if (appName != null && appName.endsWith("App")) {
                ((FossilHRWatchAdapter) this.watchAdapter).startAppOnWatch(appName);
            } else {
                ((FossilHRWatchAdapter) this.watchAdapter).activateWatchface(appName);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppDownload(UUID uuid) {
        ((FossilHRWatchAdapter) this.watchAdapter).downloadAppToCache(uuid);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        String appName;
        if ((this.watchAdapter instanceof FossilHRWatchAdapter) && (appName = ((FossilHRWatchAdapter) this.watchAdapter).getInstalledAppNameFromUUID(uuid)) != null) {
            this.watchAdapter.uninstallApp(appName);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        ((FossilHRWatchAdapter) this.watchAdapter).onSetNavigationInfo(navigationInfoSpec);
    }
}
