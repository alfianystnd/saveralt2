package id.icapps.savera.activities.charts;

import android.app.Activity;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.ChartsData;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmount;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.LimitedQueue;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes15.dex */
public abstract class StepsFragment<T extends ChartsData> extends AbstractChartFragment<T> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) StepsDailyFragment.class);
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int TEXT_COLOR;
    protected int TOTAL_DAYS;

    /* JADX INFO: Access modifiers changed from: package-private */
    public StepsFragment() {
        super(new String[0]);
        this.TOTAL_DAYS = 1;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.steps);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        this.DESCRIPTION_COLOR = GBApplication.getTextColor(getContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<StepsDay> getMyStepsDaysData(DBHandler db, Calendar day, GBDevice device) {
        int counter;
        Calendar day2 = (Calendar) day.clone();
        day2.add(5, (-this.TOTAL_DAYS) + 1);
        List<StepsDay> daysData = new ArrayList<>();
        int counter2 = 0;
        while (counter2 < this.TOTAL_DAYS) {
            long totalSteps = 0;
            long totalDistance = 0;
            ActivityAmounts amounts = getActivityAmountsForDay(db, day2, device);
            for (ActivityAmount amount : amounts.getAmounts()) {
                if (amount.getTotalSteps() > 0) {
                    totalSteps += amount.getTotalSteps();
                }
                if (amount.getTotalDistance() > 0) {
                    totalDistance += amount.getTotalDistance();
                }
            }
            double distance = totalDistance;
            if (totalDistance != 0 || totalSteps <= 0) {
                counter = counter2;
            } else {
                ActivityUser activityUser = new ActivityUser();
                int stepLength = activityUser.getStepLengthCm();
                counter = counter2;
                distance = stepLength * totalSteps;
            }
            Calendar d = (Calendar) day2.clone();
            daysData.add(new StepsDay(d, totalSteps, distance / 100000.0d));
            day2.add(5, 1);
            counter2 = counter + 1;
        }
        return daysData;
    }

    protected ActivityAmounts getActivityAmountsForDay(DBHandler db, Calendar day, GBDevice device) {
        LimitedQueue<Integer, ActivityAmounts> activityAmountCache = null;
        ActivityAmounts amounts = null;
        Activity activity = getActivity();
        int key = (int) (day.getTimeInMillis() / 1000);
        if (activity != null) {
            activityAmountCache = ((ActivityChartsActivity) activity).mActivityAmountCache;
            ActivityAmounts amounts2 = activityAmountCache.lookup(Integer.valueOf(key));
            amounts = amounts2;
        }
        if (amounts == null) {
            ActivityAnalysis analysis = new ActivityAnalysis();
            amounts = analysis.calculateActivityAmounts(getSamplesOfDay(db, day, 0, device));
            if (activityAmountCache != null) {
                activityAmountCache.add(Integer.valueOf(key), amounts);
            }
        }
        return amounts;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<? extends ActivitySample> getSamplesOfDay(DBHandler db, Calendar day, int offsetHours, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        day2.set(11, 0);
        day2.set(12, 0);
        day2.set(13, 0);
        day2.add(10, offsetHours);
        int startTs = (int) (day2.getTimeInMillis() / 1000);
        int endTs = (86400 + startTs) - 1;
        return getSamples(db, device, startTs, endTs);
    }

    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends ActivitySample> provider = device.getDeviceCoordinator().getSampleProvider(device, db.getDaoSession());
        return provider.getAllActivitySamples(tsFrom, tsTo);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class StepsDay {
        public Calendar day;
        public double distance;
        public long steps;

        /* JADX INFO: Access modifiers changed from: protected */
        public StepsDay(Calendar day, long steps, double distance) {
            this.steps = steps;
            this.distance = distance;
            this.day = day;
        }
    }
}
