package id.icapps.savera.service.devices.huami.zeppos.services;

import android.text.TextUtils;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSettingsUtils;
import id.icapps.savera.capabilities.GpsCapability;
import id.icapps.savera.capabilities.WorkoutDetectionCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.huami.ActivateDisplayOnLift;
import id.icapps.savera.devices.huami.ActivateDisplayOnLiftSensitivity;
import id.icapps.savera.devices.huami.AlwaysOnDisplay;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.miband.DoNotDisturb;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiLanguageType;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsMenuType;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.MapUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class ZeppOsConfigService extends AbstractZeppOsService {
    private static final byte CMD_ACK = 6;
    private static final byte CMD_CAPABILITIES_REQUEST = 1;
    private static final byte CMD_CAPABILITIES_RESPONSE = 2;
    private static final byte CMD_REQUEST = 3;
    private static final byte CMD_RESPONSE = 4;
    private static final byte CMD_SET = 5;
    private static final short ENDPOINT = 10;
    private final Map<ConfigGroup, Byte> mGroupVersions;
    private boolean sentFitnessGoal;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsConfigService.class);
    private static final Map<String, ConfigArg> PREF_TO_CONFIG = new HashMap<String, ConfigArg>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.1
        {
            for (ConfigArg arg : ConfigArg.values()) {
                if (arg.getPrefKey() != null) {
                    if (containsKey(arg.getPrefKey())) {
                        ZeppOsConfigService.LOG.error("Duplicate config preference key: {}", arg);
                    } else {
                        put(arg.getPrefKey(), arg);
                    }
                }
            }
        }
    };
    private static final Map<Byte, Enum<?>> ALWAYS_ON_DISPLAY_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.2
        {
            put((byte) 0, AlwaysOnDisplay.OFF);
            put((byte) 1, AlwaysOnDisplay.AUTOMATIC);
            put((byte) 2, AlwaysOnDisplay.SCHEDULED);
            put((byte) 3, AlwaysOnDisplay.ALWAYS);
        }
    };
    private static final Map<Byte, String> NIGHT_MODE_MAP = new HashMap<Byte, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.3
        {
            put((byte) 0, "off");
            put((byte) 1, MiBandConst.PREF_NIGHT_MODE_SUNSET);
            put((byte) 2, "scheduled");
        }
    };
    private static final Map<Byte, Enum<?>> DND_MODE_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.4
        {
            put((byte) 0, DoNotDisturb.OFF);
            put((byte) 1, DoNotDisturb.SCHEDULED);
            put((byte) 2, DoNotDisturb.AUTOMATIC);
            put((byte) 3, DoNotDisturb.ALWAYS);
        }
    };
    private static final Map<Byte, Enum<?>> TEMPERATURE_UNIT_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.5
        {
            put((byte) 0, MiBandConst.DistanceUnit.METRIC);
            put((byte) 1, MiBandConst.DistanceUnit.IMPERIAL);
        }
    };
    private static final Map<Byte, String> TIME_FORMAT_MAP = new HashMap<Byte, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.6
        {
            put((byte) 0, DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H);
            put((byte) 1, DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H);
        }
    };
    private static final Map<Byte, Enum<?>> LIFT_WRIST_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.7
        {
            put((byte) 0, ActivateDisplayOnLift.OFF);
            put((byte) 1, ActivateDisplayOnLift.SCHEDULED);
            put((byte) 2, ActivateDisplayOnLift.ON);
            put((byte) 3, ActivateDisplayOnLift.SMART);
        }
    };
    private static final Map<Byte, Enum<?>> LIFT_WRIST_SENSITIVITY_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.8
        {
            put((byte) 0, ActivateDisplayOnLiftSensitivity.NORMAL);
            put((byte) 1, ActivateDisplayOnLiftSensitivity.SENSITIVE);
        }
    };
    private static final Map<Byte, String> WEARING_DIRECTION_MAP = new HashMap<Byte, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.9
        {
            put((byte) 0, "buttons_on_left");
            put((byte) 1, "buttons_on_right");
        }
    };
    private static final Map<Byte, String> OFFLINE_VOICE_LANGUAGE_MAP = new HashMap<Byte, String>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.10
        {
            put((byte) 1, "zh_CN");
            put((byte) 2, "en_US");
            put((byte) 3, "de_DE");
            put((byte) 4, "es_ES");
        }
    };
    private static final Map<Byte, Enum<?>> GPS_PRESET_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.11
        {
            put((byte) 0, GpsCapability.Preset.ACCURACY);
            put((byte) 1, GpsCapability.Preset.BALANCED);
            put((byte) 2, GpsCapability.Preset.POWER_SAVING);
            put((byte) 4, GpsCapability.Preset.CUSTOM);
        }
    };
    private static final Map<Byte, Enum<?>> GPS_BAND_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.12
        {
            put((byte) 0, GpsCapability.Band.SINGLE_BAND);
            put((byte) 1, GpsCapability.Band.DUAL_BAND);
        }
    };
    private static final Map<Byte, Enum<?>> GPS_COMBINATION_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.13
        {
            put((byte) 0, GpsCapability.Combination.LOW_POWER_GPS);
            put((byte) 1, GpsCapability.Combination.GPS);
            put((byte) 2, GpsCapability.Combination.GPS_BDS);
            put((byte) 3, GpsCapability.Combination.GPS_GLONASS);
            put((byte) 4, GpsCapability.Combination.GPS_GALILEO);
            put((byte) 5, GpsCapability.Combination.ALL_SATELLITES);
        }
    };
    private static final Map<Byte, Enum<?>> GPS_SATELLITE_SEARCH_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.14
        {
            put((byte) 0, GpsCapability.SatelliteSearch.SPEED_FIRST);
            put((byte) 1, GpsCapability.SatelliteSearch.ACCURACY_FIRST);
        }
    };
    private static final Map<Byte, Enum<?>> WORKOUT_DETECTION_CATEGORY_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.15
        {
            put((byte) 3, WorkoutDetectionCapability.Category.WALKING);
            put((byte) 40, WorkoutDetectionCapability.Category.INDOOR_WALKING);
            put((byte) 1, WorkoutDetectionCapability.Category.OUTDOOR_RUNNING);
            put((byte) 2, WorkoutDetectionCapability.Category.TREADMILL);
            put((byte) 4, WorkoutDetectionCapability.Category.OUTDOOR_CYCLING);
            put((byte) 6, WorkoutDetectionCapability.Category.POOL_SWIMMING);
            put((byte) 9, WorkoutDetectionCapability.Category.ELLIPTICAL);
            put((byte) 23, WorkoutDetectionCapability.Category.ROWING_MACHINE);
        }
    };
    private static final Map<Byte, Enum<?>> WORKOUT_DETECTION_SENSITIVITY_MAP = new HashMap<Byte, Enum<?>>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.16
        {
            put((byte) 0, WorkoutDetectionCapability.Sensitivity.HIGH);
            put((byte) 1, WorkoutDetectionCapability.Sensitivity.STANDARD);
            put((byte) 2, WorkoutDetectionCapability.Sensitivity.LOW);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public interface ValueDecoder<T> {
        String decode(T t);
    }

    public ZeppOsConfigService(ZeppOsSupport support) {
        super(support, true);
        this.mGroupVersions = new HashMap();
        this.sentFitnessGoal = false;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 10;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                handleCapabilitiesResponse(payload);
                return;
            case 3:
            case 5:
            default:
                LOG.warn("Unexpected configuration payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 4:
                if (payload[1] != 1) {
                    LOG.warn("Configuration response not success: {}", Byte.valueOf(payload[1]));
                    return;
                } else {
                    handle2021ConfigResponse(payload);
                    return;
                }
            case 6:
                LOG.info("Configuration ACK, status = {}", Byte.valueOf(payload[1]));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        write(builder, (byte) 1);
        requestAllConfigs(builder);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public boolean onSendConfiguration(String prefKey, Prefs prefs) {
        if (!PREF_TO_CONFIG.containsKey(prefKey)) {
            return false;
        }
        ConfigSetter configSetter = new ConfigSetter();
        if (!setConfig(prefs, prefKey, configSetter)) {
            return false;
        }
        try {
            TransactionBuilder builder = new TransactionBuilder("send config " + prefKey);
            configSetter.write(builder);
            builder.queue(getSupport().getQueue());
        } catch (Exception e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
        return true;
    }

    private void handleCapabilitiesResponse(byte[] payload) {
        int version = payload[1] & 255;
        LOG.info("Got config service version={}", Integer.valueOf(version));
        if (version > 3) {
            LOG.error("Unsupported config service version {}", Integer.valueOf(version));
            return;
        }
        int numGroups = payload[2] & 255;
        if (payload.length != numGroups + 3) {
            LOG.error("Unexpected config capabilities response length {} for {} groups", Integer.valueOf(payload.length), Integer.valueOf(numGroups));
            return;
        }
        for (int i = 0; i < numGroups; i++) {
            ConfigGroup configGroup = ConfigGroup.fromValue(payload[i + 3]);
            LOG.debug("Got supported config group {}: {}", String.format("0x%02x", Byte.valueOf(payload[i + 3])), configGroup);
        }
    }

    private void handle2021ConfigResponse(byte[] payload) {
        ConfigGroup configGroup = ConfigGroup.fromValue(payload[2]);
        if (configGroup == null) {
            LOG.warn("Unknown config type {}", String.format("0x%02x", Byte.valueOf(payload[2])));
            return;
        }
        byte version = payload[3];
        if (configGroup.getVersion() != version && (configGroup != ConfigGroup.HEALTH || version != 1)) {
            LOG.warn("Unexpected version {} for {}", String.format("0x%02x", Byte.valueOf(version)), configGroup);
            return;
        }
        this.mGroupVersions.put(configGroup, Byte.valueOf(version));
        boolean includesConstraints = payload[4] == 1;
        int numConfigs = payload[5] & 255;
        LOG.info("Got {} configs for {} version {}", Integer.valueOf(numConfigs), configGroup, Byte.valueOf(version));
        Map<String, Object> prefs = new ConfigParser(configGroup, includesConstraints).parse(numConfigs, ArrayUtils.subarray(payload, 6, payload.length));
        if (prefs == null) {
            return;
        }
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences(prefs);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
        if (getSupport().getDevice().isInitialized()) {
            if (prefs.containsKey(DeviceSettingsPreferenceConst.PREF_LANGUAGE) && prefs.get(DeviceSettingsPreferenceConst.PREF_LANGUAGE).equals("auto")) {
                getSupport().onSendConfiguration(DeviceSettingsPreferenceConst.PREF_LANGUAGE);
            }
            if (prefs.containsKey(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT) && prefs.get(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT).equals("auto")) {
                getSupport().onSendConfiguration(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT);
            }
        }
        if (configGroup == ConfigGroup.HEALTH && !this.sentFitnessGoal) {
            getSupport().onSendConfiguration("fitness_goal");
            this.sentFitnessGoal = true;
        }
    }

    public void requestAllConfigs(TransactionBuilder builder) {
        for (ConfigGroup configGroup : ConfigGroup.values()) {
            requestConfig(builder, configGroup);
        }
    }

    public void requestConfig(TransactionBuilder builder, ConfigGroup config) {
        requestConfig(builder, config, true, ConfigArg.getAllArgsForConfigGroup(config));
    }

    public void requestConfig(TransactionBuilder transactionBuilder, ConfigGroup configGroup, boolean z, List<ConfigArg> list) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(3);
        byteArrayOutputStream.write(z ? (byte) 1 : (byte) 0);
        byteArrayOutputStream.write(configGroup.getValue());
        byteArrayOutputStream.write(list.size());
        Iterator<ConfigArg> it = list.iterator();
        while (it.hasNext()) {
            byteArrayOutputStream.write(it.next().getCode());
        }
        write(transactionBuilder, byteArrayOutputStream.toByteArray());
    }

    /* loaded from: classes9.dex */
    public enum ConfigGroup {
        AGPS(0, 1),
        DISPLAY(1, 2),
        SOUND_AND_VIBRATION(3, 2),
        LOCKSCREEN(4, 1),
        WEARING_DIRECTION(5, 2),
        OFFLINE_VOICE(6, 2),
        LANGUAGE(7, 2),
        HEALTH(8, 2),
        WORKOUT(9, 1),
        SYSTEM(10, 1),
        BLUETOOTH(11, 1);

        private final byte value;
        private final byte version;

        ConfigGroup(int value, int version) {
            this.value = (byte) value;
            this.version = (byte) version;
        }

        public byte getValue() {
            return this.value;
        }

        public byte getVersion() {
            return this.version;
        }

        public static ConfigGroup fromValue(byte value) {
            for (ConfigGroup configGroup : values()) {
                if (configGroup.getValue() == value) {
                    return configGroup;
                }
            }
            return null;
        }
    }

    /* loaded from: classes9.dex */
    public enum ConfigType {
        BOOL(11),
        STRING(32),
        STRING_LIST(33),
        SHORT(1),
        INT(3),
        BYTE(16),
        BYTE_LIST(17),
        DATETIME_HH_MM(48),
        TIMESTAMP_MILLIS(64);

        private final byte value;

        ConfigType(int value) {
            this.value = (byte) value;
        }

        public byte getValue() {
            return this.value;
        }

        public static ConfigType fromValue(byte value) {
            for (ConfigType configType : values()) {
                if (configType.getValue() == value) {
                    return configType;
                }
            }
            return null;
        }
    }

    /* loaded from: classes9.dex */
    public enum ConfigArg {
        AGPS_UPDATE_TIME(ConfigGroup.AGPS, ConfigType.TIMESTAMP_MILLIS, 9, DeviceSettingsPreferenceConst.PREF_AGPS_UPDATE_TIME),
        AGPS_EXPIRE_TIME(ConfigGroup.AGPS, ConfigType.TIMESTAMP_MILLIS, 10, DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRE_TIME),
        SCREEN_AUTO_BRIGHTNESS(ConfigGroup.DISPLAY, ConfigType.BOOL, 1, DeviceSettingsPreferenceConst.PREF_SCREEN_AUTO_BRIGHTNESS),
        SCREEN_BRIGHTNESS(ConfigGroup.DISPLAY, ConfigType.SHORT, 2, DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS),
        SCREEN_TIMEOUT(ConfigGroup.DISPLAY, ConfigType.BYTE, 3, DeviceSettingsPreferenceConst.PREF_SCREEN_TIMEOUT),
        ALWAYS_ON_DISPLAY_MODE(ConfigGroup.DISPLAY, ConfigType.BYTE, 4, DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_MODE),
        ALWAYS_ON_DISPLAY_SCHEDULED_START(ConfigGroup.DISPLAY, ConfigType.DATETIME_HH_MM, 5, DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_START),
        ALWAYS_ON_DISPLAY_SCHEDULED_END(ConfigGroup.DISPLAY, ConfigType.DATETIME_HH_MM, 6, DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_END),
        LIFT_WRIST_MODE(ConfigGroup.DISPLAY, ConfigType.BYTE, 8, DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT),
        LIFT_WRIST_SCHEDULED_START(ConfigGroup.DISPLAY, ConfigType.DATETIME_HH_MM, 9, DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START),
        LIFT_WRIST_SCHEDULED_END(ConfigGroup.DISPLAY, ConfigType.DATETIME_HH_MM, 10, DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END),
        LIFT_WRIST_RESPONSE_SENSITIVITY(ConfigGroup.DISPLAY, ConfigType.BYTE, 11, DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_SENSITIVITY),
        SCREEN_ON_ON_NOTIFICATIONS(ConfigGroup.DISPLAY, ConfigType.BOOL, 12, DeviceSettingsPreferenceConst.PREF_SCREEN_ON_ON_NOTIFICATIONS),
        WORKOUT_KEEP_SCREEN_ON(ConfigGroup.DISPLAY, ConfigType.BOOL, 13, DeviceSettingsPreferenceConst.PREF_WORKOUT_KEEP_SCREEN_ON),
        ALWAYS_ON_DISPLAY_FOLLOW_WATCHFACE(ConfigGroup.DISPLAY, ConfigType.BOOL, 14, DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_FOLLOW_WATCHFACE),
        ALWAYS_ON_DISPLAY_STYLE(ConfigGroup.DISPLAY, ConfigType.STRING_LIST, 15, DeviceSettingsPreferenceConst.PREF_ALWAYS_ON_DISPLAY_STYLE),
        VOLUME(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.SHORT, 2, DeviceSettingsPreferenceConst.PREF_VOLUME),
        CROWN_VIBRATION(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.BOOL, 6, DeviceSettingsPreferenceConst.PREF_CROWN_VIBRATION),
        ALERT_TONE(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.BOOL, 7, DeviceSettingsPreferenceConst.PREF_ALERT_TONE),
        COVER_TO_MUTE(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.BOOL, 8, DeviceSettingsPreferenceConst.PREF_COVER_TO_MUTE),
        VIBRATE_FOR_ALERT(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.BOOL, 9, DeviceSettingsPreferenceConst.PREF_VIBRATE_FOR_ALERT),
        TEXT_TO_SPEECH(ConfigGroup.SOUND_AND_VIBRATION, ConfigType.BOOL, 10, DeviceSettingsPreferenceConst.PREF_TEXT_TO_SPEECH),
        WEARING_DIRECTION_BUTTONS(ConfigGroup.WEARING_DIRECTION, ConfigType.BYTE, 2, DeviceSettingsPreferenceConst.PREF_WEARDIRECTION),
        OFFLINE_VOICE_RESPOND_TURN_WRIST(ConfigGroup.OFFLINE_VOICE, ConfigType.BOOL, 1, DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPOND_TURN_WRIST),
        OFFLINE_VOICE_RESPOND_SCREEN_ON(ConfigGroup.OFFLINE_VOICE, ConfigType.BOOL, 2, DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPOND_SCREEN_ON),
        OFFLINE_VOICE_RESPONSE_DURING_SCREEN_LIGHTING(ConfigGroup.OFFLINE_VOICE, ConfigType.BOOL, 3, DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_RESPONSE_DURING_SCREEN_LIGHTING),
        OFFLINE_VOICE_LANGUAGE(ConfigGroup.OFFLINE_VOICE, ConfigType.BYTE, 4, DeviceSettingsPreferenceConst.PREF_OFFLINE_VOICE_LANGUAGE),
        PASSWORD_ENABLED(ConfigGroup.LOCKSCREEN, ConfigType.BOOL, 1, PasswordCapabilityImpl.PREF_PASSWORD_ENABLED),
        PASSWORD_TEXT(ConfigGroup.LOCKSCREEN, ConfigType.STRING, 2, PasswordCapabilityImpl.PREF_PASSWORD),
        LANGUAGE(ConfigGroup.LANGUAGE, ConfigType.BYTE, 1, DeviceSettingsPreferenceConst.PREF_LANGUAGE),
        LANGUAGE_FOLLOW_PHONE(ConfigGroup.LANGUAGE, ConfigType.BOOL, 2, null),
        HEART_RATE_ALL_DAY_MONITORING(ConfigGroup.HEALTH, ConfigType.BYTE, 1, "heartrate_measurement_interval"),
        HEART_RATE_HIGH_ALERTS(ConfigGroup.HEALTH, ConfigType.BYTE, 2, DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD),
        HEART_RATE_LOW_ALERTS(ConfigGroup.HEALTH, ConfigType.BYTE, 3, DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD),
        HEART_RATE_ACTIVITY_MONITORING(ConfigGroup.HEALTH, ConfigType.BOOL, 4, DeviceSettingsPreferenceConst.PREF_HEARTRATE_ACTIVITY_MONITORING),
        THIRD_PARTY_HR_SHARING(ConfigGroup.HEALTH, ConfigType.BOOL, 5, HuamiConst.PREF_EXPOSE_HR_THIRDPARTY),
        SLEEP_HIGH_ACCURACY_MONITORING(ConfigGroup.HEALTH, ConfigType.BOOL, 17, DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION),
        SLEEP_BREATHING_QUALITY_MONITORING(ConfigGroup.HEALTH, ConfigType.BOOL, 18, DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING),
        STRESS_MONITORING(ConfigGroup.HEALTH, ConfigType.BOOL, 19, DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING),
        STRESS_RELAXATION_REMINDER(ConfigGroup.HEALTH, ConfigType.BOOL, 20, DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER),
        SPO2_ALL_DAY_MONITORING(ConfigGroup.HEALTH, ConfigType.BOOL, 49, DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING),
        SPO2_LOW_ALERT(ConfigGroup.HEALTH, ConfigType.BYTE, 50, DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD),
        FITNESS_GOAL_NOTIFICATION(ConfigGroup.HEALTH, ConfigType.BOOL, 81, DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION),
        FITNESS_GOAL_STEPS(ConfigGroup.HEALTH, null, 82, null),
        FITNESS_GOAL_CALORIES(ConfigGroup.HEALTH, ConfigType.SHORT, 83, null),
        FITNESS_GOAL_WEIGHT(ConfigGroup.HEALTH, ConfigType.SHORT, 84, null),
        FITNESS_GOAL_SLEEP(ConfigGroup.HEALTH, ConfigType.SHORT, 85, null),
        FITNESS_GOAL_STANDING_TIME(ConfigGroup.HEALTH, ConfigType.SHORT, 86, null),
        FITNESS_GOAL_FAT_BURN_TIME(ConfigGroup.HEALTH, ConfigType.SHORT, 87, null),
        INACTIVITY_WARNINGS_ENABLED(ConfigGroup.HEALTH, ConfigType.BOOL, 65, DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE),
        INACTIVITY_WARNINGS_SCHEDULED_START(ConfigGroup.HEALTH, ConfigType.DATETIME_HH_MM, 66, DeviceSettingsPreferenceConst.PREF_INACTIVITY_START),
        INACTIVITY_WARNINGS_SCHEDULED_END(ConfigGroup.HEALTH, ConfigType.DATETIME_HH_MM, 67, DeviceSettingsPreferenceConst.PREF_INACTIVITY_END),
        INACTIVITY_WARNINGS_DND_ENABLED(ConfigGroup.HEALTH, ConfigType.BOOL, 68, DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND),
        INACTIVITY_WARNINGS_DND_SCHEDULED_START(ConfigGroup.HEALTH, ConfigType.DATETIME_HH_MM, 69, DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START),
        INACTIVITY_WARNINGS_DND_SCHEDULED_END(ConfigGroup.HEALTH, ConfigType.DATETIME_HH_MM, 70, DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END),
        WORKOUT_GPS_PRESET(ConfigGroup.WORKOUT, ConfigType.BYTE, 32, DeviceSettingsPreferenceConst.PREF_GPS_MODE_PRESET),
        WORKOUT_GPS_BAND(ConfigGroup.WORKOUT, ConfigType.BYTE, 33, DeviceSettingsPreferenceConst.PREF_GPS_BAND),
        WORKOUT_GPS_COMBINATION(ConfigGroup.WORKOUT, ConfigType.BYTE, 34, DeviceSettingsPreferenceConst.PREF_GPS_COMBINATION),
        WORKOUT_GPS_SATELLITE_SEARCH(ConfigGroup.WORKOUT, ConfigType.BYTE, 35, DeviceSettingsPreferenceConst.PREF_GPS_SATELLITE_SEARCH),
        WORKOUT_AGPS_EXPIRY_REMINDER_ENABLED(ConfigGroup.WORKOUT, ConfigType.BOOL, 48, DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_ENABLED),
        WORKOUT_AGPS_EXPIRY_REMINDER_TIME(ConfigGroup.WORKOUT, ConfigType.DATETIME_HH_MM, 49, DeviceSettingsPreferenceConst.PREF_AGPS_EXPIRY_REMINDER_TIME),
        WORKOUT_DETECTION_CATEGORY(ConfigGroup.WORKOUT, ConfigType.BYTE_LIST, 64, DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_CATEGORIES),
        WORKOUT_DETECTION_ALERT(ConfigGroup.WORKOUT, ConfigType.BOOL, 65, DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_ALERT),
        WORKOUT_DETECTION_SENSITIVITY(ConfigGroup.WORKOUT, ConfigType.BYTE, 66, DeviceSettingsPreferenceConst.PREF_WORKOUT_DETECTION_SENSITIVITY),
        WORKOUT_POOL_SWIMMING_SIZE(ConfigGroup.WORKOUT, ConfigType.BYTE, 81, null),
        TIME_FORMAT(ConfigGroup.SYSTEM, ConfigType.BYTE, 1, DeviceSettingsPreferenceConst.PREF_TIMEFORMAT),
        DATE_FORMAT(ConfigGroup.SYSTEM, ConfigType.STRING, 2, DeviceSettingsPreferenceConst.PREF_DATEFORMAT),
        DND_MODE(ConfigGroup.SYSTEM, ConfigType.BYTE, 10, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB),
        DND_SCHEDULED_START(ConfigGroup.SYSTEM, ConfigType.DATETIME_HH_MM, 11, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START),
        DND_SCHEDULED_END(ConfigGroup.SYSTEM, ConfigType.DATETIME_HH_MM, 12, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END),
        CALL_DELAY(ConfigGroup.SYSTEM, ConfigType.SHORT, 17, DeviceSettingsPreferenceConst.PREF_NOTIFICATION_DELAY_CALLS),
        TEMPERATURE_UNIT(ConfigGroup.SYSTEM, ConfigType.BYTE, 18, SettingsActivity.PREF_MEASUREMENT_SYSTEM),
        TIME_FORMAT_FOLLOWS_PHONE(ConfigGroup.SYSTEM, ConfigType.BOOL, 19, null),
        UPPER_BUTTON_LONG_PRESS(ConfigGroup.SYSTEM, ConfigType.STRING_LIST, 21, DeviceSettingsPreferenceConst.PREF_UPPER_BUTTON_LONG_PRESS),
        LOWER_BUTTON_PRESS(ConfigGroup.SYSTEM, ConfigType.STRING_LIST, 22, DeviceSettingsPreferenceConst.PREF_LOWER_BUTTON_SHORT_PRESS),
        DISPLAY_CALLER(ConfigGroup.SYSTEM, ConfigType.BOOL, 24, DeviceSettingsPreferenceConst.PREF_DISPLAY_CALLER),
        NIGHT_MODE_MODE(ConfigGroup.SYSTEM, ConfigType.BYTE, 27, MiBandConst.PREF_NIGHT_MODE),
        NIGHT_MODE_SCHEDULED_START(ConfigGroup.SYSTEM, ConfigType.DATETIME_HH_MM, 28, MiBandConst.PREF_NIGHT_MODE_START),
        NIGHT_MODE_SCHEDULED_END(ConfigGroup.SYSTEM, ConfigType.DATETIME_HH_MM, 29, MiBandConst.PREF_NIGHT_MODE_END),
        SLEEP_MODE_SLEEP_SCREEN(ConfigGroup.SYSTEM, ConfigType.BOOL, 33, DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SLEEP_SCREEN),
        SLEEP_MODE_SMART_ENABLE(ConfigGroup.SYSTEM, ConfigType.BOOL, 34, DeviceSettingsPreferenceConst.PREF_SLEEP_MODE_SMART_ENABLE),
        CAMERA_REMOTE(ConfigGroup.SYSTEM, ConfigType.BOOL, 35, DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE),
        BLUETOOTH_CONNECTED_ADVERTISING(ConfigGroup.BLUETOOTH, ConfigType.BOOL, 2, DeviceSettingsPreferenceConst.PREF_BT_CONNECTED_ADVERTISEMENT);

        private final byte code;
        private final ConfigGroup configGroup;
        private final ConfigType configType;
        private final String prefKey;

        ConfigArg(ConfigGroup configGroup, ConfigType configType, int code, String prefKey) {
            this.configGroup = configGroup;
            this.configType = configType;
            this.code = (byte) code;
            this.prefKey = prefKey;
        }

        public ConfigGroup getConfigGroup() {
            return this.configGroup;
        }

        public ConfigType getConfigType(Map<ConfigGroup, Byte> groupVersions) {
            if (this == FITNESS_GOAL_STEPS) {
                if (groupVersions == null) {
                    return ConfigType.INT;
                }
                Byte groupVersion = groupVersions.get(getConfigGroup());
                if (groupVersion == null) {
                    ZeppOsConfigService.LOG.error("Version for {} is not known", getConfigGroup());
                    return null;
                }
                switch (groupVersion.byteValue()) {
                    case 1:
                        return ConfigType.SHORT;
                    default:
                        return ConfigType.INT;
                }
            }
            return this.configType;
        }

        public byte getCode() {
            return this.code;
        }

        public String getPrefKey() {
            return this.prefKey;
        }

        public static ConfigArg fromCode(ConfigGroup configGroup, byte code) {
            for (ConfigArg arg : values()) {
                if (arg.getConfigGroup().equals(configGroup) && arg.getCode() == code) {
                    return arg;
                }
            }
            return null;
        }

        public static List<ConfigArg> getAllArgsForConfigGroup(ConfigGroup configGroup) {
            List<ConfigArg> configArgs = new ArrayList<>();
            for (ConfigArg arg : values()) {
                if (arg.getConfigGroup().equals(configGroup)) {
                    configArgs.add(arg);
                }
            }
            return configArgs;
        }
    }

    public boolean setConfig(Prefs prefs, String key, ConfigSetter setter) {
        ConfigArg configArg = PREF_TO_CONFIG.get(key);
        if (configArg == null) {
            LOG.error("Unknown pref key {}", key);
            return false;
        }
        switch (configArg.getConfigType(this.mGroupVersions)) {
            case BOOL:
                setter.setBoolean(configArg, prefs.getBoolean(key, false));
                return true;
            case STRING:
                String encodedString = encodeString(configArg, prefs.getString(key, null));
                if (encodedString != null) {
                    setter.setString(configArg, encodedString);
                    return true;
                }
                break;
            case STRING_LIST:
                String encodedStringList = encodeString(configArg, prefs.getString(key, null));
                if (encodedStringList != null) {
                    setter.setStringList(configArg, encodedStringList);
                    return true;
                }
                break;
            case SHORT:
                setter.setShort(configArg, (short) prefs.getInt(key, 0));
                return true;
            case INT:
                setter.setInt(configArg, prefs.getInt(key, 0));
                return true;
            case BYTE:
                Byte encodedByte = encodeByte(configArg, prefs.getString(key, null));
                if (encodedByte != null) {
                    setter.setByte(configArg, encodedByte.byteValue());
                    return true;
                }
                break;
            case BYTE_LIST:
                Set<String> byteListString = prefs.getStringSet(key, Collections.emptySet());
                byte[] encodedByteList = new byte[byteListString.size()];
                int i = 0;
                for (String s : byteListString) {
                    encodedByteList[i] = encodeByte(configArg, s).byteValue();
                    i++;
                }
                setter.setByteList(configArg, encodedByteList);
                return true;
            case DATETIME_HH_MM:
                setter.setHourMinute(configArg, prefs.getTimePreference(key, "00:00"));
                return true;
        }
        LOG.warn("Failed to set {}", configArg);
        return false;
    }

    private static String encodeString(ConfigArg configArg, String value) {
        if (value == null) {
            return null;
        }
        switch (configArg.ordinal()) {
            case 66:
                return value.replace("/", ".");
            case PebbleIconID.TV_SHOW /* 73 */:
            case PebbleIconID.BASKETBALL /* 74 */:
                String itemHex = (String) MapUtils.reverse(ZeppOsMenuType.displayItemNameLookup).get(value);
                if (itemHex != null) {
                    return itemHex;
                }
                Matcher matcher = Pattern.compile("^([0-9A-F]{8})$").matcher(value);
                if (matcher.matches()) {
                    LOG.debug("Sending unknown button press item {} as hex", value);
                    return value;
                }
                LOG.warn("Failed to map button press value {}", value);
                return null;
            default:
                return value;
        }
    }

    private static Byte encodeByte(ConfigArg configArg, String value) {
        if (value == null) {
            return null;
        }
        switch (configArg.ordinal()) {
            case 4:
            case 32:
            case 33:
            case 41:
                return Byte.valueOf((byte) Integer.parseInt(value));
            case 5:
                return encodeEnum(ALWAYS_ON_DISPLAY_MAP, value);
            case 8:
                return encodeEnum(LIFT_WRIST_MAP, value);
            case 11:
                return encodeEnum(LIFT_WRIST_SENSITIVITY_MAP, value);
            case 22:
                return encodeString(WEARING_DIRECTION_MAP, value);
            case 26:
                return encodeString(OFFLINE_VOICE_LANGUAGE_MAP, value);
            case 29:
                return languageLocaleToByte(value);
            case 31:
                return Byte.valueOf(encodeHeartRateAllDayMonitoring(value));
            case 55:
                return encodeEnum(GPS_PRESET_MAP, value);
            case 56:
                return encodeEnum(GPS_BAND_MAP, value);
            case PebbleIconID.NO_EVENTS /* 57 */:
                return encodeEnum(GPS_COMBINATION_MAP, value);
            case PebbleIconID.NOTIFICATION_BLACKBERRY_MESSENGER /* 58 */:
                return encodeEnum(GPS_SATELLITE_SEARCH_MAP, value);
            case 61:
                return encodeEnum(WORKOUT_DETECTION_CATEGORY_MAP, value);
            case 63:
                return encodeEnum(WORKOUT_DETECTION_SENSITIVITY_MAP, value);
            case 65:
                return encodeString(TIME_FORMAT_MAP, value);
            case 67:
                return encodeEnum(DND_MODE_MAP, value);
            case PebbleIconID.NOTIFICATION_WECHAT /* 71 */:
                return encodeEnum(TEMPERATURE_UNIT_MAP, value);
            case 76:
                return encodeString(NIGHT_MODE_MAP, value);
            default:
                LOG.error("No encoder for {}", configArg);
                return null;
        }
    }

    public static String getPrefMinKey(String key) {
        return String.format(Locale.ROOT, "%s_huami_2021_min", key);
    }

    public static String getPrefMaxKey(String key) {
        return String.format(Locale.ROOT, "%s_huami_2021_max", key);
    }

    public static boolean deviceHasConfig(Prefs devicePrefs, ConfigArg config) {
        return devicePrefs.getBoolean(DeviceSettingsUtils.getPrefKnownConfig(config.name()), false);
    }

    public ConfigSetter newSetter() {
        return new ConfigSetter();
    }

    /* loaded from: classes9.dex */
    public class ConfigSetter {
        private final Map<ConfigGroup, Map<ConfigArg, byte[]>> arguments = new LinkedHashMap();

        public ConfigSetter() {
        }

        public ConfigSetter setBoolean(ConfigArg configArg, boolean z) {
            checkArg(configArg, ConfigType.BOOL);
            putArgument(configArg, new byte[]{z ? (byte) 1 : (byte) 0});
            return this;
        }

        public ConfigSetter setString(ConfigArg arg, String value) {
            checkArg(arg, ConfigType.STRING);
            putArgument(arg, (value + "\u0000").getBytes(StandardCharsets.UTF_8));
            return this;
        }

        public ConfigSetter setStringList(ConfigArg arg, String value) {
            checkArg(arg, ConfigType.STRING_LIST);
            putArgument(arg, (value + "\u0000").getBytes(StandardCharsets.UTF_8));
            return this;
        }

        public ConfigSetter setShort(ConfigArg arg, short value) {
            checkArg(arg, ConfigType.SHORT);
            putArgument(arg, BLETypeConversions.fromUint16(value));
            return this;
        }

        public ConfigSetter setInt(ConfigArg arg, int value) {
            checkArg(arg, ConfigType.INT);
            putArgument(arg, BLETypeConversions.fromUint32(value));
            return this;
        }

        public ConfigSetter setByte(ConfigArg arg, byte value) {
            checkArg(arg, ConfigType.BYTE);
            putArgument(arg, new byte[]{value});
            return this;
        }

        public ConfigSetter setByteList(ConfigArg arg, byte[] values) {
            checkArg(arg, ConfigType.BYTE_LIST);
            putArgument(arg, ArrayUtils.addAll(new byte[]{(byte) values.length}, values));
            return this;
        }

        public ConfigSetter setHourMinute(ConfigArg arg, Date date) {
            checkArg(arg, ConfigType.DATETIME_HH_MM);
            Calendar calendar = GregorianCalendar.getInstance();
            calendar.setTime(date);
            putArgument(arg, new byte[]{(byte) calendar.get(11), (byte) calendar.get(12)});
            return this;
        }

        private void putArgument(ConfigArg arg, byte[] encodedValue) {
            Map<ConfigArg, byte[]> groupMap;
            if (this.arguments.containsKey(arg.getConfigGroup())) {
                groupMap = this.arguments.get(arg.getConfigGroup());
            } else {
                groupMap = new LinkedHashMap<>();
                this.arguments.put(arg.getConfigGroup(), groupMap);
            }
            groupMap.put(arg, encodedValue);
        }

        public byte[] encode(ConfigGroup configGroup) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Map<ConfigArg, byte[]> configArgMap = this.arguments.get(configGroup);
            try {
                baos.write(5);
                baos.write(configGroup.getValue());
                baos.write(configGroup.getVersion());
                baos.write(0);
                baos.write(configArgMap.size());
                for (Map.Entry<ConfigArg, byte[]> arg : configArgMap.entrySet()) {
                    ConfigType configType = arg.getKey().getConfigType(ZeppOsConfigService.this.mGroupVersions);
                    baos.write(arg.getKey().getCode());
                    baos.write(configType.getValue());
                    baos.write(arg.getValue());
                }
            } catch (IOException e) {
                ZeppOsConfigService.LOG.error("Failed to encode command", (Throwable) e);
            }
            return baos.toByteArray();
        }

        public void write(TransactionBuilder builder) {
            for (ConfigGroup configGroup : this.arguments.keySet()) {
                ZeppOsConfigService.this.write(builder, encode(configGroup));
            }
        }

        private void checkArg(ConfigArg arg, ConfigType expectedConfigType) {
            if (arg.getConfigType(ZeppOsConfigService.this.mGroupVersions) != null) {
                try {
                    if (!expectedConfigType.equals(arg.getConfigType(ZeppOsConfigService.this.mGroupVersions))) {
                        throw new IllegalArgumentException(String.format("Invalid arg type %s for %s, expected %s", expectedConfigType, arg, arg.getConfigType(ZeppOsConfigService.this.mGroupVersions)));
                    }
                } catch (IllegalArgumentException e) {
                    if (BuildConfig.DEBUG) {
                        ZeppOsConfigService.LOG.error(e.getMessage());
                        return;
                    }
                    throw e;
                }
            }
        }
    }

    /* loaded from: classes9.dex */
    public class ConfigParser {
        private final ConfigGroup configGroup;
        private final boolean includesConstraints;

        public ConfigParser(ConfigGroup configGroup, boolean includesConstraints) {
            this.configGroup = configGroup;
            this.includesConstraints = includesConstraints;
        }

        public Map<String, Object> parse(int expectedNumConfigs, byte[] bytes) {
            ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            Map<String, Object> prefs = new HashMap<>();
            int configCount = 0;
            while (buf.position() < buf.limit()) {
                if (configCount > expectedNumConfigs) {
                    ZeppOsConfigService.LOG.error("Got more configs than {}", Integer.valueOf(expectedNumConfigs));
                    return null;
                }
                byte configArgByte = buf.get();
                ConfigArg configArg = ConfigArg.fromCode(this.configGroup, configArgByte);
                if (configArg == null) {
                    ZeppOsConfigService.LOG.error("Unknown config {} for {}", String.format("0x%02x", Byte.valueOf(configArgByte)), this.configGroup);
                }
                byte configTypeByte = buf.get();
                ConfigType configType = ConfigType.fromValue(configTypeByte);
                if (configType != null) {
                    if (configArg != null && configType != configArg.getConfigType(ZeppOsConfigService.this.mGroupVersions)) {
                        ZeppOsConfigService.LOG.warn("Unexpected arg type {} for {}, expected {}", configType, configArg, configArg.getConfigType(ZeppOsConfigService.this.mGroupVersions));
                    }
                    Map<String, Object> argPrefs = null;
                    switch (configType) {
                        case BOOL:
                            ConfigBoolean valBoolean = ConfigBoolean.consume(buf);
                            if (valBoolean == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valBoolean);
                            if (configArg != null) {
                                argPrefs = convertBooleanToPrefs(configArg, valBoolean);
                                break;
                            }
                            break;
                        case STRING:
                            ConfigString valString = ConfigString.consume(buf, this.includesConstraints);
                            if (valString == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valString);
                            if (configArg != null) {
                                argPrefs = convertStringToPrefs(configArg, valString);
                                break;
                            }
                            break;
                        case STRING_LIST:
                            ConfigStringList valStringList = ConfigStringList.consume(buf, this.includesConstraints);
                            if (valStringList == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valStringList);
                            if (configArg != null) {
                                argPrefs = convertStringListToPrefs(configArg, valStringList);
                                break;
                            }
                            break;
                        case SHORT:
                            ConfigShort valShort = ConfigShort.consume(buf, this.includesConstraints);
                            if (valShort == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valShort);
                            if (configArg != null) {
                                argPrefs = convertShortToPrefs(configArg, valShort);
                                break;
                            }
                            break;
                        case INT:
                            ConfigInt valInt = ConfigInt.consume(buf, this.includesConstraints);
                            if (valInt == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valInt);
                            if (configArg != null) {
                                argPrefs = convertIntToPrefs(configArg, valInt);
                                break;
                            }
                            break;
                        case BYTE:
                            ConfigByte valByte = ConfigByte.consume(buf, this.includesConstraints);
                            if (valByte == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valByte);
                            if (configArg != null) {
                                argPrefs = convertByteToPrefs(configArg, valByte);
                                break;
                            }
                            break;
                        case BYTE_LIST:
                            ConfigByteList valByteList = ConfigByteList.consume(buf, this.includesConstraints);
                            if (valByteList == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valByteList);
                            if (configArg != null) {
                                argPrefs = convertByteListToPrefs(configArg, valByteList);
                                break;
                            }
                            break;
                        case DATETIME_HH_MM:
                            ConfigDatetimeHhMm valHhMm = ConfigDatetimeHhMm.consume(buf);
                            if (valHhMm == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valHhMm);
                            if (configArg != null) {
                                argPrefs = convertDatetimeHhMmToPrefs(configArg, valHhMm);
                                break;
                            }
                            break;
                        case TIMESTAMP_MILLIS:
                            ConfigTimestamp valTimestamp = ConfigTimestamp.consume(buf);
                            if (valTimestamp == null) {
                                ZeppOsConfigService.LOG.error("Failed to parse {} for {}", configType, configArg);
                                return prefs;
                            }
                            ZeppOsConfigService.LOG.info("Got {} ({}) = {}", configArg, String.format("0x%02x", Byte.valueOf(configArgByte)), valTimestamp);
                            if (configArg == null) {
                                break;
                            } else {
                                argPrefs = convertTimestampToPrefs(configArg, valTimestamp);
                                break;
                            }
                        default:
                            ZeppOsConfigService.LOG.error("No parser for {}", configArg);
                            return prefs;
                    }
                    if (argPrefs == null) {
                        ZeppOsConfigService.LOG.warn("Unhandled {} pref of type {}", configType, configArg);
                    }
                    if (configArg != null && argPrefs != null && configType == configArg.getConfigType(ZeppOsConfigService.this.mGroupVersions)) {
                        prefs.put(DeviceSettingsUtils.getPrefKnownConfig(configArg.name()), true);
                        if (argPrefs.containsKey(DeviceSettingsPreferenceConst.PREF_LANGUAGE) && prefs.containsKey(DeviceSettingsPreferenceConst.PREF_LANGUAGE) && Objects.equals(prefs.get(DeviceSettingsPreferenceConst.PREF_LANGUAGE), "auto")) {
                            argPrefs.remove(DeviceSettingsPreferenceConst.PREF_LANGUAGE);
                        }
                        if (argPrefs.containsKey(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT) && prefs.containsKey(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT) && Objects.equals(prefs.get(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT), "auto")) {
                            argPrefs.remove(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT);
                        }
                        prefs.putAll(argPrefs);
                    }
                    configCount++;
                } else {
                    ZeppOsConfigService.LOG.error("Unknown type {} for {}", String.format("0x%02x", Byte.valueOf(configTypeByte)), configArg);
                    return prefs;
                }
            }
            return prefs;
        }

        private Map<String, Object> convertBooleanToPrefs(ConfigArg configArg, ConfigBoolean value) {
            switch (configArg.ordinal()) {
                case 30:
                    if (value.getValue()) {
                        return singletonMap(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
                    }
                    return Collections.emptyMap();
                case 72:
                    if (value.getValue()) {
                        return singletonMap(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, "auto");
                    }
                    return Collections.emptyMap();
                default:
                    if (configArg.getPrefKey() != null) {
                        return singletonMap(configArg.getPrefKey(), Boolean.valueOf(value.getValue()));
                    }
                    return null;
            }
        }

        private Map<String, Object> convertStringToPrefs(ConfigArg configArg, ConfigString str) {
            switch (configArg.ordinal()) {
                case 66:
                    return singletonMap(DeviceSettingsPreferenceConst.PREF_DATEFORMAT, str.getValue().replace(".", "/").toUpperCase(Locale.ROOT));
                default:
                    if (configArg.getPrefKey() != null) {
                        return singletonMap(configArg.getPrefKey(), str.getValue());
                    }
                    return null;
            }
        }

        private Map<String, Object> convertStringListToPrefs(ConfigArg configArg, ConfigStringList str) {
            ValueDecoder<String> decoder;
            List<String> possibleValues = str.getPossibleValues();
            boolean includesConstraints = !possibleValues.isEmpty();
            Map<String, Object> prefs = null;
            switch (configArg.ordinal()) {
                case PebbleIconID.TV_SHOW /* 73 */:
                case PebbleIconID.BASKETBALL /* 74 */:
                    final Map<String, String> map = ZeppOsMenuType.displayItemNameLookup;
                    Objects.requireNonNull(map);
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda0
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            return (String) map.get((String) obj);
                        }
                    };
                    break;
                default:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda10
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            return ZeppOsConfigService.ConfigParser.lambda$convertStringListToPrefs$0((String) obj);
                        }
                    };
                    break;
            }
            if (configArg.getPrefKey() != null) {
                prefs = singletonMap(configArg.getPrefKey(), decoder.decode(str.getValue()));
                if (includesConstraints) {
                    prefs.put(DeviceSettingsUtils.getPrefPossibleValuesKey(configArg.getPrefKey()), decodeStringValues(possibleValues, decoder));
                }
            }
            return prefs;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ String lambda$convertStringListToPrefs$0(String a) {
            return a;
        }

        private Map<String, Object> convertShortToPrefs(ConfigArg configArg, ConfigShort value) {
            Map<String, Object> prefs;
            if (configArg.getPrefKey() != null) {
                if (configArg == ConfigArg.CALL_DELAY) {
                    prefs = singletonMap(configArg.getPrefKey(), String.valueOf((int) value.getValue()));
                } else {
                    prefs = singletonMap(configArg.getPrefKey(), Short.valueOf(value.getValue()));
                }
                if (value.isMinMaxKnown()) {
                    prefs.put(ZeppOsConfigService.getPrefMinKey(configArg.getPrefKey()), Short.valueOf(value.getMin()));
                    prefs.put(ZeppOsConfigService.getPrefMaxKey(configArg.getPrefKey()), Short.valueOf(value.getMax()));
                }
                return prefs;
            }
            return null;
        }

        private Map<String, Object> convertIntToPrefs(ConfigArg configArg, ConfigInt value) {
            if (configArg.getPrefKey() != null) {
                Map<String, Object> prefs = singletonMap(configArg.getPrefKey(), Integer.valueOf(value.getValue()));
                if (value.isMinMaxKnown()) {
                    prefs.put(ZeppOsConfigService.getPrefMinKey(configArg.getPrefKey()), Integer.valueOf(value.getMin()));
                    prefs.put(ZeppOsConfigService.getPrefMaxKey(configArg.getPrefKey()), Integer.valueOf(value.getMax()));
                }
                return prefs;
            }
            return null;
        }

        private Map<String, Object> convertTimestampToPrefs(ConfigArg configArg, ConfigTimestamp value) {
            if (configArg.getPrefKey() != null) {
                return singletonMap(configArg.getPrefKey(), Long.valueOf(value.getValue()));
            }
            return null;
        }

        private Map<String, Object> convertDatetimeHhMmToPrefs(ConfigArg configArg, ConfigDatetimeHhMm hhmm) {
            if (configArg.getPrefKey() != null) {
                return singletonMap(configArg.getPrefKey(), hhmm.getValue());
            }
            return null;
        }

        private Map<String, Object> convertByteListToPrefs(ConfigArg configArg, ConfigByteList value) {
            byte[] possibleValues = value.getPossibleValues();
            boolean includesConstraints = possibleValues != null && possibleValues.length > 0;
            Map<String, Object> prefs = null;
            switch (configArg.ordinal()) {
                case 61:
                    ValueDecoder<Byte> decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda11
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.WORKOUT_DETECTION_CATEGORY_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    if (configArg.getPrefKey() != null) {
                        List<String> valuesList = decodeByteValues(value.getValues(), decoder);
                        prefs = singletonMap(configArg.getPrefKey(), new HashSet(valuesList));
                        if (includesConstraints) {
                            prefs.put(DeviceSettingsUtils.getPrefPossibleValuesKey(configArg.getPrefKey()), TextUtils.join(",", decodeByteValues(possibleValues, decoder)));
                        }
                    }
                    return prefs;
                default:
                    ZeppOsConfigService.LOG.warn("No decoder for {}", configArg);
                    return null;
            }
        }

        private Map<String, Object> convertByteToPrefs(ConfigArg configArg, ConfigByte value) {
            ValueDecoder<Byte> decoder;
            byte[] possibleValues = value.getPossibleValues();
            boolean includesConstraints = value.getPossibleValues().length > 0;
            Map<String, Object> prefs = null;
            switch (configArg.ordinal()) {
                case 4:
                case 32:
                case 33:
                case 41:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda4
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String format;
                            format = String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Integer.valueOf(((Byte) obj).byteValue() & 255));
                            return format;
                        }
                    };
                    break;
                case 5:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda12
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.ALWAYS_ON_DISPLAY_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 8:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda1
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.LIFT_WRIST_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 11:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda2
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.LIFT_WRIST_SENSITIVITY_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 22:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda9
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeString;
                            decodeString = ZeppOsConfigService.decodeString(ZeppOsConfigService.WEARING_DIRECTION_MAP, ((Byte) obj).byteValue());
                            return decodeString;
                        }
                    };
                    break;
                case 26:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda13
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeString;
                            decodeString = ZeppOsConfigService.decodeString(ZeppOsConfigService.OFFLINE_VOICE_LANGUAGE_MAP, ((Byte) obj).byteValue());
                            return decodeString;
                        }
                    };
                    break;
                case 29:
                    String language = ZeppOsConfigService.languageByteToLocale(value.getValue());
                    if (language != null) {
                        prefs = singletonMap(configArg.getPrefKey(), language);
                        if (includesConstraints) {
                            List<String> possibleLanguages = new ArrayList<>();
                            possibleLanguages.add("auto");
                            for (byte possibleValue : value.getPossibleValues()) {
                                possibleLanguages.add(ZeppOsConfigService.languageByteToLocale(possibleValue));
                            }
                            possibleLanguages.removeAll(Collections.singleton(null));
                            prefs.put(DeviceSettingsUtils.getPrefPossibleValuesKey(configArg.getPrefKey()), TextUtils.join(",", possibleLanguages));
                        }
                    }
                    decoder = null;
                    break;
                case 31:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda3
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            return ZeppOsConfigService.decodeHeartRateAllDayMonitoring(((Byte) obj).byteValue());
                        }
                    };
                    break;
                case 55:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda14
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.GPS_PRESET_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 56:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda15
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.GPS_BAND_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case PebbleIconID.NO_EVENTS /* 57 */:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda16
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.GPS_COMBINATION_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case PebbleIconID.NOTIFICATION_BLACKBERRY_MESSENGER /* 58 */:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda17
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.GPS_SATELLITE_SEARCH_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 63:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda18
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.WORKOUT_DETECTION_SENSITIVITY_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 65:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda5
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeString;
                            decodeString = ZeppOsConfigService.decodeString(ZeppOsConfigService.TIME_FORMAT_MAP, ((Byte) obj).byteValue());
                            return decodeString;
                        }
                    };
                    break;
                case 67:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda6
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.DND_MODE_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case PebbleIconID.NOTIFICATION_WECHAT /* 71 */:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda7
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeEnum;
                            decodeEnum = ZeppOsConfigService.decodeEnum(ZeppOsConfigService.TEMPERATURE_UNIT_MAP, ((Byte) obj).byteValue());
                            return decodeEnum;
                        }
                    };
                    break;
                case 76:
                    decoder = new ValueDecoder() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService$ConfigParser$$ExternalSyntheticLambda8
                        @Override // id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ValueDecoder
                        public final String decode(Object obj) {
                            String decodeString;
                            decodeString = ZeppOsConfigService.decodeString(ZeppOsConfigService.NIGHT_MODE_MAP, ((Byte) obj).byteValue());
                            return decodeString;
                        }
                    };
                    break;
                default:
                    decoder = null;
                    break;
            }
            if (decoder != null) {
                prefs = singletonMap(configArg.getPrefKey(), decoder.decode(Byte.valueOf(value.getValue())));
                if (includesConstraints) {
                    prefs.put(DeviceSettingsUtils.getPrefPossibleValuesKey(configArg.getPrefKey()), TextUtils.join(",", decodeByteValues(possibleValues, decoder)));
                }
            }
            return prefs;
        }

        private List<String> decodeByteValues(byte[] values, ValueDecoder<Byte> decoder) {
            List<String> decoded = new ArrayList<>(values.length);
            for (byte b : values) {
                String decodedByte = decoder.decode(Byte.valueOf(b));
                if (decodedByte != null) {
                    decoded.add(decodedByte);
                } else {
                    decoded.add(String.format("0x%x", Byte.valueOf(b)));
                }
            }
            decoded.removeAll(Collections.singleton(null));
            return decoded;
        }

        private String decodeStringValues(List<String> values, ValueDecoder<String> decoder) {
            List<String> decoded = new ArrayList<>(values.size());
            for (String str : values) {
                String decodedStr = decoder.decode(str);
                if (decodedStr != null) {
                    decoded.add(decodedStr);
                } else {
                    decoded.add(str);
                }
            }
            if (decoded.isEmpty()) {
                return null;
            }
            return TextUtils.join(",", decoded);
        }

        private Map<String, Object> singletonMap(final String key, final Object value) {
            if (key == null) {
                ZeppOsConfigService.LOG.error("Null key in prefs update");
                if (BuildConfig.DEBUG) {
                    throw new IllegalStateException("Null key in prefs update");
                }
                return Collections.emptyMap();
            }
            return new HashMap<String, Object>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsConfigService.ConfigParser.1
                {
                    put(key, value);
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigBoolean {
        private final boolean value;

        public ConfigBoolean(boolean value) {
            this.value = value;
        }

        public boolean getValue() {
            return this.value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigBoolean consume(ByteBuffer buf) {
            return new ConfigBoolean(buf.get() == 1);
        }

        public String toString() {
            return String.format("ConfigBoolean{value=%s}", Boolean.valueOf(this.value));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigString {
        private final int maxLength;
        private final String value;

        public ConfigString(String value, int maxLength) {
            this.value = value;
            this.maxLength = maxLength;
        }

        public String getValue() {
            return this.value;
        }

        public int getMaxLength() {
            return this.maxLength;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigString consume(ByteBuffer buf, boolean includesConstraints) {
            String value = StringUtils.untilNullTerminator(buf);
            if (value == null) {
                ZeppOsConfigService.LOG.error("Null terminator not found in buffer");
                return null;
            }
            if (!includesConstraints) {
                return new ConfigString(value, -1);
            }
            int maxLength = buf.get() & 255;
            return new ConfigString(value, maxLength);
        }

        public String toString() {
            return String.format("ConfigString{value=%s}", this.value);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigStringList {
        private final List<String> possibleValues;
        private final String value;

        public ConfigStringList(String value, List<String> possibleValues) {
            this.value = value;
            this.possibleValues = possibleValues;
        }

        public String getValue() {
            return this.value;
        }

        public List<String> getPossibleValues() {
            return this.possibleValues;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigStringList consume(ByteBuffer buf, boolean includesConstraints) {
            String value = StringUtils.untilNullTerminator(buf);
            if (value == null) {
                ZeppOsConfigService.LOG.error("Null terminator not found in buffer");
                return null;
            }
            List<String> possibleValues = new ArrayList<>();
            if (includesConstraints) {
                int i = buf.get() & 255;
                int numPossibleValues = buf.get() & 255;
                for (int i2 = 0; i2 < numPossibleValues; i2++) {
                    String possibleValue = StringUtils.untilNullTerminator(buf);
                    possibleValues.add(possibleValue);
                }
            }
            return new ConfigStringList(value, possibleValues);
        }

        public String toString() {
            return String.format("ConfigStringList{value=%s, possibleValues=%s}", this.value, this.possibleValues);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigShort {
        private final short max;
        private final short min;
        private final boolean minMaxKnown;
        private final short value;

        public ConfigShort(short value) {
            this.value = value;
            this.max = (short) 0;
            this.min = (short) 0;
            this.minMaxKnown = false;
        }

        public ConfigShort(short value, short min, short max) {
            this.value = value;
            this.min = min;
            this.max = max;
            this.minMaxKnown = true;
        }

        public short getValue() {
            return this.value;
        }

        public short getMin() {
            return this.min;
        }

        public short getMax() {
            return this.max;
        }

        public boolean isMinMaxKnown() {
            return this.minMaxKnown;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigShort consume(ByteBuffer buf, boolean includesConstraints) {
            short value = buf.getShort();
            if (!includesConstraints) {
                return new ConfigShort(value);
            }
            short min = buf.getShort();
            short max = buf.getShort();
            return new ConfigShort(value, min, max);
        }

        public String toString() {
            return isMinMaxKnown() ? String.format(Locale.ROOT, "ConfigShort{value=%d, min=%d, max=%d}", Short.valueOf(this.value), Short.valueOf(this.min), Short.valueOf(this.max)) : String.format(Locale.ROOT, "ConfigShort{value=%d}", Short.valueOf(this.value));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigInt {
        private final int max;
        private final int min;
        private final boolean minMaxKnown;
        private final int value;

        public ConfigInt(int value) {
            this.value = value;
            this.max = 0;
            this.min = 0;
            this.minMaxKnown = false;
        }

        public ConfigInt(int value, int min, int max) {
            this.value = value;
            this.min = min;
            this.max = max;
            this.minMaxKnown = true;
        }

        public int getValue() {
            return this.value;
        }

        public int getMin() {
            return this.min;
        }

        public int getMax() {
            return this.max;
        }

        public boolean isMinMaxKnown() {
            return this.minMaxKnown;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigInt consume(ByteBuffer buf, boolean includesConstraints) {
            int value = buf.getInt();
            if (!includesConstraints) {
                return new ConfigInt(value);
            }
            int min = buf.getInt();
            int max = buf.getInt();
            return new ConfigInt(value, min, max);
        }

        public String toString() {
            return isMinMaxKnown() ? String.format(Locale.ROOT, "ConfigInt{value=%d, min=%d, max=%d}", Integer.valueOf(this.value), Integer.valueOf(this.min), Integer.valueOf(this.max)) : String.format(Locale.ROOT, "ConfigInt{value=%d}", Integer.valueOf(this.value));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigTimestamp {
        private final long value;

        public ConfigTimestamp(long value) {
            this.value = value;
        }

        public long getValue() {
            return this.value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigTimestamp consume(ByteBuffer buf) {
            long value = buf.getLong();
            return new ConfigTimestamp(value);
        }

        public String toString() {
            return String.format(Locale.ROOT, "ConfigTimestamp{value=%s}", new Date(this.value));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigByte {
        private final byte[] possibleValues;
        private final byte value;

        public ConfigByte(byte value, byte[] possibleValues) {
            this.value = value;
            this.possibleValues = possibleValues;
        }

        public byte getValue() {
            return this.value;
        }

        public byte[] getPossibleValues() {
            return this.possibleValues;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigByte consume(ByteBuffer buf, boolean includesConstraints) {
            byte value = buf.get();
            if (includesConstraints) {
                int numPossibleValues = buf.get() & 255;
                byte[] possibleValues = new byte[numPossibleValues];
                for (int i = 0; i < numPossibleValues; i++) {
                    possibleValues[i] = buf.get();
                }
                return new ConfigByte(value, possibleValues);
            }
            return new ConfigByte(value, new byte[0]);
        }

        public String toString() {
            return String.format("ConfigByte{value=0x%02x, possibleValues=%s}", Byte.valueOf(this.value), C2505GB.hexdump(this.possibleValues));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigByteList {
        private final byte[] possibleValues;
        private final byte[] values;

        public ConfigByteList(byte[] values, byte[] possibleValues) {
            this.values = values;
            this.possibleValues = possibleValues;
        }

        public byte[] getValues() {
            return this.values;
        }

        public byte[] getPossibleValues() {
            return this.possibleValues;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigByteList consume(ByteBuffer buf, boolean includesConstraints) {
            int numValues = buf.get() & 255;
            byte[] values = new byte[numValues];
            for (int i = 0; i < numValues; i++) {
                values[i] = buf.get();
            }
            if (includesConstraints) {
                int numPossibleValues = buf.get() & 255;
                byte[] possibleValues = new byte[numPossibleValues];
                for (int i2 = 0; i2 < numPossibleValues; i2++) {
                    possibleValues[i2] = buf.get();
                }
                return new ConfigByteList(values, possibleValues);
            }
            return new ConfigByteList(values, null);
        }

        public String toString() {
            return this.possibleValues != null ? String.format("ConfigByteList{values=%s, possibleValues=%s}", C2505GB.hexdump(this.values), C2505GB.hexdump(this.possibleValues)) : String.format("ConfigByteList{values=%s}", C2505GB.hexdump(this.values));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes9.dex */
    public static class ConfigDatetimeHhMm {
        final String value;

        public ConfigDatetimeHhMm(String value) {
            this.value = value;
        }

        public String getValue() {
            return this.value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static ConfigDatetimeHhMm consume(ByteBuffer buf) {
            DateFormat df = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String hhmm = String.format(Locale.ROOT, "%02d:%02d", Byte.valueOf(buf.get()), Byte.valueOf(buf.get()));
            try {
                df.parse(hhmm);
                return new ConfigDatetimeHhMm(hhmm);
            } catch (ParseException e) {
                ZeppOsConfigService.LOG.error("Failed to parse HH:mm from {}", hhmm);
                return null;
            }
        }

        public String toString() {
            return String.format("ConfigDatetimeHhMm{value=%s}", this.value);
        }
    }

    public static String languageByteToLocale(byte code) {
        Map<Integer, String> localeLookup = MapUtils.reverse(HuamiLanguageType.idLookup);
        return localeLookup.get(Integer.valueOf(code));
    }

    public static Byte languageLocaleToByte(String locale) {
        if (HuamiLanguageType.idLookup.containsKey(locale)) {
            return Byte.valueOf((byte) HuamiLanguageType.idLookup.get(locale).intValue());
        }
        return null;
    }

    public static String decodeHeartRateAllDayMonitoring(byte b) {
        return b > 0 ? String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Integer.valueOf((b & 255) * 60)) : String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Byte.valueOf(b));
    }

    public static byte encodeHeartRateAllDayMonitoring(String val) {
        int intVal = Integer.parseInt(val);
        if (intVal < 0) {
            return (byte) intVal;
        }
        return (byte) (intVal / 60);
    }

    public static String decodeEnum(Map<Byte, Enum<?>> map, byte b) {
        if (map.containsKey(Byte.valueOf(b))) {
            return map.get(Byte.valueOf(b)).name().toLowerCase(Locale.ROOT);
        }
        return null;
    }

    public static String decodeString(Map<Byte, String> map, byte b) {
        return map.get(Byte.valueOf(b));
    }

    public static Byte encodeEnum(Map<Byte, Enum<?>> map, String val) {
        Map<Enum<?>, Byte> reverse = MapUtils.reverse(map);
        for (Enum<?> anEnum : reverse.keySet()) {
            if (anEnum.name().toLowerCase(Locale.ROOT).equals(val)) {
                return reverse.get(anEnum);
            }
        }
        Matcher matcher = Pattern.compile("^0[xX]([0-9a-fA-F]{1,2})$").matcher(val);
        if (matcher.find()) {
            return Byte.valueOf((byte) Integer.parseInt(matcher.group(1), 16));
        }
        return null;
    }

    public static Byte encodeString(Map<Byte, String> map, String val) {
        Map<String, Byte> reverse = MapUtils.reverse(map);
        for (String aString : reverse.keySet()) {
            if (aString.equals(val)) {
                return reverse.get(aString);
            }
        }
        return null;
    }
}
