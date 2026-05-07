package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.util.Prefs;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

/* loaded from: classes15.dex */
public class CyclingChartFragment extends AbstractChartFragment<CyclingChartsData> {
    private int BACKGROUND_COLOR;
    private int CHART_LINE_COLOR_DISTANCE;
    private int CHART_LINE_COLOR_SPEED;
    private int CHART_TEXT_COLOR;
    private int DESCRIPTION_COLOR;
    private int LEGEND_TEXT_COLOR;
    private LineChart cyclingHistoryChart;
    private final Prefs prefs;

    public CyclingChartFragment() {
        super(new String[0]);
        this.prefs = GBApplication.getPrefs();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class CyclingChartsData extends DefaultChartsData<LineData> {
        public CyclingChartsData(LineData lineData) {
            super(lineData, new TimeFormatter());
        }
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return "Cycling data";
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(requireContext());
        int textColor = GBApplication.getTextColor(requireContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
        if (this.prefs.getBoolean("chart_heartrate_color", false)) {
            this.CHART_LINE_COLOR_DISTANCE = ContextCompat.getColor(getContext(), C1661R.color.chart_activity_dark);
            this.CHART_LINE_COLOR_SPEED = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate);
        } else {
            this.CHART_LINE_COLOR_DISTANCE = ContextCompat.getColor(getContext(), C1661R.color.chart_activity_light);
            this.CHART_LINE_COLOR_SPEED = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate_alternative);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public CyclingChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<CyclingSample> samples = getSamples(db, device);
        return new CyclingChartsDataBuilder(samples).build();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public class CyclingChartsDataBuilder {
        long averageNumSamples;
        long averageSum;
        private final List<Entry> lineEntries = new ArrayList();
        private final List<CyclingSample> samples;

        public CyclingChartsDataBuilder(List<CyclingSample> samples) {
            this.samples = samples;
        }

        private void reset() {
            this.lineEntries.clear();
            this.averageSum = 0L;
            this.averageNumSamples = 0L;
        }

        public CyclingChartsData build() {
            List<Entry> distanceEntries = new ArrayList<>();
            List<Entry> speedEntries = new ArrayList<>();
            Float dayStart = Float.valueOf(0.0f);
            float f = 1000.0f;
            if (!this.samples.isEmpty()) {
                dayStart = Float.valueOf(this.samples.get(0).getDistance().floatValue() / 1000.0f);
            }
            int nextIndex = 0;
            CyclingSample oldSample = null;
            for (CyclingSample sample : this.samples) {
                distanceEntries.add(new Entry((float) sample.getTimestamp(), (sample.getDistance().floatValue() / f) - dayStart.floatValue()));
                if (oldSample != null) {
                    float deltaMeters = sample.getDistance().floatValue() - oldSample.getDistance().floatValue();
                    float deltaMillis = (float) (sample.getTimestamp() - oldSample.getTimestamp());
                    float metersPerMillisecond = deltaMeters / deltaMillis;
                    float kmh = 3600.0f * metersPerMillisecond;
                    if (kmh < 6.0d) {
                        speedEntries.add(new Entry((float) (oldSample.getTimestamp() + 30000), 0.0f));
                    }
                    speedEntries.add(new Entry((float) sample.getTimestamp(), kmh));
                }
                nextIndex++;
                oldSample = sample;
                f = 1000.0f;
            }
            LineDataSet distanceSet = new LineDataSet(distanceEntries, "Cycling");
            distanceSet.setLineWidth(2.2f);
            distanceSet.setColor(CyclingChartFragment.this.CHART_LINE_COLOR_DISTANCE);
            distanceSet.setDrawCircles(false);
            distanceSet.setDrawCircleHole(false);
            distanceSet.setDrawValues(true);
            distanceSet.setValueTextSize(10.0f);
            distanceSet.setValueTextColor(CyclingChartFragment.this.CHART_TEXT_COLOR);
            distanceSet.setHighlightEnabled(false);
            distanceSet.setValueFormatter(new CyclingDistanceFormatter(CyclingChartFragment.this, dayStart));
            distanceSet.setAxisDependency(CyclingChartFragment.this.cyclingHistoryChart.getAxisLeft().getAxisDependency());
            LineData lineData = new LineData(distanceSet);
            LineDataSet speedSet = new LineDataSet(speedEntries, ActivitySummaryEntries.GROUP_SPEED);
            speedSet.setLineWidth(2.2f);
            speedSet.setColor(CyclingChartFragment.this.CHART_LINE_COLOR_SPEED);
            speedSet.setDrawCircles(false);
            speedSet.setDrawCircleHole(false);
            speedSet.setDrawValues(true);
            speedSet.setValueTextSize(10.0f);
            speedSet.setValueTextColor(CyclingChartFragment.this.CHART_TEXT_COLOR);
            speedSet.setHighlightEnabled(true);
            speedSet.setValueFormatter(new CyclingSpeedFormatter(CyclingChartFragment.this));
            speedSet.setAxisDependency(CyclingChartFragment.this.cyclingHistoryChart.getAxisRight().getAxisDependency());
            lineData.addDataSet(speedSet);
            return new CyclingChartsData(lineData);
        }
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.cyclingHistoryChart.animateX(250, Easing.EaseInOutQuart);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(2);
        LegendEntry distanceEntry = new LegendEntry();
        distanceEntry.label = getString(C1661R.string.activity_list_summary_distance);
        distanceEntry.formColor = this.CHART_LINE_COLOR_DISTANCE;
        legendEntries.add(distanceEntry);
        LegendEntry speedEntry = new LegendEntry();
        speedEntry.label = getString(C1661R.string.Speed);
        speedEntry.formColor = this.CHART_LINE_COLOR_SPEED;
        legendEntries.add(speedEntry);
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(CyclingChartsData cyclingData) {
        this.cyclingHistoryChart.setData(null);
        this.cyclingHistoryChart.getXAxis().setValueFormatter(cyclingData.getXValueFormatter());
        this.cyclingHistoryChart.getXAxis().setAvoidFirstLastClipping(true);
        this.cyclingHistoryChart.setData(cyclingData.getData());
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_cycling, container, false);
        this.cyclingHistoryChart = (LineChart) rootView.findViewById(C1661R.id.chart_cycling_history);
        this.cyclingHistoryChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.cyclingHistoryChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.cyclingHistoryChart);
        XAxis x = this.cyclingHistoryChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(true);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis yAxisLeft = this.cyclingHistoryChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setTextColor(this.CHART_LINE_COLOR_DISTANCE);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setGridColor(this.CHART_LINE_COLOR_DISTANCE);
        YAxis yAxisRight = this.cyclingHistoryChart.getAxisRight();
        yAxisRight.setDrawGridLines(true);
        yAxisRight.setTextColor(this.CHART_LINE_COLOR_SPEED);
        yAxisRight.setEnabled(true);
        yAxisRight.setGridColor(this.CHART_LINE_COLOR_SPEED);
        refresh();
        return rootView;
    }

    private List<CyclingSample> getSamples(DBHandler db, GBDevice device) {
        int tsStart = getTSStart();
        int tsEnd = getTSEnd();
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<CyclingSample> sampleProvider = coordinator.getCyclingSampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsStart * 1000, tsEnd * 1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class CyclingDistanceFormatter extends ValueFormatter {
        Float dayStartDistance;
        CyclingChartFragment fragment;

        public CyclingDistanceFormatter(CyclingChartFragment fragment, Float dayStartDistance) {
            this.dayStartDistance = dayStartDistance;
            this.fragment = fragment;
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getPointLabel(Entry entry) {
            return this.fragment.getString(C1661R.string.chart_cycling_point_label_distance, Float.valueOf(entry.getY()), Float.valueOf(entry.getY() + this.dayStartDistance.floatValue()));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class CyclingSpeedFormatter extends ValueFormatter {
        CyclingChartFragment fragment;

        public CyclingSpeedFormatter(CyclingChartFragment fragment) {
            this.fragment = fragment;
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getPointLabel(Entry entry) {
            return this.fragment.getString(C1661R.string.chart_cycling_point_label_speed, Float.valueOf(entry.getY()));
        }
    }

    /* loaded from: classes15.dex */
    protected static class TimeFormatter extends ValueFormatter {
        DateFormat annotationDateFormat = SimpleDateFormat.getTimeInstance(3);
        Calendar cal = GregorianCalendar.getInstance();

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getFormattedValue(float value) {
            this.cal.clear();
            this.cal.setTimeInMillis(value);
            Date date = this.cal.getTime();
            return this.annotationDateFormat.format(date);
        }
    }
}
