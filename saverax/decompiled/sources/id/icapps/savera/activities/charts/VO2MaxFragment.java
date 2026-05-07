package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.VO2MaxFragment;
import id.icapps.savera.activities.dashboard.AbstractDashboardVO2MaxWidget;
import id.icapps.savera.activities.dashboard.GaugeDrawer;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.Vo2MaxSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Vo2MaxSample;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.lang.Iterable;
import p010j$.util.function.Consumer$CC;

/* loaded from: classes15.dex */
public class VO2MaxFragment extends AbstractChartFragment<VO2MaxData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) VO2MaxFragment.class);
    protected int CHART_TEXT_COLOR;
    protected int LEGEND_TEXT_COLOR;
    protected int TEXT_COLOR;
    GBDevice device;
    protected GaugeDrawer gaugeDrawer;
    private TextView mDateView;
    private GridLayout tilesGridWrapper;
    private int tsFrom;
    private LineChart vo2MaxChart;
    private ImageView vo2MaxCyclingGauge;
    private TextView vo2MaxCyclingValue;
    private ImageView vo2MaxRunningGauge;
    private TextView vo2MaxRunningValue;
    private RelativeLayout vo2maxCyclingWrapper;
    private RelativeLayout vo2maxRunningWrapper;

    public VO2MaxFragment() {
        super(new String[0]);
        this.gaugeDrawer = new GaugeDrawer();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_vo2max, container, false);
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.vo2max_date_view);
        this.vo2MaxRunningValue = (TextView) rootView.findViewById(C1661R.id.vo2max_running_gauge_value);
        this.vo2MaxCyclingValue = (TextView) rootView.findViewById(C1661R.id.vo2max_cycling_gauge_value);
        this.vo2MaxRunningGauge = (ImageView) rootView.findViewById(C1661R.id.vo2max_running_gauge);
        this.vo2MaxCyclingGauge = (ImageView) rootView.findViewById(C1661R.id.vo2max_cycling_gauge);
        this.vo2MaxChart = (LineChart) rootView.findViewById(C1661R.id.vo2max_chart);
        this.vo2maxCyclingWrapper = (RelativeLayout) rootView.findViewById(C1661R.id.vo2max_cycling_card_layout);
        this.vo2maxRunningWrapper = (RelativeLayout) rootView.findViewById(C1661R.id.vo2max_running_card_layout);
        this.tilesGridWrapper = (GridLayout) rootView.findViewById(C1661R.id.tiles_grid_wrapper);
        this.device = getChartsHost().getDevice();
        if (!supportsVO2MaxCycling(this.device)) {
            this.tilesGridWrapper.removeView(this.vo2maxCyclingWrapper);
        }
        if (!supportsVO2MaxRunning(this.device)) {
            this.tilesGridWrapper.removeView(this.vo2maxRunningWrapper);
        }
        setupVO2MaxChart();
        refresh();
        setupLegend(this.vo2MaxChart);
        return rootView;
    }

    public boolean supportsVO2MaxCycling(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator != null && coordinator.supportsVO2MaxCycling();
    }

    public boolean supportsVO2MaxRunning(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator != null && coordinator.supportsVO2MaxRunning();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.menuitem_vo2_max);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.LEGEND_TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public VO2MaxData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        VO2MaxFragment vO2MaxFragment = this;
        DBHandler dBHandler = db;
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(getEndDate());
        vO2MaxFragment.mDateView.setText(formattedDate);
        List<VO2MaxRecord> records = new ArrayList<>();
        int tsEnd = getTSEnd();
        Calendar day = Calendar.getInstance();
        long j = 1000;
        day.setTimeInMillis(tsEnd * 1000);
        day.set(11, 0);
        day.set(12, 0);
        day.set(13, 0);
        day.add(6, -30);
        vO2MaxFragment.tsFrom = (int) (day.getTimeInMillis() / 1000);
        List<? extends Vo2MaxSample> samples = vO2MaxFragment.getAllSamples(dBHandler, device, vO2MaxFragment.tsFrom, tsEnd);
        for (Vo2MaxSample sample : samples) {
            records.add(new VO2MaxRecord(sample.getTimestamp() / j, sample.getValue(), sample.getType()));
            j = 1000;
        }
        Map<Vo2MaxSample.Type, VO2MaxRecord> latestValues = new HashMap<>();
        Vo2MaxSample.Type[] values = Vo2MaxSample.Type.values();
        int length = values.length;
        int i = 0;
        while (i < length) {
            Vo2MaxSample.Type type = values[i];
            Vo2MaxSample sample2 = vO2MaxFragment.getLatestVo2MaxSample(dBHandler, device, type);
            if (sample2 != null) {
                latestValues.put(type, new VO2MaxRecord(sample2.getTimestamp() / 1000, sample2.getValue(), type));
            }
            i++;
            vO2MaxFragment = this;
            dBHandler = db;
        }
        return new VO2MaxData(records, latestValues);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(VO2MaxData vo2MaxData) {
        new TimestampTranslation();
        final List<Entry> runningEntries = new ArrayList<>();
        final List<Entry> cyclingEntries = new ArrayList<>();
        Iterable.EL.forEach(vo2MaxData.records, new Consumer() { // from class: id.icapps.savera.activities.charts.VO2MaxFragment$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                VO2MaxFragment.this.m518xea3b4bbe(runningEntries, cyclingEntries, (VO2MaxFragment.VO2MaxRecord) obj);
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        });
        int[] colors = AbstractDashboardVO2MaxWidget.getColors();
        float[] segments = AbstractDashboardVO2MaxWidget.getSegments();
        float[] vo2MaxRanges = AbstractDashboardVO2MaxWidget.getVO2MaxRanges();
        List<ILineDataSet> lineDataSets = new ArrayList<>();
        if (supportsVO2MaxRunning(this.device)) {
            VO2MaxRecord latestRunningRecord = vo2MaxData.getLatestValue(Vo2MaxSample.Type.RUNNING);
            float runningVO2MaxValue = calculateVO2maxGaugeValue(vo2MaxRanges, latestRunningRecord != null ? latestRunningRecord.value : 0.0f);
            this.vo2MaxRunningValue.setText(String.valueOf(latestRunningRecord != null ? Integer.valueOf(Math.round(latestRunningRecord.value)) : "-"));
            this.gaugeDrawer.drawSegmentedGauge(this.vo2MaxRunningGauge, colors, segments, runningVO2MaxValue, false, true);
            lineDataSets.add(createDataSet(runningEntries, getResources().getColor(C1661R.color.vo2max_running_char_line_color), getString(C1661R.string.vo2max_running)));
        }
        if (supportsVO2MaxCycling(this.device)) {
            VO2MaxRecord latestCyclingRecord = vo2MaxData.getLatestValue(Vo2MaxSample.Type.CYCLING);
            float cyclingVO2MaxValue = calculateVO2maxGaugeValue(vo2MaxRanges, latestCyclingRecord != null ? latestCyclingRecord.value : 0.0f);
            this.gaugeDrawer.drawSegmentedGauge(this.vo2MaxCyclingGauge, colors, segments, cyclingVO2MaxValue, false, true);
            this.vo2MaxCyclingValue.setText(String.valueOf(latestCyclingRecord != null ? Integer.valueOf(Math.round(latestCyclingRecord.value)) : "-"));
            lineDataSets.add(createDataSet(cyclingEntries, getResources().getColor(C1661R.color.vo2max_cycling_char_line_color), getString(C1661R.string.vo2max_cycling)));
        }
        LineData lineData = new LineData(lineDataSets);
        this.vo2MaxChart.getXAxis().setValueFormatter(getVO2MaxLineChartValueFormatter());
        this.vo2MaxChart.setData(lineData);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateChartsnUIThread$0$id-icapps-savera-activities-charts-VO2MaxFragment */
    public /* synthetic */ void m518xea3b4bbe(List runningEntries, List cyclingEntries, VO2MaxRecord record) {
        float nd = ((float) (record.timestamp - this.tsFrom)) / 86400.0f;
        switch (record.type) {
            case RUNNING:
                runningEntries.add(new Entry(nd, record.value));
                return;
            case CYCLING:
                cyclingEntries.add(new Entry(nd, record.value));
                return;
            default:
                return;
        }
    }

    ValueFormatter getVO2MaxLineChartValueFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.VO2MaxFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                Calendar day = Calendar.getInstance();
                day.setTimeInMillis(VO2MaxFragment.this.tsFrom * 1000);
                day.add(6, (int) value);
                return new SimpleDateFormat("dd/MM").format(day.getTime());
            }
        };
    }

    private float calculateVO2maxGaugeValue(float[] vo2MaxRanges, float vo2MaxValue) {
        for (int i = 0; i < vo2MaxRanges.length; i++) {
            if (vo2MaxValue - vo2MaxRanges[i] > 0.0f) {
                float rangeValue = i + (-1) >= 0 ? vo2MaxRanges[i - 1] : 60.0f;
                float rangeDiff = rangeValue - vo2MaxRanges[i];
                float valueDiff = vo2MaxValue - vo2MaxRanges[i];
                float multiplayer = valueDiff / rangeDiff;
                float value = ((4 - i) * 0.2f) + ((multiplayer <= 1.0f ? multiplayer : 1.0f) * 0.2f);
                return value;
            }
        }
        return -1.0f;
    }

    protected LineDataSet createDataSet(List<Entry> values, int color, String label) {
        LineDataSet lineDataSet = new LineDataSet(values, label);
        lineDataSet.setColor(color);
        lineDataSet.setDrawCircles(false);
        lineDataSet.setLineWidth(2.0f);
        lineDataSet.setFillAlpha(255);
        lineDataSet.setCircleRadius(5.0f);
        lineDataSet.setDrawCircles(true);
        lineDataSet.setDrawCircleHole(true);
        lineDataSet.setCircleColor(color);
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        lineDataSet.setDrawValues(true);
        lineDataSet.setValueTextSize(10.0f);
        lineDataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        lineDataSet.setValueFormatter(new ValueFormatter() { // from class: id.icapps.savera.activities.charts.VO2MaxFragment.2
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Integer.valueOf(Math.round(value)));
            }
        });
        return lineDataSet;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.vo2MaxChart.invalidate();
    }

    public List<? extends Vo2MaxSample> getAllSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends Vo2MaxSample> sampleProvider = coordinator.getVo2MaxSampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
    }

    public Vo2MaxSample getLatestVo2MaxSample(DBHandler db, GBDevice device, Vo2MaxSample.Type type) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        Vo2MaxSampleProvider sampleProvider = (Vo2MaxSampleProvider) coordinator.getVo2MaxSampleProvider(device, db.getDaoSession());
        return sampleProvider.getLatestSample(type, getTSEnd() * 1000);
    }

    private void setupVO2MaxChart() {
        XAxis xAxisBottom = this.vo2MaxChart.getXAxis();
        xAxisBottom.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisBottom.setDrawLabels(true);
        xAxisBottom.setDrawGridLines(false);
        xAxisBottom.setEnabled(true);
        xAxisBottom.setDrawLimitLinesBehindData(true);
        xAxisBottom.setTextColor(this.CHART_TEXT_COLOR);
        xAxisBottom.setAxisMinimum(0.0f);
        xAxisBottom.setAxisMaximum(31.0f);
        xAxisBottom.setGranularity(1.0f);
        xAxisBottom.setGranularityEnabled(true);
        YAxis yAxisLeft = this.vo2MaxChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMaximum(100.0f);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setDrawTopYLabelEntry(true);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisRight = this.vo2MaxChart.getAxisRight();
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawAxisLine(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        chart.getLegend().setWordWrapEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class VO2MaxRecord {
        long timestamp;
        Vo2MaxSample.Type type;
        float value;

        protected VO2MaxRecord(long timestamp, float value, Vo2MaxSample.Type type) {
            this.timestamp = timestamp;
            this.value = value;
            this.type = type;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class VO2MaxData extends ChartsData {
        private final Map<Vo2MaxSample.Type, VO2MaxRecord> latestValues;
        private final List<? extends VO2MaxRecord> records;

        protected VO2MaxData(List<? extends VO2MaxRecord> records, Map<Vo2MaxSample.Type, VO2MaxRecord> latestValues) {
            this.records = records;
            this.latestValues = latestValues;
        }

        public VO2MaxRecord getLatestValue(Vo2MaxSample.Type type) {
            return this.latestValues.get(type);
        }
    }
}
