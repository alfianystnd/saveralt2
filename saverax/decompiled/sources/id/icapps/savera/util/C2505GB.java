package id.icapps.savera.util;

import android.R;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.SpannableString;
import android.widget.Toast;
import androidx.constraintlayout.core.widgets.analyzer.BasicMeasure;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBEnvironment;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.deviceevents.GBDeviceEventScreenshot;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* renamed from: id.icapps.savera.util.GB */
/* loaded from: classes3.dex */
public class C2505GB {
    public static final String ACTION_ACTIVITY_SYNC = "id.icapps.savera.action.ACTIVITY_SYNC_FINISH";
    public static final String ACTION_DISPLAY_MESSAGE = "GB_Display_Message";
    public static final String ACTION_SET_INFO_TEXT = "GB_Set_Info_Text";
    public static final String ACTION_SET_PROGRESS_BAR = "GB_Set_Progress_Bar";
    public static final String ACTION_SET_PROGRESS_TEXT = "GB_Set_Progress_Text";
    public static final String DISPLAY_MESSAGE_DURATION = "duration";
    public static final String DISPLAY_MESSAGE_MESSAGE = "message";
    public static final String DISPLAY_MESSAGE_SEVERITY = "severity";
    public static final int ERROR = 3;
    public static final int INFO = 1;
    public static final String NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID = "gadgetbridge_high_priority";
    public static final String NOTIFICATION_CHANNEL_ID = "saverawatch";
    public static final String NOTIFICATION_CHANNEL_ID_CONNECTION_STATUS = "saverawatch connection status";
    public static final String NOTIFICATION_CHANNEL_ID_FULL_BATTERY = "full_battery";
    public static final String NOTIFICATION_CHANNEL_ID_GPS = "gps";
    public static final String NOTIFICATION_CHANNEL_ID_LOW_BATTERY = "low_battery";
    public static final String NOTIFICATION_CHANNEL_ID_SCAN_SERVICE = "gadgetbridge_scan_service";
    public static final String NOTIFICATION_CHANNEL_ID_TRANSFER = "saverawatch transfer";
    public static final int NOTIFICATION_ID = 1;
    public static final int NOTIFICATION_ID_ERROR = 42;
    public static final int NOTIFICATION_ID_EXPORT_FAILED = 5;
    public static final int NOTIFICATION_ID_FULL_BATTERY = 9;
    public static final int NOTIFICATION_ID_GPS = 7;
    public static final int NOTIFICATION_ID_INSTALL = 2;
    public static final int NOTIFICATION_ID_LOW_BATTERY = 3;
    public static final int NOTIFICATION_ID_PHONE_FIND = 6;
    public static final int NOTIFICATION_ID_SCAN = 8;
    public static final int NOTIFICATION_ID_TRANSFER = 4;
    public static final int NOTIFICATION_ID_UPLOAD_FAILED = 43;
    public static final String PROGRESS_BAR_INDETERMINATE = "indeterminate";
    public static final String PROGRESS_BAR_MAX = "max";
    public static final String PROGRESS_BAR_PROGRESS = "progress";
    private static final String TAG = "GB";
    public static final int WARN = 2;
    private static boolean notificationChannelsCreated;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) C2505GB.class);
    public static final char[] HEX_CHARS = "0123456789ABCDEF".toCharArray();

    public static void createNotificationChannels(Context context) {
        if (notificationChannelsCreated) {
            return;
        }
        if (GBApplication.isRunningOreoOrLater()) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            NotificationChannel channelGeneral = new NotificationChannel(NOTIFICATION_CHANNEL_ID, context.getString(C1661R.string.notification_channel_name), 2);
            notificationManager.createNotificationChannel(channelGeneral);
            NotificationChannel channelConnwectionStatus = new NotificationChannel(NOTIFICATION_CHANNEL_ID_CONNECTION_STATUS, context.getString(C1661R.string.notification_channel_connection_status_name), 2);
            notificationManager.createNotificationChannel(channelConnwectionStatus);
            NotificationChannel channelScanService = new NotificationChannel(NOTIFICATION_CHANNEL_ID_SCAN_SERVICE, context.getString(C1661R.string.notification_channel_scan_service_name), 2);
            notificationManager.createNotificationChannel(channelScanService);
            NotificationChannel channelHighPriority = new NotificationChannel(NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID, context.getString(C1661R.string.notification_channel_high_priority_name), 4);
            notificationManager.createNotificationChannel(channelHighPriority);
            NotificationChannel channelTransfer = new NotificationChannel(NOTIFICATION_CHANNEL_ID_TRANSFER, context.getString(C1661R.string.notification_channel_transfer_name), 2);
            notificationManager.createNotificationChannel(channelTransfer);
            NotificationChannel channelLowBattery = new NotificationChannel(NOTIFICATION_CHANNEL_ID_LOW_BATTERY, context.getString(C1661R.string.notification_channel_low_battery_name), 3);
            notificationManager.createNotificationChannel(channelLowBattery);
            NotificationChannel channelFullBattery = new NotificationChannel(NOTIFICATION_CHANNEL_ID_FULL_BATTERY, context.getString(C1661R.string.notification_channel_full_battery_name), 3);
            notificationManager.createNotificationChannel(channelFullBattery);
            NotificationChannel channelGps = new NotificationChannel(NOTIFICATION_CHANNEL_ID_GPS, context.getString(C1661R.string.notification_channel_gps), 1);
            notificationManager.createNotificationChannel(channelGps);
        }
        notificationChannelsCreated = true;
    }

    private static PendingIntent getContentIntent(Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        return pendingIntent;
    }

    public static Notification createNotification(List<GBDevice> devices, Context context) {
        int i;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID_CONNECTION_STATUS);
        if (devices.size() == 0) {
            builder.setContentTitle(context.getString(C1661R.string.info_no_devices_connected)).setSmallIcon(C1661R.drawable.ic_notification_disconnected).setContentIntent(getContentIntent(context)).setShowWhen(false).setOngoing(true);
            if (GBApplication.isRunningTwelveOrLater()) {
                i = 1;
            } else {
                builder.setColor(context.getResources().getColor(C1661R.color.accent));
                i = 1;
            }
        } else if (devices.size() == 1) {
            GBDevice device = devices.get(0);
            String deviceName = device.getAliasOrName();
            String text = device.getStateString(context);
            String text2 = text + buildDeviceBatteryString(context, device);
            boolean connected = device.isInitialized();
            builder.setContentTitle(deviceName).setTicker(deviceName + " - " + text2).setContentText(text2).setSmallIcon(connected ? device.getNotificationIconConnected() : device.getNotificationIconDisconnected()).setContentIntent(getContentIntent(context)).setShowWhen(false).setOngoing(true);
            if (!GBApplication.isRunningTwelveOrLater()) {
                builder.setColor(context.getResources().getColor(C1661R.color.accent));
            }
            Intent deviceCommunicationServiceIntent = new Intent(context, (Class<?>) DeviceCommunicationService.class);
            deviceCommunicationServiceIntent.setPackage(BuildConfig.APPLICATION_ID);
            if (connected) {
                deviceCommunicationServiceIntent.setAction(DeviceService.ACTION_DISCONNECT);
                PendingIntent disconnectPendingIntent = PendingIntentUtils.getService(context, 0, deviceCommunicationServiceIntent, BasicMeasure.EXACTLY, false);
                builder.addAction(C1661R.drawable.ic_notification_disconnected, context.getString(C1661R.string.controlcenter_disconnect), disconnectPendingIntent);
                if (device.getDeviceCoordinator().supportsActivityDataFetching()) {
                    deviceCommunicationServiceIntent.setAction(DeviceService.ACTION_FETCH_RECORDED_DATA);
                    deviceCommunicationServiceIntent.putExtra(DeviceService.EXTRA_RECORDED_DATA_TYPES, ActivityKind.ACTIVITY);
                    PendingIntent fetchPendingIntent = PendingIntentUtils.getService(context, 1, deviceCommunicationServiceIntent, BasicMeasure.EXACTLY, false);
                    builder.addAction(C1661R.drawable.ic_refresh, context.getString(C1661R.string.controlcenter_fetch_activity_data), fetchPendingIntent);
                }
            } else if (device.getState().equals(GBDevice.State.WAITING_FOR_RECONNECT) || device.getState().equals(GBDevice.State.NOT_CONNECTED)) {
                deviceCommunicationServiceIntent.setAction(DeviceService.ACTION_CONNECT);
                deviceCommunicationServiceIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                PendingIntent reconnectPendingIntent = PendingIntentUtils.getService(context, 2, deviceCommunicationServiceIntent, 134217728, false);
                builder.addAction(C1661R.drawable.ic_notification, context.getString(C1661R.string.controlcenter_connect), reconnectPendingIntent);
            }
            i = 1;
        } else {
            StringBuilder contentText = new StringBuilder();
            boolean isConnected = true;
            boolean anyDeviceSupportesActivityDataFetching = false;
            for (GBDevice device2 : devices) {
                if (!device2.isInitialized()) {
                    isConnected = false;
                }
                anyDeviceSupportesActivityDataFetching |= device2.getDeviceCoordinator().supportsActivityDataFetching();
                String deviceName2 = device2.getAliasOrName();
                String text3 = device2.getStateString(context);
                contentText.append(deviceName2).append(" (").append(text3 + buildDeviceBatteryString(context, device2)).append(")<br>");
            }
            SpannableString formated = new SpannableString(Html.fromHtml(contentText.substring(0, contentText.length() - 4)));
            String title = context.getString(C1661R.string.info_connected_count, Integer.valueOf(devices.size()));
            builder.setContentTitle(title).setContentText(formated).setSmallIcon(isConnected ? C1661R.drawable.ic_notification : C1661R.drawable.ic_notification_disconnected).setContentIntent(getContentIntent(context)).setStyle(new NotificationCompat.BigTextStyle().bigText(formated).setBigContentTitle(title)).setShowWhen(false).setOngoing(true);
            if (!GBApplication.isRunningTwelveOrLater()) {
                builder.setColor(context.getResources().getColor(C1661R.color.accent));
            }
            if (anyDeviceSupportesActivityDataFetching) {
                Intent deviceCommunicationServiceIntent2 = new Intent(context, (Class<?>) DeviceCommunicationService.class);
                deviceCommunicationServiceIntent2.setPackage(BuildConfig.APPLICATION_ID);
                deviceCommunicationServiceIntent2.setAction(DeviceService.ACTION_FETCH_RECORDED_DATA);
                deviceCommunicationServiceIntent2.putExtra(DeviceService.EXTRA_RECORDED_DATA_TYPES, ActivityKind.ACTIVITY);
                i = 1;
                PendingIntent fetchPendingIntent2 = PendingIntentUtils.getService(context, 1, deviceCommunicationServiceIntent2, BasicMeasure.EXACTLY, false);
                builder.addAction(C1661R.drawable.ic_refresh, context.getString(C1661R.string.controlcenter_fetch_activity_data), fetchPendingIntent2);
            } else {
                i = 1;
            }
        }
        builder.setVisibility(i);
        if (GBApplication.minimizeNotification()) {
            builder.setPriority(-2);
        }
        return builder.build();
    }

    public static String buildDeviceBatteryString(Context context, GBDevice device) {
        DevicePrefs devicePrefs = GBApplication.getDevicePrefs(device);
        List<Integer> batteryLevels = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (devicePrefs.getBatteryShowInNotification(i) && device.getBatteryLevel(i) != -1) {
                batteryLevels.add(Integer.valueOf(device.getBatteryLevel(i)));
            }
        }
        if (!batteryLevels.isEmpty()) {
            sb.append(": ").append(context.getString(C1661R.string.battery)).append(org.apache.commons.lang3.StringUtils.SPACE);
            for (int i2 = 0; i2 < batteryLevels.size(); i2++) {
                sb.append(batteryLevels.get(i2)).append(ActivitySummaryEntries.UNIT_PERCENTAGE);
                if (i2 + 1 < batteryLevels.size()) {
                    sb.append(", ");
                }
            }
        }
        return sb.toString();
    }

    public static Notification createNotification(String text, Context context) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID_CONNECTION_STATUS);
        builder.setTicker(text).setContentText(text).setSmallIcon(C1661R.drawable.ic_notification_disconnected).setContentIntent(getContentIntent(context)).setShowWhen(false).setOngoing(true);
        if (!GBApplication.isRunningTwelveOrLater()) {
            builder.setColor(context.getResources().getColor(C1661R.color.accent));
        }
        if (!GBApplication.getPrefs().getBoolean(GBPrefs.RECONNECT_ONLY_TO_CONNECTED, true) || !GBApplication.getPrefs().getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet()).isEmpty()) {
            Intent deviceCommunicationServiceIntent = new Intent(context, (Class<?>) DeviceCommunicationService.class);
            deviceCommunicationServiceIntent.setPackage(BuildConfig.APPLICATION_ID);
            deviceCommunicationServiceIntent.setAction(DeviceService.ACTION_CONNECT);
            PendingIntent reconnectPendingIntent = PendingIntentUtils.getService(context, 2, deviceCommunicationServiceIntent, BasicMeasure.EXACTLY, false);
            builder.addAction(C1661R.drawable.ic_notification, context.getString(C1661R.string.controlcenter_connect), reconnectPendingIntent);
        }
        builder.setVisibility(1);
        if (GBApplication.minimizeNotification()) {
            builder.setPriority(-2);
        }
        return builder.build();
    }

    public static void updateNotification(List<GBDevice> devices, Context context) {
        Notification notification = createNotification(devices, context);
        notify(1, notification, context);
    }

    public static void notify(int id2, Notification notification, Context context) {
        createNotificationChannels(context);
        try {
            NotificationManagerCompat.from(context).notify(id2, notification);
        } catch (SecurityException e) {
            toast(context.getString(C1661R.string.warning_missing_notification_permission), 0, 2);
        }
    }

    public static void removeNotification(int id2, Context context) {
        NotificationManagerCompat.from(context).cancel(id2);
    }

    public static boolean isBluetoothEnabled() {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        return adapter != null && adapter.isEnabled();
    }

    public static boolean supportsBluetoothLE() {
        return GBApplication.getContext().getPackageManager().hasSystemFeature("android.hardware.bluetooth_le");
    }

    public static String hexdump(byte[] buffer, int offset, int length) {
        if (length == -1) {
            length = buffer.length - offset;
        }
        char[] hexChars = new char[length * 2];
        for (int i = 0; i < length; i++) {
            int v = buffer[i + offset] & 255;
            hexChars[i * 2] = HEX_CHARS[v >>> 4];
            hexChars[(i * 2) + 1] = HEX_CHARS[v & 15];
        }
        return new String(hexChars);
    }

    public static String hexdump(byte[] buffer) {
        return hexdump(buffer, 0, buffer.length);
    }

    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    public static String formatRssi(short rssi) {
        return String.valueOf((int) rssi);
    }

    public static String writeScreenshot(GBDeviceEventScreenshot screenshot, String filename) throws IOException {
        LOG.info("Will write screenshot as {}", filename);
        File dir = FileUtils.getExternalFilesDir();
        File outputFile = new File(dir, filename);
        FileOutputStream fos = new FileOutputStream(outputFile);
        try {
            fos.write(screenshot.getData());
            fos.close();
            return outputFile.getAbsolutePath();
        } catch (Throwable th) {
            try {
                fos.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void toast(String message, int displayTime, int severity) {
        toast(GBApplication.getContext(), message, displayTime, severity, null);
    }

    public static void toast(String message, int displayTime, int severity, Throwable ex) {
        toast(GBApplication.getContext(), message, displayTime, severity, ex);
    }

    public static void toast(Context context, String message, int displayTime, int severity) {
        toast(context, message, displayTime, severity, null);
    }

    public static void toast(Context context, int message, int displayTime, int severity) {
        toast(context, context.getString(message), displayTime, severity, null);
    }

    public static void toast(final Context context, final String message, final int displayTime, int severity, Throwable ex) {
        log(message, severity, ex);
        if (GBEnvironment.env().isLocalTest()) {
            return;
        }
        Looper mainLooper = Looper.getMainLooper();
        if (Thread.currentThread() == mainLooper.getThread()) {
            Toast.makeText(context, message, displayTime).show();
            return;
        }
        Runnable runnable = new Runnable() { // from class: id.icapps.savera.util.GB.1
            @Override // java.lang.Runnable
            public void run() {
                Toast.makeText(context, message, displayTime).show();
            }
        };
        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(runnable);
        } else {
            new Handler(mainLooper).post(runnable);
        }
    }

    public static void log(String message, int severity, Throwable ex) {
        switch (severity) {
            case 1:
                LOG.info(message, ex);
                return;
            case 2:
                LOG.warn(message, ex);
                return;
            case 3:
                LOG.error(message, ex);
                return;
            default:
                return;
        }
    }

    private static Notification createTransferNotification(String title, String text, boolean ongoing, int percentage, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID_TRANSFER).setTicker(title == null ? context.getString(C1661R.string.app_name) : title).setVisibility(1).setContentTitle(title == null ? context.getString(C1661R.string.app_name) : title).setStyle(new NotificationCompat.BigTextStyle().bigText(text)).setContentText(text).setContentIntent(pendingIntent).setOnlyAlertOnce(percentage > 0 && percentage < 100).setOngoing(ongoing);
        if (ongoing) {
            nb.setProgress(100, percentage, percentage == 0);
            nb.setSmallIcon(R.drawable.stat_sys_download);
        } else {
            nb.setProgress(0, 0, false);
            nb.setSmallIcon(R.drawable.stat_sys_download_done);
        }
        return nb.build();
    }

    public static void updateTransferNotification(String title, String text, boolean ongoing, int percentage, Context context) {
        if (percentage == 100) {
            removeNotification(4, context);
        } else {
            Notification notification = createTransferNotification(title, text, ongoing, percentage, context);
            notify(4, notification, context);
        }
    }

    private static Notification createInstallNotification(String text, boolean ongoing, int percentage, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID).setContentTitle(context.getString(C1661R.string.app_name)).setContentText(text).setTicker(text).setContentIntent(pendingIntent).setOngoing(ongoing);
        if (ongoing) {
            nb.setProgress(100, percentage, percentage == 0);
            nb.setSmallIcon(R.drawable.stat_sys_upload);
        } else {
            nb.setSmallIcon(R.drawable.stat_sys_upload_done);
        }
        return nb.build();
    }

    public static void updateInstallNotification(String text, boolean ongoing, int percentage, Context context) {
        Notification notification = createInstallNotification(text, ongoing, percentage, context);
        notify(2, notification, context);
    }

    private static Notification createBatteryLowNotification(String text, String bigText, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID_LOW_BATTERY).setContentTitle(context.getString(C1661R.string.notif_battery_low_title)).setContentText(text).setContentIntent(pendingIntent).setSmallIcon(C1661R.drawable.ic_notification_low_battery).setPriority(1).setOngoing(false);
        if (bigText != null) {
            nb.setStyle(new NotificationCompat.BigTextStyle().bigText(bigText));
        }
        return nb.build();
    }

    private static Notification createBatteryFullNotification(String text, String bigText, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID_FULL_BATTERY).setContentTitle(context.getString(C1661R.string.notif_battery_full_title)).setContentText(text).setContentIntent(pendingIntent).setSmallIcon(C1661R.drawable.ic_notification_full_battery).setPriority(1).setOngoing(false);
        if (bigText != null) {
            nb.setStyle(new NotificationCompat.BigTextStyle().bigText(bigText));
        }
        return nb.build();
    }

    public static void updateBatteryLowNotification(String text, String bigText, Context context) {
        if (GBEnvironment.env().isLocalTest()) {
            return;
        }
        Notification notification = createBatteryLowNotification(text, bigText, context);
        notify(3, notification, context);
    }

    public static void removeBatteryLowNotification(Context context) {
        removeNotification(3, context);
    }

    public static void updateBatteryFullNotification(String text, String bigText, Context context) {
        if (GBEnvironment.env().isLocalTest()) {
            return;
        }
        Notification notification = createBatteryFullNotification(text, bigText, context);
        notify(9, notification, context);
    }

    public static void removeBatteryFullNotification(Context context) {
        removeNotification(9, context);
    }

    public static Notification createExportFailedNotification(String text, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) SettingsActivity.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID).setContentTitle(context.getString(C1661R.string.notif_export_failed_title)).setContentText(text).setContentIntent(pendingIntent).setSmallIcon(C1661R.drawable.savera_img).setPriority(1).setOngoing(false);
        return nb.build();
    }

    public static void updateExportFailedNotification(String text, Context context) {
        if (GBEnvironment.env().isLocalTest()) {
            return;
        }
        Notification notification = createExportFailedNotification(text, context);
        notify(5, notification, context);
    }

    public static Notification createUploadFailedNotification(String text, Context context) {
        Intent notificationIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(context, 0, notificationIntent, 0, false);
        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setContentTitle("Sinkronisasi data tertunda").setContentText(text).setStyle(new NotificationCompat.BigTextStyle().bigText(text)).setTicker(text).setContentIntent(pendingIntent).setSmallIcon(C1661R.drawable.savera_img).setPriority(1).setOnlyAlertOnce(true).setAutoCancel(true).setOngoing(false);
        return nb.build();
    }

    public static void updateUploadFailedNotification(String text, Context context) {
        if (GBEnvironment.env().isLocalTest()) {
            return;
        }
        Notification notification = createUploadFailedNotification(text, context);
        notify(43, notification, context);
    }

    public static void removeUploadFailedNotification(Context context) {
        removeNotification(43, context);
    }

    public static void assertThat(boolean condition, String errorMessage) {
        if (!condition) {
            throw new AssertionError(errorMessage);
        }
    }

    public static void signalActivityDataFinish(GBDevice device) {
        Intent intent = new Intent(GBApplication.ACTION_NEW_DATA);
        intent.putExtra(GBDevice.EXTRA_DEVICE, device);
        LocalBroadcastManager.getInstance(GBApplication.getContext()).sendBroadcast(intent);
        if (!GBApplication.getPrefs().getBoolean("intent_api_broadcast_activity_sync", false)) {
            return;
        }
        LOG.info("Broadcasting activity sync finish");
        Intent activitySyncFinishIntent = new Intent(ACTION_ACTIVITY_SYNC);
        GBApplication.getContext().sendBroadcast(activitySyncFinishIntent);
    }

    public static boolean checkPermission(Context context, String permission) {
        return ActivityCompat.checkSelfPermission(context, permission) == 0;
    }
}
