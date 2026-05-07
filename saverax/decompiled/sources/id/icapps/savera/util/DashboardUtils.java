package id.icapps.savera.util;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.charts.StepAnalysis;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DailyTotals;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class DashboardUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardUtils.class);

    public static DailyTotals getDailyTotals(GBDevice device, DBHandler db, int timeTo) {
        Calendar day = GregorianCalendar.getInstance();
        day.setTimeInMillis(timeTo * 1000);
        return DailyTotals.getDailyTotalsForDevice(device, day, db);
    }

    public static int getStepsTotal(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        int totalSteps = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    if (dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress())) {
                        if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                            totalSteps += (int) getDailyTotals(dev, dbHandler, dashboardData.timeTo).getSteps();
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total amount of steps: ", (Throwable) e);
        }
        return totalSteps;
    }

    public static float getStepsGoalFactor(DashboardFragment.DashboardData dashboardData) {
        ActivityUser activityUser = new ActivityUser();
        float stepsGoal = activityUser.getStepsGoal();
        float goalFactor = getStepsTotal(dashboardData) / stepsGoal;
        if (goalFactor > 1.0f) {
            return 1.0f;
        }
        return goalFactor;
    }

    public static long getSleep(GBDevice device, DBHandler db, int timeTo) {
        Calendar day = GregorianCalendar.getInstance();
        day.setTimeInMillis(timeTo * 1000);
        return DailyTotals.getDailyTotalsForDevice(device, day, db).getSleep();
    }

    public static long getSleepMinutesTotal(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        long totalSleepMinutes = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    if (dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress())) {
                        if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                            totalSleepMinutes += getSleep(dev, dbHandler, dashboardData.timeTo);
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total amount of sleep: ", (Throwable) e);
        }
        return totalSleepMinutes;
    }

    public static float getSleepMinutesGoalFactor(DashboardFragment.DashboardData dashboardData) {
        ActivityUser activityUser = new ActivityUser();
        int sleepMinutesGoal = activityUser.getSleepDurationGoal() * 60;
        float goalFactor = ((float) getSleepMinutesTotal(dashboardData)) / sleepMinutesGoal;
        if (goalFactor > 1.0f) {
            return 1.0f;
        }
        return goalFactor;
    }

    public static float getDistanceTotal(DashboardFragment.DashboardData dashboardData) {
        ActivityUser activityUser = new ActivityUser();
        int stepLength = activityUser.getStepLengthCm();
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        long totalDistanceCm = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    if (dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress())) {
                        if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                            DailyTotals dailyTotals = getDailyTotals(dev, dbHandler, dashboardData.timeTo);
                            if (dailyTotals.getSteps() > 0 && dailyTotals.getDistance() > 0) {
                                totalDistanceCm += dailyTotals.getDistance();
                            } else {
                                totalDistanceCm += dailyTotals.getSteps() * stepLength;
                            }
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total distance: ", (Throwable) e);
        }
        return ((float) totalDistanceCm) * 0.01f;
    }

    public static float getDistanceGoalFactor(DashboardFragment.DashboardData dashboardData) {
        ActivityUser activityUser = new ActivityUser();
        int distanceGoal = activityUser.getDistanceGoalMeters();
        float goalFactor = getDistanceTotal(dashboardData) / distanceGoal;
        if (goalFactor > 1.0f) {
            return 1.0f;
        }
        return goalFactor;
    }

    public static long getActiveMinutesTotal(DashboardFragment.DashboardData dashboardData) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        long totalActiveMinutes = 0;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                for (GBDevice dev : devices) {
                    if (dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress())) {
                        if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                            totalActiveMinutes += getActiveMinutes(dev, dbHandler, dashboardData);
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total amount of activity: ", (Throwable) e);
        }
        return totalActiveMinutes;
    }

    public static float getActiveMinutesGoalFactor(DashboardFragment.DashboardData dashboardData) {
        ActivityUser activityUser = new ActivityUser();
        int activeTimeGoal = activityUser.getActiveTimeGoalMinutes();
        float goalFactor = ((float) getActiveMinutesTotal(dashboardData)) / activeTimeGoal;
        if (goalFactor > 1.0f) {
            return 1.0f;
        }
        return goalFactor;
    }

    public static long getActiveMinutes(GBDevice gbDevice, DBHandler db, DashboardFragment.DashboardData dashboardData) {
        ActivitySession stepSessionsSummary = new ActivitySession();
        List<? extends ActivitySample> activitySamples = getAllSamples(db, gbDevice, dashboardData);
        StepAnalysis stepAnalysis = new StepAnalysis();
        boolean isEmptySummary = false;
        if (activitySamples != null) {
            List<ActivitySession> stepSessions = stepAnalysis.calculateStepSessions(activitySamples);
            if (stepSessions.toArray().length == 0) {
                isEmptySummary = true;
            }
            stepSessionsSummary = stepAnalysis.calculateSummary(stepSessions, isEmptySummary);
        }
        long duration = stepSessionsSummary.getEndTime().getTime() - stepSessionsSummary.getStartTime().getTime();
        return (duration / 1000) / 60;
    }

    public static List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device, DashboardFragment.DashboardData dashboardData) {
        SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
        return provider.getAllActivitySamples(dashboardData.timeFrom, dashboardData.timeTo);
    }

    protected static SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.getSampleProvider(device, db.getDaoSession());
    }

    public static List<BaseActivitySummary> getWorkoutSamples(DBHandler db, DashboardFragment.DashboardData dashboardData) {
        return db.getDaoSession().getBaseActivitySummaryDao().queryBuilder().where(BaseActivitySummaryDao.Properties.StartTime.m413gt(new Date(dashboardData.timeFrom * 1000)), BaseActivitySummaryDao.Properties.EndTime.m417lt(new Date(dashboardData.timeTo * 1000))).build().list();
    }
}
