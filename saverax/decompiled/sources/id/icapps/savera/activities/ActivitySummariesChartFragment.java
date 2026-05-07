package id.icapps.savera.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.ActivitySummariesChartFragment;
import id.icapps.savera.activities.charts.AbstractActivityChartFragment;
import id.icapps.savera.activities.charts.ChartsData;
import id.icapps.savera.activities.charts.ChartsHost;
import id.icapps.savera.activities.charts.DefaultChartsData;
import id.icapps.savera.activities.charts.SampleXLabelFormatter;
import id.icapps.savera.activities.charts.TimestampTranslation;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.ActivitySample;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes5.dex */
public class ActivitySummariesChartFragment extends AbstractActivityChartFragment<ChartsData> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummariesChartFragment.class);
    private int endTime;
    private GBDevice gbDevice;
    private LineChart mChart;
    private int startTime;
    private File trackFile;
    private View view;

    public void setDateAndGetData(File trackFile, GBDevice gbDevice, long startTime, long endTime) {
        this.trackFile = trackFile;
        this.startTime = (int) startTime;
        this.endTime = (int) endTime;
        this.gbDevice = gbDevice;
        if (this.view != null) {
            createLocalRefreshTask("getting hr and activity", getActivity()).execute(new Object[0]);
        }
    }

    protected RefreshTask createLocalRefreshTask(String task, Context context) {
        return new RefreshTask(task, context);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_charts, container, false);
        this.mChart = (LineChart) rootView.findViewById(C1661R.id.activitysleepchart);
        return rootView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init();
        this.view = view;
        if (this.trackFile != null || this.gbDevice != null) {
            setupChart();
            createLocalRefreshTask("getting hr and activity", getActivity()).execute(new Object[0]);
        }
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return "";
    }

    private void setupChart() {
        this.mChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.mChart);
        XAxis x = this.mChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis y = this.mChart.getAxisLeft();
        y.setDrawGridLines(false);
        y.setAxisMaximum(1.0f);
        y.setAxisMinimum(0.0f);
        y.setDrawTopYLabelEntry(false);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setEnabled(true);
        YAxis yAxisRight = this.mChart.getAxisRight();
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setEnabled(supportsHeartrate(this.gbDevice));
        yAxisRight.setDrawLabels(true);
        yAxisRight.setDrawTopYLabelEntry(true);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
        yAxisRight.setAxisMaximum(HeartRateUtils.getInstance().getMaxHeartRate());
        yAxisRight.setAxisMinimum(HeartRateUtils.getInstance().getMinHeartRate());
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        return getAllSamples(db, device, tsFrom, tsTo);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void setupLegend(Chart<?> chart) {
        List<LegendEntry> legendEntries = new ArrayList<>(5);
        LegendEntry activityEntry = new LegendEntry();
        activityEntry.label = this.akActivity.label;
        activityEntry.formColor = this.akActivity.color.intValue();
        legendEntries.add(activityEntry);
        if (supportsHeartrate(this.gbDevice)) {
            LegendEntry hrEntry = new LegendEntry();
            hrEntry.label = this.HEARTRATE_LABEL;
            hrEntry.formColor = this.HEARTRATE_COLOR;
            legendEntries.add(hrEntry);
        }
        chart.getLegend().setCustom(legendEntries);
        chart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        chart.getLegend().setWordWrapEnabled(true);
        chart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected ChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        return null;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected Entry createLineEntry(float value, int xValue) {
        return new Entry(xValue, value);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void updateChartsnUIThread(ChartsData chartsData) {
    }

    /* loaded from: classes5.dex */
    public class RefreshTask extends DBAccess {
        public RefreshTask(String task, Context context) {
            super(task, context);
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler handler) {
            DefaultChartsData<?> dcd;
            DefaultChartsData<?> activitySamplesData = buildChartFromSamples(handler);
            if (ActivitySummariesChartFragment.this.trackFile != null) {
                List<ActivityPoint> activityPoints = (List) Collection.EL.stream(ActivitySummariesGpsFragment.getActivityPoints(ActivitySummariesChartFragment.this.trackFile)).filter(new Predicate() { // from class: id.icapps.savera.activities.ActivitySummariesChartFragment$RefreshTask$$ExternalSyntheticLambda0
                    @Override // java.util.function.Predicate
                    public /* synthetic */ Predicate and(Predicate predicate) {
                        return Predicate$CC.$default$and(this, predicate);
                    }

                    @Override // java.util.function.Predicate
                    public /* synthetic */ Predicate negate() {
                        return Predicate$CC.$default$negate(this);
                    }

                    @Override // java.util.function.Predicate
                    /* renamed from: or */
                    public /* synthetic */ Predicate mo298or(Predicate predicate) {
                        return Predicate$CC.$default$or(this, predicate);
                    }

                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        return ActivitySummariesChartFragment.RefreshTask.lambda$doInBackground$0((ActivityPoint) obj);
                    }
                }).collect(Collectors.toList());
                if (!activityPoints.isEmpty()) {
                    dcd = buildHeartRateChart(activityPoints, activitySamplesData);
                } else {
                    dcd = activitySamplesData;
                }
            } else {
                dcd = activitySamplesData;
            }
            if (dcd != null) {
                ActivitySummariesChartFragment.this.mChart.setData(null);
                ActivitySummariesChartFragment.this.mChart.getXAxis().setValueFormatter(dcd.getXValueFormatter());
                ActivitySummariesChartFragment.this.mChart.setData(dcd.getData());
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$doInBackground$0(ActivityPoint ap) {
            return ap.getHeartRate() > 0;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            ActivitySummariesChartFragment.this.mChart.invalidate();
        }

        private DefaultChartsData<LineData> buildChartFromSamples(DBHandler handler) {
            List<? extends ActivitySample> samples = ActivitySummariesChartFragment.this.getAllSamples(handler, ActivitySummariesChartFragment.this.gbDevice, ActivitySummariesChartFragment.this.startTime, ActivitySummariesChartFragment.this.endTime);
            try {
                return ActivitySummariesChartFragment.this.refresh(ActivitySummariesChartFragment.this.gbDevice, samples);
            } catch (Exception e) {
                ActivitySummariesChartFragment.LOG.error("Unable to get charts data right now", (Throwable) e);
                return null;
            }
        }

        private DefaultChartsData<LineData> buildHeartRateChart(List<ActivityPoint> activityPoints, DefaultChartsData<LineData> activitySamplesData) {
            TimestampTranslation tsTranslation;
            if (activitySamplesData != null) {
                ValueFormatter xValueFormatter = activitySamplesData.getXValueFormatter();
                if (!(xValueFormatter instanceof SampleXLabelFormatter)) {
                    ActivitySummariesChartFragment.LOG.error("Unable to get TimestampTranslation from x value formatter - class changed?");
                    tsTranslation = new TimestampTranslation();
                } else {
                    tsTranslation = ((SampleXLabelFormatter) xValueFormatter).getTsTranslation();
                }
            } else {
                tsTranslation = new TimestampTranslation();
            }
            List<Entry> heartRateEntries = new ArrayList<>(activityPoints.size());
            int lastHrSampleTs = -1;
            for (ActivityPoint activityPoint : activityPoints) {
                int ts = tsTranslation.shorten((int) (activityPoint.getTime().getTime() / 1000));
                if (lastHrSampleTs > -1 && ts - lastHrSampleTs > 18000) {
                    heartRateEntries.add(ActivitySummariesChartFragment.this.createLineEntry(0.0f, lastHrSampleTs + 1));
                    heartRateEntries.add(ActivitySummariesChartFragment.this.createLineEntry(0.0f, ts - 1));
                }
                heartRateEntries.add(ActivitySummariesChartFragment.this.createLineEntry(activityPoint.getHeartRate(), ts));
                lastHrSampleTs = ts;
            }
            LineDataSet heartRateSet = ActivitySummariesChartFragment.this.createHeartrateSet(heartRateEntries, "Heart Rate");
            if (activitySamplesData != null) {
                LineData data = activitySamplesData.getData();
                List<T> dataSets = data.getDataSets();
                for (T dataSet : dataSets) {
                    if ("Heart Rate".equals(dataSet.getLabel())) {
                        dataSets.remove(dataSet);
                        dataSets.add(heartRateSet);
                        return activitySamplesData;
                    }
                }
                return activitySamplesData;
            }
            LineData lineData = new LineData((List<ILineDataSet>) Collections.singletonList(heartRateSet));
            return new DefaultChartsData<>(lineData, new SampleXLabelFormatter(tsTranslation, "HH:mm"));
        }
    }
}
