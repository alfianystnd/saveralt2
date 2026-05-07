package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import id.icapps.savera.C1661R;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivityUser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class SpeedZonesFragment extends AbstractActivityChartFragment<ChartsData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) SpeedZonesFragment.class);
    private HorizontalBarChart mStatsChart;

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected ChartsData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        List<? extends ActivitySample> samples = getSamples(db, device);
        MySpeedZonesData mySpeedZonesData = refreshStats(samples);
        return new MyChartsData(mySpeedZonesData);
    }

    private MySpeedZonesData refreshStats(List<? extends ActivitySample> samples) {
        ActivityAnalysis analysis = new ActivityAnalysis();
        analysis.calculateActivityAmounts(samples);
        BarData data = new BarData();
        data.setValueTextColor(this.CHART_TEXT_COLOR);
        List<BarEntry> entries = new ArrayList<>();
        new ActivityUser();
        for (Map.Entry<Integer, Long> entry : analysis.stats.entrySet()) {
            entries.add(new BarEntry(entry.getKey().intValue(), (float) (entry.getValue().longValue() / 60)));
        }
        BarDataSet set = new BarDataSet(entries, "");
        set.setValueTextColor(this.CHART_TEXT_COLOR);
        set.setColors(getColorFor(ActivityKind.ACTIVITY).intValue());
        data.addDataSet(set);
        return new MySpeedZonesData(data);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void updateChartsnUIThread(ChartsData chartsData) {
        MyChartsData mcd = (MyChartsData) chartsData;
        this.mStatsChart.setData(mcd.getChartsData().getBarData());
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.stats_title);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_statschart, container, false);
        this.mStatsChart = (HorizontalBarChart) rootView.findViewById(C1661R.id.statschart);
        setupStatsChart();
        refresh();
        return rootView;
    }

    private void setupStatsChart() {
        this.mStatsChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mStatsChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mStatsChart.setNoDataText("");
        this.mStatsChart.getLegend().setEnabled(false);
        this.mStatsChart.setTouchEnabled(false);
        this.mStatsChart.getDescription().setText("");
        XAxis right = this.mStatsChart.getXAxis();
        right.setTextColor(this.CHART_TEXT_COLOR);
        YAxis bottom = this.mStatsChart.getAxisRight();
        bottom.setTextColor(this.CHART_TEXT_COLOR);
        bottom.setGranularity(1.0f);
        YAxis top = this.mStatsChart.getAxisLeft();
        top.setTextColor(this.CHART_TEXT_COLOR);
        top.setGranularity(1.0f);
    }

    @Override // id.icapps.savera.activities.charts.AbstractActivityChartFragment
    protected List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        return super.getAllSamples(db, device, tsFrom, tsTo);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
        chart.getLegend().setEnabled(false);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.mStatsChart.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class MySpeedZonesData extends ChartsData {
        private final BarData barData;

        MySpeedZonesData(BarData barData) {
            this.barData = barData;
        }

        BarData getBarData() {
            return this.barData;
        }
    }

    /* loaded from: classes15.dex */
    private static class MyChartsData extends ChartsData {
        private final MySpeedZonesData chartsData;

        MyChartsData(MySpeedZonesData chartsData) {
            this.chartsData = chartsData;
        }

        MySpeedZonesData getChartsData() {
            return this.chartsData;
        }
    }
}
