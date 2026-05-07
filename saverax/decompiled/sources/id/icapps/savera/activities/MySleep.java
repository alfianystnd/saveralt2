package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import cyanogenmod.alarmclock.ClockContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.MySleep;
import id.icapps.savera.activities.charts.ActivityAnalysis;
import id.icapps.savera.activities.charts.ChartsData;
import id.icapps.savera.activities.charts.DefaultChartsData;
import id.icapps.savera.activities.charts.SampleXLabelFormatter;
import id.icapps.savera.activities.charts.StepAnalysis;
import id.icapps.savera.activities.charts.TimestampTranslation;
import id.icapps.savera.activities.charts.TimestampValueFormatter;
import id.icapps.savera.activities.dashboard.AbstractDashboardWidget;
import id.icapps.savera.activities.dashboard.DashboardCalendarActivity;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;
import p010j$.util.Map;
import p010j$.util.Objects;
import p010j$.util.concurrent.ConcurrentHashMap;
import p010j$.util.function.Function$CC;

/* loaded from: classes5.dex */
public class MySleep extends Fragment {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final String ACTION_CONFIG_CHANGE = "id.icapps.savera.activities.dashboardfragment.action.config_change";
    public static final float Y_VALUE_DEEP_SLEEP = 0.01f;
    protected int AK_ACTIVITY_COLOR;
    protected int AK_AWAKE_SLEEP_COLOR;
    protected int AK_DEEP_SLEEP_COLOR;
    protected int AK_LIGHT_SLEEP_COLOR;
    protected int AK_NOT_WORN_COLOR;
    protected int AK_REM_SLEEP_COLOR;
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected String HEARTRATE_AVERAGE_LABEL;
    protected int HEARTRATE_COLOR;
    protected int HEARTRATE_FILL_COLOR;
    protected String HEARTRATE_LABEL;
    protected int LEGEND_TEXT_COLOR;
    private LineChart activityChart;
    protected ActivityConfig akActivity;
    protected ActivityConfig akAwakeSleep;
    protected ActivityConfig akDeepSleep;
    protected ActivityConfig akLightSleep;
    protected ActivityConfig akNotWorn;
    protected ActivityConfig akRemSleep;
    private TextView arrowLeft;
    private TextView arrowRight;
    private ActivityResultLauncher<Intent> calendarLauncher;
    private ImageView imgArrow1;
    private ImageView imgArrow2;
    private ImageView imgClock1;
    private ImageView imgClock2;
    private boolean mode_24h;
    private MyData myData1;
    private MyData myData2;
    private TextView textDate;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MySleep.class);
    private static Calendar now = GregorianCalendar.getInstance();
    private final Map<String, AbstractDashboardWidget> widgetMap = new HashMap();
    private boolean isConfigChanged = false;
    private final ActivityResultCallback<ActivityResult> calendarCallback = new ActivityResultCallback() { // from class: id.icapps.savera.activities.MySleep$$ExternalSyntheticLambda0
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            MySleep.this.m1158lambda$new$0$idicappssaveraactivitiesMySleep((ActivityResult) obj);
        }
    };
    final int color_unknown = Color.argb(50, 128, 128, 128);
    final int color_not_worn = Color.argb(90, 169, 149, 201);
    final int color_worn = Color.argb(90, 95, 79, 162);
    final int color_activity = Color.rgb(244, 120, 30);
    final int color_exercise = Color.rgb(255, 128, 0);
    final int color_light_sleep = Color.rgb(139, 65, 218);
    final int color_deep_sleep = Color.rgb(98, 64, 215);
    final int color_rem_sleep = Color.rgb(77, 43, 196);
    final int color_awake_sleep = Color.rgb(PebbleIconID.NOTIFICATION_AMAZON, 164, 62);
    final int color_text = Color.rgb(0, 0, 0);
    final int color_stripe = Color.argb(50, 0, 0, 0);
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.MySleep.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                return;
            }
            switch (action.hashCode()) {
                case -109055442:
                    if (action.equals(GBApplication.ACTION_NEW_DATA)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 368347341:
                    if (action.equals("id.icapps.savera.activities.dashboardfragment.action.config_change")) {
                        c = 1;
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
                    GBDevice dev = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    if (dev == null) {
                        return;
                    }
                    if (MySleep.this.myData1.showAllDevices || MySleep.this.myData1.showDeviceList.contains(dev.getAddress())) {
                        MySleep.this.refresh();
                        return;
                    }
                    return;
                case 1:
                    MySleep.this.isConfigChanged = true;
                    return;
                default:
                    return;
            }
        }
    };

    public MySleep() {
        this.myData1 = new MyData();
        this.myData2 = new MyData();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-MySleep, reason: not valid java name */
    public /* synthetic */ void m1158lambda$new$0$idicappssaveraactivitiesMySleep(ActivityResult result) {
        if (result.getResultCode() == -1 && result.getData() != null) {
            long timeMillis = result.getData().getLongExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, 0L);
            if (timeMillis != 0) {
                now.setTimeInMillis(timeMillis);
                fullRefresh();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes5.dex */
    public static final class ActivityConfig {
        public final Integer color;
        public final String label;
        public final ActivityKind type;

        public ActivityConfig(ActivityKind kind, String label, Integer color) {
            this.type = kind;
            this.label = label;
            this.color = color;
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(C1661R.layout.my_sleep, container, false);
        Prefs prefs = GBApplication.getPrefs();
        this.mode_24h = prefs.getBoolean("dashboard_widget_today_24h", true);
        this.calendarLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this.calendarCallback);
        TextView legend = (TextView) view.findViewById(C1661R.id.dashboard_piechart_legend);
        SpannableString l_not_worn = new SpannableString("■ Tidak dipakai");
        l_not_worn.setSpan(new ForegroundColorSpan(this.color_not_worn), 0, 1, 33);
        SpannableString l_worn = new SpannableString("■ Dipakai");
        l_worn.setSpan(new ForegroundColorSpan(this.color_worn), 0, 1, 33);
        SpannableString l_activity = new SpannableString("■ " + getString(C1661R.string.activity_type_activity));
        l_activity.setSpan(new ForegroundColorSpan(this.color_activity), 0, 1, 33);
        SpannableString l_exercise = new SpannableString("■ " + getString(C1661R.string.activity_type_exercise));
        l_exercise.setSpan(new ForegroundColorSpan(this.color_exercise), 0, 1, 33);
        SpannableString l_deep_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_deep_sleep));
        l_deep_sleep.setSpan(new ForegroundColorSpan(this.color_deep_sleep), 0, 1, 33);
        SpannableString l_light_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_light_sleep));
        l_light_sleep.setSpan(new ForegroundColorSpan(this.color_light_sleep), 0, 1, 33);
        SpannableString l_rem_sleep = new SpannableString("■ " + getString(C1661R.string.activity_type_rem_sleep));
        l_rem_sleep.setSpan(new ForegroundColorSpan(this.color_rem_sleep), 0, 1, 33);
        SpannableStringBuilder legendBuilder = new SpannableStringBuilder();
        legend.setText(legendBuilder.append((CharSequence) l_worn).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_not_worn).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_activity).append((CharSequence) StringUtils.f882LF).append((CharSequence) l_light_sleep).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_deep_sleep).append((CharSequence) StringUtils.SPACE).append((CharSequence) l_rem_sleep));
        this.imgClock1 = (ImageView) view.findViewById(C1661R.id.sleepChart1);
        this.imgClock2 = (ImageView) view.findViewById(C1661R.id.sleepChart2);
        this.imgArrow1 = (ImageView) view.findViewById(C1661R.id.imgArrow1);
        this.imgArrow2 = (ImageView) view.findViewById(C1661R.id.imgArrow2);
        this.textDate = (TextView) view.findViewById(C1661R.id.dashboard_date);
        this.activityChart = (LineChart) view.findViewById(C1661R.id.sleepchart);
        if (getActivity() == null) {
            throw new AssertionError();
        }
        now = ((HomeActivity) getActivity()).getDateNow();
        this.arrowLeft = (TextView) view.findViewById(C1661R.id.arrow_left);
        this.arrowLeft.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MySleep$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MySleep.this.m1159lambda$onCreateView$1$idicappssaveraactivitiesMySleep(view2);
            }
        });
        this.arrowRight = (TextView) view.findViewById(C1661R.id.arrow_right);
        this.arrowRight.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MySleep$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MySleep.this.m1160lambda$onCreateView$2$idicappssaveraactivitiesMySleep(view2);
            }
        });
        TypedValue runningColor = new TypedValue();
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        int textColor = GBApplication.getTextColor(getContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
        this.HEARTRATE_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate);
        this.HEARTRATE_FILL_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate_fill);
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_activity, runningColor, true);
        this.AK_ACTIVITY_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_deep_sleep, runningColor, true);
        this.AK_DEEP_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_light_sleep, runningColor, true);
        this.AK_LIGHT_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_rem_sleep, runningColor, true);
        this.AK_REM_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_awake_sleep, runningColor, true);
        this.AK_AWAKE_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_not_worn, runningColor, true);
        this.AK_NOT_WORN_COLOR = runningColor.data;
        this.HEARTRATE_LABEL = getContext().getString(C1661R.string.charts_legend_heartrate);
        this.HEARTRATE_AVERAGE_LABEL = getContext().getString(C1661R.string.charts_legend_heartrate_average);
        this.akActivity = new ActivityConfig(ActivityKind.ACTIVITY, getString(C1661R.string.abstract_chart_fragment_kind_activity), Integer.valueOf(this.AK_ACTIVITY_COLOR));
        this.akLightSleep = new ActivityConfig(ActivityKind.LIGHT_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_light_sleep), Integer.valueOf(this.AK_LIGHT_SLEEP_COLOR));
        this.akDeepSleep = new ActivityConfig(ActivityKind.DEEP_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_deep_sleep), Integer.valueOf(this.AK_DEEP_SLEEP_COLOR));
        this.akRemSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_rem_sleep), Integer.valueOf(this.AK_REM_SLEEP_COLOR));
        this.akAwakeSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_awake_sleep), Integer.valueOf(this.AK_AWAKE_SLEEP_COLOR));
        this.akNotWorn = new ActivityConfig(ActivityKind.NOT_WORN, getString(C1661R.string.abstract_chart_fragment_kind_not_worn), Integer.valueOf(this.AK_NOT_WORN_COLOR));
        setupActivityChart();
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MySleep.2
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MySleep.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MySleep.this.getActivity()).changeViewPagerPostition(0);
            }
        });
        ImageButton btnCalendar = (ImageButton) view.findViewById(C1661R.id.btnCalendar);
        btnCalendar.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MySleep.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Intent intent = new Intent(MySleep.this.requireActivity(), (Class<?>) DashboardCalendarActivity.class);
                intent.putExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, MySleep.now.getTimeInMillis());
                MySleep.this.calendarLauncher.launch(intent);
            }
        });
        if (savedInstanceState != null && savedInstanceState.containsKey("dashboard_data") && this.myData1.isEmpty()) {
            this.myData1 = (MyData) savedInstanceState.getSerializable("dashboard_data");
        } else if (this.myData1.isEmpty()) {
            reloadPreferences();
        }
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction("id.icapps.savera.activities.dashboardfragment.action.config_change");
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filterLocal);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$1$id-icapps-savera-activities-MySleep, reason: not valid java name */
    public /* synthetic */ void m1159lambda$onCreateView$1$idicappssaveraactivitiesMySleep(View v) {
        now.add(5, -1);
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$2$id-icapps-savera-activities-MySleep, reason: not valid java name */
    public /* synthetic */ void m1160lambda$onCreateView$2$idicappssaveraactivitiesMySleep(View v) {
        Calendar today = GregorianCalendar.getInstance();
        if (!DateTimeUtils.isSameDay(today, now)) {
            now.add(5, 1);
            refresh();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.isConfigChanged) {
            this.isConfigChanged = false;
            fullRefresh();
        } else if (this.myData1.isEmpty() || !this.widgetMap.containsKey("today")) {
            refresh();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("dashboard_data", this.myData1);
    }

    private void fullRefresh() {
        this.widgetMap.clear();
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refresh() {
        now.set(11, 23);
        now.set(12, 59);
        now.set(13, 59);
        this.myData1.clear();
        this.myData2.clear();
        reloadPreferences();
        draw();
        if (getActivity() == null) {
            throw new AssertionError();
        }
        ((HomeActivity) getActivity()).setDateNow(now);
        refreshChart();
    }

    private void reloadPreferences() {
        Prefs prefs = GBApplication.getPrefs();
        this.myData1.showAllDevices = prefs.getBoolean("dashboard_devices_all", true);
        this.myData1.showDeviceList = prefs.getStringSet("dashboard_devices_multiselect", new HashSet<>());
        this.myData1.hrIntervalSecs = prefs.getInt("dashboard_widget_today_hr_interval", 1) * 60;
        this.myData1.timeTo = (int) (now.getTimeInMillis() / 1000);
        this.myData1.timeFrom = DateTimeUtils.shiftDays(this.myData1.timeTo, -1);
        this.myData2.showAllDevices = this.myData1.showAllDevices;
        this.myData2.timeTo = this.myData1.timeTo - 86400;
        this.myData2.timeFrom = this.myData1.timeFrom - 86400;
        if (this.imgClock1 != null) {
            ClockChart clock1 = new ClockChart(this.imgClock1, this.myData1);
            clock1.execute(new Void[0]);
        }
        if (this.imgClock2 != null) {
            ClockChart clock2 = new ClockChart(this.imgClock2, this.myData2);
            clock2.execute(new Void[0]);
        }
    }

    private void draw() {
        Calendar today = GregorianCalendar.getInstance();
        int hour = today.get(11);
        this.textDate.setText(new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(now.getTime()));
        if (DateTimeUtils.isSameDay(today, now)) {
            this.arrowRight.setAlpha(0.5f);
        } else {
            this.arrowRight.setAlpha(1.0f);
        }
        this.imgArrow1.animate().rotation(hour * 15).setDuration(DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT).start();
        if (hour < 12) {
            this.imgArrow2.animate().rotation(90.0f).setDuration(DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT).start();
        } else {
            this.imgArrow2.animate().rotation(270.0f).setDuration(DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public static class MyData implements Serializable {
        private float activeMinutesGoalFactor;
        private long activeMinutesTotal;
        private long awakeSleepTotalMinutes;
        private int bloodOxygen;
        private int bloodPressure;
        private int calories;
        private long deepSleepTotalMinutes;
        private float distanceGoalFactor;
        private float distanceTotalMeters;
        private final List<GeneralizedActivity> generalizedActivities;
        private final Map<String, Serializable> genericData;
        private int heartRate;
        private int hrIntervalSecs;
        private long lightSleepTotalMinutes;
        private long remSleepTotalMinutes;
        private boolean showAllDevices;
        private Set<String> showDeviceList;
        private int sleepFrom;
        private float sleepGoalFactor;
        private long sleepRest;
        private int sleepTo;
        private long sleepToday;
        private long sleepTotalMinutes;
        private String sleepType;
        private long sleepYesterday;
        private float stepsGoalFactor;
        private int stepsTotal;
        private int stress;
        private int timeFrom;
        private int timeTo;

        private MyData() {
            this.generalizedActivities = DesugarCollections.synchronizedList(new ArrayList());
            this.genericData = new ConcurrentHashMap();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clear() {
            this.stepsTotal = 0;
            this.stepsGoalFactor = 0.0f;
            this.sleepTotalMinutes = 0L;
            this.sleepGoalFactor = 0.0f;
            this.sleepType = "night";
            this.distanceTotalMeters = 0.0f;
            this.distanceGoalFactor = 0.0f;
            this.activeMinutesTotal = 0L;
            this.activeMinutesGoalFactor = 0.0f;
            this.lightSleepTotalMinutes = 0L;
            this.deepSleepTotalMinutes = 0L;
            this.remSleepTotalMinutes = 0L;
            this.awakeSleepTotalMinutes = 0L;
            this.sleepToday = 0L;
            this.sleepYesterday = 0L;
            this.sleepRest = 0L;
            this.heartRate = 0;
            this.calories = 0;
            this.stress = 0;
            this.bloodOxygen = 0;
            this.bloodPressure = 0;
            this.generalizedActivities.clear();
            this.genericData.clear();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isEmpty() {
            return this.stepsTotal == 0 && this.stepsGoalFactor == 0.0f && this.sleepTotalMinutes == 0 && this.sleepGoalFactor == 0.0f && this.distanceTotalMeters == 0.0f && this.distanceGoalFactor == 0.0f && this.activeMinutesTotal == 0 && this.activeMinutesGoalFactor == 0.0f && this.genericData.isEmpty() && this.generalizedActivities.isEmpty();
        }

        private DailyTotals getDailyTotals(GBDevice device, DBHandler db) {
            Calendar today = GregorianCalendar.getInstance();
            today.setTimeInMillis(this.timeTo * 1000);
            return DailyTotals.getDailyTotalsForDevice(device, today, db);
        }

        private int getStepsTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            int totalSteps = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    totalSteps += (int) getDailyTotals(dev, dbHandler).getSteps();
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total amount of steps: ", (Throwable) e);
            }
            return totalSteps;
        }

        private float getStepsGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            float stepsGoal = activityUser.getStepsGoal();
            float goalFactor = getStepsTotal() / stepsGoal;
            if (goalFactor > 1.0f) {
                return 1.0f;
            }
            return goalFactor;
        }

        private long[] getSleep(GBDevice device, DBHandler db) {
            long[] totalR;
            char c;
            SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
            ActivityAnalysis analysis = new ActivityAnalysis();
            Calendar today = GregorianCalendar.getInstance();
            int hour = today.get(11);
            today.setTimeInMillis(this.timeTo * 1000);
            today.set(11, 0);
            today.set(12, 0);
            today.set(13, 0);
            long[] totalT = {0, 0, 0, 0};
            long[] totalY = {0, 0, 0, 0};
            long[] jArr = {0, 0, 0, 0};
            if (hour < 12) {
                today.add(10, -6);
                int sleep1 = (int) (today.getTimeInMillis() / 1000);
                int sleep2 = sleep1 + 21600;
                int sleep3 = sleep1 + 43200;
                int sleep4 = sleep1 - 43200;
                ActivityAmounts amountToday = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep2, sleep3));
                totalT = DailyTotals.getTotalsSleepForActivityAmounts(amountToday);
                ActivityAmounts amountYesterday = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep1, sleep2));
                totalY = DailyTotals.getTotalsSleepForActivityAmounts(amountYesterday);
                List<? extends ActivitySample> restSamples = provider.getAllActivitySamples(sleep4, sleep1);
                totalR = resolveRestSleepTotals(analysis, restSamples);
                this.sleepType = "night";
            } else {
                today.add(10, 6);
                int sleep12 = (int) (today.getTimeInMillis() / 1000);
                int sleep42 = sleep12 - 43200;
                List<? extends ActivitySample> restSamples2 = provider.getAllActivitySamples(sleep42, sleep12);
                totalR = resolveRestSleepTotals(analysis, restSamples2);
                this.sleepType = ClockContract.InstancesColumns.DAY;
            }
            this.sleepFrom = (int) (today.getTimeInMillis() / 1000);
            this.sleepTo = this.sleepFrom + 43200;
            ActivityAmounts amountSleep = analysis.calculateActivityAmounts(provider.getAllActivitySamples(this.sleepFrom, this.sleepTo));
            long[] totalS = DailyTotals.getTotalsSleepForActivityAmounts(amountSleep);
            if (!Objects.equals(this.sleepType, ClockContract.InstancesColumns.DAY)) {
                c = 0;
            } else {
                c = 0;
                totalT[0] = totalS[0];
                totalT[1] = totalS[1];
                totalT[2] = totalS[2];
            }
            long j = totalS[c];
            long j2 = totalS[1];
            long j3 = totalS[2];
            long j4 = totalS[3];
            long j5 = totalT[c] + totalT[1] + totalT[2];
            long j6 = totalY[c] + totalY[1] + totalY[2];
            long j7 = totalR[c] + totalR[1] + totalR[2];
            long[] jArr2 = new long[7];
            jArr2[c] = j;
            jArr2[1] = j2;
            jArr2[2] = j3;
            jArr2[3] = j4;
            jArr2[4] = j5;
            jArr2[5] = j6;
            jArr2[6] = j7;
            return jArr2;
        }

        private long[] resolveRestSleepTotals(ActivityAnalysis analysis, List<? extends ActivitySample> restSamples) {
            if (restSamples == null || restSamples.isEmpty()) {
                return new long[]{0, 0, 0, 0};
            }
            ActivityAmounts amountRest = analysis.calculateActivityAmounts(restSamples);
            long[] totalR = DailyTotals.getTotalsSleepForActivityAmounts(amountRest);
            long restSleepMinutes = totalR[0] + totalR[1] + totalR[2];
            if (restSleepMinutes <= 0) {
                totalR[0] = 0;
                totalR[1] = 0;
                totalR[2] = 0;
                return totalR;
            }
            if (restSleepMinutes < 60) {
                return totalR;
            }
            totalR[0] = 60;
            totalR[1] = 0;
            totalR[2] = 0;
            return totalR;
        }

        private long getSleepMinutesTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            this.sleepTotalMinutes = 0L;
            this.lightSleepTotalMinutes = 0L;
            this.deepSleepTotalMinutes = 0L;
            this.remSleepTotalMinutes = 0L;
            this.awakeSleepTotalMinutes = 0L;
            this.sleepToday = 0L;
            this.sleepYesterday = 0L;
            this.sleepRest = 0L;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    long[] sleep = getSleep(dev, dbHandler);
                                    this.sleepTotalMinutes += sleep[0] + sleep[1] + sleep[2] + sleep[6];
                                    this.lightSleepTotalMinutes += sleep[0];
                                    this.deepSleepTotalMinutes += sleep[1];
                                    this.remSleepTotalMinutes += sleep[2];
                                    this.awakeSleepTotalMinutes += sleep[3];
                                    this.sleepToday += sleep[4];
                                    this.sleepYesterday += sleep[5];
                                    this.sleepRest += sleep[6];
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total amount of sleep: ", (Throwable) e);
            }
            return this.sleepTotalMinutes;
        }

        private float getSleepMinutesGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int sleepMinutesGoal = activityUser.getSleepDurationGoal() * 60;
            float goalFactor = ((float) getSleepMinutesTotal()) / sleepMinutesGoal;
            if (goalFactor > 1.0f) {
                return 1.0f;
            }
            return goalFactor;
        }

        private float getDistanceTotal() {
            ActivityUser activityUser = new ActivityUser();
            int stepLength = activityUser.getStepLengthCm();
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            long totalDistanceCm = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    DailyTotals dailyTotals = getDailyTotals(dev, dbHandler);
                                    if (dailyTotals.getSteps() > 0 && dailyTotals.getDistance() > 0) {
                                        totalDistanceCm += dailyTotals.getDistance();
                                    } else {
                                        totalDistanceCm += dailyTotals.getSteps() * stepLength;
                                    }
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total distance: ", (Throwable) e);
            }
            return ((float) totalDistanceCm) * 0.01f;
        }

        private float getDistanceGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int distanceGoal = activityUser.getDistanceGoalMeters();
            float goalFactor = getDistanceTotal() / distanceGoal;
            if (goalFactor > 1.0f) {
                return 1.0f;
            }
            return goalFactor;
        }

        private long getActiveMinutesTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            long totalActiveMinutes = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    totalActiveMinutes += getActiveMinutes(dev, dbHandler);
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total amount of activity: ", (Throwable) e);
            }
            return totalActiveMinutes;
        }

        private float getActiveMinutesGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int activeTimeGoal = activityUser.getActiveTimeGoalMinutes();
            float goalFactor = ((float) getActiveMinutesTotal()) / activeTimeGoal;
            if (goalFactor > 1.0f) {
                return 1.0f;
            }
            return goalFactor;
        }

        private long getActiveMinutes(GBDevice gbDevice, DBHandler db) {
            ActivitySession stepSessionsSummary = new ActivitySession();
            List<? extends ActivitySample> activitySamples = getAllSamples(db, gbDevice);
            StepAnalysis stepAnalysis = new StepAnalysis();
            boolean isEmptySummary = false;
            if (activitySamples != null) {
                List<ActivitySession> stepSessions = stepAnalysis.calculateStepSessions(activitySamples);
                if (stepSessions.toArray().length == 0) {
                    isEmptySummary = true;
                }
                stepSessionsSummary = stepAnalysis.calculateSummary(stepSessions, isEmptySummary);
            }
            long duration = stepSessionsSummary.getEndTime().getTime() - stepSessionsSummary.getStartTime().getTime();
            return (duration / 1000) / 60;
        }

        private int getHeartRate() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            this.heartRate = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    List<? extends ActivitySample> activitySamples = getAllSamples(dbHandler, dev);
                                    int hr = 0;
                                    for (ActivitySample row : activitySamples) {
                                        if (row.getHeartRate() > 0 && row.getHeartRate() < 255) {
                                            hr = row.getHeartRate();
                                        }
                                    }
                                    this.heartRate += hr;
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total heart rate: ", (Throwable) e);
            }
            return this.heartRate;
        }

        private int getCalories() {
            return this.calories;
        }

        private String getStress() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            this.stress = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    DeviceCoordinator coordinator = dev.getDeviceCoordinator();
                                    if (coordinator.supportsStressMeasurement()) {
                                        TimeSampleProvider<? extends StressSample> stressProvider = coordinator.getStressSampleProvider(dev, dbHandler.getDaoSession());
                                        List<? extends StressSample> stressSample = stressProvider.getAllSamples(this.timeFrom * 1000, this.timeTo * 1000);
                                        int strs = 0;
                                        for (StressSample row : stressSample) {
                                            if (row.getStress() > 0) {
                                                strs = row.getStress();
                                            }
                                        }
                                        this.stress += strs;
                                    }
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total stress: ", (Throwable) e);
            }
            return this.stress == 0 ? "-" : this.stress + StringUtils.SPACE + getStressType(this.stress, new int[]{1, 30, 60, 80});
        }

        private String getStressType(int stress, int[] stressRanges) {
            if (stress < stressRanges[0]) {
                return "";
            }
            if (stress < stressRanges[1]) {
                return "(relaxed)";
            }
            if (stress < stressRanges[2]) {
                return "(normal)";
            }
            if (stress < stressRanges[3]) {
                return "(medium)";
            }
            return "(high)";
        }

        private int getBloodOxygen() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            this.bloodOxygen = 0;
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if (this.showAllDevices || this.showDeviceList.contains(dev.getAddress())) {
                                if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                                    DeviceCoordinator coordinator = dev.getDeviceCoordinator();
                                    if (coordinator.supportsSpo2(dev)) {
                                        TimeSampleProvider<? extends Spo2Sample> spo2Provider = coordinator.getSpo2SampleProvider(dev, dbHandler.getDaoSession());
                                        List<? extends Spo2Sample> spo2Sample = spo2Provider.getAllSamples(this.timeFrom * 1000, this.timeTo * 1000);
                                        int spo2 = 0;
                                        for (Spo2Sample row : spo2Sample) {
                                            if (row.getSpo2() > 0) {
                                                spo2 = row.getSpo2();
                                            }
                                        }
                                        this.bloodOxygen += spo2;
                                    }
                                }
                            }
                        }
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not calculate total blood oxygen: ", (Throwable) e);
            }
            return this.bloodOxygen;
        }

        private int getBloodPressure() {
            return this.bloodPressure;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device) {
            SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
            return provider.getAllActivitySamples(this.timeFrom, this.timeTo);
        }

        protected SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
            DeviceCoordinator coordinator = device.getDeviceCoordinator();
            return coordinator.getSampleProvider(device, db.getDaoSession());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public List<BaseActivitySummary> getWorkoutSamples(DBHandler db) {
            return db.getDaoSession().getBaseActivitySummaryDao().queryBuilder().where(BaseActivitySummaryDao.Properties.StartTime.m413gt(new Date(this.timeFrom * 1000)), BaseActivitySummaryDao.Properties.EndTime.m417lt(new Date(this.timeTo * 1000))).build().list();
        }

        private void put(String key, Serializable value) {
            this.genericData.put(key, value);
        }

        private Serializable get(String key) {
            return this.genericData.get(key);
        }

        private Serializable computeIfAbsent(String key, final Supplier<Serializable> supplier) {
            return (Serializable) Map.EL.computeIfAbsent(this.genericData, key, new Function() { // from class: id.icapps.savera.activities.MySleep$MyData$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return MySleep.MyData.lambda$computeIfAbsent$0(Supplier.this, (String) obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Serializable lambda$computeIfAbsent$0(Supplier supplier, String absent) {
            return (Serializable) supplier.get();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: classes5.dex */
        public static class GeneralizedActivity implements Serializable {
            public ActivityKind activityKind;
            public long timeFrom;
            public long timeTo;

            public GeneralizedActivity(ActivityKind activityKind, long timeFrom, long timeTo) {
                this.activityKind = activityKind;
                this.timeFrom = timeFrom;
                this.timeTo = timeTo;
            }

            public String toString() {
                return "Generalized activity: timeFrom=" + this.timeFrom + ", timeTo=" + this.timeTo + ", activityKind=" + this.activityKind + ", calculated duration: " + (this.timeTo - this.timeFrom) + " seconds";
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public class ClockChart extends AsyncTask<Void, Void, Void> {
        private final TreeMap<Long, ActivityKind> activityTimestamps;
        private MyData data;
        private ImageView view;

        private ClockChart(ImageView view, MyData data) {
            this.activityTimestamps = new TreeMap<>();
            this.view = view;
            this.data = data;
        }

        private void addActivity(long timeFrom, long timeTo, ActivityKind activityKind) {
            for (long i = timeFrom; i <= timeTo; i++) {
                if (this.activityTimestamps.get(Long.valueOf(i)) == null) {
                    this.activityTimestamps.put(Long.valueOf(i), activityKind);
                } else {
                    switch (this.activityTimestamps.get(Long.valueOf(i))) {
                        case EXERCISE:
                            break;
                        case ACTIVITY:
                            if (activityKind == ActivityKind.EXERCISE) {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            } else {
                                break;
                            }
                        case DEEP_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case LIGHT_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case REM_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case AWAKE_SLEEP:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP && activityKind != ActivityKind.REM_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                        case SLEEP_ANY:
                        case NOT_MEASURED:
                            if (activityKind != ActivityKind.EXERCISE && activityKind != ActivityKind.ACTIVITY && activityKind != ActivityKind.DEEP_SLEEP && activityKind != ActivityKind.LIGHT_SLEEP && activityKind != ActivityKind.REM_SLEEP && activityKind != ActivityKind.AWAKE_SLEEP) {
                                break;
                            } else {
                                this.activityTimestamps.put(Long.valueOf(i), activityKind);
                                break;
                            }
                            break;
                        default:
                            this.activityTimestamps.put(Long.valueOf(i), activityKind);
                            break;
                    }
                }
            }
        }

        private void calculateWornSessions(List<ActivitySample> samples) {
            int firstTimestamp = 0;
            int lastTimestamp = 0;
            for (ActivitySample sample : samples) {
                if (sample.getHeartRate() >= 10 || firstTimestamp != 0) {
                    if (firstTimestamp == 0) {
                        firstTimestamp = sample.getTimestamp();
                    }
                    if (lastTimestamp == 0) {
                        lastTimestamp = sample.getTimestamp();
                    }
                    if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate()) && sample.getTimestamp() > this.data.hrIntervalSecs + lastTimestamp && firstTimestamp != lastTimestamp) {
                        MySleep.LOG.debug("Registered worn session from {} to {}", Integer.valueOf(firstTimestamp), Integer.valueOf(lastTimestamp));
                        addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
                        if (sample.getHeartRate() < 10) {
                            firstTimestamp = 0;
                            lastTimestamp = 0;
                        } else {
                            firstTimestamp = sample.getTimestamp();
                            lastTimestamp = sample.getTimestamp();
                        }
                    } else if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
                        lastTimestamp = sample.getTimestamp();
                    }
                }
            }
            if (firstTimestamp != lastTimestamp) {
                MySleep.LOG.debug("Registered worn session from {} to {}", Integer.valueOf(firstTimestamp), Integer.valueOf(lastTimestamp));
                addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
            }
        }

        private void createGeneralizedActivities() {
            long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
            long midDaySecond = this.data.timeTo - 43200;
            MyData.GeneralizedActivity previous = null;
            for (Map.Entry<Long, ActivityKind> activity : this.activityTimestamps.entrySet()) {
                long timestamp = activity.getKey().longValue();
                ActivityKind activityKind = activity.getValue();
                if (previous == null || previous.activityKind != activityKind || ((!MySleep.this.mode_24h && timestamp == midDaySecond) || ((!MySleep.this.mode_24h && timestamp == midDaySecond - 86400) || timestamp == this.data.timeTo - 86400 || timestamp == currentTime - 86400 || previous.timeTo < timestamp - 60))) {
                    previous = new MyData.GeneralizedActivity(activityKind, timestamp, timestamp);
                    this.data.generalizedActivities.add(previous);
                } else {
                    previous.timeTo = timestamp;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... params) {
            List<BaseActivitySummary> activitySummaries;
            long nanoStart = System.nanoTime();
            this.data.generalizedActivities.clear();
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            List<ActivitySample> allActivitySamples = new ArrayList<>();
            List<ActivitySession> stepSessions = new ArrayList<>();
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                int idx = 0;
                try {
                    for (GBDevice dev : devices) {
                        if (idx <= 0) {
                            idx++;
                            if ((this.data.showAllDevices || this.data.showDeviceList.contains(dev.getAddress())) && dev.getDeviceCoordinator().supportsActivityTracking()) {
                                List<? extends ActivitySample> activitySamples = this.data.getAllSamples(dbHandler, dev);
                                allActivitySamples.addAll(activitySamples);
                                StepAnalysis stepAnalysis = new StepAnalysis();
                                stepSessions.addAll(stepAnalysis.calculateStepSessions(activitySamples));
                            }
                        }
                    }
                    List<BaseActivitySummary> activitySummaries2 = this.data.getWorkoutSamples(dbHandler);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    activitySummaries = activitySummaries2;
                } finally {
                }
            } catch (Exception e) {
                MySleep.LOG.warn("Could not retrieve activity amounts: ", (Throwable) e);
                activitySummaries = null;
            }
            Collections.sort(allActivitySamples, new Comparator() { // from class: id.icapps.savera.activities.MySleep$ClockChart$$ExternalSyntheticLambda0
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    int compareTo;
                    compareTo = Integer.valueOf(((ActivitySample) obj).getTimestamp()).compareTo(Integer.valueOf(((ActivitySample) obj2).getTimestamp()));
                    return compareTo;
                }
            });
            calculateWornSessions(allActivitySamples);
            for (ActivitySample sample : allActivitySamples) {
                if (sample.getKind() == ActivityKind.NOT_WORN || (sample.getKind() != ActivityKind.NOT_MEASURED && ActivityKind.isSleep(sample.getKind()))) {
                    addActivity(sample.getTimestamp(), sample.getTimestamp() + 60, sample.getKind());
                }
            }
            if (activitySummaries != null) {
                for (BaseActivitySummary baseActivitySummary : activitySummaries) {
                    addActivity(baseActivitySummary.getStartTime().getTime() / 1000, baseActivitySummary.getEndTime().getTime() / 1000, ActivityKind.EXERCISE);
                }
            }
            for (ActivitySession session : stepSessions) {
                addActivity(session.getStartTime().getTime() / 1000, session.getEndTime().getTime() / 1000, ActivityKind.ACTIVITY);
            }
            createGeneralizedActivities();
            long nanoEnd = System.nanoTime();
            long executionTime = (nanoEnd - nanoStart) / 1000000;
            MySleep.LOG.debug("fillData for {} took {}ms", getClass().getSimpleName(), Long.valueOf(executionTime));
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void unused) {
            super.onPostExecute((ClockChart) unused);
            try {
                this.view.setImageBitmap(MySleep.this.drawClock(this.data));
            } catch (Exception e) {
                MySleep.LOG.error("calling drawClock() failed", (Throwable) e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x0516, code lost:
    
        if (r0.timeFrom >= r43) goto L54;
     */
    /* JADX WARN: Removed duplicated region for block: B:117:0x0669 A[Catch: all -> 0x07fe, TryCatch #13 {all -> 0x07fe, blocks: (B:97:0x0643, B:99:0x0649, B:100:0x0650, B:101:0x07e9, B:117:0x0669, B:119:0x0670, B:122:0x067d, B:124:0x0683, B:125:0x0688, B:126:0x06a1, B:128:0x06a7, B:131:0x06af, B:133:0x06b5, B:136:0x06c2, B:138:0x06c8, B:139:0x06cd, B:140:0x06e6, B:142:0x06ec, B:145:0x06f9, B:147:0x06ff, B:148:0x0704, B:149:0x071d, B:151:0x0723, B:154:0x0730, B:156:0x0736, B:157:0x073b, B:158:0x0754, B:160:0x075a, B:163:0x0767, B:165:0x076d, B:166:0x0772, B:167:0x078a, B:170:0x0797, B:172:0x079d, B:173:0x07a2, B:174:0x07ba, B:177:0x07c7, B:179:0x07cd, B:180:0x07d2), top: B:96:0x0643 }] */
    /* JADX WARN: Removed duplicated region for block: B:84:0x05e2  */
    /* JADX WARN: Removed duplicated region for block: B:92:0x0635 A[Catch: all -> 0x0805, TRY_LEAVE, TryCatch #3 {all -> 0x0805, blocks: (B:90:0x0627, B:92:0x0635), top: B:89:0x0627 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public android.graphics.Bitmap drawClock(id.icapps.savera.activities.MySleep.MyData r52) {
        /*
            Method dump skipped, instructions count: 2605
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.MySleep.drawClock(id.icapps.savera.activities.MySleep$MyData):android.graphics.Bitmap");
    }

    private void setupActivityChart() {
        this.activityChart.setBackgroundColor(this.BACKGROUND_COLOR);
        this.activityChart.getDescription().setTextColor(this.DESCRIPTION_COLOR);
        configureBarLineChartDefaults(this.activityChart);
        XAxis x = this.activityChart.getXAxis();
        x.setDrawLabels(true);
        x.setDrawGridLines(false);
        x.setEnabled(true);
        x.setTextColor(this.CHART_TEXT_COLOR);
        x.setDrawLimitLinesBehindData(true);
        YAxis y = this.activityChart.getAxisLeft();
        y.setDrawGridLines(false);
        y.setAxisMaximum(1.0f);
        y.setAxisMinimum(0.0f);
        y.setDrawTopYLabelEntry(false);
        y.setTextColor(this.CHART_TEXT_COLOR);
        y.setEnabled(true);
    }

    private boolean supportsHeartrate(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsHeartRateMeasurement(device);
    }

    private int getIndexOfActivity(ActivityKind kind) {
        switch (kind) {
            case DEEP_SLEEP:
                return 0;
            case LIGHT_SLEEP:
                return 1;
            case REM_SLEEP:
                return 2;
            case AWAKE_SLEEP:
                return 3;
            case SLEEP_ANY:
            case NOT_MEASURED:
            default:
                return 5;
            case NOT_WORN:
                return 4;
        }
    }

    protected Entry createLineEntry(float value, int xValue) {
        return new Entry(xValue, value);
    }

    private boolean supportsRemSleep(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsRemSleep();
    }

    private boolean supportsAwakeSleep(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsAwakeSleep();
    }

    protected void configureChartDefaults(Chart<?> chart) {
        chart.getXAxis().setValueFormatter(new TimestampValueFormatter());
        chart.getDescription().setText("");
        chart.setNoDataText(getString(C1661R.string.chart_no_data_synchronize));
        chart.setHighlightPerTapEnabled(false);
        chart.setTouchEnabled(true);
    }

    protected void configureBarLineChartDefaults(BarLineChartBase<?> chart) {
        configureChartDefaults(chart);
        if (chart instanceof BarChart) {
            ((BarChart) chart).setFitBars(true);
        }
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setDrawGridBackground(false);
    }

    protected LineDataSet createDataSet(List<Entry> values, Integer color, String label) {
        LineDataSet set1 = new LineDataSet(values, label);
        set1.setColor(color.intValue());
        set1.setDrawFilled(true);
        set1.setDrawCircles(false);
        set1.setFillColor(color.intValue());
        set1.setFillAlpha(255);
        set1.setDrawValues(false);
        set1.setValueTextColor(this.CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.LEFT);
        return set1;
    }

    protected LineDataSet createHeartrateSet(List<Entry> values, String label) {
        LineDataSet set1 = new LineDataSet(values, label);
        set1.setLineWidth(2.2f);
        set1.setColor(this.HEARTRATE_COLOR);
        set1.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        set1.setCubicIntensity(0.1f);
        set1.setDrawCircles(false);
        set1.setDrawValues(true);
        set1.setValueTextColor(this.CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.RIGHT);
        return set1;
    }

    private float calculateIntensitySum(List<Float> samples) {
        float result = 0.0f;
        for (Float sample : samples) {
            result += sample.floatValue();
        }
        return result;
    }

    private float calculateSumOfInts(List<Integer> samples) {
        float result = 0.0f;
        for (Integer sample : samples) {
            result += sample.intValue();
        }
        return result;
    }

    private Triple<Float, Integer, Integer> calculateHrData(List<? extends ActivitySample> samples) {
        int length = samples.toArray().length;
        Float valueOf = Float.valueOf(0.0f);
        if (length < 1) {
            return Triple.m949of(valueOf, 0, 0);
        }
        List<Integer> heartRateValues = new ArrayList<>();
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        for (ActivitySample sample : samples) {
            if (sample.getKind() == ActivityKind.LIGHT_SLEEP || sample.getKind() == ActivityKind.DEEP_SLEEP) {
                int heartRate = sample.getHeartRate();
                if (heartRateUtilsInstance.isValidHeartRateValue(heartRate)) {
                    heartRateValues.add(Integer.valueOf(heartRate));
                }
            }
        }
        if (heartRateValues.toArray().length < 1) {
            return Triple.m949of(valueOf, 0, 0);
        }
        int min = ((Integer) Collections.min(heartRateValues)).intValue();
        int max = ((Integer) Collections.max(heartRateValues)).intValue();
        int count = heartRateValues.toArray().length;
        float sum = calculateSumOfInts(heartRateValues);
        float average = sum / count;
        return Triple.m949of(Float.valueOf(average), Integer.valueOf(min), Integer.valueOf(max));
    }

    private Triple<Float, Float, Float> calculateIntensityData(List<? extends ActivitySample> samples) {
        int length = samples.toArray().length;
        Float valueOf = Float.valueOf(0.0f);
        if (length < 1) {
            return Triple.m949of(valueOf, valueOf, valueOf);
        }
        List<Float> allIntensities = new ArrayList<>();
        for (ActivitySample s : samples) {
            if (s.getKind() == ActivityKind.LIGHT_SLEEP || s.getKind() == ActivityKind.DEEP_SLEEP) {
                float intensity = s.getIntensity();
                allIntensities.add(Float.valueOf(intensity));
            }
        }
        if (allIntensities.toArray().length < 1) {
            return Triple.m949of(valueOf, valueOf, valueOf);
        }
        Float min = (Float) Collections.min(allIntensities);
        Float max = (Float) Collections.max(allIntensities);
        Float sum = Float.valueOf(calculateIntensitySum(allIntensities));
        return Triple.m949of(sum, min, max);
    }

    private void refreshChart() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices.toArray().length > 0) {
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    List<? extends ActivitySample> samples = this.myData1.getAllSamples(dbHandler, devices.get(0));
                    DefaultChartsData<LineData> chartsData = defChartsData(devices.get(0), samples);
                    Triple<Float, Integer, Integer> hrData = calculateHrData(samples);
                    Triple<Float, Float, Float> intensityData = calculateIntensityData(samples);
                    MyChartsData mcd = new MyChartsData(chartsData, hrData.getLeft().floatValue(), hrData.getMiddle().intValue(), hrData.getRight().intValue(), intensityData.getLeft().floatValue(), intensityData.getMiddle().floatValue(), intensityData.getRight().floatValue());
                    this.activityChart.setData(null);
                    this.activityChart.getXAxis().setValueFormatter(mcd.getChartsData().getXValueFormatter());
                    this.activityChart.getAxisLeft().setDrawLabels(false);
                    this.activityChart.setData(mcd.getChartsData().getData());
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                LOG.warn("Could not get charts data: ", (Throwable) e);
            }
        }
    }

    private DefaultChartsData<LineData> defChartsData(GBDevice gbDevice, List<? extends ActivitySample> samples) {
        TimestampTranslation tsTranslation;
        String str;
        TimestampTranslation tsTranslation2 = new TimestampTranslation();
        String str2 = "HH:mm";
        if (samples.isEmpty()) {
            LineData lineData = new LineData();
            ValueFormatter xValueFormatter = new SampleXLabelFormatter(tsTranslation2, "HH:mm");
            return new DefaultChartsData<>(lineData, xValueFormatter);
        }
        ActivityKind last_type = ActivityKind.UNKNOWN;
        float value = 0.0f;
        int numEntries = samples.size();
        List<List<Entry>> entries = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            entries.add(new ArrayList<>());
        }
        boolean hr = supportsHeartrate(gbDevice);
        List<Entry> heartrateEntries = hr ? new ArrayList<>(numEntries) : null;
        int lastHrSampleIndex = -1;
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        int i2 = 0;
        while (i2 < numEntries) {
            ActivitySample sample = samples.get(i2);
            ActivityKind type = sample.getKind();
            int ts = tsTranslation2.shorten(sample.getTimestamp());
            float last_value = value;
            int numEntries2 = numEntries;
            if (type != ActivityKind.NOT_WORN) {
                if (ActivityKind.isSleep(type) && sample.getIntensity() < 0.0f) {
                    switch (type) {
                        case DEEP_SLEEP:
                            value = 0.1f;
                            break;
                        case LIGHT_SLEEP:
                            value = 0.15f;
                            break;
                        case REM_SLEEP:
                            value = 0.2f;
                            break;
                        case AWAKE_SLEEP:
                        case SLEEP_ANY:
                            value = 0.25f;
                            break;
                        default:
                            value = 0.01f;
                            break;
                    }
                } else {
                    value = sample.getIntensity();
                }
            } else {
                value = 0.01f;
            }
            boolean interpolate = (last_type == ActivityKind.NOT_WORN || type == ActivityKind.NOT_WORN) ? false : true;
            float interpolation_value = interpolate ? value : last_value;
            int index = getIndexOfActivity(type);
            int last_index = getIndexOfActivity(last_type);
            if (last_type != type) {
                tsTranslation = tsTranslation2;
                str = str2;
                entries.get(index).add(createLineEntry(0.0f, ts));
                entries.get(last_index).add(createLineEntry(interpolation_value, ts));
                entries.get(last_index).add(createLineEntry(0.0f, ts));
            } else {
                tsTranslation = tsTranslation2;
                str = str2;
            }
            entries.get(index).add(createLineEntry(value, ts));
            if (hr && type != ActivityKind.NOT_WORN && heartRateUtilsInstance.isValidHeartRateValue(sample.getHeartRate())) {
                if (lastHrSampleIndex > -1 && ts - lastHrSampleIndex > 18000) {
                    heartrateEntries.add(createLineEntry(0.0f, lastHrSampleIndex + 1));
                    heartrateEntries.add(createLineEntry(0.0f, ts - 1));
                }
                heartrateEntries.add(createLineEntry(sample.getHeartRate(), ts));
                lastHrSampleIndex = ts;
            }
            last_type = type;
            i2++;
            numEntries = numEntries2;
            tsTranslation2 = tsTranslation;
            str2 = str;
        }
        TimestampTranslation tsTranslation3 = tsTranslation2;
        String str3 = str2;
        List<ILineDataSet> lineDataSets = new ArrayList<>();
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.ACTIVITY)), this.akActivity.color, ActivitySummaryEntries.GROUP_ACTIVITY));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.DEEP_SLEEP)), this.akDeepSleep.color, "Deep Sleep"));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.LIGHT_SLEEP)), this.akLightSleep.color, "Light Sleep"));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.NOT_WORN)), this.akNotWorn.color, "Not worn"));
        if (supportsRemSleep(gbDevice)) {
            lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.REM_SLEEP)), this.akRemSleep.color, "REM Sleep"));
        }
        if (supportsAwakeSleep(gbDevice)) {
            lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.AWAKE_SLEEP)), this.akAwakeSleep.color, "Awake Sleep"));
        }
        if (hr && !heartrateEntries.isEmpty()) {
            LineDataSet heartrateSet = createHeartrateSet(heartrateEntries, "Heart Rate");
            lineDataSets.add(heartrateSet);
        }
        LineData lineData2 = new LineData(lineDataSets);
        ValueFormatter xValueFormatter2 = new SampleXLabelFormatter(tsTranslation3, str3);
        return new DefaultChartsData<>(lineData2, xValueFormatter2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public static class MyChartsData extends ChartsData {
        private final DefaultChartsData<LineData> chartsData;
        private final float heartRateAverage;
        private int heartRateAxisMax;
        private int heartRateAxisMin;
        private float intensityAxisMax;
        private float intensityAxisMin;
        private float intensityTotal;

        public MyChartsData(DefaultChartsData<LineData> chartsData, float heartRateAverage, int heartRateAxisMin, int heartRateAxisMax, float intensityTotal, float intensityAxisMin, float intensityAxisMax) {
            this.chartsData = chartsData;
            this.heartRateAverage = heartRateAverage;
            this.heartRateAxisMax = heartRateAxisMax;
            this.heartRateAxisMin = heartRateAxisMin;
            this.intensityTotal = intensityTotal;
            this.intensityAxisMin = intensityAxisMin;
            this.intensityAxisMax = intensityAxisMax;
        }

        public DefaultChartsData<LineData> getChartsData() {
            return this.chartsData;
        }

        public float getHeartRateAverage() {
            return this.heartRateAverage;
        }

        public int getHeartRateAxisMax() {
            return this.heartRateAxisMax;
        }

        public int getHeartRateAxisMin() {
            return this.heartRateAxisMin;
        }

        public float getIntensityAxisMax() {
            return this.intensityAxisMax;
        }

        public float getIntensityAxisMin() {
            return this.intensityAxisMin;
        }

        public float getIntensityTotal() {
            return this.intensityTotal;
        }
    }
}
