package id.icapps.savera.service.devices.xiaomi.services;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.google.protobuf.InvalidProtocolBufferException;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventSleepStateDetection;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.deviceevents.GBDeviceEventWearState;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.xiaomi.XiaomiFWHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.SleepState;
import id.icapps.savera.model.WearingState;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.SilentMode;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiSystemService extends AbstractXiaomiService implements XiaomiDataUploadService.Callback {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int CMD_BATTERY = 1;
    public static final int CMD_CAMERA_REMOTE_GET = 7;
    public static final int CMD_CAMERA_REMOTE_SET = 8;
    public static final int CMD_CLOCK = 3;
    public static final int CMD_DEVICE_INFO = 2;
    public static final int CMD_DEVICE_STATE = 79;
    public static final int CMD_DEVICE_STATE_GET = 78;
    public static final int CMD_DISPLAY_ITEMS_GET = 29;
    public static final int CMD_DISPLAY_ITEMS_SET = 30;
    public static final int CMD_FIND_PHONE = 17;
    public static final int CMD_FIND_WATCH = 18;
    public static final int CMD_FIRMWARE_INSTALL = 5;
    public static final int CMD_LANGUAGE = 6;
    public static final int CMD_MISC_SETTING_GET = 14;
    public static final int CMD_MISC_SETTING_SET = 15;
    public static final int CMD_MISC_SETTING_SET_FROM_BAND = 42;
    public static final int CMD_PASSWORD_GET = 9;
    public static final int CMD_PASSWORD_SET = 21;
    public static final int CMD_SILENT_MODE_GET = 43;
    public static final int CMD_SILENT_MODE_SET_FROM_PHONE = 44;
    public static final int CMD_SILENT_MODE_SET_FROM_WATCH = 45;
    public static final int CMD_WIDGET_PARTS_GET = 53;
    public static final int CMD_WIDGET_SCREENS_GET = 51;
    public static final int CMD_WIDGET_SCREENS_SET = 52;
    public static final int CMD_WORKOUT_TYPES_GET = 39;
    public static final int COMMAND_TYPE = 2;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSystemService.class);
    private static final String PREF_SETTINGS_DISPLAY_ITEM_CODE = "xiaomi_settings_display_item_code";
    private final Runnable batteryStateRequestRunnable;
    private BatteryState currentBatteryState;
    private SleepState currentSleepDetectionState;
    private WearingState currentWearingState;
    private XiaomiFWHelper fwHelper;
    private final Handler handler;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-xiaomi-services-XiaomiSystemService, reason: not valid java name */
    public /* synthetic */ void m714x5df0ed89() {
        getSupport().sendCommand("get device status", 2, 78);
        getSupport().sendCommand("get battery state", 2, 1);
    }

    public XiaomiSystemService(XiaomiSupport support) {
        super(support);
        this.fwHelper = null;
        this.handler = new Handler(Looper.getMainLooper());
        this.batteryStateRequestRunnable = new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiSystemService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                XiaomiSystemService.this.m714x5df0ed89();
            }
        };
        this.currentWearingState = WearingState.UNKNOWN;
        this.currentBatteryState = BatteryState.UNKNOWN;
        this.currentSleepDetectionState = SleepState.UNKNOWN;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        getSupport().sendCommand("get device info", 2, 2);
        getSupport().sendCommand("get device status", 2, 78);
        getSupport().sendCommand("get battery state", 2, 1);
        getSupport().sendCommand("get password", 2, 9);
        getSupport().sendCommand("get display items", 2, 29);
        getSupport().sendCommand("get camera remote", 2, 7);
        getSupport().sendCommand("get widgets", 2, 51);
        getSupport().sendCommand("get widget parts", 2, 53);
        getSupport().sendCommand("get workout types", 2, 39);
        rearmBatteryStateRequestTimer();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command command) {
        switch (command.getSubtype()) {
            case 1:
                handleBattery(command.getSystem().getPower().getBattery());
                return;
            case 2:
                handleDeviceInfo(command.getSystem().getDeviceInfo());
                return;
            case 5:
                int status = command.getSystem().getFirmwareInstallResponse().getStatus();
                if (status != 0) {
                    LOG.warn("Invalid firmware install status {} for {}", Integer.valueOf(status), this.fwHelper.getId());
                    return;
                }
                LOG.debug("Firmware install status 0, uploading");
                setDeviceBusy();
                getSupport().getDataUploadService().setCallback(this);
                getSupport().getDataUploadService().requestUpload((byte) 32, this.fwHelper.getBytes());
                return;
            case 7:
                handleCameraRemote(command.getSystem().getCamera());
                return;
            case 8:
                LOG.debug("Got camera remote set ack, status={}", Integer.valueOf(command.getStatus()));
                return;
            case 9:
                handlePassword(command.getSystem().getPassword());
                return;
            case 15:
                LOG.debug("Got misc setting set ack, status={}", Integer.valueOf(command.getStatus()));
                return;
            case 17:
                LOG.debug("Got find phone: {}", Integer.valueOf(command.getSystem().getFindDevice()));
                if (command.hasSystem()) {
                    GBDeviceEventFindPhone gBDeviceEventFindPhone = new GBDeviceEventFindPhone();
                    if (command.getSystem().getFindDevice() == 0) {
                        gBDeviceEventFindPhone.event = GBDeviceEventFindPhone.Event.START;
                    } else {
                        gBDeviceEventFindPhone.event = GBDeviceEventFindPhone.Event.STOP;
                    }
                    getSupport().evaluateGBDeviceEvent(gBDeviceEventFindPhone);
                    return;
                }
                return;
            case 29:
                handleDisplayItems(command.getSystem().getDisplayItems());
                return;
            case 39:
                handleWorkoutTypes(command.getSystem().getWorkoutTypes());
                return;
            case 42:
                handleMiscSettingSet(command.getSystem().getMiscSettingSet());
                return;
            case 43:
                handlePhoneSilentModeGet();
                return;
            case 45:
                handlePhoneSilentModeSet(command.getSystem().getPhoneSilentModeSet());
                return;
            case 51:
                handleWidgetScreens(command.getSystem().getWidgetScreens());
                return;
            case 52:
                LOG.debug("Got widget screens set ack, status={}", Integer.valueOf(command.getStatus()));
                return;
            case 53:
                handleWidgetParts(command.getSystem().getWidgetParts());
                return;
            case 78:
                handleBasicDeviceState(command.getSystem().hasBasicDeviceState() ? command.getSystem().getBasicDeviceState() : null);
                return;
            case 79:
                handleDeviceState(command.getSystem().hasDeviceState() ? command.getSystem().getDeviceState() : null);
                return;
            default:
                LOG.warn("Unknown system command {}", Integer.valueOf(command.getSubtype()));
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -1613589672:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1176809824:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -729742942:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARMODE)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -378950577:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_INTERVAL)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -62823277:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_WIDGETS)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 668664119:
                if (config.equals(PasswordCapabilityImpl.PREF_PASSWORD)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 1332624644:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 1407822455:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_BATTERY_POLLING_ENABLE)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1755122745:
                if (config.equals(PasswordCapabilityImpl.PREF_PASSWORD_ENABLED)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 2126644916:
                if (config.equals(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE)) {
                    c = '\b';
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
            case 1:
                rearmBatteryStateRequestTimer();
                break;
            case 2:
                setWearMode();
                return true;
            case 3:
                setCameraRemoteConfig();
                return true;
            case 4:
                setLanguage();
                return true;
            case 5:
                setCurrentTime();
                return true;
            case 6:
            case 7:
                setPassword();
                return true;
            case '\b':
                setDisplayItems();
                return true;
            case '\t':
                setWidgets();
                return true;
        }
        return super.onSendConfiguration(config, prefs);
    }

    public void setLanguage() {
        String localeString = GBApplication.getDeviceSpecificSharedPrefs(getSupport().getDevice().getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if ("auto".equals(localeString)) {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (StringUtils.isNullOrEmpty(country)) {
                country = language;
            }
            localeString = language + "_" + country.toUpperCase();
        }
        LOG.info("Set language: {}", localeString);
        getSupport().sendCommand("set language", XiaomiProto.Command.newBuilder().setType(2).setSubtype(6).setSystem(XiaomiProto.System.newBuilder().setLanguage(XiaomiProto.Language.newBuilder().setCode(localeString.toLowerCase(Locale.ROOT)))).build());
    }

    public void setCurrentTime() {
        LOG.debug("Setting current time");
        Calendar now = GregorianCalendar.getInstance();
        TimeZone tz = TimeZone.getDefault();
        String timeFormat = getDevicePrefs().getTimeFormat();
        boolean is24hour = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H.equals(timeFormat);
        XiaomiProto.Clock clock = XiaomiProto.Clock.newBuilder().setTime(XiaomiProto.Time.newBuilder().setHour(now.get(11)).setMinute(now.get(12)).setSecond(now.get(13)).setMillisecond(now.get(14)).build()).setDate(XiaomiProto.Date.newBuilder().setYear(now.get(1)).setMonth(now.get(2) + 1).setDay(now.get(5)).build()).setTimezone(XiaomiProto.TimeZone.newBuilder().setZoneOffset(((now.get(15) / 1000) / 60) / 15).setDstOffset(((now.get(16) / 1000) / 60) / 15).setName(tz.getID()).build()).setIsNot24Hour(!is24hour).build();
        getSupport().sendCommand("set time", XiaomiProto.Command.newBuilder().setType(2).setSubtype(3).setSystem(XiaomiProto.System.newBuilder().setClock(clock).build()).build());
    }

    private void handleDeviceInfo(XiaomiProto.DeviceInfo deviceInfo) {
        LOG.debug("Got device info: fw={} hw={} sn={}", deviceInfo.getFirmware(), deviceInfo.getModel(), deviceInfo.getSerialNumber());
        GBDeviceEventVersionInfo gbDeviceEventVersionInfo = new GBDeviceEventVersionInfo();
        gbDeviceEventVersionInfo.fwVersion = deviceInfo.getFirmware();
        gbDeviceEventVersionInfo.hwVersion = deviceInfo.getModel();
        getSupport().evaluateGBDeviceEvent(gbDeviceEventVersionInfo);
        GBDeviceEventUpdateDeviceInfo gbDeviceEventUpdateDeviceInfo = new GBDeviceEventUpdateDeviceInfo("SERIAL: ", deviceInfo.getSerialNumber());
        getSupport().evaluateGBDeviceEvent(gbDeviceEventUpdateDeviceInfo);
    }

    private BatteryState convertBatteryStateFromRawValue(int chargerState) {
        switch (chargerState) {
            case 1:
                return BatteryState.BATTERY_CHARGING;
            case 2:
            case 3:
                return BatteryState.BATTERY_NORMAL;
            default:
                return BatteryState.UNKNOWN;
        }
    }

    private void handleBattery(XiaomiProto.Battery battery) {
        LOG.debug("Got battery: {}", Integer.valueOf(battery.getLevel()));
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.batteryIndex = 0;
        batteryInfo.level = battery.getLevel();
        if (battery.hasState()) {
            this.currentBatteryState = convertBatteryStateFromRawValue(battery.getState());
            if (this.currentBatteryState == BatteryState.UNKNOWN) {
                LOG.warn("Unknown battery state {}", Integer.valueOf(battery.getState()));
            }
        }
        batteryInfo.state = this.currentBatteryState;
        getSupport().evaluateGBDeviceEvent(batteryInfo);
        rearmBatteryStateRequestTimer();
    }

    private void setPassword() {
        Prefs prefs = getDevicePrefs();
        boolean passwordEnabled = prefs.getBoolean(PasswordCapabilityImpl.PREF_PASSWORD_ENABLED, false);
        String password = prefs.getString(PasswordCapabilityImpl.PREF_PASSWORD, null);
        LOG.info("Setting password: {}, {}", Boolean.valueOf(passwordEnabled), password);
        if (password == null || password.isEmpty()) {
            LOG.warn("Invalid password: {}", password);
        } else {
            XiaomiProto.Password.Builder passwordBuilder = XiaomiProto.Password.newBuilder().setState(passwordEnabled ? 2 : 1).setPassword(password);
            getSupport().sendCommand("set password", XiaomiProto.Command.newBuilder().setType(2).setSubtype(21).setSystem(XiaomiProto.System.newBuilder().setPassword(passwordBuilder).build()).build());
        }
    }

    private void handlePassword(XiaomiProto.Password password) {
        LOG.debug("Got device password");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences(PasswordCapabilityImpl.PREF_PASSWORD_ENABLED, Boolean.valueOf(password.getState() == 2));
        if (password.hasPassword()) {
            eventUpdatePreferences.withPreference(PasswordCapabilityImpl.PREF_PASSWORD, password.getPassword());
        }
        eventUpdatePreferences.withPreference(XiaomiPreferences.FEAT_PASSWORD, true);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void handleMiscSettingSet(XiaomiProto.MiscSettingSet miscSettingSet) {
        String wearMode;
        LOG.debug("Got misc setting set");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        if (miscSettingSet.hasWearingMode()) {
            switch (miscSettingSet.getWearingMode().getMode()) {
                case 0:
                    wearMode = "band";
                    break;
                case 1:
                    wearMode = "pebble";
                    break;
                case 2:
                    wearMode = "necklace";
                    break;
                default:
                    wearMode = null;
                    LOG.warn("Unknown wear mode {}", Integer.valueOf(miscSettingSet.getWearingMode().getMode()));
                    break;
            }
            eventUpdatePreferences.withPreference(XiaomiPreferences.FEAT_WEAR_MODE, Boolean.valueOf(wearMode != null)).withPreference(DeviceSettingsPreferenceConst.PREF_WEARMODE, wearMode);
        }
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setWearMode() {
        int wearModeInt;
        String wearMode = getDevicePrefs().getString(DeviceSettingsPreferenceConst.PREF_WEARMODE, "band");
        LOG.debug("Set wear mode to {}", wearMode);
        if ("band".equals(wearMode)) {
            wearModeInt = 0;
        } else if ("pebble".equals(wearMode)) {
            wearModeInt = 1;
        } else if ("necklace".equals(wearMode)) {
            wearModeInt = 2;
        } else {
            LOG.warn("Unknown wear mode {}", wearMode);
            return;
        }
        getSupport().sendCommand("set wear mode", XiaomiProto.Command.newBuilder().setType(2).setSubtype(15).setSystem(XiaomiProto.System.newBuilder().setMiscSettingSet(XiaomiProto.MiscSettingSet.newBuilder().setWearingMode(XiaomiProto.WearingMode.newBuilder().setMode(wearModeInt)))).build());
    }

    private void handleCameraRemote(XiaomiProto.Camera camera) {
        LOG.debug("Got camera remote enabled={}", Boolean.valueOf(camera.getEnabled()));
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_CAMERA_REMOTE, true).withPreference(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE, Boolean.valueOf(camera.getEnabled()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setCameraRemoteConfig() {
        boolean enabled = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE, false);
        LOG.debug("Set camera remote enabled={}", Boolean.valueOf(enabled));
        getSupport().sendCommand("set camera remote", XiaomiProto.Command.newBuilder().setType(2).setSubtype(8).setSystem(XiaomiProto.System.newBuilder().setCamera(XiaomiProto.Camera.newBuilder().setEnabled(enabled))).build());
    }

    private void setDisplayItems() {
        Prefs prefs = getDevicePrefs();
        List<String> allScreens = new ArrayList<>(prefs.getList(DeviceSettingsUtils.getPrefPossibleValuesKey(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE), Collections.emptyList()));
        List<String> allLabels = new ArrayList<>(prefs.getList(DeviceSettingsUtils.getPrefPossibleValueLabelsKey(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE), Collections.emptyList()));
        List<String> enabledScreens = new ArrayList<>(prefs.getList(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, Collections.emptyList()));
        String settingsCode = prefs.getString(PREF_SETTINGS_DISPLAY_ITEM_CODE, null);
        if (allScreens.isEmpty()) {
            LOG.warn("No list of all screens");
            return;
        }
        if (allScreens.size() != allLabels.size()) {
            LOG.warn("Mismatched allScreens ({}) and allLabels ({}) sizes - this should never happen", Integer.valueOf(allScreens.size()), Integer.valueOf(allLabels.size()));
            return;
        }
        Map<String, String> labelsMap = new HashMap<>();
        for (int i = 0; i < allScreens.size(); i++) {
            labelsMap.put(allScreens.get(i), allLabels.get(i));
        }
        LOG.debug("Setting display items: {}", enabledScreens);
        if (settingsCode != null && !enabledScreens.contains(settingsCode)) {
            enabledScreens.add(settingsCode);
        }
        boolean inMoreSection = false;
        XiaomiProto.DisplayItems.Builder displayItems = XiaomiProto.DisplayItems.newBuilder();
        for (String enabledScreen : enabledScreens) {
            if (enabledScreen.equals("more")) {
                inMoreSection = true;
            } else if (labelsMap.get(enabledScreen) != null) {
                XiaomiProto.DisplayItem.Builder displayItem = XiaomiProto.DisplayItem.newBuilder().setCode(enabledScreen).setName(labelsMap.get(enabledScreen)).setUnknown5(1);
                if (inMoreSection) {
                    displayItem.setInMoreSection(true);
                }
                if (enabledScreen.equals(settingsCode)) {
                    displayItem.setIsSettings(1);
                }
                displayItems.addDisplayItem(displayItem);
            }
        }
        for (String screen : allScreens) {
            if (!enabledScreens.contains(screen)) {
                displayItems.addDisplayItem(XiaomiProto.DisplayItem.newBuilder().setCode(screen).setName(labelsMap.get(screen)).setDisabled(true).setUnknown5(1));
            }
        }
        getSupport().sendCommand("set display items", XiaomiProto.Command.newBuilder().setType(2).setSubtype(30).setSystem(XiaomiProto.System.newBuilder().setDisplayItems(displayItems)).build());
    }

    private void handleDisplayItems(XiaomiProto.DisplayItems displayItems) {
        LOG.debug("Got {} display items", Integer.valueOf(displayItems.getDisplayItemCount()));
        List<String> allScreens = new ArrayList<>();
        List<String> allScreensLabels = new ArrayList<>();
        List<String> mainScreens = new ArrayList<>();
        ArrayList arrayList = new ArrayList();
        String settingsCode = null;
        Iterator<XiaomiProto.DisplayItem> it = displayItems.getDisplayItemList().iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            XiaomiProto.DisplayItem displayItem = it.next();
            allScreens.add(displayItem.getCode());
            allScreensLabels.add(displayItem.getName().replace(",", ""));
            if (!displayItem.getDisabled()) {
                if (displayItem.getInMoreSection()) {
                    arrayList.add(displayItem.getCode());
                } else {
                    mainScreens.add(displayItem.getCode());
                }
            }
            if (displayItem.getIsSettings() == 1) {
                settingsCode = displayItem.getCode();
            }
        }
        List<String> enabledScreens = new ArrayList<>(mainScreens);
        if (!arrayList.isEmpty()) {
            enabledScreens.add("more");
            enabledScreens.addAll(arrayList);
        }
        allScreens.add("more");
        allScreensLabels.add(getSupport().getContext().getString(R.string.menuitem_more));
        String allScreensPrefValue = StringUtils.join(",", (String[]) allScreens.toArray(new String[0])).toString();
        String allScreensLabelsPrefValue = StringUtils.join(",", (String[]) allScreensLabels.toArray(new String[0])).toString();
        String prefValue = StringUtils.join(",", (String[]) enabledScreens.toArray(new String[0])).toString();
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_DISPLAY_ITEMS, Boolean.valueOf(displayItems.getDisplayItemCount() > 0)).withPreference(DeviceSettingsUtils.getPrefPossibleValuesKey(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE), allScreensPrefValue).withPreference(DeviceSettingsUtils.getPrefPossibleValueLabelsKey(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE), allScreensLabelsPrefValue).withPreference(PREF_SETTINGS_DISPLAY_ITEM_CODE, settingsCode).withPreference(HuamiConst.PREF_DISPLAY_ITEMS_SORTABLE, prefValue);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void handleWorkoutTypes(XiaomiProto.WorkoutTypes workoutTypes) {
        LOG.debug("Got {} workout types", Integer.valueOf(workoutTypes.getWorkoutTypeCount()));
        List<String> codes = new ArrayList<>(workoutTypes.getWorkoutTypeCount());
        for (XiaomiProto.WorkoutType workoutType : workoutTypes.getWorkoutTypeList()) {
            codes.add(String.valueOf(workoutType.getType()));
        }
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.PREF_WORKOUT_TYPES, TextUtils.join(",", codes));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void handleWearingState(int newStateValue) {
        WearingState newState;
        switch (newStateValue) {
            case 1:
                newState = WearingState.WEARING;
                break;
            case 2:
                newState = WearingState.NOT_WEARING;
                break;
            default:
                LOG.warn("Unknown wearing state {}", Integer.valueOf(newStateValue));
                return;
        }
        LOG.debug("Current wearing state = {}, new wearing state = {}", this.currentWearingState, newState);
        if (this.currentWearingState != WearingState.UNKNOWN && this.currentWearingState != newState) {
            GBDeviceEventWearState event = new GBDeviceEventWearState();
            event.wearingState = newState;
            getSupport().evaluateGBDeviceEvent(event);
        }
        this.currentWearingState = newState;
    }

    private void handleSleepDetectionState(int newStateValue) {
        SleepState newState;
        switch (newStateValue) {
            case 1:
                newState = SleepState.ASLEEP;
                break;
            case 2:
                newState = SleepState.AWAKE;
                break;
            default:
                LOG.warn("Unknown sleep detection state {}", Integer.valueOf(newStateValue));
                return;
        }
        LOG.debug("Current sleep detection state = {}, new sleep detection state = {}", this.currentSleepDetectionState, newState);
        if (this.currentSleepDetectionState != SleepState.UNKNOWN && this.currentSleepDetectionState != newState) {
            GBDeviceEventSleepStateDetection event = new GBDeviceEventSleepStateDetection();
            event.sleepState = newState;
            getSupport().evaluateGBDeviceEvent(event);
        }
        this.currentSleepDetectionState = newState;
    }

    public void handlePhoneSilentModeGet() {
        LOG.debug("Watch requested phone silent mode");
        sendPhoneSilentMode(SilentMode.isPhoneInSilenceMode(getSupport().getDevice().getAddress()));
    }

    public void handlePhoneSilentModeSet(XiaomiProto.PhoneSilentModeSet phoneSilentModeSet) {
        boolean silent = phoneSilentModeSet.getPhoneSilentMode().getSilent();
        LOG.debug("Set phone silent mode = {}", Boolean.valueOf(silent));
        SilentMode.setPhoneSilentMode(getSupport().getDevice().getAddress(), silent);
    }

    private void sendPhoneSilentMode(boolean enabled) {
        getSupport().sendCommand("send phone silent mode = " + enabled, XiaomiProto.Command.newBuilder().setType(2).setSubtype(44).setSystem(XiaomiProto.System.newBuilder().setPhoneSilentModeSet(XiaomiProto.PhoneSilentModeSet.newBuilder().setPhoneSilentMode(XiaomiProto.PhoneSilentMode.newBuilder().setSilent(enabled)))).build());
    }

    public void handleBasicDeviceState(XiaomiProto.BasicDeviceState deviceState) {
        LOG.debug("Got basic device state: {}", deviceState);
        if (deviceState == null) {
            LOG.warn("Got null for BasicDeviceState, requesting battery state and returning");
            getSupport().sendCommand("request battery state", 2, 1);
            return;
        }
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences(XiaomiPreferences.FEAT_DEVICE_ACTIONS, true);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
        BatteryState newBatteryState = deviceState.getIsCharging() ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
        LOG.debug("Previous charging state: {}, new charging state: {}", this.currentBatteryState, newBatteryState);
        this.currentBatteryState = newBatteryState;
        if (!deviceState.hasBatteryLevel()) {
            getSupport().sendCommand("request battery state", 2, 1);
        } else {
            GBDeviceEventBatteryInfo event = new GBDeviceEventBatteryInfo();
            event.batteryIndex = 0;
            event.state = newBatteryState;
            event.level = deviceState.getBatteryLevel();
            getSupport().evaluateGBDeviceEvent(event);
        }
        SleepState newSleepState = deviceState.getIsUserAsleep() ? SleepState.ASLEEP : SleepState.AWAKE;
        LOG.debug("Previous sleep state: {}, new sleep state: {}", this.currentSleepDetectionState, newSleepState);
        if (this.currentSleepDetectionState != SleepState.UNKNOWN && this.currentSleepDetectionState != newSleepState) {
            GBDeviceEventSleepStateDetection event2 = new GBDeviceEventSleepStateDetection();
            event2.sleepState = newSleepState;
            getSupport().evaluateGBDeviceEvent(event2);
        }
        this.currentSleepDetectionState = newSleepState;
        WearingState newWearingState = deviceState.getIsWorn() ? WearingState.WEARING : WearingState.NOT_WEARING;
        LOG.debug("Previous wearing state: {}, new wearing state: {}", this.currentWearingState, newWearingState);
        if (this.currentWearingState != WearingState.UNKNOWN && this.currentWearingState != newWearingState) {
            GBDeviceEventWearState event3 = new GBDeviceEventWearState();
            event3.wearingState = newWearingState;
            getSupport().evaluateGBDeviceEvent(event3);
        }
        this.currentWearingState = newWearingState;
        rearmBatteryStateRequestTimer();
    }

    public void handleDeviceState(XiaomiProto.DeviceState deviceState) {
        LOG.debug("Got device state: {}", deviceState);
        if (deviceState == null) {
            LOG.warn("Got null for DeviceState, requesting battery state and returning");
            getSupport().sendCommand("request battery state", 2, 1);
            return;
        }
        if (deviceState.hasWearingState()) {
            handleWearingState(deviceState.getWearingState());
        }
        if (deviceState.hasChargingState()) {
            BatteryState newBatteryState = convertBatteryStateFromRawValue(deviceState.getChargingState());
            LOG.debug("Current battery state = {}, new battery state = {}", this.currentBatteryState, newBatteryState);
            if (this.currentBatteryState != newBatteryState) {
                this.currentBatteryState = newBatteryState;
            }
        }
        if (deviceState.hasSleepState()) {
            handleSleepDetectionState(deviceState.getSleepState());
        }
        getSupport().sendCommand("request battery state", 2, 1);
    }

    private void handleWidgetScreens(XiaomiProto.WidgetScreens widgetScreens) {
        LOG.debug("Got {} widget screens", Integer.valueOf(widgetScreens.getWidgetScreenCount()));
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.PREF_WIDGET_SCREENS, GB.hexdump(widgetScreens.toByteArray()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void handleWidgetParts(XiaomiProto.WidgetParts widgetParts) {
        LOG.debug("Got {} widget parts", Integer.valueOf(widgetParts.getWidgetPartCount()));
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_WIDGETS, Boolean.valueOf(widgetParts.getWidgetPartCount() > 0)).withPreference(XiaomiPreferences.PREF_WIDGET_PARTS, GB.hexdump(widgetParts.toByteArray()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setWidgets() {
        String hex = getDevicePrefs().getString(XiaomiPreferences.PREF_WIDGET_SCREENS, null);
        if (hex == null) {
            LOG.warn("raw widget screens hex is null");
            return;
        }
        try {
            XiaomiProto.WidgetScreens widgetScreens = XiaomiProto.WidgetScreens.parseFrom(GB.hexStringToByteArray(hex));
            LOG.debug("Setting {} widget screens", Integer.valueOf(widgetScreens.getWidgetScreenCount()));
            getSupport().sendCommand("set widgets", XiaomiProto.Command.newBuilder().setType(2).setSubtype(52).setSystem(XiaomiProto.System.newBuilder().setWidgetScreens(widgetScreens)).build());
        } catch (InvalidProtocolBufferException e) {
            LOG.warn("failed to parse raw widget screns hex");
        }
    }

    public void onFindPhone(boolean start) {
        LOG.debug("Find phone: {}", Boolean.valueOf(start));
        if (!start) {
            getSupport().sendCommand("find phone stop", XiaomiProto.Command.newBuilder().setType(2).setSubtype(17).setSystem(XiaomiProto.System.newBuilder().setFindDevice(1).build()).build());
        }
    }

    public void onFindWatch(boolean z) {
        LOG.debug("Find watch: {}", Boolean.valueOf(z));
        getSupport().sendCommand("find watch " + z, XiaomiProto.Command.newBuilder().setType(2).setSubtype(18).setSystem(XiaomiProto.System.newBuilder().setFindDevice(!z ? 1 : 0).build()).build());
    }

    public void installFirmware(XiaomiFWHelper fwHelper) {
        if (!fwHelper.isValid()) {
            throw new AssertionError();
        }
        if (!fwHelper.isFirmware()) {
            throw new AssertionError();
        }
        this.fwHelper = fwHelper;
        getSupport().sendCommand("install firmware " + fwHelper.getVersion(), XiaomiProto.Command.newBuilder().setType(2).setSubtype(5).setSystem(XiaomiProto.System.newBuilder().setFirmwareInstallRequest(XiaomiProto.FirmwareInstallRequest.newBuilder().setUnknown1(0).setUnknown2(0).setVersion(fwHelper.getVersion()).setMd5(GB.hexdump(CheckSums.md5(fwHelper.getBytes())).toLowerCase(Locale.ROOT)))).build());
    }

    private void setDeviceBusy() {
        GBDevice device = getSupport().getDevice();
        device.setBusyTask(getSupport().getContext().getString(R.string.updating_firmware));
        device.sendDeviceUpdateIntent(getSupport().getContext());
    }

    private void unsetDeviceBusy() {
        GBDevice device = getSupport().getDevice();
        if (device != null && device.isConnected()) {
            if (device.isBusy()) {
                device.unsetBusyTask();
                device.sendDeviceUpdateIntent(getSupport().getContext());
            }
            device.sendDeviceUpdateIntent(getSupport().getContext());
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadFinish(final boolean success) {
        LOG.debug("Firmware upload finished: {}", Boolean.valueOf(success));
        if (getSupport().getConnectionSpecificSupport() != null) {
            getSupport().getConnectionSpecificSupport().runOnQueue("firmware upload finish", new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiSystemService$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    XiaomiSystemService.this.m715xcc7da4db(success);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onUploadFinish$1$id-icapps-savera-service-devices-xiaomi-services-XiaomiSystemService, reason: not valid java name */
    public /* synthetic */ void m715xcc7da4db(boolean success) {
        int notificationMessage;
        getSupport().getDataUploadService().setCallback(null);
        if (success) {
            notificationMessage = R.string.updatefirmwareoperation_update_complete;
        } else {
            notificationMessage = R.string.updatefirmwareoperation_write_failed;
        }
        onUploadProgress(notificationMessage, 100, false);
        unsetDeviceBusy();
        this.fwHelper = null;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.XiaomiDataUploadService.Callback
    public void onUploadProgress(int progressPercent) {
        onUploadProgress(R.string.updatefirmwareoperation_update_in_progress, progressPercent, true);
    }

    public void onUploadProgress(int stringResource, int progressPercent, boolean ongoing) {
        getSupport().getConnectionSpecificSupport().onUploadProgress(stringResource, progressPercent, ongoing);
    }

    private void rearmBatteryStateRequestTimer() {
        this.handler.removeCallbacks(this.batteryStateRequestRunnable);
        DevicePrefs devicePrefs = getDevicePrefs();
        if (devicePrefs.getBatteryPollingEnabled()) {
            this.handler.postDelayed(this.batteryStateRequestRunnable, devicePrefs.getBatteryPollingIntervalMinutes() * 60 * 1000);
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void onDisconnect() {
        this.handler.removeCallbacks(this.batteryStateRequestRunnable);
    }
}
