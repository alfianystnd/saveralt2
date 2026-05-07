package id.icapps.savera.activities.charts;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.Chart;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.AbstractActivityListingAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivityListingChartFragment extends AbstractActivityChartFragment<MyChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivityListingChartFragment.class);
    private View rootView;
    private ActivityListingAdapter stepListAdapter;
    private TextView stepsDateView;
    int tsDateTo;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.rootView = inflater.inflate(C1661R.layout.fragment_steps_list, container, false);
        getChartsHost().enableSwipeRefresh(false);
        RecyclerView stepsList = (RecyclerView) this.rootView.findViewById(C1661R.id.itemListView);
        this.stepListAdapter = new ActivityListingAdapter(getContext());
        stepsList.setAdapter(this.stepListAdapter);
        stepsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        this.stepListAdapter.setOnItemClickListener(new AbstractActivityListingAdapter.OnItemClickListener() { // from class: id.icapps.savera.activities.charts.ActivityListingChartFragment$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.OnItemClickListener
            public final void onClick(int i) {
                ActivityListingChartFragment.this.m508x3e8b7868(i);
            }
        });
        this.stepsDateView = (TextView) this.rootView.findViewById(C1661R.id.stepsDateView);
        FloatingActionButton fab = (FloatingActionButton) this.rootView.findViewById(C1661R.id.fab);
        fab.setVisibility(0);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.ActivityListingChartFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActivityListingChartFragment.this.showDashboard(ActivityListingChartFragment.this.tsDateTo, ActivityListingChartFragment.this.getChartsHost().getDevice());
            }
        });
        refresh();
        return this.rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-ActivityListingChartFragment */
    public /* synthetic */ void m508x3e8b7868(int position) {
        ActivitySession item = this.stepListAdapter.getItem(position);
        if (item.getSessionType() != ActivitySession.SESSION_SUMMARY) {
            int tsFrom = (int) (item.getStartTime().getTime() / 1000);
            int tsTo = (int) (item.getEndTime().getTime() / 1000);
            showDetail(tsFrom, tsTo, item, getChartsHost().getDevice());
        }
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return "Steps list";
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    protected boolean isSingleDay() {
        return true;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ChartsHost.REFRESH.equals(action)) {
            refresh();
        } else {
            super.onReceive(context, intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public MyChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<? extends ActivitySample> activitySamples = getSamples(db, device);
        List<ActivitySession> stepSessions = null;
        ActivitySession ongoingSession = null;
        StepAnalysis stepAnalysis = new StepAnalysis();
        boolean isEmptySummary = false;
        if (activitySamples != null) {
            stepSessions = stepAnalysis.calculateStepSessions(activitySamples);
            if (stepSessions.toArray().length == 0) {
                isEmptySummary = true;
            }
            ActivitySession stepSessionsSummary = stepAnalysis.calculateSummary(stepSessions, isEmptySummary);
            stepSessions.add(0, stepSessionsSummary);
            ActivitySession emptySession = new ActivitySession();
            emptySession.setSessionType(ActivitySession.SESSION_EMPTY);
            stepSessions.add(emptySession);
            ongoingSession = stepAnalysis.getOngoingSessions(stepSessions);
        }
        return new MyChartsData(stepSessions, ongoingSession);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(MyChartsData mcd) {
        if (mcd == null || mcd.getStepSessions() == null) {
            return;
        }
        if (mcd.getStepSessions().toArray().length == 0) {
            getChartsHost().enableSwipeRefresh(true);
        } else {
            getChartsHost().enableSwipeRefresh(false);
        }
        Date activityDate = new Date(this.tsDateTo * 1000);
        this.stepsDateView.setText(DateTimeUtils.formatDate(activityDate, 2));
        if (GBApplication.getPrefs().getBoolean("charts_show_ongoing_activity", true) && mcd.getOngoingSession() != null && DateUtils.isToday(activityDate.getTime())) {
            showOngoingActivitySnackbar(mcd.getOngoingSession());
        }
        this.stepListAdapter.setItems(mcd.getStepSessions(), true);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(tsTo * 1000);
        day.set(11, 0);
        day.set(12, 0);
        day.set(13, 0);
        int tsFrom2 = (int) (day.getTimeInMillis() / 1000);
        int tsTo2 = (86400 + tsFrom2) - 1;
        this.tsDateTo = tsTo2;
        return getAllSamples(db, device, tsFrom2, tsTo2);
    }

    private void showOngoingActivitySnackbar(ActivitySession ongoingSession) {
        String distanceLabel = FormatUtils.getFormattedDistanceLabel(ongoingSession.getDistance());
        String stepLabel = String.valueOf(ongoingSession.getActiveSteps());
        String durationLabel = DateTimeUtils.formatDurationHoursMinutes(ongoingSession.getEndTime().getTime() - ongoingSession.getStartTime().getTime(), TimeUnit.MILLISECONDS);
        String hrLabel = String.valueOf(ongoingSession.getHeartRateAverage());
        String activityName = ongoingSession.getActivityKind().getLabel(requireContext());
        ongoingSession.getActivityKind().getIcon();
        String text = String.format("%s: %s, %s: %s, %s: %s, %s: %s", activityName, durationLabel, getString(C1661R.string.heart_rate), hrLabel, getString(C1661R.string.steps), stepLabel, getString(C1661R.string.distance), distanceLabel);
        final Snackbar snackbar = Snackbar.make(this.rootView, text, ActivityUser.defaultUserStepsGoal);
        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundColor(requireContext().getResources().getColor(C1661R.color.accent));
        snackbar.setActionTextColor(-1);
        snackbar.setAction(getString(C1661R.string.dialog_hide).toUpperCase(), new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.ActivityListingChartFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                snackbar.dismiss();
            }
        });
        snackbar.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDashboard(int date, GBDevice device) {
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        ActivityListingDashboard listingDashboardFragment = ActivityListingDashboard.newInstance(date, device);
        listingDashboardFragment.show(fm, "activity_list_total_dashboard");
    }

    private void showDetail(int tsFrom, int tsTo, ActivitySession item, GBDevice device) {
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        ActivityListingDetail listingDetailFragment = ActivityListingDetail.newInstance(tsFrom, tsTo, item, device);
        listingDetailFragment.show(fm, "activity_list_detail");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static final class MyChartsData extends ChartsData {
        private final ActivitySession ongoingSession;
        private final List<ActivitySession> stepSessions;

        MyChartsData(List<ActivitySession> stepSessions, ActivitySession ongoingSession) {
            this.stepSessions = stepSessions;
            this.ongoingSession = ongoingSession;
        }

        public List<ActivitySession> getStepSessions() {
            return this.stepSessions;
        }

        public ActivitySession getOngoingSession() {
            return this.ongoingSession;
        }
    }
}
