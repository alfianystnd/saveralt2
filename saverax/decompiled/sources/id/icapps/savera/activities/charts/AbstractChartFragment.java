package id.icapps.savera.activities.charts;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.classic.pattern.CallerDataConverter;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.Chart;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBFragment;
import id.icapps.savera.activities.charts.ChartsData;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.DateTimeUtils;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public abstract class AbstractChartFragment<D extends ChartsData> extends AbstractGBFragment {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractChartFragment.class);
    private AsyncTask refreshTask;
    protected final int ANIM_TIME = 250;
    protected final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.charts.AbstractChartFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AbstractChartFragment.this.onReceive(context, intent);
        }
    };
    private boolean mChartDirty = true;
    private final Set<String> mIntentFilterActions = new HashSet();

    @Override // id.icapps.savera.activities.AbstractGBFragment
    public abstract String getTitle();

    protected abstract void init();

    protected abstract D refreshInBackground(ChartsHost chartsHost, DBHandler dBHandler, GBDevice gBDevice);

    protected abstract void renderCharts();

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract void setupLegend(Chart<?> chart);

    protected abstract void updateChartsnUIThread(D d);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractChartFragment(String... intentFilterActions) {
        if (intentFilterActions != null) {
            this.mIntentFilterActions.addAll(Arrays.asList(intentFilterActions));
        }
        this.mIntentFilterActions.add(ChartsHost.DATE_NEXT_DAY);
        this.mIntentFilterActions.add(ChartsHost.DATE_PREV_DAY);
        this.mIntentFilterActions.add(ChartsHost.DATE_NEXT_WEEK);
        this.mIntentFilterActions.add(ChartsHost.DATE_PREV_WEEK);
        this.mIntentFilterActions.add(ChartsHost.DATE_NEXT_MONTH);
        this.mIntentFilterActions.add(ChartsHost.DATE_PREV_MONTH);
        this.mIntentFilterActions.add(ChartsHost.REFRESH);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init();
        IntentFilter filter = new IntentFilter();
        for (String action : this.mIntentFilterActions) {
            filter.addAction(action);
        }
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(this.mReceiver, filter);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(this.mReceiver);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBFragment
    public void onMadeVisibleInActivity() {
        super.onMadeVisibleInActivity();
        showDateBar(true);
        updateDateInfo(getStartDate(), getEndDate());
        if (this.mChartDirty) {
            refresh();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ChartsHost getChartsHost() {
        return (ChartsHost) requireActivity();
    }

    private void setStartDate(Date date) {
        getChartsHost().setStartDate(date);
    }

    private void setEndDate(Date date) {
        getChartsHost().setEndDate(date);
    }

    public Date getStartDate() {
        return getChartsHost().getStartDate();
    }

    public Date getEndDate() {
        return getChartsHost().getEndDate();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getTSEnd() {
        return toTimestamp(getEndDate());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getTSStart() {
        return toTimestamp(getStartDate());
    }

    protected boolean isSingleDay() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int toTimestamp(Date date) {
        return (int) (date.getTime() / 1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void showDateBar(boolean show) {
        getChartsHost().getDateBar().setVisibility(show ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ChartsHost.REFRESH.equals(action)) {
            refresh();
            return;
        }
        if (ChartsHost.DATE_NEXT_DAY.equals(action)) {
            handleDate(getStartDate(), getEndDate(), 1);
            return;
        }
        if (ChartsHost.DATE_PREV_DAY.equals(action)) {
            handleDate(getStartDate(), getEndDate(), -1);
            return;
        }
        if (ChartsHost.DATE_NEXT_WEEK.equals(action)) {
            handleDate(getStartDate(), getEndDate(), 7);
            return;
        }
        if (ChartsHost.DATE_PREV_WEEK.equals(action)) {
            handleDate(getStartDate(), getEndDate(), -7);
            return;
        }
        if (ChartsHost.DATE_NEXT_MONTH.equals(action)) {
            int time1 = DateTimeUtils.shiftMonths((int) (getStartDate().getTime() / 1000), 1);
            int time2 = DateTimeUtils.shiftMonths((int) (getEndDate().getTime() / 1000), 1);
            Date date1 = DateTimeUtils.shiftByDays(new Date(time1 * 1000), 30);
            Date date2 = DateTimeUtils.shiftByDays(new Date(time2 * 1000), 30);
            handleDate(date1, date2, -30);
            return;
        }
        if (ChartsHost.DATE_PREV_MONTH.equals(action)) {
            int time12 = DateTimeUtils.shiftMonths((int) (getStartDate().getTime() / 1000), -1);
            int time22 = DateTimeUtils.shiftMonths((int) (getEndDate().getTime() / 1000), -1);
            Date date12 = DateTimeUtils.shiftByDays(new Date(time12 * 1000), -30);
            Date date22 = DateTimeUtils.shiftByDays(new Date(time22 * 1000), -30);
            handleDate(date12, date22, 30);
        }
    }

    private void handleDate(Date startDate, Date endDate, Integer offset) {
        if (isVisibleInActivity()) {
            if (!shiftDates(startDate, endDate, offset.intValue())) {
                return;
            } else {
                updateDateInfo(getStartDate(), getEndDate());
            }
        }
        refreshIfVisible();
    }

    private void refreshIfVisible() {
        if (isVisibleInActivity()) {
            refresh();
        } else {
            this.mChartDirty = true;
        }
    }

    private boolean shiftDates(Date startDate, Date endDate, int offset) {
        Date newStart = DateTimeUtils.shiftByDays(startDate, offset);
        Date newEnd = DateTimeUtils.shiftByDays(endDate, offset);
        Date now = new Date();
        if (newEnd.after(now)) {
            newEnd = now;
            newStart = DateTimeUtils.shiftByDays(now, -1);
        }
        return setDateRange(newStart, newEnd);
    }

    protected void configureChartDefaults(Chart<?> chart) {
        chart.getXAxis().setValueFormatter(new TimestampValueFormatter());
        chart.getDescription().setText("");
        chart.setNoDataText(getString(C1661R.string.chart_no_data_synchronize));
        chart.setHighlightPerTapEnabled(false);
        chart.setTouchEnabled(true);
        setupLegend(chart);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void configureBarLineChartDefaults(BarLineChartBase<?> chart) {
        configureChartDefaults(chart);
        if (chart instanceof BarChart) {
            ((BarChart) chart).setFitBars(true);
        }
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setDrawGridBackground(false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void refresh() {
        LOG.info("Refreshing data for {} from {} to {}", getTitle(), this.sdf.format(getStartDate()), this.sdf.format(getEndDate()));
        ChartsHost chartsHost = getChartsHost();
        if (chartsHost != null && chartsHost.getDevice() != null) {
            this.mChartDirty = false;
            if (this.refreshTask != null && this.refreshTask.getStatus() != AsyncTask.Status.FINISHED) {
                this.refreshTask.cancel(true);
            }
            this.refreshTask = createRefreshTask("Visualizing data", getActivity()).execute(new Object[0]);
        }
    }

    private AbstractChartFragment<D>.RefreshTask createRefreshTask(String task, Context context) {
        return new RefreshTask(task, context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public final class RefreshTask extends DBAccess {
        private D chartsData;

        public RefreshTask(String task, Context context) {
            super(task, context);
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler dBHandler) {
            ChartsHost chartsHost = AbstractChartFragment.this.getChartsHost();
            if (chartsHost != null) {
                this.chartsData = (D) AbstractChartFragment.this.refreshInBackground(chartsHost, dBHandler, chartsHost.getDevice());
            } else {
                cancel(true);
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            super.onPostExecute(o);
            FragmentActivity activity = AbstractChartFragment.this.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                AbstractChartFragment.LOG.info("Not rendering charts because activity is not available anymore");
            } else {
                AbstractChartFragment.this.updateChartsnUIThread(this.chartsData);
                AbstractChartFragment.this.renderCharts();
            }
        }
    }

    private boolean setDateRange(Date from, Date to) {
        if (from.compareTo(to) > 0) {
            throw new IllegalArgumentException("Bad date range: " + from + CallerDataConverter.DEFAULT_RANGE_DELIMITER + to);
        }
        Date now = new Date();
        if (to.after(now) || to.getTime() / AbstractComponentTracker.LINGERING_TIMEOUT == getEndDate().getTime() / AbstractComponentTracker.LINGERING_TIMEOUT) {
            return false;
        }
        setStartDate(from);
        setEndDate(to);
        return true;
    }

    private void updateDateInfo(Date from, Date to) {
        if (isSingleDay() || from.equals(to)) {
            getChartsHost().setDateInfo(DateTimeUtils.formatDate(to, 2));
        } else {
            getChartsHost().setDateInfo(DateTimeUtils.formatDateRange(from, to, 2));
        }
    }
}
