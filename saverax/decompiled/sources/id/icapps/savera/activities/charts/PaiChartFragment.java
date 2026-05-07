package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.ChartData;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.PaiSample;
import id.icapps.savera.util.DateTimeUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Optional;

/* loaded from: classes15.dex */
public class PaiChartFragment extends AbstractChartFragment<PaiChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) PaiChartFragment.class);
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int LEGEND_TEXT_COLOR;
    protected int PAI_DAY_COLOR;
    protected int PAI_TOTAL_COLOR;
    protected final int TOTAL_DAYS;
    protected TextView mDateView;
    protected TextView mLineHighInc;
    protected TextView mLineHighTime;
    protected TextView mLineLowInc;
    protected TextView mLineLowTime;
    protected TextView mLineModerateInc;
    protected TextView mLineModerateTime;
    protected TextView mLineToday;
    protected TextView mLineTotal;
    protected Locale mLocale;
    protected PieChart mTodayPieChart;
    protected BarChart mWeekChart;

    public PaiChartFragment() {
        super(new String[0]);
        this.TOTAL_DAYS = getRangeDays();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(requireContext());
        int textColor = GBApplication.getTextColor(requireContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = ContextCompat.getColor(requireContext(), C1661R.color.secondarytext);
        this.PAI_TOTAL_COLOR = ContextCompat.getColor(requireContext(), C1661R.color.chart_deep_sleep_light);
        this.PAI_DAY_COLOR = ContextCompat.getColor(requireContext(), C1661R.color.chart_activity_dark);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mLocale = getResources().getConfiguration().locale;
        View rootView = inflater.inflate(C1661R.layout.fragment_pai_chart, container, false);
        this.mTodayPieChart = (PieChart) rootView.findViewById(C1661R.id.pai_chart_today);
        this.mWeekChart = (BarChart) rootView.findViewById(C1661R.id.pai_chart_week);
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.pai_date_view);
        this.mLineToday = (TextView) rootView.findViewById(C1661R.id.pai_line_today);
        this.mLineTotal = (TextView) rootView.findViewById(C1661R.id.pai_line_total);
        this.mLineLowInc = (TextView) rootView.findViewById(C1661R.id.pai_line_low_inc);
        this.mLineLowTime = (TextView) rootView.findViewById(C1661R.id.pai_line_low_time);
        this.mLineModerateInc = (TextView) rootView.findViewById(C1661R.id.pai_line_moderate_inc);
        this.mLineModerateTime = (TextView) rootView.findViewById(C1661R.id.pai_line_moderate_time);
        this.mLineHighInc = (TextView) rootView.findViewById(C1661R.id.pai_line_high_inc);
        this.mLineHighTime = (TextView) rootView.findViewById(C1661R.id.pai_line_high_time);
        if (!getChartsHost().getDevice().getDeviceCoordinator().supportsPaiTime()) {
            this.mLineLowTime.setVisibility(8);
            this.mLineModerateTime.setVisibility(8);
            this.mLineHighTime.setVisibility(8);
        }
        setupWeekChart();
        setupTodayPieChart();
        refresh();
        return rootView;
    }

    private void setupTodayPieChart() {
        this.mTodayPieChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mTodayPieChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mTodayPieChart.setEntryLabelColor(this.DESCRIPTION_COLOR);
        this.mTodayPieChart.getDescription().setText("");
        this.mTodayPieChart.setNoDataText("");
        this.mTodayPieChart.setTouchEnabled(false);
        this.mTodayPieChart.setCenterTextColor(GBApplication.getTextColor(requireContext()));
        this.mTodayPieChart.setCenterTextSize(18.0f);
        this.mTodayPieChart.setHoleColor(requireContext().getResources().getColor(C1661R.color.transparent));
        this.mTodayPieChart.setHoleRadius(85.0f);
        this.mTodayPieChart.setDrawEntryLabels(false);
        this.mTodayPieChart.getLegend().setEnabled(false);
    }

    private void setupWeekChart() {
        this.mWeekChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mWeekChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mWeekChart.getDescription().setText("");
        this.mWeekChart.setFitBars(true);
        configureBarLineChartDefaults(this.mWeekChart);
        XAxis x = this.mWeekChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        YAxis y = this.mWeekChart.getAxisLeft();
        y.setDrawGridLines(true);
        y.setDrawTopYLabelEntry(true);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setDrawZeroLine(true);
        y.setSpaceBottom(0.0f);
        y.setAxisMinimum(0.0f);
        y.setAxisMaximum(100.0f);
        y.setValueFormatter(getRoundFormatter());
        y.setEnabled(true);
        YAxis yAxisRight = this.mWeekChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setEnabled(false);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawTopYLabelEntry(false);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
    }

    private int getRangeDays() {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return 30;
        }
        return 7;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return getString(C1661R.string.pai_chart_per_month);
        }
        return getString(C1661R.string.pai_chart_per_week);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public PaiChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        day.setTime(chartsHost.getEndDate());
        DayData dayData = refreshDayData(db, day, device);
        WeekChartsData<BarData> weekBeforeData = refreshWeekBeforeData(db, this.mWeekChart, day, device);
        return new PaiChartsData(dayData, weekBeforeData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(PaiChartsData pcd) {
        setupLegend(this.mWeekChart);
        this.mTodayPieChart.setCenterText("");
        this.mTodayPieChart.setData(pcd.getDayData().getData());
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            this.mWeekChart.setRenderer(new AngledLabelsChartRenderer(this.mWeekChart, this.mWeekChart.getAnimator(), this.mWeekChart.getViewPortHandler()));
        }
        this.mWeekChart.setData(null);
        this.mWeekChart.setData(pcd.getWeekBeforeData().getData());
        this.mWeekChart.getXAxis().setValueFormatter(pcd.getWeekBeforeData().getXValueFormatter());
        this.mDateView.setText(DateTimeUtils.formatDate(pcd.getDayData().day.getTime()));
        this.mLineToday.setText(requireContext().getString(C1661R.string.pai_plus_num, Integer.valueOf(pcd.getDayData().today)));
        this.mLineTotal.setText(String.valueOf(pcd.getDayData().total));
        this.mLineLowInc.setText(String.valueOf(pcd.getDayData().paiLow));
        this.mLineLowTime.setText(requireContext().getString(C1661R.string.num_min, Integer.valueOf(pcd.getDayData().minutesLow)));
        this.mLineModerateInc.setText(String.valueOf(pcd.getDayData().paiModerate));
        this.mLineModerateTime.setText(requireContext().getString(C1661R.string.num_min, Integer.valueOf(pcd.getDayData().minutesModerate)));
        this.mLineHighInc.setText(String.valueOf(pcd.getDayData().paiHigh));
        this.mLineHighTime.setText(requireContext().getString(C1661R.string.num_min, Integer.valueOf(pcd.getDayData().minutesHigh)));
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mWeekChart.invalidate();
        this.mTodayPieChart.invalidate();
    }

    protected String getWeeksChartsLabel(Calendar day) {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return String.valueOf(day.get(5));
        }
        return day.getDisplayName(7, 1, this.mLocale);
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<? extends id.icapps.savera.model.PaiSample> */
    protected WeekChartsData<BarData> refreshWeekBeforeData(DBHandler db, BarChart barChart, Calendar day, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        day2.add(5, -this.TOTAL_DAYS);
        List<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int maxPai = -1;
        for (int counter = 0; counter < this.TOTAL_DAYS; counter++) {
            Optional<? extends PaiSample> samplePaiForDay = getSamplePaiForDay(db, device, day2);
            if (samplePaiForDay.isPresent()) {
                PaiSample sample = samplePaiForDay.get();
                int paiToday = Math.round(sample.getPaiToday());
                int paiTotal = Math.round(sample.getPaiTotal());
                if (paiTotal > maxPai) {
                    maxPai = paiTotal;
                }
                float[] paiBar = {paiTotal - paiToday, paiToday};
                entries.add(new BarEntry(counter, paiBar));
            } else {
                entries.add(new BarEntry(counter, new float[]{0.0f, 0.0f}));
            }
            labels.add(getWeeksChartsLabel(day2));
            day2.add(5, 1);
        }
        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(this.PAI_TOTAL_COLOR, this.PAI_DAY_COLOR);
        set.setValueFormatter(getRoundFormatter());
        BarData barData = new BarData(set);
        barData.setValueTextColor(-7829368);
        barData.setValueTextSize(10.0f);
        barChart.getAxisLeft().setAxisMaximum(Math.max(maxPai, 100));
        return new WeekChartsData<>(barData, new PreformattedXIndexLabelFormatter(labels));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<? extends id.icapps.savera.model.PaiSample> */
    protected DayData refreshDayData(DBHandler db, Calendar day, GBDevice device) {
        int minutesHigh;
        int today;
        int total;
        int paiLow;
        int paiModerate;
        int paiHigh;
        int minutesLow;
        int minutesModerate;
        Optional<? extends PaiSample> samplePaiForDay = getSamplePaiForDay(db, device, day);
        if (samplePaiForDay.isPresent()) {
            PaiSample sample = samplePaiForDay.get();
            int today2 = Math.round(sample.getPaiToday());
            int total2 = Math.round(sample.getPaiTotal());
            int paiLow2 = Math.round(sample.getPaiLow());
            int paiModerate2 = Math.round(sample.getPaiModerate());
            int paiHigh2 = Math.round(sample.getPaiHigh());
            int minutesLow2 = sample.getTimeLow();
            int minutesModerate2 = sample.getTimeModerate();
            int minutesHigh2 = sample.getTimeHigh();
            minutesHigh = minutesHigh2;
            today = today2;
            total = total2;
            paiLow = paiLow2;
            paiModerate = paiModerate2;
            paiHigh = paiHigh2;
            minutesLow = minutesLow2;
            minutesModerate = minutesModerate2;
        } else {
            minutesHigh = 0;
            today = 0;
            total = 0;
            paiLow = 0;
            paiModerate = 0;
            paiHigh = 0;
            minutesLow = 0;
            minutesModerate = 0;
        }
        PieData data = new PieData();
        List<PieEntry> entries = new ArrayList<>();
        int maxPai = Math.max(100, total);
        String todayLabel = today != 0 ? requireContext().getString(C1661R.string.pai_plus_num, Integer.valueOf(today)) : "";
        entries.add(new PieEntry(total - today, ""));
        entries.add(new PieEntry(today, todayLabel));
        entries.add(new PieEntry(maxPai - total, ""));
        PieDataSet pieDataSet = new PieDataSet(entries, "");
        pieDataSet.setColors(this.PAI_TOTAL_COLOR, this.PAI_DAY_COLOR, 0);
        data.setDataSet(pieDataSet);
        data.setDrawValues(false);
        int total3 = minutesModerate;
        int today3 = minutesHigh;
        return new DayData(day, data, today, total, paiLow, paiModerate, paiHigh, minutesLow, total3, today3);
    }

    protected ValueFormatter getRoundFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.PaiChartFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(2);
        LegendEntry lightSleepEntry = new LegendEntry();
        lightSleepEntry.label = requireContext().getString(C1661R.string.pai_total);
        lightSleepEntry.formColor = this.PAI_TOTAL_COLOR;
        legendEntries.add(lightSleepEntry);
        LegendEntry deepSleepEntry = new LegendEntry();
        deepSleepEntry.label = requireContext().getString(C1661R.string.pai_day);
        deepSleepEntry.formColor = this.PAI_DAY_COLOR;
        legendEntries.add(deepSleepEntry);
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        chart.getLegend().setWordWrapEnabled(true);
        chart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
    }

    private Optional<? extends PaiSample> getSamplePaiForDay(DBHandler db, GBDevice device, Calendar day) {
        Date dayStart = DateTimeUtils.dayStart(day.getTime());
        Date dayEnd = DateTimeUtils.dayEnd(day.getTime());
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends PaiSample> sampleProvider = coordinator.getPaiSampleProvider(device, db.getDaoSession());
        List<? extends PaiSample> daySamples = sampleProvider.getAllSamples(dayStart.getTime(), dayEnd.getTime());
        return Optional.ofNullable(daySamples.isEmpty() ? null : daySamples.get(daySamples.size() - 1));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class DayData {
        private final PieData data;
        private final Calendar day;
        private final int minutesHigh;
        private final int minutesLow;
        private final int minutesModerate;
        private final int paiHigh;
        private final int paiLow;
        private final int paiModerate;
        private final int today;
        private final int total;

        DayData(Calendar day, PieData data, int today, int total, int paiLow, int paiModerate, int paiHigh, int minutesLow, int minutesModerate, int minutesHigh) {
            this.day = day;
            this.data = data;
            this.today = today;
            this.total = total;
            this.paiLow = paiLow;
            this.paiModerate = paiModerate;
            this.paiHigh = paiHigh;
            this.minutesLow = minutesLow;
            this.minutesModerate = minutesModerate;
            this.minutesHigh = minutesHigh;
        }

        public PieData getData() {
            return this.data;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class WeekChartsData<T extends ChartData<?>> extends DefaultChartsData<T> {
        public WeekChartsData(T data, PreformattedXIndexLabelFormatter xIndexLabelFormatter) {
            super(data, xIndexLabelFormatter);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class PaiChartsData extends ChartsData {
        private final DayData dayData;
        private final WeekChartsData<BarData> weekBeforeData;

        PaiChartsData(DayData dayData, WeekChartsData<BarData> weekBeforeData) {
            this.dayData = dayData;
            this.weekBeforeData = weekBeforeData;
        }

        public DayData getDayData() {
            return this.dayData;
        }

        public WeekChartsData<BarData> getWeekBeforeData() {
            return this.weekBeforeData;
        }
    }
}
