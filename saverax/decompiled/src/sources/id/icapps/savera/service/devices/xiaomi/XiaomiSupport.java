package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.location.Location;
import android.net.Uri;
import android.os.Handler;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiFWHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.AbstractDeviceSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiCalendarService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiHealthService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiMusicService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiNotificationService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiPhonebookService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiScheduleService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiSystemService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiWatchfaceService;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiWeatherService;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiSupport extends AbstractDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSupport.class);
    private static final String[] EMOJI_SOURCE = {"😍", "😘", "😂", "😊", "😎", "😉", "💋", "👍", "🤣", "💕", "😀", "😄", "😭", "🥺", "🙏", "🥰", "🤔", "🔥", "😩", "😔", "😁", "👌", "😏", "😅", "🤍", "💔", "😌", "😢", "💙", "💜", "🎶", "😳", "💖", "🙌", "💯", "🙈", "😋", "😑", "😴", "😪", "😜", "😛", "😝", "😞", "😕", "💗", "👏", "😐", "👉", "💛", "💞", "💪", "🌹", "💀", "😱", "💘", "🤟", "😡", "📷", "🌸", "😈", "👈", "🎉", "💁", "🙊", "💚", "😫", "😤", "💓", "🌚", "👇", "😇", "👊", "👑", "😓", "😻", "🔴", "😥", "🤩", "😚", "😷", "👋", "💥", "🤭", "🌟", "🥱", "💩", "🚀"};
    private static final String[] EMOJI_TARGET = {"ꀂ", "ꀃ", "ꀄ", "ꀅ", "ꀆ", "ꀇ", "ꀈ", "ꀉ", "ꀊ", "ꀋ", "ꀌ", "ꀍ", "ꀎ", "ꀏ", "ꀑ", "ꀒ", "ꀓ", "ꀔ", "ꀗ", "ꀘ", "ꀙ", "ꀚ", "ꀛ", "ꀜ", "ꀝ", "ꀞ", "ꀟ", "ꀠ", "ꀡ", "ꀢ", "ꀤ", "ꀥ", "ꀦ", "ꀧ", "ꀨ", "ꀩ", "ꀫ", "ꀬ", "ꀭ", "ꀮ", "ꀯ", "ꀰ", "ꀱ", "ꀲ", "ꀳ", "ꀴ", "ꀵ", "ꀶ", "ꀷ", "ꀸ", "ꀹ", "ꀺ", "ꀻ", "ꀼ", "ꀽ", "ꀾ", "ꀿ", "ꁀ", "ꁁ", "ꁂ", "ꁃ", "ꁄ", "ꁅ", "ꁆ", "ꁇ", "ꁈ", "ꁉ", "ꁊ", "ꁍ", "ꁎ", "ꁏ", "ꁒ", "ꁓ", "ꁔ", "ꁕ", "ꁖ", "ꁗ", "ꁘ", "ꁙ", "ꁚ", "ꁜ", "ꁝ", "ꁞ", "ꁠ", "ꁡ", "ꁢ", "ꁣ", "ꁤ"};
    private final XiaomiAuthService authService = new XiaomiAuthService(this);
    private final XiaomiMusicService musicService = new XiaomiMusicService(this);
    private final XiaomiHealthService healthService = new XiaomiHealthService(this);
    private final XiaomiNotificationService notificationService = new XiaomiNotificationService(this);
    private final XiaomiScheduleService scheduleService = new XiaomiScheduleService(this);
    private final XiaomiWeatherService weatherService = new XiaomiWeatherService(this);
    private final XiaomiSystemService systemService = new XiaomiSystemService(this);
    private final XiaomiCalendarService calendarService = new XiaomiCalendarService(this);
    private final XiaomiWatchfaceService watchfaceService = new XiaomiWatchfaceService(this);
    private final XiaomiDataUploadService dataUploadService = new XiaomiDataUploadService(this);
    private final XiaomiPhonebookService phonebookService = new XiaomiPhonebookService(this);
    private String cachedFirmwareVersion = null;
    private XiaomiConnectionSupport connectionSupport = null;
    private final Map<Integer, AbstractXiaomiService> mServiceMap = new LinkedHashMap<Integer, AbstractXiaomiService>() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSupport.1
        {
            put(1, XiaomiSupport.this.authService);
            put(18, XiaomiSupport.this.musicService);
            put(8, XiaomiSupport.this.healthService);
            put(7, XiaomiSupport.this.notificationService);
            put(17, XiaomiSupport.this.scheduleService);
            put(10, XiaomiSupport.this.weatherService);
            put(2, XiaomiSupport.this.systemService);
            put(12, XiaomiSupport.this.calendarService);
            put(4, XiaomiSupport.this.watchfaceService);
            put(22, XiaomiSupport.this.dataUploadService);
            put(XiaomiPhonebookService.COMMAND_TYPE, XiaomiSupport.this.phonebookService);
        }
    };
    boolean parsingActivityFilesFromStorage = false;

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setAutoReconnect(boolean enabled) {
        super.setAutoReconnect(enabled);
        if (this.connectionSupport != null) {
            this.connectionSupport.setAutoReconnect(enabled);
        }
    }

    private DeviceCoordinator.ConnectionType getForcedConnectionTypeFromPrefs() {
        String connTypeAuto = getContext().getString(R.string.pref_force_connection_type_auto_value);
        String connTypePref = getDevicePrefs().getString(DeviceSettingsPreferenceConst.PREF_FORCE_CONNECTION_TYPE, connTypeAuto);
        if (getContext().getString(R.string.pref_force_connection_type_ble_value).equals(connTypePref)) {
            return DeviceCoordinator.ConnectionType.BLE;
        }
        if (getContext().getString(R.string.pref_force_connection_type_bt_classic_value).equals(connTypePref)) {
            return DeviceCoordinator.ConnectionType.BT_CLASSIC;
        }
        return DeviceCoordinator.ConnectionType.BOTH;
    }

    private XiaomiConnectionSupport createConnectionSpecificSupport() {
        DeviceCoordinator.ConnectionType connType = getCoordinator().getConnectionType();
        if (connType == DeviceCoordinator.ConnectionType.BOTH) {
            connType = getForcedConnectionTypeFromPrefs();
        }
        switch (connType) {
            case BLE:
            case BOTH:
                return new XiaomiBleSupport(this);
            case BT_CLASSIC:
                return new XiaomiSppSupport(this);
            default:
                LOG.error("Cannot create connection-specific support, unhanded {} connection type", connType);
                return null;
        }
    }

    public XiaomiConnectionSupport getConnectionSpecificSupport() {
        if (this.connectionSupport == null) {
            this.connectionSupport = createConnectionSpecificSupport();
        }
        return this.connectionSupport;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        if (getConnectionSpecificSupport() != null) {
            return getConnectionSpecificSupport().connect();
        }
        LOG.error("getConnectionSpecificSupport returned null, could not connect");
        return false;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
        if (this.connectionSupport != null) {
            XiaomiConnectionSupport connectionSupport = this.connectionSupport;
            this.connectionSupport = null;
            connectionSupport.dispose();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice device, BluetoothAdapter adapter, Context context) {
        if (device.getFirmwareVersion() != null) {
            setCachedFirmwareVersion(device.getFirmwareVersion());
        }
        super.setContext(device, adapter, context);
        for (AbstractXiaomiService service : this.mServiceMap.values()) {
            service.setContext(context);
        }
        if (getConnectionSpecificSupport() != null) {
            getConnectionSpecificSupport().setContext(device, adapter, context);
        }
    }

    public String getCachedFirmwareVersion() {
        return this.cachedFirmwareVersion;
    }

    public void setCachedFirmwareVersion(String version) {
        this.cachedFirmwareVersion = version;
    }

    public void onDisconnect() {
        for (AbstractXiaomiService service : this.mServiceMap.values()) {
            service.onDisconnect();
        }
    }

    public void handleCommandBytes(byte[] plainValue) {
        LOG.debug("Got command: {}", GB.hexdump(plainValue));
        try {
            XiaomiProto.Command cmd = XiaomiProto.Command.parseFrom(plainValue);
            AbstractXiaomiService service = this.mServiceMap.get(Integer.valueOf(cmd.getType()));
            if (service != null) {
                service.handleCommand(cmd);
            } else {
                LOG.warn("Unexpected watch command type {}", Integer.valueOf(cmd.getType()));
            }
        } catch (Exception e) {
            LOG.error("Failed to parse bytes as protobuf command payload", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        Prefs prefs = getDevicePrefs();
        for (AbstractXiaomiService service : this.mServiceMap.values()) {
            if (service.onSendConfiguration(config, prefs)) {
                return;
            }
        }
        LOG.warn("Unhandled config changed: {}", config);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        this.systemService.setCurrentTime();
        if (getCoordinator().supportsCalendarEvents()) {
            this.calendarService.syncCalendar();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        parseAllActivityFilesFromStorage();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
        this.systemService.onFindPhone(start);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        this.systemService.onFindWatch(start);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        this.musicService.onSetPhoneVolume(volume);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        this.healthService.onSetGpsLocation(location);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        this.scheduleService.onSetReminders(reminders);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        this.scheduleService.onSetWorldClocks(clocks);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        this.notificationService.onNotification(notificationSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        this.notificationService.onDeleteNotification(id2);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        this.scheduleService.onSetAlarms(alarms);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        this.notificationService.onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        this.notificationService.onSetCannedMessages(cannedMessagesSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        this.musicService.onSetMusicState(stateSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        this.musicService.onSetMusicInfo(musicSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        XiaomiFWHelper fwHelper = new XiaomiFWHelper(uri, getContext());
        if (!fwHelper.isValid()) {
            LOG.warn("Uri {} is not valid", uri);
            return;
        }
        if (fwHelper.isFirmware()) {
            this.systemService.installFirmware(fwHelper);
        } else if (fwHelper.isWatchface()) {
            this.watchfaceService.installWatchface(fwHelper);
        } else {
            LOG.warn("Unknown fwhelper for {}", uri);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        this.watchfaceService.requestWatchfaceList();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        if (start) {
            this.watchfaceService.setWatchface(uuid);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        this.watchfaceService.deleteWatchface(uuid);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        this.healthService.onFetchRecordedData(dataTypes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        this.healthService.onHeartRateTest();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        this.healthService.enableRealtimeStats(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        this.healthService.enableRealtimeStats(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        this.healthService.setHeartRateConfig();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        this.healthService.setHeartRateConfig();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        this.calendarService.onAddCalendarEvent(calendarEventSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        this.calendarService.onDeleteCalendarEvent(type, id2);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        this.weatherService.onSendWeather(weatherSpecs);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        this.phonebookService.setContacts(contacts);
    }

    public XiaomiCoordinator getCoordinator() {
        return (XiaomiCoordinator) this.gbDevice.getDeviceCoordinator();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onAuthSuccess() {
        LOG.info("onAuthSuccess");
        getConnectionSpecificSupport().onAuthSuccess();
        if (GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            this.systemService.setCurrentTime();
        }
        for (AbstractXiaomiService service : this.mServiceMap.values()) {
            service.initialize();
        }
    }

    public void sendCommand(String taskName, XiaomiProto.Command command) {
        getConnectionSpecificSupport().sendCommand(taskName, command);
    }

    public void sendCommand(String taskName, int type, int subtype) {
        sendCommand(taskName, XiaomiProto.Command.newBuilder().setType(type).setSubtype(subtype).build());
    }

    public XiaomiAuthService getAuthService() {
        return this.authService;
    }

    public XiaomiDataUploadService getDataUploadService() {
        return this.dataUploadService;
    }

    public XiaomiHealthService getHealthService() {
        return this.healthService;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public String customStringFilter(String inputString) {
        return StringUtils.replaceEach(inputString, EMOJI_SOURCE, EMOJI_TARGET);
    }

    private void parseAllActivityFilesFromStorage() {
        if (this.parsingActivityFilesFromStorage) {
            GB.toast(getContext(), "Already parsing!", 1, 3);
            return;
        }
        this.parsingActivityFilesFromStorage = true;
        LOG.info("Parsing all activity files from storage");
        try {
            File externalFilesDir = getCoordinator().getWritableExportDirectory(getDevice());
            File exportDir = new File(externalFilesDir, "rawFetchOperations");
            if (exportDir.exists() && exportDir.isDirectory()) {
                final File[] activityFiles = exportDir.listFiles(new FilenameFilter() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSupport$$ExternalSyntheticLambda2
                    @Override // java.io.FilenameFilter
                    public final boolean accept(File file, String str) {
                        boolean startsWith;
                        startsWith = str.startsWith("xiaomi_");
                        return startsWith;
                    }
                });
                if (activityFiles == null) {
                    LOG.error("activityFiles is null for {}", exportDir);
                    GB.toast(getContext(), "activityFiles is null for " + exportDir, 1, 3);
                    return;
                } else {
                    if (activityFiles.length == 0) {
                        LOG.error("No activity files found in {}", exportDir);
                        GB.toast(getContext(), "No activity files found in " + exportDir, 1, 3);
                        return;
                    }
                    GB.toast(getContext(), "Check notification for progress", 1, 1);
                    GB.updateTransferNotification("Parsing activity files", "...", true, 0, getContext());
                    final long[] lastNotificationUpdateTs = {System.currentTimeMillis()};
                    final Handler handler = new Handler(getContext().getMainLooper());
                    new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSupport$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            XiaomiSupport.this.m711x1b2cad7b(activityFiles, lastNotificationUpdateTs, handler);
                        }
                    }).start();
                    return;
                }
            }
            LOG.error("export directory {} not found", exportDir);
            GB.toast(getContext(), "export directory " + exportDir + " not found", 1, 3);
        } catch (Exception e) {
            LOG.error("Failed to parse from storage", (Throwable) e);
            GB.toast(getContext(), "Failed to parse from storage", 1, 3, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$parseAllActivityFilesFromStorage$3$id-icapps-savera-service-devices-xiaomi-XiaomiSupport, reason: not valid java name */
    public /* synthetic */ void m711x1b2cad7b(final File[] activityFiles, long[] lastNotificationUpdateTs, Handler handler) {
        int i = 0;
        try {
            final int[] i2 = {0};
            int length = activityFiles.length;
            int i3 = 0;
            while (i3 < length) {
                File activityFile = activityFiles[i3];
                i2[i] = i2[i] + 1;
                LOG.debug("Parsing {}", activityFile);
                long now = System.currentTimeMillis();
                if (now - lastNotificationUpdateTs[i] > 1500) {
                    lastNotificationUpdateTs[i] = now;
                    handler.post(new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSupport$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            XiaomiSupport.this.m709xc88402f9(i2, activityFiles);
                        }
                    });
                }
                try {
                    InputStream in = new FileInputStream(activityFile);
                    try {
                        byte[] data = FileUtils.readAll(in, 999999L);
                        in.close();
                        byte[] fileIdBytes = Arrays.copyOfRange(data, i, 7);
                        XiaomiActivityFileId fileId = XiaomiActivityFileId.from(fileIdBytes);
                        XiaomiActivityParser activityParser = XiaomiActivityParser.create(fileId);
                        if (activityParser == null) {
                            LOG.warn("Failed to find parser for {}", fileId);
                        } else {
                            try {
                                if (activityParser.parse(this, fileId, data)) {
                                    LOG.info("Successfully parsed {}", fileId);
                                } else {
                                    LOG.warn("Failed to parse {}", fileId);
                                }
                            } catch (Exception ex) {
                                LOG.error("Exception while parsing {}", fileId, ex);
                            }
                        }
                    } finally {
                        break;
                    }
                } catch (IOException ioe) {
                    LOG.error("Failed to read {}", activityFile, ioe);
                }
                i3++;
                i = 0;
            }
        } catch (Exception e) {
            LOG.error("Failed to parse from storage", (Throwable) e);
        }
        handler.post(new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSupport$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                XiaomiSupport.this.m710xf1d8583a();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$parseAllActivityFilesFromStorage$1$id-icapps-savera-service-devices-xiaomi-XiaomiSupport, reason: not valid java name */
    public /* synthetic */ void m709xc88402f9(int[] i, File[] activityFiles) {
        GB.updateTransferNotification("Parsing activity files", "File " + i[0] + " of " + activityFiles.length, true, (i[0] * 100) / activityFiles.length, getContext());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$parseAllActivityFilesFromStorage$2$id-icapps-savera-service-devices-xiaomi-XiaomiSupport, reason: not valid java name */
    public /* synthetic */ void m710xf1d8583a() {
        this.parsingActivityFilesFromStorage = false;
        GB.updateTransferNotification("", "", false, 100, getContext());
        GB.signalActivityDataFinish(getDevice());
    }

    public void setFeatureSupported(String featureKey, boolean supported) {
        LOG.debug("Setting feature {} -> {}", featureKey, supported ? "supported" : "not supported");
        evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(featureKey, Boolean.valueOf(supported)));
    }
}
