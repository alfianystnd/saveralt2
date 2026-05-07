package id.icapps.savera.activities.charts;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import id.icapps.savera.util.dialogs.MaterialDialogFragment;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivityListingDashboard extends MaterialDialogFragment {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivityListingDashboard.class);
    GBDevice gbDevice;
    ActivityListingAdapter stepListAdapter;
    ActivitySession stepSessionsSummary;
    private int timeFrom;
    private int timeTo;

    public static ActivityListingDashboard newInstance(int timestamp, GBDevice device) {
        ActivityListingDashboard frag = new ActivityListingDashboard();
        Bundle args = new Bundle();
        args.putInt("time", timestamp);
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        frag.setArguments(args);
        return frag;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(C1661R.layout.activity_list_total_dashboard, container);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int time = getArguments().getInt("time", 1);
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(time * 1000);
        day.set(11, 23);
        day.set(12, 59);
        day.set(13, 59);
        this.timeTo = (int) (day.getTimeInMillis() / 1000);
        this.gbDevice = (GBDevice) getArguments().getParcelable(GBDevice.EXTRA_DEVICE);
        if (this.gbDevice == null) {
            throw new IllegalArgumentException("Must provide a device when invoking this activity");
        }
        this.stepListAdapter = new ActivityListingAdapter(getContext());
        final TextView battery_status_date_from_text = (TextView) getView().findViewById(C1661R.id.battery_status_date_from_text);
        final TextView battery_status_date_to_text = (TextView) getView().findViewById(C1661R.id.battery_status_date_to_text);
        LinearLayout battery_status_date_to_layout = (LinearLayout) getView().findViewById(C1661R.id.battery_status_date_to_layout);
        final SeekBar battery_status_time_span_seekbar = (SeekBar) getView().findViewById(C1661R.id.battery_status_time_span_seekbar);
        boolean activity_list_debug_extra_time_range_value = GBApplication.getPrefs().getPreferences().getBoolean("activity_list_debug_extra_time_range", false);
        if (!activity_list_debug_extra_time_range_value) {
            battery_status_time_span_seekbar.setMax(3);
        }
        final TextView battery_status_time_span_text = (TextView) getView().findViewById(C1661R.id.battery_status_time_span_text);
        battery_status_time_span_seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: id.icapps.savera.activities.charts.ActivityListingDashboard.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                String text;
                switch (i) {
                    case 0:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_day);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftDays(ActivityListingDashboard.this.timeTo, -1);
                        break;
                    case 1:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_week);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftDays(ActivityListingDashboard.this.timeTo, -7);
                        break;
                    case 2:
                        String text2 = ActivityListingDashboard.this.getString(C1661R.string.calendar_two_weeks);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftDays(ActivityListingDashboard.this.timeTo, -14);
                        text = text2;
                        break;
                    case 3:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_month);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftMonths(ActivityListingDashboard.this.timeTo, -1);
                        break;
                    case 4:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_three_months);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftMonths(ActivityListingDashboard.this.timeTo, -3);
                        break;
                    case 5:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_six_months);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftMonths(ActivityListingDashboard.this.timeTo, -6);
                        break;
                    case 6:
                        text = ActivityListingDashboard.this.getString(C1661R.string.calendar_year);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftMonths(ActivityListingDashboard.this.timeTo, -12);
                        break;
                    default:
                        String text3 = ActivityListingDashboard.this.getString(C1661R.string.calendar_two_weeks);
                        ActivityListingDashboard.this.timeFrom = DateTimeUtils.shiftDays(ActivityListingDashboard.this.timeTo, -14);
                        text = text3;
                        break;
                }
                battery_status_time_span_text.setText(text);
                battery_status_date_from_text.setText(DateTimeUtils.formatDate(new Date(ActivityListingDashboard.this.timeFrom * 1000)));
                battery_status_date_to_text.setText(DateTimeUtils.formatDate(new Date(ActivityListingDashboard.this.timeTo * 1000)));
                ActivityListingDashboard.this.createRefreshTask("Visualizing step sessions", ActivityListingDashboard.this.getActivity()).execute(new Object[0]);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        battery_status_date_to_layout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.ActivityListingDashboard.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Calendar currentDate = Calendar.getInstance();
                currentDate.setTimeInMillis(ActivityListingDashboard.this.timeTo * 1000);
                new DatePickerDialog(ActivityListingDashboard.this.getContext(), new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.charts.ActivityListingDashboard.2.1
                    @Override // android.app.DatePickerDialog.OnDateSetListener
                    public void onDateSet(DatePicker view2, int year, int monthOfYear, int dayOfMonth) {
                        Calendar date = Calendar.getInstance();
                        date.set(year, monthOfYear, dayOfMonth);
                        int time2 = (int) (date.getTimeInMillis() / 1000);
                        Calendar day2 = Calendar.getInstance();
                        day2.setTimeInMillis(time2 * 1000);
                        day2.set(11, 23);
                        day2.set(12, 59);
                        day2.set(13, 59);
                        ActivityListingDashboard.this.timeTo = (int) (day2.getTimeInMillis() / 1000);
                        battery_status_date_to_text.setText(DateTimeUtils.formatDate(new Date(ActivityListingDashboard.this.timeTo * 1000)));
                        battery_status_time_span_seekbar.setProgress(0);
                        battery_status_time_span_seekbar.setProgress(1);
                    }
                }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
            }
        });
        battery_status_time_span_seekbar.setProgress(2);
    }

    protected RefreshTask createRefreshTask(String task, Context context) {
        return new RefreshTask(task, context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ActivitySession get_data(GBDevice gbDevice, DBHandler db, int timeFrom, int timeTo) {
        List<? extends ActivitySample> activitySamples = getAllSamples(db, gbDevice, timeFrom, timeTo);
        StepAnalysis stepAnalysis = new StepAnalysis();
        boolean isEmptySummary = false;
        if (activitySamples != null) {
            List<ActivitySession> stepSessions = stepAnalysis.calculateStepSessions(activitySamples);
            if (stepSessions.toArray().length == 0) {
                isEmptySummary = true;
            }
            this.stepSessionsSummary = stepAnalysis.calculateSummary(stepSessions, isEmptySummary);
        }
        return this.stepSessionsSummary;
    }

    SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.getSampleProvider(device, db.getDaoSession());
    }

    protected List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
        return provider.getAllActivitySamples(tsFrom, tsTo);
    }

    void indicate_progress(boolean inProgress) {
        View view = getView();
        if (view == null) {
            return;
        }
        LinearLayout activity_list_dashboard_results_layout = (LinearLayout) view.findViewById(C1661R.id.activity_list_dashboard_results_layout);
        RelativeLayout activity_list_dashboard_loading_layout = (RelativeLayout) view.findViewById(C1661R.id.activity_list_dashboard_loading_layout);
        if (inProgress) {
            activity_list_dashboard_results_layout.setVisibility(8);
            activity_list_dashboard_loading_layout.setVisibility(0);
        } else {
            activity_list_dashboard_results_layout.setVisibility(0);
            activity_list_dashboard_loading_layout.setVisibility(8);
        }
    }

    void populateData(ActivitySession item) {
        View view = getView();
        if (view == null) {
            return;
        }
        TextView stepLabel = (TextView) view.findViewById(C1661R.id.line_layout_step_label);
        TextView stepTotalLabel = (TextView) view.findViewById(C1661R.id.line_layout_total_step_label);
        TextView distanceLabel = (TextView) view.findViewById(C1661R.id.line_layout_distance_label);
        TextView durationLabel = (TextView) view.findViewById(C1661R.id.line_layout_duration_label);
        TextView sessionCountLabel = (TextView) view.findViewById(C1661R.id.line_layout_count_label);
        LinearLayout durationLayout = (LinearLayout) view.findViewById(C1661R.id.line_layout_duration);
        LinearLayout countLayout = (LinearLayout) view.findViewById(C1661R.id.line_layout_count);
        LinearLayout stepsLayout = (LinearLayout) view.findViewById(C1661R.id.line_layout_step);
        LinearLayout stepsTotalLayout = (LinearLayout) view.findViewById(C1661R.id.line_layout_total_step);
        LinearLayout distanceLayout = (LinearLayout) view.findViewById(C1661R.id.line_layout_distance);
        long duration = item.getEndTime().getTime() - item.getStartTime().getTime();
        durationLabel.setText(DateTimeUtils.formatDurationHoursMinutes(duration, TimeUnit.MILLISECONDS));
        sessionCountLabel.setText(String.valueOf(item.getSessionCount()));
        if (item.getDistance() > 0.0f) {
            distanceLabel.setText(FormatUtils.getFormattedDistanceLabel(item.getDistance()));
            distanceLayout.setVisibility(0);
        } else {
            distanceLayout.setVisibility(8);
        }
        if (item.getActiveSteps() > 0) {
            stepLabel.setText(String.valueOf(item.getActiveSteps()));
            stepsLayout.setVisibility(0);
        } else {
            stepsLayout.setVisibility(8);
        }
        if (item.getTotalDaySteps() > 0) {
            stepTotalLabel.setText(String.valueOf(item.getTotalDaySteps()));
            stepsTotalLayout.setVisibility(0);
            countLayout.setVisibility(0);
            durationLayout.setVisibility(0);
            return;
        }
        stepsTotalLayout.setVisibility(8);
        countLayout.setVisibility(8);
        durationLayout.setVisibility(8);
    }

    /* loaded from: classes15.dex */
    public class RefreshTask extends DBAccess {
        public RefreshTask(String task, Context context) {
            super(task, context);
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler db) {
            ActivityListingDashboard.this.stepSessionsSummary = ActivityListingDashboard.this.get_data(ActivityListingDashboard.this.gbDevice, db, ActivityListingDashboard.this.timeFrom, ActivityListingDashboard.this.timeTo);
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            ActivityListingDashboard.this.indicate_progress(true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            super.onPostExecute(o);
            FragmentActivity activity = ActivityListingDashboard.this.getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                ActivityListingDashboard.this.populateData(ActivityListingDashboard.this.stepSessionsSummary);
                ActivityListingDashboard.this.indicate_progress(false);
            } else {
                ActivityListingDashboard.LOG.info("Not filling data because activity is not available anymore");
            }
        }
    }
}
