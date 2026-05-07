package id.icapps.savera.service.devices.cmfwatchpro;

import android.content.Context;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CmfPreferences {
    private final CmfWatchProSupport mSupport;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfPreferences.class);
    private static final Map<String, String> LANGUAGES = new HashMap<String, String>() { // from class: id.icapps.savera.service.devices.cmfwatchpro.CmfPreferences.1
        {
            put("ar", "ar_SA");
            put("de", "de_DE");
            put("en", "en_US");
            put("es", "es_ES");
            put("fr", "fr_FR");
            put("hi", "hi_IN");
            put("in", "id_ID");
            put("it", "it_IT");
            put("ja", "ja_JP");
            put("ko", "ko_KO");
            put("zh_cn", "zh_CN");
            put("zh_hk", "zh_HK");
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    public CmfPreferences(CmfWatchProSupport support) {
        this.mSupport = support;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onSetHeartRateMeasurementInterval(int seconds) {
        boolean enabled = seconds == -1;
        LOG.debug("Set HR smart monitoring = {}", Boolean.valueOf(enabled));
        byte[] cmd = {1, (byte) (enabled ? 1 : 0)};
        this.mSupport.sendCommand("set hr monitoring", CmfCommand.HEART_MONITORING_ENABLED_SET, cmd);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public void onSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case -2111645754:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case -2048858662:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -2009392839:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH)) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case -1846932400:
                if (config.equals(ActivityUser.PREF_USER_DISTANCE_METERS)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -1822958588:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -1639438243:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case -1639437282:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case -1613589672:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1579887104:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case -1190926027:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case -945053982:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -820369390:
                if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -754805544:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_START)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case -641959158:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case 305136394:
                if (config.equals("fitness_goal")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 654989615:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 681724715:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 766878437:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case 1003478110:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 1270118540:
                if (config.equals(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE)) {
                    c = 25;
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
            case 1442774737:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_END)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case 1575858128:
                if (config.equals(ActivityUser.PREF_USER_CALORIES_BURNT)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1705232750:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 1892030304:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case 1933535737:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END)) {
                    c = 19;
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
            case 2:
                setGoals();
                return;
            case 3:
                setMeasurementSystem();
                return;
            case 4:
                setLanguage();
                return;
            case 5:
                setTimeFormat();
                return;
            case 6:
                setDisplayOnLift();
                return;
            case 7:
            case '\b':
            case '\t':
            case '\n':
                setHeartAlerts();
                return;
            case 11:
                setSpo2MonitoringInterval();
                return;
            case '\f':
                setStressMonitoringInterval();
                return;
            case '\r':
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
                setStandingReminder();
                break;
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
                break;
            case 25:
                setActivityTypes();
                return;
            default:
                LOG.warn("Unknown config changed: {}", config);
                return;
        }
        setHydrationReminder();
    }

    private void setGoals() {
        ActivityUser activityUser = new ActivityUser();
        if (activityUser.getStepsGoal() <= 0) {
            LOG.warn("Invalid steps goal {}", Integer.valueOf(activityUser.getStepsGoal()));
            return;
        }
        if (activityUser.getDistanceGoalMeters() <= 0) {
            LOG.warn("Invalid distance goal {}", Integer.valueOf(activityUser.getDistanceGoalMeters()));
            return;
        }
        if (activityUser.getCaloriesBurntGoal() <= 0) {
            LOG.warn("Invalid calories goal {}", Integer.valueOf(activityUser.getCaloriesBurntGoal()));
            return;
        }
        LOG.debug("Setting goals, steps={}, distance={}, calories={}", Integer.valueOf(activityUser.getStepsGoal()), Integer.valueOf(activityUser.getDistanceGoalMeters()), Integer.valueOf(activityUser.getCaloriesBurntGoal()));
        ByteBuffer buf = ByteBuffer.allocate(10).order(ByteOrder.BIG_ENDIAN);
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.putShort((short) activityUser.getStepsGoal());
        buf.put((byte) 0);
        buf.put((byte) 0);
        buf.putShort((short) activityUser.getDistanceGoalMeters());
        buf.putShort((short) activityUser.getCaloriesBurntGoal());
        this.mSupport.sendCommand("set goals", CmfCommand.GOALS_SET, buf.array());
    }

    private void setMeasurementSystem() {
        String string = this.mSupport.getDevicePrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric");
        LOG.debug("Setting measurement system to {}", string);
        byte[] bArr = {1, (byte) (!"metric".equals(string) ? 1 : 0)};
        TransactionBuilder createTransactionBuilder = this.mSupport.createTransactionBuilder("set measurement system");
        this.mSupport.sendCommand(createTransactionBuilder, CmfCommand.UNIT_LENGTH, bArr);
        this.mSupport.sendCommand(createTransactionBuilder, CmfCommand.UNIT_TEMPERATURE, bArr);
        createTransactionBuilder.queue(this.mSupport.getQueue());
    }

    private void setLanguage() {
        String localeString = this.mSupport.getDevicePrefs().getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if ("auto".equals(localeString)) {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (StringUtils.isNullOrEmpty(country)) {
                country = language;
            }
            localeString = (language + "_" + country).toLowerCase(Locale.ROOT);
        }
        String languageCommand = null;
        if (LANGUAGES.containsKey(localeString)) {
            languageCommand = localeString;
        } else {
            String[] languageParts = localeString.split("_");
            int i = 0;
            while (true) {
                if (i >= languageParts.length) {
                    break;
                }
                if (!LANGUAGES.containsKey(languageParts[0])) {
                    i++;
                } else {
                    languageCommand = languageParts[0];
                    break;
                }
            }
        }
        if (languageCommand == null) {
            LOG.warn("Unknown language {}", localeString);
        } else {
            LOG.info("Set language: {} -> {}", localeString, languageCommand);
            this.mSupport.sendCommand("set language", CmfCommand.LANGUAGE_SET, languageCommand.getBytes());
        }
    }

    private void setTimeFormat() {
        String timeFormat = this.mSupport.getDevicePrefs().getTimeFormat();
        LOG.info("Setting time format to {}", timeFormat);
        this.mSupport.sendCommand("set time format", CmfCommand.TIME_FORMAT, (byte) (!timeFormat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H) ? 1 : 0));
    }

    private void setDisplayOnLift() {
        this.mSupport.sendCommand("set display on lift", CmfCommand.WAKE_ON_WRIST_RAISE, this.mSupport.getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, false) ? (byte) 1 : (byte) 0);
    }

    private void setHeartAlerts() {
        ByteBuffer buf;
        Prefs prefs = this.mSupport.getDevicePrefs();
        int hrAlertActiveHigh = prefs.getInt(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ACTIVE_HIGH_THRESHOLD, 0);
        int hrAlertHigh = prefs.getInt(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD, 0);
        int hrAlertLow = prefs.getInt(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD, 0);
        int spo2alert = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD, 0);
        if (hrAlertActiveHigh == 0 && hrAlertHigh == 0 && hrAlertLow == 0 && spo2alert == 0) {
            buf = ByteBuffer.allocate(1).order(ByteOrder.BIG_ENDIAN);
            buf.put((byte) 0);
        } else {
            ByteBuffer buf2 = ByteBuffer.allocate(9).order(ByteOrder.BIG_ENDIAN);
            buf2.put((byte) 1);
            buf2.put((byte) hrAlertLow);
            buf2.put((byte) (hrAlertHigh != 0 ? hrAlertHigh : 255));
            buf2.put((byte) (hrAlertActiveHigh != 0 ? hrAlertActiveHigh : 255));
            buf2.put((byte) spo2alert);
            buf2.put((byte) 0);
            buf2.put((byte) 0);
            buf2.put((byte) 0);
            buf2.put((byte) 0);
            buf = buf2;
        }
        this.mSupport.sendCommand("set heart monitoring alerts", CmfCommand.HEART_MONITORING_ALERTS, buf.array());
    }

    private void setSpo2MonitoringInterval() {
        boolean z = this.mSupport.getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING, false);
        LOG.debug("Set SpO2 monitoring = {}", Boolean.valueOf(z));
        this.mSupport.sendCommand("set spo2 monitoring", CmfCommand.HEART_MONITORING_ENABLED_SET, 2, z ? (byte) 1 : (byte) 0);
    }

    private void setStressMonitoringInterval() {
        boolean z = this.mSupport.getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING, false);
        LOG.debug("Set stress monitoring = {}", Boolean.valueOf(z));
        this.mSupport.sendCommand("set stress monitoring", CmfCommand.HEART_MONITORING_ENABLED_SET, 4, z ? (byte) 1 : (byte) 0);
    }

    private void setStandingReminder() {
        DevicePrefs devicePrefs = this.mSupport.getDevicePrefs();
        boolean z = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        int i = devicePrefs.getInt(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, 60);
        boolean z2 = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND, false);
        Date timePreference = devicePrefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START, "12:00");
        Date timePreference2 = devicePrefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END, "14:00");
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        if (i < 0 || i > 180) {
            LOG.error("Invalid inactivity threshold: {}", Integer.valueOf(i));
            return;
        }
        ByteBuffer order = ByteBuffer.allocate(11).order(ByteOrder.BIG_ENDIAN);
        order.put(z ? (byte) 1 : (byte) 0);
        order.putShort((short) i);
        if (z && z2) {
            gregorianCalendar.setTime(timePreference);
            order.putInt((gregorianCalendar.get(11) * 3600) + (gregorianCalendar.get(12) * 60));
            gregorianCalendar.setTime(timePreference2);
            order.putInt((gregorianCalendar.get(11) * 3600) + (gregorianCalendar.get(12) * 60));
        } else {
            order.putInt(0);
            order.putInt(0);
        }
        this.mSupport.sendCommand("set standing reminders", CmfCommand.STANDING_REMINDER_SET, order.array());
    }

    private void setHydrationReminder() {
        DevicePrefs devicePrefs = this.mSupport.getDevicePrefs();
        boolean z = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH, false);
        int i = devicePrefs.getInt(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD, 60);
        boolean z2 = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND, false);
        Date timePreference = devicePrefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_START, "12:00");
        Date timePreference2 = devicePrefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_HYDRATION_DND_END, "14:00");
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        if (i < 0 || i > 180) {
            LOG.error("Invalid hydration threshold: {}", Integer.valueOf(i));
            return;
        }
        ByteBuffer order = ByteBuffer.allocate(11).order(ByteOrder.BIG_ENDIAN);
        order.put(z ? (byte) 1 : (byte) 0);
        order.putShort((short) i);
        if (z && z2) {
            gregorianCalendar.setTime(timePreference);
            order.putInt((gregorianCalendar.get(11) * 3600) + (gregorianCalendar.get(12) * 60));
            gregorianCalendar.setTime(timePreference2);
            order.putInt((gregorianCalendar.get(11) * 3600) + (gregorianCalendar.get(12) * 60));
        } else {
            order.putInt(0);
            order.putInt(0);
        }
        this.mSupport.sendCommand("set hydration reminders", CmfCommand.WATER_REMINDER_SET, order.array());
    }

    private void setActivityTypes() {
        Prefs prefs = this.mSupport.getDevicePrefs();
        List<String> activityTypes = new ArrayList<>(prefs.getList(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE, Collections.emptyList()));
        if (activityTypes.isEmpty()) {
            activityTypes.add(CmfActivityType.OUTDOOR_RUNNING.name().toLowerCase(Locale.ROOT));
            activityTypes.add(CmfActivityType.INDOOR_RUNNING.name().toLowerCase(Locale.ROOT));
        }
        if (activityTypes.size() > 36) {
            LOG.warn("Truncating activity types list to 36");
            activityTypes = activityTypes.subList(0, 36);
        }
        ByteBuffer buf = ByteBuffer.allocate(activityTypes.size() + 1);
        buf.put((byte) activityTypes.size());
        for (String activityType : activityTypes) {
            buf.put(CmfActivityType.valueOf(activityType.toUpperCase(Locale.ROOT)).getCode());
        }
        this.mSupport.sendCommand("set activity types", CmfCommand.SPORTS_SET, buf.array());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean onCommand(CmfCommand cmd, byte[] payload) {
        return false;
    }

    private Context getContext() {
        return this.mSupport.getContext();
    }

    private GBDevice getDevice() {
        return this.mSupport.getDevice();
    }
}
