package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.LimitLine;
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
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class Spo2ChartFragment extends AbstractChartFragment<Spo2ChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) Spo2ChartFragment.class);
    private int BACKGROUND_COLOR;
    private final boolean CHARTS_SLEEP_RANGE_24H;
    private int CHART_LINE_COLOR;
    private int CHART_TEXT_COLOR;
    private int DESCRIPTION_COLOR;
    private int LEGEND_TEXT_COLOR;
    private final boolean SHOW_CHARTS_AVERAGE;
    private String SPO2_AVERAGE_LABEL;
    private LineChart mSpo2Chart;
    private final Prefs prefs;

    public Spo2ChartFragment() {
        super(new String[0]);
        this.prefs = GBApplication.getPrefs();
        this.CHARTS_SLEEP_RANGE_24H = this.prefs.getBoolean("chart_sleep_range_24h", false);
        this.SHOW_CHARTS_AVERAGE = this.prefs.getBoolean("charts_show_average", true);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(requireContext());
        int textColor = GBApplication.getTextColor(requireContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
        if (this.prefs.getBoolean("chart_heartrate_color", false)) {
            this.CHART_LINE_COLOR = ContextCompat.getColor(requireContext(), C1661R.color.chart_heartrate_alternative);
        } else {
            this.CHART_LINE_COLOR = ContextCompat.getColor(requireContext(), C1661R.color.chart_heartrate);
        }
        this.SPO2_AVERAGE_LABEL = requireContext().getString(C1661R.string.charts_legend_spo2_average);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public Spo2ChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<? extends Spo2Sample> samples = getSamples(db, device);
        LOG.info("Got {} SpO2 samples", Integer.valueOf(samples.size()));
        return new Spo2ChartsDataBuilder(samples).build();
    }

    protected LineDataSet createDataSet(List<Entry> values) {
        LineDataSet lineDataSet = new LineDataSet(values, "SpO2");
        lineDataSet.setColor(this.CHART_LINE_COLOR);
        lineDataSet.setDrawCircles(false);
        lineDataSet.setLineWidth(2.2f);
        lineDataSet.setFillAlpha(255);
        lineDataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        lineDataSet.setValueFormatter(new ValueFormatter() { // from class: id.icapps.savera.activities.charts.Spo2ChartFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Integer.valueOf((int) value));
            }
        });
        return lineDataSet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(Spo2ChartsData spo2Data) {
        DefaultChartsData<LineData> chartsData = spo2Data.getChartsData();
        this.mSpo2Chart.setData(null);
        this.mSpo2Chart.getXAxis().setValueFormatter(chartsData.getXValueFormatter());
        this.mSpo2Chart.setData(chartsData.getData());
        this.mSpo2Chart.getAxisLeft().removeAllLimitLines();
        LOG.debug("SpO2 average: {}", Integer.valueOf(spo2Data.getAverage()));
        if (spo2Data.getAverage() > 0 && this.SHOW_CHARTS_AVERAGE) {
            LimitLine averageLine = new LimitLine(spo2Data.getAverage());
            averageLine.setLineColor(SupportMenu.CATEGORY_MASK);
            averageLine.setLineWidth(1.5f);
            averageLine.enableDashedLine(15.0f, 10.0f, 0.0f);
            this.mSpo2Chart.getAxisLeft().addLimitLine(averageLine);
        }
        this.mSpo2Chart.getAxisRight().setEnabled(false);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return requireContext().getString(C1661R.string.pref_header_spo2);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public boolean isSingleDay() {
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_charts, container, false);
        this.mSpo2Chart = (LineChart) rootView.findViewById(C1661R.id.activitysleepchart);
        setupLineChart();
        refresh();
        return rootView;
    }

    private void setupLineChart() {
        this.mSpo2Chart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mSpo2Chart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.mSpo2Chart);
        XAxis x = this.mSpo2Chart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis yAxisLeft = this.mSpo2Chart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMaximum(100.0f);
        yAxisLeft.setAxisMinimum(75.0f);
        yAxisLeft.setDrawTopYLabelEntry(false);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        yAxisLeft.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(2);
        LegendEntry entry = new LegendEntry();
        entry.label = requireContext().getString(C1661R.string.pref_header_spo2);
        entry.formColor = this.CHART_LINE_COLOR;
        legendEntries.add(entry);
        if (this.SHOW_CHARTS_AVERAGE) {
            LegendEntry averageEntry = new LegendEntry();
            averageEntry.label = this.SPO2_AVERAGE_LABEL;
            averageEntry.formColor = SupportMenu.CATEGORY_MASK;
            legendEntries.add(averageEntry);
        }
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mSpo2Chart.animateX(250, Easing.EaseInOutQuart);
    }

    private List<? extends Spo2Sample> getSamples(DBHandler db, GBDevice device) {
        int tsStart = getTSStart();
        int tsEnd = getTSEnd();
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends Spo2Sample> sampleProvider = coordinator.getSpo2SampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsStart * 1000, tsEnd * 1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public class Spo2ChartsDataBuilder {
        long averageNumSamples;
        long averageSum;
        private final List<? extends Spo2Sample> samples;
        private final TimestampTranslation tsTranslation = new TimestampTranslation();
        private final List<Entry> lineEntries = new ArrayList();

        public Spo2ChartsDataBuilder(List<? extends Spo2Sample> samples) {
            this.samples = samples;
        }

        private void reset() {
            this.tsTranslation.reset();
            this.lineEntries.clear();
            this.averageSum = 0L;
            this.averageNumSamples = 0L;
        }

        private void processSamples() {
            reset();
            for (Spo2Sample sample : this.samples) {
                processSample(sample);
            }
        }

        private void processSample(Spo2Sample sample) {
            int ts = this.tsTranslation.shorten((int) (sample.getTimestamp() / 1000));
            this.lineEntries.add(new Entry(ts, sample.getSpo2()));
            this.averageSum += sample.getSpo2();
            this.averageNumSamples++;
        }

        public Spo2ChartsData build() {
            processSamples();
            List<ILineDataSet> lineDataSets = new ArrayList<>();
            lineDataSets.add(Spo2ChartFragment.this.createDataSet(this.lineEntries));
            LineData lineData = new LineData(lineDataSets);
            ValueFormatter xValueFormatter = new SampleXLabelFormatter(this.tsTranslation, "HH:mm");
            DefaultChartsData<LineData> chartsData = new DefaultChartsData<>(lineData, xValueFormatter);
            return new Spo2ChartsData(chartsData, Math.round(((float) this.averageSum) / ((float) this.averageNumSamples)));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class Spo2ChartsData extends ChartsData {
        private final int average;
        private final DefaultChartsData<LineData> chartsData;

        public Spo2ChartsData(DefaultChartsData<LineData> chartsData, int average) {
            this.chartsData = chartsData;
            this.average = average;
        }

        public DefaultChartsData<LineData> getChartsData() {
            return this.chartsData;
        }

        public int getAverage() {
            return this.average;
        }
    }
}
