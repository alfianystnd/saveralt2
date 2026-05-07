package id.icapps.savera.activities.charts;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.LimitLine;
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
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.util.LimitedQueue;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public abstract class AbstractWeekChartFragment extends AbstractActivityChartFragment<MyChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractWeekChartFragment.class);
    protected TextView mBalanceView;
    protected Locale mLocale;
    protected PieChart mTodayPieChart;
    protected BarChart mWeekChart;
    protected int TOTAL_DAYS = getRangeDays();
    protected int TOTAL_DAYS_FOR_AVERAGE = 0;
    protected int mTargetValue = 0;
    private int mOffsetHours = getOffsetHours();

    protected abstract long calculateBalance(ActivityAmounts activityAmounts);

    abstract String formatPieValue(long j);

    abstract String getAverage(float f);

    protected abstract String getBalanceMessage(long j, int i);

    abstract ValueFormatter getBarValueFormatter();

    abstract int[] getColors();

    abstract int getGoal();

    abstract int getOffsetHours();

    abstract String getPieDescription(int i);

    abstract String[] getPieLabels();

    abstract ValueFormatter getPieValueFormatter();

    abstract float[] getTotalsForActivityAmounts(ActivityAmounts activityAmounts);

    abstract ValueFormatter getYAxisFormatter();

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public MyChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        day.setTime(chartsHost.getEndDate());
        DayData dayData = refreshDayPie(db, day, device);
        WeekChartsData<BarData> weekBeforeData = refreshWeekBeforeData(db, this.mWeekChart, day, device);
        return new MyChartsData(dayData, weekBeforeData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(MyChartsData mcd) {
        setupLegend(this.mWeekChart);
        this.mTodayPieChart.setCenterText(mcd.getDayData().centerText);
        this.mTodayPieChart.setData(mcd.getDayData().data);
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            this.mWeekChart.setRenderer(new AngledLabelsChartRenderer(this.mWeekChart, this.mWeekChart.getAnimator(), this.mWeekChart.getViewPortHandler()));
        }
        this.mWeekChart.setData(null);
        this.mWeekChart.setData(mcd.getWeekBeforeData().getData());
        this.mWeekChart.getXAxis().setValueFormatter(mcd.getWeekBeforeData().getXValueFormatter());
        this.mBalanceView.setText(mcd.getWeekBeforeData().getBalanceMessage());
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mWeekChart.invalidate();
        this.mTodayPieChart.invalidate();
    }

    protected String getWeeksChartsLabel(Calendar day) {
        if (this.TOTAL_DAYS > 7) {
            return String.valueOf(day.get(5));
        }
        return day.getDisplayName(7, 1, this.mLocale);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public WeekChartsData<BarData> refreshWeekBeforeData(DBHandler db, BarChart barChart, Calendar day, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        int i = 1;
        day2.add(5, (-this.TOTAL_DAYS) + 1);
        List<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        long balance = 0;
        this.TOTAL_DAYS_FOR_AVERAGE = 0;
        int counter = 0;
        while (counter < this.TOTAL_DAYS) {
            ActivityAmounts amounts = getActivityAmountsForDay(db, day2, device);
            long daily_balance = calculateBalance(amounts);
            if (daily_balance > 0) {
                this.TOTAL_DAYS_FOR_AVERAGE += i;
            }
            balance += daily_balance;
            entries.add(new BarEntry(counter, getTotalsForActivityAmounts(amounts)));
            labels.add(getWeeksChartsLabel(day2));
            day2.add(5, 1);
            counter++;
            i = 1;
        }
        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(getColors());
        set.setValueFormatter(getBarValueFormatter());
        BarData barData = new BarData(set);
        barData.setValueTextColor(-7829368);
        barData.setValueTextSize(10.0f);
        barChart.getAxisLeft().setAxisMaximum(Math.max(set.getYMax(), this.mTargetValue) + 60.0f);
        LimitLine target = new LimitLine(this.mTargetValue);
        target.setLineWidth(1.5f);
        target.enableDashedLine(15.0f, 10.0f, 0.0f);
        target.setLineColor(getResources().getColor(C1661R.color.chart_deep_sleep_dark));
        barChart.getAxisLeft().removeAllLimitLines();
        barChart.getAxisLeft().addLimitLine(target);
        float average = 0.0f;
        if (this.TOTAL_DAYS_FOR_AVERAGE > 0) {
            average = (float) Math.abs(balance / this.TOTAL_DAYS_FOR_AVERAGE);
        }
        LimitLine average_line = new LimitLine(average);
        average_line.setLineWidth(1.5f);
        average_line.enableDashedLine(15.0f, 10.0f, 0.0f);
        average_line.setLabel(getString(C1661R.string.average, getAverage(average)));
        if (average > this.mTargetValue) {
            average_line.setLineColor(-16711936);
            average_line.setTextColor(-16711936);
        } else {
            average_line.setLineColor(SupportMenu.CATEGORY_MASK);
            average_line.setTextColor(SupportMenu.CATEGORY_MASK);
        }
        if (average > 0.0f && GBApplication.getPrefs().getBoolean("charts_show_average", true)) {
            barChart.getAxisLeft().addLimitLine(average_line);
        }
        return new WeekChartsData<>(barData, new PreformattedXIndexLabelFormatter(labels), getBalanceMessage(balance, this.mTargetValue));
    }

    protected DayData refreshDayPie(DBHandler db, Calendar day, GBDevice device) {
        PieData data = new PieData();
        List<PieEntry> entries = new ArrayList<>();
        PieDataSet set = new PieDataSet(entries, "");
        ActivityAmounts amounts = getActivityAmountsForDay(db, day, device);
        float[] totalValues = getTotalsForActivityAmounts(amounts);
        String[] pieLabels = getPieLabels();
        float totalValue = 0.0f;
        for (int i = 0; i < totalValues.length; i++) {
            float value = totalValues[i];
            totalValue += value;
            entries.add(new PieEntry(value, pieLabels[i]));
        }
        set.setColors(getColors());
        if (totalValues.length < 2 && totalValue < this.mTargetValue) {
            entries.add(new PieEntry(this.mTargetValue - totalValue));
            set.addColor(-7829368);
        }
        data.setDataSet(set);
        if (totalValues.length < 2) {
            data.setDrawValues(false);
        } else {
            set.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
            set.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
            set.setValueTextColor(this.DESCRIPTION_COLOR);
            set.setValueTextSize(13.0f);
            set.setValueFormatter(getPieValueFormatter());
        }
        return new DayData(data, formatPieValue(totalValue));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mLocale = getResources().getConfiguration().locale;
        View rootView = inflater.inflate(C1661R.layout.fragment_weeksteps_chart, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.AbstractWeekChartFragment$$ExternalSyntheticLambda0
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    AbstractWeekChartFragment.this.m507xfa2b1489(view, i, i2, i3, i4);
                }
            });
        }
        int goal = getGoal();
        if (goal >= 0) {
            this.mTargetValue = goal;
        }
        this.mTodayPieChart = (PieChart) rootView.findViewById(C1661R.id.todaystepschart);
        this.mWeekChart = (BarChart) rootView.findViewById(C1661R.id.weekstepschart);
        this.mBalanceView = (TextView) rootView.findViewById(C1661R.id.balance);
        setupWeekChart();
        setupTodayPieChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-AbstractWeekChartFragment */
    public /* synthetic */ void m507xfa2b1489(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    protected void setupTodayPieChart() {
        this.mTodayPieChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mTodayPieChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mTodayPieChart.setEntryLabelColor(this.DESCRIPTION_COLOR);
        this.mTodayPieChart.getDescription().setText(getPieDescription(this.mTargetValue));
        this.mTodayPieChart.setNoDataText("");
        this.mTodayPieChart.getLegend().setEnabled(false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setupWeekChart() {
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
        y.setDrawGridLines(false);
        y.setDrawTopYLabelEntry(false);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setDrawZeroLine(true);
        y.setSpaceBottom(0.0f);
        y.setAxisMinimum(0.0f);
        y.setValueFormatter(getYAxisFormatter());
        y.setEnabled(true);
        YAxis yAxisRight = this.mWeekChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setEnabled(false);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawTopYLabelEntry(false);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
    }

    private List<? extends ActivitySample> getSamplesOfDay(DBHandler db, Calendar day, int offsetHours, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        day2.set(11, 0);
        day2.set(12, 0);
        day2.set(13, 0);
        day2.add(10, offsetHours);
        int startTs = (int) (day2.getTimeInMillis() / 1000);
        int endTs = (86400 + startTs) - 1;
        return getSamples(db, device, startTs, endTs);
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        return super.getAllSamples(db, device, tsFrom, tsTo);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class DayData {
        private final CharSequence centerText;
        private final PieData data;

        DayData(PieData data, String centerText) {
            this.data = data;
            this.centerText = centerText;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class MyChartsData extends ChartsData {
        private final DayData dayData;
        private final WeekChartsData<BarData> weekBeforeData;

        /* JADX INFO: Access modifiers changed from: package-private */
        public MyChartsData(DayData dayData, WeekChartsData<BarData> weekBeforeData) {
            this.dayData = dayData;
            this.weekBeforeData = weekBeforeData;
        }

        DayData getDayData() {
            return this.dayData;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public WeekChartsData<BarData> getWeekBeforeData() {
            return this.weekBeforeData;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ActivityAmounts getActivityAmountsForDay(DBHandler db, Calendar day, GBDevice device) {
        LimitedQueue<Integer, ActivityAmounts> activityAmountCache = null;
        ActivityAmounts amounts = null;
        Activity activity = getActivity();
        int key = ((int) (day.getTimeInMillis() / 1000)) + (this.mOffsetHours * 3600);
        if (activity != null) {
            activityAmountCache = ((ActivityChartsActivity) activity).mActivityAmountCache;
            ActivityAmounts amounts2 = activityAmountCache.lookup(Integer.valueOf(key));
            amounts = amounts2;
        }
        if (amounts == null) {
            ActivityAnalysis analysis = new ActivityAnalysis();
            amounts = analysis.calculateActivityAmounts(getSamplesOfDay(db, day, this.mOffsetHours, device));
            if (activityAmountCache != null) {
                activityAmountCache.add(Integer.valueOf(key), amounts);
            }
        }
        return amounts;
    }

    private int getRangeDays() {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return 30;
        }
        return 7;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public class WeekChartsData<T extends ChartData<?>> extends DefaultChartsData<T> {
        private final String balanceMessage;

        public WeekChartsData(T data, PreformattedXIndexLabelFormatter xIndexLabelFormatter, String balanceMessage) {
            super(data, xIndexLabelFormatter);
            this.balanceMessage = balanceMessage;
        }

        public String getBalanceMessage() {
            return this.balanceMessage;
        }
    }
}
