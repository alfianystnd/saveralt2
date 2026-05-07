package id.icapps.savera.activities.charts;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.FragmentManager;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.StepsFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivityUser;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class StepsDailyFragment extends StepsFragment<StepsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) BodyEnergyFragment.class);
    protected int STEPS_GOAL;
    private TextView distance;
    private TextView mDateView;
    private TextView steps;
    private LineChart stepsChart;
    private ImageView stepsGauge;
    ImageView stepsStreaksButton;

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_steps, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.StepsDailyFragment$$ExternalSyntheticLambda0
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    StepsDailyFragment.this.m515xca0268f1(view, i, i2, i3, i4);
                }
            });
        }
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.steps_date_view);
        this.stepsGauge = (ImageView) rootView.findViewById(C1661R.id.steps_gauge);
        this.steps = (TextView) rootView.findViewById(C1661R.id.steps_count);
        this.distance = (TextView) rootView.findViewById(C1661R.id.steps_distance);
        this.stepsChart = (LineChart) rootView.findViewById(C1661R.id.steps_daily_chart);
        setupStepsChart();
        this.STEPS_GOAL = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
        refresh();
        this.stepsStreaksButton = (ImageView) rootView.findViewById(C1661R.id.steps_streaks_button);
        this.stepsStreaksButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.StepsDailyFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FragmentManager fm = StepsDailyFragment.this.getActivity().getSupportFragmentManager();
                StepStreaksDashboard stepStreaksDashboard = StepStreaksDashboard.newInstance(StepsDailyFragment.this.STEPS_GOAL, StepsDailyFragment.this.getChartsHost().getDevice());
                stepStreaksDashboard.show(fm, "steps_streaks_dashboard");
            }
        });
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-StepsDailyFragment */
    public /* synthetic */ void m515xca0268f1(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    @Override // id.icapps.savera.activities.charts.StepsFragment, id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.steps);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public StepsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        StepsFragment.StepsDay stepsDay;
        Calendar day = Calendar.getInstance();
        day.setTime(chartsHost.getEndDate());
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(chartsHost.getEndDate());
        this.mDateView.setText(formattedDate);
        List<StepsFragment.StepsDay> stepsDayList = getMyStepsDaysData(db, day, device);
        if (stepsDayList.isEmpty()) {
            LOG.error("Failed to get StepsDay for {}", day);
            stepsDay = new StepsFragment.StepsDay(day, 0L, 0.0d);
        } else {
            StepsFragment.StepsDay stepsDay2 = stepsDayList.get(0);
            stepsDay = stepsDay2;
        }
        List<? extends ActivitySample> samplesOfDay = getSamplesOfDay(db, day, 0, device);
        return new StepsData(stepsDay, samplesOfDay);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(StepsData stepsData) {
        int width = (int) TypedValue.applyDimension(1, 300.0f, GBApplication.getContext().getResources().getDisplayMetrics());
        this.stepsGauge.setImageBitmap(drawGauge(width, width / 15, getResources().getColor(C1661R.color.steps_color), (int) stepsData.todayStepsDay.steps, this.STEPS_GOAL));
        this.steps.setText(String.format(String.valueOf(stepsData.todayStepsDay.steps), new Object[0]));
        this.distance.setText(getString(C1661R.string.steps_distance_unit, Double.valueOf(stepsData.todayStepsDay.distance)));
        List<LegendEntry> legendEntries = new ArrayList<>(1);
        LegendEntry stepsEntry = new LegendEntry();
        stepsEntry.label = getString(C1661R.string.steps);
        stepsEntry.formColor = getResources().getColor(C1661R.color.steps_color);
        legendEntries.add(stepsEntry);
        this.stepsChart.getLegend().setTextColor(this.TEXT_COLOR);
        this.stepsChart.getLegend().setCustom(legendEntries);
        List<Entry> lineEntries = new ArrayList<>();
        TimestampTranslation tsTranslation = new TimestampTranslation();
        int sum = 0;
        for (ActivitySample sample : stepsData.samples) {
            if (sample.getSteps() > 0) {
                sum += sample.getSteps();
            }
            lineEntries.add(new Entry(tsTranslation.shorten(sample.getTimestamp()), sum));
        }
        this.stepsChart.getXAxis().setValueFormatter(new SampleXLabelFormatter(tsTranslation, "HH:mm"));
        if (sum < this.STEPS_GOAL) {
            this.stepsChart.getAxisLeft().setAxisMaximum(this.STEPS_GOAL);
        } else {
            this.stepsChart.getAxisLeft().resetAxisMaximum();
        }
        LineDataSet lineDataSet = new LineDataSet(lineEntries, getString(C1661R.string.steps));
        lineDataSet.setColor(getResources().getColor(C1661R.color.steps_color));
        lineDataSet.setDrawCircles(false);
        lineDataSet.setLineWidth(2.0f);
        lineDataSet.setFillAlpha(255);
        lineDataSet.setDrawCircles(false);
        lineDataSet.setCircleColor(getResources().getColor(C1661R.color.steps_color));
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        lineDataSet.setDrawValues(false);
        lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineDataSet.setDrawFilled(true);
        lineDataSet.setFillAlpha(60);
        lineDataSet.setFillColor(getResources().getColor(C1661R.color.steps_color));
        LimitLine goalLine = new LimitLine(this.STEPS_GOAL);
        goalLine.setLineColor(getResources().getColor(C1661R.color.steps_color));
        goalLine.setLineWidth(1.5f);
        goalLine.enableDashedLine(15.0f, 10.0f, 0.0f);
        this.stepsChart.getAxisLeft().removeAllLimitLines();
        this.stepsChart.getAxisLeft().addLimitLine(goalLine);
        this.stepsChart.getAxisLeft().setAxisMaximum(Math.max(lineDataSet.getYMax(), this.STEPS_GOAL) + 2000.0f);
        List<ILineDataSet> lineDataSets = new ArrayList<>();
        lineDataSets.add(lineDataSet);
        LineData lineData = new LineData(lineDataSets);
        this.stepsChart.setData(lineData);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.stepsChart.invalidate();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void setupLegend(Chart<?> chart) {
    }

    private void setupStepsChart() {
        this.stepsChart.getDescription().setEnabled(false);
        this.stepsChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxisBottom = this.stepsChart.getXAxis();
        xAxisBottom.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisBottom.setDrawLabels(true);
        xAxisBottom.setDrawGridLines(false);
        xAxisBottom.setEnabled(true);
        xAxisBottom.setDrawLimitLinesBehindData(true);
        xAxisBottom.setTextColor(this.CHART_TEXT_COLOR);
        xAxisBottom.setAxisMinimum(0.0f);
        xAxisBottom.setAxisMaximum(86400.0f);
        YAxis yAxisLeft = this.stepsChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setDrawTopYLabelEntry(true);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisRight = this.stepsChart.getAxisRight();
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawAxisLine(true);
    }

    Bitmap drawGauge(int width, int barWidth, int filledColor, int value, int maxValue) {
        int barMargin = (int) Math.ceil(barWidth / 2.0f);
        float filledFactor = value / maxValue;
        Bitmap bitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(barWidth);
        paint.setColor(getResources().getColor(C1661R.color.gauge_line_color));
        canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 90.0f, 360.0f, false, paint);
        paint.setStrokeWidth(barWidth);
        paint.setColor(filledColor);
        canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 270.0f, filledFactor * 360.0f, false, paint);
        Paint textPaint = new Paint();
        textPaint.setColor(this.TEXT_COLOR);
        float textPixels = TypedValue.applyDimension(2, width * 0.06f, requireContext().getResources().getDisplayMetrics());
        textPaint.setTextSize(textPixels);
        textPaint.setTextAlign(Paint.Align.CENTER);
        int yPos = (int) ((width / 2.0f) - ((textPaint.descent() + textPaint.ascent()) / 2.0f));
        canvas.drawText(String.valueOf(value), width / 2.0f, yPos, textPaint);
        Paint textLowerPaint = new Paint();
        textLowerPaint.setColor(this.TEXT_COLOR);
        textLowerPaint.setTextAlign(Paint.Align.CENTER);
        float textLowerPixels = TypedValue.applyDimension(2, width * 0.025f, requireContext().getResources().getDisplayMetrics());
        textLowerPaint.setTextSize(textLowerPixels);
        int yPosLowerText = (int) ((width / 2.0f) - textPaint.ascent());
        canvas.drawText(String.valueOf(maxValue), width / 2.0f, yPosLowerText, textLowerPaint);
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class StepsData extends ChartsData {
        List<? extends ActivitySample> samples;
        StepsFragment.StepsDay todayStepsDay;

        public StepsData(StepsFragment.StepsDay todayStepsDay, List<? extends ActivitySample> samplesOfDay) {
            this.todayStepsDay = todayStepsDay;
            this.samples = samplesOfDay;
        }
    }
}
