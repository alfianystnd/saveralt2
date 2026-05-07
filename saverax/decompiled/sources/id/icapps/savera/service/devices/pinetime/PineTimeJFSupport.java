package id.icapps.savera.service.devices.pinetime;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.net.Uri;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import co.nstant.in.cbor.CborBuilder;
import co.nstant.in.cbor.CborEncoder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.pinetime.PineTimeActivitySampleProvider;
import id.icapps.savera.devices.pinetime.PineTimeDFUService;
import id.icapps.savera.devices.pinetime.PineTimeInstallHandler;
import id.icapps.savera.devices.pinetime.PineTimeJFConstants;
import id.icapps.savera.devices.pinetime.weather.WeatherData;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.PineTimeActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertNotificationProfile;
import id.icapps.savera.service.btle.profiles.alertnotification.NewAlert;
import id.icapps.savera.service.btle.profiles.alertnotification.OverflowStrategy;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuLogListener;
import no.nordicsemi.android.dfu.DfuProgressListener;
import no.nordicsemi.android.dfu.DfuProgressListenerAdapter;
import no.nordicsemi.android.dfu.DfuServiceController;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import no.nordicsemi.android.dfu.DfuServiceListenerHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;
import p010j$.util.Optional;

/* loaded from: classes5.dex */
public class PineTimeJFSupport extends AbstractBTLEDeviceSupport implements DfuLogListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PineTimeJFSupport.class);
    private final int CutNotificationTitleMinAt;
    private final int DAY_SECONDS;
    private final int MaxNotificationLength;
    private final int WEATHER_GRACE_TIME;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private final BatteryInfoProfile<PineTimeJFSupport> batteryInfoProfile;
    DfuServiceController controller;
    private final DeviceInfoProfile<PineTimeJFSupport> deviceInfoProfile;
    private int firmwareVersionMajor;
    private int firmwareVersionMinor;
    private int firmwareVersionPatch;
    PineTimeInstallHandler handler;
    String lastAlbum;
    String lastArtist;
    String lastTrack;
    private final DfuProgressListener progressListener;
    private int quarantinedSteps;
    private final GBDeviceEventVersionInfo versionCmd;

    public PineTimeJFSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.MaxNotificationLength = 100;
        this.CutNotificationTitleMinAt = 25;
        this.firmwareVersionMajor = 0;
        this.firmwareVersionMinor = 0;
        this.firmwareVersionPatch = 0;
        this.DAY_SECONDS = 86400;
        this.quarantinedSteps = 0;
        this.WEATHER_GRACE_TIME = 10;
        this.progressListener = new DfuProgressListenerAdapter() { // from class: id.icapps.savera.service.devices.pinetime.PineTimeJFSupport.1
            private final LocalBroadcastManager manager;

            {
                this.manager = LocalBroadcastManager.getInstance(PineTimeJFSupport.this.getContext());
            }

            public void setIndeterminate(boolean indeterminate) {
                this.manager.sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_BAR).putExtra(C2505GB.PROGRESS_BAR_INDETERMINATE, indeterminate));
            }

            public void setProgress(int progress) {
                this.manager.sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_BAR).putExtra("progress", progress));
            }

            public void setProgressText(String progressText) {
                this.manager.sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_TEXT).putExtra(C2505GB.DISPLAY_MESSAGE_MESSAGE, progressText));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDeviceConnecting(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_connecting));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDeviceConnected(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_connected));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onEnablingDfuMode(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_starting));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDfuProcessStarting(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_starting));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDfuProcessStarted(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_started));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDeviceDisconnecting(String mac) {
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_disconnecting));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDeviceDisconnected(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_disconnected));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDfuCompleted(String mac) {
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_completed));
                setIndeterminate(false);
                setProgress(100);
                PineTimeJFSupport.this.handler = null;
                PineTimeJFSupport.this.controller = null;
                DfuServiceListenerHelper.unregisterProgressListener(PineTimeJFSupport.this.getContext(), PineTimeJFSupport.this.progressListener);
                PineTimeJFSupport.this.gbDevice.unsetBusyTask();
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onFirmwareValidating(String mac) {
                setIndeterminate(true);
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_validating));
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onDfuAborted(String mac) {
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_aborted));
                PineTimeJFSupport.this.gbDevice.unsetBusyTask();
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onError(String mac, int error, int errorType, String message) {
                setProgressText(PineTimeJFSupport.this.getContext().getString(C1661R.string.devicestatus_upload_failed));
                PineTimeJFSupport.this.gbDevice.unsetBusyTask();
            }

            @Override // no.nordicsemi.android.dfu.DfuProgressListenerAdapter, no.nordicsemi.android.dfu.DfuProgressListener
            public void onProgressChanged(String mac, int percent, float speed, float averageSpeed, int segment, int totalSegments) {
                setProgress(percent);
                setIndeterminate(false);
                setProgressText(String.format(Locale.ENGLISH, PineTimeJFSupport.this.getContext().getString(C1661R.string.firmware_update_progress), Integer.valueOf(percent), Float.valueOf(speed), Float.valueOf(averageSpeed), Integer.valueOf(segment), Integer.valueOf(totalSegments)));
            }
        };
        addSupportedService(GattService.UUID_SERVICE_ALERT_NOTIFICATION);
        addSupportedService(GattService.UUID_SERVICE_CURRENT_TIME);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_MUSIC_CONTROL);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_WEATHER);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_SIMPLE_WEATHER);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_NAVIGATION);
        addSupportedService(PineTimeJFConstants.UUID_CHARACTERISTIC_ALERT_NOTIFICATION_EVENT);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_MOTION);
        addSupportedService(PineTimeJFConstants.UUID_SERVICE_HEART_RATE);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.pinetime.PineTimeJFSupport.2
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String action = intent.getAction();
                if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(action)) {
                    PineTimeJFSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                } else if (BatteryInfoProfile.ACTION_BATTERY_INFO.equals(action)) {
                    PineTimeJFSupport.this.handleBatteryInfo((BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO));
                }
            }
        };
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
        AlertNotificationProfile<PineTimeJFSupport> alertNotificationProfile = new AlertNotificationProfile<>(this);
        addSupportedProfile(alertNotificationProfile);
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(mListener);
        addSupportedProfile(this.batteryInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBatteryInfo(BatteryInfo info) {
        this.batteryCmd.level = (short) info.getPercentCharged();
        handleGBDeviceEvent(this.batteryCmd);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        String message;
        TransactionBuilder builder = new TransactionBuilder("notification");
        String source = null;
        String bodyOrSubject = StringUtils.getFirstOf(notificationSpec.body, notificationSpec.subject);
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        if (!StringUtils.isNullOrEmpty(notificationSpec.sourceName)) {
            source = notificationSpec.sourceName;
        } else if (notificationSpec.type == NotificationType.GENERIC_SMS) {
            source = getContext().getString(C1661R.string.pref_title_notifications_sms);
        }
        if (bodyOrSubject.length() > 0) {
            if (isFirmwareAtLeastVersion0_15()) {
                if (!GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_PREFIX_NOTIFICATION_WITH_APP, true)) {
                    source = null;
                }
                int cutLength = Math.max(25, (97 - bodyOrSubject.length()) - (source != null ? source.length() + 2 : 0));
                if (cutLength < senderOrTitle.length() - 1) {
                    while (cutLength > 0 && senderOrTitle.charAt(cutLength - 1) == ' ') {
                        cutLength--;
                    }
                    senderOrTitle = senderOrTitle.substring(0, cutLength) + ">";
                }
                message = ((Object) StringUtils.join(": ", source, senderOrTitle)) + "\u0000" + bodyOrSubject;
            } else {
                message = bodyOrSubject;
            }
        } else if (isFirmwareAtLeastVersion0_15()) {
            message = (source != null ? source : "") + "\u0000" + senderOrTitle;
        } else {
            message = senderOrTitle;
        }
        NewAlert alert = new NewAlert(AlertCategory.CustomHuami, 1, message);
        AlertNotificationProfile<?> profile = new AlertNotificationProfile<>(this);
        profile.setMaxLength(100);
        profile.newAlert(builder, alert, OverflowStrategy.TRUNCATE);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        String iconname;
        TransactionBuilder builder = new TransactionBuilder("navigation info");
        if (navigationInfoSpec.instruction == null) {
            navigationInfoSpec.instruction = "";
        }
        if (navigationInfoSpec.distanceToTurn == null) {
            navigationInfoSpec.distanceToTurn = "";
        }
        safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_NAVIGATION_NARRATIVE, navigationInfoSpec.instruction.getBytes(StandardCharsets.UTF_8));
        safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_NAVIGATION_MAN_DISTANCE, navigationInfoSpec.distanceToTurn.getBytes(StandardCharsets.UTF_8));
        switch (navigationInfoSpec.nextAction) {
            case 1:
                iconname = "continue";
                break;
            case 2:
                iconname = "turn-left";
                break;
            case 3:
                iconname = "turn-slight-left";
                break;
            case 4:
                iconname = "turn-sharp-left";
                break;
            case 5:
                iconname = "turn-right";
                break;
            case 6:
                iconname = "turn-slight-right";
                break;
            case 7:
                iconname = "turn-sharp-right";
                break;
            case 8:
                iconname = "continue-left";
                break;
            case 9:
                iconname = "continue-right";
                break;
            case 10:
            case 11:
                iconname = "uturn";
                break;
            case 12:
                iconname = "close";
                break;
            case 13:
                iconname = "roundabout-right";
                break;
            case 14:
                iconname = "roundabout-left";
                break;
            default:
                iconname = "invalid";
                break;
        }
        safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_NAVIGATION_FLAGS, iconname.getBytes(StandardCharsets.UTF_8));
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        GregorianCalendar now = BLETypeConversions.createCalendar();
        byte[] bytesCurrentTime = BLETypeConversions.calendarToCurrentTime(now, 0);
        byte[] bytesLocalTime = BLETypeConversions.calendarToLocalTime(now);
        TransactionBuilder builder = new TransactionBuilder("set time");
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_CURRENT_TIME), bytesCurrentTime);
        builder.write(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_LOCAL_TIME), bytesLocalTime);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        String message;
        if (callSpec.command == 2) {
            TransactionBuilder builder = new TransactionBuilder("incomingcall");
            if (isFirmwareAtLeastVersion0_15() && callSpec.sourceName != null) {
                message = 1 + callSpec.sourceName + "\u0000" + callSpec.name;
            } else {
                message = 1 + callSpec.name;
            }
            NewAlert alert = new NewAlert(AlertCategory.IncomingCall, 1, message);
            AlertNotificationProfile<?> profile = new AlertNotificationProfile<>(this);
            profile.setMaxLength(100);
            profile.newAlert(builder, alert, OverflowStrategy.TRUNCATE);
            builder.queue(getQueue());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        try {
            this.handler = new PineTimeInstallHandler(uri, getContext());
            if (this.handler.isValid()) {
                this.gbDevice.setBusyTask("firmware upgrade");
                DfuServiceInitiator starter = new DfuServiceInitiator(getDevice().getAddress()).setDeviceName(getDevice().getName()).setKeepBond(true).setForeground(false).setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(false).disableMtuRequest().setZip(uri);
                this.controller = starter.start(getContext(), PineTimeDFUService.class);
                DfuServiceListenerHelper.registerProgressListener(getContext(), this.progressListener);
                DfuServiceListenerHelper.registerLogListener(getContext(), this);
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_BAR).putExtra(C2505GB.PROGRESS_BAR_INDETERMINATE, true));
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_TEXT).putExtra(C2505GB.DISPLAY_MESSAGE_MESSAGE, getContext().getString(C1661R.string.devicestatus_upload_starting)));
            } else {
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_TEXT).putExtra(C2505GB.DISPLAY_MESSAGE_MESSAGE, getContext().getString(C1661R.string.fwinstaller_firmware_not_compatible_to_device)));
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), getContext().getString(C1661R.string.updatefirmwareoperation_write_failed) + ":" + ex.getMessage(), 1, 3, ex);
            if (this.gbDevice.isBusy() && this.gbDevice.getBusyTask().equals("firmware upgrade")) {
                this.gbDevice.unsetBusyTask();
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        CallSpec callSpec = new CallSpec();
        callSpec.command = start ? 2 : 6;
        callSpec.name = GBApplication.DATABASE_NAME;
        onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        requestDeviceInfo(builder);
        if (GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            onSetTime();
        }
        setWorldClocks();
        builder.notify(getCharacteristic(PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_EVENT), true);
        BluetoothGattCharacteristic alertNotificationEventCharacteristic = getCharacteristic(PineTimeJFConstants.UUID_CHARACTERISTIC_ALERT_NOTIFICATION_EVENT);
        if (alertNotificationEventCharacteristic != null) {
            builder.notify(alertNotificationEventCharacteristic, true);
        }
        if (getSupportedServices().contains(PineTimeJFConstants.UUID_SERVICE_MOTION)) {
            builder.notify(getCharacteristic(PineTimeJFConstants.UUID_CHARACTERISTIC_MOTION_STEP_COUNT), true);
        }
        builder.notify(getCharacteristic(PineTimeJFConstants.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT), true);
        setInitialized(builder);
        this.batteryInfoProfile.requestBatteryInfo(builder);
        this.batteryInfoProfile.enableNotify(builder, true);
        builder.requestMtu(256);
        return builder;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        try {
            TransactionBuilder builder = performInitialized("send playback info");
            if (musicSpec.album != null && !musicSpec.album.equals(this.lastAlbum)) {
                this.lastAlbum = musicSpec.album;
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_ALBUM, musicSpec.album.getBytes());
            }
            if (musicSpec.track != null && !musicSpec.track.equals(this.lastTrack)) {
                this.lastTrack = musicSpec.track;
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_TRACK, musicSpec.track.getBytes());
            }
            if (musicSpec.artist != null && !musicSpec.artist.equals(this.lastArtist)) {
                this.lastArtist = musicSpec.artist;
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_ARTIST, musicSpec.artist.getBytes());
            }
            if (musicSpec.duration != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_LENGTH_TOTAL, intToBytes(musicSpec.duration));
            }
            if (musicSpec.trackNr != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_TRACK_NUMBER, intToBytes(musicSpec.trackNr));
            }
            if (musicSpec.trackCount != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_TRACK_TOTAL, intToBytes(musicSpec.trackCount));
            }
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Error sending music info", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        try {
            TransactionBuilder builder = performInitialized("send playback state");
            if (stateSpec.state != -1) {
                byte[] state = new byte[1];
                if (stateSpec.state == 0) {
                    state[0] = 1;
                }
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_STATUS, state);
            }
            if (stateSpec.playRate != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_PLAYBACK_SPEED, intToBytes(stateSpec.playRate));
            }
            if (stateSpec.position != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_POSITION, intToBytes(stateSpec.position));
            }
            if (stateSpec.repeat != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_REPEAT, intToBytes(stateSpec.repeat));
            }
            if (stateSpec.shuffle != -1) {
                safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_SHUFFLE, intToBytes(stateSpec.repeat));
            }
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Error sending music state", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        if (super.onCharacteristicRead(gatt, characteristic, status)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        LOG.info("Unhandled characteristic read: " + characteristicUUID);
        return false;
    }

    private int getUtcOffset(WorldClock clock) {
        int offsetMillisTimezone = DesugarTimeZone.getTimeZone(clock.getTimeZoneId()).getRawOffset();
        return offsetMillisTimezone / 900000;
    }

    private void sendWorldClocks(List<? extends WorldClock> clocks) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        if (coordinator.getWorldClocksSlotCount() == 0) {
            return;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            for (WorldClock clock : clocks) {
                int utcOffsetInQuarterHours = getUtcOffset(clock);
                baos.write(utcOffsetInQuarterHours);
                baos.write(clock.getLabel().getBytes());
                baos.write(0);
                while (baos.size() % 10 != 0) {
                    baos.write(0);
                }
            }
            while (baos.size() < coordinator.getWorldClocksSlotCount() * 10) {
                baos.write(-128);
                baos.write(new byte[9]);
            }
            TransactionBuilder builder = new TransactionBuilder("set world clocks");
            builder.write(getCharacteristic(PineTimeJFConstants.UUID_CHARACTERISTIC_WORLD_TIME), baos.toByteArray());
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.error("Error sending world clocks", (Throwable) e);
        }
    }

    private void setWorldClocks() {
        List<? extends WorldClock> clocks = DBHelper.getWorldClocks(this.gbDevice);
        sendWorldClocks(clocks);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        sendWorldClocks(clocks);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        if (characteristicUUID.equals(PineTimeJFConstants.UUID_CHARACTERISTICS_MUSIC_EVENT)) {
            byte[] value = characteristic.getValue();
            GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
            switch (value[0]) {
                case 0:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                    break;
                case 1:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                    break;
                case 2:
                default:
                    return false;
                case 3:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                    break;
                case 4:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                    break;
                case 5:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                    break;
                case 6:
                    deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                    break;
            }
            evaluateGBDeviceEvent(deviceEventMusicControl);
            return true;
        }
        if (characteristicUUID.equals(PineTimeJFConstants.UUID_CHARACTERISTIC_ALERT_NOTIFICATION_EVENT)) {
            byte[] value2 = characteristic.getValue();
            GBDeviceEventCallControl deviceEventCallControl = new GBDeviceEventCallControl();
            switch (value2[0]) {
                case 0:
                    deviceEventCallControl.event = GBDeviceEventCallControl.Event.REJECT;
                    break;
                case 1:
                    deviceEventCallControl.event = GBDeviceEventCallControl.Event.ACCEPT;
                    break;
                case 2:
                    deviceEventCallControl.event = GBDeviceEventCallControl.Event.IGNORE;
                    break;
                default:
                    return false;
            }
            evaluateGBDeviceEvent(deviceEventCallControl);
            return true;
        }
        if (characteristicUUID.equals(PineTimeJFConstants.UUID_CHARACTERISTIC_MOTION_STEP_COUNT)) {
            int steps = BLETypeConversions.toUint32(characteristic.getValue());
            if (LOG.isDebugEnabled()) {
                LOG.debug("onCharacteristicChanged: MotionService:Steps=" + steps);
            }
            onReceiveStepsSample(steps);
            return true;
        }
        if (characteristicUUID.equals(PineTimeJFConstants.UUID_CHARACTERISTIC_HEART_RATE_MEASUREMENT)) {
            int heartrate = PineTimeJFSupport$$ExternalSyntheticBackport0.m628m(characteristic.getValue()[1]);
            if (LOG.isDebugEnabled()) {
                LOG.debug("onCharacteristicChanged: HeartRateMeasurement:HeartRate=" + heartrate);
            }
            onReceiveHeartRateMeasurement(heartrate);
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return false;
    }

    private void onSendWeatherCBOR(WeatherSpec weatherSpec) {
        if (weatherSpec.location != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Location.value).put("Location", weatherSpec.location).put("Altitude", 0L).put("Latitude", 0L).put("Longitude", 0L).end().build());
            } catch (Exception e) {
                LOG.warn(String.valueOf(e));
            }
            byte[] encodedBytes = baos.toByteArray();
            TransactionBuilder builder = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes);
            builder.queue(getQueue());
        }
        String str = weatherSpec.currentCondition;
        if (weatherSpec.currentHumidity > 0) {
            ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos2).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Humidity.value).put("Humidity", weatherSpec.currentHumidity).end().build());
            } catch (Exception e2) {
                LOG.warn(String.valueOf(e2));
            }
            byte[] encodedBytes2 = baos2.toByteArray();
            TransactionBuilder builder2 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder2, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes2);
            builder2.queue(getQueue());
        }
        if (weatherSpec.currentTemp >= -273.15d) {
            ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos3).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Temperature.value).put("Temperature", (int) ((weatherSpec.currentTemp - 273.15d) * 100.0d)).put("DewPoint", -32768L).end().build());
            } catch (Exception e3) {
                LOG.warn(String.valueOf(e3));
            }
            byte[] encodedBytes3 = baos3.toByteArray();
            TransactionBuilder builder3 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder3, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes3);
            builder3.queue(getQueue());
        }
        if (weatherSpec.windSpeed != 0.0f) {
            ByteArrayOutputStream baos4 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos4).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Wind.value).put("SpeedMin", (int) (((weatherSpec.windSpeed / 60.0f) / 60.0f) * 1000.0f)).put("SpeedMax", (int) (((weatherSpec.windSpeed / 60.0f) / 60.0f) * 1000.0f)).put("DirectionMin", (int) (weatherSpec.windDirection * 0.71d)).put("DirectionMax", (int) (weatherSpec.windDirection * 0.71d)).end().build());
            } catch (Exception e4) {
                LOG.warn(String.valueOf(e4));
            }
            byte[] encodedBytes4 = baos4.toByteArray();
            TransactionBuilder builder4 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder4, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes4);
            builder4.queue(getQueue());
        }
        if (WeatherData.mapOpenWeatherConditionToPineTimePrecipitation(weatherSpec.currentConditionCode) != WeatherData.PrecipitationType.Length) {
            ByteArrayOutputStream baos5 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos5).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Precipitation.value).put("Type", WeatherData.mapOpenWeatherConditionToPineTimePrecipitation(weatherSpec.currentConditionCode).value).put("Amount", 0L).end().build());
            } catch (Exception e5) {
                LOG.warn(String.valueOf(e5));
            }
            byte[] encodedBytes5 = baos5.toByteArray();
            TransactionBuilder builder5 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder5, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes5);
            builder5.queue(getQueue());
        }
        if (WeatherData.mapOpenWeatherConditionToPineTimeObscuration(weatherSpec.currentConditionCode) != WeatherData.ObscurationType.Length) {
            ByteArrayOutputStream baos6 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos6).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Obscuration.value).put("Type", WeatherData.mapOpenWeatherConditionToPineTimeObscuration(weatherSpec.currentConditionCode).value).put("Amount", 65535L).end().build());
            } catch (Exception e6) {
                LOG.warn(String.valueOf(e6));
            }
            byte[] encodedBytes6 = baos6.toByteArray();
            TransactionBuilder builder6 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder6, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes6);
            builder6.queue(getQueue());
        }
        if (WeatherData.mapOpenWeatherConditionToPineTimeSpecial(weatherSpec.currentConditionCode) != WeatherData.SpecialType.Length) {
            ByteArrayOutputStream baos7 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos7).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Special.value).put("Type", WeatherData.mapOpenWeatherConditionToPineTimeSpecial(weatherSpec.currentConditionCode).value).end().build());
            } catch (Exception e7) {
                LOG.warn(String.valueOf(e7));
            }
            byte[] encodedBytes7 = baos7.toByteArray();
            TransactionBuilder builder7 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder7, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes7);
            builder7.queue(getQueue());
        }
        if (WeatherData.mapOpenWeatherConditionToCloudCover(weatherSpec.currentConditionCode) != -1) {
            ByteArrayOutputStream baos8 = new ByteArrayOutputStream();
            try {
                new CborEncoder(baos8).encode(new CborBuilder().startMap().put("Timestamp", System.currentTimeMillis() / 1000).put("Expires", 3610L).put("EventType", WeatherData.EventType.Clouds.value).put("Amount", WeatherData.mapOpenWeatherConditionToCloudCover(weatherSpec.currentConditionCode)).end().build());
            } catch (Exception e8) {
                LOG.warn(String.valueOf(e8));
            }
            byte[] encodedBytes8 = baos8.toByteArray();
            TransactionBuilder builder8 = createTransactionBuilder("WeatherData");
            safeWriteToCharacteristic(builder8, PineTimeJFConstants.UUID_CHARACTERISTIC_WEATHER_DATA, encodedBytes8);
            builder8.queue(getQueue());
        }
        LOG.debug("Wrote weather data");
    }

    private void onSendWeatherSimple(WeatherSpec weatherSpec) {
        long timestampLocal = weatherSpec.timestamp + (Calendar.getInstance().getTimeZone().getOffset(Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC")).getTimeInMillis()) / 1000);
        ByteBuffer currentPacket = ByteBuffer.allocate(49).order(ByteOrder.LITTLE_ENDIAN);
        currentPacket.putLong(2, timestampLocal);
        currentPacket.putShort(10, (short) ((weatherSpec.currentTemp - 273.15d) * 100.0d));
        currentPacket.putShort(12, (short) ((weatherSpec.todayMinTemp - 273.15d) * 100.0d));
        currentPacket.putShort(14, (short) ((weatherSpec.todayMaxTemp - 273.15d) * 100.0d));
        if (weatherSpec.location != null) {
            byte[] locationBytes = StringUtils.truncateToBytes(weatherSpec.location, 32);
            for (int i = 0; i < locationBytes.length; i++) {
                currentPacket.put(i + 16, locationBytes[i]);
            }
        }
        currentPacket.put(48, WeatherData.mapOpenWeatherConditionToPineTimeCondition(weatherSpec.currentConditionCode).value);
        TransactionBuilder currentBuilder = createTransactionBuilder("SimpleWeatherData");
        safeWriteToCharacteristic(currentBuilder, PineTimeJFConstants.UUID_CHARACTERISTIC_SIMPLE_WEATHER_DATA, currentPacket.array());
        currentBuilder.queue(getQueue());
        if (weatherSpec.forecasts == null) {
            return;
        }
        ByteBuffer forecastPacket = ByteBuffer.allocate(36).order(ByteOrder.LITTLE_ENDIAN);
        forecastPacket.put(0, (byte) 1);
        forecastPacket.putLong(2, timestampLocal);
        byte nbDays = (byte) Math.min(weatherSpec.forecasts.size(), 5);
        forecastPacket.put(10, nbDays);
        int i2 = 0;
        while (i2 < nbDays) {
            forecastPacket.putShort((i2 * 5) + 11, (short) ((weatherSpec.forecasts.get(i2).minTemp - 273.15d) * 100.0d));
            forecastPacket.putShort((i2 * 5) + 11 + 2, (short) ((weatherSpec.forecasts.get(i2).maxTemp - 273.15d) * 100.0d));
            forecastPacket.put((i2 * 5) + 11 + 4, WeatherData.mapOpenWeatherConditionToPineTimeCondition(weatherSpec.forecasts.get(i2).conditionCode).value);
            i2++;
            currentPacket = currentPacket;
            timestampLocal = timestampLocal;
        }
        TransactionBuilder forecastBuilder = createTransactionBuilder("SimpleWeatherData");
        safeWriteToCharacteristic(forecastBuilder, PineTimeJFConstants.UUID_CHARACTERISTIC_SIMPLE_WEATHER_DATA, forecastPacket.array());
        forecastBuilder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        if (this.firmwareVersionMajor >= 1) {
            if (this.firmwareVersionMajor == 1 && this.firmwareVersionMinor <= 7) {
                return;
            }
            if (this.firmwareVersionMajor == 1 && this.firmwareVersionMinor <= 13) {
                onSendWeatherCBOR(weatherSpec);
            } else {
                onSendWeatherSimple(weatherSpec);
            }
        }
    }

    private static byte[] intToBytes(int source) {
        return ByteBuffer.allocate(4).putInt(source).array();
    }

    private void safeWriteToCharacteristic(TransactionBuilder builder, UUID uuid, byte[] data) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(uuid);
        if (characteristic != null && (characteristic.getProperties() & 8) > 0) {
            builder.write(characteristic, data);
        } else {
            LOG.warn("Tried to write to a characteristic that did not exist or was not writable!");
        }
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    private void requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        if (this.versionCmd.fwVersion != null && !this.versionCmd.fwVersion.isEmpty()) {
            String[] tokens = org.apache.commons.lang3.StringUtils.split(this.versionCmd.fwVersion, ".");
            if (tokens.length == 3) {
                this.firmwareVersionMajor = Integer.parseInt(tokens[0]);
                this.firmwareVersionMinor = Integer.parseInt(tokens[1]);
                this.firmwareVersionPatch = Integer.parseInt(tokens[2]);
            }
        }
        handleGBDeviceEvent(this.versionCmd);
    }

    private boolean isFirmwareAtLeastVersion0_15() {
        return this.firmwareVersionMajor > 0 || this.firmwareVersionMinor >= 15;
    }

    @Override // no.nordicsemi.android.dfu.DfuLogListener
    public void onLogEvent(String deviceAddress, int level, String message) {
        LOG.debug(message);
    }

    private void onReceiveStepsSample(int steps) {
        onReceiveStepsSample((int) (Calendar.getInstance().getTimeInMillis() / 1000), steps);
    }

    private void onReceiveStepsSample(int timeStamp, int steps) {
        PineTimeActivitySample sample = new PineTimeActivitySample();
        int dayStepCount = getStepsOnDay(timeStamp);
        int prevoiusDayStepCount = getStepsOnDay(timeStamp - 86400);
        int diff = steps - dayStepCount;
        logDebug(String.format("onReceiveStepsSample: \ndayStepCount=%d, \nsteps=%d, \ndiff=%d, \nprevoiusDayStepCount=%d, ", Integer.valueOf(dayStepCount), Integer.valueOf(steps), Integer.valueOf(diff), Integer.valueOf(prevoiusDayStepCount)));
        if (dayStepCount == 0) {
            if (this.quarantinedSteps == 0 && steps > 0) {
                logDebug("ignoring " + diff + " steps: ignore the first sync of the day as it could be outstanding values from the previous day");
                this.quarantinedSteps = steps;
                return;
            } else if (this.quarantinedSteps > 0 && steps == 0) {
                logDebug("dropp " + this.quarantinedSteps + " outstanding steps: those looks like outstanding values from the previous day");
                this.quarantinedSteps = 0;
            } else {
                logDebug("reset " + this.quarantinedSteps + " quarantined steps...");
                this.quarantinedSteps = 0;
            }
        }
        if (diff > 0) {
            logDebug("adding " + diff + " steps");
            sample.setSteps(diff);
            sample.setTimestamp(timeStamp);
            sample.setRawKind(ActivityKind.UNKNOWN.getCode());
            addGBActivitySample(sample);
            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", sample.getTimestamp());
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
            return;
        }
        logDebug("ignoring " + diff + " steps");
    }

    private void onReceiveHeartRateMeasurement(int heartrate) {
        onReceiveHeartRateMeasurement((int) (Calendar.getInstance().getTimeInMillis() / 1000), heartrate);
    }

    private void onReceiveHeartRateMeasurement(int timeStamp, int heartrate) {
        PineTimeActivitySample sample = new PineTimeActivitySample();
        logDebug(String.format("onReceiveHeartRateMeasurement: \nheartrate=%d", Integer.valueOf(heartrate)));
        if (heartrate > 0) {
            sample.setHeartRate(heartrate);
            sample.setTimestamp(timeStamp);
            sample.setRawKind(ActivityKind.UNKNOWN.getCode());
            addGBActivitySample(sample);
            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", sample.getTimestamp());
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
            return;
        }
        logDebug("ignoring heartrate of 0");
    }

    private int getStepsOnDay(int timeStamp) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Calendar dayStart = Calendar.getInstance();
                Calendar dayEnd = Calendar.getInstance();
                getDayStartEnd(timeStamp, dayStart, dayEnd);
                PineTimeActivitySampleProvider provider = new PineTimeActivitySampleProvider(getDevice(), dbHandler.getDaoSession());
                List<PineTimeActivitySample> samples = provider.getAllActivitySamples((int) (dayStart.getTimeInMillis() / 1000), (int) (dayEnd.getTimeInMillis() / 1000));
                int totalSteps = 0;
                for (PineTimeActivitySample sample : samples) {
                    totalSteps += sample.getSteps();
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
                return totalSteps;
            } finally {
            }
        } catch (Exception ex) {
            LOG.error(ex.getMessage());
            return 0;
        }
    }

    private void getDayStartEnd(int timeStampUtc, Calendar start, Calendar end) {
        int timeOffsetToUtc = Calendar.getInstance().getTimeZone().getOffset(Calendar.getInstance(DesugarTimeZone.getTimeZone("UTC")).getTimeInMillis()) / 1000;
        int timeStampLocal = timeStampUtc + timeOffsetToUtc;
        int timeStampStartUtc = (timeStampLocal / 86400) * 86400;
        int timeStampEndUtc = (86400 + timeStampStartUtc) - 1;
        start.setTimeInMillis((timeStampStartUtc - timeOffsetToUtc) * 1000);
        end.setTimeInMillis((timeStampEndUtc - timeOffsetToUtc) * 1000);
        Calendar calTimeStamp = new GregorianCalendar();
        calTimeStamp.setTimeInMillis(timeStampUtc * 1000);
        logDebug(String.format("getDayStartEnd: \ntimeStamp=%d (%s), \ntimeStampStartUtc=%d (-offset=%s), \ntimeStampEndUtc=%d (-offset=%s)", Integer.valueOf(timeStampUtc), calTimeStamp.getTime(), Integer.valueOf(timeStampStartUtc), start.getTime(), Integer.valueOf(timeStampEndUtc), end.getTime()));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<id.icapps.savera.entities.PineTimeActivitySample> */
    private void addGBActivitySamples(PineTimeActivitySample[] samples) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                PineTimeActivitySampleProvider provider = new PineTimeActivitySampleProvider(getDevice(), dbHandler.getDaoSession());
                for (PineTimeActivitySample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                    sample.setProvider(provider);
                    sample.setRawIntensity(-1);
                    Optional<PineTimeActivitySample> sampleForTimestamp = provider.getSampleForTimestamp(sample.getTimestamp());
                    if (sampleForTimestamp.isPresent()) {
                        sample.setHeartRate(Math.max(sample.getHeartRate(), sampleForTimestamp.get().getHeartRate()));
                        sample.setSteps(Math.max(sample.getSteps(), sampleForTimestamp.get().getSteps()));
                    }
                    provider.addGBActivitySample(sample);
                }
                C2505GB.signalActivityDataFinish(getDevice());
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving samples: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
            LOG.error(ex.getMessage());
        }
    }

    private void addGBActivitySample(PineTimeActivitySample sample) {
        addGBActivitySamples(new PineTimeActivitySample[]{sample});
    }

    private void logDebug(String logMessage) {
        logDebug(logMessage, logMessage);
    }

    private void logDebug(String logMessage, String toastMessage) {
        LOG.debug(logMessage);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
