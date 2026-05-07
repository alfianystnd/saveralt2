package id.icapps.savera.activities.dashboard;

import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.gridlayout.widget.GridLayout;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.dashboard.DashboardCalendarActivity;
import id.icapps.savera.util.DashboardUtils;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import j$.util.concurrent.ConcurrentHashMap;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class DashboardCalendarActivity extends AbstractGBActivity {
    TextView arrowLeft;
    TextView arrowRight;
    Calendar cal;
    GridLayout calendarGrid;
    Calendar currentDay;
    ImageView monthGoalsChart;
    TextView monthGoalsText;
    TextView monthTextView;
    private boolean showAllDevices;
    private Set<String> showDeviceList;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardCalendarActivity.class);
    public static String EXTRA_TIMESTAMP = "dashboard_calendar_chosen_day";
    private final ConcurrentHashMap<Calendar, TextView> dayCells = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, Integer> dayColors = new ConcurrentHashMap<>();
    private int color_unknown = Color.argb(50, 128, 128, 128);
    private int color_0_25 = Color.argb(128, 255, 0, 0);
    private int color_25_50 = Color.argb(128, 255, 128, 0);
    private int color_50_75 = Color.argb(128, 255, 255, 0);
    private int color_75_100 = Color.argb(128, 0, 128, 0);
    private int color_100 = Color.argb(128, 0, 255, 0);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_calendar);
        this.monthTextView = (TextView) findViewById(R.id.calendar_month);
        this.calendarGrid = (GridLayout) findViewById(R.id.dashboard_calendar_grid);
        this.monthGoalsChart = (ImageView) findViewById(R.id.dashboard_calendar_month_goals_chart);
        this.monthGoalsText = (TextView) findViewById(R.id.dashboard_calendar_month_goals_text);
        this.currentDay = Calendar.getInstance();
        this.cal = Calendar.getInstance();
        long receivedTimestamp = getIntent().getLongExtra(EXTRA_TIMESTAMP, 0L);
        if (receivedTimestamp != 0) {
            this.currentDay.setTimeInMillis(receivedTimestamp);
            this.cal.setTimeInMillis(receivedTimestamp);
        }
        Prefs prefs = GBApplication.getPrefs();
        this.showAllDevices = prefs.getBoolean("dashboard_devices_all", true);
        this.showDeviceList = prefs.getStringSet("dashboard_devices_multiselect", new HashSet<>());
        this.arrowLeft = (TextView) findViewById(R.id.arrow_left);
        this.arrowLeft.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.DashboardCalendarActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DashboardCalendarActivity.this.m609xdbacef7a(view);
            }
        });
        this.arrowRight = (TextView) findViewById(R.id.arrow_right);
        this.arrowRight.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.DashboardCalendarActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DashboardCalendarActivity.this.m610x296c677b(view);
            }
        });
        draw();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-dashboard-DashboardCalendarActivity, reason: not valid java name */
    public /* synthetic */ void m609xdbacef7a(View v) {
        this.cal.add(2, -1);
        draw();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-dashboard-DashboardCalendarActivity, reason: not valid java name */
    public /* synthetic */ void m610x296c677b(View v) {
        Calendar today = GregorianCalendar.getInstance();
        if (!DateTimeUtils.isSameMonth(today, this.cal)) {
            this.cal.add(2, 1);
            draw();
        }
    }

    private void displayColorsAsync() {
        this.calendarGrid.post(new Runnable() { // from class: id.icapps.savera.activities.dashboard.DashboardCalendarActivity.1
            @Override // java.lang.Runnable
            public void run() {
                FillDataAsyncTask myAsyncTask = new FillDataAsyncTask();
                myAsyncTask.execute(new Void[0]);
            }
        });
    }

    private void draw() {
        this.dayCells.clear();
        this.dayColors.clear();
        this.calendarGrid.removeAllViews();
        SimpleDateFormat monthFormat = new SimpleDateFormat("LLLL yyyy", Locale.getDefault());
        this.monthTextView.setText(monthFormat.format(this.cal.getTime()));
        Calendar today = GregorianCalendar.getInstance();
        today.set(10, 23);
        today.set(12, 59);
        today.set(13, 59);
        if (DateTimeUtils.isSameMonth(today, this.cal)) {
            this.arrowRight.setAlpha(0.5f);
        } else {
            this.arrowRight.setAlpha(1.0f);
        }
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        int screenWidth = displayMetrics.widthPixels;
        int cellSize = screenWidth / 7;
        Calendar drawCal = (Calendar) this.cal.clone();
        drawCal.set(5, 1);
        int displayMonth = drawCal.get(2);
        int firstDayOfWeek = this.cal.getFirstDayOfWeek();
        int daysToFirstDay = ((drawCal.get(7) - firstDayOfWeek) + 7) % 7;
        drawCal.add(5, -daysToFirstDay);
        Calendar lastDay = (Calendar) this.cal.clone();
        lastDay.set(5, this.cal.getActualMaximum(5));
        int daysAfterMonth = ((firstDayOfWeek + 7) - lastDay.get(7)) % 7;
        if (daysAfterMonth == 0 && lastDay.get(7) == firstDayOfWeek) {
            daysAfterMonth = 7;
        }
        lastDay.add(5, daysAfterMonth);
        SimpleDateFormat dayFormat = new SimpleDateFormat("E", Locale.getDefault());
        Calendar weekdays = Calendar.getInstance();
        int i = 0;
        for (int i2 = 7; i < i2; i2 = 7) {
            SimpleDateFormat monthFormat2 = monthFormat;
            int currentDayOfWeek = (((firstDayOfWeek + i) - 1) % 7) + 1;
            weekdays.set(i2, currentDayOfWeek);
            createWeekdayCell(dayFormat.format(weekdays.getTime()), cellSize);
            i++;
            monthFormat = monthFormat2;
        }
        while (!DateTimeUtils.isSameDay(drawCal, lastDay)) {
            boolean clickable = drawCal.get(2) == displayMonth;
            if (drawCal.after(today)) {
                clickable = false;
            }
            createDateCell(drawCal, cellSize, clickable);
            drawCal.add(5, 1);
        }
        displayColorsAsync();
    }

    private TextView prepareGridElement(int cellSize) {
        GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams(GridLayout.spec(Integer.MIN_VALUE, GridLayout.FILL, 1.0f), GridLayout.spec(Integer.MIN_VALUE, 1, GridLayout.FILL, 1.0f));
        int margin = cellSize / 10;
        layoutParams.width = 0;
        layoutParams.height = cellSize - (margin * 2);
        layoutParams.setMargins(margin, margin, margin, margin);
        TextView text = new TextView(this);
        text.setLayoutParams(layoutParams);
        text.setGravity(17);
        return text;
    }

    private void createWeekdayCell(String day, int cellSize) {
        TextView text = prepareGridElement(cellSize);
        text.setText(day);
        this.calendarGrid.addView(text);
    }

    private void createDateCell(Calendar day, int cellSize, boolean clickable) {
        TextView text = prepareGridElement(cellSize);
        text.setText(String.valueOf(day.get(5)));
        if (clickable) {
            this.dayCells.put((Calendar) day.clone(), text);
        }
        this.calendarGrid.addView(text);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes12.dex */
    public class FillDataAsyncTask extends AsyncTask<Void, Void, Void> {
        int amount_0_25;
        int amount_100;
        int amount_25_50;
        int amount_50_75;
        int amount_75_100;

        private FillDataAsyncTask() {
            this.amount_0_25 = 0;
            this.amount_25_50 = 0;
            this.amount_50_75 = 0;
            this.amount_75_100 = 0;
            this.amount_100 = 0;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... params) {
            int dayColor;
            for (Calendar day : DashboardCalendarActivity.this.dayCells.keySet()) {
                DashboardFragment.DashboardData dashboardData = new DashboardFragment.DashboardData();
                dashboardData.showAllDevices = DashboardCalendarActivity.this.showAllDevices;
                dashboardData.showDeviceList = DashboardCalendarActivity.this.showDeviceList;
                dashboardData.timeTo = (int) (day.getTimeInMillis() / 1000);
                dashboardData.timeFrom = DateTimeUtils.shiftDays(dashboardData.timeTo, -1);
                float goalFactor = DashboardUtils.getStepsGoalFactor(dashboardData);
                if (goalFactor >= 1.0f) {
                    dayColor = DashboardCalendarActivity.this.color_100;
                    this.amount_100++;
                } else if (goalFactor >= 0.75d) {
                    dayColor = DashboardCalendarActivity.this.color_75_100;
                    this.amount_75_100++;
                } else if (goalFactor >= 0.5d) {
                    dayColor = DashboardCalendarActivity.this.color_50_75;
                    this.amount_50_75++;
                } else if (goalFactor >= 0.25d) {
                    dayColor = DashboardCalendarActivity.this.color_25_50;
                    this.amount_25_50++;
                } else if (goalFactor > 0.0f) {
                    dayColor = DashboardCalendarActivity.this.color_0_25;
                    this.amount_0_25++;
                } else {
                    dayColor = DashboardCalendarActivity.this.color_unknown;
                }
                DashboardCalendarActivity.this.dayColors.put(Integer.valueOf(day.get(5)), Integer.valueOf(dayColor));
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void unused) {
            super.onPostExecute((FillDataAsyncTask) unused);
            for (Map.Entry<Calendar, TextView> entry : DashboardCalendarActivity.this.dayCells.entrySet()) {
                Calendar day = entry.getKey();
                TextView text = entry.getValue();
                try {
                    int dayColor = ((Integer) DashboardCalendarActivity.this.dayColors.get(Integer.valueOf(day.get(5)))).intValue();
                    final long timestamp = day.getTimeInMillis();
                    GradientDrawable backgroundDrawable = new GradientDrawable();
                    backgroundDrawable.setShape(1);
                    backgroundDrawable.setColor(dayColor);
                    if (DateTimeUtils.isSameDay(day, DashboardCalendarActivity.this.currentDay)) {
                        GradientDrawable borderDrawable = new GradientDrawable();
                        borderDrawable.setShape(1);
                        borderDrawable.setColor(0);
                        borderDrawable.setStroke(5, GBApplication.getTextColor(DashboardCalendarActivity.this.getApplicationContext()));
                        LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{backgroundDrawable, borderDrawable});
                        text.setBackground(layerDrawable);
                    } else {
                        text.setBackground(backgroundDrawable);
                    }
                    text.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.DashboardCalendarActivity$FillDataAsyncTask$$ExternalSyntheticLambda0
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            DashboardCalendarActivity.FillDataAsyncTask.this.m611x348a64cb(timestamp, view);
                        }
                    });
                } catch (NullPointerException e) {
                }
            }
            drawMonthGoalsLine();
            Resources res = DashboardCalendarActivity.this.getResources();
            SpannableString line_100 = new SpannableString("■ 100%: " + res.getQuantityString(R.plurals.amount_of_days, this.amount_100, Integer.valueOf(this.amount_100)));
            line_100.setSpan(new ForegroundColorSpan(DashboardCalendarActivity.this.color_100), 0, 1, 33);
            SpannableString line_75_100 = new SpannableString("■ 75-100%: " + res.getQuantityString(R.plurals.amount_of_days, this.amount_75_100, Integer.valueOf(this.amount_75_100)));
            line_75_100.setSpan(new ForegroundColorSpan(DashboardCalendarActivity.this.color_75_100), 0, 1, 33);
            SpannableString line_50_75 = new SpannableString("■ 50-75%: " + res.getQuantityString(R.plurals.amount_of_days, this.amount_50_75, Integer.valueOf(this.amount_50_75)));
            line_50_75.setSpan(new ForegroundColorSpan(DashboardCalendarActivity.this.color_50_75), 0, 1, 33);
            SpannableString line_25_50 = new SpannableString("■ 25-50%: " + res.getQuantityString(R.plurals.amount_of_days, this.amount_25_50, Integer.valueOf(this.amount_25_50)));
            line_25_50.setSpan(new ForegroundColorSpan(DashboardCalendarActivity.this.color_25_50), 0, 1, 33);
            SpannableString line_0_25 = new SpannableString("■ 0-25%: " + res.getQuantityString(R.plurals.amount_of_days, this.amount_0_25, Integer.valueOf(this.amount_0_25)));
            line_0_25.setSpan(new ForegroundColorSpan(DashboardCalendarActivity.this.color_0_25), 0, 1, 33);
            SpannableStringBuilder builder = new SpannableStringBuilder();
            DashboardCalendarActivity.this.monthGoalsText.setText(builder.append((CharSequence) line_100).append((CharSequence) StringUtils.LF).append((CharSequence) line_75_100).append((CharSequence) StringUtils.LF).append((CharSequence) line_50_75).append((CharSequence) StringUtils.LF).append((CharSequence) line_25_50).append((CharSequence) StringUtils.LF).append((CharSequence) line_0_25));
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onPostExecute$0$id-icapps-savera-activities-dashboard-DashboardCalendarActivity$FillDataAsyncTask, reason: not valid java name */
        public /* synthetic */ void m611x348a64cb(long timestamp, View v) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, timestamp);
            DashboardCalendarActivity.this.setResult(-1, resultIntent);
            DashboardCalendarActivity.this.finish();
        }

        private void drawMonthGoalsLine() {
            Paint paint;
            Paint paint2;
            int monthMaxDays = DashboardCalendarActivity.this.cal.getActualMaximum(5);
            int amountOfDays = this.amount_0_25 + this.amount_25_50 + this.amount_50_75 + this.amount_75_100 + this.amount_100;
            int totalDrawWidth = TypedValues.TransitionType.TYPE_DURATION - (40 / 2);
            float drawWidth = totalDrawWidth * (amountOfDays / monthMaxDays);
            Bitmap bitmap = Bitmap.createBitmap(TypedValues.TransitionType.TYPE_DURATION, 40, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint3 = new Paint();
            paint3.setAntiAlias(true);
            paint3.setStyle(Paint.Style.STROKE);
            paint3.setStrokeCap(Paint.Cap.ROUND);
            paint3.setStrokeWidth(40);
            paint3.setColor(DashboardCalendarActivity.this.color_unknown);
            canvas.drawLine(40 / 2, 40 / 2, totalDrawWidth, 40 / 2, paint3);
            if (this.amount_0_25 > 0) {
                paint3.setColor(DashboardCalendarActivity.this.color_0_25);
                paint = paint3;
                canvas.drawLine(40 / 2, 40 / 2, drawWidth, 40 / 2, paint3);
            } else {
                paint = paint3;
            }
            if (this.amount_25_50 > 0) {
                paint.setColor(DashboardCalendarActivity.this.color_25_50);
                float barDays = this.amount_25_50 + this.amount_50_75 + this.amount_75_100 + this.amount_100;
                float barFraction = barDays / amountOfDays;
                paint2 = paint;
                canvas.drawLine(40 / 2, 40 / 2, drawWidth * barFraction, 40 / 2, paint2);
            } else {
                paint2 = paint;
            }
            if (this.amount_50_75 > 0) {
                paint2.setColor(DashboardCalendarActivity.this.color_50_75);
                float barDays2 = this.amount_50_75 + this.amount_75_100 + this.amount_100;
                float barFraction2 = barDays2 / amountOfDays;
                canvas.drawLine(40 / 2, 40 / 2, drawWidth * barFraction2, 40 / 2, paint2);
            }
            if (this.amount_75_100 > 0) {
                paint2.setColor(DashboardCalendarActivity.this.color_75_100);
                float barDays3 = this.amount_75_100 + this.amount_100;
                float barFraction3 = barDays3 / amountOfDays;
                canvas.drawLine(40 / 2, 40 / 2, drawWidth * barFraction3, 40 / 2, paint2);
            }
            if (this.amount_100 > 0) {
                paint2.setColor(DashboardCalendarActivity.this.color_100);
                float barDays4 = this.amount_100;
                float barFraction4 = barDays4 / amountOfDays;
                canvas.drawLine(40 / 2, 40 / 2, drawWidth * barFraction4, 40 / 2, paint2);
            }
            DashboardCalendarActivity.this.monthGoalsChart.setImageBitmap(bitmap);
        }
    }
}
