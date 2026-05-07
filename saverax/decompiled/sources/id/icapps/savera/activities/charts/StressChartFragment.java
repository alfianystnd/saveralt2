package id.icapps.savera.activities.charts;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class StressChartFragment extends AbstractChartFragment<StressChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySleepChartFragment.class);
    private int BACKGROUND_COLOR;
    private final boolean CHARTS_SLEEP_RANGE_24H;
    private int CHART_TEXT_COLOR;
    private int DESCRIPTION_COLOR;
    private int LEGEND_TEXT_COLOR;
    private final boolean SHOW_CHARTS_AVERAGE;
    private String STRESS_AVERAGE_LABEL;
    private LineChart mStressChart;
    private PieChart mStressLevelsPieChart;
    private final Prefs prefs;
    private TextView stressChartHighTime;
    private TextView stressChartMildTime;
    private TextView stressChartModerateTime;
    private TextView stressChartRelaxedTime;
    private TextView stressDate;

    public StressChartFragment() {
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
        this.STRESS_AVERAGE_LABEL = requireContext().getString(C1661R.string.charts_legend_stress_average);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public StressChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        int tsEnd = getTSEnd();
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(tsEnd * 1000);
        day.set(11, 0);
        day.set(12, 0);
        day.set(13, 0);
        int tsStart = (int) (day.getTimeInMillis() / 1000);
        int tsEnd2 = (86400 + tsStart) - 1;
        List<? extends StressSample> samples = getSamples(db, device, tsStart, tsEnd2);
        LOG.info("Got {} stress samples", Integer.valueOf(samples.size()));
        ensureStartAndEndSamples(samples, tsStart, tsEnd2);
        return new StressChartsDataBuilder(samples, device.getDeviceCoordinator().getStressRanges()).build();
    }

    protected LineDataSet createDataSet(StressType stressType, List<Entry> values) {
        LineDataSet lineDataSet = new LineDataSet(values, stressType.getLabel(requireContext()));
        lineDataSet.setColor(stressType.getColor(requireContext()));
        lineDataSet.setDrawFilled(true);
        lineDataSet.setDrawCircles(false);
        lineDataSet.setFillColor(stressType.getColor(requireContext()));
        lineDataSet.setFillAlpha(255);
        lineDataSet.setDrawValues(false);
        lineDataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        return lineDataSet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(StressChartsData stressData) {
        PieData pieData = stressData.getPieData();
        Date date = new Date(getTSEnd() * 1000);
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(date);
        this.stressDate.setText(formattedDate);
        Map<StressType, Integer> stressZoneTimes = stressData.getStressZoneTimes();
        Integer relaxedTime = stressZoneTimes.get(StressType.RELAXED);
        if (relaxedTime.intValue() > 0) {
            this.stressChartRelaxedTime.setText(DateTimeUtils.formatDurationHoursMinutes(relaxedTime.intValue(), TimeUnit.SECONDS));
        } else {
            this.stressChartRelaxedTime.setText(C1661R.string.stats_empty_value);
        }
        Integer mildTime = stressZoneTimes.get(StressType.MILD);
        if (mildTime.intValue() > 0) {
            this.stressChartMildTime.setText(DateTimeUtils.formatDurationHoursMinutes(mildTime.intValue(), TimeUnit.SECONDS));
        } else {
            this.stressChartMildTime.setText(C1661R.string.stats_empty_value);
        }
        Integer moderateTime = stressZoneTimes.get(StressType.MODERATE);
        if (moderateTime.intValue() > 0) {
            this.stressChartModerateTime.setText(DateTimeUtils.formatDurationHoursMinutes(moderateTime.intValue(), TimeUnit.SECONDS));
        } else {
            this.stressChartModerateTime.setText(C1661R.string.stats_empty_value);
        }
        Integer highTime = stressZoneTimes.get(StressType.HIGH);
        if (highTime.intValue() > 0) {
            this.stressChartHighTime.setText(DateTimeUtils.formatDurationHoursMinutes(highTime.intValue(), TimeUnit.SECONDS));
        } else {
            this.stressChartHighTime.setText(C1661R.string.stats_empty_value);
        }
        if (stressData.getAverage() > 0) {
            int noc = String.valueOf(stressData.getAverage()).length();
            SpannableString pieChartCenterText = new SpannableString(stressData.getAverage() + StringUtils.f882LF + requireContext().getString(C1661R.string.stress_average));
            pieChartCenterText.setSpan(new RelativeSizeSpan(1.75f), 0, noc, 33);
            pieChartCenterText.setSpan(new RelativeSizeSpan(0.72f), noc, pieChartCenterText.length(), 33);
            this.mStressLevelsPieChart.setCenterText(pieChartCenterText);
        } else {
            SpannableString pieChartCenterText2 = new SpannableString("-\n" + requireContext().getString(C1661R.string.stress_average));
            pieChartCenterText2.setSpan(new RelativeSizeSpan(1.25f), 0, 1, 33);
            pieChartCenterText2.setSpan(new RelativeSizeSpan(0.72f), 2, pieChartCenterText2.length(), 33);
            this.mStressLevelsPieChart.setCenterText(pieChartCenterText2);
        }
        this.mStressLevelsPieChart.setData(pieData);
        DefaultChartsData<LineData> chartsData = stressData.getChartsData();
        this.mStressChart.setData(null);
        this.mStressChart.getXAxis().setValueFormatter(chartsData.getXValueFormatter());
        this.mStressChart.setData(chartsData.getData());
        this.mStressChart.getAxisRight().removeAllLimitLines();
        if (stressData.getAverage() > 0) {
            LimitLine averageLine = new LimitLine(stressData.getAverage());
            averageLine.setLineColor(-7829368);
            averageLine.setLineWidth(1.5f);
            averageLine.enableDashedLine(15.0f, 10.0f, 0.0f);
            this.mStressChart.getAxisRight().addLimitLine(averageLine);
        }
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.menuitem_stress);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_stresschart, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.StressChartFragment$$ExternalSyntheticLambda0
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    StressChartFragment.this.m517x88d0538b(view, i, i2, i3, i4);
                }
            });
        }
        this.mStressChart = (LineChart) rootView.findViewById(C1661R.id.stress_line_chart);
        this.mStressLevelsPieChart = (PieChart) rootView.findViewById(C1661R.id.stress_pie_chart);
        this.stressChartRelaxedTime = (TextView) rootView.findViewById(C1661R.id.stress_chart_relaxed_time);
        this.stressChartMildTime = (TextView) rootView.findViewById(C1661R.id.stress_chart_mild_time);
        this.stressChartModerateTime = (TextView) rootView.findViewById(C1661R.id.stress_chart_moderate_time);
        this.stressChartHighTime = (TextView) rootView.findViewById(C1661R.id.stress_chart_high_time);
        this.stressDate = (TextView) rootView.findViewById(C1661R.id.stress_date);
        setupLineChart();
        setupPieChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-StressChartFragment */
    public /* synthetic */ void m517x88d0538b(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    private void setupPieChart() {
        this.mStressLevelsPieChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mStressLevelsPieChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mStressLevelsPieChart.setEntryLabelColor(this.DESCRIPTION_COLOR);
        this.mStressLevelsPieChart.getDescription().setText("");
        this.mStressLevelsPieChart.setNoDataText("");
        this.mStressLevelsPieChart.setTouchEnabled(false);
        this.mStressLevelsPieChart.setCenterTextColor(GBApplication.getTextColor(getContext()));
        this.mStressLevelsPieChart.setCenterTextSize(18.0f);
        this.mStressLevelsPieChart.setHoleColor(getContext().getResources().getColor(C1661R.color.transparent));
        this.mStressLevelsPieChart.setHoleRadius(85.0f);
        this.mStressLevelsPieChart.setDrawEntryLabels(false);
        this.mStressLevelsPieChart.getLegend().setEnabled(false);
    }

    private void setupLineChart() {
        this.mStressChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mStressChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.mStressChart);
        XAxis x = this.mStressChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        x.setAxisMinimum(0.0f);
        x.setAxisMaximum(86400.0f);
        YAxis yAxisLeft = this.mStressChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMaximum(100.0f);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setDrawTopYLabelEntry(false);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        yAxisLeft.setEnabled(true);
        YAxis yAxisRight = this.mStressChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawTopYLabelEntry(true);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
        yAxisRight.setAxisMaximum(100.0f);
        yAxisRight.setAxisMinimum(0.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(StressType.values().length + 1);
        for (StressType stressType : StressType.values()) {
            LegendEntry entry = new LegendEntry();
            entry.label = stressType.getLabel(requireContext());
            entry.formColor = stressType.getColor(requireContext());
            legendEntries.add(entry);
        }
        if (!this.CHARTS_SLEEP_RANGE_24H && this.SHOW_CHARTS_AVERAGE) {
            LegendEntry averageEntry = new LegendEntry();
            averageEntry.label = this.STRESS_AVERAGE_LABEL;
            averageEntry.formColor = -7829368;
            legendEntries.add(averageEntry);
        }
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mStressChart.animateX(250, Easing.EaseInOutQuart);
        this.mStressLevelsPieChart.invalidate();
    }

    private List<? extends StressSample> getSamples(DBHandler db, GBDevice device, int tsStart, int tsEnd) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends StressSample> sampleProvider = coordinator.getStressSampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsStart * 1000, tsEnd * 1000);
    }

    protected void ensureStartAndEndSamples(List<StressSample> samples, int tsStart, int tsEnd) {
        if (samples == null || samples.isEmpty()) {
            return;
        }
        long tsEndMillis = tsEnd * 1000;
        long tsStartMillis = tsStart * 1000;
        StressSample lastSample = samples.get(samples.size() - 1);
        if (lastSample.getTimestamp() < tsEndMillis) {
            samples.add(new EmptyStressSample(tsEndMillis));
        }
        StressSample firstSample = samples.get(0);
        if (firstSample.getTimestamp() > tsStartMillis) {
            samples.add(0, new EmptyStressSample(tsStartMillis));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static final class EmptyStressSample implements StressSample {

        /* renamed from: ts */
        private final long f391ts;

        public EmptyStressSample(long ts) {
            this.f391ts = ts;
        }

        @Override // id.icapps.savera.model.StressSample
        public StressSample.Type getType() {
            return StressSample.Type.AUTOMATIC;
        }

        @Override // id.icapps.savera.model.StressSample
        public int getStress() {
            return -1;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.f391ts;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public class StressChartsDataBuilder {
        private static final int UNKNOWN_VAL = 2;
        long averageNumSamples;
        long averageSum;
        int currentTypeStartTs;
        StressType previousStressType;
        int previousTs;
        private final List<? extends StressSample> samples;
        private final int[] stressRanges;
        private final TimestampTranslation tsTranslation = new TimestampTranslation();
        private final Map<StressType, List<Entry>> lineEntriesPerLevel = new HashMap();
        private final Map<StressType, Integer> accumulator = new HashMap();

        public StressChartsDataBuilder(List<? extends StressSample> samples, int[] stressRanges) {
            this.samples = samples;
            this.stressRanges = stressRanges;
        }

        private void reset() {
            this.tsTranslation.reset();
            this.lineEntriesPerLevel.clear();
            this.accumulator.clear();
            for (StressType stressType : StressType.values()) {
                this.lineEntriesPerLevel.put(stressType, new ArrayList());
                this.accumulator.put(stressType, 0);
            }
            this.previousTs = 0;
            this.currentTypeStartTs = 0;
            this.previousStressType = StressType.UNKNOWN;
        }

        private void processSamples() {
            reset();
            for (StressSample sample : this.samples) {
                processSample(sample);
            }
            if (this.currentTypeStartTs != this.previousTs) {
                set(this.previousTs, this.previousStressType, this.samples.get(this.samples.size() - 1).getStress());
            }
        }

        private void processSample(StressSample sample) {
            StressType stressType = StressType.fromStress(sample.getStress(), this.stressRanges);
            int ts = this.tsTranslation.shorten((int) (sample.getTimestamp() / 1000));
            if (ts == 0) {
                this.previousTs = ts;
                this.currentTypeStartTs = ts;
                this.previousStressType = stressType;
                set(ts, stressType, sample.getStress());
                return;
            }
            if (ts - this.previousTs > 600) {
                int lastEndTs = Math.min(this.previousTs + 300, ts - 1);
                set(lastEndTs, StressType.UNKNOWN, 2);
                set(ts - 1, StressType.UNKNOWN, 2);
            }
            if (!stressType.equals(this.previousStressType)) {
                this.currentTypeStartTs = ts;
            }
            set(ts, stressType, sample.getStress());
            this.accumulator.put(stressType, Integer.valueOf(this.accumulator.get(stressType).intValue() + 60));
            if (stressType != StressType.UNKNOWN) {
                this.averageSum += sample.getStress();
                this.averageNumSamples++;
            }
            this.previousStressType = stressType;
            this.previousTs = ts;
        }

        private void set(int ts, StressType stressType, int stress) {
            for (Map.Entry<StressType, List<Entry>> stressTypeListEntry : this.lineEntriesPerLevel.entrySet()) {
                if (stressTypeListEntry.getKey() == stressType) {
                    stressTypeListEntry.getValue().add(new Entry(ts, stress));
                } else {
                    stressTypeListEntry.getValue().add(new Entry(ts, 0.0f));
                }
            }
        }

        public StressChartsData build() {
            processSamples();
            List<ILineDataSet> lineDataSets = new ArrayList<>();
            List<PieEntry> pieEntries = new ArrayList<>();
            List<Integer> pieColors = new ArrayList<>();
            Map<StressType, Integer> stressZoneTimes = new HashMap<>();
            for (StressType stressType : StressType.values()) {
                List<Entry> stressEntries = this.lineEntriesPerLevel.get(stressType);
                lineDataSets.add(StressChartFragment.this.createDataSet(stressType, stressEntries));
                Integer stressTime = this.accumulator.get(stressType);
                stressZoneTimes.put(stressType, stressTime);
                if (stressType != StressType.UNKNOWN && stressTime != null && stressTime.intValue() != 0) {
                    pieEntries.add(new PieEntry(stressTime.intValue(), stressType.getLabel(StressChartFragment.this.requireContext())));
                    pieColors.add(Integer.valueOf(stressType.getColor(StressChartFragment.this.requireContext())));
                }
            }
            if (pieEntries.isEmpty()) {
                pieEntries.add(new PieEntry(1.0f));
                pieColors.add(Integer.valueOf(StressChartFragment.this.getResources().getColor(C1661R.color.gauge_line_color)));
            }
            PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
            pieDataSet.setValueFormatter(new ValueFormatter() { // from class: id.icapps.savera.activities.charts.StressChartFragment.StressChartsDataBuilder.1
                @Override // com.github.mikephil.charting.formatter.ValueFormatter
                public String getFormattedValue(float value) {
                    return DateTimeUtils.formatDurationHoursMinutes(value, TimeUnit.SECONDS);
                }
            });
            pieDataSet.setColors(pieColors);
            pieDataSet.setValueTextColor(StressChartFragment.this.DESCRIPTION_COLOR);
            pieDataSet.setValueTextSize(13.0f);
            pieDataSet.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
            pieDataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
            pieDataSet.setDrawValues(false);
            pieDataSet.setSliceSpace(2.0f);
            PieData pieData = new PieData(pieDataSet);
            LineData lineData = new LineData(lineDataSets);
            ValueFormatter xValueFormatter = new SampleXLabelFormatter(this.tsTranslation, "HH:mm");
            DefaultChartsData<LineData> chartsData = new DefaultChartsData<>(lineData, xValueFormatter);
            return new StressChartsData(pieData, chartsData, Math.round(((float) this.averageSum) / ((float) this.averageNumSamples)), stressZoneTimes);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class StressChartsData extends ChartsData {
        private final int average;
        private final DefaultChartsData<LineData> chartsData;
        private final PieData pieData;
        private Map<StressType, Integer> stressZoneTimes;

        public StressChartsData(PieData pieData, DefaultChartsData<LineData> chartsData, int average, Map<StressType, Integer> stressZoneTimes) {
            this.pieData = pieData;
            this.chartsData = chartsData;
            this.average = average;
            this.stressZoneTimes = stressZoneTimes;
        }

        public Map<StressType, Integer> getStressZoneTimes() {
            return this.stressZoneTimes;
        }

        public PieData getPieData() {
            return this.pieData;
        }

        public DefaultChartsData<LineData> getChartsData() {
            return this.chartsData;
        }

        public int getAverage() {
            return this.average;
        }
    }

    /* loaded from: classes15.dex */
    public enum StressType {
        UNKNOWN(C1661R.string.unknown, C1661R.color.chart_stress_unknown),
        RELAXED(C1661R.string.stress_relaxed, C1661R.color.chart_stress_relaxed),
        MILD(C1661R.string.stress_mild, C1661R.color.chart_stress_mild),
        MODERATE(C1661R.string.stress_moderate, C1661R.color.chart_stress_moderate),
        HIGH(C1661R.string.stress_high, C1661R.color.chart_stress_high);

        private final int colorId;
        private final int labelId;

        StressType(int labelId, int colorId) {
            this.labelId = labelId;
            this.colorId = colorId;
        }

        public String getLabel(Context context) {
            return context.getString(this.labelId);
        }

        public int getColor(Context context) {
            return ContextCompat.getColor(context, this.colorId);
        }

        public static StressType fromStress(int stress, int[] stressRanges) {
            if (stress < stressRanges[0]) {
                return UNKNOWN;
            }
            if (stress < stressRanges[1]) {
                return RELAXED;
            }
            if (stress < stressRanges[2]) {
                return MILD;
            }
            if (stress < stressRanges[3]) {
                return MODERATE;
            }
            return HIGH;
        }
    }
}
