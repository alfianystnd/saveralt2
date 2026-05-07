package id.icapps.savera.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.ChartData;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.charts.DefaultChartsData;
import id.icapps.savera.activities.charts.TimestampTranslation;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.BatteryLevel;
import id.icapps.savera.entities.BatteryLevelDao;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class BatteryInfoChartFragment extends AbstractGBFragment {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BatteryInfoChartFragment.class);
    protected int BACKGROUND_COLOR;
    protected String BATTERY_LABEL;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int LEGEND_TEXT_COLOR;
    private int batteryIndex;
    private int endTime;
    private GBDevice gbDevice;
    private LineChart mChart;
    private int startTime;

    public void setDateAndGetData(GBDevice gbDevice, int batteryIndex, long startTime, long endTime) {
        this.startTime = (int) startTime;
        this.endTime = (int) endTime;
        this.gbDevice = gbDevice;
        this.batteryIndex = batteryIndex;
        try {
            createRefreshTask("Visualizing data", getActivity()).execute(new Object[0]);
        } catch (Exception e) {
            LOG.debug("Unable to fill charts data right now:", (Throwable) e);
        }
    }

    protected RefreshTask createRefreshTask(String task, Context context) {
        return new RefreshTask(task, context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DefaultBatteryChartsData fill_dcd(List<? extends BatteryLevel> samples) {
        TimestampTranslation tsTranslation = new TimestampTranslation();
        List<Entry> entries = new ArrayList<>();
        int firstTs = 0;
        for (BatteryLevel sample : samples) {
            entries.add(new Entry(tsTranslation.shorten(sample.getTimestamp()), sample.getLevel()));
            if (firstTs == 0) {
                firstTs = sample.getTimestamp();
            }
        }
        LineDataSet dataSet = new LineDataSet(entries, this.BATTERY_LABEL);
        dataSet.setLineWidth(2.2f);
        dataSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        dataSet.setCubicIntensity(0.1f);
        dataSet.setDrawCircles(false);
        dataSet.setCircleRadius(2.0f);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(this.CHART_TEXT_COLOR);
        dataSet.setHighlightEnabled(true);
        dataSet.setHighlightEnabled(true);
        LineData lineData = new LineData(dataSet);
        return new DefaultBatteryChartsData(lineData, new customFormatter(tsTranslation), firstTs);
    }

    private void init() {
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        int textColor = GBApplication.getTextColor(getContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
        this.BATTERY_LABEL = getString(C1661R.string.battery_level);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        init();
        View rootView = inflater.inflate(C1661R.layout.fragment_charts, container, false);
        this.mChart = (LineChart) rootView.findViewById(C1661R.id.activitysleepchart);
        if (this.gbDevice != null) {
            setupChart();
            createRefreshTask("Visualizing data", getActivity()).execute(new Object[0]);
        }
        return rootView;
    }

    @Override // id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return "";
    }

    private void setupChart() {
        this.LEGEND_TEXT_COLOR = GBApplication.getTextColor(getContext());
        this.mChart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        this.mChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.mChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        this.mChart.setTouchEnabled(true);
        this.mChart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        this.mChart.getDescription().setEnabled(false);
        XAxis x = this.mChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        this.mChart.getXAxis().setSpaceMin(0.5f);
        x.setLabelCount(3);
        x.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisLeft = this.mChart.getAxisLeft();
        yAxisLeft.setAxisMaximum(100.0f);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisRight = this.mChart.getAxisRight();
        yAxisRight.setAxisMaximum(100.0f);
        yAxisRight.setAxisMinimum(0.0f);
        yAxisRight.setEnabled(true);
        yAxisRight.setTextColor(this.CHART_TEXT_COLOR);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<? extends BatteryLevel> getBatteryLevels(DBHandler db, GBDevice device, int batteryIndex, int tsFrom, int tsTo) {
        BatteryLevelDao batteryLevelDao = db.getDaoSession().getBatteryLevelDao();
        Device dbDevice = DBHelper.findDevice(device, db.getDaoSession());
        QueryBuilder<BatteryLevel> qb = batteryLevelDao.queryBuilder();
        qb.where(BatteryLevelDao.Properties.DeviceId.m411eq(dbDevice.getId()), new WhereCondition[0]).orderAsc(BatteryLevelDao.Properties.Timestamp);
        qb.where(BatteryLevelDao.Properties.BatteryIndex.m411eq(Integer.valueOf(batteryIndex)), new WhereCondition[0]);
        qb.where(BatteryLevelDao.Properties.Timestamp.m413gt(Integer.valueOf(tsFrom)), new WhereCondition[0]);
        qb.where(BatteryLevelDao.Properties.Timestamp.m417lt(Integer.valueOf(tsTo)), new WhereCondition[0]);
        List<BatteryLevel> levels = new ArrayList<>();
        levels.addAll(qb.build().list());
        return levels;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static class customFormatter extends ValueFormatter {
        SimpleDateFormat annotationDateFormat = new SimpleDateFormat("dd.MM HH:mm");
        Calendar cal = GregorianCalendar.getInstance();
        private final TimestampTranslation tsTranslation;

        public customFormatter(TimestampTranslation tsTranslation) {
            this.tsTranslation = tsTranslation;
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter
        public String getFormattedValue(float value) {
            this.cal.clear();
            int ts = (int) value;
            this.cal.setTimeInMillis(this.tsTranslation.toOriginalValue(ts) * 1000);
            Date date = this.cal.getTime();
            return this.annotationDateFormat.format(date);
        }
    }

    /* loaded from: classes5.dex */
    public class RefreshTask extends DBAccess {
        public RefreshTask(String task, Context context) {
            super(task, context);
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler handler) {
            List<? extends BatteryLevel> samples = BatteryInfoChartFragment.this.getBatteryLevels(handler, BatteryInfoChartFragment.this.gbDevice, BatteryInfoChartFragment.this.batteryIndex, BatteryInfoChartFragment.this.startTime, BatteryInfoChartFragment.this.endTime);
            DefaultBatteryChartsData dcd = null;
            try {
                dcd = BatteryInfoChartFragment.this.fill_dcd(samples);
            } catch (Exception e) {
                BatteryInfoChartFragment.LOG.debug("Unable to get charts data right now:", (Throwable) e);
            }
            if (dcd != null && BatteryInfoChartFragment.this.mChart != null) {
                BatteryInfoChartFragment.this.mChart.setTouchEnabled(true);
                BatteryInfoChartFragment.this.mChart.setMarker(new batteryValuesAndDateMarker(getContext(), C1661R.layout.custom_chart_marker, dcd.firstTs));
                BatteryInfoChartFragment.this.mChart.getXAxis().setValueFormatter(dcd.getXValueFormatter());
                BatteryInfoChartFragment.this.mChart.setData((LineData) dcd.getData());
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            BatteryInfoChartFragment.this.mChart.invalidate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public class DefaultBatteryChartsData extends DefaultChartsData {
        public int firstTs;

        public DefaultBatteryChartsData(ChartData data, ValueFormatter xValueFormatter, int ts) {
            super(data, xValueFormatter);
            this.firstTs = ts;
        }
    }

    /* loaded from: classes5.dex */
    public class batteryValuesAndDateMarker extends MarkerView {
        private TextView bottom_text;
        private int firstTs;
        customFormatter formatter;
        private MPPointF mOffset;
        private TextView top_text;

        public batteryValuesAndDateMarker(Context context, int layoutResource, int ts) {
            super(context, layoutResource);
            TimestampTranslation tsTranslation = new TimestampTranslation();
            this.formatter = new customFormatter(tsTranslation);
            this.top_text = (TextView) findViewById(C1661R.id.chart_marker_item_top);
            this.bottom_text = (TextView) findViewById(C1661R.id.chart_marker_item_bottom);
            this.firstTs = ts;
        }

        @Override // com.github.mikephil.charting.components.MarkerView, com.github.mikephil.charting.components.IMarker
        public void refreshContent(Entry e, Highlight highlight) {
            this.top_text.setText(String.format("%1s%%", Integer.valueOf((int) e.getY())));
            this.bottom_text.setText(this.formatter.getFormattedValue(e.getX() + this.firstTs));
            super.refreshContent(e, highlight);
        }

        @Override // com.github.mikephil.charting.components.MarkerView, com.github.mikephil.charting.components.IMarker
        public MPPointF getOffset() {
            if (this.mOffset == null) {
                this.mOffset = new MPPointF((-(getWidth() / 2)) + 20, (-getHeight()) - 10);
            }
            return this.mOffset;
        }
    }
}
