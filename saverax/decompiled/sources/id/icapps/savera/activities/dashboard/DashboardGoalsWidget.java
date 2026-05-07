package id.icapps.savera.activities.dashboard;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.util.Prefs;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DashboardGoalsWidget extends AbstractDashboardWidget {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardGoalsWidget.class);
    private ImageView goalsChart;
    private View goalsView;

    public static DashboardGoalsWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardGoalsWidget fragment = new DashboardGoalsWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.goalsView = inflater.inflate(C1661R.layout.dashboard_widget_goals, container, false);
        this.goalsChart = (ImageView) this.goalsView.findViewById(C1661R.id.dashboard_goals_chart);
        TextView legend = (TextView) this.goalsView.findViewById(C1661R.id.dashboard_goals_legend);
        SpannableString l_steps = new SpannableString("■ " + getString(C1661R.string.steps));
        l_steps.setSpan(new ForegroundColorSpan(this.color_activity), 0, 1, 33);
        SpannableString l_distance = new SpannableString("■ " + getString(C1661R.string.distance));
        l_distance.setSpan(new ForegroundColorSpan(this.color_distance), 0, 1, 33);
        SpannableString l_active_time = new SpannableString("■ " + getString(C1661R.string.activity_list_summary_active_time));
        l_active_time.setSpan(new ForegroundColorSpan(this.color_active_time), 0, 1, 33);
        SpannableString l_sleep = new SpannableString("■ " + getString(C1661R.string.menuitem_sleep));
        l_sleep.setSpan(new ForegroundColorSpan(this.color_light_sleep), 0, 1, 33);
        SpannableStringBuilder legendBuilder = new SpannableStringBuilder();
        legend.setText(legendBuilder.append((CharSequence) l_steps).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_distance).append((CharSequence) StringUtils.f882LF).append((CharSequence) l_active_time).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_sleep));
        Prefs prefs = GBApplication.getPrefs();
        legend.setVisibility(prefs.getBoolean("dashboard_widget_goals_legend", true) ? 0 : 8);
        return this.goalsView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.goalsChart != null) {
            fillData();
        }
    }

    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    protected void fillData() {
        if (this.goalsView == null) {
            return;
        }
        this.goalsView.post(new Runnable() { // from class: id.icapps.savera.activities.dashboard.DashboardGoalsWidget.1
            @Override // java.lang.Runnable
            public void run() {
                FillDataAsyncTask myAsyncTask = new FillDataAsyncTask();
                myAsyncTask.execute(new Void[0]);
            }
        });
    }

    /* loaded from: classes12.dex */
    private class FillDataAsyncTask extends AsyncTask<Void, Void, Void> {
        private Bitmap goalsBitmap;

        private FillDataAsyncTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... params) {
            long nanoStart = System.nanoTime();
            int width = Resources.getSystem().getDisplayMetrics().widthPixels;
            int barWidth = Math.round(width * 0.04f);
            int barMargin = (int) Math.ceil(barWidth / 2.0f);
            this.goalsBitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(this.goalsBitmap);
            Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(barWidth * 0.75f);
            paint.setColor(DashboardGoalsWidget.this.color_unknown);
            canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 270.0f, 360.0f, false, paint);
            paint.setStrokeWidth(barWidth);
            paint.setColor(DashboardGoalsWidget.this.color_activity);
            canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 270.0f, DashboardGoalsWidget.this.dashboardData.getStepsGoalFactor() * 360.0f, false, paint);
            int barMargin2 = (int) (barMargin + (barWidth * 1.5d));
            paint.setStrokeWidth(barWidth * 0.75f);
            paint.setColor(DashboardGoalsWidget.this.color_unknown);
            canvas.drawArc(barMargin2, barMargin2, width - barMargin2, width - barMargin2, 270.0f, 360.0f, false, paint);
            paint.setStrokeWidth(barWidth);
            paint.setColor(DashboardGoalsWidget.this.color_distance);
            canvas.drawArc(barMargin2, barMargin2, width - barMargin2, width - barMargin2, 270.0f, DashboardGoalsWidget.this.dashboardData.getDistanceGoalFactor() * 360.0f, false, paint);
            int barMargin3 = (int) (barMargin2 + (barWidth * 1.5d));
            paint.setStrokeWidth(barWidth * 0.75f);
            paint.setColor(DashboardGoalsWidget.this.color_unknown);
            canvas.drawArc(barMargin3, barMargin3, width - barMargin3, width - barMargin3, 270.0f, 360.0f, false, paint);
            paint.setStrokeWidth(barWidth);
            paint.setColor(DashboardGoalsWidget.this.color_active_time);
            canvas.drawArc(barMargin3, barMargin3, width - barMargin3, width - barMargin3, 270.0f, DashboardGoalsWidget.this.dashboardData.getActiveMinutesGoalFactor() * 360.0f, false, paint);
            int barMargin4 = (int) (barMargin3 + (barWidth * 1.5d));
            paint.setStrokeWidth(barWidth * 0.75f);
            paint.setColor(DashboardGoalsWidget.this.color_unknown);
            canvas.drawArc(barMargin4, barMargin4, width - barMargin4, width - barMargin4, 270.0f, 360.0f, false, paint);
            paint.setStrokeWidth(barWidth);
            paint.setColor(DashboardGoalsWidget.this.color_light_sleep);
            canvas.drawArc(barMargin4, barMargin4, width - barMargin4, width - barMargin4, 270.0f, DashboardGoalsWidget.this.dashboardData.getSleepMinutesGoalFactor() * 360.0f, false, paint);
            long nanoEnd = System.nanoTime();
            long executionTime = (nanoEnd - nanoStart) / 1000000;
            DashboardGoalsWidget.LOG.debug("fillData for {} took {}ms", DashboardGoalsWidget.this.getClass().getSimpleName(), Long.valueOf(executionTime));
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void unused) {
            super.onPostExecute((FillDataAsyncTask) unused);
            DashboardGoalsWidget.this.goalsChart.setImageBitmap(this.goalsBitmap);
        }
    }
}
