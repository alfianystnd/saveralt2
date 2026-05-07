package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.WeightSample;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.GBPrefs;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

/* loaded from: classes15.dex */
public class WeightChartFragment extends AbstractChartFragment<WeightChartsData> {
    private LineChart chart;
    private int colorBackground;
    private int colorSecondaryText;
    private boolean imperialUnits;
    private TextView textTimeSpan;
    private TextView textWeightLatest;
    private TextView textWeightTarget;
    private int totalDays;
    private int weightTargetKg;

    public WeightChartFragment() {
        super(new String[0]);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.menuitem_weight);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        GBPrefs prefs = GBApplication.getPrefs();
        this.colorBackground = GBApplication.getBackgroundColor(requireContext());
        this.colorSecondaryText = GBApplication.getSecondaryTextColor(requireContext());
        if (prefs.getBoolean("charts_range", true)) {
            this.totalDays = 30;
        } else {
            this.totalDays = 7;
        }
        String unitSystem = prefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, getString(C1661R.string.p_unit_metric));
        if (unitSystem.equals(getString(C1661R.string.p_unit_imperial))) {
            this.imperialUnits = true;
        } else {
            this.imperialUnits = false;
        }
        this.weightTargetKg = prefs.getInt(ActivityUser.PREF_USER_GOAL_WEIGHT_KG, 70);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected boolean isSingleDay() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public WeightChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        long tsStart = getTSStart() * 1000;
        long tsEnd = getTSEnd() * 1000;
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends WeightSample> provider = coordinator.getWeightSampleProvider(device, db.getDaoSession());
        List<? extends WeightSample> samples = provider.getAllSamples(tsStart, tsEnd);
        WeightSample latestSample = provider.getLatestSample();
        return createChartsData(samples, latestSample);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.chart.animateX(250, Easing.EaseInOutQuart);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(WeightChartsData chartsData) {
        this.chart.setData(null);
        this.chart.getXAxis().setValueFormatter(chartsData.getXValueFormatter());
        this.chart.getXAxis().setAvoidFirstLastClipping(true);
        this.chart.setData(chartsData.getData());
        Date dateStart = DateTimeUtils.parseTimeStamp(getTSStart());
        Date dateEnd = DateTimeUtils.parseTimeStamp(getTSEnd());
        SimpleDateFormat format = new SimpleDateFormat("E, MMM dd");
        WeightSample latestSample = chartsData.getLatestSample();
        this.textTimeSpan.setText(format.format(dateStart) + " - " + format.format(dateEnd));
        if (latestSample != null) {
            this.textWeightLatest.setText(formatWeight(weightFromKg(latestSample.getWeightKg())));
        }
        this.textWeightTarget.setText(formatWeight(weightFromKg(this.weightTargetKg)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public int getTSStart() {
        return DateTimeUtils.shiftDays(getTSEnd(), (-this.totalDays) + 1);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_weightchart, container, false);
        this.chart = (LineChart) rootView.findViewById(C1661R.id.weight_chart);
        this.textTimeSpan = (TextView) rootView.findViewById(C1661R.id.weight_time_span_text);
        this.textWeightLatest = (TextView) rootView.findViewById(C1661R.id.weight_latest_text);
        this.textWeightTarget = (TextView) rootView.findViewById(C1661R.id.weight_target_text);
        configureBarLineChartDefaults(this.chart);
        this.chart.setBackgroundColor(this.colorBackground);
        this.chart.getDescription().setEnabled(false);
        this.chart.getLegend().setEnabled(false);
        this.chart.getAxisRight().setEnabled(false);
        this.chart.setDoubleTapToZoomEnabled(false);
        LimitLine targetLine = new LimitLine(weightFromKg(this.weightTargetKg));
        targetLine.setTextColor(this.colorSecondaryText);
        XAxis xAxis = this.chart.getXAxis();
        xAxis.setTextColor(this.colorSecondaryText);
        xAxis.setDrawLabels(true);
        xAxis.setDrawLimitLinesBehindData(true);
        YAxis yAxis = this.chart.getAxisLeft();
        yAxis.setTextColor(this.colorSecondaryText);
        yAxis.addLimitLine(targetLine);
        yAxis.setDrawGridLines(true);
        refresh();
        return rootView;
    }

    private WeightChartsData createChartsData(List<? extends WeightSample> samples, WeightSample latestSample) {
        List<Entry> entries = new ArrayList<>();
        TimestampTranslation tsTranslation = new TimestampTranslation();
        for (WeightSample sample : samples) {
            int tsSeconds = (int) (sample.getTimestamp() / 1000);
            float weight = weightFromKg(sample.getWeightKg());
            entries.add(new Entry(tsTranslation.shorten(tsSeconds), weight));
        }
        LineDataSet dataSet = new LineDataSet(entries, getString(C1661R.string.menuitem_weight));
        dataSet.setLineWidth(2.2f);
        dataSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        dataSet.setCubicIntensity(0.1f);
        dataSet.setCircleRadius(5.0f);
        dataSet.setDrawCircleHole(false);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(10.0f);
        dataSet.setValueTextColor(this.colorSecondaryText);
        dataSet.setValueFormatter(new ValueFormatter() { // from class: id.icapps.savera.activities.charts.WeightChartFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getPointLabel(Entry entry) {
                return WeightChartFragment.this.formatWeight(entry.getY());
            }
        });
        return new WeightChartsData(new LineData(dataSet), tsTranslation, latestSample);
    }

    private float weightFromKg(float weight) {
        if (this.imperialUnits) {
            return weight * 2.2046225f;
        }
        return weight;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String formatWeight(float weight) {
        int weightString = this.imperialUnits ? C1661R.string.weight_lbs : C1661R.string.weight_kg;
        return getString(weightString, Float.valueOf(weight));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class WeightChartsData extends DefaultChartsData<LineData> {
        private final WeightSample latestSample;

        public WeightChartsData(LineData lineData, TimestampTranslation tsTranslation, WeightSample latestSample) {
            super(lineData, new DateFormatter(tsTranslation));
            this.latestSample = latestSample;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public WeightSample getLatestSample() {
            return this.latestSample;
        }
    }

    /* loaded from: classes15.dex */
    private static class DateFormatter extends ValueFormatter {
        private TimestampTranslation translation;
        private SimpleDateFormat format = new SimpleDateFormat("dd.MM.");
        private Calendar calendar = GregorianCalendar.getInstance();

        public DateFormatter(TimestampTranslation translation) {
            this.translation = translation;
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getFormattedValue(float value) {
            this.calendar.clear();
            this.calendar.setTimeInMillis(this.translation.toOriginalValue((int) value) * 1000);
            return this.format.format(this.calendar.getTime());
        }
    }
}
