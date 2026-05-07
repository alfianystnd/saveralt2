package id.icapps.savera.activities.dashboard;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import id.icapps.savera.R;
import id.icapps.savera.activities.DashboardFragment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public abstract class AbstractGaugeWidget extends AbstractDashboardWidget {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractGaugeWidget.class);
    private ImageView gaugeBar;
    protected GaugeDrawer gaugeDrawer;
    private TextView gaugeValue;
    private final int label;
    private final String targetActivityTab;

    protected abstract void draw(DashboardFragment.DashboardData dashboardData);

    protected abstract void populateData(DashboardFragment.DashboardData dashboardData);

    public AbstractGaugeWidget(int label, String targetActivityTab) {
        this.label = label;
        this.targetActivityTab = targetActivityTab;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View fragmentView = inflater.inflate(R.layout.dashboard_widget_generic_gauge, container, false);
        if (this.targetActivityTab != null) {
            onClickOpenChart(fragmentView, this.targetActivityTab, this.label);
        }
        this.gaugeValue = (TextView) fragmentView.findViewById(R.id.gauge_value);
        this.gaugeBar = (ImageView) fragmentView.findViewById(R.id.gauge_bar);
        this.gaugeDrawer = new GaugeDrawer();
        TextView gaugeLabel = (TextView) fragmentView.findViewById(R.id.gauge_label);
        gaugeLabel.setText(this.label);
        fillData();
        return fragmentView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.gaugeValue == null || this.gaugeBar == null) {
            return;
        }
        fillData();
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    protected void fillData() {
        if (this.gaugeBar == null) {
            return;
        }
        this.gaugeBar.post(new Runnable() { // from class: id.icapps.savera.activities.dashboard.AbstractGaugeWidget$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AbstractGaugeWidget.this.m608xe07e4346();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$fillData$0$id-icapps-savera-activities-dashboard-AbstractGaugeWidget, reason: not valid java name */
    public /* synthetic */ void m608xe07e4346() {
        FillDataAsyncTask myAsyncTask = new FillDataAsyncTask();
        myAsyncTask.execute(new Void[0]);
    }

    /* loaded from: classes12.dex */
    private class FillDataAsyncTask extends AsyncTask<Void, Void, Void> {
        private FillDataAsyncTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... params) {
            long nanoStart = System.nanoTime();
            try {
                AbstractGaugeWidget.this.populateData(AbstractGaugeWidget.this.dashboardData);
            } catch (Exception e) {
                AbstractGaugeWidget.LOG.error("fillData for {} failed", AbstractGaugeWidget.this.getClass().getSimpleName(), e);
            }
            long nanoEnd = System.nanoTime();
            long executionTime = (nanoEnd - nanoStart) / 1000000;
            AbstractGaugeWidget.LOG.debug("fillData for {} took {}ms", AbstractGaugeWidget.this.getClass().getSimpleName(), Long.valueOf(executionTime));
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void unused) {
            super.onPostExecute((FillDataAsyncTask) unused);
            try {
                AbstractGaugeWidget.this.draw(AbstractGaugeWidget.this.dashboardData);
            } catch (Exception e) {
                AbstractGaugeWidget.LOG.error("draw for {} failed", AbstractGaugeWidget.this.getClass().getSimpleName(), e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setText(CharSequence text) {
        this.gaugeValue.setText(text);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void drawSimpleGauge(int color, float value) {
        this.gaugeDrawer.drawSimpleGauge(this.gaugeBar, color, value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void drawSegmentedGauge(int[] colors, float[] segments, float value, boolean fadeOutsideDot, boolean gapBetweenSegments) {
        this.gaugeDrawer.drawSegmentedGauge(this.gaugeBar, colors, segments, value, fadeOutsideDot, gapBetweenSegments);
    }
}
