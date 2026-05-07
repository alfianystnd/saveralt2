package id.icapps.savera.activities.charts;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.activities.charts.SleepAnalysis;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class DaySleepChartFragment extends AbstractActivityChartFragment<MyChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySleepChartFragment.class);
    private TextView awakeSleepTimeText;
    private LinearLayout awakeSleepTimeTextWrapper;
    private TextView deepSleepTimeText;
    private LinearLayout dummyTile;
    private TextView highestHrText;
    private TextView lightSleepTimeText;
    private TextView lowestHrText;
    private LineChart mActivityChart;
    private PieChart mSleepAmountChart;
    private TextView mSleepchartInfo;
    private TextView movementIntensityText;
    private LinearLayout movementIntensityTextWrapper;
    private TextView remSleepTimeText;
    private LinearLayout remSleepTimeTextWrapper;
    private TextView sleepDateText;
    private int heartRateMin = 0;
    private int heartRateMax = 0;
    private float intensityTotal = 0.0f;
    private int mSmartAlarmFrom = -1;
    private int mSmartAlarmTo = -1;
    private int mTimestampFrom = -1;
    private int mSmartAlarmGoneOff = -1;
    Prefs prefs = GBApplication.getPrefs();
    private boolean CHARTS_SLEEP_RANGE_24H = this.prefs.getBoolean("chart_sleep_range_24h", false);
    private boolean SHOW_CHARTS_AVERAGE = this.prefs.getBoolean("charts_show_average", true);
    private int sleepLinesLimit = this.prefs.getInt("chart_sleep_lines_limit", 6);

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    protected boolean isSingleDay() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public MyChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<? extends ActivitySample> samples;
        if (this.CHARTS_SLEEP_RANGE_24H) {
            samples = getSamples(db, device);
        } else {
            samples = getSamplesofSleep(db, device);
        }
        MySleepChartsData mySleepChartsData = refreshSleepAmounts(device, samples);
        if (!this.CHARTS_SLEEP_RANGE_24H && mySleepChartsData.sleepSessions.size() > 0) {
            long tstart = ((SleepAnalysis.SleepSession) mySleepChartsData.sleepSessions.get(0)).getSleepStart().getTime() / 1000;
            long tend = ((SleepAnalysis.SleepSession) mySleepChartsData.sleepSessions.get(mySleepChartsData.sleepSessions.size() - 1)).getSleepEnd().getTime() / 1000;
            Iterator<? extends ActivitySample> it = samples.iterator();
            while (it.hasNext()) {
                ActivitySample sample = it.next();
                if (sample.getTimestamp() < tstart || sample.getTimestamp() > tend) {
                    it.remove();
                }
            }
        }
        DefaultChartsData<LineData> chartsData = refresh(device, samples);
        Triple<Float, Integer, Integer> hrData = calculateHrData(samples);
        Triple<Float, Float, Float> intensityData = calculateIntensityData(samples);
        return new MyChartsData(mySleepChartsData, chartsData, hrData.getLeft().floatValue(), hrData.getMiddle().intValue(), hrData.getRight().intValue(), intensityData.getLeft().floatValue(), intensityData.getMiddle().floatValue(), intensityData.getRight().floatValue());
    }

    private MySleepChartsData refreshSleepAmounts(GBDevice mGBDevice, List<? extends ActivitySample> samples) {
        List<SleepAnalysis.SleepSession> sleepSessions;
        long lightSleepDuration;
        List<Integer> colors;
        SleepAnalysis sleepAnalysis = new SleepAnalysis();
        List<SleepAnalysis.SleepSession> sleepSessions2 = sleepAnalysis.calculateSleepSessions(samples);
        PieData data = new PieData();
        long lightSleepDuration2 = calculateLightSleepDuration(sleepSessions2);
        long deepSleepDuration = calculateDeepSleepDuration(sleepSessions2);
        long remSleepDuration = calculateRemSleepDuration(sleepSessions2);
        long awakeSleepDuration = calculateAwakeSleepDuration(sleepSessions2);
        long totalSeconds = lightSleepDuration2 + deepSleepDuration + remSleepDuration;
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors2 = new ArrayList<>();
        if (!sleepSessions2.isEmpty()) {
            sleepSessions = sleepSessions2;
            lightSleepDuration = lightSleepDuration2;
            entries.add(new PieEntry((float) lightSleepDuration2, getActivity().getString(C1661R.string.abstract_chart_fragment_kind_light_sleep)));
            entries.add(new PieEntry((float) deepSleepDuration, getActivity().getString(C1661R.string.abstract_chart_fragment_kind_deep_sleep)));
            colors = colors2;
            colors.add(getColorFor(ActivityKind.LIGHT_SLEEP));
            colors.add(getColorFor(ActivityKind.DEEP_SLEEP));
            if (supportsRemSleep(mGBDevice)) {
                entries.add(new PieEntry((float) remSleepDuration, getActivity().getString(C1661R.string.abstract_chart_fragment_kind_rem_sleep)));
                colors.add(getColorFor(ActivityKind.REM_SLEEP));
            }
            if (supportsAwakeSleep(mGBDevice)) {
                entries.add(new PieEntry((float) awakeSleepDuration, getActivity().getString(C1661R.string.abstract_chart_fragment_kind_awake_sleep)));
                colors.add(getColorFor(ActivityKind.AWAKE_SLEEP));
            }
        } else {
            sleepSessions = sleepSessions2;
            lightSleepDuration = lightSleepDuration2;
            colors = colors2;
            entries.add(new PieEntry(1.0f));
            colors.add(Integer.valueOf(getResources().getColor(C1661R.color.gauge_line_color)));
        }
        PieDataSet set = new PieDataSet(entries, "");
        set.setSliceSpace(2.0f);
        set.setColors(colors);
        set.setValueTextColor(this.DESCRIPTION_COLOR);
        set.setValueTextSize(13.0f);
        set.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        set.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        data.setDataSet(set);
        String totalSleep = DateTimeUtils.formatDurationHoursMinutes(totalSeconds, TimeUnit.SECONDS);
        String totalAwake = DateTimeUtils.formatDurationHoursMinutes(awakeSleepDuration, TimeUnit.SECONDS);
        String totalRem = DateTimeUtils.formatDurationHoursMinutes(remSleepDuration, TimeUnit.SECONDS);
        String totalDeep = DateTimeUtils.formatDurationHoursMinutes(deepSleepDuration, TimeUnit.SECONDS);
        String totalLight = DateTimeUtils.formatDurationHoursMinutes(lightSleepDuration, TimeUnit.SECONDS);
        return new MySleepChartsData(data, sleepSessions, totalSleep, totalAwake, totalRem, totalDeep, totalLight);
    }

    private long calculateLightSleepDuration(List<SleepAnalysis.SleepSession> sleepSessions) {
        long result = 0;
        for (SleepAnalysis.SleepSession sleepSession : sleepSessions) {
            result += sleepSession.getLightSleepDuration();
        }
        return result;
    }

    private long calculateDeepSleepDuration(List<SleepAnalysis.SleepSession> sleepSessions) {
        long result = 0;
        for (SleepAnalysis.SleepSession sleepSession : sleepSessions) {
            result += sleepSession.getDeepSleepDuration();
        }
        return result;
    }

    private long calculateRemSleepDuration(List<SleepAnalysis.SleepSession> sleepSessions) {
        long result = 0;
        for (SleepAnalysis.SleepSession sleepSession : sleepSessions) {
            result += sleepSession.getRemSleepDuration();
        }
        return result;
    }

    private long calculateAwakeSleepDuration(List<SleepAnalysis.SleepSession> sleepSessions) {
        long result = 0;
        for (SleepAnalysis.SleepSession sleepSession : sleepSessions) {
            result += sleepSession.getAwakeSleepDuration();
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(MyChartsData mcd) {
        MySleepChartsData pieData = mcd.getPieData();
        Date date = new Date(getTSEnd() * 1000);
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(date);
        this.sleepDateText.setText(formattedDate);
        pieData.pieData.setDrawValues(false);
        this.mSleepAmountChart.setTouchEnabled(false);
        this.mSleepAmountChart.setCenterTextColor(GBApplication.getTextColor(getContext()));
        this.mSleepAmountChart.setCenterText(pieData.getTotalSleep());
        if (!pieData.sleepSessions.isEmpty()) {
            this.awakeSleepTimeText.setText(pieData.getTotalAwake());
            this.remSleepTimeText.setText(pieData.getTotalRem());
            this.deepSleepTimeText.setText(pieData.getTotalDeep());
            this.lightSleepTimeText.setText(pieData.getTotalLight());
        } else {
            this.awakeSleepTimeText.setText("-");
            this.remSleepTimeText.setText("-");
            this.deepSleepTimeText.setText("-");
            this.lightSleepTimeText.setText("-");
        }
        if (!supportsRemSleep(getChartsHost().getDevice())) {
            this.remSleepTimeTextWrapper.setVisibility(8);
        }
        if (!supportsAwakeSleep(getChartsHost().getDevice())) {
            this.awakeSleepTimeTextWrapper.setVisibility(8);
        }
        this.mSleepAmountChart.setCenterTextSize(18.0f);
        this.mSleepAmountChart.setHoleColor(getContext().getResources().getColor(C1661R.color.transparent));
        this.mSleepAmountChart.setData(pieData.getPieData());
        this.mSleepchartInfo.setText(buildYouSleptText(pieData));
        this.mSleepchartInfo.setMovementMethod(new ScrollingMovementMethod());
        this.mActivityChart.setData(null);
        this.mActivityChart.getXAxis().setValueFormatter(mcd.getChartsData().getXValueFormatter());
        this.mActivityChart.getAxisLeft().setDrawLabels(false);
        this.mActivityChart.setData(mcd.getChartsData().getData());
        this.heartRateMin = mcd.getHeartRateAxisMin();
        this.heartRateMax = mcd.getHeartRateAxisMax();
        this.intensityTotal = mcd.getIntensityTotal();
        this.lowestHrText.setText(String.valueOf(this.heartRateMin != 0 ? Integer.valueOf(this.heartRateMin) : "-"));
        this.highestHrText.setText(String.valueOf(this.heartRateMax != 0 ? Integer.valueOf(this.heartRateMax) : "-"));
        this.movementIntensityText.setText(this.intensityTotal > 0.0f ? new DecimalFormat("###.#").format(this.intensityTotal) : "-");
        this.movementIntensityTextWrapper.setVisibility(this.intensityTotal > 0.0f ? 0 : 8);
        this.dummyTile.setVisibility(this.intensityTotal > 0.0f ? 0 : 8);
        this.mSleepAmountChart.setHoleRadius(85.0f);
        this.mSleepAmountChart.setDrawEntryLabels(false);
        this.mSleepAmountChart.getLegend().setEnabled(false);
        if (!this.CHARTS_SLEEP_RANGE_24H && supportsHeartrate(getChartsHost().getDevice()) && this.SHOW_CHARTS_AVERAGE) {
            if (mcd.getHeartRateAxisMax() != 0 || mcd.getHeartRateAxisMin() != 0) {
                this.mActivityChart.getAxisRight().setAxisMaximum(mcd.getHeartRateAxisMax() + (mcd.getHeartRateAxisMin() / 2.0f));
                this.mActivityChart.getAxisRight().setAxisMinimum(mcd.getHeartRateAxisMin() / 2.0f);
            }
            LimitLine hrAverage_line = new LimitLine(mcd.getHeartRateAverage());
            hrAverage_line.setLineColor(SupportMenu.CATEGORY_MASK);
            hrAverage_line.setLineWidth(1.5f);
            hrAverage_line.enableDashedLine(15.0f, 10.0f, 0.0f);
            this.mActivityChart.getAxisRight().removeAllLimitLines();
            this.mActivityChart.getAxisRight().addLimitLine(hrAverage_line);
        }
    }

    private Triple<Float, Integer, Integer> calculateHrData(List<? extends ActivitySample> samples) {
        int length = samples.toArray().length;
        Float valueOf = Float.valueOf(0.0f);
        if (length < 1) {
            return Triple.m949of(valueOf, 0, 0);
        }
        List<Integer> heartRateValues = new ArrayList<>();
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        for (ActivitySample sample : samples) {
            if (sample.getKind() == ActivityKind.LIGHT_SLEEP || sample.getKind() == ActivityKind.DEEP_SLEEP) {
                int heartRate = sample.getHeartRate();
                if (heartRateUtilsInstance.isValidHeartRateValue(heartRate)) {
                    heartRateValues.add(Integer.valueOf(heartRate));
                }
            }
        }
        if (heartRateValues.toArray().length < 1) {
            return Triple.m949of(valueOf, 0, 0);
        }
        int min = ((Integer) Collections.min(heartRateValues)).intValue();
        int max = ((Integer) Collections.max(heartRateValues)).intValue();
        int count = heartRateValues.toArray().length;
        float sum = calculateSumOfInts(heartRateValues);
        float average = sum / count;
        return Triple.m949of(Float.valueOf(average), Integer.valueOf(min), Integer.valueOf(max));
    }

    private float calculateIntensitySum(List<Float> samples) {
        float result = 0.0f;
        for (Float sample : samples) {
            result += sample.floatValue();
        }
        return result;
    }

    private float calculateSumOfInts(List<Integer> samples) {
        float result = 0.0f;
        for (Integer sample : samples) {
            result += sample.intValue();
        }
        return result;
    }

    private Triple<Float, Float, Float> calculateIntensityData(List<? extends ActivitySample> samples) {
        int length = samples.toArray().length;
        Float valueOf = Float.valueOf(0.0f);
        if (length < 1) {
            return Triple.m949of(valueOf, valueOf, valueOf);
        }
        List<Float> allIntensities = new ArrayList<>();
        for (ActivitySample s : samples) {
            if (s.getKind() == ActivityKind.LIGHT_SLEEP || s.getKind() == ActivityKind.DEEP_SLEEP) {
                float intensity = s.getIntensity();
                allIntensities.add(Float.valueOf(intensity));
            }
        }
        if (allIntensities.toArray().length < 1) {
            return Triple.m949of(valueOf, valueOf, valueOf);
        }
        Float min = (Float) Collections.min(allIntensities);
        Float max = (Float) Collections.max(allIntensities);
        Float sum = Float.valueOf(calculateIntensitySum(allIntensities));
        return Triple.m949of(sum, min, max);
    }

    private String buildYouSleptText(MySleepChartsData pieData) {
        StringBuilder result = new StringBuilder();
        if (!pieData.getSleepSessions().isEmpty()) {
            for (SleepAnalysis.SleepSession sleepSession : pieData.getSleepSessions()) {
                if (result.length() > 0) {
                    result.append("  |  ");
                }
                String from = DateTimeUtils.timeToString(sleepSession.getSleepStart());
                String to = DateTimeUtils.timeToString(sleepSession.getSleepEnd());
                result.append(String.format("%s - %s", from, to));
            }
        }
        return result.toString();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.sleepchart_your_sleep);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_sleepchart, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.DaySleepChartFragment$$ExternalSyntheticLambda0
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    DaySleepChartFragment.this.m511xfd9457c4(view, i, i2, i3, i4);
                }
            });
        }
        this.mActivityChart = (LineChart) rootView.findViewById(C1661R.id.sleepchart);
        this.mSleepAmountChart = (PieChart) rootView.findViewById(C1661R.id.sleepchart_pie_light_deep);
        this.mSleepchartInfo = (TextView) rootView.findViewById(C1661R.id.sleepchart_info);
        this.remSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_rem_time);
        this.remSleepTimeTextWrapper = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_rem_time_wrapper);
        this.awakeSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_awake_time);
        this.awakeSleepTimeTextWrapper = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_awake_time_wrapper);
        this.deepSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_deep_time);
        this.lightSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_light_time);
        this.lowestHrText = (TextView) rootView.findViewById(C1661R.id.sleep_hr_lowest);
        this.highestHrText = (TextView) rootView.findViewById(C1661R.id.sleep_hr_highest);
        this.movementIntensityText = (TextView) rootView.findViewById(C1661R.id.sleep_movement_intensity);
        this.movementIntensityTextWrapper = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_movement_intensity_wrapper);
        this.dummyTile = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_dummy_tile);
        this.sleepDateText = (TextView) rootView.findViewById(C1661R.id.sleep_date);
        this.mSleepchartInfo.setMaxLines(this.sleepLinesLimit);
        setupActivityChart();
        setupSleepAmountChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-DaySleepChartFragment */
    public /* synthetic */ void m511xfd9457c4(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action.equals(ChartsHost.REFRESH)) {
            this.mSmartAlarmFrom = intent.getIntExtra("smartalarm_from", -1);
            this.mSmartAlarmTo = intent.getIntExtra("smartalarm_to", -1);
            this.mTimestampFrom = intent.getIntExtra("recording_base_timestamp", -1);
            this.mSmartAlarmGoneOff = intent.getIntExtra("alarm_gone_off", -1);
            refresh();
            return;
        }
        super.onReceive(context, intent);
    }

    private void setupSleepAmountChart() {
        this.mSleepAmountChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mSleepAmountChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mSleepAmountChart.setEntryLabelColor(this.DESCRIPTION_COLOR);
        this.mSleepAmountChart.getDescription().setText("");
        this.mSleepAmountChart.setNoDataText("");
        this.mSleepAmountChart.getLegend().setEnabled(false);
    }

    private void setupActivityChart() {
        this.mActivityChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mActivityChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.mActivityChart);
        XAxis x = this.mActivityChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis y = this.mActivityChart.getAxisLeft();
        y.setDrawGridLines(false);
        y.setAxisMaximum(1.0f);
        y.setAxisMinimum(0.0f);
        y.setDrawTopYLabelEntry(false);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setEnabled(true);
        YAxis yAxisRight = this.mActivityChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setEnabled(supportsHeartrate(getChartsHost().getDevice()));
        yAxisRight.setDrawLabels(true);
        yAxisRight.setDrawTopYLabelEntry(true);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
        yAxisRight.setAxisMaximum(HeartRateUtils.getInstance().getMaxHeartRate());
        yAxisRight.setAxisMinimum(HeartRateUtils.getInstance().getMinHeartRate());
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(4);
        LegendEntry lightSleepEntry = new LegendEntry();
        lightSleepEntry.label = getActivity().getString(C1661R.string.sleep_colored_stats_light);
        lightSleepEntry.formColor = this.akLightSleep.color.intValue();
        legendEntries.add(lightSleepEntry);
        LegendEntry deepSleepEntry = new LegendEntry();
        deepSleepEntry.label = getActivity().getString(C1661R.string.sleep_colored_stats_deep);
        deepSleepEntry.formColor = this.akDeepSleep.color.intValue();
        legendEntries.add(deepSleepEntry);
        if (supportsRemSleep(getChartsHost().getDevice())) {
            LegendEntry remSleepEntry = new LegendEntry();
            remSleepEntry.label = getActivity().getString(C1661R.string.sleep_colored_stats_rem);
            remSleepEntry.formColor = this.akRemSleep.color.intValue();
            legendEntries.add(remSleepEntry);
        }
        if (supportsAwakeSleep(getChartsHost().getDevice())) {
            LegendEntry awakeSleepEntry = new LegendEntry();
            awakeSleepEntry.label = getActivity().getString(C1661R.string.abstract_chart_fragment_kind_awake_sleep);
            awakeSleepEntry.formColor = this.akAwakeSleep.color.intValue();
            legendEntries.add(awakeSleepEntry);
        }
        if (supportsHeartrate(getChartsHost().getDevice())) {
            LegendEntry hrEntry = new LegendEntry();
            hrEntry.label = this.HEARTRATE_LABEL;
            hrEntry.formColor = this.HEARTRATE_COLOR;
            legendEntries.add(hrEntry);
            if (!this.CHARTS_SLEEP_RANGE_24H && this.SHOW_CHARTS_AVERAGE) {
                LegendEntry hrAverageEntry = new LegendEntry();
                hrAverageEntry.label = this.HEARTRATE_AVERAGE_LABEL;
                hrAverageEntry.formColor = SupportMenu.CATEGORY_MASK;
                legendEntries.add(hrAverageEntry);
            }
        }
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        return super.getAllSamples(db, device, tsFrom, tsTo);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mActivityChart.animateX(250, Easing.EaseInOutQuart);
        this.mSleepAmountChart.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class MySleepChartsData extends ChartsData {
        private final PieData pieData;
        private final List<SleepAnalysis.SleepSession> sleepSessions;
        private String totalAwake;
        private String totalDeep;
        private String totalLight;
        private String totalRem;
        private String totalSleep;

        public MySleepChartsData(PieData pieData, List<SleepAnalysis.SleepSession> sleepSessions, String totalSleep, String totalAwake, String totalRem, String totalDeep, String totalLight) {
            this.pieData = pieData;
            this.sleepSessions = sleepSessions;
            this.totalAwake = totalAwake;
            this.totalSleep = totalSleep;
            this.totalRem = totalRem;
            this.totalDeep = totalDeep;
            this.totalLight = totalLight;
        }

        public PieData getPieData() {
            return this.pieData;
        }

        public CharSequence getTotalSleep() {
            return this.totalSleep;
        }

        public CharSequence getTotalAwake() {
            return this.totalAwake;
        }

        public CharSequence getTotalRem() {
            return this.totalRem;
        }

        public CharSequence getTotalDeep() {
            return this.totalDeep;
        }

        public CharSequence getTotalLight() {
            return this.totalLight;
        }

        public List<SleepAnalysis.SleepSession> getSleepSessions() {
            return this.sleepSessions;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class MyChartsData extends ChartsData {
        private final DefaultChartsData<LineData> chartsData;
        private final float heartRateAverage;
        private int heartRateAxisMax;
        private int heartRateAxisMin;
        private float intensityAxisMax;
        private float intensityAxisMin;
        private float intensityTotal;
        private final MySleepChartsData pieData;

        public MyChartsData(MySleepChartsData pieData, DefaultChartsData<LineData> chartsData, float heartRateAverage, int heartRateAxisMin, int heartRateAxisMax, float intensityTotal, float intensityAxisMin, float intensityAxisMax) {
            this.pieData = pieData;
            this.chartsData = chartsData;
            this.heartRateAverage = heartRateAverage;
            this.heartRateAxisMax = heartRateAxisMax;
            this.heartRateAxisMin = heartRateAxisMin;
            this.intensityTotal = intensityTotal;
            this.intensityAxisMin = intensityAxisMin;
            this.intensityAxisMax = intensityAxisMax;
        }

        public MySleepChartsData getPieData() {
            return this.pieData;
        }

        public DefaultChartsData<LineData> getChartsData() {
            return this.chartsData;
        }

        public float getHeartRateAverage() {
            return this.heartRateAverage;
        }

        public int getHeartRateAxisMax() {
            return this.heartRateAxisMax;
        }

        public int getHeartRateAxisMin() {
            return this.heartRateAxisMin;
        }

        public float getIntensityAxisMax() {
            return this.intensityAxisMax;
        }

        public float getIntensityAxisMin() {
            return this.intensityAxisMin;
        }

        public float getIntensityTotal() {
            return this.intensityTotal;
        }
    }
}
