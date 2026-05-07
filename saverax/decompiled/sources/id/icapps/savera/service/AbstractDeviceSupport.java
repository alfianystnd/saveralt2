package id.icapps.savera.service;

import android.R;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.TextUtils;
import androidx.constraintlayout.core.widgets.analyzer.BasicMeasure;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.CameraActivity;
import id.icapps.savera.activities.FindPhoneActivity;
import id.icapps.savera.activities.appmanager.AbstractAppManagerFragment;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventAppInfo;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.deviceevents.GBDeviceEventDisplayMessage;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventFmFrequency;
import id.icapps.savera.deviceevents.GBDeviceEventLEDColor;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.deviceevents.GBDeviceEventScreenshot;
import id.icapps.savera.deviceevents.GBDeviceEventSilentMode;
import id.icapps.savera.deviceevents.GBDeviceEventSleepStateDetection;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceState;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.deviceevents.GBDeviceEventWearState;
import id.icapps.savera.entities.BatteryLevel;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.externalevents.NotificationListener;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.SleepState;
import id.icapps.savera.model.WearingState;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.receivers.GBCallControlReceiver;
import id.icapps.savera.service.receivers.GBMusicControlReceiver;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.SilentMode;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes14.dex */
public abstract class AbstractDeviceSupport implements DeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractDeviceSupport.class);
    private static final int NOTIFICATION_ID_SCREENSHOT = 8000;
    private boolean autoReconnect;
    private BluetoothAdapter btAdapter;
    private Context context;
    protected GBDevice gbDevice;
    private boolean scanReconnect;

    @Override // id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        this.gbDevice = gbDevice;
        this.btAdapter = btAdapter;
        this.context = context;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        return connect();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean isConnected() {
        return this.gbDevice.isConnected();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isInitialized() {
        return this.gbDevice.isInitialized();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void setAutoReconnect(boolean enable) {
        this.autoReconnect = enable;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean getAutoReconnect() {
        return this.autoReconnect;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void setScanReconnect(boolean scanReconnect) {
        this.scanReconnect = scanReconnect;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean getScanReconnect() {
        return this.scanReconnect;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public GBDevice getDevice() {
        return this.gbDevice;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public BluetoothAdapter getBluetoothAdapter() {
        return this.btAdapter;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public Context getContext() {
        return this.context;
    }

    public void evaluateGBDeviceEvent(GBDeviceEvent deviceEvent) {
        if (deviceEvent instanceof GBDeviceEventMusicControl) {
            handleGBDeviceEvent((GBDeviceEventMusicControl) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventCallControl) {
            handleGBDeviceEvent((GBDeviceEventCallControl) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventCameraRemote) {
            handleGBDeviceEvent((GBDeviceEventCameraRemote) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventVersionInfo) {
            handleGBDeviceEvent((GBDeviceEventVersionInfo) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventAppInfo) {
            handleGBDeviceEvent((GBDeviceEventAppInfo) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventScreenshot) {
            handleGBDeviceEvent((GBDeviceEventScreenshot) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventNotificationControl) {
            handleGBDeviceEvent((GBDeviceEventNotificationControl) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventBatteryInfo) {
            handleGBDeviceEvent((GBDeviceEventBatteryInfo) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventFindPhone) {
            handleGBDeviceEvent((GBDeviceEventFindPhone) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventLEDColor) {
            handleGBDeviceEvent((GBDeviceEventLEDColor) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventUpdateDeviceInfo) {
            handleGBDeviceEvent((GBDeviceEventUpdateDeviceInfo) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventUpdatePreferences) {
            handleGBDeviceEvent((GBDeviceEventUpdatePreferences) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventUpdateDeviceState) {
            handleGBDeviceEvent((GBDeviceEventUpdateDeviceState) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventSilentMode) {
            handleGBDeviceEvent((GBDeviceEventSilentMode) deviceEvent);
            return;
        }
        if (deviceEvent instanceof GBDeviceEventFmFrequency) {
            handleGBDeviceEvent((GBDeviceEventFmFrequency) deviceEvent);
        } else if (deviceEvent instanceof GBDeviceEventWearState) {
            handleGBDeviceEvent((GBDeviceEventWearState) deviceEvent);
        } else if (deviceEvent instanceof GBDeviceEventSleepStateDetection) {
            handleGBDeviceEvent((GBDeviceEventSleepStateDetection) deviceEvent);
        }
    }

    private void handleGBDeviceEvent(GBDeviceEventSilentMode deviceEvent) {
        LOG.info("Got GBDeviceEventSilentMode: enabled = {}", Boolean.valueOf(deviceEvent.isEnabled()));
        SilentMode.setPhoneSilentMode(getDevice().getAddress(), deviceEvent.isEnabled());
    }

    private void handleGBDeviceEvent(GBDeviceEventFindPhone deviceEvent) {
        Context context = getContext();
        LOG.info("Got GBDeviceEventFindPhone: {}", deviceEvent.event);
        switch (deviceEvent.event) {
            case START:
                handleGBDeviceEventFindPhoneStart(true);
                return;
            case START_VIBRATE:
                handleGBDeviceEventFindPhoneStart(false);
                return;
            case VIBRATE:
                Intent intentVibrate = new Intent(FindPhoneActivity.ACTION_VIBRATE);
                intentVibrate.setPackage(BuildConfig.APPLICATION_ID);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intentVibrate);
                return;
            case RING:
                Intent intentRing = new Intent(FindPhoneActivity.ACTION_RING);
                intentRing.setPackage(BuildConfig.APPLICATION_ID);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intentRing);
                return;
            case STOP:
                Intent intentStop = new Intent(FindPhoneActivity.ACTION_FOUND);
                intentStop.setPackage(BuildConfig.APPLICATION_ID);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intentStop);
                return;
            default:
                LOG.warn("unknown GBDeviceEventFindPhone");
                return;
        }
    }

    private void handleGBDeviceEventFindPhoneStart(boolean ring) {
        if (Build.VERSION.SDK_INT < 29) {
            Intent startIntent = new Intent(getContext(), (Class<?>) FindPhoneActivity.class);
            startIntent.setFlags(268435456);
            startIntent.putExtra(FindPhoneActivity.EXTRA_RING, ring);
            this.context.startActivity(startIntent);
            return;
        }
        handleGBDeviceEventFindPhoneStartNotification(ring);
    }

    private void handleGBDeviceEventFindPhoneStartNotification(boolean ring) {
        LOG.info("Got handleGBDeviceEventFindPhoneStartNotification");
        CompanionDeviceManager manager = (CompanionDeviceManager) this.context.getSystemService("companiondevice");
        if (manager.getAssociations().isEmpty()) {
            Intent instructionsIntent = new Intent("android.intent.action.VIEW", Uri.parse("https://gadgetbridge.org/basics/pairing/companion-device/"));
            PendingIntent pi = PendingIntentUtils.getActivity(this.context, 0, instructionsIntent, BasicMeasure.EXACTLY, false);
            NotificationCompat.Builder notification = new NotificationCompat.Builder(this.context, C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setSmallIcon(C1661R.drawable.ic_warning).setOngoing(false).setPriority(1).setContentIntent(pi).setAutoCancel(true).setContentTitle(this.context.getString(C1661R.string.find_my_phone_notification)).setContentText(this.context.getString(C1661R.string.find_my_phone_companion_warning));
            C2505GB.notify(6, notification.build(), this.context);
            return;
        }
        Intent intent = new Intent(this.context, (Class<?>) FindPhoneActivity.class);
        intent.setPackage(BuildConfig.APPLICATION_ID);
        intent.putExtra(FindPhoneActivity.EXTRA_RING, ring);
        intent.setFlags(268435456);
        PendingIntent pi2 = PendingIntentUtils.getActivity(this.context, 0, intent, 134217728, false);
        NotificationCompat.Builder notification2 = new NotificationCompat.Builder(this.context, C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setSmallIcon(C1661R.drawable.savera_img).setOngoing(false).setFullScreenIntent(pi2, true).setPriority(1).setAutoCancel(true).setGroup("BackgroundService").setContentTitle(this.context.getString(C1661R.string.find_my_phone_notification));
        C2505GB.notify(6, notification2.build(), this.context);
        this.context.startActivity(intent);
        LOG.debug("CompanionDeviceManager associations were found, starting intent");
    }

    private void handleGBDeviceEvent(GBDeviceEventMusicControl musicEvent) {
        Context context = getContext();
        LOG.info("Got event for MUSIC_CONTROL");
        Intent musicIntent = new Intent(GBMusicControlReceiver.ACTION_MUSICCONTROL);
        musicIntent.putExtra("event", musicEvent.event.ordinal());
        musicIntent.setPackage(context.getPackageName());
        context.sendBroadcast(musicIntent);
    }

    private void handleGBDeviceEvent(GBDeviceEventCallControl callEvent) {
        Context context = getContext();
        LOG.info("Got event for CALL_CONTROL");
        if (callEvent.event == GBDeviceEventCallControl.Event.IGNORE) {
            LOG.info("Sending intent for mute");
            Intent broadcastIntent = new Intent(context.getPackageName() + ".MUTE_CALL");
            broadcastIntent.setPackage(context.getPackageName());
            context.sendBroadcast(broadcastIntent);
            return;
        }
        Intent callIntent = new Intent(GBCallControlReceiver.ACTION_CALLCONTROL);
        callIntent.putExtra("event", callEvent.event.ordinal());
        callIntent.setPackage(context.getPackageName());
        context.sendBroadcast(callIntent);
    }

    protected void handleGBDeviceEvent(GBDeviceEventCameraRemote cameraRemoteEvent) {
        Intent cameraIntent = new Intent(getContext(), (Class<?>) CameraActivity.class);
        cameraIntent.setFlags(268435456);
        cameraIntent.putExtra(CameraActivity.intentExtraEvent, GBDeviceEventCameraRemote.eventToInt(cameraRemoteEvent.event));
        getContext().startActivity(cameraIntent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleGBDeviceEvent(GBDeviceEventVersionInfo infoEvent) {
        Context context = getContext();
        LOG.info("Got event for VERSION_INFO: " + infoEvent);
        if (this.gbDevice == null) {
            return;
        }
        if (infoEvent.fwVersion != null) {
            this.gbDevice.setFirmwareVersion(infoEvent.fwVersion);
        }
        if (infoEvent.fwVersion2 != null) {
            this.gbDevice.setFirmwareVersion2(infoEvent.fwVersion2);
        }
        this.gbDevice.setModel(infoEvent.hwVersion);
        this.gbDevice.sendDeviceUpdateIntent(context);
    }

    protected void handleGBDeviceEvent(GBDeviceEventLEDColor colorEvent) {
        Context context = getContext();
        LOG.info("Got event for LED Color: #" + Integer.toHexString(colorEvent.color).toUpperCase(Locale.ROOT));
        if (this.gbDevice == null) {
            return;
        }
        this.gbDevice.setExtraInfo(DeviceService.EXTRA_LED_COLOR, Integer.valueOf(colorEvent.color));
        this.gbDevice.sendDeviceUpdateIntent(context);
    }

    protected void handleGBDeviceEvent(GBDeviceEventUpdateDeviceInfo itemEvent) {
        if (this.gbDevice == null) {
            return;
        }
        this.gbDevice.addDeviceInfo(itemEvent.item);
        this.gbDevice.sendDeviceUpdateIntent(this.context);
    }

    protected void handleGBDeviceEvent(GBDeviceEventUpdatePreferences savePreferencesEvent) {
        if (this.gbDevice == null) {
            return;
        }
        savePreferencesEvent.update(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        this.gbDevice.sendDeviceUpdateIntent(this.context);
    }

    protected void handleGBDeviceEvent(GBDeviceEventUpdateDeviceState updateDeviceState) {
        if (this.gbDevice == null) {
            return;
        }
        this.gbDevice.setState(updateDeviceState.state);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
    }

    protected void handleGBDeviceEvent(GBDeviceEventFmFrequency frequencyEvent) {
        Context context = getContext();
        LOG.info("Got event for FM Frequency");
        if (this.gbDevice == null) {
            return;
        }
        this.gbDevice.setExtraInfo(DeviceService.EXTRA_FM_FREQUENCY, Float.valueOf(frequencyEvent.frequency));
        this.gbDevice.sendDeviceUpdateIntent(context);
    }

    private void handleGBDeviceEvent(GBDeviceEventAppInfo appInfoEvent) {
        Context context = getContext();
        LOG.info("Got event for APP_INFO");
        Intent appInfoIntent = new Intent(AbstractAppManagerFragment.ACTION_REFRESH_APPLIST);
        int appCount = appInfoEvent.apps.length;
        appInfoIntent.putExtra("app_count", appCount);
        for (int i = 0; i < appCount; i++) {
            appInfoIntent.putExtra("app_name" + i, appInfoEvent.apps[i].getName());
            appInfoIntent.putExtra("app_creator" + i, appInfoEvent.apps[i].getCreator());
            appInfoIntent.putExtra("app_version" + i, appInfoEvent.apps[i].getVersion());
            appInfoIntent.putExtra(DeviceService.EXTRA_APP_UUID + i, appInfoEvent.apps[i].getUUID().toString());
            appInfoIntent.putExtra("app_type" + i, appInfoEvent.apps[i].getType().ordinal());
        }
        LocalBroadcastManager.getInstance(context).sendBroadcast(appInfoIntent);
    }

    private void handleGBDeviceEvent(GBDeviceEventScreenshot screenshot) {
        if (screenshot.getData() == null) {
            LOG.warn("Screnshot data is null");
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd-hhmmss", Locale.US);
        String filename = "screenshot_" + dateFormat.format(new Date()) + ".bmp";
        try {
            String fullpath = C2505GB.writeScreenshot(screenshot, filename);
            Bitmap bmp = BitmapFactory.decodeFile(fullpath);
            Intent intent = new Intent();
            intent.setAction("android.intent.action.VIEW");
            Uri screenshotURI = FileProvider.getUriForFile(this.context, this.context.getApplicationContext().getPackageName() + ".screenshot_provider", new File(fullpath));
            intent.setDataAndType(screenshotURI, "image/*");
            intent.setFlags(1);
            PendingIntent pIntent = PendingIntentUtils.getActivity(this.context, 0, intent, 0, false);
            Intent shareIntent = new Intent("android.intent.action.SEND");
            shareIntent.setType("image/*");
            shareIntent.putExtra("android.intent.extra.STREAM", screenshotURI);
            PendingIntent pendingShareIntent = PendingIntentUtils.getActivity(this.context, 0, Intent.createChooser(shareIntent, this.context.getString(C1661R.string.share_screenshot)), 134217728, false);
            NotificationCompat.Action action = new NotificationCompat.Action.Builder(R.drawable.ic_menu_share, this.context.getString(C1661R.string.share), pendingShareIntent).build();
            Notification notif = new NotificationCompat.Builder(this.context, C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setContentTitle(this.context.getString(C1661R.string.screenshot_taken)).setTicker(this.context.getString(C1661R.string.screenshot_taken)).setContentText(filename).setSmallIcon(C1661R.drawable.savera_img).setStyle(new NotificationCompat.BigPictureStyle().bigPicture(bmp)).setContentIntent(pIntent).addAction(action).setAutoCancel(true).build();
            C2505GB.notify(8000, notif, this.context);
        } catch (IOException ex) {
            LOG.error("Error writing screenshot", (Throwable) ex);
        }
    }

    private void handleGBDeviceEvent(GBDeviceEventNotificationControl deviceEvent) {
        Context context = getContext();
        LOG.info("Got NOTIFICATION CONTROL device event");
        String action = null;
        switch (deviceEvent.event) {
            case DISMISS:
                action = NotificationListener.ACTION_DISMISS;
                break;
            case DISMISS_ALL:
                action = NotificationListener.ACTION_DISMISS_ALL;
                break;
            case OPEN:
                action = NotificationListener.ACTION_OPEN;
                break;
            case MUTE:
                action = NotificationListener.ACTION_MUTE;
                break;
            case REPLY:
                if (deviceEvent.phoneNumber == null) {
                    deviceEvent.phoneNumber = GBApplication.getIDSenderLookup().lookup(Integer.valueOf((int) (deviceEvent.handle >> 4)));
                }
                if (deviceEvent.phoneNumber != null) {
                    LOG.info("Got notification reply for SMS from " + deviceEvent.phoneNumber + " : " + deviceEvent.reply);
                    SmsManager.getDefault().sendTextMessage(deviceEvent.phoneNumber, null, deviceEvent.reply, null, null);
                    break;
                } else {
                    LOG.info("Got notification reply for notification id " + deviceEvent.handle + " : " + deviceEvent.reply);
                    action = NotificationListener.ACTION_REPLY;
                    break;
                }
        }
        if (action != null) {
            Intent notificationListenerIntent = new Intent(action);
            notificationListenerIntent.putExtra("handle", deviceEvent.handle);
            notificationListenerIntent.putExtra(ThemesContract.ThemesColumns.TITLE, deviceEvent.title);
            if (deviceEvent.reply != null) {
                SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
                String suffix = prefs.getString("canned_reply_suffix", null);
                if (suffix != null && !Objects.equals(suffix, "")) {
                    deviceEvent.reply += suffix;
                }
                notificationListenerIntent.putExtra("reply", deviceEvent.reply);
            }
            LocalBroadcastManager.getInstance(context).sendBroadcast(notificationListenerIntent);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void handleGBDeviceEvent(GBDeviceEventBatteryInfo deviceEvent) {
        Context context = getContext();
        LOG.info("Got BATTERY_INFO device event");
        this.gbDevice.setBatteryLevel(deviceEvent.level, deviceEvent.batteryIndex);
        this.gbDevice.setBatteryState(deviceEvent.state);
        this.gbDevice.setBatteryVoltage(deviceEvent.voltage, deviceEvent.batteryIndex);
        DevicePrefs devicePrefs = GBApplication.getDevicePrefs(this.gbDevice);
        BatteryConfig batteryConfig = this.gbDevice.getDeviceCoordinator().getBatteryConfig(this.gbDevice)[deviceEvent.batteryIndex];
        if (deviceEvent.level != -1) {
            createStoreTask("Storing battery data", context, deviceEvent).execute(new Object[0]);
            boolean batteryNotifyLowEnabled = devicePrefs.getBatteryNotifyLowEnabled(batteryConfig);
            boolean isBatteryLow = deviceEvent.level <= devicePrefs.getBatteryNotifyLowThreshold(batteryConfig) && (BatteryState.BATTERY_LOW.equals(deviceEvent.state) || BatteryState.BATTERY_NORMAL.equals(deviceEvent.state));
            boolean batteryNotifyFullEnabled = devicePrefs.getBatteryNotifyFullEnabled(batteryConfig);
            boolean isBatteryFull = deviceEvent.level >= devicePrefs.getBatteryNotifyFullThreshold(batteryConfig) && (BatteryState.BATTERY_CHARGING.equals(deviceEvent.state) || BatteryState.BATTERY_CHARGING_FULL.equals(deviceEvent.state));
            if (batteryNotifyLowEnabled && isBatteryLow) {
                C2505GB.removeBatteryFullNotification(context);
                C2505GB.updateBatteryLowNotification(context.getString(C1661R.string.notif_battery_low_percent, this.gbDevice.getAliasOrName(), String.valueOf(deviceEvent.level)), deviceEvent.extendedInfoAvailable() ? context.getString(C1661R.string.notif_battery_low_percent, this.gbDevice.getAliasOrName(), String.valueOf(deviceEvent.level)) + StringUtils.f882LF + context.getString(C1661R.string.notif_battery_low_bigtext_last_charge_time, DateFormat.getDateTimeInstance().format(deviceEvent.lastChargeTime.getTime())) + context.getString(C1661R.string.notif_battery_low_bigtext_number_of_charges, String.valueOf(deviceEvent.numCharges)) : "", context);
            } else if (batteryNotifyFullEnabled && isBatteryFull) {
                C2505GB.removeBatteryLowNotification(context);
                C2505GB.updateBatteryFullNotification(context.getString(C1661R.string.notif_battery_full, this.gbDevice.getAliasOrName()), "", context);
            } else {
                C2505GB.removeBatteryLowNotification(context);
                C2505GB.removeBatteryFullNotification(context);
            }
        } else {
            C2505GB.removeBatteryFullNotification(context);
            if (devicePrefs.getBatteryNotifyLowEnabled(batteryConfig) && BatteryState.BATTERY_LOW.equals(deviceEvent.state)) {
                C2505GB.updateBatteryLowNotification(context.getString(C1661R.string.notif_battery_low, this.gbDevice.getAliasOrName()), deviceEvent.extendedInfoAvailable() ? context.getString(C1661R.string.notif_battery_low_extended, this.gbDevice.getAliasOrName(), context.getString(C1661R.string.notif_battery_low_bigtext_last_charge_time, DateFormat.getDateTimeInstance().format(deviceEvent.lastChargeTime.getTime())) + context.getString(C1661R.string.notif_battery_low_bigtext_number_of_charges, String.valueOf(deviceEvent.numCharges))) : "", context);
            } else if (devicePrefs.getBatteryNotifyFullEnabled(batteryConfig) && BatteryState.BATTERY_CHARGING_FULL.equals(deviceEvent.state)) {
                C2505GB.removeBatteryLowNotification(context);
                C2505GB.updateBatteryFullNotification(context.getString(C1661R.string.notif_battery_full, this.gbDevice.getAliasOrName()), "", context);
            } else {
                C2505GB.removeBatteryLowNotification(context);
                C2505GB.removeBatteryFullNotification(context);
            }
        }
        this.gbDevice.sendDeviceUpdateIntent(context);
    }

    private void handleDeviceAction(Set<String> actions, String message) {
        String mediaAction;
        int interruptionFilter;
        if (actions.isEmpty()) {
            return;
        }
        LOG.debug("Handing device actions: {}", TextUtils.join(",", actions));
        String actionBroadcast = getContext().getString(C1661R.string.pref_device_action_broadcast_value);
        String actionFitnessControlStart = getContext().getString(C1661R.string.pref_device_action_fitness_app_control_start_value);
        String actionFitnessControlStop = getContext().getString(C1661R.string.pref_device_action_fitness_app_control_stop_value);
        String actionFitnessControlToggle = getContext().getString(C1661R.string.pref_device_action_fitness_app_control_toggle_value);
        String actionMediaPlay = getContext().getString(C1661R.string.pref_media_play_value);
        String actionMediaPause = getContext().getString(C1661R.string.pref_media_pause_value);
        String actionMediaPlayPause = getContext().getString(C1661R.string.pref_media_playpause_value);
        String actionDndOff = getContext().getString(C1661R.string.pref_device_action_dnd_off_value);
        String actionDndpriority = getContext().getString(C1661R.string.pref_device_action_dnd_priority_value);
        String actionDndAlarms = getContext().getString(C1661R.string.pref_device_action_dnd_alarms_value);
        String actionDndOn = getContext().getString(C1661R.string.pref_device_action_dnd_on_value);
        if (actions.contains(actionBroadcast) && message != null) {
            Intent in = new Intent();
            in.setAction(message);
            LOG.info("Sending broadcast {}", message);
            getContext().getApplicationContext().sendBroadcast(in);
        }
        if (actions.contains(actionFitnessControlStart)) {
            OpenTracksController.startRecording(getContext());
        } else if (actions.contains(actionFitnessControlStop)) {
            OpenTracksController.stopRecording(getContext());
        } else if (actions.contains(actionFitnessControlToggle)) {
            OpenTracksController.toggleRecording(getContext());
        }
        if (actions.contains(actionMediaPlayPause)) {
            mediaAction = actionMediaPlayPause;
        } else if (actions.contains(actionMediaPause)) {
            mediaAction = actionMediaPause;
        } else if (actions.contains(actionMediaPlay)) {
            mediaAction = actionMediaPlay;
        } else {
            mediaAction = null;
        }
        if (mediaAction != null) {
            GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.valueOf(mediaAction);
            evaluateGBDeviceEvent(deviceEventMusicControl);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            NotificationManager notificationManager = (NotificationManager) this.context.getSystemService("notification");
            if (actions.contains(actionDndOff)) {
                interruptionFilter = 1;
            } else if (actions.contains(actionDndpriority)) {
                interruptionFilter = 2;
            } else if (actions.contains(actionDndAlarms)) {
                interruptionFilter = 4;
            } else if (actions.contains(actionDndOn)) {
                interruptionFilter = 3;
            } else {
                interruptionFilter = 0;
            }
            if (interruptionFilter != 0) {
                LOG.debug("Setting do not disturb to {}", Integer.valueOf(interruptionFilter));
                if (!notificationManager.isNotificationPolicyAccessGranted()) {
                    LOG.warn("Do not disturb permissions not granted");
                }
                notificationManager.setInterruptionFilter(interruptionFilter);
            }
        }
    }

    private void handleGBDeviceEvent(GBDeviceEventSleepStateDetection event) {
        String actionPreferenceKey;
        String messagePreferenceKey;
        int defaultBroadcastMessageResource;
        LOG.debug("Got SLEEP_STATE_DETECTION device event, detected sleep state = {}", event.sleepState);
        if (event.sleepState == SleepState.UNKNOWN) {
            return;
        }
        switch (event.sleepState) {
            case AWAKE:
                actionPreferenceKey = DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_SELECTIONS;
                messagePreferenceKey = DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_WOKE_UP_BROADCAST;
                defaultBroadcastMessageResource = C1661R.string.prefs_events_forwarding_wokeup_broadcast_default_value;
                break;
            case ASLEEP:
                actionPreferenceKey = DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_SELECTIONS;
                messagePreferenceKey = DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_FELL_SLEEP_BROADCAST;
                defaultBroadcastMessageResource = C1661R.string.prefs_events_forwarding_fellsleep_broadcast_default_value;
                break;
            default:
                LOG.warn("Unable to deduce action and broadcast message preference key for sleep state {}", event.sleepState);
                return;
        }
        Set<String> actions = getDevicePrefs().getStringSet(actionPreferenceKey, Collections.emptySet());
        if (actions.isEmpty()) {
            return;
        }
        String broadcastMessage = getDevicePrefs().getString(messagePreferenceKey, this.context.getString(defaultBroadcastMessageResource));
        handleDeviceAction(actions, broadcastMessage);
    }

    private void handleGBDeviceEvent(GBDeviceEventWearState event) {
        LOG.debug("Got WEAR_STATE device event, wearingState = {}", event.wearingState);
        if (event.wearingState == WearingState.UNKNOWN) {
            LOG.warn("WEAR_STATE state is UNKNOWN, aborting further evaluation");
            return;
        }
        if (event.wearingState != WearingState.NOT_WEARING) {
            LOG.debug("WEAR_STATE state is not NOT_WEARING, aborting further evaluation");
        }
        Set<String> actionOnUnwear = getDevicePrefs().getStringSet(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_SELECTIONS, Collections.emptySet());
        if (actionOnUnwear.isEmpty()) {
            return;
        }
        String broadcastMessage = getDevicePrefs().getString(DeviceSettingsPreferenceConst.PREF_DEVICE_ACTION_START_NON_WEAR_BROADCAST, getContext().getString(C1661R.string.prefs_events_forwarding_startnonwear_broadcast_default_value));
        handleDeviceAction(actionOnUnwear, broadcastMessage);
    }

    private StoreDataTask createStoreTask(String task, Context context, GBDeviceEventBatteryInfo deviceEvent) {
        return new StoreDataTask(task, context, deviceEvent);
    }

    /* loaded from: classes14.dex */
    public class StoreDataTask extends DBAccess {
        GBDeviceEventBatteryInfo deviceEvent;

        public StoreDataTask(String task, Context context, GBDeviceEventBatteryInfo deviceEvent) {
            super(task, context);
            this.deviceEvent = deviceEvent;
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler handler) {
            DaoSession daoSession = handler.getDaoSession();
            Device device = DBHelper.getDevice(AbstractDeviceSupport.this.gbDevice, daoSession);
            int ts = (int) (System.currentTimeMillis() / 1000);
            BatteryLevel batteryLevel = new BatteryLevel();
            batteryLevel.setTimestamp(ts);
            batteryLevel.setBatteryIndex(this.deviceEvent.batteryIndex);
            batteryLevel.setDevice(device);
            batteryLevel.setLevel(this.deviceEvent.level);
            handler.getDaoSession().getBatteryLevelDao().insert(batteryLevel);
        }
    }

    public void handleGBDeviceEvent(GBDeviceEventDisplayMessage message) {
        C2505GB.log(message.message, message.severity, null);
        Intent messageIntent = new Intent(C2505GB.ACTION_DISPLAY_MESSAGE);
        messageIntent.putExtra(C2505GB.DISPLAY_MESSAGE_MESSAGE, message.message);
        messageIntent.putExtra("duration", message.duration);
        messageIntent.putExtra(C2505GB.DISPLAY_MESSAGE_SEVERITY, message.severity);
        LocalBroadcastManager.getInstance(this.context).sendBroadcast(messageIntent);
    }

    public DevicePrefs getDevicePrefs() {
        return GBApplication.getDevicePrefs(this.gbDevice);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public String customStringFilter(String inputString) {
        return inputString;
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetFmFrequency(float frequency) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLedColor(int color) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onPowerOff() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onChangePhoneSilentMode(int ringerMode) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetLoyaltyCards(ArrayList<LoyaltyCard> cards) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetTime() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDownload(UUID uuid) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppConfiguration(UUID appUuid, String config, Integer id2) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAppReorder(UUID[] uuids) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int integer) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onSleepAsAndroidAction(String action, Bundle extras) {
    }

    @Override // id.icapps.savera.devices.EventHandler
    public void onCameraStatusChange(GBDeviceEventCameraRemote.Event event, String filename) {
    }
}
