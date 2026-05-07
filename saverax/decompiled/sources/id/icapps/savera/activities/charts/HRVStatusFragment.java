package id.icapps.savera.activities.charts;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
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
import id.icapps.savera.activities.charts.HRVStatusFragment;
import id.icapps.savera.activities.dashboard.DashboardHrvWidget;
import id.icapps.savera.activities.dashboard.GaugeDrawer;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.HrvSummarySample;
import id.icapps.savera.model.HrvValueSample;
import id.icapps.savera.util.DateTimeUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.lang.Iterable;
import p010j$.util.Collection;
import p010j$.util.Comparator;
import p010j$.util.Optional;
import p010j$.util.function.Consumer$CC;

/* loaded from: classes15.dex */
public class HRVStatusFragment extends AbstractChartFragment<HRVStatusWeeklyData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) HRVStatusFragment.class);
    protected int CHART_TEXT_COLOR;
    protected int LEGEND_TEXT_COLOR;
    protected int TEXT_COLOR;
    protected final int TOTAL_DAYS;
    protected GaugeDrawer gaugeDrawer;
    private TextView mDateView;
    private TextView mHRVGaugeStatus;
    private TextView mHRVGaugeValue;
    private TextView mHRVStatusBaseline;
    private TextView mHRVStatusDayAvg;
    private ImageView mHRVStatusGauge;
    private TextView mHRVStatusLastNight;
    private TextView mHRVStatusLastNight5MinHighest;
    private TextView mHRVStatusSevenDaysAvg;
    private TextView mHRVStatusSevenDaysAvgStatus;
    private LineChart mWeeklyHRVStatusChart;

    public HRVStatusFragment() {
        super(new String[0]);
        this.TOTAL_DAYS = 7;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_hrv_status, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment$$ExternalSyntheticLambda3
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    HRVStatusFragment.this.m512x545064ff(view, i, i2, i3, i4);
                }
            });
        }
        this.mWeeklyHRVStatusChart = (LineChart) rootView.findViewById(C1661R.id.hrv_weekly_line_chart);
        this.mHRVStatusLastNight = (TextView) rootView.findViewById(C1661R.id.hrv_status_last_night);
        this.mHRVStatusSevenDaysAvg = (TextView) rootView.findViewById(C1661R.id.hrv_status_seven_days_avg);
        this.mHRVStatusSevenDaysAvgStatus = (TextView) rootView.findViewById(C1661R.id.hrv_status_seven_days_avg_rate);
        this.mHRVStatusLastNight5MinHighest = (TextView) rootView.findViewById(C1661R.id.hrv_status_last_night_highest_5);
        this.mHRVStatusDayAvg = (TextView) rootView.findViewById(C1661R.id.hrv_status_day_avg);
        this.mHRVStatusBaseline = (TextView) rootView.findViewById(C1661R.id.hrv_status_baseline);
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.hrv_status_date_view);
        this.mHRVStatusGauge = (ImageView) rootView.findViewById(C1661R.id.hrv_status_gauge_bar);
        this.mHRVGaugeValue = (TextView) rootView.findViewById(C1661R.id.hrv_gauge_value);
        this.mHRVGaugeStatus = (TextView) rootView.findViewById(C1661R.id.hrv_gauge_status);
        this.gaugeDrawer = new GaugeDrawer();
        setupLineChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-HRVStatusFragment */
    public /* synthetic */ void m512x545064ff(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.pref_header_hrv_status);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.LEGEND_TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public HRVStatusWeeklyData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        Date tsEnd = getChartsHost().getEndDate();
        day.setTime(tsEnd);
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(tsEnd);
        this.mDateView.setText(formattedDate);
        List<HRVStatusDayData> weeklyData = getWeeklyData(db, day, device);
        return new HRVStatusWeeklyData(weeklyData);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mWeeklyHRVStatusChart.invalidate();
    }

    protected LineDataSet createDataSet(List<Entry> values) {
        LineDataSet lineDataSet = new LineDataSet(values, getString(C1661R.string.hrv_status_day_avg));
        lineDataSet.setColor(getResources().getColor(C1661R.color.hrv_status_char_line_color));
        lineDataSet.setDrawCircles(false);
        lineDataSet.setLineWidth(2.0f);
        lineDataSet.setFillAlpha(255);
        lineDataSet.setCircleRadius(5.0f);
        lineDataSet.setDrawCircles(true);
        lineDataSet.setDrawCircleHole(true);
        lineDataSet.setCircleColor(getResources().getColor(C1661R.color.hrv_status_char_line_color));
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        lineDataSet.setDrawValues(true);
        lineDataSet.setValueTextSize(10.0f);
        lineDataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        lineDataSet.setValueFormatter(new ValueFormatter() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return String.format(Locale.ROOT, TimeModel.NUMBER_FORMAT, Integer.valueOf((int) value));
            }
        });
        return lineDataSet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(HRVStatusWeeklyData weeklyData) {
        this.mWeeklyHRVStatusChart.setData(null);
        final List<Entry> lineEntries = new ArrayList<>();
        final List<ILineDataSet> lineDataSets = new ArrayList<>();
        Iterable.EL.forEach(weeklyData.getDaysData(), new Consumer() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                HRVStatusFragment.this.m513xb8b0658a(lineEntries, lineDataSets, (HRVStatusFragment.HRVStatusDayData) obj);
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        });
        if (!lineEntries.isEmpty()) {
            lineDataSets.add(createDataSet(lineEntries));
        }
        List<LegendEntry> legendEntries = new ArrayList<>(1);
        LegendEntry activityEntry = new LegendEntry();
        activityEntry.label = getString(C1661R.string.hrv_status_day_avg_legend);
        activityEntry.formColor = getResources().getColor(C1661R.color.hrv_status_char_line_color);
        legendEntries.add(activityEntry);
        this.mWeeklyHRVStatusChart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        this.mWeeklyHRVStatusChart.getLegend().setCustom(legendEntries);
        LineData lineData = new LineData(lineDataSets);
        this.mWeeklyHRVStatusChart.setData(lineData);
        XAxis x = this.mWeeklyHRVStatusChart.getXAxis();
        x.setValueFormatter(getHRVStatusChartDayValueFormatter(weeklyData));
        HRVStatusDayData today = weeklyData.getCurrentDay();
        this.mHRVStatusSevenDaysAvg.setText(today.weeklyAvg.intValue() > 0 ? getString(C1661R.string.hrv_status_unit, today.weeklyAvg) : "-");
        this.mHRVStatusLastNight.setText(today.lastNight.intValue() > 0 ? getString(C1661R.string.hrv_status_unit, today.lastNight) : "-");
        this.mHRVStatusLastNight5MinHighest.setText(today.lastNight5MinHigh.intValue() > 0 ? getString(C1661R.string.hrv_status_unit, today.lastNight5MinHigh) : "-");
        this.mHRVStatusDayAvg.setText(today.dayAvg.intValue() > 0 ? getString(C1661R.string.hrv_status_unit, today.dayAvg) : "-");
        this.mHRVStatusBaseline.setText((today.baseLineBalancedLower.intValue() <= 0 || today.baseLineBalancedUpper.intValue() <= 0) ? "-" : getString(C1661R.string.hrv_status_baseline, today.baseLineBalancedLower, today.baseLineBalancedUpper));
        switch (today.status) {
            case NONE:
                this.mHRVStatusSevenDaysAvgStatus.setText("-");
                this.mHRVStatusSevenDaysAvgStatus.setTextColor(this.TEXT_COLOR);
                this.mHRVGaugeStatus.setText("");
                this.mHRVGaugeStatus.setTextColor(this.TEXT_COLOR);
                break;
            case POOR:
                this.mHRVStatusSevenDaysAvgStatus.setText(getString(C1661R.string.hrv_status_poor));
                this.mHRVStatusSevenDaysAvgStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_poor));
                this.mHRVGaugeStatus.setText(getString(C1661R.string.hrv_status_poor));
                this.mHRVGaugeStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_poor));
                break;
            case LOW:
                this.mHRVStatusSevenDaysAvgStatus.setText(getString(C1661R.string.hrv_status_low));
                this.mHRVStatusSevenDaysAvgStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_low));
                this.mHRVGaugeStatus.setText(getString(C1661R.string.hrv_status_low));
                this.mHRVGaugeStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_low));
                break;
            case UNBALANCED:
                this.mHRVStatusSevenDaysAvgStatus.setText(getString(C1661R.string.hrv_status_unbalanced));
                this.mHRVStatusSevenDaysAvgStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_unbalanced));
                this.mHRVGaugeStatus.setText(getString(C1661R.string.hrv_status_unbalanced));
                this.mHRVGaugeStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_unbalanced));
                break;
            case BALANCED:
                this.mHRVStatusSevenDaysAvgStatus.setText(getString(C1661R.string.hrv_status_balanced));
                this.mHRVStatusSevenDaysAvgStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_balanced));
                this.mHRVGaugeStatus.setText(getString(C1661R.string.hrv_status_balanced));
                this.mHRVGaugeStatus.setTextColor(getResources().getColor(C1661R.color.hrv_status_balanced));
                break;
        }
        float value = DashboardHrvWidget.calculateGaugeValue(today.weeklyAvg.intValue(), today.baseLineLowUpper.intValue(), today.baseLineBalancedLower.intValue(), today.baseLineBalancedUpper.intValue());
        String valueText = value > 0.0f ? getString(C1661R.string.hrv_status_unit, today.weeklyAvg) : getString(C1661R.string.stats_empty_value);
        this.mHRVGaugeValue.setText(valueText);
        this.gaugeDrawer.drawSegmentedGauge(this.mHRVStatusGauge, DashboardHrvWidget.getColors(), DashboardHrvWidget.getSegments(), value, false, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateChartsnUIThread$1$id-icapps-savera-activities-charts-HRVStatusFragment */
    public /* synthetic */ void m513xb8b0658a(List lineEntries, List lineDataSets, HRVStatusDayData day) {
        if (day.status.getNum() > 0) {
            lineEntries.add(new Entry(day.f390i.intValue(), day.dayAvg.intValue()));
        } else if (!lineEntries.isEmpty()) {
            List<Entry> clone = new ArrayList<>(lineEntries.size());
            clone.addAll(lineEntries);
            lineDataSets.add(createDataSet(clone));
            lineEntries.clear();
        }
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<? extends id.icapps.savera.model.HrvSummarySample> */
    private List<HRVStatusDayData> getWeeklyData(DBHandler db, Calendar day, GBDevice device) {
        int i;
        HRVStatusFragment hRVStatusFragment = this;
        Calendar day2 = DateTimeUtils.dayStart(day);
        day2.add(5, -6);
        List<HRVStatusDayData> weeklyData = new ArrayList<>();
        int counter = 0;
        while (counter < 7) {
            int startTs = (int) (day2.getTimeInMillis() / 1000);
            int endTs = (86400 + startTs) - 1;
            Optional max = Collection.EL.stream(hRVStatusFragment.getSamples(db, device, startTs, endTs)).max(Comparator.CC.comparingLong(new ToLongFunction() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment$$ExternalSyntheticLambda1
                @Override // java.util.function.ToLongFunction
                public final long applyAsLong(Object obj) {
                    return ((HrvSummarySample) obj).getTimestamp();
                }
            }));
            List<? extends HrvValueSample> valueSamples = hRVStatusFragment.getHrvValueSamples(db, device, startTs, endTs);
            int avgHRV = (int) Collection.EL.stream(valueSamples).mapToInt(new ToIntFunction() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment$$ExternalSyntheticLambda2
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    return ((HrvValueSample) obj).getValue();
                }
            }).average().orElse(0.0d);
            if (max.isPresent()) {
                HrvSummarySample sample = (HrvSummarySample) max.get();
                Calendar finalDay = (Calendar) day2.clone();
                i = 1;
                weeklyData.add(new HRVStatusDayData(finalDay, counter, sample.getTimestamp(), Integer.valueOf(avgHRV), Integer.valueOf(sample.getWeeklyAverage() != null ? sample.getWeeklyAverage().intValue() : 0), Integer.valueOf(sample.getLastNightAverage() != null ? sample.getLastNightAverage().intValue() : 0), Integer.valueOf(sample.getLastNight5MinHigh() != null ? sample.getLastNight5MinHigh().intValue() : 0), Integer.valueOf(sample.getBaselineLowUpper() != null ? sample.getBaselineLowUpper().intValue() : 0), Integer.valueOf(sample.getBaselineBalancedLower() != null ? sample.getBaselineBalancedLower().intValue() : 0), Integer.valueOf(sample.getBaselineBalancedUpper() != null ? sample.getBaselineBalancedUpper().intValue() : 0), sample.getStatus() != null ? sample.getStatus() : HrvSummarySample.Status.NONE));
            } else {
                i = 1;
                HRVStatusDayData d = new HRVStatusDayData((Calendar) day2.clone(), counter, 0L, Integer.valueOf(avgHRV), 0, 0, 0, 0, 0, 0, HrvSummarySample.Status.NONE);
                weeklyData.add(d);
            }
            day2.add(5, i);
            counter++;
            hRVStatusFragment = this;
        }
        return weeklyData;
    }

    private List<? extends HrvSummarySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends HrvSummarySample> sampleProvider = coordinator.getHrvSummarySampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
    }

    public List<? extends HrvValueSample> getHrvValueSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends HrvValueSample> sampleProvider = coordinator.getHrvValueSampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
    }

    private void setupLineChart() {
        this.mWeeklyHRVStatusChart.getDescription().setEnabled(false);
        this.mWeeklyHRVStatusChart.setTouchEnabled(false);
        this.mWeeklyHRVStatusChart.setPinchZoom(false);
        this.mWeeklyHRVStatusChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxisBottom = this.mWeeklyHRVStatusChart.getXAxis();
        xAxisBottom.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisBottom.setDrawLabels(true);
        xAxisBottom.setDrawGridLines(false);
        xAxisBottom.setEnabled(true);
        xAxisBottom.setDrawLimitLinesBehindData(true);
        xAxisBottom.setAxisMaximum(6.5f);
        xAxisBottom.setAxisMinimum(-0.5f);
        xAxisBottom.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisLeft = this.mWeeklyHRVStatusChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMaximum(120.0f);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setDrawTopYLabelEntry(false);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisRight = this.mWeeklyHRVStatusChart.getAxisRight();
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawAxisLine(true);
    }

    ValueFormatter getHRVStatusChartDayValueFormatter(final HRVStatusWeeklyData weeklyData) {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.HRVStatusFragment.2
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return HRVStatusFragment.this.formatHRVStatusChartValue(value, weeklyData);
            }
        };
    }

    protected String formatHRVStatusChartValue(long value, HRVStatusWeeklyData weeklyData) {
        HRVStatusDayData day = weeklyData.getDay((int) value);
        SimpleDateFormat formatLetterDay = new SimpleDateFormat("EEE", Locale.getDefault());
        return formatLetterDay.format(new Date(day.day.getTimeInMillis()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class HRVStatusWeeklyData extends ChartsData {
        private final List<HRVStatusDayData> data;

        public HRVStatusWeeklyData(List<HRVStatusDayData> chartsData) {
            this.data = chartsData;
        }

        public HRVStatusDayData getDay(int i) {
            return this.data.get(i);
        }

        public HRVStatusDayData getCurrentDay() {
            return this.data.get(this.data.size() - 1);
        }

        public List<HRVStatusDayData> getDaysData() {
            return this.data;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class HRVStatusDayData {
        public Integer baseLineBalancedLower;
        public Integer baseLineBalancedUpper;
        public Integer baseLineLowUpper;
        public Calendar day;
        public Integer dayAvg;

        /* renamed from: i */
        public Integer f390i;
        public Integer lastNight;
        public Integer lastNight5MinHigh;
        public HrvSummarySample.Status status;
        public long timestamp;
        public Integer weeklyAvg;

        public HRVStatusDayData(Calendar day, int i, long timestamp, Integer dayAvg, Integer weeklyAvg, Integer lastNight, Integer lastNight5MinHigh, Integer baseLineLowUpper, Integer baseLineBalancedLower, Integer baseLineBalancedUpper, HrvSummarySample.Status status) {
            this.lastNight = lastNight;
            this.weeklyAvg = weeklyAvg;
            this.lastNight5MinHigh = lastNight5MinHigh;
            this.f390i = Integer.valueOf(i);
            this.timestamp = timestamp;
            this.status = status;
            this.day = day;
            this.dayAvg = dayAvg;
            this.baseLineLowUpper = baseLineLowUpper;
            this.baseLineBalancedLower = baseLineBalancedLower;
            this.baseLineBalancedUpper = baseLineBalancedUpper;
        }
    }
}
