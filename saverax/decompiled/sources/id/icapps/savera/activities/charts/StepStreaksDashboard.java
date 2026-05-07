package id.icapps.savera.activities.charts;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.fragment.app.FragmentActivity;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.dialogs.MaterialDialogFragment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class StepStreaksDashboard extends MaterialDialogFragment {
    private static final String GOAL = "goal";
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) StepStreaksDashboard.class);
    private static final int MIN_YEAR = 2015;
    private static final String PERIOD_CURRENT = "current";
    private static final String PERIOD_TOTALS = "totals";
    private static final String STREAKS = "streaks";
    GBDevice gbDevice;
    int stepsGoal;
    boolean cancelTasks = false;
    boolean backgroundTaskFinished = false;
    private StepsStreaks stepsStreaks = new StepsStreaks();

    public static StepStreaksDashboard newInstance(int goal, GBDevice device) {
        StepStreaksDashboard fragment = new StepStreaksDashboard();
        Bundle args = new Bundle();
        args.putInt(GOAL, goal);
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(C1661R.layout.steps_streaks_dashboard, container);
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        this.cancelTasks = true;
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        this.cancelTasks = true;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (this.backgroundTaskFinished) {
            outState.putParcelable(STREAKS, this.stepsStreaks);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        StepsStreaks streaks;
        super.onViewCreated(view, savedInstanceState);
        this.stepsGoal = getArguments().getInt(GOAL, 0);
        this.gbDevice = (GBDevice) getArguments().getParcelable(GBDevice.EXTRA_DEVICE);
        if (this.gbDevice == null) {
            throw new IllegalArgumentException("Must provide a device when invoking this activity");
        }
        if (savedInstanceState != null && (streaks = (StepsStreaks) savedInstanceState.getParcelable(STREAKS)) != null) {
            this.stepsStreaks = streaks;
            this.backgroundTaskFinished = true;
            this.cancelTasks = true;
            indicate_progress(false);
            populateData();
        }
        createTaskCalculateLatestStepsStreak("Visualizing data current", getActivity(), PERIOD_CURRENT).execute(new Object[0]);
        createTaskCalculateLatestStepsStreak("Visualizing data maximum", getActivity(), PERIOD_TOTALS).execute(new Object[0]);
    }

    void indicate_progress(boolean inProgress) {
        ProgressBar step_streak_dashboard_loading_circle = (ProgressBar) getView().findViewById(C1661R.id.step_streak_dashboard_loading_circle);
        if (inProgress) {
            step_streak_dashboard_loading_circle.setAlpha(0.4f);
        } else {
            step_streak_dashboard_loading_circle.setAlpha(0.0f);
        }
    }

    void populateData() {
        TextView days_total;
        TextView total_total;
        LinearLayout current = (LinearLayout) getView().findViewById(C1661R.id.step_streak_current_layout);
        TextView days_current = (TextView) current.findViewById(C1661R.id.step_streak_days_value);
        TextView average_current = (TextView) current.findViewById(C1661R.id.step_streak_average_value);
        TextView total_current = (TextView) current.findViewById(C1661R.id.step_streak_total_value);
        TextView date_current_value = (TextView) current.findViewById(C1661R.id.step_streak_current_date_value);
        LinearLayout maximum = (LinearLayout) getView().findViewById(C1661R.id.step_streak_maximum_layout);
        TextView days_maximum = (TextView) maximum.findViewById(C1661R.id.step_streak_days_value);
        TextView average_maximum = (TextView) maximum.findViewById(C1661R.id.step_streak_average_value);
        TextView total_maximum = (TextView) maximum.findViewById(C1661R.id.step_streak_total_value);
        TextView date_maximum_value = (TextView) maximum.findViewById(C1661R.id.step_streak_maximum_date_value);
        LinearLayout total = (LinearLayout) getView().findViewById(C1661R.id.step_streak_total_layout);
        TextView days_total2 = (TextView) total.findViewById(C1661R.id.step_streak_days_value);
        TextView days_total_label = (TextView) total.findViewById(C1661R.id.step_streak_days_label);
        TextView total_total2 = (TextView) total.findViewById(C1661R.id.step_streak_total_value);
        TextView date_total_value = (TextView) total.findViewById(C1661R.id.step_streak_total_date_value);
        TextView date_total_label = (TextView) total.findViewById(C1661R.id.step_streak_total_label);
        ImageButton step_streak_share_button = (ImageButton) getView().findViewById(C1661R.id.step_streak_share_button);
        step_streak_share_button.setVisibility(8);
        step_streak_share_button.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.StepStreaksDashboard.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                StepStreaksDashboard.this.take_share_screenshot(StepStreaksDashboard.this.getActivity());
            }
        });
        if (this.stepsStreaks.current.days > 0) {
            current.setVisibility(0);
            days_current.setText(Integer.toString(this.stepsStreaks.current.days));
            average_current.setText(Integer.toString(this.stepsStreaks.current.steps / this.stepsStreaks.current.days));
            total_current.setText(Integer.toString(this.stepsStreaks.current.steps));
            Date startDate = new Date(this.stepsStreaks.current.timestamp * 1000);
            Date endDate = DateTimeUtils.shiftByDays(startDate, this.stepsStreaks.current.days - 1);
            date_current_value.setText(DateTimeUtils.formatDateRange(startDate, endDate));
        }
        if (this.stepsStreaks.maximum.days > 0) {
            maximum.setVisibility(0);
            days_maximum.setText(Integer.toString(this.stepsStreaks.maximum.days));
            average_maximum.setText(Integer.toString(this.stepsStreaks.maximum.steps / this.stepsStreaks.maximum.days));
            total_maximum.setText(Integer.toString(this.stepsStreaks.maximum.steps));
            Date startDate2 = new Date(this.stepsStreaks.maximum.timestamp * 1000);
            Date endDate2 = DateTimeUtils.shiftByDays(startDate2, this.stepsStreaks.maximum.days - 1);
            date_maximum_value.setText(DateTimeUtils.formatDateRange(startDate2, endDate2));
        }
        if (this.stepsStreaks.total.steps > 0 || this.backgroundTaskFinished) {
            step_streak_share_button.setVisibility(0);
            total.setVisibility(0);
            days_total_label.setText(C1661R.string.steps_streaks_achievement_rate);
            if (Build.VERSION.SDK_INT >= 26) {
                days_total_label.setTooltipText(getString(C1661R.string.steps_streaks_total_days_hint_totals));
                days_total = days_total2;
                days_total.setTooltipText(getString(C1661R.string.steps_streaks_total_days_hint_totals));
                date_total_label.setTooltipText(getString(C1661R.string.steps_streaks_total_steps_hint_totals));
            } else {
                days_total = days_total2;
            }
            days_total.setText(String.format("%.1f%%", Double.valueOf(0.0d)));
            if (this.stepsStreaks.total.total_days <= 0) {
                total_total = total_total2;
            } else {
                days_total.setText(String.format("%.1f%%", Float.valueOf((this.stepsStreaks.total.days / this.stepsStreaks.total.total_days) * 100.0f)));
                if (Build.VERSION.SDK_INT >= 26) {
                    total_total = total_total2;
                    total_total.setTooltipText(String.format(getString(C1661R.string.steps_streaks_total_steps_average_hint), Integer.valueOf(this.stepsStreaks.total.steps / this.stepsStreaks.total.total_days)));
                } else {
                    total_total = total_total2;
                }
            }
            if (this.stepsStreaks.total.timestamp <= 0) {
                date_total_value.setVisibility(8);
            } else {
                date_total_value.setVisibility(0);
                date_total_value.setText(String.format(getString(C1661R.string.steps_streaks_since_date), DateTimeUtils.formatDate(new Date(this.stepsStreaks.total.timestamp * 1000))));
            }
            total_total.setText(Integer.toString(this.stepsStreaks.total.steps));
        }
    }

    protected TaskCalculateLatestStepsStreak createTaskCalculateLatestStepsStreak(String taskName, Context context, String period) {
        return new TaskCalculateLatestStepsStreak(taskName, context, period);
    }

    /* loaded from: classes15.dex */
    public class TaskCalculateLatestStepsStreak extends DBAccess {
        String period;

        public TaskCalculateLatestStepsStreak(String taskName, Context context, String period) {
            super(taskName, context);
            this.period = period;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler db) {
            char c;
            String str = this.period;
            switch (str.hashCode()) {
                case -867922513:
                    if (str.equals(StepStreaksDashboard.PERIOD_TOTALS)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1126940025:
                    if (str.equals(StepStreaksDashboard.PERIOD_CURRENT)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    StepStreaksDashboard.this.calculateStreakData(db, StepStreaksDashboard.PERIOD_CURRENT, StepStreaksDashboard.this.gbDevice, StepStreaksDashboard.this.stepsGoal);
                    return;
                case 1:
                    StepStreaksDashboard.this.calculateStreakData(db, StepStreaksDashboard.PERIOD_TOTALS, StepStreaksDashboard.this.gbDevice, StepStreaksDashboard.this.stepsGoal);
                    return;
                default:
                    return;
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            StepStreaksDashboard.this.indicate_progress(true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            super.onPostExecute(o);
            FragmentActivity activity = StepStreaksDashboard.this.getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                if (this.period.equals(StepStreaksDashboard.PERIOD_TOTALS)) {
                    StepStreaksDashboard.this.backgroundTaskFinished = true;
                    StepStreaksDashboard.this.indicate_progress(false);
                }
                StepStreaksDashboard.this.populateData();
                return;
            }
            StepStreaksDashboard.LOG.info("Not filling data because activity is not available anymore");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void calculateStreakData(DBHandler db, String period, GBDevice device, int goal) {
        DailyTotals daily_data;
        int firstDataTimestamp;
        int firstDataTimestamp2;
        DBHandler dBHandler = db;
        String str = period;
        Calendar day = Calendar.getInstance();
        ActivitySample firstSample = DailyTotals.getFirstSample(dBHandler, device);
        if (firstSample == null) {
            return;
        }
        Calendar firstDate = Calendar.getInstance();
        firstDate.setTime(DateTimeUtils.shiftByDays(new Date(firstSample.getTimestamp() * 1000), -1));
        int firstDataTimestamp3 = 0;
        int firstDataTimestamp4 = 0;
        int all_steps = 0;
        int all_streak_days = 0;
        int all_step_days = 0;
        int timestamp = 0;
        int streak_days = 0;
        while (!this.cancelTasks) {
            ActivitySample firstSample2 = firstSample;
            DailyTotals daily_data2 = DailyTotals.getDailyTotalsForDevice(device, day, dBHandler);
            int streak_steps = firstDataTimestamp4;
            int steps_this_day = (int) daily_data2.getSteps();
            if (steps_this_day <= 0) {
                daily_data = daily_data2;
            } else {
                all_step_days++;
                daily_data = daily_data2;
                firstDataTimestamp3 = (int) (day.getTimeInMillis() / 1000);
                all_steps += steps_this_day;
            }
            if (steps_this_day >= goal) {
                int streak_steps2 = streak_steps + steps_this_day;
                all_streak_days++;
                int timestamp2 = (int) (day.getTimeInMillis() / 1000);
                timestamp = timestamp2;
                Date newDate = DateTimeUtils.shiftByDays(new Date(day.getTimeInMillis()), -1);
                day.setTime(newDate);
                firstDataTimestamp = firstDataTimestamp3;
                firstDataTimestamp2 = streak_steps2;
                streak_days++;
            } else if (DateUtils.isToday(day.getTimeInMillis())) {
                firstDataTimestamp = firstDataTimestamp3;
                Date newDate2 = DateTimeUtils.shiftByDays(new Date(day.getTimeInMillis()), -1);
                day.setTime(newDate2);
                firstDataTimestamp2 = streak_steps;
            } else {
                firstDataTimestamp = firstDataTimestamp3;
                if (!str.equals(PERIOD_CURRENT)) {
                    firstDataTimestamp2 = streak_steps;
                    if (str.equals(PERIOD_TOTALS)) {
                        if (streak_days > this.stepsStreaks.maximum.days) {
                            this.stepsStreaks.maximum.steps = firstDataTimestamp2;
                            this.stepsStreaks.maximum.days = streak_days;
                            this.stepsStreaks.maximum.timestamp = timestamp;
                        }
                        Date newDate3 = DateTimeUtils.shiftByDays(new Date(day.getTimeInMillis()), -1);
                        day.setTime(newDate3);
                        if (!day.before(firstDate) && day.get(1) >= MIN_YEAR) {
                            firstDataTimestamp2 = 0;
                            streak_days = 0;
                        } else {
                            this.stepsStreaks.total.steps = all_steps;
                            this.stepsStreaks.total.days = all_streak_days;
                            this.stepsStreaks.total.total_days = all_step_days;
                            this.stepsStreaks.total.timestamp = firstDataTimestamp;
                            return;
                        }
                    }
                } else {
                    this.stepsStreaks.current.days = streak_days;
                    this.stepsStreaks.current.steps = streak_steps;
                    this.stepsStreaks.current.timestamp = timestamp;
                    return;
                }
            }
            dBHandler = db;
            str = period;
            firstSample = firstSample2;
            int i = firstDataTimestamp2;
            firstDataTimestamp3 = firstDataTimestamp;
            firstDataTimestamp4 = i;
        }
        C2505GB.toast("Cancelling background jobs", 0, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void take_share_screenshot(Context context) {
        ScrollView layout = (ScrollView) getView().findViewById(C1661R.id.streaks_dashboard);
        LinearLayout sharingLayout = (LinearLayout) getView().findViewById(C1661R.id.streaks_dashboard_inner);
        int width = layout.getChildAt(0).getHeight();
        int height = layout.getChildAt(0).getWidth();
        Bitmap screenShot = getScreenShot(sharingLayout, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-StepsStreak-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");
        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            shareScreenshot(targetFile, context);
            C2505GB.toast(getActivity(), "Screenshot saved", 1, 1);
        } catch (IOException e) {
            LOG.error("Error getting screenshot", (Throwable) e);
        }
    }

    private void shareScreenshot(File targetFile, Context context) {
        Uri contentUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".screenshot_provider", targetFile);
        getActivity().grantUriPermission(context.getApplicationContext().getPackageName(), contentUri, 3);
        Intent sharingIntent = new Intent("android.intent.action.SEND");
        sharingIntent.addFlags(1);
        sharingIntent.setType("image/*");
        String shareBody = getString(C1661R.string.step_streaks_achievements_sharing_message);
        sharingIntent.putExtra("android.intent.extra.SUBJECT", getString(C1661R.string.step_streaks_achievements_sharing_title));
        sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
        sharingIntent.putExtra("android.intent.extra.STREAM", contentUri);
        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_png, 1).show();
        }
    }

    public static Bitmap getScreenShot(View view, int height, int width, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class StepsStreak implements Parcelable {
        public static final Parcelable.Creator<StepsStreak> CREATOR = new Parcelable.Creator<StepsStreak>() { // from class: id.icapps.savera.activities.charts.StepStreaksDashboard.StepsStreak.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public StepsStreak createFromParcel(Parcel in) {
                return new StepsStreak(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public StepsStreak[] newArray(int size) {
                return new StepsStreak[size];
            }
        };
        private int days;
        private int steps;
        private int timestamp;
        private int total_days;

        private StepsStreak() {
            this.days = 0;
            this.steps = 0;
            this.total_days = 0;
        }

        protected StepsStreak(Parcel in) {
            this.days = 0;
            this.steps = 0;
            this.total_days = 0;
            this.days = in.readInt();
            this.steps = in.readInt();
            this.timestamp = in.readInt();
            this.total_days = in.readInt();
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(this.days);
            dest.writeInt(this.steps);
            dest.writeInt(this.timestamp);
            dest.writeInt(this.total_days);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public class StepsStreaks implements Parcelable {
        public final Parcelable.Creator<StepsStreaks> CREATOR;
        private StepsStreak current;
        private StepsStreak maximum;
        private StepsStreak total;

        private StepsStreaks() {
            this.current = new StepsStreak();
            this.maximum = new StepsStreak();
            this.total = new StepsStreak();
            this.CREATOR = new Parcelable.Creator<StepsStreaks>() { // from class: id.icapps.savera.activities.charts.StepStreaksDashboard.StepsStreaks.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public StepsStreaks createFromParcel(Parcel in) {
                    return new StepsStreaks(in);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public StepsStreaks[] newArray(int size) {
                    return new StepsStreaks[size];
                }
            };
        }

        protected StepsStreaks(Parcel in) {
            this.current = new StepsStreak();
            this.maximum = new StepsStreak();
            this.total = new StepsStreak();
            this.CREATOR = new Parcelable.Creator<StepsStreaks>() { // from class: id.icapps.savera.activities.charts.StepStreaksDashboard.StepsStreaks.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public StepsStreaks createFromParcel(Parcel in2) {
                    return new StepsStreaks(in2);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // android.os.Parcelable.Creator
                public StepsStreaks[] newArray(int size) {
                    return new StepsStreaks[size];
                }
            };
            this.current = (StepsStreak) in.readParcelable(StepsStreak.class.getClassLoader());
            this.maximum = (StepsStreak) in.readParcelable(StepsStreak.class.getClassLoader());
            this.total = (StepsStreak) in.readParcelable(StepsStreak.class.getClassLoader());
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeParcelable(this.current, flags);
            dest.writeParcelable(this.maximum, flags);
            dest.writeParcelable(this.total, flags);
        }
    }
}
