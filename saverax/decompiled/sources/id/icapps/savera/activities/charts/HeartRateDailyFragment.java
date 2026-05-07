package id.icapps.savera.activities.charts;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.util.Prefs;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import p010j$.util.Collection;
import p010j$.util.Comparator;
import p010j$.util.function.Function$CC;

/* loaded from: classes15.dex */
public class HeartRateDailyFragment extends AbstractChartFragment<HeartRateData> {
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int HEARTRATE_COLOR;
    protected int LEGEND_TEXT_COLOR;
    private TextView hrAverage;
    private LineChart hrLineChart;
    private TextView hrMaximum;
    private TextView hrMinimum;
    private TextView hrResting;
    private TextView mDateView;

    public HeartRateDailyFragment() {
        super(new String[0]);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_heart_rate, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.HeartRateDailyFragment$$ExternalSyntheticLambda2
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    HeartRateDailyFragment.this.m514xf95d28b2(view, i, i2, i3, i4);
                }
            });
        }
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.hr_date_view);
        this.hrLineChart = (LineChart) rootView.findViewById(C1661R.id.heart_rate_line_chart);
        this.hrResting = (TextView) rootView.findViewById(C1661R.id.hr_resting);
        this.hrAverage = (TextView) rootView.findViewById(C1661R.id.hr_average);
        this.hrMinimum = (TextView) rootView.findViewById(C1661R.id.hr_minimum);
        this.hrMaximum = (TextView) rootView.findViewById(C1661R.id.hr_maximum);
        LinearLayout heartRateRestingWrapper = (LinearLayout) rootView.findViewById(C1661R.id.hr_resting_wrapper);
        setupChart();
        refresh();
        setupLegend(this.hrLineChart);
        if (!supportsHeartRateRestingMeasurement()) {
            heartRateRestingWrapper.setVisibility(8);
        }
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-HeartRateDailyFragment */
    public /* synthetic */ void m514xf95d28b2(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    public boolean supportsHeartRateRestingMeasurement() {
        GBDevice device = getChartsHost().getDevice();
        return device.getDeviceCoordinator().supportsHeartRateRestingMeasurement(device);
    }

    protected List<? extends AbstractActivitySample> getActivitySamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends ActivitySample> provider = device.getDeviceCoordinator().getSampleProvider(device, db.getDaoSession());
        return provider.getAllActivitySamples(tsFrom, tsTo);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.heart_rate);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        Prefs prefs = GBApplication.getPrefs();
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
        int textColor = GBApplication.getTextColor(getContext());
        this.LEGEND_TEXT_COLOR = textColor;
        this.DESCRIPTION_COLOR = textColor;
        if (prefs.getBoolean("chart_heartrate_color", false)) {
            this.HEARTRATE_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate_alternative);
        } else {
            this.HEARTRATE_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public HeartRateData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        Calendar day = Calendar.getInstance();
        day.setTime(chartsHost.getEndDate());
        day.add(5, 0);
        day.set(11, 0);
        day.set(12, 0);
        day.set(13, 0);
        day.add(10, 0);
        int startTs = (int) (day.getTimeInMillis() / 1000);
        int endTs = (86400 + startTs) - 1;
        Date date = new Date(endTs * 1000);
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(date);
        this.mDateView.setText(formattedDate);
        List<? extends ActivitySample> samples = getActivitySamples(db, device, startTs, endTs);
        int restingHeartRate = -1;
        if (supportsHeartRateRestingMeasurement()) {
            restingHeartRate = ((Integer) Collection.EL.stream(device.getDeviceCoordinator().getHeartRateRestingSampleProvider(device, db.getDaoSession()).getAllSamples(startTs * 1000, endTs * 1000)).max(Comparator.CC.comparingLong(new ToLongFunction() { // from class: id.icapps.savera.activities.charts.HeartRateDailyFragment$$ExternalSyntheticLambda0
                @Override // java.util.function.ToLongFunction
                public final long applyAsLong(Object obj) {
                    return ((HeartRateSample) obj).getTimestamp();
                }
            })).map(new Function() { // from class: id.icapps.savera.activities.charts.HeartRateDailyFragment$$ExternalSyntheticLambda1
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return Integer.valueOf(((HeartRateSample) obj).getHeartRate());
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            }).orElse(-1)).intValue();
        }
        return new HeartRateData(samples, restingHeartRate);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.hrLineChart.invalidate();
    }

    private void setupChart() {
        this.hrLineChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.hrLineChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.hrLineChart.getDescription().setEnabled(false);
        XAxis x = this.hrLineChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setAxisMinimum(0.0f);
        x.setAxisMaximum(86400.0f);
        YAxis y = this.hrLineChart.getAxisLeft();
        y.setDrawGridLines(false);
        y.setDrawTopYLabelEntry(true);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setEnabled(true);
        y.setAxisMaximum(HeartRateUtils.getInstance().getMaxHeartRate());
        y.setAxisMinimum(HeartRateUtils.getInstance().getMinHeartRate());
        YAxis yAxisRight = this.hrLineChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawLabels(true);
        yAxisRight.setDrawTopYLabelEntry(true);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
        yAxisRight.setAxisMaximum(HeartRateUtils.getInstance().getMaxHeartRate());
        yAxisRight.setAxisMinimum(HeartRateUtils.getInstance().getMinHeartRate());
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(1);
        LegendEntry hrEntry = new LegendEntry();
        hrEntry.label = getTitle();
        hrEntry.formColor = this.HEARTRATE_COLOR;
        legendEntries.add(hrEntry);
        if (GBApplication.getPrefs().getBoolean("charts_show_average", true)) {
            LegendEntry hrAverageEntry = new LegendEntry();
            hrAverageEntry.label = getString(C1661R.string.hr_average);
            hrAverageEntry.formColor = SupportMenu.CATEGORY_MASK;
            legendEntries.add(hrAverageEntry);
        }
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        chart.getLegend().setWordWrapEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(HeartRateData data) {
        HeartRateUtils heartRateUtilsInstance;
        HeartRateUtils heartRateUtilsInstance2 = HeartRateUtils.getInstance();
        TimestampTranslation tsTranslation = new TimestampTranslation();
        List<Entry> lineEntries = new ArrayList<>();
        List<? extends ActivitySample> samples = data.samples;
        int average = 0;
        int minimum = 0;
        int maximum = 0;
        int sum = 0;
        int n = 0;
        int lastHrSampleIndex = -1;
        int i = 0;
        while (i < samples.size()) {
            ActivitySample sample = samples.get(i);
            int ts = tsTranslation.shorten(sample.getTimestamp());
            List<? extends ActivitySample> samples2 = samples;
            if (sample.getKind() == ActivityKind.NOT_WORN || !heartRateUtilsInstance2.isValidHeartRateValue(sample.getHeartRate())) {
                heartRateUtilsInstance = heartRateUtilsInstance2;
            } else {
                if (lastHrSampleIndex <= -1 || ts - lastHrSampleIndex <= 18000) {
                    heartRateUtilsInstance = heartRateUtilsInstance2;
                } else {
                    heartRateUtilsInstance = heartRateUtilsInstance2;
                    lineEntries.add(new Entry(lastHrSampleIndex + 1, 0.0f));
                    lineEntries.add(new Entry(ts - 1, 0.0f));
                }
                lineEntries.add(new Entry(ts, sample.getHeartRate()));
                lastHrSampleIndex = ts;
            }
            if (sample.getHeartRate() > 0) {
                n++;
                sum += sample.getHeartRate();
                if (sample.getHeartRate() > maximum) {
                    maximum = sample.getHeartRate();
                }
                if (minimum == 0 || sample.getHeartRate() < minimum) {
                    minimum = sample.getHeartRate();
                }
            }
            i++;
            samples = samples2;
            heartRateUtilsInstance2 = heartRateUtilsInstance;
        }
        LineDataSet dataSet = new LineDataSet(lineEntries, "Heart Rate");
        dataSet.setLineWidth(1.5f);
        dataSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        dataSet.setCubicIntensity(0.1f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(true);
        dataSet.setAxisDependency(YAxis.AxisDependency.RIGHT);
        dataSet.setColor(this.HEARTRATE_COLOR);
        dataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        if (n > 0 && sum > 0) {
            average = sum / n;
        }
        this.hrAverage.setText(average > 0 ? getString(C1661R.string.bpm_value_unit, Integer.valueOf(average)) : "-");
        this.hrMinimum.setText(minimum > 0 ? getString(C1661R.string.bpm_value_unit, Integer.valueOf(minimum)) : "-");
        this.hrMaximum.setText(maximum > 0 ? getString(C1661R.string.bpm_value_unit, Integer.valueOf(maximum)) : "-");
        this.hrResting.setText(data.restingHeartRate > 0 ? getString(C1661R.string.bpm_value_unit, Integer.valueOf(data.restingHeartRate)) : "-");
        if (minimum > 0) {
            this.hrLineChart.getAxisLeft().setAxisMinimum(Math.max(minimum - 30, 0));
            this.hrLineChart.getAxisRight().setAxisMinimum(Math.max(minimum - 30, 0));
        }
        if (maximum > 0) {
            this.hrLineChart.getAxisLeft().setAxisMaximum(maximum + 30);
            this.hrLineChart.getAxisRight().setAxisMaximum(maximum + 30);
        }
        this.hrLineChart.getXAxis().setValueFormatter(new SampleXLabelFormatter(tsTranslation, "HH:mm"));
        this.hrLineChart.setData(new LineData(dataSet));
        this.hrLineChart.getAxisLeft().removeAllLimitLines();
        if (GBApplication.getPrefs().getBoolean("charts_show_average", true)) {
            LimitLine averageLine = new LimitLine(average);
            averageLine.setLineWidth(1.5f);
            averageLine.enableDashedLine(15.0f, 10.0f, 0.0f);
            averageLine.setLineColor(SupportMenu.CATEGORY_MASK);
            this.hrLineChart.getAxisLeft().addLimitLine(averageLine);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class HeartRateData extends ChartsData {
        public int restingHeartRate;
        public List<? extends ActivitySample> samples;

        protected HeartRateData(List<? extends ActivitySample> samples, int restingHeartRate) {
            this.samples = samples;
            this.restingHeartRate = restingHeartRate;
        }
    }
}
