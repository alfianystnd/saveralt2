package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.formatter.ValueFormatter;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.AbstractWeekChartFragment;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmount;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.DateTimeUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.time.DateUtils;

/* loaded from: classes15.dex */
public class WeekSleepChartFragment extends AbstractWeekChartFragment {
    private TextView awakeSleepTimeText;
    private LinearLayout awakeSleepTimeTextWrapper;
    private TextView deepSleepTimeText;
    private TextView lightSleepTimeText;
    private MySleepWeeklyData mySleepWeeklyData;
    private TextView remSleepTimeText;
    private LinearLayout remSleepTimeTextWrapper;
    private TextView sleepDatesText;

    public static WeekSleepChartFragment newInstance(int totalDays) {
        WeekSleepChartFragment fragmentFirst = new WeekSleepChartFragment();
        Bundle args = new Bundle();
        args.putInt("totalDays", totalDays);
        fragmentFirst.setArguments(args);
        return fragmentFirst;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.TOTAL_DAYS = getArguments() != null ? getArguments().getInt("totalDays") : 0;
    }

    private MySleepWeeklyData getMySleepWeeklyData(DBHandler db, Calendar day, GBDevice device) {
        Calendar day2 = (Calendar) day.clone();
        day2.add(5, (-this.TOTAL_DAYS) + 1);
        this.TOTAL_DAYS_FOR_AVERAGE = 0;
        long awakeWeeklyTotal = 0;
        long remWeeklyTotal = 0;
        long deepWeeklyTotal = 0;
        long lightWeeklyTotal = 0;
        for (int counter = 0; counter < this.TOTAL_DAYS; counter++) {
            ActivityAmounts amounts = getActivityAmountsForDay(db, day2, device);
            if (calculateBalance(amounts) > 0) {
                this.TOTAL_DAYS_FOR_AVERAGE++;
            }
            float[] totalAmounts = getTotalsForActivityAmounts(amounts);
            deepWeeklyTotal += totalAmounts[0];
            int i = 0 + 1 + 1;
            lightWeeklyTotal += totalAmounts[r8];
            if (supportsRemSleep(getChartsHost().getDevice())) {
                remWeeklyTotal += totalAmounts[i];
                i++;
            }
            if (supportsAwakeSleep(getChartsHost().getDevice())) {
                int i2 = i + 1;
                awakeWeeklyTotal += totalAmounts[i];
            }
            day2.add(5, 1);
        }
        return new MySleepWeeklyData(awakeWeeklyTotal, remWeeklyTotal, deepWeeklyTotal, lightWeeklyTotal);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment, androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mLocale = getResources().getConfiguration().locale;
        View rootView = inflater.inflate(C1661R.layout.fragment_weeksleep_chart, container, false);
        int goal = getGoal();
        if (goal >= 0) {
            this.mTargetValue = goal;
        }
        this.mWeekChart = (BarChart) rootView.findViewById(C1661R.id.weekstepschart);
        this.remSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_rem_time);
        this.remSleepTimeTextWrapper = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_rem_time_wrapper);
        this.awakeSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_awake_time);
        this.awakeSleepTimeTextWrapper = (LinearLayout) rootView.findViewById(C1661R.id.sleep_chart_legend_awake_time_wrapper);
        this.deepSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_deep_time);
        this.lightSleepTimeText = (TextView) rootView.findViewById(C1661R.id.sleep_chart_legend_light_time);
        this.sleepDatesText = (TextView) rootView.findViewById(C1661R.id.sleep_dates);
        setupWeekChart();
        refresh();
        return rootView;
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    protected void setupWeekChart() {
        super.setupWeekChart();
        if (this.TOTAL_DAYS > 7) {
            this.mWeekChart.setRenderer(new AngledLabelsChartRenderer(this.mWeekChart, this.mWeekChart.getAnimator(), this.mWeekChart.getViewPortHandler()));
        } else {
            this.mWeekChart.setScaleEnabled(false);
            this.mWeekChart.setTouchEnabled(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(AbstractWeekChartFragment.MyChartsData myChartsData) {
        setupLegend(this.mWeekChart);
        this.mWeekChart.setData(null);
        this.mWeekChart.setData(myChartsData.getWeekBeforeData().getData());
        this.mWeekChart.getXAxis().setValueFormatter(myChartsData.getWeekBeforeData().getXValueFormatter());
        this.mWeekChart.getBarData().setValueTextSize(10.0f);
        this.mWeekChart.getBarData().setValueFormatter(new BarChartStackedTimeValueFormatter(false, "", 0, supportsAwakeSleep(getChartsHost().getDevice()) ? 1 : 0));
        if (this.TOTAL_DAYS_FOR_AVERAGE > 0) {
            this.deepSleepTimeText.setText(DateTimeUtils.formatDurationHoursMinutes((int) Math.abs(this.mySleepWeeklyData.getTotalDeep() / this.TOTAL_DAYS_FOR_AVERAGE), TimeUnit.MINUTES));
            this.lightSleepTimeText.setText(DateTimeUtils.formatDurationHoursMinutes((int) Math.abs(this.mySleepWeeklyData.getTotalLight() / this.TOTAL_DAYS_FOR_AVERAGE), TimeUnit.MINUTES));
            this.remSleepTimeText.setText(DateTimeUtils.formatDurationHoursMinutes((int) Math.abs(this.mySleepWeeklyData.getTotalRem() / this.TOTAL_DAYS_FOR_AVERAGE), TimeUnit.MINUTES));
            this.awakeSleepTimeText.setText(DateTimeUtils.formatDurationHoursMinutes((int) Math.abs(this.mySleepWeeklyData.getTotalAwake() / this.TOTAL_DAYS_FOR_AVERAGE), TimeUnit.MINUTES));
        } else {
            this.deepSleepTimeText.setText("-");
            this.lightSleepTimeText.setText("-");
            this.remSleepTimeText.setText("-");
            this.awakeSleepTimeText.setText("-");
        }
        if (!supportsRemSleep(getChartsHost().getDevice())) {
            this.remSleepTimeTextWrapper.setVisibility(8);
        }
        if (!supportsAwakeSleep(getChartsHost().getDevice())) {
            this.awakeSleepTimeTextWrapper.setVisibility(8);
        }
        Date date = new Date(getTSEnd() * 1000);
        this.sleepDatesText.setText(new SimpleDateFormat("E, MMM dd").format(DateUtils.addDays(date, -(this.TOTAL_DAYS - 1))) + " - " + new SimpleDateFormat("E, MMM dd").format(date));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    public AbstractWeekChartFragment.MyChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        day.setTime(chartsHost.getEndDate());
        AbstractWeekChartFragment.WeekChartsData<BarData> weekBeforeData = refreshWeekBeforeData(db, this.mWeekChart, day, device);
        this.mySleepWeeklyData = getMySleepWeeklyData(db, day, device);
        return new AbstractWeekChartFragment.MyChartsData(null, weekBeforeData);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment, id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mWeekChart.invalidate();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        if (GBApplication.getPrefs().getBoolean("charts_range", true)) {
            return getString(C1661R.string.weeksleepchart_sleep_a_month);
        }
        return getString(C1661R.string.weeksleepchart_sleep_a_week);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    String getPieDescription(int targetValue) {
        return getString(C1661R.string.weeksleepchart_today_sleep_description, DateTimeUtils.formatDurationHoursMinutes(targetValue, TimeUnit.MINUTES));
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    int getGoal() {
        return GBApplication.getPrefs().getInt(ActivityUser.PREF_USER_SLEEP_DURATION, 8) * 60;
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    int getOffsetHours() {
        return -12;
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    protected long calculateBalance(ActivityAmounts activityAmounts) {
        long balance = 0;
        for (ActivityAmount amount : activityAmounts.getAmounts()) {
            if (amount.getActivityKind() == ActivityKind.DEEP_SLEEP || amount.getActivityKind() == ActivityKind.LIGHT_SLEEP || amount.getActivityKind() == ActivityKind.REM_SLEEP) {
                balance += amount.getTotalSeconds();
            }
        }
        return (int) (balance / 60);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    protected String getBalanceMessage(long balance, int targetValue) {
        if (balance > 0) {
            long totalBalance = balance - (targetValue * this.TOTAL_DAYS_FOR_AVERAGE);
            return totalBalance > 0 ? getString(C1661R.string.overslept, getHM(totalBalance)) : getString(C1661R.string.lack_of_sleep, getHM(Math.abs(totalBalance)));
        }
        return getString(C1661R.string.no_data);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    float[] getTotalsForActivityAmounts(ActivityAmounts activityAmounts) {
        long totalSecondsDeepSleep = 0;
        long totalSecondsLightSleep = 0;
        long totalSecondsRemSleep = 0;
        long totalSecondsAwakeSleep = 0;
        for (ActivityAmount amount : activityAmounts.getAmounts()) {
            if (amount.getActivityKind() == ActivityKind.DEEP_SLEEP) {
                totalSecondsDeepSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.LIGHT_SLEEP) {
                totalSecondsLightSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.REM_SLEEP) {
                totalSecondsRemSleep += amount.getTotalSeconds();
            } else if (amount.getActivityKind() == ActivityKind.AWAKE_SLEEP) {
                totalSecondsAwakeSleep += amount.getTotalSeconds();
            }
        }
        int totalMinutesDeepSleep = (int) (totalSecondsDeepSleep / 60);
        int totalMinutesLightSleep = (int) (totalSecondsLightSleep / 60);
        int totalMinutesRemSleep = (int) (totalSecondsRemSleep / 60);
        int totalMinutesAwakeSleep = (int) (totalSecondsAwakeSleep / 60);
        float[] activityAmountsTotals = {totalMinutesDeepSleep, totalMinutesLightSleep};
        if (supportsRemSleep(getChartsHost().getDevice())) {
            activityAmountsTotals = ArrayUtils.add(activityAmountsTotals, totalMinutesRemSleep);
        }
        if (supportsAwakeSleep(getChartsHost().getDevice())) {
            return ArrayUtils.add(activityAmountsTotals, totalMinutesAwakeSleep);
        }
        return activityAmountsTotals;
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    protected String formatPieValue(long value) {
        return DateTimeUtils.formatDurationHoursMinutes(value, TimeUnit.MINUTES);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    String[] getPieLabels() {
        String[] labels = {getString(C1661R.string.abstract_chart_fragment_kind_deep_sleep), getString(C1661R.string.abstract_chart_fragment_kind_light_sleep)};
        if (supportsRemSleep(getChartsHost().getDevice())) {
            labels = (String[]) ArrayUtils.add(labels, getString(C1661R.string.abstract_chart_fragment_kind_rem_sleep));
        }
        if (supportsAwakeSleep(getChartsHost().getDevice())) {
            return (String[]) ArrayUtils.add(labels, getString(C1661R.string.abstract_chart_fragment_kind_awake_sleep));
        }
        return labels;
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    ValueFormatter getPieValueFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.WeekSleepChartFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return WeekSleepChartFragment.this.formatPieValue(value);
            }
        };
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    ValueFormatter getBarValueFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.WeekSleepChartFragment.2
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return DateTimeUtils.minutesToHHMM((int) value);
            }
        };
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    ValueFormatter getYAxisFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.WeekSleepChartFragment.3
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                return DateTimeUtils.minutesToHHMM((int) value);
            }
        };
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    int[] getColors() {
        int[] colors = {this.akDeepSleep.color.intValue(), this.akLightSleep.color.intValue()};
        if (supportsRemSleep(getChartsHost().getDevice())) {
            colors = ArrayUtils.add(colors, this.akRemSleep.color.intValue());
        }
        if (supportsAwakeSleep(getChartsHost().getDevice())) {
            return ArrayUtils.add(colors, this.akAwakeSleep.color.intValue());
        }
        return colors;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(2);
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
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        chart.getLegend().setWordWrapEnabled(true);
        chart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
    }

    private String getHM(long value) {
        return DateTimeUtils.formatDurationHoursMinutes(value, TimeUnit.MINUTES);
    }

    @Override // id.icapps.savera.activities.charts.AbstractWeekChartFragment
    String getAverage(float value) {
        return getHM(value);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class MySleepWeeklyData {
        private long totalAwake;
        private int totalDaysForAverage = 0;
        private long totalDeep;
        private long totalLight;
        private long totalRem;

        public MySleepWeeklyData(long totalAwake, long totalRem, long totalDeep, long totalLight) {
            this.totalDeep = totalDeep;
            this.totalRem = totalRem;
            this.totalAwake = totalAwake;
            this.totalLight = totalLight;
        }

        public long getTotalAwake() {
            return this.totalAwake;
        }

        public long getTotalRem() {
            return this.totalRem;
        }

        public long getTotalDeep() {
            return this.totalDeep;
        }

        public long getTotalLight() {
            return this.totalLight;
        }

        public int getTotalDaysForAverage() {
            return this.totalDaysForAverage;
        }
    }
}
