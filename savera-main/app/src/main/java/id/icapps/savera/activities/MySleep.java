package id.icapps.savera.activities;

import static id.icapps.savera.model.DailyTotals.getTotalsSleepForActivityAmounts;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.format.DateFormat;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;

import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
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
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiDailySummarySampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiSleepStageSampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiSleepTimeSampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.XiaomiSleepStageSample;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.entities.XiaomiDailySummarySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;

public class MySleep extends Fragment {
    private static final Logger LOG = LoggerFactory.getLogger(MySleep.class);
    private static Calendar now = GregorianCalendar.getInstance();
    private TextView textDate, arrowLeft, arrowRight;
    private TextView tvSleepQualityPercent, tvSleepQualityLevel, tvSleepTotal;
    private TextView tvAwakeCount, tvCompDeep, tvCompLight, tvCompRem;
    private TextView tvPhysHeart, tvPhysSpo2, tvPhysStress;
    private View viewCompDeep, viewCompLight, viewCompRem, viewCompAwake;
    private LineChart dayChart, nightChart;
    private BarChart sleepHistoryChart;
    private final Map<String, AbstractDashboardWidget> widgetMap = new HashMap<>();
    private MyData myData1 = new MyData();
    private MyData myData2 = new MyData();
    private boolean isConfigChanged = false;
    private boolean mode_24h;

    public static final String ACTION_CONFIG_CHANGE = "id.icapps.savera.activities.dashboardfragment.action.config_change";
    public static final float Y_VALUE_DEEP_SLEEP = 0.01f;

    private ActivityResultLauncher<Intent> calendarLauncher;
    private final ActivityResultCallback<ActivityResult> calendarCallback = result -> {
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
            long timeMillis = result.getData().getLongExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, 0);
            if (timeMillis != 0) {
                now.setTimeInMillis(timeMillis);
                fullRefresh();
            }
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
    final int color_awake_sleep = Color.rgb(111, 164, 62);
    final int color_text = Color.rgb(0x00, 0x00, 0x00);
    final int color_stripe = Color.argb(50, 0x00, 0x00, 0x00);

    protected static final class ActivityConfig {
        public final ActivityKind type;
        public final String label;
        public final Integer color;

        public ActivityConfig(ActivityKind kind, String label, Integer color) {
            this.type = kind;
            this.label = label;
            this.color = color;
        }
    }

    protected ActivityConfig akActivity;
    protected ActivityConfig akLightSleep;
    protected ActivityConfig akDeepSleep;
    protected ActivityConfig akRemSleep;
    protected ActivityConfig akAwakeSleep;
    protected ActivityConfig akNotWorn;

    protected int BACKGROUND_COLOR;
    protected int DESCRIPTION_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int LEGEND_TEXT_COLOR;
    protected int HEARTRATE_COLOR;
    protected int HEARTRATE_FILL_COLOR;
    protected int SPO2_COLOR;
    protected int STRESS_COLOR;
    protected int AK_ACTIVITY_COLOR;
    protected int AK_DEEP_SLEEP_COLOR;
    protected int AK_REM_SLEEP_COLOR;
    protected int AK_AWAKE_SLEEP_COLOR;
    protected int AK_LIGHT_SLEEP_COLOR;
    protected int AK_NOT_WORN_COLOR;

    protected String HEARTRATE_LABEL;
    protected String HEARTRATE_AVERAGE_LABEL;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;
            switch (action) {
                case GBApplication.ACTION_NEW_DATA:
                    refresh();
                    break;
                case GBDevice.ACTION_DEVICE_CHANGED:
                    refresh();
                    break;
                case ACTION_CONFIG_CHANGE:
                    isConfigChanged = true;
                    break;
            }
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(R.layout.my_sleep, container, false);

        Prefs prefs = GBApplication.getPrefs();
        mode_24h = prefs.getBoolean("dashboard_widget_today_24h", true);

        calendarLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                calendarCallback
        );        textDate = view.findViewById(R.id.dashboard_date);
        dayChart = view.findViewById(R.id.sleepchart_day);
        nightChart = view.findViewById(R.id.sleepchart_night);
        sleepHistoryChart = view.findViewById(R.id.sleep_history_chart);
        tvSleepQualityPercent = view.findViewById(R.id.tvSleepQualityPercent);
        tvSleepQualityLevel = view.findViewById(R.id.tvSleepQualityLevel);
        tvSleepTotal = view.findViewById(R.id.tvSleepTotal);
        tvAwakeCount = view.findViewById(R.id.tvAwakeCount);
        tvCompDeep = view.findViewById(R.id.tvCompDeep);
        tvCompLight = view.findViewById(R.id.tvCompLight);
        tvCompRem = view.findViewById(R.id.tvCompRem);
        tvPhysHeart = view.findViewById(R.id.tvPhysHeart);
        tvPhysSpo2 = view.findViewById(R.id.tvPhysSpo2);
        tvPhysStress = view.findViewById(R.id.tvPhysStress);
        viewCompDeep = view.findViewById(R.id.viewCompDeep);
        viewCompLight = view.findViewById(R.id.viewCompLight);
        viewCompRem = view.findViewById(R.id.viewCompRem);
        viewCompAwake = view.findViewById(R.id.viewCompAwake);

        assert getActivity() != null;
        now = ((HomeActivity) getActivity()).getDateNow();

        arrowLeft = view.findViewById(R.id.arrow_left);
        arrowLeft.setOnClickListener(v -> {
            now.add(Calendar.DAY_OF_MONTH, -1);
            refresh();
        });
        arrowRight = view.findViewById(R.id.arrow_right);
        arrowRight.setOnClickListener(v -> {
            Calendar today = GregorianCalendar.getInstance();
            if (!DateTimeUtils.isSameDay(today, now)) {
                now.add(Calendar.DAY_OF_MONTH, 1);
                refresh();
            }
        });

        TypedValue runningColor = new TypedValue();
        BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        LEGEND_TEXT_COLOR = DESCRIPTION_COLOR = GBApplication.getTextColor(getContext());
        CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
        HEARTRATE_COLOR = ContextCompat.getColor(getContext(), R.color.chart_heartrate);
        HEARTRATE_FILL_COLOR = ContextCompat.getColor(getContext(), R.color.chart_heartrate_fill);
        SPO2_COLOR = Color.parseColor("#00E80B");
        STRESS_COLOR = Color.parseColor("#F2DF00");

        getContext().getTheme().resolveAttribute(R.attr.chart_activity, runningColor, true);
        AK_ACTIVITY_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(R.attr.chart_deep_sleep, runningColor, true);
        AK_DEEP_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(R.attr.chart_light_sleep, runningColor, true);
        AK_LIGHT_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(R.attr.chart_rem_sleep, runningColor, true);
        AK_REM_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(R.attr.chart_awake_sleep, runningColor, true);
        AK_AWAKE_SLEEP_COLOR = Color.WHITE;
        getContext().getTheme().resolveAttribute(R.attr.chart_not_worn, runningColor, true);
        AK_NOT_WORN_COLOR = runningColor.data;

        HEARTRATE_LABEL = getContext().getString(R.string.charts_legend_heartrate);
        HEARTRATE_AVERAGE_LABEL = getContext().getString(R.string.charts_legend_heartrate_average);

        akActivity = new ActivityConfig(ActivityKind.ACTIVITY, getString(R.string.abstract_chart_fragment_kind_activity), AK_ACTIVITY_COLOR);
        akLightSleep = new ActivityConfig(ActivityKind.LIGHT_SLEEP, getString(R.string.abstract_chart_fragment_kind_light_sleep), AK_LIGHT_SLEEP_COLOR);
        akDeepSleep = new ActivityConfig(ActivityKind.DEEP_SLEEP, getString(R.string.abstract_chart_fragment_kind_deep_sleep), AK_DEEP_SLEEP_COLOR);
        akRemSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(R.string.abstract_chart_fragment_kind_rem_sleep), AK_REM_SLEEP_COLOR);
        akAwakeSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(R.string.abstract_chart_fragment_kind_awake_sleep), AK_AWAKE_SLEEP_COLOR);
        akNotWorn = new ActivityConfig(ActivityKind.NOT_WORN, getString(R.string.abstract_chart_fragment_kind_not_worn), AK_NOT_WORN_COLOR);

        setupActivityChart(dayChart);
        setupActivityChart(nightChart);
        setupHistoryChart();
        enableDynamicChartInteraction(dayChart);
        enableDynamicChartInteraction(nightChart);

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(0);
            }
        });

        ImageButton btnCalendar = view.findViewById(R.id.btnCalendar);
        btnCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Intent intent = new Intent(requireActivity(), DashboardCalendarActivity.class);
                intent.putExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, now.getTimeInMillis());
                calendarLauncher.launch(intent);
            }
        });

        if (savedInstanceState != null && savedInstanceState.containsKey("dashboard_data") && myData1.isEmpty()) {
            myData1 = (MyData) savedInstanceState.getSerializable("dashboard_data");
        } else if (myData1.isEmpty()) {
            reloadPreferences();
        }

        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction(ACTION_CONFIG_CHANGE);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mReceiver, filterLocal);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isConfigChanged) {
            isConfigChanged = false;
            fullRefresh();
        } else if (myData1.isEmpty() || !widgetMap.containsKey("today")) {
            refresh();
        }
    }

    @Override
    public void onDestroy() {
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mReceiver);
        super.onDestroy();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("dashboard_data", myData1);
    }

    private void fullRefresh() {
        widgetMap.clear();
        refresh();
    }

    private void refresh() {
        now.set(Calendar.HOUR_OF_DAY, 23);
        now.set(Calendar.MINUTE, 59);
        now.set(Calendar.SECOND, 59);
        myData1.clear();
        myData2.clear();
        reloadPreferences();
        draw();
        assert getActivity() != null;
        ((HomeActivity) getActivity()).setDateNow(now);
        refreshChart();
    }

    private void reloadPreferences() {
        Prefs prefs = GBApplication.getPrefs();
        final String preferredDeviceAddress = getPreferredSleepDeviceAddress();

        myData1.showAllDevices = prefs.getBoolean("dashboard_devices_all", true);
        myData1.showDeviceList = prefs.getStringSet("dashboard_devices_multiselect", new HashSet<>());
        myData1.preferredDeviceAddress = preferredDeviceAddress;
        myData1.hrIntervalSecs = prefs.getInt("dashboard_widget_today_hr_interval", 1) * 60;
        myData1.timeTo = (int) (now.getTimeInMillis() / 1000);
        myData1.timeFrom = DateTimeUtils.shiftDays(myData1.timeTo, -1);

        myData2.showAllDevices = myData1.showAllDevices;
        myData2.showDeviceList = myData1.showDeviceList;
        myData2.preferredDeviceAddress = myData1.preferredDeviceAddress;
        myData2.timeTo = myData1.timeTo - (24 * 3600);
        myData2.timeFrom = myData1.timeFrom - (24 * 3600);
    }

    private boolean isUsableMacAddress(@Nullable final String mac) {
        if (mac == null) {
            return false;
        }
        final String trimmed = mac.trim();
        return !trimmed.isEmpty() && !"null".equalsIgnoreCase(trimmed) && !"00:00:00:00:00:00".equals(trimmed);
    }

    @Nullable
    private String getPreferredSleepDeviceAddress() {
        final List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        String miband9ActiveConnectedAddress = null;
        String connectedAddress = null;
        String fallbackAddress = null;

        for (final GBDevice dev : devices) {
            if (dev.getDeviceCoordinator() == null || !dev.getDeviceCoordinator().supportsActivityTracking()) {
                continue;
            }

            final String address = isUsableMacAddress(dev.getAddress()) ? dev.getAddress() :
                    (isUsableMacAddress(dev.getVolatileAddress()) ? dev.getVolatileAddress() : null);
            if (address == null) {
                continue;
            }

            if (dev.isConnected() && dev.getType() == DeviceType.MIBAND9ACTIVE && miband9ActiveConnectedAddress == null) {
                miband9ActiveConnectedAddress = address;
            }
            if (dev.isConnected() && connectedAddress == null) {
                connectedAddress = address;
            }

            if (fallbackAddress == null) {
                fallbackAddress = address;
            }
        }

        if (miband9ActiveConnectedAddress != null) {
            return miband9ActiveConnectedAddress;
        }
        return connectedAddress != null ? connectedAddress : fallbackAddress;
    }

    @SuppressLint("SetTextI18n")
    private void draw() {
        Calendar today = GregorianCalendar.getInstance();

        textDate.setText(new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(now.getTime()));
        if (DateTimeUtils.isSameDay(today, now)) {
            arrowRight.setAlpha(0.5f);
        } else {
            arrowRight.setAlpha(1);
        }
        bindInsightSummary();
    }

    /**
     * This class serves as a data collection object for all data points used by the various
     * dashboard widgets. Since retrieving this data can be costly, this class makes sure it will
     * only be done once. It will be passed to every widget, making sure they have the necessary
     * data available.
     */
    private static class MyData implements Serializable {
        private static final class SleepExactSummary {
            long total;
            long light;
            long deep;
            long rem;
            long awake;
            long startTsMs;
            long endTsMs;
            int awakeCount;
        }

        private boolean showAllDevices;
        private Set<String> showDeviceList;
        private String preferredDeviceAddress;
        private int hrIntervalSecs;
        private int timeFrom;
        private int timeTo;
        private int sleepFrom;
        private int sleepTo;
        private String sleepType;
        private final List<GeneralizedActivity> generalizedActivities = Collections.synchronizedList(new ArrayList<>());
        private int stepsTotal;
        private float stepsGoalFactor;
        private long sleepTotalMinutes;
        private float sleepGoalFactor;
        private float distanceTotalMeters;
        private float distanceGoalFactor;
        private long activeMinutesTotal;
        private float activeMinutesGoalFactor;
        private long lightSleepTotalMinutes;
        private long deepSleepTotalMinutes;
        private long remSleepTotalMinutes;
        private long awakeSleepTotalMinutes;
        private long sleepToday;
        private long sleepYesterday;
        private long sleepRest;
        private int awakeCount;
        private int heartRate;
        private int calories;
        private int stress;
        private int bloodOxygen;
        private int bloodPressure;
        private final Map<String, Serializable> genericData = new ConcurrentHashMap<>();

        private void clear() {
            stepsTotal = 0;
            stepsGoalFactor = 0;
            sleepTotalMinutes = 0;
            sleepGoalFactor = 0;
            sleepType = "night";
            distanceTotalMeters = 0;
            distanceGoalFactor = 0;
            activeMinutesTotal = 0;
            activeMinutesGoalFactor = 0;
            lightSleepTotalMinutes = 0;
            deepSleepTotalMinutes = 0;
            remSleepTotalMinutes = 0;
            awakeSleepTotalMinutes = 0;
            sleepToday = 0;
            sleepYesterday = 0;
            sleepRest = 0;
            awakeCount = 0;
            heartRate = 0;
            calories = 0;
            stress = 0;
            bloodOxygen = 0;
            bloodPressure = 0;
            generalizedActivities.clear();
            genericData.clear();
        }

        private boolean isEmpty() {
            return (stepsTotal == 0 &&
                    stepsGoalFactor == 0 &&
                    sleepTotalMinutes == 0 &&
                    sleepGoalFactor == 0 &&
                    distanceTotalMeters == 0 &&
                    distanceGoalFactor == 0 &&
                    activeMinutesTotal == 0 &&
                    activeMinutesGoalFactor == 0 &&
                    genericData.isEmpty() &&
                    generalizedActivities.isEmpty());
        }

        private DailyTotals getDailyTotals(GBDevice device, DBHandler db) {
            Calendar today = GregorianCalendar.getInstance();
            today.setTimeInMillis(timeTo * 1000L);
            return DailyTotals.getDailyTotalsForDevice(device, today, db);
        }

        private String normalizeAddress(final String address) {
            return address == null ? "" : address.trim().toUpperCase(Locale.ROOT);
        }

        boolean shouldUseDevice(final GBDevice dev) {
            if (dev.getDeviceCoordinator() == null || !dev.getDeviceCoordinator().supportsActivityTracking()) {
                return false;
            }
            if (!dev.isConnected()) {
                return false;
            }

            final String devAddress = normalizeAddress(dev.getAddress());
            final String devVolatileAddress = normalizeAddress(dev.getVolatileAddress());
            final String preferred = normalizeAddress(preferredDeviceAddress);
            if (!preferred.isEmpty()) {
                final boolean matchesPreferred = preferred.equals(devAddress) || preferred.equals(devVolatileAddress);
                boolean preferredConnected = false;
                for (GBDevice candidate : GBApplication.app().getDeviceManager().getDevices()) {
                    if (candidate.getDeviceCoordinator() == null || !candidate.getDeviceCoordinator().supportsActivityTracking()) {
                        continue;
                    }
                    if (!candidate.isConnected()) {
                        continue;
                    }
                    final String candidateAddress = normalizeAddress(candidate.getAddress());
                    final String candidateVolatileAddress = normalizeAddress(candidate.getVolatileAddress());
                    if (preferred.equals(candidateAddress) || preferred.equals(candidateVolatileAddress)) {
                        preferredConnected = true;
                        break;
                    }
                }
                return preferredConnected ? matchesPreferred : true;
            }

            if (showAllDevices) {
                return true;
            }

            if (showDeviceList != null && !showDeviceList.isEmpty()) {
                return showDeviceList.contains(dev.getAddress()) || showDeviceList.contains(dev.getVolatileAddress());
            }

            // No explicit preference/list: use connected activity-tracking device.
            return true;
        }

        private int getStepsTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            int totalSteps = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        long steps = getDailyTotals(dev, dbHandler).getSteps();
                        if (steps <= 0) {
                            steps = getXiaomiDailySummaryStepsFallback(dev, dbHandler);
                        }
                        totalSteps += (int) Math.max(0, steps);
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total amount of steps: ", e);
            }
            return totalSteps;
        }

        private long getXiaomiDailySummaryStepsFallback(final GBDevice device, final DBHandler db) {
            if (!(device.getDeviceCoordinator() instanceof XiaomiCoordinator)) {
                return 0L;
            }

            try {
                final XiaomiDailySummarySampleProvider provider =
                        new XiaomiDailySummarySampleProvider(device, db.getDaoSession());

                final Calendar day = GregorianCalendar.getInstance();
                day.setTimeInMillis(timeTo * 1000L);
                day.set(Calendar.HOUR_OF_DAY, 0);
                day.set(Calendar.MINUTE, 0);
                day.set(Calendar.SECOND, 0);
                day.set(Calendar.MILLISECOND, 0);
                final long startMs = day.getTimeInMillis();
                final long endMs = startMs + (24L * 3600L * 1000L) - 1L;

                final List<XiaomiDailySummarySample> samples = provider.getAllSamples(startMs - (6L * 3600L * 1000L), endMs + (6L * 3600L * 1000L));
                XiaomiDailySummarySample best = null;
                for (final XiaomiDailySummarySample sample : samples) {
                    if (sample == null || sample.getSteps() == null || sample.getSteps() <= 0) {
                        continue;
                    }
                    final long ts = sample.getTimestamp();
                    if (ts < startMs || ts > (endMs + 6L * 3600L * 1000L)) {
                        continue;
                    }
                    if (best == null || ts > best.getTimestamp()) {
                        best = sample;
                    }
                }
                if (best != null) {
                    return best.getSteps();
                }

                final XiaomiDailySummarySample latest = provider.getLatestSample();
                if (latest != null && latest.getSteps() != null && latest.getSteps() > 0) {
                    final long maxAgeMs = 48L * 3600L * 1000L;
                    if (Math.abs((timeTo * 1000L) - latest.getTimestamp()) <= maxAgeMs) {
                        return latest.getSteps();
                    }
                }
            } catch (Exception e) {
                LOG.debug("Unable to read Xiaomi daily summary fallback steps for {}", device, e);
            }
            return 0L;
        }

        private float getStepsGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            float stepsGoal = activityUser.getStepsGoal();
            float goalFactor = getStepsTotal() / stepsGoal;
            if (goalFactor > 1) goalFactor = 1;

            return goalFactor;
        }

        private long[] getSleep(GBDevice device, DBHandler db) {
            SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
            ActivityAnalysis analysis = new ActivityAnalysis();

            Calendar today = GregorianCalendar.getInstance();
            today.setTimeInMillis(timeTo * 1000L);
            int hour = today.get(Calendar.HOUR_OF_DAY);
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);

            long[] totalT = new long[]{0, 0, 0, 0};
            long[] totalY = new long[]{0, 0, 0, 0};
            long[] totalR = new long[]{0, 0, 0, 0};

            if (hour < 12) {
                today.add(Calendar.HOUR, -6);

                int sleep1 = (int) (today.getTimeInMillis() / 1000);
                int sleep2 = sleep1 + (6 * 3600);
                int sleep3 = sleep1 + (12 * 3600);
                int sleep4 = sleep1 - (12 * 3600);

                ActivityAmounts amountToday = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep2, sleep3));
                totalT = getTotalsSleepForActivityAmounts(amountToday);
                ActivityAmounts amountYesterday = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep1, sleep2));
                totalY = getTotalsSleepForActivityAmounts(amountYesterday);
                ActivityAmounts amountRest = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep4, sleep1));
                totalR = getTotalsSleepForActivityAmounts(amountRest);

                if ((totalR[0] + totalR[1] + totalR[2]) > 60) {
                    totalR[0] = 60;
                    totalR[1] = 0;
                    totalR[2] = 0;
                }

                sleepType = "night";
            } else {
                today.add(Calendar.HOUR, 6);

                int sleep1 = (int) (today.getTimeInMillis() / 1000);
                int sleep4 = sleep1 - (12 * 3600);

                ActivityAmounts amountRest = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleep4, sleep1));
                totalR = getTotalsSleepForActivityAmounts(amountRest);

                if ((totalR[0] + totalR[1] + totalR[2]) > 60) {
                    totalR[0] = 60;
                    totalR[1] = 0;
                    totalR[2] = 0;
                }

                sleepType = "day";
            }

            sleepFrom = (int) (today.getTimeInMillis() / 1000);
            sleepTo = sleepFrom + (12 * 3600);

            ActivityAmounts amountSleep = analysis.calculateActivityAmounts(provider.getAllActivitySamples(sleepFrom, sleepTo));
            long[] totalS = getTotalsSleepForActivityAmounts(amountSleep);

            if (Objects.equals(sleepType, "day")) {
                totalT[0] = totalS[0];
                totalT[1] = totalS[1];
                totalT[2] = totalS[2];
            }

            return new long[]{totalS[0], totalS[1], totalS[2], totalS[3], (totalT[0] + totalT[1] + totalT[2]), (totalY[0] + totalY[1] + totalY[2]), (totalR[0] + totalR[1] + totalR[2])};
        }

        private long getSleepMinutesTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            sleepTotalMinutes = 0;
            lightSleepTotalMinutes = 0;
            deepSleepTotalMinutes = 0;
            remSleepTotalMinutes = 0;
            awakeSleepTotalMinutes = 0;
            sleepToday = 0;
            sleepYesterday = 0;
            sleepRest = 0;
            awakeCount = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        final SleepExactSummary exactSummary = getXiaomiExactSleepSummary(dev, dbHandler);
                        if (exactSummary != null) {
                            sleepTotalMinutes += exactSummary.total;
                            lightSleepTotalMinutes += exactSummary.light;
                            deepSleepTotalMinutes += exactSummary.deep;
                            remSleepTotalMinutes += exactSummary.rem;
                            awakeSleepTotalMinutes += exactSummary.awake;
                            sleepToday += exactSummary.total;
                            awakeCount += exactSummary.awakeCount;
                            continue;
                        }

                        long[] sleep = getSleep(dev, dbHandler);
                        sleepTotalMinutes += (sleep[0] + sleep[1] + sleep[2]);
                        lightSleepTotalMinutes += sleep[0];
                        deepSleepTotalMinutes += sleep[1];
                        remSleepTotalMinutes += sleep[2];
                        awakeSleepTotalMinutes += sleep[3];
                        sleepToday += sleep[4];
                        sleepYesterday += sleep[5];
                        sleepRest += sleep[6];
                        SampleProvider<? extends ActivitySample> provider = getProvider(dbHandler, dev);
                        awakeCount += countAwakeEpisodes(provider.getAllActivitySamples(sleepFrom, sleepTo));
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total amount of sleep: ", e);
            }
            return sleepTotalMinutes;
        }

        private SleepExactSummary getXiaomiExactSleepSummary(final GBDevice device, final DBHandler db) {
            if (!(device.getDeviceCoordinator() instanceof XiaomiCoordinator)) {
                return null;
            }
            try {
                final XiaomiSleepTimeSampleProvider provider = new XiaomiSleepTimeSampleProvider(device, db.getDaoSession());
                final Calendar dayBase = GregorianCalendar.getInstance();
                dayBase.setTimeInMillis(timeTo * 1000L);
                dayBase.set(Calendar.HOUR_OF_DAY, 0);
                dayBase.set(Calendar.MINUTE, 0);
                dayBase.set(Calendar.SECOND, 0);
                dayBase.set(Calendar.MILLISECOND, 0);
                final long dayStartMs = dayBase.getTimeInMillis();
                final long dayEndMs = dayStartMs + (24L * 3600L * 1000L);

                final long rangeFrom = dayStartMs - (12L * 3600L * 1000L);
                final long rangeTo = dayEndMs + (12L * 3600L * 1000L);
                final List<XiaomiSleepTimeSample> candidates = provider.getAllSamples(rangeFrom, rangeTo);
                if (candidates == null || candidates.isEmpty()) {
                    return null;
                }

                long sumLight = 0L;
                long sumDeep = 0L;
                long sumRem = 0L;
                long sumAwake = 0L;
                long sumTotal = 0L;
                boolean hasAnySample = false;
                long minStart = Long.MAX_VALUE;
                long maxEnd = Long.MIN_VALUE;

                for (final XiaomiSleepTimeSample sample : candidates) {
                    if (sample == null || sample.getWakeupTime() == null) {
                        continue;
                    }
                    final long start = sample.getTimestamp();
                    final long end = sample.getWakeupTime();
                    if (end <= start) {
                        continue;
                    }

                    final boolean wakeupInRange = end >= dayStartMs && end < dayEndMs;
                    final boolean overlapsRange = Math.max(start, dayStartMs) < Math.min(end, dayEndMs);
                    if (!wakeupInRange && !overlapsRange) {
                        continue;
                    }

                    hasAnySample = true;
                    minStart = Math.min(minStart, start);
                    maxEnd = Math.max(maxEnd, end);

                    final long light = sample.getLightSleepDuration() != null ? sample.getLightSleepDuration() : 0L;
                    final long deep = sample.getDeepSleepDuration() != null ? sample.getDeepSleepDuration() : 0L;
                    final long rem = sample.getRemSleepDuration() != null ? sample.getRemSleepDuration() : 0L;
                    final long awake = sample.getAwakeDuration() != null ? sample.getAwakeDuration() : 0L;
                    final long stageTotal = light + deep + rem + awake;
                    final long total = sample.getTotalDuration() != null ? sample.getTotalDuration() : stageTotal;
                    final long durationBase = Math.max(0L, total > 0 ? total : stageTotal);
                    if (durationBase <= 0) {
                        continue;
                    }

                    if (stageTotal > 0) {
                        // Scale stages to exact session total for consistency with Xiaomi summary fields.
                        final long mappedLight = Math.round((double) light * durationBase / (double) stageTotal);
                        final long mappedDeep = Math.round((double) deep * durationBase / (double) stageTotal);
                        final long mappedRem = Math.round((double) rem * durationBase / (double) stageTotal);
                        final long mappedAwake = Math.round((double) awake * durationBase / (double) stageTotal);
                        long stageMapped = mappedLight + mappedDeep + mappedRem + mappedAwake;
                        long delta = durationBase - stageMapped;

                        long adjLight = mappedLight;
                        if (delta != 0) {
                            adjLight = Math.max(0L, adjLight + delta);
                        }

                        sumLight += adjLight;
                        sumDeep += mappedDeep;
                        sumRem += mappedRem;
                        sumAwake += mappedAwake;
                    } else {
                        sumLight += durationBase;
                    }
                    sumTotal += durationBase;
                }

                if (!hasAnySample) {
                    return null;
                }

                final SleepExactSummary summary = new SleepExactSummary();
                summary.light = Math.max(0L, sumLight);
                summary.deep = Math.max(0L, sumDeep);
                summary.rem = Math.max(0L, sumRem);
                summary.awake = Math.max(0L, sumAwake);
                summary.total = Math.max(0L, sumTotal);
                summary.startTsMs = minStart;
                summary.endTsMs = maxEnd;
                summary.awakeCount = countXiaomiAwakeEpisodes(device, db, summary.startTsMs, summary.endTsMs);
                return summary;
            } catch (Exception e) {
                LOG.warn("Failed reading Xiaomi exact sleep summary", e);
                return null;
            }
        }

        private int countXiaomiAwakeEpisodes(final GBDevice device, final DBHandler db, final long startTsMs, final long endTsMs) {
            if (endTsMs <= startTsMs) {
                return 0;
            }
            try {
                final XiaomiSleepStageSampleProvider provider = new XiaomiSleepStageSampleProvider(device, db.getDaoSession());
                final List<XiaomiSleepStageSample> stages = provider.getAllSamples(startTsMs, endTsMs);
                if (stages == null || stages.isEmpty()) {
                    return 0;
                }
                int count = 0;
                int prevStage = -1;
                for (final XiaomiSleepStageSample stage : stages) {
                    if (stage == null || stage.getStage() == null) {
                        continue;
                    }
                    final int current = stage.getStage();
                    if (current == 5 && prevStage != 5) {
                        count++;
                    }
                    prevStage = current;
                }
                return count;
            } catch (Exception e) {
                LOG.debug("Failed counting Xiaomi awake episodes from stage samples", e);
                return 0;
            }
        }

        private int getAwakeCount() {
            return awakeCount;
        }

        private int countAwakeEpisodes(final List<? extends ActivitySample> samples) {
            if (samples == null || samples.isEmpty()) {
                return 0;
            }
            int count = 0;
            ActivityKind prevKind = ActivityKind.UNKNOWN;
            for (ActivitySample sample : samples) {
                if (sample == null) {
                    continue;
                }
                ActivityKind kind = sample.getKind();
                if (kind == ActivityKind.AWAKE_SLEEP && prevKind != ActivityKind.AWAKE_SLEEP) {
                    count++;
                }
                prevKind = kind;
            }
            return count;
        }

        private float getSleepMinutesGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int sleepMinutesGoal = activityUser.getSleepDurationGoal() * 60;
            float goalFactor = (float) getSleepMinutesTotal() / sleepMinutesGoal;
            if (goalFactor > 1) goalFactor = 1;

            return goalFactor;
        }

        private float getDistanceTotal() {
            ActivityUser activityUser = new ActivityUser();
            int stepLength = activityUser.getStepLengthCm();

            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            long totalDistanceCm = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        final DailyTotals dailyTotals = getDailyTotals(dev, dbHandler);
                        if (dailyTotals.getSteps() > 0 && dailyTotals.getDistance() > 0) {
                            totalDistanceCm += dailyTotals.getDistance();
                        } else {
                            totalDistanceCm += dailyTotals.getSteps() * stepLength;
                        }
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total distance: ", e);
            }
            return totalDistanceCm * 0.01f;
        }

        private float getDistanceGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int distanceGoal = activityUser.getDistanceGoalMeters();
            float goalFactor = getDistanceTotal() / distanceGoal;
            if (goalFactor > 1) goalFactor = 1;

            return goalFactor;
        }

        private long getActiveMinutesTotal() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            long totalActiveMinutes = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        totalActiveMinutes += getActiveMinutes(dev, dbHandler);
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total amount of activity: ", e);
            }
            return totalActiveMinutes;
        }

        private float getActiveMinutesGoalFactor() {
            ActivityUser activityUser = new ActivityUser();
            int activeTimeGoal = activityUser.getActiveTimeGoalMinutes();
            float goalFactor = (float) getActiveMinutesTotal() / activeTimeGoal;
            if (goalFactor > 1) goalFactor = 1;

            return goalFactor;
        }

        private long getActiveMinutes(GBDevice gbDevice, DBHandler db) {
            ActivitySession stepSessionsSummary = new ActivitySession();
            List<ActivitySession> stepSessions;
            List<? extends ActivitySample> activitySamples = getAllSamples(db, gbDevice);
            StepAnalysis stepAnalysis = new StepAnalysis();

            boolean isEmptySummary = false;
            if (activitySamples != null) {
                stepSessions = stepAnalysis.calculateStepSessions(activitySamples);
                if (stepSessions.toArray().length == 0) {
                    isEmptySummary = true;
                }
                stepSessionsSummary = stepAnalysis.calculateSummary(stepSessions, isEmptySummary);
            }
            long duration = stepSessionsSummary.getEndTime().getTime() - stepSessionsSummary.getStartTime().getTime();
            return duration / 1000 / 60;
        }

        private int getHeartRate() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            heartRate = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        List<? extends ActivitySample> activitySamples = getAllSamples(dbHandler, dev);
                        int hr = 0;
                        for (ActivitySample row : activitySamples) {
                            if (row.getHeartRate() > 0 && row.getHeartRate() < 255)
                                hr = row.getHeartRate();
                        }
                        heartRate += hr;
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total heart rate: ", e);
            }
            return heartRate;
        }

        private int getCalories() {

            return calories;
        }

        private String getStress() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            stress = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        DeviceCoordinator coordinator = dev.getDeviceCoordinator();
                        if (coordinator.supportsStressMeasurement()) {
                            TimeSampleProvider<? extends StressSample> stressProvider = coordinator.getStressSampleProvider(dev, dbHandler.getDaoSession());
                            List<? extends StressSample> stressSample = stressProvider.getAllSamples(timeFrom * 1000L, timeTo * 1000L);
                            int strs = 0;
                            for (StressSample row : stressSample) {
                                if (row.getStress() > 0) strs = row.getStress();
                            }
                            stress += strs;
                        }
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total stress: ", e);
            }
            if (stress == 0) return "-";
            return stress + " " + getStressType(stress, new int[]{1, 30, 60, 80});
        }

        private String getStressType(final int stress, final int[] stressRanges) {
            if (stress < stressRanges[0]) {
                return "";
            } else if (stress < stressRanges[1]) {
                return "(relaxed)";
            } else if (stress < stressRanges[2]) {
                return "(normal)";
            } else if (stress < stressRanges[3]) {
                return "(medium)";
            } else {
                return "(high)";
            }
        }

        private int getBloodOxygen() {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            bloodOxygen = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        DeviceCoordinator coordinator = dev.getDeviceCoordinator();
                        if (coordinator.supportsSpo2(dev)) {
                            TimeSampleProvider<? extends Spo2Sample> spo2Provider = coordinator.getSpo2SampleProvider(dev, dbHandler.getDaoSession());
                            List<? extends Spo2Sample> spo2Sample = spo2Provider.getAllSamples(timeFrom * 1000L, timeTo * 1000L);
                            int spo2 = 0;
                            for (Spo2Sample row : spo2Sample) {
                                if (row.getSpo2() > 0) spo2 = row.getSpo2();
                            }
                            bloodOxygen += spo2;
                        }
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total blood oxygen: ", e);
            }
            return bloodOxygen;
        }

        private int getBloodPressure() {

            return bloodPressure;
        }

        private List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device) {
            SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
            return provider.getAllActivitySamples(timeFrom, timeTo);
        }

        protected SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
            DeviceCoordinator coordinator = device.getDeviceCoordinator();
            return coordinator.getSampleProvider(device, db.getDaoSession());
        }

        private List<BaseActivitySummary> getWorkoutSamples(DBHandler db) {
            return db.getDaoSession().getBaseActivitySummaryDao().queryBuilder().where(
                    BaseActivitySummaryDao.Properties.StartTime.gt(new Date(timeFrom * 1000L)),
                    BaseActivitySummaryDao.Properties.EndTime.lt(new Date(timeTo * 1000L))
            ).build().list();
        }

        private void put(final String key, final Serializable value) {
            genericData.put(key, value);
        }

        private Serializable get(final String key) {
            return genericData.get(key);
        }

        /**
         * @noinspection UnusedReturnValue
         */
        private Serializable computeIfAbsent(final String key, final Supplier<Serializable> supplier) {
            return genericData.computeIfAbsent(key, absent -> supplier.get());
        }

        private static class GeneralizedActivity implements Serializable {
            public ActivityKind activityKind;
            public long timeFrom;
            public long timeTo;

            public GeneralizedActivity(ActivityKind activityKind, long timeFrom, long timeTo) {
                this.activityKind = activityKind;
                this.timeFrom = timeFrom;
                this.timeTo = timeTo;
            }

            @NonNull
            @Override
            public String toString() {
                return "Generalized activity: timeFrom=" + timeFrom + ", timeTo=" + timeTo + ", activityKind=" + activityKind + ", calculated duration: " + (timeTo - timeFrom) + " seconds";
            }
        }
    }

    private class ClockChart extends AsyncTask<Void, Void, Void> {
        private ImageView view;
        private MyData data;

        private ClockChart(ImageView view, MyData data) {
            this.view = view;
            this.data = data;
        }

        private final TreeMap<Long, ActivityKind> activityTimestamps = new TreeMap<>();

        private void addActivity(long timeFrom, long timeTo, ActivityKind activityKind) {
            for (long i = timeFrom; i <= timeTo; i++) {
                // If the current timestamp isn't saved yet, do so immediately
                if (activityTimestamps.get(i) == null) {
                    activityTimestamps.put(i, activityKind);
                    continue;
                }
                // If the current timestamp is already saved, compare the activity kinds and
                // keep the most 'important' one
                switch (activityTimestamps.get(i)) {
                    case EXERCISE:
                        break;
                    case ACTIVITY:
                        if (activityKind == ActivityKind.EXERCISE)
                            activityTimestamps.put(i, activityKind);
                        break;
                    case DEEP_SLEEP:
                        if (activityKind == ActivityKind.EXERCISE ||
                                activityKind == ActivityKind.ACTIVITY)
                            activityTimestamps.put(i, activityKind);
                        break;
                    case LIGHT_SLEEP:
                        if (activityKind == ActivityKind.EXERCISE ||
                                activityKind == ActivityKind.ACTIVITY ||
                                activityKind == ActivityKind.DEEP_SLEEP)
                            activityTimestamps.put(i, activityKind);
                        break;
                    case REM_SLEEP:
                        if (activityKind == ActivityKind.EXERCISE ||
                                activityKind == ActivityKind.ACTIVITY ||
                                activityKind == ActivityKind.DEEP_SLEEP ||
                                activityKind == ActivityKind.LIGHT_SLEEP)
                            activityTimestamps.put(i, activityKind);
                        break;
                    case AWAKE_SLEEP:
                        if (activityKind == ActivityKind.EXERCISE ||
                                activityKind == ActivityKind.ACTIVITY ||
                                activityKind == ActivityKind.DEEP_SLEEP ||
                                activityKind == ActivityKind.LIGHT_SLEEP ||
                                activityKind == ActivityKind.REM_SLEEP)
                            activityTimestamps.put(i, activityKind);
                        break;
                    case SLEEP_ANY:
                    case NOT_MEASURED:
                        if (activityKind == ActivityKind.EXERCISE ||
                                activityKind == ActivityKind.ACTIVITY ||
                                activityKind == ActivityKind.DEEP_SLEEP ||
                                activityKind == ActivityKind.LIGHT_SLEEP ||
                                activityKind == ActivityKind.REM_SLEEP ||
                                activityKind == ActivityKind.AWAKE_SLEEP)
                            activityTimestamps.put(i, activityKind);
                        break;
                    default:
                        activityTimestamps.put(i, activityKind);
                        break;
                }
            }
        }

        private void calculateWornSessions(List<ActivitySample> samples) {
            int firstTimestamp = 0;
            int lastTimestamp = 0;

            for (ActivitySample sample : samples) {
                if (sample.getHeartRate() < 10 && firstTimestamp == 0) continue;
                if (firstTimestamp == 0) firstTimestamp = sample.getTimestamp();
                if (lastTimestamp == 0) lastTimestamp = sample.getTimestamp();
                if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())
                        && sample.getTimestamp() > lastTimestamp + data.hrIntervalSecs
                        && firstTimestamp != lastTimestamp) {
                    LOG.debug("Registered worn session from {} to {}", firstTimestamp, lastTimestamp);
                    addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
                    if (sample.getHeartRate() < 10) {
                        firstTimestamp = 0;
                        lastTimestamp = 0;
                    } else {
                        firstTimestamp = sample.getTimestamp();
                        lastTimestamp = sample.getTimestamp();
                    }
                    continue;
                }
                if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
                    lastTimestamp = sample.getTimestamp();
                }
            }
            if (firstTimestamp != lastTimestamp) {
                LOG.debug("Registered worn session from {} to {}", firstTimestamp, lastTimestamp);
                addActivity(firstTimestamp, lastTimestamp, ActivityKind.NOT_MEASURED);
            }
        }

        private void createGeneralizedActivities() {
            long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
            long midDaySecond = data.timeTo - (12 * 60 * 60);
            MyData.GeneralizedActivity previous = null;
            for (Map.Entry<Long, ActivityKind> activity : activityTimestamps.entrySet()) {
                long timestamp = activity.getKey();
                ActivityKind activityKind = activity.getValue();
                // Start a new merged activity on certain conditions
                if (previous == null || previous.activityKind != activityKind || (!mode_24h && timestamp == midDaySecond) || (!mode_24h && timestamp == midDaySecond - 86400) || timestamp == data.timeTo - 86400 || timestamp == currentTime - 86400 || previous.timeTo < timestamp - 60) {
                    previous = new MyData.GeneralizedActivity(activityKind, timestamp, timestamp);
                    data.generalizedActivities.add(previous);
                } else {
                    previous.timeTo = timestamp;
                }
            }
        }

        @Override
        protected Void doInBackground(Void... params) {
            final long nanoStart = System.nanoTime();

            // Retrieve activity data
            data.generalizedActivities.clear();
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
            List<ActivitySample> allActivitySamples = new ArrayList<>();
            List<ActivitySession> stepSessions = new ArrayList<>();
            List<BaseActivitySummary> activitySummaries = null;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (data.shouldUseDevice(dev)) {
                        List<? extends ActivitySample> activitySamples = data.getAllSamples(dbHandler, dev);
                        allActivitySamples.addAll(activitySamples);
                        StepAnalysis stepAnalysis = new StepAnalysis();
                        stepSessions.addAll(stepAnalysis.calculateStepSessions(activitySamples));
                    }
                }
                activitySummaries = data.getWorkoutSamples(dbHandler);
            } catch (Exception e) {
                LOG.warn("Could not retrieve activity amounts: ", e);
            }
            Collections.sort(allActivitySamples, (lhs, rhs) -> Integer.valueOf(lhs.getTimestamp()).compareTo(rhs.getTimestamp()));

            // Determine worn sessions from heart rate samples
            calculateWornSessions(allActivitySamples);

            // Integrate various data from multiple devices
            for (ActivitySample sample : allActivitySamples) {
                // Handle only TYPE_NOT_WORN and TYPE_SLEEP (including variants) here
                if (sample.getKind() != ActivityKind.NOT_WORN && (sample.getKind() == ActivityKind.NOT_MEASURED || !ActivityKind.isSleep(sample.getKind())))
                    continue;
                // Add to day results
                addActivity(sample.getTimestamp(), sample.getTimestamp() + 60, sample.getKind());
            }
            if (activitySummaries != null) {
                for (BaseActivitySummary baseActivitySummary : activitySummaries) {
                    addActivity(baseActivitySummary.getStartTime().getTime() / 1000, baseActivitySummary.getEndTime().getTime() / 1000, ActivityKind.EXERCISE);
                }
            }
            for (ActivitySession session : stepSessions) {
                addActivity(session.getStartTime().getTime() / 1000, session.getEndTime().getTime() / 1000, ActivityKind.ACTIVITY);
            }

            // Merge per-second activities
            createGeneralizedActivities();

            final long nanoEnd = System.nanoTime();
            final long executionTime = (nanoEnd - nanoStart) / 1000000;
            LOG.debug("fillData for {} took {}ms", ClockChart.this.getClass().getSimpleName(), executionTime);

            return null;
        }

        @Override
        protected void onPostExecute(final Void unused) {
            super.onPostExecute(unused);
            try {
                view.setImageBitmap(drawClock(data));
            } catch (final Exception e) {
                LOG.error("calling drawClock() failed", e);
            }
        }
    }

    private Bitmap drawClock(MyData data) {
        Prefs prefs = GBApplication.getPrefs();
        boolean upsideDown24h = prefs.getBoolean("dashboard_widget_today_24h_upside_down", false);
        boolean showYesterday = prefs.getBoolean("dashboard_widget_today_show_yesterday", false);

        // Prepare circular chart
        long currentDayStart = data.timeTo - 86400;
        long midDaySecond = currentDayStart + (12 * 60 * 60);
        int width = Resources.getSystem().getDisplayMetrics().widthPixels;
        int height = width;
        int barWidth = Math.round(width * 0.08f);
        int hourTextSp = Math.round(width * 0.024f);
        float hourTextPixels = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                hourTextSp,
                GBApplication.getContext().getResources().getDisplayMetrics()
        );
        float outerCircleMargin = mode_24h ? barWidth / 2f : barWidth / 2f + hourTextPixels * 1.3f;
        float innerCircleMargin = outerCircleMargin + barWidth * 1.3f;
        float degreeFactor = mode_24h ? 240 : 120;
        Bitmap bitmapChart = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapChart);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);

        // Draw clock stripes
        float clockMargin = outerCircleMargin + (mode_24h ? barWidth : barWidth * 2.3f);
        int clockStripesInterval = mode_24h ? 15 : 30;
        float clockStripesWidth = barWidth / 3f;
        paint.setStrokeWidth(clockStripesWidth);
        paint.setColor(color_stripe);
        for (int i = 0; i < 360; i += clockStripesInterval) {
            canvas.drawArc(clockMargin, clockMargin, width - clockMargin, height - clockMargin, i, 1, false, paint);
        }

        // Draw hours
        boolean normalClock = DateFormat.is24HourFormat(GBApplication.getContext());
        Map<Integer, String> hours = new HashMap<Integer, String>() {
            {
                put(0, normalClock ? (mode_24h ? "0" : "12") : "12pm");
                put(3, "3");
                put(6, normalClock ? "6" : "6am");
                put(9, "9");
                put(12, normalClock ? (mode_24h ? "12" : "0") : "12am");
                put(15, normalClock ? "15" : "3");
                put(18, normalClock ? "18" : "6pm");
                put(21, normalClock ? "21" : "9");
            }
        };
        Paint textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setColor(color_text);
        textPaint.setTextSize(hourTextPixels);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Rect textBounds = new Rect();
        if (mode_24h && upsideDown24h) {
            textPaint.getTextBounds(hours.get(0), 0, hours.get(0).length(), textBounds);
            canvas.drawText(hours.get(0), width / 2f, height - (clockMargin + clockStripesWidth), textPaint);
            textPaint.getTextBounds(hours.get(6), 0, hours.get(6).length(), textBounds);
            canvas.drawText(hours.get(6), clockMargin + clockStripesWidth + textBounds.width() / 2f, height / 2f + textBounds.height() / 2f, textPaint);
            textPaint.getTextBounds(hours.get(12), 0, hours.get(12).length(), textBounds);
            canvas.drawText(hours.get(12), width / 2f, clockMargin + clockStripesWidth + textBounds.height(), textPaint);
            textPaint.getTextBounds(hours.get(18), 0, hours.get(18).length(), textBounds);
            canvas.drawText(hours.get(18), width - (clockMargin + clockStripesWidth + textBounds.width()), height / 2f + textBounds.height() / 2f, textPaint);
        } else if (mode_24h) {
            textPaint.getTextBounds(hours.get(0), 0, hours.get(0).length(), textBounds);
            canvas.drawText(hours.get(0), width / 2f, clockMargin + clockStripesWidth + textBounds.height(), textPaint);
            textPaint.getTextBounds(hours.get(6), 0, hours.get(6).length(), textBounds);
            canvas.drawText(hours.get(6), width - (clockMargin + clockStripesWidth + textBounds.width()), height / 2f + textBounds.height() / 2f, textPaint);
            textPaint.getTextBounds(hours.get(12), 0, hours.get(12).length(), textBounds);
            canvas.drawText(hours.get(12), width / 2f, height - (clockMargin + clockStripesWidth), textPaint);
            textPaint.getTextBounds(hours.get(18), 0, hours.get(18).length(), textBounds);
            canvas.drawText(hours.get(18), clockMargin + clockStripesWidth + textBounds.width() / 2f, height / 2f + textBounds.height() / 2f, textPaint);
        } else {
            textPaint.getTextBounds(hours.get(0), 0, hours.get(0).length(), textBounds);
            canvas.drawText(hours.get(0), width / 2f, textBounds.height(), textPaint);
            textPaint.getTextBounds(hours.get(3), 0, hours.get(3).length(), textBounds);
            canvas.drawText(hours.get(3), width - (clockMargin + clockStripesWidth + textBounds.width()), height / 2f + textBounds.height() / 2f, textPaint);
            textPaint.getTextBounds(hours.get(6), 0, hours.get(6).length(), textBounds);
            canvas.drawText(hours.get(6), width / 2f, height - (clockMargin + clockStripesWidth), textPaint);
            textPaint.getTextBounds(hours.get(9), 0, hours.get(9).length(), textBounds);
            canvas.drawText(hours.get(9), clockMargin + clockStripesWidth + textBounds.width() / 2f, height / 2f + textBounds.height() / 2f, textPaint);
            textPaint.getTextBounds(hours.get(12), 0, hours.get(12).length(), textBounds);
            canvas.drawText(hours.get(12), width / 2f, clockMargin + clockStripesWidth + textBounds.height(), textPaint);
            textPaint.getTextBounds(hours.get(15), 0, hours.get(15).length(), textBounds);
            canvas.drawText(hours.get(15), (float) (width - Math.ceil(textBounds.width() / 2f)), height / 2f + textBounds.height() / 2f, textPaint);
            textPaint.getTextBounds(hours.get(18), 0, hours.get(18).length(), textBounds);
            canvas.drawText(hours.get(18), width / 2f, height - textBounds.height() / 2f, textPaint);
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.getTextBounds(hours.get(21), 0, hours.get(21).length(), textBounds);
            canvas.drawText(hours.get(21), 1, height / 2f + textBounds.height() / 2f, textPaint);
        }

        // Draw generalized activities on circular chart
        long secondIndex = data.timeFrom;
        long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
        boolean dayIsToday = !(data.timeTo < currentTime);
        int startAngle = mode_24h && upsideDown24h ? 90 : 270;
        synchronized (data.generalizedActivities) {
            for (MyData.GeneralizedActivity activity : data.generalizedActivities) {
                // Determine margin
                float margin = innerCircleMargin;
                if (mode_24h || activity.timeFrom >= midDaySecond) {
                    margin = outerCircleMargin;
                }
                if (!mode_24h && showYesterday && dayIsToday) {
                    if (activity.timeFrom < currentDayStart && activity.timeFrom > midDaySecond - 86400) {
                        margin = outerCircleMargin;
                    }
                }
                // Skip activities from before 24h ago (to prevent double drawing the same position)
                if (showYesterday && dayIsToday && (activity.timeTo < currentTime - 86400)) {
                    continue;
                }
                // Draw inactive slices
                if (!mode_24h && secondIndex < midDaySecond && activity.timeFrom >= midDaySecond) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_unknown);
                    canvas.drawArc(innerCircleMargin, innerCircleMargin, width - innerCircleMargin, height - innerCircleMargin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (midDaySecond - secondIndex) / degreeFactor, false, paint);
                    secondIndex = midDaySecond;
                }
                if (activity.timeFrom > secondIndex) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_unknown);
                    canvas.drawArc(margin, margin, width - margin, height - margin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (activity.timeFrom - secondIndex) / degreeFactor, false, paint);
                }
                float start_angle = startAngle + (activity.timeFrom - data.timeFrom) / degreeFactor;
                float sweep_angle = (activity.timeTo - activity.timeFrom) / degreeFactor;
                if (activity.activityKind == ActivityKind.NOT_MEASURED) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_worn);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.NOT_WORN) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_not_worn);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.LIGHT_SLEEP || activity.activityKind == ActivityKind.SLEEP_ANY) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_light_sleep);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.REM_SLEEP) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_rem_sleep);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.DEEP_SLEEP) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_deep_sleep);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.AWAKE_SLEEP) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_awake_sleep);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else if (activity.activityKind == ActivityKind.EXERCISE) {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_exercise);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                } else {
                    paint.setStrokeWidth(barWidth);
                    paint.setColor(color_activity);
                    if (showYesterday && dayIsToday && activity.timeFrom < currentDayStart) {
                        paint.setAlpha(64);
                    }
                    canvas.drawArc(margin, margin, width - margin, height - margin, start_angle, sweep_angle, false, paint);
                }
                secondIndex = activity.timeTo;
            }
        }
        // Draw indicator for current time
        if (prefs.getBoolean("dashboard_widget_today_time_indicator", false) && currentTime < data.timeTo) {
            float margin = (mode_24h || currentTime >= midDaySecond) ? outerCircleMargin : innerCircleMargin;
            paint.setStrokeWidth(barWidth);
            paint.setColor(GBApplication.getTextColor(requireContext()));
            canvas.drawArc(margin, margin, width - margin, height - margin, startAngle + (currentTime - data.timeFrom) / degreeFactor, 300 / degreeFactor, false, paint);
        }
        // Fill remaining time until current time in 12h mode before midday
        if (!mode_24h && currentTime < midDaySecond) {
            // Fill inner bar up until current time
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(innerCircleMargin, innerCircleMargin, width - innerCircleMargin, height - innerCircleMargin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (currentTime - secondIndex) / degreeFactor, false, paint);
            // Fill inner bar up until midday
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(innerCircleMargin, innerCircleMargin, width - innerCircleMargin, height - innerCircleMargin, startAngle + (currentTime - data.timeFrom) / degreeFactor, (midDaySecond - currentTime) / degreeFactor, false, paint);
            // Fill outer bar up until midnight
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(outerCircleMargin, outerCircleMargin, width - outerCircleMargin, height - outerCircleMargin, 0, 360, false, paint);
        }
        // Fill remaining time until current time in 24h mode or in 12h mode after midday
        if ((mode_24h || currentTime >= midDaySecond) && currentTime < data.timeTo) {
            // Fill inner bar up until midday
            if (!mode_24h && secondIndex < midDaySecond) {
                paint.setStrokeWidth(barWidth);
                paint.setColor(color_unknown);
                canvas.drawArc(innerCircleMargin, innerCircleMargin, width - innerCircleMargin, height - innerCircleMargin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (midDaySecond - secondIndex) / degreeFactor, false, paint);
                secondIndex = midDaySecond;
            }
            // Fill outer bar up until current time
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(outerCircleMargin, outerCircleMargin, width - outerCircleMargin, height - outerCircleMargin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (currentTime - secondIndex) / degreeFactor, false, paint);
            // Fill outer bar up until midnight
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(outerCircleMargin, outerCircleMargin, width - outerCircleMargin, height - outerCircleMargin, startAngle + (currentTime - data.timeFrom) / degreeFactor, (data.timeTo - currentTime) / degreeFactor, false, paint);
        }
        // Only when displaying a past day
        if (secondIndex < data.timeTo && currentTime > data.timeTo) {
            // Fill outer bar up until midnight
            paint.setStrokeWidth(barWidth);
            paint.setColor(color_unknown);
            canvas.drawArc(outerCircleMargin, outerCircleMargin, width - outerCircleMargin, height - outerCircleMargin, startAngle + (secondIndex - data.timeFrom) / degreeFactor, (data.timeTo - secondIndex) / degreeFactor, false, paint);
        }

        return bitmapChart;
    }

    private void setupActivityChart(final LineChart chart) {
        if (chart == null) {
            return;
        }
        chart.setBackgroundColor(Color.WHITE);
        chart.getDescription().setTextColor(DESCRIPTION_COLOR);
        configureBarLineChartDefaults(chart);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(true);
        chart.getLegend().setTextColor(Color.parseColor("#0F172A"));
        chart.getLegend().setWordWrapEnabled(true);

        XAxis x = chart.getXAxis();
        x.setDrawLabels(true);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setDrawGridLines(true);
        x.setEnabled(true);
        x.setTextColor(Color.parseColor("#5B6473"));
        x.setDrawLimitLinesBehindData(true);
        x.setGranularity(60f);
        x.setLabelCount(7, true);

        YAxis y = chart.getAxisLeft();
        y.setDrawGridLines(true);
        y.setAxisMaximum(1f);
        y.setAxisMinimum(0);
        y.setDrawTopYLabelEntry(false);
        y.setTextColor(Color.parseColor("#5B6473"));
        y.setEnabled(true);
        y.setDrawLabels(false);

        YAxis yRight = chart.getAxisRight();
        yRight.setEnabled(true);
        yRight.setAxisMinimum(0f);
        yRight.setAxisMaximum(125f);
        yRight.setDrawGridLines(false);
        yRight.setLabelCount(6, true);
        yRight.setTextColor(Color.parseColor("#323B4B"));
    }

    private void setupHistoryChart() {
        if (sleepHistoryChart == null) {
            return;
        }
        sleepHistoryChart.setBackgroundColor(BACKGROUND_COLOR);
        sleepHistoryChart.getDescription().setEnabled(false);
        sleepHistoryChart.setDrawGridBackground(false);
        sleepHistoryChart.setDrawBarShadow(false);
        sleepHistoryChart.setTouchEnabled(false);
        sleepHistoryChart.setScaleEnabled(false);
        sleepHistoryChart.getLegend().setEnabled(false);

        XAxis xAxis = sleepHistoryChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(CHART_TEXT_COLOR);

        YAxis leftAxis = sleepHistoryChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawLabels(false);
        leftAxis.setDrawGridLines(false);

        sleepHistoryChart.getAxisRight().setEnabled(false);
    }

    private void enableDynamicChartInteraction(final LineChart chart) {
        if (chart == null) {
            return;
        }

        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);
        chart.setDoubleTapToZoomEnabled(true);
        chart.setDragDecelerationEnabled(true);
        chart.setHighlightPerDragEnabled(false);

        chart.setOnTouchListener((v, event) -> {
            if (event == null) {
                return false;
            }
            final int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_POINTER_DOWN) {
                if (v.getParent() != null) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (v.getParent() != null) {
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                }
            }
            return chart.onTouchEvent(event);
        });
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
            case NOT_WORN:
                return 4;
            default:
                return 5; // treated as ActivityKind.ACTIVITY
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
        // if enabled, the chart will always start at zero on the y-axis
        chart.setNoDataText(getString(R.string.chart_no_data_synchronize));
        // disable value highlighting
        chart.setHighlightPerTapEnabled(false);
        // enable touch gestures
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
        set1.setColor(Color.TRANSPARENT);
        set1.setLineWidth(0f);
        set1.setDrawFilled(true);
        set1.setDrawCircles(false);
        set1.setFillColor(color);
        set1.setFillAlpha(190);
        set1.setMode(LineDataSet.Mode.STEPPED);
        set1.setDrawValues(false);
        set1.setValueTextColor(CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.LEFT);
        set1.setHighlightEnabled(false);
        return set1;
    }

    protected LineDataSet createHeartrateSet(List<Entry> values, String label) {
        LineDataSet set1 = new LineDataSet(values, label);
        set1.setLineWidth(1.8f);
        set1.setColor(HEARTRATE_COLOR);
        set1.setMode(LineDataSet.Mode.LINEAR);
        set1.setDrawCircles(false);
        set1.setDrawValues(false);
        set1.setValueTextColor(CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.RIGHT);
        return set1;
    }

    protected LineDataSet createMetricSet(final List<Entry> values, final int color, final String label) {
        LineDataSet set = new LineDataSet(values, label);
        set.setLineWidth(1.8f);
        set.setColor(color);
        set.setDrawCircles(false);
        set.setDrawValues(false);
        set.setAxisDependency(YAxis.AxisDependency.RIGHT);
        set.setHighlightEnabled(false);
        return set;
    }

    private float calculateIntensitySum(List<Float> samples) {
        float result = 0;
        for (Float sample : samples) {
            result += sample;
        }
        return result;
    }

    private float calculateSumOfInts(List<Integer> samples) {
        float result = 0;
        for (Integer sample : samples) {
            result += sample;
        }
        return result;
    }

    private Triple<Float, Integer, Integer> calculateHrData(List<? extends ActivitySample> samples) {
        if (samples.toArray().length < 1) {
            return Triple.of(0f, 0, 0);
        }

        List<Integer> heartRateValues = new ArrayList<>();
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        for (ActivitySample sample : samples) {
            if (sample.getKind() == ActivityKind.LIGHT_SLEEP || sample.getKind() == ActivityKind.DEEP_SLEEP) {
                int heartRate = sample.getHeartRate();
                if (heartRateUtilsInstance.isValidHeartRateValue(heartRate)) {
                    heartRateValues.add(heartRate);
                }
            }
        }
        if (heartRateValues.toArray().length < 1) {
            return Triple.of(0f, 0, 0);
        }

        int min = Collections.min(heartRateValues);
        int max = Collections.max(heartRateValues);
        int count = heartRateValues.toArray().length;
        float sum = calculateSumOfInts(heartRateValues);
        float average = sum / count;
        return Triple.of(average, min, max);
    }

    private Triple<Float, Float, Float> calculateIntensityData(List<? extends ActivitySample> samples) {
        if (samples.toArray().length < 1) {
            return Triple.of(0f, 0f, 0f);
        }

        List<Float> allIntensities = new ArrayList<>();

        for (ActivitySample s : samples) {
            if (s.getKind() == ActivityKind.LIGHT_SLEEP || s.getKind() == ActivityKind.DEEP_SLEEP) {
                float intensity = s.getIntensity();
                allIntensities.add(intensity);
            }
        }
        if (allIntensities.toArray().length < 1) {
            return Triple.of(0f, 0f, 0f);
        }

        Float min = Collections.min(allIntensities);
        Float max = Collections.max(allIntensities);
        Float sum = calculateIntensitySum(allIntensities);

        return Triple.of(sum, min, max);
    }

    private void refreshChart() {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices.toArray().length > 0) {
            final GBDevice chartDevice = getPrimarySleepChartDevice(devices);
            if (chartDevice == null) {
                clearSleepCharts();
                return;
            }
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                List<? extends ActivitySample> samples = myData1.getAllSamples(dbHandler, chartDevice);
                final int[] dayRange = getWindowRange(true);
                final int[] nightRange = getWindowRange(false);
                List<ActivitySample> daySamples = filterSamplesByRange(samples, dayRange[0], dayRange[1]);
                List<ActivitySample> nightSamples = filterSamplesByRange(samples, nightRange[0], nightRange[1]);

                bindLineChart(dayChart, chartDevice, daySamples, dayRange[0], dayRange[1]);
                bindLineChart(nightChart, chartDevice, nightSamples, nightRange[0], nightRange[1]);
                bindSleepHistoryChart();
            } catch (Exception e) {
                LOG.warn("Could not get charts data: ", e);
            }
        } else {
            clearSleepCharts();
        }
    }

    @Nullable
    private GBDevice getPrimarySleepChartDevice(final List<GBDevice> devices) {
        if (devices == null || devices.isEmpty()) {
            return null;
        }

        final String preferred = normalizeAddress(myData1.preferredDeviceAddress);
        GBDevice connectedFallback = null;

        for (final GBDevice dev : devices) {
            if (dev == null || dev.getDeviceCoordinator() == null || !dev.getDeviceCoordinator().supportsActivityTracking()) {
                continue;
            }

            final String addr = normalizeAddress(dev.getAddress());
            final String volatileAddr = normalizeAddress(dev.getVolatileAddress());
            if (!preferred.isEmpty() && (preferred.equals(addr) || preferred.equals(volatileAddr))) {
                return dev;
            }

            if (connectedFallback == null && dev.isConnected()) {
                connectedFallback = dev;
            }
        }

        return connectedFallback;
    }

    private void clearSleepCharts() {
        try {
            if (dayChart != null) {
                dayChart.clear();
                dayChart.invalidate();
            }
            if (nightChart != null) {
                nightChart.clear();
                nightChart.invalidate();
            }
            if (sleepHistoryChart != null) {
                sleepHistoryChart.clear();
                sleepHistoryChart.invalidate();
            }
        } catch (Exception e) {
            LOG.debug("Failed clearing sleep charts", e);
        }
    }

    @NonNull
    private String normalizeAddress(@Nullable final String address) {
        return address == null ? "" : address.trim().toUpperCase(Locale.ROOT);
    }

    private void bindLineChart(final LineChart chart, final GBDevice device, final List<? extends ActivitySample> samples, final int windowStartTs, final int windowEndTs) {
        if (chart == null) {
            return;
        }
        DefaultChartsData<LineData> chartsData = defChartsData(device, samples, windowStartTs, windowEndTs);
        chart.setData(null);
        chart.getXAxis().setValueFormatter(getWindowXValueFormatter(windowStartTs));
        chart.getXAxis().setAxisMinimum(0f);
        chart.getXAxis().setAxisMaximum((windowEndTs - windowStartTs));
        chart.getXAxis().setGranularity(7200f);
        chart.getAxisLeft().setDrawLabels(false);
        chart.setData(chartsData.getData());
        applySleepLegend(chart);
        chart.invalidate();
    }

    private void applySleepLegend(final LineChart chart) {
        if (chart == null) {
            return;
        }
        final List<LegendEntry> legendEntries = new ArrayList<>();

        final LegendEntry deep = new LegendEntry();
        deep.label = "Deep Sleep";
        deep.formColor = akDeepSleep.color;
        legendEntries.add(deep);

        final LegendEntry light = new LegendEntry();
        light.label = "Light Sleep";
        light.formColor = akLightSleep.color;
        legendEntries.add(light);

        final LegendEntry rem = new LegendEntry();
        rem.label = "REM Sleep";
        rem.formColor = akRemSleep.color;
        legendEntries.add(rem);

        final LegendEntry awake = new LegendEntry();
        awake.label = "Awake Sleep";
        awake.formColor = akAwakeSleep.color;
        legendEntries.add(awake);

        final LegendEntry hr = new LegendEntry();
        hr.label = "Heart Rate";
        hr.formColor = HEARTRATE_COLOR;
        legendEntries.add(hr);

        final LegendEntry spo2 = new LegendEntry();
        spo2.label = "SPO2";
        spo2.formColor = SPO2_COLOR;
        legendEntries.add(spo2);

        final LegendEntry stress = new LegendEntry();
        stress.label = "Stress";
        stress.formColor = STRESS_COLOR;
        legendEntries.add(stress);

        chart.getLegend().setCustom(legendEntries);
    }

    private List<ActivitySample> filterSamplesByRange(final List<? extends ActivitySample> samples, final int startTs, final int endTs) {
        List<ActivitySample> filtered = new ArrayList<>();
        for (ActivitySample sample : samples) {
            if (sample == null) {
                continue;
            }
            final int ts = sample.getTimestamp();
            if (ts >= startTs && ts <= endTs) {
                filtered.add(sample);
            }
        }
        filtered.sort(Comparator.comparingInt(ActivitySample::getTimestamp));
        return filtered;
    }

    private int[] getWindowRange(final boolean dayWindow) {
        final Calendar base = (Calendar) now.clone();
        base.set(Calendar.MINUTE, 0);
        base.set(Calendar.SECOND, 0);
        base.set(Calendar.MILLISECOND, 0);
        if (dayWindow) {
            base.set(Calendar.HOUR_OF_DAY, 6);
            final int start = (int) (base.getTimeInMillis() / 1000L);
            base.add(Calendar.HOUR_OF_DAY, 12);
            final int end = (int) (base.getTimeInMillis() / 1000L);
            return new int[]{start, end};
        } else {
            // Night chart must represent the previous night leading into selected day: 18:00 -> 06:00
            base.add(Calendar.DAY_OF_MONTH, -1);
            base.set(Calendar.HOUR_OF_DAY, 18);
            final int start = (int) (base.getTimeInMillis() / 1000L);
            base.add(Calendar.HOUR_OF_DAY, 12);
            final int end = (int) (base.getTimeInMillis() / 1000L);
            return new int[]{start, end};
        }
    }

    private ValueFormatter getWindowXValueFormatter(final int windowStartTs) {
        final Calendar calendar = Calendar.getInstance();
        final SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return new ValueFormatter() {
            @Override
            public String getFormattedValue(final float value) {
                final int ts = windowStartTs + Math.max(0, Math.round(value));
                calendar.setTimeInMillis(ts * 1000L);
                return format.format(calendar.getTime());
            }
        };
    }

    private void bindInsightSummary() {
        final long total = myData1.getSleepMinutesTotal();
        final long light = myData1.lightSleepTotalMinutes;
        final long deep = myData1.deepSleepTotalMinutes;
        final long rem = myData1.remSleepTotalMinutes;
        final long awake = myData1.awakeSleepTotalMinutes;

        final long sleepStageTotal = Math.max(1L, light + deep + rem);
        final int lightPct = Math.round((light * 100f) / sleepStageTotal);
        final int deepPct = Math.round((deep * 100f) / sleepStageTotal);
        final int remPct = Math.round((rem * 100f) / sleepStageTotal);
        final int efficiency = Math.min(100, Math.round(((light + deep + rem) * 100f) / Math.max(1L, (light + deep + rem + awake))));

        if (tvSleepQualityPercent != null) {
            tvSleepQualityPercent.setText(efficiency + "%");
        }
        if (tvSleepQualityLevel != null) {
            tvSleepQualityLevel.setText(getQualityLabel(efficiency));
        }
        if (tvSleepTotal != null) {
            tvSleepTotal.setText(formatDurationCompact(total));
        }
        if (tvAwakeCount != null) {
            tvAwakeCount.setText("Terbangun " + myData1.getAwakeCount() + "x");
        }
        if (tvCompDeep != null) {
            tvCompDeep.setText("Lelap " + deepPct + "%");
        }
        if (tvCompLight != null) {
            tvCompLight.setText("Ringan " + lightPct + "%");
        }
        if (tvCompRem != null) {
            tvCompRem.setText("REM " + remPct + "%");
        }
        if (tvPhysHeart != null) {
            tvPhysHeart.setText(myData1.getHeartRate() + " BPM");
        }
        if (tvPhysSpo2 != null) {
            tvPhysSpo2.setText(myData1.getBloodOxygen() + "%");
        }
        if (tvPhysStress != null) {
            tvPhysStress.setText(myData1.getStress());
        }

        setCompositionWeight(viewCompDeep, deepPct);
        setCompositionWeight(viewCompLight, lightPct);
        setCompositionWeight(viewCompRem, remPct);
        setCompositionWeight(viewCompAwake, Math.max(1, 100 - deepPct - lightPct - remPct));
    }

    private void setCompositionWeight(final View target, final int weight) {
        if (target == null) {
            return;
        }
        final LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) target.getLayoutParams();
        params.weight = Math.max(1, weight);
        target.setLayoutParams(params);
    }

    private String getQualityLabel(final int score) {
        if (score >= 85) return "Baik";
        if (score >= 70) return "Cukup";
        return "Kurang";
    }

    private String formatDurationCompact(final long minutes) {
        final long h = minutes / 60;
        final long m = minutes % 60;
        return h + "j " + m + "m";
    }

    private void bindSleepHistoryChart() {
        if (sleepHistoryChart == null) {
            return;
        }

        final List<Long> uploadedSleepMinutes = new ArrayList<>();
        final List<String> uploadedLabels = new ArrayList<>();
        final List<Integer> colors = new ArrayList<>();

        final Calendar scanStart = (Calendar) now.clone();
        scanStart.set(Calendar.HOUR_OF_DAY, 23);
        scanStart.set(Calendar.MINUTE, 59);
        scanStart.set(Calendar.SECOND, 59);
        scanStart.add(Calendar.DAY_OF_MONTH, -90);

        final Calendar cursorUpload = (Calendar) scanStart.clone();
        while (!cursorUpload.after(now)) {
            final long sleepMinutes = getSleepMinutesForHistoricalDay(cursorUpload);
            if (sleepMinutes > 0) {
                uploadedSleepMinutes.add(sleepMinutes);
                uploadedLabels.add(new SimpleDateFormat("EEE", new Locale("id", "ID")).format(cursorUpload.getTime()));
                colors.add(getHistoricalSleepColor(sleepMinutes / 60f));
            }
            cursorUpload.add(Calendar.DAY_OF_MONTH, 1);
        }

        final int maxBars = 7;
        final int startIdx = Math.max(0, uploadedSleepMinutes.size() - maxBars);
        final List<Long> minutesToRender = uploadedSleepMinutes.subList(startIdx, uploadedSleepMinutes.size());
        final List<String> labelsToRender = uploadedLabels.subList(startIdx, uploadedLabels.size());
        final List<Integer> colorsToRender = colors.subList(startIdx, colors.size());

        List<BarEntry> entries = new ArrayList<>();
        if (!minutesToRender.isEmpty()) {
            for (int i = 0; i < minutesToRender.size(); i++) {
                entries.add(new BarEntry(i, minutesToRender.get(i) / 60f));
            }
        } else {
            // Fallback when no upload yet: show latest 7 days with possible zero values.
            Calendar cursor = (Calendar) now.clone();
            cursor.set(Calendar.HOUR_OF_DAY, 23);
            cursor.set(Calendar.MINUTE, 59);
            cursor.set(Calendar.SECOND, 59);
            for (int i = 6; i >= 0; i--) {
                Calendar day = (Calendar) cursor.clone();
                day.add(Calendar.DAY_OF_MONTH, -i);
                long sleepMinutes = getSleepMinutesForHistoricalDay(day);
                float sleepHours = sleepMinutes / 60f;
                entries.add(new BarEntry(6 - i, sleepHours));
                labelsToRender.add(new SimpleDateFormat("EEE", new Locale("id", "ID")).format(day.getTime()));
                colorsToRender.add(getHistoricalSleepColor(sleepHours));
            }
        }

        BarDataSet dataSet = new BarDataSet(entries, "Sleep History");
        dataSet.setColors(colorsToRender);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(Color.parseColor("#0F172A"));
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getBarLabel(BarEntry barEntry) {
                return formatDuration((long) (barEntry.getY() * 60f));
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.75f);
        sleepHistoryChart.setData(barData);
        final XAxis xAxis = sleepHistoryChart.getXAxis();
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setAvoidFirstLastClipping(true);
        xAxis.setLabelCount(Math.max(1, labelsToRender.size()), false);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                final int idx = Math.round(value);
                if (idx < 0 || idx >= labelsToRender.size()) {
                    return "";
                }
                return labelsToRender.get(idx);
            }
        });
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(Math.max(0f, labelsToRender.size() - 0.5f));
        sleepHistoryChart.getAxisLeft().setAxisMaximum(10f);
        sleepHistoryChart.setExtraBottomOffset(6f);
        sleepHistoryChart.setExtraRightOffset(8f);
        sleepHistoryChart.invalidate();
    }

    private long getSleepMinutesForHistoricalDay(final Calendar dayCursor) {
        MyData dayData = new MyData();
        dayData.showAllDevices = myData1.showAllDevices;
        dayData.showDeviceList = myData1.showDeviceList;
        dayData.hrIntervalSecs = myData1.hrIntervalSecs;
        dayData.timeTo = (int) (dayCursor.getTimeInMillis() / 1000L);
        dayData.timeFrom = DateTimeUtils.shiftDays(dayData.timeTo, -1);
        return dayData.getSleepMinutesTotal();
    }

    private int getHistoricalSleepColor(final float sleepHours) {
        if (sleepHours >= 6f) return Color.parseColor("#45B649");
        if (sleepHours >= 5f) return Color.parseColor("#F2D15A");
        return Color.parseColor("#FF3B3B");
    }

    private String formatDuration(final long minutes) {
        final long h = minutes / 60;
        final long m = minutes % 60;
        return h + ":" + String.format(Locale.ROOT, "%02d", m);
    }

    private DefaultChartsData<LineData> defChartsData(GBDevice gbDevice, List<? extends ActivitySample> samples, final int windowStartTs, final int windowEndTs) {
        TimestampTranslation tsTranslation = new TimestampTranslation();
        LineData lineData;

        if (samples.isEmpty()) {
            lineData = new LineData();
            ValueFormatter xValueFormatter = getWindowXValueFormatter(windowStartTs);
            return new DefaultChartsData<>(lineData, xValueFormatter);
        }

        ActivityKind last_type = ActivityKind.UNKNOWN;
        float last_value = 0;

        int numEntries = samples.size();
        List<List<Entry>> entries = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            entries.add(new ArrayList<>());
        }

        boolean hr = supportsHeartrate(gbDevice);
        List<Entry> heartrateEntries = hr ? new ArrayList<Entry>(numEntries) : null;

        int lastHrSampleIndex = -1;
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();

        for (int i = 0; i < numEntries; i++) {
            ActivitySample sample = samples.get(i);
            ActivityKind type = sample.getKind();
            int ts = sample.getTimestamp() - windowStartTs;
            final float value;
            if (type != ActivityKind.NOT_WORN) {
                if (ActivityKind.isSleep(type) && sample.getIntensity() < 0) {
                    switch (type) {
                        case SLEEP_ANY:
                        case AWAKE_SLEEP:
                            value = 0.25f;
                            break;
                        case DEEP_SLEEP:
                            value = 0.10f;
                            break;
                        case LIGHT_SLEEP:
                            value = 0.15f;
                            break;
                        case REM_SLEEP:
                            value = 0.20f;
                            break;
                        default:
                            value = Y_VALUE_DEEP_SLEEP;
                            break;
                    }
                } else {
                    value = sample.getIntensity();
                }
            } else {
                value = Y_VALUE_DEEP_SLEEP;
            }

            // do not interpolate NOT_WORN on any side
            boolean interpolate = !(last_type == ActivityKind.NOT_WORN || type == ActivityKind.NOT_WORN);
            float interpolation_value = interpolate ? value : last_value;

            // filled charts
            int index = getIndexOfActivity(type);
            int last_index = getIndexOfActivity(last_type);
            if (last_type != type) {
                entries.get(index).add(createLineEntry(0, ts));
                entries.get(last_index).add(createLineEntry(interpolation_value, ts));
                entries.get(last_index).add(createLineEntry(0, ts));
            }
            entries.get(index).add(createLineEntry(value, ts));

            // heart rate line graph
            if (hr && type != ActivityKind.NOT_WORN && heartRateUtilsInstance.isValidHeartRateValue(sample.getHeartRate())) {
                if (lastHrSampleIndex > -1 && ts - lastHrSampleIndex > 1800 * HeartRateUtils.MAX_HR_MEASUREMENTS_GAP_MINUTES) {
                    heartrateEntries.add(createLineEntry(0, lastHrSampleIndex + 1));
                    heartrateEntries.add(createLineEntry(0, ts - 1));
                }
                heartrateEntries.add(createLineEntry(sample.getHeartRate(), ts));
                lastHrSampleIndex = ts;
            }
            last_type = type;
            last_value = value;
        }

        // convert Entry Lists to Datasets
        List<ILineDataSet> lineDataSets = new ArrayList<>();

        lineDataSets.add(createDataSet(
                entries.get(getIndexOfActivity(ActivityKind.DEEP_SLEEP)), akDeepSleep.color, "Deep Sleep"
        ));
        lineDataSets.add(createDataSet(
                entries.get(getIndexOfActivity(ActivityKind.LIGHT_SLEEP)), akLightSleep.color, "Light Sleep"
        ));

        if (supportsRemSleep(gbDevice)) {
            lineDataSets.add(createDataSet(
                    entries.get(getIndexOfActivity(ActivityKind.REM_SLEEP)), akRemSleep.color, "REM Sleep"
            ));
        }
        if (supportsAwakeSleep(gbDevice)) {
            lineDataSets.add(createDataSet(
                    entries.get(getIndexOfActivity(ActivityKind.AWAKE_SLEEP)), akAwakeSleep.color, "Awake Sleep"
            ));
        } else if (isNightWindow(windowStartTs)) {
            // Fallback: fill gaps during night with activity as awake so chart does not look empty.
            lineDataSets.add(createDataSet(
                    entries.get(getIndexOfActivity(ActivityKind.ACTIVITY)), akAwakeSleep.color, "Awake Sleep"
            ));
        }
        if (hr && !heartrateEntries.isEmpty()) {
            LineDataSet heartrateSet = createHeartrateSet(heartrateEntries, "Heart Rate");
            lineDataSets.add(heartrateSet);
        }

        final int[] sampleRange = getSampleRange(samples);
        if (sampleRange != null) {
            final DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
            try (DBHandler db = GBApplication.acquireDB()) {
                if (coordinator.supportsSpo2(gbDevice)) {
                    final TimeSampleProvider<? extends Spo2Sample> spo2Provider = coordinator.getSpo2SampleProvider(gbDevice, db.getDaoSession());
                    final List<? extends Spo2Sample> spo2Samples = spo2Provider.getAllSamples(sampleRange[0] * 1000L, sampleRange[1] * 1000L);
                    final List<Entry> spo2Entries = new ArrayList<>();
                    for (final Spo2Sample spo2Sample : spo2Samples) {
                        if (spo2Sample != null && spo2Sample.getSpo2() > 0) {
                            final int ts = (int) (spo2Sample.getTimestamp() / 1000L) - windowStartTs;
                            spo2Entries.add(createLineEntry(spo2Sample.getSpo2(), ts));
                        }
                    }
                    if (!spo2Entries.isEmpty()) {
                        lineDataSets.add(createMetricSet(spo2Entries, SPO2_COLOR, "SPO2"));
                    }
                }

                if (coordinator.supportsStressMeasurement()) {
                    final TimeSampleProvider<? extends StressSample> stressProvider = coordinator.getStressSampleProvider(gbDevice, db.getDaoSession());
                    final List<? extends StressSample> stressSamples = stressProvider.getAllSamples(sampleRange[0] * 1000L, sampleRange[1] * 1000L);
                    final List<Entry> stressEntries = new ArrayList<>();
                    for (final StressSample stressSample : stressSamples) {
                        if (stressSample != null && stressSample.getStress() > 0) {
                            final int ts = (int) (stressSample.getTimestamp() / 1000L) - windowStartTs;
                            stressEntries.add(createLineEntry(stressSample.getStress(), ts));
                        }
                    }
                    if (!stressEntries.isEmpty()) {
                        lineDataSets.add(createMetricSet(stressEntries, STRESS_COLOR, "Stress"));
                    }
                }
            } catch (Exception e) {
                LOG.debug("Failed loading spo2/stress overlays", e);
            }
        }

        lineData = new LineData(lineDataSets);

        ValueFormatter xValueFormatter = getWindowXValueFormatter(windowStartTs);
        return new DefaultChartsData<>(lineData, xValueFormatter);
    }

    private boolean isNightWindow(final int windowStartTs) {
        final Calendar c = Calendar.getInstance();
        c.setTimeInMillis(windowStartTs * 1000L);
        return c.get(Calendar.HOUR_OF_DAY) == 18;
    }

    private int[] getSampleRange(final List<? extends ActivitySample> samples) {
        if (samples == null || samples.isEmpty()) {
            return null;
        }
        int minTs = Integer.MAX_VALUE;
        int maxTs = Integer.MIN_VALUE;
        for (final ActivitySample sample : samples) {
            if (sample == null) {
                continue;
            }
            minTs = Math.min(minTs, sample.getTimestamp());
            maxTs = Math.max(maxTs, sample.getTimestamp());
        }
        if (minTs == Integer.MAX_VALUE || maxTs == Integer.MIN_VALUE) {
            return null;
        }
        return new int[]{minTs, maxTs};
    }

    private static class MyChartsData extends ChartsData {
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
            return chartsData;
        }

        public float getHeartRateAverage() {
            return heartRateAverage;
        }

        public int getHeartRateAxisMax() {
            return heartRateAxisMax;
        }

        public int getHeartRateAxisMin() {
            return heartRateAxisMin;
        }

        public float getIntensityAxisMax() {
            return intensityAxisMax;
        }

        public float getIntensityAxisMin() {
            return intensityAxisMin;
        }

        public float getIntensityTotal() {
            return intensityTotal;
        }
    }
}


