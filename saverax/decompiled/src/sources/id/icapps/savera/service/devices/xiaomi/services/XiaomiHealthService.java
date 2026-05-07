package id.icapps.savera.service.devices.xiaomi.services;

import android.content.Intent;
import android.location.Location;
import android.os.Handler;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.protobuf.ByteString;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.xiaomi.XiaomiSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XiaomiActivitySample;
import id.icapps.savera.externalevents.gps.GBLocationProviderType;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileFetcher;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;
import j$.time.LocalDate;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiHealthService extends AbstractXiaomiService {
    private static final int CMD_ACTIVITY_FETCH_ACK = 5;
    private static final int CMD_ACTIVITY_FETCH_PAST = 2;
    private static final int CMD_ACTIVITY_FETCH_REQUEST = 3;
    private static final int CMD_ACTIVITY_FETCH_TODAY = 1;
    private static final int CMD_CONFIG_GOALS_GET = 42;
    private static final int CMD_CONFIG_GOALS_SET = 43;
    private static final int CMD_CONFIG_GOAL_NOTIFICATION_GET = 21;
    private static final int CMD_CONFIG_GOAL_NOTIFICATION_SET = 22;
    private static final int CMD_CONFIG_HEART_RATE_GET = 10;
    private static final int CMD_CONFIG_HEART_RATE_SET = 11;
    private static final int CMD_CONFIG_SPO2_GET = 8;
    private static final int CMD_CONFIG_SPO2_SET = 9;
    private static final int CMD_CONFIG_STANDING_REMINDER_GET = 12;
    private static final int CMD_CONFIG_STANDING_REMINDER_SET = 13;
    private static final int CMD_CONFIG_STRESS_GET = 14;
    private static final int CMD_CONFIG_STRESS_SET = 15;
    private static final int CMD_CONFIG_VITALITY_SCORE_GET = 35;
    private static final int CMD_CONFIG_VITALITY_SCORE_SET = 36;
    private static final int CMD_REALTIME_STATS_EVENT = 47;
    private static final int CMD_REALTIME_STATS_START = 45;
    private static final int CMD_REALTIME_STATS_STOP = 46;
    private static final int CMD_SET_USER_INFO = 0;
    private static final int CMD_WORKOUT_LOCATION = 48;
    private static final int CMD_WORKOUT_WATCH_OPEN = 30;
    private static final int CMD_WORKOUT_WATCH_STATUS = 26;
    public static final int COMMAND_TYPE = 8;
    private static final int GENDER_FEMALE = 2;
    private static final int GENDER_MALE = 1;
    private static final int GOAL_CALORIES = 2;
    private static final int GOAL_MOVING_TIME = 3;
    private static final int GOAL_STANDING_TIME = 4;
    private static final int GOAL_STEPS = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiHealthService.class);
    private static final int WORKOUT_FINISHED = 3;
    private static final int WORKOUT_PAUSED = 2;
    private static final int WORKOUT_RESUMED = 1;
    private static final int WORKOUT_STARTED = 0;
    private final XiaomiActivityFileFetcher activityFetcher;
    private final Set<Integer> currentGoals;
    private boolean gpsFixAcquired;
    private boolean gpsStarted;
    private final Handler gpsTimeoutHandler;
    private int previousSteps;
    private boolean realtimeOneShot;
    private boolean realtimeStarted;
    private final Set<Integer> supportedGoals;
    private boolean workoutStarted;

    public XiaomiHealthService(XiaomiSupport support) {
        super(support);
        this.realtimeStarted = false;
        this.realtimeOneShot = false;
        this.previousSteps = -1;
        this.gpsStarted = false;
        this.gpsFixAcquired = false;
        this.workoutStarted = false;
        this.gpsTimeoutHandler = new Handler();
        this.currentGoals = new LinkedHashSet();
        this.supportedGoals = new LinkedHashSet();
        this.activityFetcher = new XiaomiActivityFileFetcher(this);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        switch (cmd.getSubtype()) {
            case 0:
                LOG.debug("Got user info set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 1:
            case 2:
                handleActivityFetchResponse(cmd.getSubtype(), cmd.getHealth().getActivityRequestFileIds().toByteArray());
                return;
            case 8:
                handleSpo2Config(cmd.getHealth().getSpo2());
                return;
            case 9:
                LOG.debug("Got spo2 set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 10:
                handleHeartRateConfig(cmd.getHealth().getHeartRate());
                return;
            case 11:
                LOG.debug("Got heart rate set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 12:
                handleStandingReminderConfig(cmd.getHealth().getStandingReminder());
                return;
            case 13:
                LOG.debug("Got standing reminder set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 14:
                handleStressConfig(cmd.getHealth().getStress());
                return;
            case 15:
                LOG.debug("Got stress set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 21:
                handleGoalNotificationConfig(cmd.getHealth().getGoalNotification());
                return;
            case 22:
                LOG.debug("Got goal notification set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 26:
                handleWorkoutStatus(cmd.getHealth().getWorkoutStatusWatch());
                return;
            case 30:
                handleWorkoutOpen(cmd.getHealth().getWorkoutOpenWatch());
                return;
            case 35:
                handleVitalityScore(cmd.getHealth().getVitalityScore());
                return;
            case 36:
                LOG.debug("Got vitality score set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 42:
                handleGoalsConfig(cmd.getHealth().getGoalsConfig());
                return;
            case 43:
                LOG.debug("Got goals config set ack, status={}", Integer.valueOf(cmd.getStatus()));
                return;
            case 47:
                handleRealtimeStats(cmd.getHealth().getRealTimeStats());
                return;
            default:
                LOG.warn("Unknown health command {}", Integer.valueOf(cmd.getSubtype()));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void initialize() {
        setUserInfo();
        getSupport().sendCommand("get spo2 config", 8, 8);
        getSupport().sendCommand("get heart rate config", 8, 10);
        getSupport().sendCommand("get standing reminders config", 8, 12);
        getSupport().sendCommand("get stress config", 8, 14);
        getSupport().sendCommand("get goal notification config", 8, 21);
        getSupport().sendCommand("get goals config", 8, 42);
        getSupport().sendCommand("get vitality score config", 8, 35);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public boolean onSendConfiguration(String config, Prefs prefs) {
        char c;
        switch (config.hashCode()) {
            case -2048858662:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING)) {
                    c = 26;
                    break;
                }
                c = 65535;
                break;
            case -1957764166:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER)) {
                    c = 27;
                    break;
                }
                c = 65535;
                break;
            case -1822958588:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case -1639438243:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND)) {
                    c = 23;
                    break;
                }
                c = 65535;
                break;
            case -1639437282:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                    c = 22;
                    break;
                }
                c = 65535;
                break;
            case -1579887104:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START)) {
                    c = 24;
                    break;
                }
                c = 65535;
                break;
            case -1377466620:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -1230286312:
                if (config.equals(ActivityUser.PREF_USER_GOAL_STANDING_TIME_HOURS)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -1166057306:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_7_DAY)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case -1124434133:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_DAILY)) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case -971703746:
                if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -641959158:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING)) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case -524086473:
                if (config.equals(ActivityUser.PREF_USER_ACTIVETIME_MINUTES)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 66196065:
                if (config.equals("heartrate_measurement_interval")) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 100065414:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING)) {
                    c = CharUtils.CR;
                    break;
                }
                c = 65535;
                break;
            case 196913791:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_SECONDARY)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 233877504:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 305136394:
                if (config.equals("fitness_goal")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 441478277:
                if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 654989615:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 766878437:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                    c = 21;
                    break;
                }
                c = 65535;
                break;
            case 874557316:
                if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1003478110:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD)) {
                    c = 19;
                    break;
                }
                c = 65535;
                break;
            case 1575858128:
                if (config.equals(ActivityUser.PREF_USER_CALORIES_BURNT)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1771462917:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_ENABLED)) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case 1892030304:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                    c = 20;
                    break;
                }
                c = 65535;
                break;
            case 1933535737:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END)) {
                    c = 25;
                    break;
                }
                c = 65535;
                break;
            case 1981250623:
                if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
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
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
                setUserInfo();
                return true;
            case '\b':
                sendGoalNotificationConfig();
                return true;
            case '\t':
                sendGoalsConfig();
                return true;
            case '\n':
            case 11:
                sendVitalityScoreConfig();
                return true;
            case '\f':
            case '\r':
            case 14:
            case 15:
            case 16:
            case 17:
                setHeartRateConfig();
                return true;
            case 18:
            case 19:
                setSpo2Config();
                return true;
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
                setStandingReminderConfig();
                return true;
            case 26:
            case 27:
                setStressConfig();
                return true;
            default:
                return false;
        }
    }

    public void setUserInfo() {
        LOG.debug("Setting user info");
        ActivityUser activityUser = new ActivityUser();
        LocalDate dateOfBirth = activityUser.getDateOfBirth();
        int birthYear = dateOfBirth.getYear();
        byte birthMonth = (byte) dateOfBirth.getMonthValue();
        byte birthDay = (byte) dateOfBirth.getDayOfMonth();
        int genderInt = activityUser.getGender() != 0 ? 1 : 2;
        int age = activityUser.getAge();
        int maxHeartRate = (int) Math.round(age <= 40 ? 220 - age : 207.0d - (age * 0.7d));
        if (maxHeartRate < 100 || maxHeartRate > 220) {
            maxHeartRate = ActivityUser.defaultUserHeightCm;
        }
        XiaomiProto.UserInfo userInfo = XiaomiProto.UserInfo.newBuilder().setHeight(activityUser.getHeightCm()).setWeight(activityUser.getWeightKg()).setBirthday(Integer.parseInt(String.format(Locale.ROOT, "%04d%02d%02d", Integer.valueOf(birthYear), Byte.valueOf(birthMonth), Byte.valueOf(birthDay)))).setGender(genderInt).setMaxHeartRate(maxHeartRate).setGoalCalories(activityUser.getCaloriesBurntGoal()).setGoalSteps(activityUser.getStepsGoal()).setGoalStanding(activityUser.getStandingTimeGoalHours()).setGoalMoving(activityUser.getActiveTimeGoalMinutes()).build();
        XiaomiProto.Health health = XiaomiProto.Health.newBuilder().setUserInfo(userInfo).build();
        getSupport().sendCommand("set user info", XiaomiProto.Command.newBuilder().setType(8).setSubtype(0).setHealth(health).build());
    }

    private void handleGoalNotificationConfig(XiaomiProto.GoalNotification goalNotification) {
        LOG.debug("Got goal notification config");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_GOAL_NOTIFICATION, true).withPreference(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION, Boolean.valueOf(goalNotification.getEnabled()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public void sendGoalNotificationConfig() {
        boolean enabled = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_NOTIFICATION, false);
        LOG.debug("Setting goal notification enabled = {}", Boolean.valueOf(enabled));
        XiaomiProto.GoalNotification.Builder goalNotification = XiaomiProto.GoalNotification.newBuilder().setEnabled(enabled).setUnknown2(1);
        XiaomiProto.Health health = XiaomiProto.Health.newBuilder().setGoalNotification(goalNotification).build();
        getSupport().sendCommand("set goal notification config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(22).setHealth(health).build());
    }

    private void handleGoalsConfig(XiaomiProto.GoalsConfig goalsConfig) {
        LOG.debug("Got goals config");
        this.currentGoals.clear();
        this.supportedGoals.clear();
        for (XiaomiProto.Goal goal : goalsConfig.getCurrentGoalsList()) {
            this.currentGoals.add(Integer.valueOf(goal.getId()));
        }
        for (XiaomiProto.Goal goal2 : goalsConfig.getSupportedGoalsList()) {
            this.supportedGoals.add(Integer.valueOf(goal2.getId()));
        }
        boolean secondaryGoalSupported = this.supportedGoals.contains(4) || this.supportedGoals.contains(3);
        String secondaryValue = this.currentGoals.contains(3) ? "active_time" : "standing_time";
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_GOAL_SECONDARY, Boolean.valueOf(secondaryGoalSupported)).withPreference(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_SECONDARY, secondaryValue);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public void sendGoalsConfig() {
        String goalSecondary = getDevicePrefs().getString(DeviceSettingsPreferenceConst.PREF_USER_FITNESS_GOAL_SECONDARY, "standing_time");
        LOG.debug("Setting goals config = {}", goalSecondary);
        XiaomiProto.GoalsConfig.Builder goalsConfig = XiaomiProto.GoalsConfig.newBuilder();
        for (Integer currentGoal : this.currentGoals) {
            if (!currentGoal.equals(4) && !currentGoal.equals(3)) {
                goalsConfig.addCurrentGoals(XiaomiProto.Goal.newBuilder().setId(currentGoal.intValue()));
            }
        }
        if (goalSecondary.equals("active_time")) {
            goalsConfig.addCurrentGoals(XiaomiProto.Goal.newBuilder().setId(3));
        } else {
            goalsConfig.addCurrentGoals(XiaomiProto.Goal.newBuilder().setId(4));
        }
        for (Integer supportedGoal : this.supportedGoals) {
            goalsConfig.addSupportedGoals(XiaomiProto.Goal.newBuilder().setId(supportedGoal.intValue()));
        }
        XiaomiProto.Health health = XiaomiProto.Health.newBuilder().setGoalsConfig(goalsConfig).build();
        getSupport().sendCommand("set goals config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(43).setHealth(health).build());
    }

    private void handleVitalityScore(XiaomiProto.VitalityScore vitalityScore) {
        LOG.debug("Got vitality score config");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_VITALITY_SCORE, true).withPreference(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_7_DAY, Boolean.valueOf(vitalityScore.getSevenDay())).withPreference(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_DAILY, Boolean.valueOf(vitalityScore.getDailyProgress()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public void sendVitalityScoreConfig() {
        boolean prefSevenDay = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_7_DAY, false);
        boolean prefDaily = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_VITALITY_SCORE_DAILY, false);
        LOG.debug("Setting vitality score config, 7day={}, daily={}", Boolean.valueOf(prefSevenDay), Boolean.valueOf(prefDaily));
        XiaomiProto.VitalityScore vitalityScore = XiaomiProto.VitalityScore.newBuilder().setSevenDay(prefSevenDay).setDailyProgress(prefDaily).build();
        XiaomiProto.Health health = XiaomiProto.Health.newBuilder().setVitalityScore(vitalityScore).build();
        getSupport().sendCommand("set vitality score config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(36).setHealth(health).build());
    }

    private void handleSpo2Config(XiaomiProto.SpO2 spo2) {
        LOG.debug("Got SpO2 config");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_SPO2, true).withPreference(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING, Boolean.valueOf(spo2.getAllDayTracking())).withPreference(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD, String.valueOf(spo2.getAlarmLow().getAlarmLowEnabled() ? spo2.getAlarmLow().getAlarmLowThreshold() : 0));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setSpo2Config() {
        LOG.debug("Set SpO2 config");
        Prefs prefs = getDevicePrefs();
        boolean allDayMonitoring = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SPO2_ALL_DAY_MONITORING, false);
        int lowAlertThreshold = prefs.getInt(DeviceSettingsPreferenceConst.PREF_SPO2_LOW_ALERT_THRESHOLD, 0);
        XiaomiProto.Spo2AlarmLow.Builder spo2alarmLowBuilder = XiaomiProto.Spo2AlarmLow.newBuilder().setAlarmLowEnabled(lowAlertThreshold != 0);
        if (lowAlertThreshold != 0) {
            spo2alarmLowBuilder.setAlarmLowThreshold(lowAlertThreshold);
        }
        XiaomiProto.SpO2.Builder spo2 = XiaomiProto.SpO2.newBuilder().setUnknown1(1).setAllDayTracking(allDayMonitoring).setAlarmLow(spo2alarmLowBuilder);
        getSupport().sendCommand("set spo2 config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(9).setHealth(XiaomiProto.Health.newBuilder().setSpo2(spo2)).build());
    }

    private void handleHeartRateConfig(XiaomiProto.HeartRate heartRate) {
        LOG.debug("Got heart rate config");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        if (heartRate.getDisabled()) {
            eventUpdatePreferences.withPreference("heartrate_measurement_interval", "0");
        } else if (heartRate.getInterval() == 0) {
            eventUpdatePreferences.withPreference("heartrate_measurement_interval", "-1");
        } else {
            eventUpdatePreferences.withPreference("heartrate_measurement_interval", String.valueOf(heartRate.getInterval()));
        }
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION, Boolean.valueOf(heartRate.getAdvancedMonitoring().getEnabled()));
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING, Boolean.valueOf(heartRate.getBreathingScore() == 1));
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD, String.valueOf(heartRate.getAlarmHighEnabled() ? heartRate.getAlarmHighThreshold() : 0));
        eventUpdatePreferences.withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD, String.valueOf(heartRate.getHeartRateAlarmLow().getAlarmLowEnabled() ? heartRate.getHeartRateAlarmLow().getAlarmLowThreshold() : 0));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    public void setHeartRateConfig() {
        int intervalMin;
        Prefs prefs = getDevicePrefs();
        boolean sleepDetection = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_USE_FOR_SLEEP_DETECTION, false);
        boolean sleepBreathingQuality = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_SLEEP_BREATHING_QUALITY_MONITORING, false);
        int intervalSeconds = prefs.getInt("heartrate_measurement_interval", 0);
        int alertHigh = prefs.getInt(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_HIGH_THRESHOLD, 0);
        int alertLow = prefs.getInt(DeviceSettingsPreferenceConst.PREF_HEARTRATE_ALERT_LOW_THRESHOLD, 0);
        if (intervalSeconds == -1) {
            intervalMin = 0;
        } else {
            intervalMin = intervalSeconds / 60;
        }
        LOG.debug("Set heart rate config: sleepDetection={}, sleepBreathingQuality={}, intervalSeconds={}, alertHigh={}, alertLow={}", Boolean.valueOf(sleepDetection), Boolean.valueOf(sleepBreathingQuality), Integer.valueOf(intervalSeconds), Integer.valueOf(alertHigh), Integer.valueOf(alertLow));
        XiaomiProto.HeartRate.Builder heartRate = XiaomiProto.HeartRate.newBuilder().setDisabled(intervalSeconds == 0).setInterval(intervalMin).setAdvancedMonitoring(XiaomiProto.AdvancedMonitoring.newBuilder().setEnabled(sleepDetection)).setBreathingScore(sleepBreathingQuality ? 1 : 2).setAlarmHighEnabled(alertHigh > 0).setAlarmHighThreshold(alertHigh).setHeartRateAlarmLow(XiaomiProto.HeartRateAlarmLow.newBuilder().setAlarmLowEnabled(alertLow > 0).setAlarmLowThreshold(alertLow)).setUnknown7(1);
        getSupport().sendCommand("set heart rate config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(11).setHealth(XiaomiProto.Health.newBuilder().setHeartRate(heartRate)).build());
    }

    private void handleStandingReminderConfig(XiaomiProto.StandingReminder standingReminder) {
        LOG.debug("Got standing reminder config");
        String start = XiaomiPreferences.prefFromHourMin(standingReminder.getStart());
        String end = XiaomiPreferences.prefFromHourMin(standingReminder.getEnd());
        String dndStart = XiaomiPreferences.prefFromHourMin(standingReminder.getDndStart());
        String dndEnd = XiaomiPreferences.prefFromHourMin(standingReminder.getDndEnd());
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_INACTIVITY, true).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, Boolean.valueOf(standingReminder.getEnabled())).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, start).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, end).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND, Boolean.valueOf(standingReminder.getDnd())).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START, dndStart).withPreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END, dndEnd);
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setStandingReminderConfig() {
        LOG.debug("Set standing reminder config");
        Prefs prefs = getDevicePrefs();
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        Date start = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, "06:00");
        Date end = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, "22:00");
        boolean dnd = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND, false);
        Date dndStart = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_START, "12:00");
        Date dndEnd = prefs.getTimePreference(DeviceSettingsPreferenceConst.PREF_INACTIVITY_DND_END, "14:00");
        XiaomiProto.StandingReminder standingReminder = XiaomiProto.StandingReminder.newBuilder().setEnabled(enabled).setStart(XiaomiPreferences.prefToHourMin(start)).setEnd(XiaomiPreferences.prefToHourMin(end)).setDnd(dnd).setDndStart(XiaomiPreferences.prefToHourMin(dndStart)).setDndEnd(XiaomiPreferences.prefToHourMin(dndEnd)).build();
        getSupport().sendCommand("set standing reminder config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(13).setHealth(XiaomiProto.Health.newBuilder().setStandingReminder(standingReminder)).build());
    }

    private void handleStressConfig(XiaomiProto.Stress stress) {
        LOG.debug("Got stress config");
        GBDeviceEventUpdatePreferences eventUpdatePreferences = new GBDeviceEventUpdatePreferences().withPreference(XiaomiPreferences.FEAT_STRESS, true).withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING, Boolean.valueOf(stress.getAllDayTracking())).withPreference(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER, Boolean.valueOf(stress.getRelaxReminder().getEnabled()));
        getSupport().evaluateGBDeviceEvent(eventUpdatePreferences);
    }

    private void setStressConfig() {
        LOG.debug("Set stress config");
        Prefs prefs = getDevicePrefs();
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_MONITORING, false);
        boolean relaxReminder = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HEARTRATE_STRESS_RELAXATION_REMINDER, false);
        XiaomiProto.Stress.Builder stress = XiaomiProto.Stress.newBuilder().setAllDayTracking(enabled).setRelaxReminder(XiaomiProto.RelaxReminder.newBuilder().setEnabled(relaxReminder).setUnknown2(0));
        getSupport().sendCommand("set stress config", XiaomiProto.Command.newBuilder().setType(8).setSubtype(15).setHealth(XiaomiProto.Health.newBuilder().setStress(stress)).build());
    }

    private void handleWorkoutOpen(XiaomiProto.WorkoutOpenWatch workoutOpenWatch) {
        LOG.debug("Workout open on watch: {}, workoutStarted={}, gpsStarted={}, gpsFixAcquired={}", Integer.valueOf(workoutOpenWatch.getSport()), Boolean.valueOf(this.workoutStarted), Boolean.valueOf(this.gpsStarted), Boolean.valueOf(this.gpsFixAcquired));
        this.workoutStarted = false;
        boolean sendGpsToBand = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_WORKOUT_SEND_GPS_TO_BAND, false);
        if (!sendGpsToBand) {
            getSupport().sendCommand("send location disabled", XiaomiProto.Command.newBuilder().setType(8).setSubtype(30).setHealth(XiaomiProto.Health.newBuilder().setWorkoutOpenReply(XiaomiProto.WorkoutOpenReply.newBuilder().setUnknown1(3).setUnknown2(2).setUnknown3(10))).build());
            return;
        }
        if (!this.gpsStarted) {
            this.gpsStarted = true;
            this.gpsFixAcquired = false;
            GBLocationService.start(getSupport().getContext(), getSupport().getDevice(), GBLocationProviderType.GPS, 1000);
        }
        this.gpsTimeoutHandler.removeCallbacksAndMessages(null);
        this.gpsTimeoutHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.xiaomi.services.XiaomiHealthService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                XiaomiHealthService.this.m712x63d20b7d();
            }
        }, DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$handleWorkoutOpen$0$id-icapps-savera-service-devices-xiaomi-services-XiaomiHealthService, reason: not valid java name */
    public /* synthetic */ void m712x63d20b7d() {
        LOG.debug("Timed out waiting for workout");
        this.gpsStarted = false;
        this.gpsFixAcquired = false;
        GBLocationService.stop(getSupport().getContext(), getSupport().getDevice());
    }

    private void handleWorkoutStatus(XiaomiProto.WorkoutStatusWatch workoutStatus) {
        LOG.debug("Got workout status: {}", Integer.valueOf(workoutStatus.getStatus()));
        boolean startOnPhone = getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_WORKOUT_START_ON_PHONE, false);
        switch (workoutStatus.getStatus()) {
            case 0:
                this.workoutStarted = true;
                this.gpsTimeoutHandler.removeCallbacksAndMessages(null);
                if (startOnPhone) {
                    OpenTracksController.startRecording(getSupport().getContext(), sportToActivityKind(workoutStatus.getSport()));
                    return;
                }
                return;
            case 1:
            case 2:
            default:
                return;
            case 3:
                this.gpsStarted = false;
                this.gpsFixAcquired = false;
                GBLocationService.stop(getSupport().getContext(), getSupport().getDevice());
                if (startOnPhone) {
                    OpenTracksController.stopRecording(getSupport().getContext());
                    return;
                }
                return;
        }
    }

    public void onSetGpsLocation(Location location) {
        if (!this.gpsFixAcquired) {
            this.gpsFixAcquired = true;
            getSupport().sendCommand("send gps fix", XiaomiProto.Command.newBuilder().setType(8).setSubtype(30).setHealth(XiaomiProto.Health.newBuilder().setWorkoutOpenReply(XiaomiProto.WorkoutOpenReply.newBuilder().setUnknown1(0).setUnknown2(2).setUnknown3(2))).build());
        }
        if (this.workoutStarted) {
            XiaomiProto.WorkoutLocation.Builder workoutLocation = XiaomiProto.WorkoutLocation.newBuilder().setUnknown1(2).setTimestamp((int) (location.getTime() / 1000)).setLongitude(location.getLongitude()).setLatitude(location.getLatitude()).setAltitude(location.getAltitude()).setSpeed(location.getSpeed()).setBearing(location.getBearing());
            getSupport().sendCommand("send gps location", XiaomiProto.Command.newBuilder().setType(8).setSubtype(48).setHealth(XiaomiProto.Health.newBuilder().setWorkoutLocation(workoutLocation)).build());
        }
    }

    private ActivityKind sportToActivityKind(int sport) {
        switch (sport) {
            case 1:
            case 5:
                return ActivityKind.RUNNING;
            case 2:
                return ActivityKind.WALKING;
            case 3:
            case 4:
                return ActivityKind.HIKING;
            case 6:
                return ActivityKind.CYCLING;
            default:
                LOG.warn("Unknown sport {}", Integer.valueOf(sport));
                return ActivityKind.UNKNOWN;
        }
    }

    public XiaomiActivityFileFetcher getActivityFetcher() {
        return this.activityFetcher;
    }

    public void onFetchRecordedData(int dataTypes) {
        LOG.debug("Fetch recorded data: {}", String.format("0x%08X", Integer.valueOf(dataTypes)));
        fetchRecordedDataToday();
    }

    private void fetchRecordedDataToday() {
        getSupport().sendCommand("fetch recorded data today", XiaomiProto.Command.newBuilder().setType(8).setSubtype(1).setHealth(XiaomiProto.Health.newBuilder().setActivitySyncRequestToday(XiaomiProto.ActivitySyncRequestToday.newBuilder().setUnknown1(0))).build());
    }

    private void fetchRecordedDataPast() {
        getSupport().sendCommand("fetch recorded data past", XiaomiProto.Command.newBuilder().setType(8).setSubtype(2).build());
    }

    public void requestRecordedData(XiaomiActivityFileId fileId) {
        getSupport().sendCommand("request recorded data", XiaomiProto.Command.newBuilder().setType(8).setSubtype(3).setHealth(XiaomiProto.Health.newBuilder().setActivityRequestFileIds(ByteString.copyFrom(fileId.toBytes()))).build());
    }

    public void ackRecordedData(XiaomiActivityFileId fileId) {
        getSupport().sendCommand("ack recorded data", XiaomiProto.Command.newBuilder().setType(8).setSubtype(5).setHealth(XiaomiProto.Health.newBuilder().setActivitySyncAckFileIds(ByteString.copyFrom(fileId.toBytes()))).build());
    }

    public void handleActivityFetchResponse(int subtype, byte[] recordIds) {
        if (recordIds.length % 7 != 0) {
            LOG.warn("recordIds {} length = {}, not a multiple of 7, can't parse", GB.hexdump(recordIds), Integer.valueOf(recordIds.length));
            return;
        }
        LOG.debug("Got {} activity file IDs", Integer.valueOf(recordIds.length / 7));
        ByteBuffer buf = ByteBuffer.wrap(recordIds).order(ByteOrder.LITTLE_ENDIAN);
        List<XiaomiActivityFileId> fileIds = new ArrayList<>();
        while (buf.position() < buf.limit()) {
            XiaomiActivityFileId fileId = XiaomiActivityFileId.from(buf);
            LOG.debug("Got activity to fetch: {}", fileId);
            if (fileId.getTimestamp().getTime() == 0 && fileId.getVersion() == 0) {
                LOG.warn("Skipping invalid file with no timestamp and version");
            } else {
                fileIds.add(fileId);
            }
        }
        this.activityFetcher.fetch(fileIds);
        if (subtype == 1) {
            LOG.debug("Fetch recorded data from the past");
            fetchRecordedDataPast();
        }
    }

    public void onHeartRateTest() {
        LOG.debug("Trigger heart rate one-shot test");
        this.realtimeStarted = true;
        this.realtimeOneShot = true;
        getSupport().sendCommand("heart rate test", XiaomiProto.Command.newBuilder().setType(8).setSubtype(45).build());
    }

    public void enableRealtimeStats(boolean enable) {
        LOG.debug("Enable realtime stats: {}", Boolean.valueOf(enable));
        if (this.realtimeStarted == enable) {
            return;
        }
        this.realtimeStarted = enable;
        this.realtimeOneShot = false;
        this.previousSteps = -1;
        getSupport().sendCommand("realtime data", XiaomiProto.Command.newBuilder().setType(8).setSubtype(enable ? 45 : 46).build());
    }

    private void handleRealtimeStats(XiaomiProto.RealTimeStats realTimeStats) {
        LOG.debug("Got realtime stats");
        if (!this.realtimeOneShot && !this.realtimeStarted) {
            enableRealtimeStats(false);
            return;
        }
        if (this.realtimeOneShot) {
            if (realTimeStats.getHeartRate() <= 10) {
                return;
            } else {
                enableRealtimeStats(false);
            }
        }
        if (this.previousSteps == -1) {
            this.previousSteps = realTimeStats.getSteps();
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                GBDevice gbDevice = getSupport().getDevice();
                Device device = DBHelper.getDevice(gbDevice, session);
                User user = DBHelper.getUser(session);
                int ts = (int) (System.currentTimeMillis() / 1000);
                XiaomiSampleProvider provider = new XiaomiSampleProvider(gbDevice, session);
                XiaomiActivitySample sample = provider.createActivitySample();
                sample.setDeviceId(device.getId().longValue());
                sample.setUserId(user.getId().longValue());
                sample.setTimestamp(ts);
                sample.setHeartRate(realTimeStats.getHeartRate());
                sample.setSteps(realTimeStats.getSteps() - this.previousSteps);
                sample.setRawKind(ActivityKind.UNKNOWN.getCode());
                sample.setRawIntensity(-1);
                if (dbHandler != null) {
                    dbHandler.close();
                }
                this.previousSteps = realTimeStats.getSteps();
                Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getSupport().getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                LocalBroadcastManager.getInstance(getSupport().getContext()).sendBroadcast(intent);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error creating activity sample", (Throwable) e);
        }
    }
}
