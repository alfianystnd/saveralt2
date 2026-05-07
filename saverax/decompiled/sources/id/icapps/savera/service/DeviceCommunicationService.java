package id.icapps.savera.service;

import android.app.ActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.externalevents.AlarmClockReceiver;
import id.icapps.savera.externalevents.AlarmReceiver;
import id.icapps.savera.externalevents.BluetoothConnectReceiver;
import id.icapps.savera.externalevents.BluetoothPairingRequestReceiver;
import id.icapps.savera.externalevents.CMWeatherReceiver;
import id.icapps.savera.externalevents.CalendarReceiver;
import id.icapps.savera.externalevents.DeviceSettingsReceiver;
import id.icapps.savera.externalevents.GenericWeatherReceiver;
import id.icapps.savera.externalevents.IntentApiReceiver;
import id.icapps.savera.externalevents.LineageOsWeatherReceiver;
import id.icapps.savera.externalevents.MusicPlaybackReceiver;
import id.icapps.savera.externalevents.OmniJawsObserver;
import id.icapps.savera.externalevents.OsmandEventReceiver;
import id.icapps.savera.externalevents.PebbleReceiver;
import id.icapps.savera.externalevents.PhoneCallReceiver;
import id.icapps.savera.externalevents.SMSReceiver;
import id.icapps.savera.externalevents.SilentModeReceiver;
import id.icapps.savera.externalevents.TimeChangeReceiver;
import id.icapps.savera.externalevents.TinyWeatherForecastGermanyReceiver;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.externalevents.sleepasandroid.SleepAsAndroidReceiver;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceService;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.service.btle.BLEScanService;
import id.icapps.savera.service.receivers.AutoConnectIntervalReceiver;
import id.icapps.savera.service.receivers.GBAutoFetchReceiver;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.EmojiConverter;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.language.LanguageUtils;
import id.icapps.savera.util.language.Transliterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.text.Typography;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class DeviceCommunicationService extends Service implements SharedPreferences.OnSharedPreferenceChangeListener {
    private DeviceSupportFactory mFactory;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceCommunicationService.class);
    private static DeviceSupportFactory DEVICE_SUPPORT_FACTORY = null;
    private final ArrayList<DeviceStruct> deviceStructs = new ArrayList<>(1);
    private final HashMap<String, ArrayList<Intent>> cachedNotifications = new HashMap<>();
    private PhoneCallReceiver mPhoneCallReceiver = null;
    private SMSReceiver mSMSReceiver = null;
    private PebbleReceiver mPebbleReceiver = null;
    private MusicPlaybackReceiver mMusicPlaybackReceiver = null;
    private TimeChangeReceiver mTimeChangeReceiver = null;
    private BluetoothConnectReceiver mBlueToothConnectReceiver = null;
    private BluetoothPairingRequestReceiver mBlueToothPairingRequestReceiver = null;
    private AlarmClockReceiver mAlarmClockReceiver = null;
    private SilentModeReceiver mSilentModeReceiver = null;
    private GBAutoFetchReceiver mGBAutoFetchReceiver = null;
    private AutoConnectIntervalReceiver mAutoConnectInvervalReceiver = null;
    private AlarmReceiver mAlarmReceiver = null;
    private final List<CalendarReceiver> mCalendarReceiver = new ArrayList();
    private CMWeatherReceiver mCMWeatherReceiver = null;
    private LineageOsWeatherReceiver mLineageOsWeatherReceiver = null;
    private TinyWeatherForecastGermanyReceiver mTinyWeatherForecastGermanyReceiver = null;
    private GenericWeatherReceiver mGenericWeatherReceiver = null;
    private OmniJawsObserver mOmniJawsObserver = null;
    private final DeviceSettingsReceiver deviceSettingsReceiver = new DeviceSettingsReceiver();
    private final IntentApiReceiver intentApiReceiver = new IntentApiReceiver();
    private GBLocationService locationService = null;
    private OsmandEventReceiver mOsmandAidlHelper = null;
    private SleepAsAndroidReceiver mSleepAsAndroidReceiver = null;
    private HashMap<String, Long> deviceLastScannedTimestamps = new HashMap<>();
    private final String[] mMusicActions = {"com.android.music.metachanged", "com.android.music.playstatechanged", "com.android.music.queuechanged", "com.android.music.playbackcomplete", "net.sourceforge.subsonic.androidapp.EVENT_META_CHANGED", "com.maxmpz.audioplayer.TPOS_SYNC", "com.maxmpz.audioplayer.STATUS_CHANGED", "com.maxmpz.audioplayer.PLAYING_MODE_CHANGED", "com.spotify.music.metadatachanged", "com.spotify.music.playbackstatechanged"};
    private final int NOTIFICATIONS_CACHE_MAX = 10;
    private boolean allowBluetoothIntentApi = false;
    private boolean reconnectViaScan = false;
    private final String API_LEGACY_COMMAND_BLUETOOTH_CONNECT = "id.icapps.savera.BLUETOOTH_CONNECT";
    private final String API_LEGACY_COMMAND_BLUETOOTH_DISCONNECT = "id.icapps.savera.BLUETOOTH_DISCONNECT";
    private final String API_LEGACY_ACTION_DEVICE_CONNECTED = "id.icapps.savera.BLUETOOTH_CONNECTED";
    private final String API_LEGACY_ACTION_DEVICE_SCANNED = "id.icapps.savera.BLUETOOTH_SCANNED";
    BroadcastReceiver bluetoothCommandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.DeviceCommunicationService.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            if (!DeviceCommunicationService.this.allowBluetoothIntentApi) {
                C2505GB.log("Connection API not allowed in settings", 3, null);
                return;
            }
            Bundle extras = intent.getExtras();
            if (extras == null) {
                C2505GB.log("no extras provided in Intent", 3, null);
                return;
            }
            String action = intent.getAction();
            if (action == null) {
                C2505GB.log("Action for bluetooth command is null", 3, null);
                return;
            }
            String address = extras.getString(BLEScanService.EXTRA_DEVICE_ADDRESS, "");
            if (address.isEmpty()) {
                C2505GB.log("no bluetooth address provided in Intent", 3, null);
                return;
            }
            GBDevice targetDevice = GBApplication.app().getDeviceManager().getDeviceByAddress(address);
            if (targetDevice != null) {
                switch (action.hashCode()) {
                    case -1064337562:
                        if (action.equals("id.icapps.savera.BLUETOOTH_CONNECT")) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case -925600640:
                        if (action.equals("id.icapps.savera.BLUETOOTH_DISCONNECT")) {
                            c = 1;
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
                        if (DeviceCommunicationService.this.isDeviceConnected(address)) {
                            C2505GB.log(String.format("device %s already connected", address), 1, null);
                            DeviceCommunicationService.this.sendDeviceConnectedBroadcast(address);
                            return;
                        } else {
                            C2505GB.log(String.format("connecting to %s", address), 1, null);
                            GBApplication.deviceService(targetDevice).connect();
                            return;
                        }
                    case 1:
                        C2505GB.log(String.format("disconnecting from %s", address), 1, null);
                        GBApplication.deviceService(targetDevice).disconnect();
                        return;
                    default:
                        return;
                }
            }
            C2505GB.log(String.format("device %s not registered", address), 3, null);
        }
    };
    private final BroadcastReceiver mReceiver = new C22512();

    /* loaded from: classes14.dex */
    public static class DeviceStruct {
        private DeviceCoordinator coordinator;
        private GBDevice device;
        private DeviceSupport deviceSupport;

        public GBDevice getDevice() {
            return this.device;
        }

        public void setDevice(GBDevice device) {
            this.device = device;
        }

        public DeviceCoordinator getCoordinator() {
            return this.coordinator;
        }

        public void setCoordinator(DeviceCoordinator coordinator) {
            this.coordinator = coordinator;
        }

        public DeviceSupport getDeviceSupport() {
            return this.deviceSupport;
        }

        public void setDeviceSupport(DeviceSupport deviceSupport) {
            this.deviceSupport = deviceSupport;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public static class FeatureSet {
        private boolean supportsActivityDataFetching;
        private boolean supportsCalendarEvents;
        private boolean supportsMusicInfo;
        private boolean supportsNavigation;
        private boolean supportsSleepAsAndroid;
        private boolean supportsWeather;

        private FeatureSet() {
            this.supportsWeather = false;
            this.supportsActivityDataFetching = false;
            this.supportsCalendarEvents = false;
            this.supportsMusicInfo = false;
            this.supportsNavigation = false;
            this.supportsSleepAsAndroid = false;
        }

        public boolean supportsWeather() {
            return this.supportsWeather;
        }

        public void setSupportsWeather(boolean supportsWeather) {
            this.supportsWeather = supportsWeather;
        }

        public boolean supportsActivityDataFetching() {
            return this.supportsActivityDataFetching;
        }

        public void setSupportsActivityDataFetching(boolean supportsActivityDataFetching) {
            this.supportsActivityDataFetching = supportsActivityDataFetching;
        }

        public boolean supportsCalendarEvents() {
            return this.supportsCalendarEvents;
        }

        public void setSupportsCalendarEvents(boolean supportsCalendarEvents) {
            this.supportsCalendarEvents = supportsCalendarEvents;
        }

        public boolean supportsMusicInfo() {
            return this.supportsMusicInfo;
        }

        public void setSupportsMusicInfo(boolean supportsMusicInfo) {
            this.supportsMusicInfo = supportsMusicInfo;
        }

        public boolean supportsNavigation() {
            return this.supportsNavigation;
        }

        public void setSupportsNavigation(boolean supportsNavigation) {
            this.supportsNavigation = supportsNavigation;
        }

        public boolean supportsSleepAsAndroid() {
            return this.supportsSleepAsAndroid;
        }

        public void setSupportsSleepAsAndroid(boolean supportsSleepAsAndroid) {
            this.supportsSleepAsAndroid = supportsSleepAsAndroid;
        }

        public void logicalOr(DeviceCoordinator operand) {
            if (operand.supportsCalendarEvents()) {
                setSupportsCalendarEvents(true);
            }
            if (operand.supportsWeather()) {
                setSupportsWeather(true);
            }
            if (operand.supportsActivityDataFetching()) {
                setSupportsActivityDataFetching(true);
            }
            if (operand.supportsMusicInfo()) {
                setSupportsMusicInfo(true);
            }
            if (operand.supportsNavigation()) {
                setSupportsNavigation(true);
            }
            if (operand.supportsSleepAsAndroid()) {
                setSupportsSleepAsAndroid(true);
            }
        }
    }

    /* loaded from: classes14.dex */
    public static class DeviceNotFoundException extends GBException {
        private final String address;

        public DeviceNotFoundException(GBDevice device) {
            this.address = device.getAddress();
        }

        public DeviceNotFoundException(String address) {
            this.address = address;
        }

        @Override // java.lang.Throwable
        public String getMessage() {
            return String.format("device %s not found cached", this.address);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDeviceAPIBroadcast(String address, String action) {
        if (!this.allowBluetoothIntentApi) {
            LOG.debug("not sending API event due to settings");
            return;
        }
        Intent intent = new Intent(action);
        intent.putExtra(BLEScanService.EXTRA_DEVICE_ADDRESS, address);
        sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDeviceConnectedBroadcast(String address) {
        sendDeviceAPIBroadcast(address, "id.icapps.savera.BLUETOOTH_CONNECTED");
    }

    public static void setDeviceSupportFactory(DeviceSupportFactory factory) {
        DEVICE_SUPPORT_FACTORY = factory;
    }

    public static boolean isRunning(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService("activity");
        if (manager == null) {
            return false;
        }
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (DeviceCommunicationService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.service.DeviceCommunicationService$2 */
    /* loaded from: classes14.dex */
    public class C22512 extends BroadcastReceiver {
        C22512() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (GBDevice.ACTION_DEVICE_CHANGED.equals(action)) {
                GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                DeviceStruct cachedStruct = DeviceCommunicationService.this.getDeviceStructOrNull(device);
                if (cachedStruct != null) {
                    cachedStruct.setDevice(device);
                    DeviceCoordinator newCoordinator = device.getDeviceCoordinator();
                    cachedStruct.setCoordinator(newCoordinator);
                }
                DeviceCommunicationService.this.updateReceiversState();
                GBDevice.DeviceUpdateSubject subject = (GBDevice.DeviceUpdateSubject) intent.getSerializableExtra(GBDevice.EXTRA_UPDATE_SUBJECT);
                if (subject == GBDevice.DeviceUpdateSubject.DEVICE_STATE && device.isInitialized()) {
                    DeviceCommunicationService.this.sendDeviceConnectedBroadcast(device.getAddress());
                    DeviceCommunicationService.this.sendCachedNotifications(device);
                } else if (subject == GBDevice.DeviceUpdateSubject.DEVICE_STATE && device.getState() == GBDevice.State.SCANNED) {
                    DeviceCommunicationService.this.sendDeviceAPIBroadcast(device.getAddress(), "id.icapps.savera.BLUETOOTH_SCANNED");
                }
                return;
            }
            if (BLEScanService.EVENT_DEVICE_FOUND.equals(action)) {
                String deviceAddress = intent.getStringExtra(BLEScanService.EXTRA_DEVICE_ADDRESS);
                final GBDevice target = GBApplication.app().getDeviceManager().getDeviceByAddress(deviceAddress);
                if (target == null) {
                    DeviceCommunicationService.LOG.error("onReceive: device not found");
                    return;
                }
                if (target.getDeviceCoordinator().isConnectable()) {
                    DeviceCommunicationService.this.connectToDevice(target);
                    return;
                }
                int actualRSSI = intent.getIntExtra(BLEScanService.EXTRA_RSSI, 0);
                Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(target.getAddress()));
                long timeoutSeconds = prefs.getLong("devicesetting_scannable_debounce", 60L);
                long minimumUnseenSeconds = prefs.getLong("devicesetting_scannable_unseen", 0L);
                int thresholdRSSI = prefs.getInt("devicesetting_scannable_rssi", -100);
                if (actualRSSI < thresholdRSSI) {
                    DeviceCommunicationService.LOG.debug("ignoring {} since RSSI is too low ({} < {})", deviceAddress, Integer.valueOf(actualRSSI), Integer.valueOf(thresholdRSSI));
                    return;
                }
                Long lastSeenTimestamp = (Long) DeviceCommunicationService.this.deviceLastScannedTimestamps.get(deviceAddress);
                DeviceCommunicationService.this.deviceLastScannedTimestamps.put(deviceAddress, Long.valueOf(System.currentTimeMillis()));
                if (lastSeenTimestamp != null) {
                    long secondsSince = (System.currentTimeMillis() - lastSeenTimestamp.longValue()) / 1000;
                    if (secondsSince < minimumUnseenSeconds) {
                        DeviceCommunicationService.LOG.debug("ignoring {}, since only {} seconds passed (< {})", deviceAddress, Long.valueOf(secondsSince), Long.valueOf(minimumUnseenSeconds));
                        return;
                    }
                }
                target.setState(GBDevice.State.SCANNED);
                target.sendDeviceUpdateIntent(DeviceCommunicationService.this, GBDevice.DeviceUpdateSubject.DEVICE_STATE);
                new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.service.DeviceCommunicationService$2$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        DeviceCommunicationService.C22512.this.m592xf9f4e3c(target);
                    }
                }, timeoutSeconds * 1000);
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onReceive$0$id-icapps-savera-service-DeviceCommunicationService$2 */
        public /* synthetic */ void m592xf9f4e3c(GBDevice target) {
            if (target.getState() == GBDevice.State.SCANNED) {
                DeviceCommunicationService.this.deviceLastScannedTimestamps.put(target.getAddress(), Long.valueOf(System.currentTimeMillis()));
                target.setState(GBDevice.State.WAITING_FOR_SCAN);
                target.sendDeviceUpdateIntent(DeviceCommunicationService.this, GBDevice.DeviceUpdateSubject.DEVICE_STATE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateReceiversState() {
        boolean enableReceivers = false;
        boolean anyDeviceInitialized = false;
        List<GBDevice> devicesWithCalendar = new ArrayList<>();
        FeatureSet features = new FeatureSet();
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            DeviceSupport deviceSupport = struct.getDeviceSupport();
            if ((deviceSupport != null && deviceSupport.useAutoConnect()) || isDeviceInitialized(struct.getDevice())) {
                enableReceivers = true;
            }
            if (isDeviceInitialized(struct.getDevice())) {
                anyDeviceInitialized = true;
            }
            DeviceCoordinator coordinator = struct.getCoordinator();
            if (coordinator != null) {
                features.logicalOr(coordinator);
                if (coordinator.supportsCalendarEvents()) {
                    devicesWithCalendar.add(struct.getDevice());
                }
            }
        }
        setReceiversEnableState(enableReceivers, anyDeviceInitialized, features, devicesWithCalendar);
    }

    private void registerInternalReceivers() {
        IntentFilter localFilter = new IntentFilter();
        localFilter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        localFilter.addAction(BLEScanService.EVENT_DEVICE_FOUND);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, localFilter);
    }

    private void registerExternalReceivers() {
        this.mBlueToothConnectReceiver = new BluetoothConnectReceiver(this);
        ContextCompat.registerReceiver(this, this.mBlueToothConnectReceiver, new IntentFilter("android.bluetooth.device.action.ACL_CONNECTED"), 2);
        this.mAutoConnectInvervalReceiver = new AutoConnectIntervalReceiver(this);
        ContextCompat.registerReceiver(this, this.mAutoConnectInvervalReceiver, new IntentFilter("GB_RECONNECT"), 2);
        IntentFilter bluetoothCommandFilter = new IntentFilter();
        bluetoothCommandFilter.addAction("id.icapps.savera.BLUETOOTH_CONNECT");
        bluetoothCommandFilter.addAction("id.icapps.savera.BLUETOOTH_DISCONNECT");
        ContextCompat.registerReceiver(this, this.bluetoothCommandReceiver, bluetoothCommandFilter, 2);
        IntentFilter deviceSettingsIntentFilter = new IntentFilter();
        deviceSettingsIntentFilter.addAction(DeviceSettingsReceiver.COMMAND);
        ContextCompat.registerReceiver(this, this.deviceSettingsReceiver, deviceSettingsIntentFilter, 2);
        ContextCompat.registerReceiver(this, this.intentApiReceiver, this.intentApiReceiver.buildFilter(), 2);
    }

    @Override // android.app.Service
    public void onCreate() {
        LOG.debug("DeviceCommunicationService is being created");
        super.onCreate();
        this.mFactory = getDeviceSupportFactory();
        registerInternalReceivers();
        registerExternalReceivers();
        if (hasPrefs()) {
            getPrefs().getPreferences().registerOnSharedPreferenceChangeListener(this);
            this.allowBluetoothIntentApi = getPrefs().getBoolean(GBPrefs.PREF_ALLOW_INTENT_API, false);
            this.reconnectViaScan = getPrefs().getAutoReconnectByScan();
        }
        startForeground();
        if (this.reconnectViaScan) {
            scanAllDevices();
            Intent scanServiceIntent = new Intent(this, (Class<?>) BLEScanService.class);
            startService(scanServiceIntent);
        }
    }

    private void scanAllDevices() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device.getDeviceCoordinator().getConnectionType().usesBluetoothLE() && device.getState() == GBDevice.State.NOT_CONNECTED) {
                boolean shouldAutoConnect = getPrefs().getAutoReconnect(device);
                if (shouldAutoConnect) {
                    createDeviceStruct(device);
                    device.setState(GBDevice.State.WAITING_FOR_SCAN);
                    device.sendDeviceUpdateIntent(this, GBDevice.DeviceUpdateSubject.DEVICE_STATE);
                }
            }
        }
    }

    private DeviceSupportFactory getDeviceSupportFactory() {
        if (DEVICE_SUPPORT_FACTORY != null) {
            return DEVICE_SUPPORT_FACTORY;
        }
        return new DeviceSupportFactory(this);
    }

    private DeviceStruct createDeviceStruct(GBDevice target) {
        DeviceStruct registeredStruct = new DeviceStruct();
        registeredStruct.setDevice(target);
        registeredStruct.setCoordinator(target.getDeviceCoordinator());
        this.deviceStructs.add(registeredStruct);
        return registeredStruct;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectToDevice(GBDevice device) {
        connectToDevice(device, false);
    }

    private void connectToDevice(GBDevice device, boolean firstTime) {
        List<GBDevice> gbAllDevs;
        List<GBDevice> gbDevs = new ArrayList<>();
        Prefs prefs = getPrefs();
        int i = 1;
        if (device != null) {
            if (!device.getDeviceCoordinator().isConnectable()) {
                C2505GB.toast("Cannot connect to Scannable Device", 0, 1);
                return;
            } else {
                gbDevs.add(device);
                gbAllDevs = 1;
            }
        } else {
            List<GBDevice> gbAllDevs2 = GBApplication.app().getDeviceManager().getDevices();
            if (gbAllDevs2 != null && !gbAllDevs2.isEmpty()) {
                if (prefs.getBoolean(GBPrefs.RECONNECT_ONLY_TO_CONNECTED, true)) {
                    Set<String> lastDeviceAddresses = prefs.getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet());
                    if (lastDeviceAddresses != null && !lastDeviceAddresses.isEmpty()) {
                        for (GBDevice gbDev : gbAllDevs2) {
                            if (lastDeviceAddresses.contains(gbDev.getAddress())) {
                                gbDevs.add(gbDev);
                            }
                        }
                    }
                } else {
                    gbDevs.addAll(gbAllDevs2);
                }
            }
            gbAllDevs = null;
        }
        boolean fromExtra = gbDevs.isEmpty();
        if (fromExtra) {
            return;
        }
        for (GBDevice gbDevice : gbDevs) {
            if (gbDevice.getDeviceCoordinator().isConnectable()) {
                String btDeviceAddress = gbDevice.getAddress();
                boolean autoReconnect = GBPrefs.AUTO_RECONNECT_DEFAULT;
                if (prefs != null && prefs.getPreferences() != null) {
                    autoReconnect = getPrefs().getAutoReconnect(gbDevice);
                    if (gbAllDevs != null || autoReconnect) {
                        Set<String> lastDeviceAddresses2 = new HashSet<>(prefs.getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet()));
                        if (!lastDeviceAddresses2.contains(btDeviceAddress)) {
                            lastDeviceAddresses2.add(btDeviceAddress);
                            prefs.getPreferences().edit().putStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, lastDeviceAddresses2).apply();
                        }
                    }
                }
                boolean autoReconnect2 = autoReconnect;
                if (gbAllDevs != null || autoReconnect2) {
                    DeviceStruct registeredStruct = getDeviceStructOrNull(gbDevice);
                    if (registeredStruct == null) {
                        registeredStruct = createDeviceStruct(gbDevice);
                    } else {
                        GBDevice deviceFromStruct = registeredStruct.getDevice();
                        if (isDeviceConnecting(deviceFromStruct)) {
                            i = 1;
                        } else if (!isDeviceConnected(deviceFromStruct)) {
                            try {
                                removeDeviceSupport(gbDevice);
                            } catch (DeviceNotFoundException e) {
                                LOG.error("connectToDevice(): Failed to remove device support: {}", e, e);
                            }
                        }
                    }
                    try {
                        DeviceSupport deviceSupport = this.mFactory.createDeviceSupport(gbDevice);
                        if (deviceSupport != null) {
                            setDeviceSupport(gbDevice, deviceSupport);
                            if (firstTime) {
                                deviceSupport.connectFirstTime();
                            } else {
                                deviceSupport.setAutoReconnect(autoReconnect2);
                                deviceSupport.setScanReconnect(this.reconnectViaScan);
                                deviceSupport.connect();
                            }
                        } else {
                            int i2 = C1661R.string.cannot_connect;
                            Object[] objArr = new Object[i];
                            objArr[0] = "Can't create device support";
                            C2505GB.toast(this, getString(i2, objArr), 0, 3);
                        }
                    } catch (Exception e2) {
                        C2505GB.toast(this, getString(C1661R.string.cannot_connect, new Object[]{e2.getMessage()}), 0, 3, e2);
                    }
                    registeredStruct.getDevice().sendDeviceUpdateIntent(this);
                    i = 1;
                }
            }
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:19:0x005c. Please report as an issue. */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r8v0 */
    /* JADX WARN: Type inference failed for: r8v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r8v5 */
    @Override // android.app.Service
    public synchronized int onStartCommand(Intent intent, int flags, int startId) {
        char c;
        if (intent == null) {
            LOG.info("no intent");
            return 1;
        }
        String action = intent.getAction();
        if (action == null) {
            LOG.info("no action");
            return 1;
        }
        LOG.debug("Service startcommand: " + action);
        GBDevice targetDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
        getPrefs();
        ?? r8 = 0;
        switch (action.hashCode()) {
            case 1053294390:
                if (action.equals(DeviceService.ACTION_CONNECT)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                boolean firstTime = intent.getBooleanExtra(DeviceService.EXTRA_CONNECT_FIRST_TIME, false);
                connectToDevice(targetDevice, firstTime);
                return 1;
            default:
                ArrayList<GBDevice> targetedDevices = new ArrayList<>();
                if (targetDevice != null) {
                    targetedDevices.add(targetDevice);
                } else {
                    GBDevice[] gBDevices = getGBDevices();
                    int length = gBDevices.length;
                    int i = 0;
                    while (i < length) {
                        GBDevice device = gBDevices[i];
                        if (isDeviceInitialized(device)) {
                            targetedDevices.add(device);
                        } else if (isDeviceReconnecting(device) && action.equals(DeviceService.ACTION_NOTIFICATION) && GBApplication.getPrefs().getBoolean("notification_cache_while_disconnected", r8)) {
                            if (!this.cachedNotifications.containsKey(device.getAddress())) {
                                this.cachedNotifications.put(device.getAddress(), new ArrayList<>());
                            }
                            ArrayList<Intent> notifCache = this.cachedNotifications.get(device.getAddress());
                            notifCache.add(intent);
                            if (notifCache.size() > 10) {
                                notifCache.remove((int) r8);
                            }
                        } else if (action.equals(DeviceService.ACTION_DELETE_NOTIFICATION)) {
                            ArrayList<Intent> notifCache2 = this.cachedNotifications.get(device.getAddress());
                            if (notifCache2 != null) {
                                int notifId = intent.getIntExtra(DeviceService.EXTRA_NOTIFICATION_ID, -1);
                                ArrayList<Intent> toRemove = new ArrayList<>();
                                Iterator<Intent> it = notifCache2.iterator();
                                while (it.hasNext()) {
                                    Intent cached = it.next();
                                    if (notifId == cached.getIntExtra(DeviceService.EXTRA_NOTIFICATION_ID, -1)) {
                                        toRemove.add(cached);
                                    }
                                }
                                notifCache2.removeAll(toRemove);
                            }
                        } else if (action.equals(DeviceService.ACTION_DISCONNECT) && device.getState() != GBDevice.State.NOT_CONNECTED) {
                            targetedDevices.add(device);
                        }
                        i++;
                        r8 = 0;
                    }
                }
                Iterator<GBDevice> it2 = targetedDevices.iterator();
                while (it2.hasNext()) {
                    GBDevice device1 = it2.next();
                    try {
                        handleAction(intent, action, device1);
                    } catch (DeviceNotFoundException e) {
                        e.printStackTrace();
                    } catch (Exception e2) {
                        LOG.error("An exception was raised while handling the action {} for the device {}: ", action, device1, e2);
                    }
                }
                return 1;
        }
    }

    private String sanitizeNotifText(String text, GBDevice device) throws DeviceNotFoundException {
        if (text == null || text.length() == 0) {
            return text;
        }
        String text2 = getDeviceSupport(device).customStringFilter(text);
        if (!getDeviceCoordinator(device).supportsUnicodeEmojis()) {
            return EmojiConverter.convertUnicodeEmojiToAscii(text2, getApplicationContext());
        }
        return text2;
    }

    private DeviceCoordinator getDeviceCoordinator(GBDevice device) throws DeviceNotFoundException {
        if (device == null) {
            throw new DeviceNotFoundException(BuildConfig.GIT_HASH_SHORT);
        }
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().equals(device)) {
                return struct.getCoordinator();
            }
        }
        throw new DeviceNotFoundException(device);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void handleAction(Intent intent, String action, GBDevice device) throws DeviceNotFoundException {
        char c;
        if (DeviceService.ACTION_DISCONNECT.equals(intent.getAction())) {
            try {
                removeDeviceSupport(device);
            } catch (DeviceNotFoundException e) {
                LOG.error("Trying to disconnect unknown device: ", (Throwable) e);
            }
            device.setState(GBDevice.State.NOT_CONNECTED);
            device.sendDeviceUpdateIntent(this);
            updateReceiversState();
            return;
        }
        DeviceSupport deviceSupport = getDeviceSupport(device);
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
        Transliterator transliterator = LanguageUtils.getTransliterator(device);
        Intent intentCopy = (Intent) intent.clone();
        for (String extra : GBDeviceService.transliterationExtras) {
            if (intentCopy.hasExtra(extra)) {
                String sanitizedText = sanitizeNotifText(intentCopy.getStringExtra(extra), device);
                if (transliterator != null) {
                    sanitizedText = transliterator.transliterate(sanitizedText);
                }
                intentCopy.putExtra(extra, sanitizedText);
            }
        }
        switch (action.hashCode()) {
            case -2060384890:
                if (action.equals(DeviceService.ACTION_ENABLE_HEARTRATE_SLEEP_SUPPORT)) {
                    c = '!';
                    break;
                }
                c = 65535;
                break;
            case -1844758465:
                if (action.equals(DeviceService.ACTION_CALLSTATE)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case -1688228678:
                if (action.equals(DeviceService.ACTION_SETMUSICSTATE)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case -1571194116:
                if (action.equals(DeviceService.ACTION_SET_PHONE_VOLUME)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case -1542548391:
                if (action.equals(DeviceService.ACTION_SET_LOYALTY_CARDS)) {
                    c = 29;
                    break;
                }
                c = 65535;
                break;
            case -1478913481:
                if (action.equals(DeviceService.ACTION_CAMERA_STATUS_CHANGE)) {
                    c = CoreConstants.DASH_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -1468552485:
                if (action.equals(DeviceService.ACTION_ENABLE_REALTIME_STEPS)) {
                    c = ' ';
                    break;
                }
                c = 65535;
                break;
            case -1444488374:
                if (action.equals(DeviceService.ACTION_REQUEST_SCREENSHOT)) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case -1337146128:
                if (action.equals(DeviceService.ACTION_SETNAVIGATIONINFO)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case -1312419856:
                if (action.equals(DeviceService.ACTION_SET_REMINDERS)) {
                    c = 28;
                    break;
                }
                c = 65535;
                break;
            case -1254816525:
                if (action.equals(DeviceService.ACTION_SET_ALARMS)) {
                    c = 27;
                    break;
                }
                c = 65535;
                break;
            case -1175866398:
                if (action.equals(DeviceService.ACTION_DELETEAPP)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case -1061016380:
                if (action.equals(DeviceService.ACTION_SET_CONTACTS)) {
                    c = 31;
                    break;
                }
                c = 65535;
                break;
            case -1048772022:
                if (action.equals(DeviceService.ACTION_ADD_CALENDAREVENT)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -758928427:
                if (action.equals(DeviceService.ACTION_SET_FM_FREQUENCY)) {
                    c = '*';
                    break;
                }
                c = 65535;
                break;
            case -683750345:
                if (action.equals(DeviceService.ACTION_SETCANNEDMESSAGES)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -650549612:
                if (action.equals(DeviceService.ACTION_SLEEP_AS_ANDROID)) {
                    c = CoreConstants.COMMA_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -546155609:
                if (action.equals(DeviceService.ACTION_ENABLE_REALTIME_HEARTRATE_MEASUREMENT)) {
                    c = '#';
                    break;
                }
                c = 65535;
                break;
            case -522255131:
                if (action.equals(DeviceService.ACTION_DOWNLOADAPP)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case -475123855:
                if (action.equals(DeviceService.ACTION_SEND_WEATHER)) {
                    c = CoreConstants.SINGLE_QUOTE_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -246235672:
                if (action.equals(DeviceService.ACTION_REQUEST_DEVICEINFO)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -193309851:
                if (action.equals(DeviceService.ACTION_SETMUSICINFO)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case -137300927:
                if (action.equals(DeviceService.ACTION_READ_CONFIGURATION)) {
                    c = CoreConstants.PERCENT_CHAR;
                    break;
                }
                c = 65535;
                break;
            case -31167043:
                if (action.equals(DeviceService.ACTION_PHONE_FOUND)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 28343937:
                if (action.equals(DeviceService.ACTION_POWER_OFF)) {
                    c = CoreConstants.RIGHT_PARENTHESIS_CHAR;
                    break;
                }
                c = 65535;
                break;
            case 182060467:
                if (action.equals(DeviceService.ACTION_STARTAPP)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case 222034667:
                if (action.equals(DeviceService.ACTION_REQUEST_APPINFO)) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case 269403803:
                if (action.equals(DeviceService.ACTION_RESET)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 352700223:
                if (action.equals(DeviceService.ACTION_HEARTRATE_TEST)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 374532963:
                if (action.equals(DeviceService.ACTION_SET_WORLD_CLOCKS)) {
                    c = 30;
                    break;
                }
                c = 65535;
                break;
            case 432228072:
                if (action.equals(DeviceService.ACTION_SET_CONSTANT_VIBRATION)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 475730463:
                if (action.equals(DeviceService.ACTION_NOTIFICATION)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 529158441:
                if (action.equals(DeviceService.ACTION_APP_REORDER)) {
                    c = 25;
                    break;
                }
                c = 65535;
                break;
            case 645821372:
                if (action.equals(DeviceService.ACTION_DELETE_CALENDAREVENT)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 670782635:
                if (action.equals(DeviceService.ACTION_SET_PHONE_SILENT_MODE)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 700550043:
                if (action.equals(DeviceService.ACTION_SET_GPS_LOCATION)) {
                    c = '+';
                    break;
                }
                c = 65535;
                break;
            case 818617011:
                if (action.equals(DeviceService.ACTION_SEND_CONFIGURATION)) {
                    c = '$';
                    break;
                }
                c = 65535;
                break;
            case 1113212513:
                if (action.equals(DeviceService.ACTION_FETCH_RECORDED_DATA)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 1233548264:
                if (action.equals(DeviceService.ACTION_FIND_DEVICE)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 1245294411:
                if (action.equals(DeviceService.ACTION_DELETE_NOTIFICATION)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1248657886:
                if (action.equals(DeviceService.ACTION_SET_LED_COLOR)) {
                    c = CoreConstants.LEFT_PARENTHESIS_CHAR;
                    break;
                }
                c = 65535;
                break;
            case 1785039216:
                if (action.equals(DeviceService.ACTION_TEST_NEW_FUNCTION)) {
                    c = Typography.amp;
                    break;
                }
                c = 65535;
                break;
            case 1808138068:
                if (action.equals(DeviceService.ACTION_SET_HEARTRATE_MEASUREMENT_INTERVAL)) {
                    c = '\"';
                    break;
                }
                c = 65535;
                break;
            case 2059512807:
                if (action.equals(DeviceService.ACTION_INSTALL)) {
                    c = 26;
                    break;
                }
                c = 65535;
                break;
            case 2078998420:
                if (action.equals(DeviceService.ACTION_APP_CONFIGURE)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case 2087883899:
                if (action.equals(DeviceService.ACTION_SETTIME)) {
                    c = CharUtils.f879CR;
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
                device.sendDeviceUpdateIntent(this, GBDevice.DeviceUpdateSubject.NOTHING);
                return;
            case 1:
                int desiredId = intentCopy.getIntExtra(DeviceService.EXTRA_NOTIFICATION_ID, -1);
                NotificationSpec notificationSpec = new NotificationSpec(desiredId);
                notificationSpec.phoneNumber = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_PHONENUMBER);
                notificationSpec.sender = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_SENDER);
                notificationSpec.subject = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_SUBJECT);
                notificationSpec.title = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_TITLE);
                if (notificationSpec.title == null) {
                    notificationSpec.title = "";
                }
                notificationSpec.key = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_KEY);
                notificationSpec.body = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_BODY);
                if (notificationSpec.body == null) {
                    notificationSpec.body = "";
                }
                notificationSpec.sourceName = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_SOURCENAME);
                notificationSpec.type = (NotificationType) intentCopy.getSerializableExtra(DeviceService.EXTRA_NOTIFICATION_TYPE);
                notificationSpec.attachedActions = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_NOTIFICATION_ACTIONS);
                notificationSpec.pebbleColor = ((Byte) intentCopy.getSerializableExtra(DeviceService.EXTRA_NOTIFICATION_PEBBLE_COLOR)).byteValue();
                notificationSpec.flags = intentCopy.getIntExtra(DeviceService.EXTRA_NOTIFICATION_FLAGS, 0);
                notificationSpec.sourceAppId = intentCopy.getStringExtra(DeviceService.EXTRA_NOTIFICATION_SOURCEAPPID);
                notificationSpec.iconId = intentCopy.getIntExtra(DeviceService.EXTRA_NOTIFICATION_ICONID, 0);
                notificationSpec.dndSuppressed = intentCopy.getIntExtra(DeviceService.EXTRA_NOTIFICATION_DNDSUPPRESSED, 0);
                if (notificationSpec.type == NotificationType.GENERIC_SMS && notificationSpec.phoneNumber != null) {
                    GBApplication.getIDSenderLookup().add(Integer.valueOf(notificationSpec.getId()), notificationSpec.phoneNumber);
                }
                if ((notificationSpec.attachedActions != null && notificationSpec.attachedActions.size() > 0) || (notificationSpec.type == NotificationType.GENERIC_SMS && notificationSpec.phoneNumber != null)) {
                    ArrayList<String> replies = new ArrayList<>();
                    for (int i = 1; i <= 16; i++) {
                        String reply = devicePrefs.getString("canned_reply_" + i, null);
                        if (reply != null && !reply.equals("")) {
                            replies.add(reply);
                        }
                    }
                    notificationSpec.cannedReplies = (String[]) replies.toArray(new String[0]);
                }
                deviceSupport.onNotification(notificationSpec);
                return;
            case 2:
                deviceSupport.onDeleteNotification(intentCopy.getIntExtra(DeviceService.EXTRA_NOTIFICATION_ID, -1));
                return;
            case 3:
                CalendarEventSpec calendarEventSpec = new CalendarEventSpec();
                calendarEventSpec.f609id = intentCopy.getLongExtra(DeviceService.EXTRA_CALENDAREVENT_ID, -1L);
                calendarEventSpec.type = intentCopy.getByteExtra(DeviceService.EXTRA_CALENDAREVENT_TYPE, (byte) -1);
                calendarEventSpec.timestamp = intentCopy.getIntExtra(DeviceService.EXTRA_CALENDAREVENT_TIMESTAMP, -1);
                calendarEventSpec.durationInSeconds = intentCopy.getIntExtra(DeviceService.EXTRA_CALENDAREVENT_DURATION, -1);
                calendarEventSpec.allDay = intentCopy.getBooleanExtra(DeviceService.EXTRA_CALENDAREVENT_ALLDAY, false);
                calendarEventSpec.reminders = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_CALENDAREVENT_REMINDERS);
                calendarEventSpec.title = intentCopy.getStringExtra(DeviceService.EXTRA_CALENDAREVENT_TITLE);
                calendarEventSpec.description = intentCopy.getStringExtra(DeviceService.EXTRA_CALENDAREVENT_DESCRIPTION);
                calendarEventSpec.location = intentCopy.getStringExtra(DeviceService.EXTRA_CALENDAREVENT_LOCATION);
                calendarEventSpec.calName = intentCopy.getStringExtra(DeviceService.EXTRA_CALENDAREVENT_CALNAME);
                calendarEventSpec.color = intentCopy.getIntExtra(DeviceService.EXTRA_CALENDAREVENT_COLOR, 0);
                deviceSupport.onAddCalendarEvent(calendarEventSpec);
                return;
            case 4:
                long id2 = intentCopy.getLongExtra(DeviceService.EXTRA_CALENDAREVENT_ID, -1L);
                byte type = intentCopy.getByteExtra(DeviceService.EXTRA_CALENDAREVENT_TYPE, (byte) -1);
                deviceSupport.onDeleteCalendarEvent(type, id2);
                return;
            case 5:
                int flags = intentCopy.getIntExtra(DeviceService.EXTRA_RESET_FLAGS, 0);
                deviceSupport.onReset(flags);
                return;
            case 6:
                deviceSupport.onHeartRateTest();
                return;
            case 7:
                int dataTypes = intentCopy.getIntExtra(DeviceService.EXTRA_RECORDED_DATA_TYPES, 0);
                deviceSupport.onFetchRecordedData(dataTypes);
                return;
            case '\b':
                boolean start = intentCopy.getBooleanExtra(DeviceService.EXTRA_FIND_START, false);
                deviceSupport.onFindDevice(start);
                return;
            case '\t':
                boolean start2 = intentCopy.getBooleanExtra(DeviceService.EXTRA_FIND_START, false);
                deviceSupport.onFindPhone(start2);
                return;
            case '\n':
                int intensity = intentCopy.getIntExtra(DeviceService.EXTRA_VIBRATION_INTENSITY, 0);
                deviceSupport.onSetConstantVibration(intensity);
                return;
            case 11:
                CallSpec callSpec = new CallSpec();
                callSpec.command = intentCopy.getIntExtra(DeviceService.EXTRA_CALL_COMMAND, 0);
                callSpec.number = intentCopy.getStringExtra(DeviceService.EXTRA_CALL_PHONENUMBER);
                callSpec.name = intentCopy.getStringExtra(DeviceService.EXTRA_CALL_DISPLAYNAME);
                callSpec.sourceName = intentCopy.getStringExtra(DeviceService.EXTRA_CALL_SOURCENAME);
                callSpec.sourceAppId = intentCopy.getStringExtra(DeviceService.EXTRA_CALL_SOURCEAPPID);
                callSpec.dndSuppressed = intentCopy.getIntExtra(DeviceService.EXTRA_CALL_DNDSUPPRESSED, 0);
                deviceSupport.onSetCallState(callSpec);
                return;
            case '\f':
                int type2 = intentCopy.getIntExtra(DeviceService.EXTRA_CANNEDMESSAGES_TYPE, -1);
                String[] cannedMessages = intentCopy.getStringArrayExtra(DeviceService.EXTRA_CANNEDMESSAGES);
                CannedMessagesSpec cannedMessagesSpec = new CannedMessagesSpec();
                cannedMessagesSpec.type = type2;
                cannedMessagesSpec.cannedMessages = cannedMessages;
                deviceSupport.onSetCannedMessages(cannedMessagesSpec);
                return;
            case '\r':
                deviceSupport.onSetTime();
                return;
            case 14:
                MusicSpec musicSpec = new MusicSpec();
                musicSpec.artist = intentCopy.getStringExtra(DeviceService.EXTRA_MUSIC_ARTIST);
                musicSpec.album = intentCopy.getStringExtra(DeviceService.EXTRA_MUSIC_ALBUM);
                musicSpec.track = intentCopy.getStringExtra(DeviceService.EXTRA_MUSIC_TRACK);
                musicSpec.duration = intentCopy.getIntExtra(DeviceService.EXTRA_MUSIC_DURATION, 0);
                musicSpec.trackCount = intentCopy.getIntExtra(DeviceService.EXTRA_MUSIC_TRACKCOUNT, 0);
                musicSpec.trackNr = intentCopy.getIntExtra(DeviceService.EXTRA_MUSIC_TRACKNR, 0);
                deviceSupport.onSetMusicInfo(musicSpec);
                return;
            case 15:
                float phoneVolume = intentCopy.getFloatExtra(DeviceService.EXTRA_PHONE_VOLUME, 0.0f);
                deviceSupport.onSetPhoneVolume(phoneVolume);
                return;
            case 16:
                int ringerMode = intentCopy.getIntExtra(DeviceService.EXTRA_PHONE_RINGER_MODE, -1);
                deviceSupport.onChangePhoneSilentMode(ringerMode);
                return;
            case 17:
                MusicStateSpec stateSpec = new MusicStateSpec();
                stateSpec.shuffle = intentCopy.getByteExtra(DeviceService.EXTRA_MUSIC_SHUFFLE, (byte) 0);
                stateSpec.repeat = intentCopy.getByteExtra(DeviceService.EXTRA_MUSIC_REPEAT, (byte) 0);
                stateSpec.position = intentCopy.getIntExtra(DeviceService.EXTRA_MUSIC_POSITION, 0);
                stateSpec.playRate = intentCopy.getIntExtra(DeviceService.EXTRA_MUSIC_RATE, 0);
                stateSpec.state = intentCopy.getByteExtra(DeviceService.EXTRA_MUSIC_STATE, (byte) 0);
                deviceSupport.onSetMusicState(stateSpec);
                return;
            case 18:
                NavigationInfoSpec navigationInfoSpec = new NavigationInfoSpec();
                navigationInfoSpec.instruction = intentCopy.getStringExtra(DeviceService.EXTRA_NAVIGATION_INSTRUCTION);
                navigationInfoSpec.nextAction = intentCopy.getIntExtra(DeviceService.EXTRA_NAVIGATION_NEXT_ACTION, 0);
                navigationInfoSpec.distanceToTurn = intentCopy.getStringExtra(DeviceService.EXTRA_NAVIGATION_DISTANCE_TO_TURN);
                navigationInfoSpec.ETA = intentCopy.getStringExtra(DeviceService.EXTRA_NAVIGATION_ETA);
                deviceSupport.onSetNavigationInfo(navigationInfoSpec);
                return;
            case 19:
                deviceSupport.onAppInfoReq();
                return;
            case 20:
                deviceSupport.onScreenshotReq();
                return;
            case 21:
                UUID uuid = (UUID) intentCopy.getSerializableExtra(DeviceService.EXTRA_APP_UUID);
                boolean start3 = intentCopy.getBooleanExtra(DeviceService.EXTRA_APP_START, true);
                deviceSupport.onAppStart(uuid, start3);
                return;
            case 22:
                UUID uuid2 = (UUID) intentCopy.getSerializableExtra(DeviceService.EXTRA_APP_UUID);
                deviceSupport.onAppDownload(uuid2);
                return;
            case 23:
                UUID uuid3 = (UUID) intentCopy.getSerializableExtra(DeviceService.EXTRA_APP_UUID);
                deviceSupport.onAppDelete(uuid3);
                return;
            case 24:
                UUID uuid4 = (UUID) intentCopy.getSerializableExtra(DeviceService.EXTRA_APP_UUID);
                String config = intentCopy.getStringExtra(DeviceService.EXTRA_APP_CONFIG);
                Integer id3 = null;
                if (intentCopy.hasExtra(DeviceService.EXTRA_APP_CONFIG_ID)) {
                    id3 = Integer.valueOf(intentCopy.getIntExtra(DeviceService.EXTRA_APP_CONFIG_ID, 0));
                }
                deviceSupport.onAppConfiguration(uuid4, config, id3);
                return;
            case 25:
                UUID[] uuids = (UUID[]) intentCopy.getSerializableExtra(DeviceService.EXTRA_APP_UUID);
                deviceSupport.onAppReorder(uuids);
                return;
            case 26:
                Uri uri = (Uri) intentCopy.getParcelableExtra("uri");
                if (uri != null) {
                    LOG.info("will try to install app/fw");
                    deviceSupport.onInstallApp(uri);
                    return;
                }
                return;
            case 27:
                ArrayList<? extends Alarm> alarms = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_ALARMS);
                deviceSupport.onSetAlarms(alarms);
                return;
            case 28:
                ArrayList<? extends Reminder> reminders = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_REMINDERS);
                deviceSupport.onSetReminders(reminders);
                return;
            case 29:
                ArrayList<LoyaltyCard> loyaltyCards = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_LOYALTY_CARDS);
                deviceSupport.onSetLoyaltyCards(loyaltyCards);
                return;
            case 30:
                ArrayList<? extends WorldClock> clocks = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_WORLD_CLOCKS);
                deviceSupport.onSetWorldClocks(clocks);
                return;
            case 31:
                ArrayList<? extends Contact> contacts = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_CONTACTS);
                deviceSupport.onSetContacts(contacts);
                return;
            case ' ':
                boolean enable = intentCopy.getBooleanExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, false);
                deviceSupport.onEnableRealtimeSteps(enable);
                return;
            case '!':
                boolean enable2 = intentCopy.getBooleanExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, false);
                deviceSupport.onEnableHeartRateSleepSupport(enable2);
                return;
            case '\"':
                int seconds = intentCopy.getIntExtra(DeviceService.EXTRA_INTERVAL_SECONDS, 0);
                deviceSupport.onSetHeartRateMeasurementInterval(seconds);
                return;
            case '#':
                boolean enable3 = intentCopy.getBooleanExtra(DeviceService.EXTRA_BOOLEAN_ENABLE, false);
                deviceSupport.onEnableRealtimeHeartRateMeasurement(enable3);
                return;
            case '$':
                String config2 = intentCopy.getStringExtra(DeviceService.EXTRA_CONFIG);
                deviceSupport.onSendConfiguration(config2);
                return;
            case '%':
                String config3 = intentCopy.getStringExtra(DeviceService.EXTRA_CONFIG);
                deviceSupport.onReadConfiguration(config3);
                return;
            case '&':
                deviceSupport.onTestNewFunction();
                return;
            case '\'':
                ArrayList<WeatherSpec> weatherSpecs = (ArrayList) intentCopy.getSerializableExtra(DeviceService.EXTRA_WEATHER);
                if (weatherSpecs != null && !weatherSpecs.isEmpty()) {
                    deviceSupport.onSendWeather(weatherSpecs);
                    return;
                }
                return;
            case '(':
                int color = intentCopy.getIntExtra(DeviceService.EXTRA_LED_COLOR, 0);
                if (color != 0) {
                    deviceSupport.onSetLedColor(color);
                    return;
                }
                return;
            case ')':
                deviceSupport.onPowerOff();
                return;
            case '*':
                float frequency = intentCopy.getFloatExtra(DeviceService.EXTRA_FM_FREQUENCY, -1.0f);
                if (frequency != -1.0f) {
                    deviceSupport.onSetFmFrequency(frequency);
                    return;
                }
                return;
            case '+':
                Location location = (Location) intentCopy.getParcelableExtra(DeviceService.EXTRA_GPS_LOCATION);
                deviceSupport.onSetGpsLocation(location);
                return;
            case ',':
                if (device.getDeviceCoordinator().supportsSleepAsAndroid() && GBApplication.getPrefs().getString("sleepasandroid_device", new String()).equals(device.getAddress())) {
                    String sleepAsAndroidAction = intentCopy.getStringExtra(DeviceService.EXTRA_SLEEP_AS_ANDROID_ACTION);
                    deviceSupport.onSleepAsAndroidAction(sleepAsAndroidAction, intentCopy.getExtras());
                    return;
                }
                return;
            case '-':
                GBDeviceEventCameraRemote.Event event = GBDeviceEventCameraRemote.intToEvent(intentCopy.getIntExtra("event", -1));
                String filename = null;
                if (event == GBDeviceEventCameraRemote.Event.TAKE_PICTURE) {
                    filename = intentCopy.getStringExtra(DeviceService.EXTRA_CAMERA_FILENAME);
                }
                deviceSupport.onCameraStatusChange(event, filename);
                return;
            default:
                return;
        }
    }

    private void setDeviceSupport(GBDevice device, DeviceSupport deviceSupport) throws DeviceNotFoundException {
        DeviceStruct deviceStruct = getDeviceStruct(device);
        DeviceSupport cachedDeviceSupport = deviceStruct.getDeviceSupport();
        if (deviceSupport != cachedDeviceSupport && cachedDeviceSupport != null) {
            cachedDeviceSupport.dispose();
        }
        deviceStruct.setDeviceSupport(deviceSupport);
    }

    private void removeDeviceSupport(GBDevice device) throws DeviceNotFoundException {
        DeviceStruct struct = getDeviceStruct(device);
        if (struct.getDeviceSupport() != null) {
            struct.getDeviceSupport().dispose();
        }
        struct.setDeviceSupport(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DeviceStruct getDeviceStructOrNull(GBDevice device) {
        try {
            DeviceStruct deviceStruct = getDeviceStruct(device);
            return deviceStruct;
        } catch (DeviceNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public DeviceStruct getDeviceStruct(GBDevice device) throws DeviceNotFoundException {
        if (device == null) {
            throw new DeviceNotFoundException(BuildConfig.GIT_HASH_SHORT);
        }
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().equals(device)) {
                return struct;
            }
        }
        throw new DeviceNotFoundException(device);
    }

    public GBDevice getDeviceByAddress(String deviceAddress) throws DeviceNotFoundException {
        if (deviceAddress == null) {
            throw new DeviceNotFoundException(deviceAddress);
        }
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().getAddress().equals(deviceAddress)) {
                return struct.getDevice();
            }
        }
        throw new DeviceNotFoundException(deviceAddress);
    }

    public GBDevice getDeviceByAddressOrNull(String deviceAddress) {
        try {
            GBDevice device = getDeviceByAddress(deviceAddress);
            return device;
        } catch (DeviceNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    private DeviceSupport getDeviceSupport(GBDevice device) throws DeviceNotFoundException {
        if (device == null) {
            throw new DeviceNotFoundException(BuildConfig.GIT_HASH_SHORT);
        }
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().equals(device)) {
                if (struct.getDeviceSupport() == null) {
                    throw new DeviceNotFoundException(device);
                }
                return struct.getDeviceSupport();
            }
        }
        throw new DeviceNotFoundException(device);
    }

    private void startForeground() {
        C2505GB.createNotificationChannels(this);
        if (Build.VERSION.SDK_INT >= 29) {
            if (Build.VERSION.SDK_INT >= 34 && ContextCompat.checkSelfPermission(this, "android.permission.BLUETOOTH_SCAN") == -1) {
                return;
            }
            startForeground(1, C2505GB.createNotification(getString(C1661R.string.gadgetbridge_running), this), 16);
            return;
        }
        startForeground(1, C2505GB.createNotification(getString(C1661R.string.gadgetbridge_running), this));
    }

    private boolean isDeviceConnected(GBDevice device) {
        return isDeviceConnected(device.getAddress());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isDeviceConnected(String deviceAddress) {
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().getAddress().compareToIgnoreCase(deviceAddress) == 0) {
                return struct.getDevice().isConnected();
            }
        }
        return false;
    }

    private boolean isDeviceConnecting(GBDevice device) {
        return isDeviceConnecting(device.getAddress());
    }

    private boolean isDeviceConnecting(String deviceAddress) {
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().getAddress().compareToIgnoreCase(deviceAddress) == 0) {
                return struct.getDevice().isConnecting();
            }
        }
        return false;
    }

    private boolean isDeviceInitialized(GBDevice device) {
        return isDeviceInitialized(device.getAddress());
    }

    private boolean isDeviceInitialized(String deviceAddress) {
        Iterator<DeviceStruct> it = this.deviceStructs.iterator();
        while (it.hasNext()) {
            DeviceStruct struct = it.next();
            if (struct.getDevice().getAddress().compareToIgnoreCase(deviceAddress) == 0) {
                return struct.getDevice().isInitialized();
            }
        }
        return false;
    }

    private boolean deviceStateEquals(GBDevice device, GBDevice.State... states) {
        GBDevice device2 = getDeviceByAddressOrNull(device.getAddress());
        if (device2 != null) {
            for (GBDevice.State possibleState : states) {
                if (device2.getState() == possibleState) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isDeviceReconnecting(GBDevice device) {
        GBDevice device2 = getDeviceByAddressOrNull(device.getAddress());
        if (device2 != null) {
            return device2.getState().equalsOrHigherThan(GBDevice.State.NOT_CONNECTED);
        }
        return false;
    }

    private boolean deviceHasCalendarReceiverRegistered(GBDevice device) {
        for (CalendarReceiver receiver : this.mCalendarReceiver) {
            if (receiver.getGBDevice().equals(device)) {
                return true;
            }
        }
        return false;
    }

    private void setReceiversEnableState(boolean enable, boolean initialized, FeatureSet features, List<GBDevice> devicesWithCalendar) {
        LOG.info("Setting broadcast receivers to: " + enable);
        if (enable && features == null) {
            throw new RuntimeException("features cannot be null when enabling receivers");
        }
        if (enable && initialized && features.supportsCalendarEvents()) {
            for (GBDevice deviceWithCalendar : devicesWithCalendar) {
                if (!deviceHasCalendarReceiverRegistered(deviceWithCalendar) && (!GBApplication.isRunningMarshmallowOrLater() || ContextCompat.checkSelfPermission(this, "android.permission.READ_CALENDAR") != -1)) {
                    CalendarReceiver receiver = new CalendarReceiver(this, deviceWithCalendar);
                    this.mCalendarReceiver.add(receiver);
                }
            }
        } else {
            for (CalendarReceiver registeredReceiver : this.mCalendarReceiver) {
                registeredReceiver.dispose();
            }
            this.mCalendarReceiver.clear();
        }
        if (enable) {
            if (this.mPhoneCallReceiver == null) {
                this.mPhoneCallReceiver = new PhoneCallReceiver();
                IntentFilter filter = new IntentFilter();
                filter.addAction("android.intent.action.PHONE_STATE");
                filter.addAction("android.intent.action.NEW_OUTGOING_CALL");
                filter.addAction("id.icapps.savera.MUTE_CALL");
                ContextCompat.registerReceiver(this, this.mPhoneCallReceiver, filter, 2);
            }
            if (this.mSMSReceiver == null) {
                this.mSMSReceiver = new SMSReceiver();
                ContextCompat.registerReceiver(this, this.mSMSReceiver, new IntentFilter("android.provider.Telephony.SMS_RECEIVED"), 2);
            }
            if (this.mPebbleReceiver == null) {
                this.mPebbleReceiver = new PebbleReceiver();
                ContextCompat.registerReceiver(this, this.mPebbleReceiver, new IntentFilter("com.getpebble.action.SEND_NOTIFICATION"), 2);
            }
            if (this.mMusicPlaybackReceiver == null && features.supportsMusicInfo()) {
                this.mMusicPlaybackReceiver = new MusicPlaybackReceiver();
                IntentFilter filter2 = new IntentFilter();
                for (String action : this.mMusicActions) {
                    filter2.addAction(action);
                }
                ContextCompat.registerReceiver(this, this.mMusicPlaybackReceiver, filter2, 2);
            }
            if (this.mTimeChangeReceiver == null) {
                this.mTimeChangeReceiver = new TimeChangeReceiver();
                IntentFilter filter3 = new IntentFilter();
                filter3.addAction("android.intent.action.TIME_SET");
                filter3.addAction("android.intent.action.TIMEZONE_CHANGED");
                filter3.addAction(TimeChangeReceiver.ACTION_DST_CHANGED_OR_PERIODIC_SYNC);
                ContextCompat.registerReceiver(this, this.mTimeChangeReceiver, filter3, 2);
                TimeChangeReceiver.ifEnabledScheduleNextDstChangeOrPeriodicSync(this);
            }
            if (this.mBlueToothPairingRequestReceiver == null) {
                this.mBlueToothPairingRequestReceiver = new BluetoothPairingRequestReceiver(this);
                ContextCompat.registerReceiver(this, this.mBlueToothPairingRequestReceiver, new IntentFilter("android.bluetooth.device.action.PAIRING_REQUEST"), 2);
            }
            if (this.mAlarmClockReceiver == null) {
                this.mAlarmClockReceiver = new AlarmClockReceiver();
                IntentFilter filter4 = new IntentFilter();
                filter4.addAction(AlarmClockReceiver.ALARM_ALERT_ACTION);
                filter4.addAction(AlarmClockReceiver.ALARM_DONE_ACTION);
                filter4.addAction(AlarmClockReceiver.GOOGLE_CLOCK_ALARM_ALERT_ACTION);
                filter4.addAction(AlarmClockReceiver.GOOGLE_CLOCK_ALARM_DONE_ACTION);
                ContextCompat.registerReceiver(this, this.mAlarmClockReceiver, filter4, 2);
            }
            if (this.mSilentModeReceiver == null) {
                this.mSilentModeReceiver = new SilentModeReceiver();
                IntentFilter filter5 = new IntentFilter();
                filter5.addAction("android.media.RINGER_MODE_CHANGED");
                ContextCompat.registerReceiver(this, this.mSilentModeReceiver, filter5, 2);
            }
            if (this.locationService == null) {
                this.locationService = new GBLocationService(this);
                LocalBroadcastManager.getInstance(this).registerReceiver(this.locationService, this.locationService.buildFilter());
            }
            if (this.mOsmandAidlHelper == null && features.supportsNavigation()) {
                this.mOsmandAidlHelper = new OsmandEventReceiver(getApplication());
            }
            if (features.supportsWeather()) {
                if (GBApplication.isRunningOreoOrLater()) {
                    if (this.mLineageOsWeatherReceiver == null) {
                        this.mLineageOsWeatherReceiver = new LineageOsWeatherReceiver();
                        ContextCompat.registerReceiver(this, this.mLineageOsWeatherReceiver, new IntentFilter("GB_UPDATE_WEATHER"), 2);
                    }
                } else if (this.mCMWeatherReceiver == null) {
                    this.mCMWeatherReceiver = new CMWeatherReceiver();
                    ContextCompat.registerReceiver(this, this.mCMWeatherReceiver, new IntentFilter("GB_UPDATE_WEATHER"), 2);
                }
                if (this.mTinyWeatherForecastGermanyReceiver == null) {
                    this.mTinyWeatherForecastGermanyReceiver = new TinyWeatherForecastGermanyReceiver();
                    ContextCompat.registerReceiver(this, this.mTinyWeatherForecastGermanyReceiver, new IntentFilter("de.kaffeemitkoffein.broadcast.WEATHERDATA"), 2);
                }
                if (this.mGenericWeatherReceiver == null) {
                    this.mGenericWeatherReceiver = new GenericWeatherReceiver();
                    ContextCompat.registerReceiver(this, this.mGenericWeatherReceiver, new IntentFilter(GenericWeatherReceiver.ACTION_GENERIC_WEATHER), 2);
                }
                if (this.mOmniJawsObserver == null) {
                    try {
                        this.mOmniJawsObserver = new OmniJawsObserver(new Handler());
                        getContentResolver().registerContentObserver(OmniJawsObserver.WEATHER_URI, true, this.mOmniJawsObserver);
                    } catch (PackageManager.NameNotFoundException e) {
                    }
                }
            }
            if (features.supportsSleepAsAndroid() && this.mSleepAsAndroidReceiver == null) {
                this.mSleepAsAndroidReceiver = new SleepAsAndroidReceiver();
                ContextCompat.registerReceiver(this, this.mSleepAsAndroidReceiver, new IntentFilter(), 2);
            }
            if (GBApplication.getPrefs().getBoolean("auto_fetch_enabled", false) && features.supportsActivityDataFetching() && this.mGBAutoFetchReceiver == null) {
                this.mGBAutoFetchReceiver = new GBAutoFetchReceiver();
                ContextCompat.registerReceiver(this, this.mGBAutoFetchReceiver, new IntentFilter("android.intent.action.USER_PRESENT"), 2);
                return;
            }
            return;
        }
        if (this.mPhoneCallReceiver != null) {
            unregisterReceiver(this.mPhoneCallReceiver);
            this.mPhoneCallReceiver = null;
        }
        if (this.mSMSReceiver != null) {
            unregisterReceiver(this.mSMSReceiver);
            this.mSMSReceiver = null;
        }
        if (this.mPebbleReceiver != null) {
            unregisterReceiver(this.mPebbleReceiver);
            this.mPebbleReceiver = null;
        }
        if (this.mMusicPlaybackReceiver != null) {
            unregisterReceiver(this.mMusicPlaybackReceiver);
            this.mMusicPlaybackReceiver = null;
        }
        if (this.mTimeChangeReceiver != null) {
            unregisterReceiver(this.mTimeChangeReceiver);
            this.mTimeChangeReceiver = null;
        }
        if (this.mBlueToothPairingRequestReceiver != null) {
            unregisterReceiver(this.mBlueToothPairingRequestReceiver);
            this.mBlueToothPairingRequestReceiver = null;
        }
        if (this.mAlarmClockReceiver != null) {
            unregisterReceiver(this.mAlarmClockReceiver);
            this.mAlarmClockReceiver = null;
        }
        if (this.mSilentModeReceiver != null) {
            unregisterReceiver(this.mSilentModeReceiver);
            this.mSilentModeReceiver = null;
        }
        if (this.locationService != null) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(this.locationService);
            this.locationService.stopAll();
            this.locationService = null;
        }
        if (this.mCMWeatherReceiver != null) {
            unregisterReceiver(this.mCMWeatherReceiver);
            this.mCMWeatherReceiver = null;
        }
        if (this.mLineageOsWeatherReceiver != null) {
            unregisterReceiver(this.mLineageOsWeatherReceiver);
            this.mLineageOsWeatherReceiver = null;
        }
        if (this.mOmniJawsObserver != null) {
            getContentResolver().unregisterContentObserver(this.mOmniJawsObserver);
            this.mOmniJawsObserver = null;
        }
        if (this.mTinyWeatherForecastGermanyReceiver != null) {
            unregisterReceiver(this.mTinyWeatherForecastGermanyReceiver);
            this.mTinyWeatherForecastGermanyReceiver = null;
        }
        if (this.mOsmandAidlHelper != null) {
            this.mOsmandAidlHelper.cleanupResources();
            this.mOsmandAidlHelper = null;
        }
        if (this.mGBAutoFetchReceiver != null) {
            unregisterReceiver(this.mGBAutoFetchReceiver);
            this.mGBAutoFetchReceiver = null;
        }
        if (this.mGenericWeatherReceiver != null) {
            unregisterReceiver(this.mGenericWeatherReceiver);
            this.mGenericWeatherReceiver = null;
        }
        if (this.mSleepAsAndroidReceiver != null) {
            unregisterReceiver(this.mSleepAsAndroidReceiver);
            this.mSleepAsAndroidReceiver = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCachedNotifications(GBDevice device) {
        ArrayList<Intent> notifCache = this.cachedNotifications.get(device.getAddress());
        if (notifCache == null) {
            return;
        }
        while (notifCache.size() > 0) {
            try {
                handleAction(notifCache.remove(0), DeviceService.ACTION_NOTIFICATION, device);
            } catch (DeviceNotFoundException e) {
                LOG.error("Error while sending cached notifications to " + device.getAliasOrName(), (Throwable) e);
                return;
            }
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (hasPrefs()) {
            getPrefs().getPreferences().unregisterOnSharedPreferenceChangeListener(this);
        }
        LOG.debug("DeviceCommunicationService is being destroyed");
        super.onDestroy();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        setReceiversEnableState(false, false, null, null);
        unregisterReceiver(this.mBlueToothConnectReceiver);
        this.mBlueToothConnectReceiver = null;
        unregisterReceiver(this.mAutoConnectInvervalReceiver);
        this.mAutoConnectInvervalReceiver.destroy();
        this.mAutoConnectInvervalReceiver = null;
        for (GBDevice device : getGBDevices()) {
            try {
                removeDeviceSupport(device);
            } catch (DeviceNotFoundException e) {
                e.printStackTrace();
            }
        }
        C2505GB.removeNotification(1, this);
        unregisterReceiver(this.bluetoothCommandReceiver);
        unregisterReceiver(this.deviceSettingsReceiver);
        unregisterReceiver(this.intentApiReceiver);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (GBPrefs.DEVICE_AUTO_RECONNECT.equals(key)) {
            Iterator<DeviceStruct> it = this.deviceStructs.iterator();
            while (it.hasNext()) {
                DeviceStruct deviceStruct = it.next();
                boolean autoReconnect = getPrefs().getAutoReconnect(deviceStruct.getDevice());
                deviceStruct.getDeviceSupport().setAutoReconnect(autoReconnect);
            }
        }
        if (GBPrefs.CHART_MAX_HEART_RATE.equals(key) || GBPrefs.CHART_MIN_HEART_RATE.equals(key)) {
            HeartRateUtils.getInstance().updateCachedHeartRatePreferences();
        }
        if (GBPrefs.PREF_ALLOW_INTENT_API.equals(key)) {
            this.allowBluetoothIntentApi = sharedPreferences.getBoolean(GBPrefs.PREF_ALLOW_INTENT_API, false);
            C2505GB.log("allowBluetoothIntentApi changed to " + this.allowBluetoothIntentApi, 1, null);
        }
    }

    protected boolean hasPrefs() {
        return getPrefs().getPreferences() != null;
    }

    public GBPrefs getPrefs() {
        return GBApplication.getPrefs();
    }

    public GBDevice[] getGBDevices() {
        GBDevice[] devices = new GBDevice[this.deviceStructs.size()];
        for (int i = 0; i < devices.length; i++) {
            devices[i] = this.deviceStructs.get(i).getDevice();
        }
        return devices;
    }
}
