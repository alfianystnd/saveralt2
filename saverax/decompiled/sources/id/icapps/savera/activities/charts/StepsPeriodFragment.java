package id.icapps.savera.activities.charts;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.StepsFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class StepsPeriodFragment extends StepsFragment<StepsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) BodyEnergyFragment.class);
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int STEPS_GOAL;
    protected int TEXT_COLOR;
    private TextView distanceAvg;
    private TextView distanceTotal;
    private TextView mDateView;
    private TextView stepsAvg;
    private BarChart stepsChart;
    private TextView stepsTotal;

    public static StepsPeriodFragment newInstance(int totalDays) {
        StepsPeriodFragment fragmentFirst = new StepsPeriodFragment();
        Bundle args = new Bundle();
        args.putInt("totalDays", totalDays);
        fragmentFirst.setArguments(args);
        return fragmentFirst;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.TOTAL_DAYS = getArguments() != null ? getArguments().getInt("totalDays") : 0;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_steps_period, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.StepsPeriodFragment$$ExternalSyntheticLambda0
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    StepsPeriodFragment.this.m516xc07baac9(view, i, i2, i3, i4);
                }
            });
        }
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.steps_date_view);
        this.stepsChart = (BarChart) rootView.findViewById(C1661R.id.steps_chart);
        this.stepsAvg = (TextView) rootView.findViewById(C1661R.id.steps_avg);
        this.distanceAvg = (TextView) rootView.findViewById(C1661R.id.distance_avg);
        this.stepsTotal = (TextView) rootView.findViewById(C1661R.id.steps_total);
        this.distanceTotal = (TextView) rootView.findViewById(C1661R.id.distance_total);
        this.STEPS_GOAL = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
        setupStepsChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-StepsPeriodFragment */
    public /* synthetic */ void m516xc07baac9(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    protected void setupStepsChart() {
        this.stepsChart.getDescription().setEnabled(false);
        if (this.TOTAL_DAYS <= 7) {
            this.stepsChart.setTouchEnabled(false);
            this.stepsChart.setPinchZoom(false);
        }
        this.stepsChart.setDoubleTapToZoomEnabled(false);
        this.stepsChart.getLegend().setEnabled(false);
        XAxis xAxisBottom = this.stepsChart.getXAxis();
        xAxisBottom.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisBottom.setDrawLabels(true);
        xAxisBottom.setDrawGridLines(false);
        xAxisBottom.setEnabled(true);
        xAxisBottom.setDrawLimitLinesBehindData(true);
        xAxisBottom.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisLeft = this.stepsChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setDrawTopYLabelEntry(true);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        yAxisLeft.setAxisMinimum(0.0f);
        LimitLine goalLine = new LimitLine(this.STEPS_GOAL);
        goalLine.setLineColor(getResources().getColor(C1661R.color.steps_color));
        goalLine.setLineWidth(1.5f);
        goalLine.enableDashedLine(15.0f, 10.0f, 0.0f);
        yAxisLeft.addLimitLine(goalLine);
        YAxis yAxisRight = this.stepsChart.getAxisRight();
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawAxisLine(true);
    }

    @Override // id.icapps.savera.activities.charts.StepsFragment, id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.steps);
    }

    @Override // id.icapps.savera.activities.charts.StepsFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        this.DESCRIPTION_COLOR = GBApplication.getTextColor(getContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public StepsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        Date to = new Date(getTSEnd() * 1000);
        Date from = DateUtils.addDays(to, -(this.TOTAL_DAYS - 1));
        String toFormattedDate = new SimpleDateFormat("E, MMM dd").format(to);
        String fromFormattedDate = new SimpleDateFormat("E, MMM dd").format(from);
        this.mDateView.setText(fromFormattedDate + " - " + toFormattedDate);
        day.setTime(to);
        List<StepsFragment.StepsDay> stepsDaysData = getMyStepsDaysData(db, day, device);
        return new StepsData(stepsDaysData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(StepsData stepsData) {
        this.stepsChart.setData(null);
        List<BarEntry> entries = new ArrayList<>();
        int counter = 0;
        for (StepsFragment.StepsDay day : stepsData.days) {
            entries.add(new BarEntry(counter, (float) day.steps));
            counter++;
        }
        BarDataSet set = new BarDataSet(entries, "Steps");
        set.setDrawValues(true);
        set.setColors(getResources().getColor(C1661R.color.steps_color));
        XAxis x = this.stepsChart.getXAxis();
        x.setValueFormatter(getStepsChartDayValueFormatter(stepsData));
        this.stepsChart.getAxisLeft().setAxisMaximum(Math.max(set.getYMax(), this.STEPS_GOAL) + 2000.0f);
        BarData barData = new BarData(set);
        barData.setValueTextColor(-7829368);
        barData.setValueTextSize(10.0f);
        if (this.TOTAL_DAYS > 7) {
            this.stepsChart.setRenderer(new AngledLabelsChartRenderer(this.stepsChart, this.stepsChart.getAnimator(), this.stepsChart.getViewPortHandler()));
        }
        this.stepsChart.setData(barData);
        this.stepsAvg.setText(String.format(String.valueOf(stepsData.stepsDailyAvg), new Object[0]));
        this.distanceAvg.setText(getString(C1661R.string.steps_distance_unit, Double.valueOf(stepsData.distanceDailyAvg)));
        this.stepsTotal.setText(String.format(String.valueOf(stepsData.totalSteps), new Object[0]));
        this.distanceTotal.setText(getString(C1661R.string.steps_distance_unit, Double.valueOf(stepsData.totalDistance)));
    }

    ValueFormatter getStepsChartDayValueFormatter(final StepsData stepsData) {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.StepsPeriodFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                StepsFragment.StepsDay day = stepsData.days.get((int) value);
                String pattern = StepsPeriodFragment.this.TOTAL_DAYS > 7 ? "dd" : "EEE";
                SimpleDateFormat formatLetterDay = new SimpleDateFormat(pattern, Locale.getDefault());
                return formatLetterDay.format(new Date(day.day.getTimeInMillis()));
            }
        };
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.stepsChart.invalidate();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void setupLegend(Chart<?> chart) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class StepsData extends ChartsData {
        List<StepsFragment.StepsDay> days;
        double distanceDailyAvg;
        long stepsDailyAvg;
        StepsFragment.StepsDay todayStepsDay;
        long totalSteps = 0;
        double totalDistance = 0.0d;

        protected StepsData(List<StepsFragment.StepsDay> days) {
            this.stepsDailyAvg = 0L;
            this.distanceDailyAvg = 0.0d;
            this.days = days;
            int daysCounter = 0;
            for (StepsFragment.StepsDay day : days) {
                this.totalSteps += day.steps;
                this.totalDistance += day.distance;
                if (day.steps > 0) {
                    daysCounter++;
                }
            }
            if (daysCounter > 0) {
                this.stepsDailyAvg = this.totalSteps / daysCounter;
                this.distanceDailyAvg = this.totalDistance / daysCounter;
            }
            this.todayStepsDay = days.get(days.size() - 1);
        }
    }
}
