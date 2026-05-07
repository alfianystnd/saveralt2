package id.icapps.savera.activities.dashboard;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.activities.charts.StepAnalysis;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.util.DashboardUtils;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DashboardTodayWidget extends AbstractDashboardWidget {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardTodayWidget.class);
    private boolean mode_24h;
    private ImageView todayChart;
    private View todayView;

    public static DashboardTodayWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardTodayWidget fragment = new DashboardTodayWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.todayView = inflater.inflate(C1661R.layout.dashboard_widget_today, container, false);
        this.todayChart = (ImageView) this.todayView.findViewById(C1661R.id.dashboard_today_chart);
        Prefs prefs = GBApplication.getPrefs();
        this.mode_24h = prefs.getBoolean("dashboard_widget_today_24h", false);
        TextView legend = (TextView) this.todayView.findViewById(C1661R.id.dashboard_piechart_legend);
        SpannableString l_not_worn = new SpannableString("■ " + getString(C1661R.string.abstract_chart_fragment_kind_not_worn));
        l_not_worn.setSpan(new ForegroundColorSpan(this.color_not_worn), 0, 1, 33);
        SpannableString l_worn = new SpannableString("■ " + getString(C1661R.string.activity_type_worn));
        l_worn.setSpan(new ForegroundColorSpan(this.color_worn), 0, 1, 33);
        SpannableString l_activity = new SpannableString("■ " + getString(C1661R.string.activity_type_activity));
        l_activity.setSpan(new ForegroundColorSpan(this.color_activity), 0, 1, 33);
        SpannableString l_exercise = new SpannableString("■ " + getString(C1661R.string.activity_type_exercise));
        l_exercise.setSpan(new ForegroundColorSpan(this.color_exercise), 0, 1, 33);
        SpannableString l_deep_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_deep_sleep));
        l_deep_sleep.setSpan(new ForegroundColorSpan(this.color_deep_sleep), 0, 1, 33);
        SpannableString l_light_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_light_sleep));
        l_light_sleep.setSpan(new ForegroundColorSpan(this.color_light_sleep), 0, 1, 33);
        SpannableString l_rem_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_rem_sleep));
        l_rem_sleep.setSpan(new ForegroundColorSpan(this.color_rem_sleep), 0, 1, 33);
        SpannableStringBuilder legendBuilder = new SpannableStringBuilder();
        legend.setText(legendBuilder.append((CharSequence) l_not_worn).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_worn).append((CharSequence) StringUtils.f882LF).append((CharSequence) l_activity).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_exercise).append((CharSequence) StringUtils.f882LF).append((CharSequence) l_light_sleep).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_deep_sleep).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_rem_sleep));
        legend.setVisibility(prefs.getBoolean("dashboard_widget_today_legend", true) ? 0 : 8);
        if (!this.dashboardData.generalizedActivities.isEmpty()) {
            draw();
        }
        return this.todayView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.todayChart != null) {
            fillData();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x0516, code lost:
    
        if (r5.timeFrom >= r44) goto L55;
     */
    /* JADX WARN: Removed duplicated region for block: B:117:0x068a A[Catch: all -> 0x0826, TryCatch #1 {all -> 0x0826, blocks: (B:97:0x0664, B:99:0x066a, B:100:0x0671, B:101:0x080c, B:117:0x068a, B:119:0x0691, B:122:0x06a0, B:124:0x06a6, B:125:0x06ab, B:126:0x06c4, B:128:0x06ca, B:131:0x06d2, B:133:0x06d8, B:136:0x06e5, B:138:0x06eb, B:139:0x06f0, B:140:0x0709, B:142:0x070f, B:145:0x071c, B:147:0x0722, B:148:0x0727, B:149:0x0740, B:151:0x0746, B:154:0x0753, B:156:0x0759, B:157:0x075e, B:158:0x0777, B:160:0x077d, B:163:0x078a, B:165:0x0790, B:166:0x0795, B:167:0x07ad, B:170:0x07ba, B:172:0x07c0, B:173:0x07c5, B:174:0x07dd, B:177:0x07ea, B:179:0x07f0, B:180:0x07f5), top: B:96:0x0664 }] */
    /* JADX WARN: Removed duplicated region for block: B:84:0x05f7  */
    /* JADX WARN: Removed duplicated region for block: B:92:0x0654 A[Catch: all -> 0x082f, TRY_LEAVE, TryCatch #5 {all -> 0x082f, blocks: (B:90:0x0646, B:92:0x0654), top: B:89:0x0646 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void draw() {
        /*
            Method dump skipped, instructions count: 2705
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.dashboard.DashboardTodayWidget.draw():void");
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    protected void fillData() {
        if (this.todayView == null) {
            return;
        }
        Prefs prefs = GBApplication.getPrefs();
        if (prefs.getBoolean("dashboard_widget_today_show_yesterday", false)) {
            Calendar today = Calendar.getInstance();
            Calendar dashboardDate = Calendar.getInstance();
            dashboardDate.setTimeInMillis((this.dashboardData.timeFrom + 1) * 1000);
            if (DateTimeUtils.isSameDay(today, dashboardDate)) {
                this.dashboardData.timeFrom -= 86400;
            }
        }
        this.todayView.post(new Runnable() { // from class: id.icapps.savera.activities.dashboard.DashboardTodayWidget.2
            @Override // java.lang.Runnable
            public void run() {
                FillDataAsyncTask myAsyncTask = new FillDataAsyncTask();
                myAsyncTask.execute(new Void[0]);
            }
        });
    }

    /* loaded from: classes12.dex */
    private class FillDataAsyncTask extends AsyncTask<Void, Void, Void> {
        private final TreeMap<Long, ActivityKind> activityTimestamps;

        private FillDataAsyncTask() {
            this.activityTimestamps = new TreeMap<>();
        }

        private void addActivity(long timeFrom, long timeTo, ActivityKind activityKind) {
            for (long i = timeFrom; i <= timeTo; i++) {
                if (this.activityTimestamps.get(Long.valueOf(i)) == null) {
                    this.activityTimestamps.put(Long.valueOf(i), activityKind);
                } else {
                    switch (this.activityTimestamps.get(Long.valueOf(i))) {
                        case EXERCISE:
                            break;
                        case ACTIVITY:
                            if (activityKind == ActivityKind.EXERCISE) {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            } else {
                                break;
                            }
                        case DEEP_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case LIGHT_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case REM_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case AWAKE_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP && activityKind != ActivityKind.REM_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case SLEEP_ANY:
                        case NOT_MEASURED:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP && activityKind != ActivityKind.REM_SLEEP && activityKind != ActivityKind.AWAKE_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                            break;
                        default:
                            this.activityTimestamps.put(Long.valueOf(i), activityKind);
                            break;
                    }
                }
            }
        }

        private void calculateWornSessions(List<ActivitySample> samples) {
            int firstTimestamp = 0;
            int lastTimestamp = 0;
            for (ActivitySample sample : samples) {
                if (sample.getHeartRate() >= 10 || firstTimestamp != 0) {
                    if (firstTimestamp == 0) {
                        firstTimestamp = sample.getTimestamp();
                    }
                    if (lastTimestamp == 0) {
                        lastTimestamp = sample.getTimestamp();
                    }
                    if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate()) && sample.getTimestamp() > DashboardTodayWidget.this.dashboardData.hrIntervalSecs + lastTimestamp && firstTimestamp != lastTimestamp) {
                        DashboardTodayWidget.LOG.debug("Registered worn session from {} to {}", Integer.valueOf(firstTimestamp), Integer.valueOf(lastTimestamp));
                        addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
                        if (sample.getHeartRate() < 10) {
                            firstTimestamp = 0;
                            lastTimestamp = 0;
                        } else {
                            firstTimestamp = sample.getTimestamp();
                            lastTimestamp = sample.getTimestamp();
                        }
                    } else if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
                        lastTimestamp = sample.getTimestamp();
                    }
                }
            }
            if (firstTimestamp != lastTimestamp) {
                DashboardTodayWidget.LOG.debug("Registered worn session from {} to {}", Integer.valueOf(firstTimestamp), Integer.valueOf(lastTimestamp));
                addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
            }
        }

        private void createGeneralizedActivities() {
            long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
            long midDaySecond = DashboardTodayWidget.this.dashboardData.timeTo - 43200;
            DashboardFragment.DashboardData.GeneralizedActivity previous = null;
            for (Map.Entry<Long, ActivityKind> activity : this.activityTimestamps.entrySet()) {
                long timestamp = activity.getKey().longValue();
                ActivityKind activityKind = activity.getValue();
                if (previous == null || previous.activityKind != activityKind || ((!DashboardTodayWidget.this.mode_24h && timestamp == midDaySecond) || ((!DashboardTodayWidget.this.mode_24h && timestamp == midDaySecond - 86400) || timestamp == DashboardTodayWidget.this.dashboardData.timeTo - 86400 || timestamp == currentTime - 86400 || previous.timeTo < timestamp - 60))) {
                    previous = new DashboardFragment.DashboardData.GeneralizedActivity(activityKind, timestamp, timestamp);
                    DashboardTodayWidget.this.dashboardData.generalizedActivities.add(previous);
                } else {
                    previous.timeTo = timestamp;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... params) {
            List<BaseActivitySummary> activitySummaries;
            long nanoStart = System.nanoTime();
            DashboardTodayWidget.this.dashboardData.generalizedActivities.clear();
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            List<ActivitySample> allActivitySamples = new ArrayList<>();
            List<ActivitySession> stepSessions = new ArrayList<>();
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    for (GBDevice dev : devices) {
                        if ((DashboardTodayWidget.this.dashboardData.showAllDevices || DashboardTodayWidget.this.dashboardData.showDeviceList.contains(dev.getAddress())) && dev.getDeviceCoordinator().supportsActivityTracking()) {
                            List<? extends ActivitySample> activitySamples = DashboardUtils.getAllSamples(dbHandler, dev, DashboardTodayWidget.this.dashboardData);
                            allActivitySamples.addAll(activitySamples);
                            StepAnalysis stepAnalysis = new StepAnalysis();
                            stepSessions.addAll(stepAnalysis.calculateStepSessions(activitySamples));
                        }
                    }
                    List<BaseActivitySummary> activitySummaries2 = DashboardUtils.getWorkoutSamples(dbHandler, DashboardTodayWidget.this.dashboardData);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    activitySummaries = activitySummaries2;
                } finally {
                }
            } catch (Exception e) {
                DashboardTodayWidget.LOG.warn("Could not retrieve activity amounts: ", (Throwable) e);
                activitySummaries = null;
            }
            Collections.sort(allActivitySamples, new Comparator() { // from class: id.icapps.savera.activities.dashboard.DashboardTodayWidget$FillDataAsyncTask$$ExternalSyntheticLambda0
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    int compareTo;
                    compareTo = Integer.valueOf(((ActivitySample) obj).getTimestamp()).compareTo(Integer.valueOf(((ActivitySample) obj2).getTimestamp()));
                    return compareTo;
                }
            });
            calculateWornSessions(allActivitySamples);
            for (ActivitySample sample : allActivitySamples) {
                if (sample.getKind() == ActivityKind.NOT_WORN || (sample.getKind() != ActivityKind.NOT_MEASURED && ActivityKind.isSleep(sample.getKind()))) {
                    addActivity(sample.getTimestamp(), sample.getTimestamp() + 60, sample.getKind());
                }
            }
            if (activitySummaries != null) {
                for (BaseActivitySummary baseActivitySummary : activitySummaries) {
                    addActivity(baseActivitySummary.getStartTime().getTime() / 1000, baseActivitySummary.getEndTime().getTime() / 1000, ActivityKind.EXERCISE);
                }
            }
            for (ActivitySession session : stepSessions) {
                addActivity(session.getStartTime().getTime() / 1000, session.getEndTime().getTime() / 1000, ActivityKind.ACTIVITY);
            }
            createGeneralizedActivities();
            long nanoEnd = System.nanoTime();
            long executionTime = (nanoEnd - nanoStart) / 1000000;
            DashboardTodayWidget.LOG.debug("fillData for {} took {}ms", DashboardTodayWidget.this.getClass().getSimpleName(), Long.valueOf(executionTime));
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void unused) {
            super.onPostExecute((FillDataAsyncTask) unused);
            try {
                DashboardTodayWidget.this.draw();
            } catch (Exception e) {
                DashboardTodayWidget.LOG.error("calling draw() failed", (Throwable) e);
            }
        }
    }
}
