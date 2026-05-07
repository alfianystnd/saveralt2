package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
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
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.TemperatureSample;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class TemperatureChartFragment extends AbstractChartFragment<TemperatureChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) TemperatureChartFragment.class);
    private int BACKGROUND_COLOR;
    private int CHART_TEXT_COLOR;
    private int DESCRIPTION_COLOR;
    protected final int TOTAL_DAYS;
    private LineChart mTemperatureChart;

    public TemperatureChartFragment() {
        super(new String[0]);
        this.TOTAL_DAYS = getRangeDays();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(requireContext());
        this.DESCRIPTION_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
    }

    private int getRangeDays() {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return 30;
        }
        return 7;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public TemperatureChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<? extends TemperatureSample> samples = getSamples(db, device);
        LOG.info("Got {} temperature samples", Integer.valueOf(samples.size()));
        return new TemperatureChartsDataBuilder(samples).build();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(TemperatureChartsData temperatureData) {
        this.mTemperatureChart.setData(null);
        this.mTemperatureChart.getXAxis().setValueFormatter(temperatureData.getXValueFormatter());
        this.mTemperatureChart.getXAxis().setAvoidFirstLastClipping(true);
        this.mTemperatureChart.getAxisLeft().setAxisMinimum(30.0f);
        this.mTemperatureChart.getAxisLeft().setAxisMaximum(45.0f);
        this.mTemperatureChart.setData(temperatureData.getData());
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.menuitem_temperature);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_temperaturechart, container, false);
        this.mTemperatureChart = (LineChart) rootView.findViewById(C1661R.id.temperature_line_chart);
        setupLineChart();
        refresh();
        return rootView;
    }

    private void setupLineChart() {
        this.mTemperatureChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mTemperatureChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.mTemperatureChart);
        XAxis x = this.mTemperatureChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis yAxisLeft = this.mTemperatureChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setDrawTopYLabelEntry(false);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        yAxisLeft.setEnabled(true);
        YAxis yAxisRight = this.mTemperatureChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawLabels(false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mTemperatureChart.animateX(250, Easing.EaseInOutQuart);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected boolean isSingleDay() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public int getTSStart() {
        return getTSEnd() - (((this.TOTAL_DAYS * 24) * 60) * 60);
    }

    private List<? extends TemperatureSample> getSamples(DBHandler db, GBDevice device) {
        int tsStart = getTSStart();
        int tsEnd = getTSEnd();
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends TemperatureSample> sampleProvider = coordinator.getTemperatureSampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsStart * 1000, tsEnd * 1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public class TemperatureChartsDataBuilder {
        private final List<? extends TemperatureSample> samples;

        public TemperatureChartsDataBuilder(List<? extends TemperatureSample> samples) {
            this.samples = samples;
        }

        public TemperatureChartsData build() {
            TimestampTranslation tsTranslation = new TimestampTranslation();
            List<Entry> entries = new ArrayList<>();
            long firstTs = 0;
            for (TemperatureSample sample : this.samples) {
                int timestamp_in_seconds = (int) (sample.getTimestamp() / 1000);
                entries.add(new Entry(tsTranslation.shorten(timestamp_in_seconds), sample.getTemperature()));
                if (firstTs == 0) {
                    firstTs = sample.getTimestamp();
                }
            }
            LineDataSet dataSet = new LineDataSet(entries, TemperatureChartFragment.this.getString(C1661R.string.menuitem_temperature));
            dataSet.setLineWidth(2.2f);
            dataSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
            dataSet.setCubicIntensity(0.1f);
            dataSet.setDrawCircles(true);
            dataSet.setCircleRadius(5.0f);
            dataSet.setDrawCircleHole(false);
            dataSet.setDrawValues(true);
            dataSet.setValueTextSize(10.0f);
            dataSet.setValueTextColor(TemperatureChartFragment.this.CHART_TEXT_COLOR);
            dataSet.setHighlightEnabled(true);
            dataSet.setValueFormatter(new MyValueFormatter());
            LineData lineData = new LineData(dataSet);
            return new TemperatureChartsData(lineData, tsTranslation);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class TemperatureChartsData extends DefaultChartsData<LineData> {
        public TemperatureChartsData(LineData lineData, TimestampTranslation tsTranslation) {
            super(lineData, new dateFormatter(tsTranslation));
        }
    }

    /* loaded from: classes15.dex */
    protected static class dateFormatter extends ValueFormatter {
        SimpleDateFormat annotationDateFormat = new SimpleDateFormat("dd.MM.");
        Calendar cal = GregorianCalendar.getInstance();
        private final TimestampTranslation tsTranslation;

        public dateFormatter(TimestampTranslation tsTranslation) {
            this.tsTranslation = tsTranslation;
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getFormattedValue(float value) {
            this.cal.clear();
            int ts = (int) value;
            this.cal.setTimeInMillis(this.tsTranslation.toOriginalValue(ts) * 1000);
            Date date = this.cal.getTime();
            return this.annotationDateFormat.format(date);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class MyValueFormatter extends ValueFormatter {
        private final DecimalFormat formatter = new DecimalFormat("0.00");

        protected MyValueFormatter() {
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getPointLabel(Entry entry) {
            return this.formatter.format(entry.getY());
        }
    }
}
