package id.icapps.savera.model;

import id.icapps.savera.GBApplication;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.util.Calendar;
import java.util.Date;
import p010j$.time.LocalDate;
import p010j$.time.Period;

/* loaded from: classes15.dex */
public class ActivityUser {
    public static final int GENDER_FEMALE = 0;
    public static final int GENDER_MALE = 1;
    public static final int GENDER_OTHER = 2;
    public static final String PREF_USER_ACTIVETIME_MINUTES = "activity_user_activetime_minutes";
    public static final String PREF_USER_CALORIES_BURNT = "activity_user_calories_burnt";
    public static final String PREF_USER_DATE_OF_BIRTH = "activity_user_date_of_birth";
    public static final String PREF_USER_DISTANCE_METERS = "activity_user_distance_meters";
    public static final String PREF_USER_GENDER = "activity_user_gender";
    public static final String PREF_USER_GOAL_FAT_BURN_TIME_MINUTES = "activity_user_goal_fat_burn_time_minutes";
    public static final String PREF_USER_GOAL_STANDING_TIME_HOURS = "activity_user_goal_standing_time_minutes";
    public static final String PREF_USER_GOAL_WEIGHT_KG = "activity_user_goal_weight_kg";
    public static final String PREF_USER_HEIGHT_CM = "activity_user_height_cm";
    public static final String PREF_USER_NAME = "mi_user_alias";
    public static final String PREF_USER_SLEEP_DURATION = "activity_user_sleep_duration";
    public static final String PREF_USER_STEPS_GOAL = "fitness_goal";
    public static final String PREF_USER_STEP_LENGTH_CM = "activity_user_step_length_cm";
    public static final String PREF_USER_WEIGHT_KG = "activity_user_weight_kg";
    public static final int defaultUserActiveTimeGoalMinutes = 60;
    public static final int defaultUserAge = 0;
    public static final int defaultUserCaloriesBurntGoal = 2000;
    public static final String defaultUserDateOfBirth = "1970-01-01";
    public static final int defaultUserDistanceGoalMeters = 5000;
    public static final int defaultUserFatBurnTimeMinutes = 30;
    public static final int defaultUserGender = 0;
    public static final int defaultUserGoalStandingTimeHours = 12;
    public static final int defaultUserGoalWeightKg = 70;
    public static final int defaultUserHeightCm = 175;
    private static final String defaultUserName = "saverawatch-user";
    public static final int defaultUserSleepDurationGoal = 7;
    public static final int defaultUserStepLengthCm = 0;
    public static final int defaultUserStepsGoal = 8000;
    public static final int defaultUserWeightKg = 70;
    private int activityUserActiveTimeGoalMinutes;
    private int activityUserCaloriesBurntGoal;
    private LocalDate activityUserDateOfBirth;
    private int activityUserDistanceGoalMeters;
    private int activityUserGender;
    private int activityUserHeightCm;
    private String activityUserName;
    private int activityUserSleepDurationGoal;
    private int activityUserStandingTimeGoalHours;
    private int activityUserStepLengthCm;
    private int activityUserStepsGoal;
    private int activityUserWeightKg;

    public ActivityUser() {
        fetchPreferences();
    }

    public String getName() {
        return this.activityUserName;
    }

    public int getWeightKg() {
        return this.activityUserWeightKg;
    }

    public int getGender() {
        return this.activityUserGender;
    }

    public LocalDate getDateOfBirth() {
        return this.activityUserDateOfBirth;
    }

    public int getHeightCm() {
        if (this.activityUserHeightCm < 1) {
            this.activityUserHeightCm = defaultUserHeightCm;
        }
        return this.activityUserHeightCm;
    }

    public int getStepLengthCm() {
        if (this.activityUserStepLengthCm < 1) {
            this.activityUserStepLengthCm = (int) (getHeightCm() * 0.43d);
        }
        return this.activityUserStepLengthCm;
    }

    public int getSleepDurationGoal() {
        if (this.activityUserSleepDurationGoal < 1 || this.activityUserSleepDurationGoal > 24) {
            this.activityUserSleepDurationGoal = 7;
        }
        return this.activityUserSleepDurationGoal;
    }

    public int getStepsGoal() {
        if (this.activityUserStepsGoal < 1) {
            this.activityUserStepsGoal = defaultUserStepsGoal;
        }
        return this.activityUserStepsGoal;
    }

    public int getAge() {
        return Period.between(getDateOfBirth(), LocalDate.now()).getYears();
    }

    private void fetchPreferences() {
        Prefs prefs = GBApplication.getPrefs();
        this.activityUserName = prefs.getString("mi_user_alias", "saverawatch-user");
        this.activityUserGender = prefs.getInt(PREF_USER_GENDER, 0);
        this.activityUserHeightCm = prefs.getInt(PREF_USER_HEIGHT_CM, defaultUserHeightCm);
        this.activityUserWeightKg = prefs.getInt(PREF_USER_WEIGHT_KG, 70);
        this.activityUserDateOfBirth = prefs.getLocalDate(PREF_USER_DATE_OF_BIRTH, defaultUserDateOfBirth);
        this.activityUserSleepDurationGoal = prefs.getInt(PREF_USER_SLEEP_DURATION, 7);
        this.activityUserStepsGoal = prefs.getInt("fitness_goal", defaultUserStepsGoal);
        this.activityUserCaloriesBurntGoal = prefs.getInt(PREF_USER_CALORIES_BURNT, defaultUserCaloriesBurntGoal);
        this.activityUserDistanceGoalMeters = prefs.getInt(PREF_USER_DISTANCE_METERS, 5000);
        this.activityUserActiveTimeGoalMinutes = prefs.getInt(PREF_USER_ACTIVETIME_MINUTES, 60);
        this.activityUserStandingTimeGoalHours = prefs.getInt(PREF_USER_GOAL_STANDING_TIME_HOURS, 12);
        this.activityUserStepLengthCm = prefs.getInt(PREF_USER_STEP_LENGTH_CM, 0);
    }

    @Deprecated
    public Date getUserBirthday() {
        LocalDate dateOfBirth = getDateOfBirth();
        Calendar cal = DateTimeUtils.getCalendarUTC();
        cal.set(1, dateOfBirth.getYear());
        cal.set(2, dateOfBirth.getMonthValue() - 1);
        cal.set(5, dateOfBirth.getDayOfMonth());
        return cal.getTime();
    }

    public int getCaloriesBurntGoal() {
        if (this.activityUserCaloriesBurntGoal < 1) {
            this.activityUserCaloriesBurntGoal = defaultUserCaloriesBurntGoal;
        }
        return this.activityUserCaloriesBurntGoal;
    }

    public int getDistanceGoalMeters() {
        if (this.activityUserDistanceGoalMeters < 1) {
            this.activityUserDistanceGoalMeters = 5000;
        }
        return this.activityUserDistanceGoalMeters;
    }

    public int getActiveTimeGoalMinutes() {
        if (this.activityUserActiveTimeGoalMinutes < 1) {
            this.activityUserActiveTimeGoalMinutes = 60;
        }
        return this.activityUserActiveTimeGoalMinutes;
    }

    public int getStandingTimeGoalHours() {
        if (this.activityUserStandingTimeGoalHours < 1) {
            this.activityUserStandingTimeGoalHours = 12;
        }
        return this.activityUserStandingTimeGoalHours;
    }
}
