package id.icapps.savera.activities;

import static id.icapps.savera.model.DailyTotals.getTotalsSleepForActivityAmounts;
import static id.icapps.savera.util.GB.toast;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.ApiUploadQueueManager;
import id.icapps.savera.activities.notifications.NotificationInboxActivity;
import id.icapps.savera.activities.charts.ActivityAnalysis;
import id.icapps.savera.activities.charts.SleepAnalysis;
import id.icapps.savera.activities.charts.StepAnalysis;
import id.icapps.savera.activities.dashboard.AbstractDashboardWidget;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import id.icapps.savera.devices.xiaomi.XiaomiDailySummarySampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiSleepTimeSampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.entities.XiaomiDailySummarySample;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.BodyEnergySample;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.model.HrvSummarySample;
import id.icapps.savera.model.HrvValueSample;
import id.icapps.savera.model.PaiSample;
import id.icapps.savera.model.RespiratoryRateSample;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.model.TemperatureSample;
import id.icapps.savera.model.WeightSample;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.FormatUtils;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.Prefs;

public class MyDashboard extends Fragment {
    private static final Logger LOG = LoggerFactory.getLogger(MyDashboard.class);
    private static Calendar now = GregorianCalendar.getInstance();
    private TextView textNama, textNik, textDepartemen, textMess, textInfo, textSteps, textDistance, textActive, textSleep, textSleepType, textHeartRate, textCalories, textMoving, textStanding, textBloodOxygen, textBloodPressure, textStress, textPAI, textWeight, textVOMax;
    private TextView textDate, textOperator, textDevice, textTime, textToday, textYesterday, textRest, arrowLeft, arrowRight;
    private TextView tvNetworkStatus, tvApiStatus, tvConnectionAlert;
    private TextView tvSleepQuality, tvSleepQualitySide, tvFatigueRisk, tvSleepFlag;
    private TextView tvInsightDurationDeep, tvInsightRemAwake;
    private CircularProgressIndicator insightQualityRing;
    private View vNetworkDot, vApiDot, vSleepBonusDot;
    private View totalSleepCard, sleepAnalyticsCard;
    private Button btnFit1Ya, btnFit2Ya, btnFit3Ya, btnFit1Tdk, btnFit2Tdk, btnFit3Tdk;
    private ImageView imageProfile, imageProfile_;
    private ImageButton btnSync, btnReload, btnP5m, btnZona, btnTopNotification;
    private View notificationDotOverlay;
    private String employeePhoto;
    private int employeeId, companyId, departmentId, shiftId, deviceId;
    private int isFit1, isFit2, isFit3;
    private final Map<String, AbstractDashboardWidget> widgetMap = new HashMap<>();
    private MyData myData1 = new MyData();
    private MyData myData2 = new MyData();
    private boolean isConfigChanged = false;
    private boolean mode_24h;
    private NestedScrollView scrollView;
    private ProgressBar loading;
    private CircularProgressIndicator loadingSleep;
    private LocalStorage localStorage;
    private final Handler connectionHandler = new Handler(Looper.getMainLooper());
    private AlertDialog poorConnectionDialog;
    private boolean poorPopupShown = false;
    private long poorSinceMillis = 0L;
    private long slowSinceMillis = 0L;
    private static final long POOR_CONNECTION_POPUP_DELAY_MS = 60_000L;
    private static final long SLOW_FTW_UNLOCK_DELAY_MS = 300_000L;
    private static final long CONNECTION_CHECK_INTERVAL_MS = 60_000L;
    private static final long API_HEALTH_CACHE_MS = 120_000L;
    private static final long API_PROBE_HEALTHY_INTERVAL_MS = 300_000L;
    private static final long API_PROBE_DEGRADED_INTERVAL_MS = 45_000L;
    private static final long API_SLOW_THRESHOLD_MS = 2_500L;
    private static final long DEVICE_LOOKUP_CACHE_MS = 600_000L;
    private static final long DEVICE_LOOKUP_FAIL_RETRY_MS = 60_000L;
    private static final long SUMMARY_DUPLICATE_BLOCK_MS = 300_000L;
    private static final long P5M_RECENT_WINDOW_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final int NOTIFICATION_DAYS = 30;
    private static final int NOTIFICATION_LIST_LIMIT = 20;
    private static final int NOTIFICATION_BADGE_LIMIT = 2;
    private static final int MAX_ACTIVITY_POINTS_UPLOAD = 720;
    private static final int MAX_SLEEP_POINTS_UPLOAD = 720;
    private static final int MAX_STRESS_POINTS_UPLOAD = 360;
    private static final int MAX_BIOMETRIC_POINTS_UPLOAD = 360;
    private long lastApiHealthCheckAt = 0L;
    private long lastApiProbeAttemptAt = 0L;
    private boolean lastApiHealth = false;
    private boolean lastApiSlow = false;
    private String lastDeviceLookupMac = "";
    private long lastDeviceLookupAt = 0L;
    private boolean lastDeviceLookupSuccess = false;
    private final AtomicBoolean connectionCheckInProgress = new AtomicBoolean(false);
    private final AtomicBoolean uploadQueueFlushInProgress = new AtomicBoolean(false);

    // Queue-wait / retry polling state
    private static final int QUEUE_WAIT_MAX_POLLS = 40;       // 40 × 3s ≈ 2 menit
    private static final int QUEUE_WAIT_POLL_MS   = 3_000;
    private final Handler queueWaitHandler = new Handler(Looper.getMainLooper());
    private int      queueWaitPollCount          = 0;
    private String   queueWaitPhase              = null;  // "summary" | "detail" | null
    private GBDevice queueWaitDevice             = null;
    private String   queueWaitUploadKey          = null;
    private String   queueWaitSummaryFingerprint = null;
    private String   queueWaitMacAddress         = null;

    private int sleepAnalyticsTapCount = 0;
    private boolean sleepAnalyticsUnlocked = false;
    private boolean ownershipMismatchDialogShown = false;

    private JSONArray jsonActivity = new JSONArray();
    private JSONArray jsonSleep = new JSONArray();
    private JSONArray jsonStress = new JSONArray();
    private JSONArray jsonRespiratoryRate = new JSONArray();
    private JSONArray jsonPai = new JSONArray();
    private JSONArray jsonSpo2 = new JSONArray();
    private JSONArray jsonTemperature = new JSONArray();
    private JSONArray jsonCycling = new JSONArray();
    private JSONArray jsonWeight = new JSONArray();
    private JSONArray jsonHeartRateMax = new JSONArray();
    private JSONArray jsonHeartRateResting = new JSONArray();
    private JSONArray jsonHeartRateManual = new JSONArray();
    private JSONArray jsonHrvSummary = new JSONArray();
    private JSONArray jsonHrvValue = new JSONArray();
    private JSONArray jsonBodyEnergy = new JSONArray();

    public static final String ACTION_CONFIG_CHANGE = "id.icapps.savera.activities.dashboardfragment.action.config_change";
    private final Runnable connectionStatusChecker = new Runnable() {
        @Override
        public void run() {
            checkConnectionAndApiStatus();
            connectionHandler.postDelayed(this, CONNECTION_CHECK_INTERVAL_MS);
        }
    };
    private final Runnable refreshFromDataEvent = this::refresh;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;
            switch (action) {
                case GBApplication.ACTION_NEW_DATA:
                    // Some providers broadcast without EXTRA_DEVICE and/or before DB write is fully visible.
                    // Debounce a bit to ensure freshly fetched samples are already committed.
                    connectionHandler.removeCallbacks(refreshFromDataEvent);
                    connectionHandler.postDelayed(refreshFromDataEvent, 1200L);
                    break;
                case GBDevice.ACTION_DEVICE_CHANGED:
                    refresh();
                    break;
                case ACTION_CONFIG_CHANGE:
                    isConfigChanged = true;
                    break;
                case NotificationInboxActivity.ACTION_NOTIFICATION_STATE_CHANGED:
                    setNotificationBadgeCount(intent.getIntExtra(NotificationInboxActivity.EXTRA_UNREAD_COUNT, 0));
                    break;
            }
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(R.layout.my_dashboard, container, false);

        Prefs prefs = GBApplication.getPrefs();
        mode_24h = prefs.getBoolean("dashboard_widget_today_24h", true);

        textNama = view.findViewById(R.id.textNama);
        textNik = view.findViewById(R.id.textNik);
        textDepartemen = view.findViewById(R.id.textDepartemen);
        textMess = view.findViewById(R.id.textMess);
        textInfo = view.findViewById(R.id.textInfo);
        textSteps = view.findViewById(R.id.textSteps);
        textDistance = view.findViewById(R.id.textDistance);
        textActive = view.findViewById(R.id.textActive);
        textSleep = view.findViewById(R.id.textSleep);
        textSleepType = view.findViewById(R.id.textSleepType);
        textHeartRate = view.findViewById(R.id.textHeartRate);
        textCalories = view.findViewById(R.id.textCalories);
        textMoving = view.findViewById(R.id.textMoving);
        textStanding = view.findViewById(R.id.textStanding);
        textBloodOxygen = view.findViewById(R.id.textBloodOxygen);
        textBloodPressure = view.findViewById(R.id.textBloodPressure);
        textStress = view.findViewById(R.id.textStress);
        textPAI = view.findViewById(R.id.textPAI);
        textWeight = view.findViewById(R.id.textWeight);
        textVOMax = view.findViewById(R.id.textVOMax);

        textDate = view.findViewById(R.id.dashboard_date);
        textOperator = view.findViewById(R.id.textOperator);
        textDevice = view.findViewById(R.id.textDevice);
        textTime = view.findViewById(R.id.textTime);
        textToday = view.findViewById(R.id.textToday);
        textYesterday = view.findViewById(R.id.textYesterday);
        textRest = view.findViewById(R.id.textRest);
        tvNetworkStatus = view.findViewById(R.id.tvNetworkStatus);
        tvApiStatus = view.findViewById(R.id.tvApiStatus);
        tvConnectionAlert = view.findViewById(R.id.tvConnectionAlert);
        vNetworkDot = view.findViewById(R.id.vNetworkDot);
        vApiDot = view.findViewById(R.id.vApiDot);
        vSleepBonusDot = view.findViewById(R.id.vSleepBonusDot);
        totalSleepCard = view.findViewById(R.id.totalSleepCard);
        sleepAnalyticsCard = view.findViewById(R.id.sleepAnalyticsCard);
        tvSleepQuality = view.findViewById(R.id.tvSleepQuality);
        tvSleepQualitySide = view.findViewById(R.id.tvSleepQualitySide);
        tvFatigueRisk = view.findViewById(R.id.tvFatigueRisk);
        tvSleepFlag = view.findViewById(R.id.tvSleepFlag);
        tvInsightDurationDeep = view.findViewById(R.id.tvInsightDurationDeep);
        tvInsightRemAwake = view.findViewById(R.id.tvInsightRemAwake);
        insightQualityRing = view.findViewById(R.id.insightQualityRing);

        scrollView = view.findViewById(R.id.my_scroll);

        localStorage = new LocalStorage(view.getContext());
        if (!localStorage.getEmployee().isEmpty() && !localStorage.getEmployee().isBlank()) {
            try {
                JSONObject jsonEmployee = new JSONObject(localStorage.getEmployee());
                if (jsonEmployee.has("fullname") && !jsonEmployee.getString("fullname").equals("null")) {
                    textNama.setText(jsonEmployee.getString("fullname"));
                }
                if (jsonEmployee.has("code") && !jsonEmployee.getString("code").equals("null")) {
                    textNik.setText(jsonEmployee.getString("code"));
                }
                if (jsonEmployee.has("department_name") && !jsonEmployee.getString("department_name").equals("null")) {
                    textDepartemen.setText(jsonEmployee.getString("department_name"));
                }
                if (jsonEmployee.has("mess_name") && !jsonEmployee.getString("mess_name").equals("null")) {
                    textMess.setText(jsonEmployee.getString("mess_name"));
                }
                if (jsonEmployee.has("photo") && !jsonEmployee.getString("photo").equals("null")) {
                    employeePhoto = jsonEmployee.getString("photo");
                }
            } catch (JSONException e) {
                LOG.warn("Failed parse employee profile on dashboard", e);
            }
        }

        imageProfile_ = view.findViewById(R.id.imageProfile_);
        imageProfile = view.findViewById(R.id.imageProfile);
        View legacyNotificationButton = view.findViewById(R.id.btnTopNotification);
        View notificationDot = view.findViewById(R.id.notificationDot);
        btnTopNotification = view.findViewById(R.id.btnTopNotificationOverlay);
        notificationDotOverlay = view.findViewById(R.id.notificationDotOverlay);
        if (legacyNotificationButton != null) {
            legacyNotificationButton.setVisibility(View.GONE);
        }
        if (notificationDot != null) {
            notificationDot.setVisibility(View.GONE);
        }
        if (btnTopNotification != null) {
            btnTopNotification.bringToFront();
            btnTopNotification.setElevation(40f);
        }
        imageProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getActivity() != null;
                ((HomeActivity) getActivity()).changeViewPagerPostition(4);
            }
        });
        imageProfile.setOnLongClickListener(v -> showDashboardHint("Buka profil operator"));
        if (btnTopNotification != null) {
            btnTopNotification.setOnClickListener(v -> openNotificationInbox());
            btnTopNotification.setOnLongClickListener(v -> showDashboardHint("Buka inbox notifikasi"));
        }

        showImage();
        refreshNotificationBadgeAsync();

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

        loading = view.findViewById(R.id.progressbar);
        loading.setProgress(0);
        loading.setIndeterminate(true);
        loading.setVisibility(View.GONE);

        loadingSleep = view.findViewById(R.id.loadingSleep);
        loadingSleep.setProgress(0);

        btnFit1Ya = view.findViewById(R.id.btnFit1Ya);
        btnFit2Ya = view.findViewById(R.id.btnFit2Ya);
        btnFit3Ya = view.findViewById(R.id.btnFit3Ya);
        btnFit1Tdk = view.findViewById(R.id.btnFit1Tdk);
        btnFit2Tdk = view.findViewById(R.id.btnFit2Tdk);
        btnFit3Tdk = view.findViewById(R.id.btnFit3Tdk);

        btnFit1Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        btnFit2Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        btnFit3Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        btnFit1Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        btnFit2Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        btnFit3Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));

        isFit1 = -1;
        isFit2 = -1;
        isFit3 = -1;

        btnFit1Ya.setOnClickListener(v -> {
            isFit1 = 1;
            btnFit1Ya.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
            btnFit1Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        });

        btnFit2Ya.setOnClickListener(v -> {
            isFit2 = 1;
            btnFit2Ya.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
            btnFit2Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        });

        btnFit3Ya.setOnClickListener(v -> {
            isFit3 = 1;
            btnFit3Ya.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
            btnFit3Tdk.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
        });

        btnFit1Tdk.setOnClickListener(v -> {
            isFit1 = 0;
            btnFit1Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
            btnFit1Tdk.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
        });

        btnFit2Tdk.setOnClickListener(v -> {
            isFit2 = 0;
            btnFit2Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
            btnFit2Tdk.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
        });

        btnFit3Tdk.setOnClickListener(v -> {
            isFit3 = 0;
            btnFit3Ya.setBackgroundColor(getResources().getColor(R.color.chart_stress_relaxed));
            btnFit3Tdk.setBackgroundColor(getResources().getColor(R.color.chart_deep_sleep_light));
        });

        btnP5m = view.findViewById(R.id.btnP5m);
        btnP5m.setOnClickListener(v -> {
            assert getActivity() != null;
            ((HomeActivity) getActivity()).changeViewPagerPostition(8);
        });
        btnP5m.setOnLongClickListener(v -> showDashboardHint("Buka menu P5M"));

        btnZona = view.findViewById(R.id.btnZona);
        btnZona.setOnClickListener(v -> {
            assert getActivity() != null;
            ((HomeActivity) getActivity()).changeViewPagerPostition(9);
        });
        btnZona.setOnLongClickListener(v -> showDashboardHint("Buka Zona Pintar"));

        btnSync = view.findViewById(R.id.btnSync);
        btnSync.setOnClickListener(this::sendSummary);
        btnSync.setOnLongClickListener(v -> showDashboardHint("Kirim data wearable hari ini ke server"));

        btnReload = view.findViewById(R.id.btnReload);
        btnReload.setOnClickListener(v -> triggerDashboardReload());
        btnReload.setOnLongClickListener(v -> {
            take_share_screenshot(getActivity(), true);
            return true;
        });
        tvConnectionAlert.setOnClickListener(v -> triggerDashboardReload());
        if (totalSleepCard != null) {
            totalSleepCard.setOnClickListener(v -> handleSleepAnalyticsSecretTap());
        }
        textSleepType.setOnClickListener(v -> handleSleepAnalyticsSecretTap());

        if (savedInstanceState != null && savedInstanceState.containsKey("dashboard_data") && myData1.isEmpty()) {
            myData1 = (MyData) savedInstanceState.getSerializable("dashboard_data");
        } else if (myData1.isEmpty()) {
            reloadPreferences();
        }

        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction(ACTION_CONFIG_CHANGE);
        filterLocal.addAction(NotificationInboxActivity.ACTION_NOTIFICATION_STATE_CHANGED);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mReceiver, filterLocal);

        getBanner(view);
        updateConnectionUi(false, false, false, false, false);
        updateSleepQuickAnalysis();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        startConnectionStatusMonitoring();
        flushPendingUploadQueueAsync(false);
        refreshNotificationBadgeAsync();
        if (isConfigChanged) {
            isConfigChanged = false;
            fullRefresh();
        } else if (myData1.isEmpty() || !widgetMap.containsKey("today")) {
            refresh();
        }
    }

    @Override
    public void onPause() {
        stopConnectionStatusMonitoring();
        dismissPoorConnectionDialog();
        super.onPause();
    }

    @Override
    public void onDestroy() {
        stopConnectionStatusMonitoring();
        connectionHandler.removeCallbacks(refreshFromDataEvent);
        dismissPoorConnectionDialog();
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mReceiver);
        // Stop any in-progress queue-wait polling
        queueWaitHandler.removeCallbacksAndMessages(null);
        queueWaitPhase = null;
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

    public void triggerPullToRefresh() {
        fullRefresh();
        checkConnectionAndApiStatus();
    }

    private static final class DashboardNotificationItem {
        long id;
        String title;
        String message;
        String kind;
        int status;
        String createdAt;
    }

    private void refreshNotificationBadgeAsync() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        new Thread(() -> {
            int unreadCount = 0;
            String url = ApiRouteManager.getPreferredApiBase(activity)
                    + "/notifications?days=" + NOTIFICATION_DAYS
                    + "&limit=" + NOTIFICATION_BADGE_LIMIT;

            Http http = new Http(activity, url);
            http.setMethod("get");
            http.setToken(true);
            http.send();

            if (http.getStatusCode() == 200) {
                try {
                    JSONObject response = new JSONObject(http.getResponse());
                    int parsedUnread = response.optInt("unread_count", -1);
                    if (parsedUnread < 0) {
                        JSONObject meta = response.optJSONObject("meta");
                        parsedUnread = meta == null ? 0 : meta.optInt("unread_count", 0);
                    }
                    unreadCount = Math.max(0, parsedUnread);
                } catch (JSONException ignored) {
                }
            }

            int finalUnreadCount = unreadCount;
            Activity uiActivity = getActivity();
            if (uiActivity != null && !uiActivity.isFinishing() && !uiActivity.isDestroyed()) {
                uiActivity.runOnUiThread(() -> setNotificationBadgeCount(finalUnreadCount));
            }
        }).start();
    }

    private void setNotificationBadgeCount(int unreadCount) {
        if (notificationDotOverlay == null) {
            return;
        }
        notificationDotOverlay.setVisibility(unreadCount > 0 ? View.VISIBLE : View.GONE);
    }

    private void openNotificationInbox() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        startActivity(new Intent(activity, NotificationInboxActivity.class));
    }

    private List<DashboardNotificationItem> parseNotificationItems(JSONObject response) {
        List<DashboardNotificationItem> items = new ArrayList<>();
        JSONArray data = response.optJSONArray("data");
        if (data == null) {
            return items;
        }

        for (int i = 0; i < data.length(); i++) {
            JSONObject row = data.optJSONObject(i);
            if (row == null) {
                continue;
            }
            DashboardNotificationItem item = new DashboardNotificationItem();
            item.id = row.optLong("id", 0L);
            item.title = row.optString("title", "Notifikasi");
            item.message = row.optString("message", "");
            item.kind = row.optString("kind", "info");
            item.status = row.optInt("status", 0);
            item.createdAt = row.optString("created_at", "-");
            items.add(item);
        }

        return items;
    }

    private void showNotificationInboxDialog(List<DashboardNotificationItem> items, int unreadCount) {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        if (items == null || items.isEmpty()) {
            toast(activity, "Tidak ada notifikasi terbaru", Toast.LENGTH_SHORT, GB.INFO);
            return;
        }

        CharSequence[] labels = new CharSequence[items.size()];
        for (int i = 0; i < items.size(); i++) {
            DashboardNotificationItem item = items.get(i);
            String prefix = item.status == 0 ? "[BARU] " : "";
            String title = TextUtils.isEmpty(item.title) ? "Notifikasi" : item.title.trim();
            String message = TextUtils.isEmpty(item.message) ? "-" : item.message.trim();
            if (message.length() > 80) {
                message = message.substring(0, 80) + "...";
            }
            labels[i] = prefix + title + "\n" + message + "\n" + formatNotificationTime(item.createdAt);
        }

        String title = unreadCount > 0 ? "Notifikasi (" + unreadCount + " baru)" : "Notifikasi";
        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setItems(labels, (dialog, which) -> {
                    DashboardNotificationItem selected = items.get(which);
                    showNotificationDetailDialog(selected);
                    if (selected.status == 0 && selected.id > 0) {
                        markNotificationReadAsync(selected.id);
                    }
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void showNotificationDetailDialog(DashboardNotificationItem item) {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        String title = TextUtils.isEmpty(item.title) ? "Notifikasi" : item.title;
        String message = TextUtils.isEmpty(item.message) ? "-" : item.message;
        String detail = "Jenis: " + (TextUtils.isEmpty(item.kind) ? "info" : item.kind)
                + "\nWaktu: " + formatNotificationTime(item.createdAt)
                + "\n\n" + message;

        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(detail)
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void markNotificationReadAsync(long notificationId) {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        new Thread(() -> {
            String url = ApiRouteManager.getPreferredApiBase(activity) + "/notifications/" + notificationId + "/read";
            Http http = new Http(activity, url);
            http.setMethod("post");
            http.setToken(true);
            http.send();

            if (http.getStatusCode() >= 200 && http.getStatusCode() < 300) {
                refreshNotificationBadgeAsync();
            }
        }).start();
    }

    private String formatNotificationTime(String rawValue) {
        if (TextUtils.isEmpty(rawValue)) {
            return "-";
        }
        String value = rawValue.trim().replace('T', ' ');
        int dotIndex = value.indexOf('.');
        if (dotIndex > 0) {
            value = value.substring(0, dotIndex);
        }
        if (value.endsWith("Z")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private void refresh() {
        if (loading != null) {
            loading.setVisibility(View.VISIBLE);
        }
        now.set(Calendar.HOUR_OF_DAY, 23);
        now.set(Calendar.MINUTE, 59);
        now.set(Calendar.SECOND, 59);
        myData1.clear();
        myData2.clear();
        reloadPreferences();
        getDevice();
        assert getActivity() != null;
        ((HomeActivity) getActivity()).setDateNow(now);

        if (((HomeActivity) getActivity()).getScrollDown()) {
            ((HomeActivity) getActivity()).setScrollDown(false);
            scrollView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    scrollView.fullScroll(View.FOCUS_DOWN);
                }
            }, 1000);
        }
    }

    private void triggerDashboardReload() {
        if (!isAdded()) {
            return;
        }
        refreshNotificationBadgeAsync();
        checkConnectionAndApiStatus();
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
        fullRefresh();
        toast(requireActivity(), "Dashboard diperbarui", Toast.LENGTH_SHORT, GB.INFO);
    }

    private boolean showDashboardHint(final String message) {
        if (!isAdded()) {
            return true;
        }
        toast(requireActivity(), message, Toast.LENGTH_SHORT, GB.INFO);
        return true;
    }

    private void reloadPreferences() {
        Prefs prefs = GBApplication.getPrefs();
        final GBDevice primaryDevice = getPrimaryDashboardDevice();
        final String preferredDeviceAddress = primaryDevice != null ? resolveDeviceMacAddress(primaryDevice) : null;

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

    private boolean isOfflineDeviceModeEnabled() {
        return localStorage != null && localStorage.getOfflineDeviceMode();
    }

    private void hydrateUploadIdentityFromLocalProfile() {
        try {
            String employeeRaw = localStorage.getEmployee();
            if (TextUtils.isEmpty(employeeRaw)) {
                return;
            }
            JSONObject jsonEmployee = new JSONObject(employeeRaw);
            if (employeeId <= 0 && jsonEmployee.has("id") && !"null".equals(jsonEmployee.getString("id"))) {
                employeeId = jsonEmployee.getInt("id");
            }
            if (companyId <= 0 && jsonEmployee.has("company_id") && !"null".equals(jsonEmployee.getString("company_id"))) {
                companyId = jsonEmployee.getInt("company_id");
            }
            if (departmentId <= 0 && jsonEmployee.has("department_id") && !"null".equals(jsonEmployee.getString("department_id"))) {
                departmentId = jsonEmployee.getInt("department_id");
            }
        } catch (JSONException e) {
            LOG.warn("Failed to hydrate upload identity from local profile", e);
        }
    }

    private int getLoggedEmployeeId() {
        try {
            final String employeeRaw = localStorage.getEmployee();
            if (TextUtils.isEmpty(employeeRaw)) {
                return 0;
            }
            final JSONObject jsonEmployee = new JSONObject(employeeRaw);
            if (jsonEmployee.has("id") && !"null".equals(jsonEmployee.getString("id"))) {
                return jsonEmployee.getInt("id");
            }
        } catch (Exception e) {
            LOG.warn("Failed to parse logged employee id", e);
        }
        return 0;
    }

    @Nullable
    private String getLoggedEmployeeCode() {
        try {
            final String employeeRaw = localStorage.getEmployee();
            if (TextUtils.isEmpty(employeeRaw)) {
                return null;
            }
            final JSONObject jsonEmployee = new JSONObject(employeeRaw);
            if (jsonEmployee.has("code") && !"null".equals(jsonEmployee.getString("code"))) {
                return jsonEmployee.getString("code");
            }
        } catch (Exception e) {
            LOG.warn("Failed to parse logged employee code", e);
        }
        return null;
    }

    private boolean isDeviceOwnedByLoggedUser(@NonNull JSONObject jsonEmployee) {
        final int loggedId = getLoggedEmployeeId();
        final String loggedCode = getLoggedEmployeeCode();
        final int deviceEmployeeId = jsonEmployee.optInt("id", 0);
        final String deviceEmployeeCode = jsonEmployee.optString("code", "");

        if (loggedId > 0 && deviceEmployeeId > 0) {
            return loggedId == deviceEmployeeId;
        }
        if (!TextUtils.isEmpty(loggedCode) && !TextUtils.isEmpty(deviceEmployeeCode)) {
            return loggedCode.equalsIgnoreCase(deviceEmployeeCode);
        }
        // If we cannot verify identity, keep current behavior.
        return true;
    }

    private void showOwnershipMismatchDialog() {
        if (ownershipMismatchDialogShown) {
            return;
        }
        ownershipMismatchDialogShown = true;
        final Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle("Verifikasi Ulang Diperlukan")
                .setMessage("Perangkat terdeteksi milik operator lain. Silakan verifikasi ulang akun Anda sebelum melanjutkan.")
                .setCancelable(false)
                .setPositiveButton("Verifikasi Ulang", (dialog, which) -> {
                    localStorage.setToken("");
                    Intent intent = new Intent(activity, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Tutup", (dialog, which) -> {
                })
                .show();
    }

    private void applyLocalEmployeeProfile(GBDevice primaryDevice) {
        hydrateUploadIdentityFromLocalProfile();
        try {
            String employeeRaw = localStorage.getEmployee();
            if (!TextUtils.isEmpty(employeeRaw)) {
                JSONObject jsonEmployee = new JSONObject(employeeRaw);
                if (jsonEmployee.has("fullname") && !"null".equals(jsonEmployee.getString("fullname"))) {
                    final String fullname = jsonEmployee.getString("fullname");
                    textOperator.setText(": " + fullname);
                    textNama.setText(fullname);
                    if (primaryDevice != null) {
                        primaryDevice.setAlias(fullname);
                    }
                }
                if (jsonEmployee.has("code") && !"null".equals(jsonEmployee.getString("code"))) {
                    textNik.setText(jsonEmployee.getString("code"));
                }
                if (jsonEmployee.has("department_name") && !"null".equals(jsonEmployee.getString("department_name"))) {
                    textDepartemen.setText(jsonEmployee.getString("department_name"));
                }
                if (jsonEmployee.has("mess_name") && !"null".equals(jsonEmployee.getString("mess_name"))) {
                    textMess.setText(jsonEmployee.getString("mess_name"));
                }
                if (jsonEmployee.has("photo") && !"null".equals(jsonEmployee.getString("photo"))) {
                    employeePhoto = jsonEmployee.getString("photo");
                    showImage();
                }
            }
        } catch (JSONException e) {
            LOG.warn("Failed apply local employee profile", e);
        }
    }

    private boolean applyCachedDeviceRegistration(@Nullable final String macAddress, @Nullable final GBDevice primaryDevice) {
        if (TextUtils.isEmpty(macAddress)) {
            return false;
        }
        try {
            final String raw = localStorage.getDeviceRegistrationCache();
            if (TextUtils.isEmpty(raw)) {
                return false;
            }
            final JSONObject cache = new JSONObject(raw);
            final String cachedMac = cache.optString("mac_address", "");
            if (!macAddress.equalsIgnoreCase(cachedMac)) {
                return false;
            }

            deviceId = cache.optInt("device_id", deviceId);
            if (cache.has("employee") && !"null".equals(cache.optString("employee"))) {
                final String employeeRaw = cache.optString("employee");
                localStorage.setEmployee(employeeRaw);
                final JSONObject jsonEmployee = new JSONObject(employeeRaw);
                if (jsonEmployee.has("fullname") && !"null".equals(jsonEmployee.getString("fullname"))) {
                    final String fullname = jsonEmployee.getString("fullname");
                    textOperator.setText(": " + fullname);
                    textNama.setText(fullname);
                    if (primaryDevice != null) {
                        primaryDevice.setAlias(fullname);
                    }
                }
                if (jsonEmployee.has("code") && !"null".equals(jsonEmployee.getString("code"))) {
                    textNik.setText(jsonEmployee.getString("code"));
                }
                if (jsonEmployee.has("department_name") && !"null".equals(jsonEmployee.getString("department_name"))) {
                    textDepartemen.setText(jsonEmployee.getString("department_name"));
                }
                if (jsonEmployee.has("mess_name") && !"null".equals(jsonEmployee.getString("mess_name"))) {
                    textMess.setText(jsonEmployee.getString("mess_name"));
                }
                employeeId = jsonEmployee.optInt("id", employeeId);
                companyId = jsonEmployee.optInt("company_id", companyId);
                departmentId = jsonEmployee.optInt("department_id", departmentId);
                if (jsonEmployee.has("photo") && !"null".equals(jsonEmployee.getString("photo"))) {
                    employeePhoto = jsonEmployee.getString("photo");
                    showImage();
                }
            }
            if (cache.has("shift") && !"null".equals(cache.optString("shift"))) {
                final String shiftRaw = cache.optString("shift");
                localStorage.setShift(shiftRaw);
                try {
                    final JSONObject jsonShift = new JSONObject(shiftRaw);
                    shiftId = jsonShift.optInt("id", shiftId);
                } catch (Exception ignored) {
                }
            }
            return true;
        } catch (Exception e) {
            LOG.warn("Failed apply cached device registration", e);
            return false;
        }
    }

    private void cacheDeviceRegistration(@NonNull final String macAddress, @NonNull final JSONObject response) {
        try {
            final JSONObject cache = new JSONObject();
            cache.put("mac_address", macAddress);
            cache.put("device_id", response.optInt("id", 0));
            if (response.has("employee")) {
                cache.put("employee", response.optString("employee", "null"));
            }
            if (response.has("shift")) {
                cache.put("shift", response.optString("shift", "null"));
            }
            cache.put("updated_at", System.currentTimeMillis());
            localStorage.setDeviceRegistrationCache(cache.toString());
        } catch (Exception e) {
            LOG.warn("Failed caching device registration", e);
        }
    }

    @SuppressLint("SetTextI18n")
    private void draw() {
        if (loading != null) {
            loading.setVisibility(View.GONE);
        }
        Calendar today = GregorianCalendar.getInstance();
        int hour = today.get(Calendar.HOUR_OF_DAY);

        textDate.setText(new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(now.getTime()));
        if (DateTimeUtils.isSameDay(today, now)) {
            arrowRight.setAlpha(0.5f);
            // btnSync.setEnabled(true);
        } else {
            arrowRight.setAlpha(1);
            // btnSync.setEnabled(false);
        }

        final long totalActiveMinutes = myData1.getActiveMinutesTotal();
        final String valueActive = String.format(
                Locale.ROOT,
                "%d:%02d",
                (int) Math.floor(totalActiveMinutes / 60f),
                (int) (totalActiveMinutes % 60f)
        );
        textActive.setText(valueActive);

        long totalSleepMinutes = myData1.getSleepMinutesTotal();
        final boolean sleepRestBonusEnabled = isSleepRestBonusEnabled();
        updateSleepRestBonusIndicator(sleepRestBonusEnabled);
        final long restBonusMinutes = sleepRestBonusEnabled ? myData1.sleepRestBonus : 0L;
        final long sleepTodayAdjusted = myData1.sleepToday + restBonusMinutes;
        if (sleepTodayAdjusted > 0) {
            // Keep dashboard primary "Total Sleep" aligned with adjusted daily summary.
            totalSleepMinutes = sleepTodayAdjusted;
            myData1.sleepTotalMinutes = totalSleepMinutes;
        }
        final String valueSleep = String.format(
                Locale.ROOT,
                "%d:%02d",
                (int) Math.floor(totalSleepMinutes / 60f),
                (int) (totalSleepMinutes % 60f)
        );
        textSleep.setText(valueSleep);
        if (restBonusMinutes > 0) {
            textSleepType.setText("Total Sleep\n(" + myData1.sleepType + ", bonus +" + formatSleepMinutes(restBonusMinutes) + ")");
        } else {
            textSleepType.setText("Total Sleep\n(" + myData1.sleepType + ")");
        }
        loadingSleep.setProgress((int) Math.floor(totalSleepMinutes / 60f));

        textSteps.setText(String.valueOf(myData1.getStepsTotal()));
        textDistance.setText(FormatUtils.getFormattedDistanceLabel(myData1.getDistanceTotal()));

        textHeartRate.setText(String.format("%s bpm", myData1.getHeartRate()));
        textCalories.setText(String.format("%s kcal", myData1.getCalories()));
        textMoving.setText("-");
        textStanding.setText("-");
        textBloodOxygen.setText(String.format("%s%%", myData1.getBloodOxygen()));
        textBloodPressure.setText("-");
        textStress.setText(String.valueOf(myData1.getStress()));
        textPAI.setText("-");
        textWeight.setText("-");
        textVOMax.setText("-");

        if ((int) Math.floor(totalSleepMinutes / 60f) >= 6) {
            textInfo.setText("Anda Boleh Bekerja");
            textInfo.setTextColor(getResources().getColor(R.color.hrv_status_balanced));
        } else if ((int) Math.floor(totalSleepMinutes / 60f) >= 5) {
            textInfo.setText("Anda boleh bekerja\nnamun dalam pengawasan");
            textInfo.setTextColor(getResources().getColor(R.color.chart_deep_sleep_light));
        } else {
            textInfo.setText("Anda Tidak Boleh Bekerja");
            textInfo.setTextColor(getResources().getColor(R.color.hrv_status_char_line_color));
        }

        final String tsFrom = new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date(myData1.sleepFrom * 1000L));
        final String tsTo = new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date(myData1.sleepTo * 1000L));
        textTime.setText(tsFrom + " - " + tsTo);

        final String sleepToday = formatSleepMinutes(sleepTodayAdjusted);
        textToday.setText(sleepToday);

        final String sleepYesterday = formatSleepMinutes(myData1.sleepYesterday);
        textYesterday.setText(sleepYesterday);

        final String sleepRest = (sleepRestBonusEnabled && restBonusMinutes > 0)
                ? formatSleepMinutes(myData1.sleepRest) + " (bonus +" + formatSleepMinutes(restBonusMinutes) + ")"
                : formatSleepMinutes(myData1.sleepRest);
        textRest.setText(sleepRest);
        updateSleepQuickAnalysis();
    }

    private void handleSleepAnalyticsSecretTap() {
        sleepAnalyticsTapCount++;
        if (sleepAnalyticsTapCount < 10) {
            return;
        }
        sleepAnalyticsTapCount = 0;
        sleepAnalyticsUnlocked = !sleepAnalyticsUnlocked;
        setSleepAnalyticsVisible(sleepAnalyticsUnlocked);
        if (sleepAnalyticsUnlocked) {
            updateSleepQuickAnalysis();
            toast(requireActivity(), "Savera Insight aktif", Toast.LENGTH_SHORT, GB.INFO);
        } else {
            toast(requireActivity(), "Savera Insight disembunyikan", Toast.LENGTH_SHORT, GB.INFO);
        }
    }

    private void setSleepAnalyticsVisible(final boolean visible) {
        if (sleepAnalyticsCard == null) {
            return;
        }
        if (visible) {
            sleepAnalyticsCard.setVisibility(View.VISIBLE);
            sleepAnalyticsCard.setAlpha(0f);
            sleepAnalyticsCard.animate().alpha(1f).setDuration(220).start();
            return;
        }
        sleepAnalyticsCard.animate()
                .alpha(0f)
                .setDuration(180)
                .withEndAction(() -> {
                    if (sleepAnalyticsCard != null) {
                        sleepAnalyticsCard.setVisibility(View.GONE);
                        sleepAnalyticsCard.setAlpha(1f);
                    }
                })
                .start();
    }

    private void updateSleepQuickAnalysis() {
        if (tvSleepQuality == null || tvFatigueRisk == null || tvSleepFlag == null) {
            return;
        }

        final long totalSleepMinutes = myData1.sleepTotalMinutes;
        final long deep = myData1.deepSleepTotalMinutes;
        final long rem = myData1.remSleepTotalMinutes;
        final long awake = myData1.awakeSleepTotalMinutes;

        if (totalSleepMinutes <= 0) {
            tvSleepQuality.setText("-");
            if (tvSleepQualitySide != null) tvSleepQualitySide.setText("-");
            tvSleepQuality.setTextColor(Color.parseColor("#0F172A"));
            if (tvSleepQualitySide != null) tvSleepQualitySide.setTextColor(Color.parseColor("#1D2738"));
            tvFatigueRisk.setText("-");
            tvSleepFlag.setText("Data tidur belum cukup untuk dianalisa.");
            if (tvInsightDurationDeep != null) tvInsightDurationDeep.setText("-");
            if (tvInsightRemAwake != null) tvInsightRemAwake.setText("-");
            if (insightQualityRing != null) {
                insightQualityRing.setIndicatorColor(Color.parseColor("#CBD5E1"));
                insightQualityRing.setTrackColor(Color.parseColor("#E6EDF9"));
                insightQualityRing.setProgress(0);
            }
            return;
        }

        final float sleepHours = totalSleepMinutes / 60f;
        final float deepRatio = totalSleepMinutes > 0 ? (deep * 1f / totalSleepMinutes) : 0f;
        final float remRatio = totalSleepMinutes > 0 ? (rem * 1f / totalSleepMinutes) : 0f;
        final float awakeRatio = totalSleepMinutes > 0 ? (awake * 1f / totalSleepMinutes) : 0f;
        final int hr = myData1.heartRate;
        final int spo2 = myData1.bloodOxygen;
        final int stress = myData1.stress;
        final long qualityScore =
                (sleepHours >= 7f ? 35 : (sleepHours >= 6f ? 25 : (sleepHours >= 5f ? 15 : 5)))
                        + (deepRatio >= 0.16f && deepRatio <= 0.35f ? 20 : (deepRatio >= 0.12f ? 12 : 5))
                        + (remRatio >= 0.14f && remRatio <= 0.30f ? 20 : (remRatio >= 0.10f ? 12 : 5))
                        + (awakeRatio <= 0.12f ? 25 : (awakeRatio <= 0.20f ? 15 : 5));

        String quality;
        String risk;
        String flagCategory;
        String qualityReason;
        String riskReason;
        String flagReason;

        if (qualityScore >= 78) {
            quality = "Baik";
            risk = "Rendah";
            qualityReason = "Durasi tidur cukup, komposisi Deep/REM seimbang, dan tidur tidak banyak terputus.";
            riskReason = "Secara umum tubuh memiliki waktu pemulihan yang cukup untuk bekerja aman.";
        } else if (qualityScore >= 55) {
            quality = "Cukup";
            risk = "Sedang";
            qualityReason = "Ada bagian tidur yang belum ideal (durasi atau komposisi fase tidur).";
            riskReason = "Kelelahan masih terkendali, tapi konsentrasi bisa menurun di jam kerja tertentu.";
        } else {
            quality = "Buruk";
            risk = "Tinggi";
            qualityReason = "Durasi tidur kurang/terputus sehingga pemulihan tubuh tidak optimal.";
            riskReason = "Potensi fatigue tinggi dan bisa berdampak ke fokus, reaksi, serta pengambilan keputusan.";
        }

        final InsightAnomalyResult anomaly = evaluateWearAnomaly(
                sleepHours,
                deepRatio,
                remRatio,
                awakeRatio,
                totalSleepMinutes,
                hr,
                spo2,
                stress,
                myData1.sleepToday,
                myData1.sleepYesterday
        );
        flagCategory = anomaly.category;
        flagReason = anomaly.reason;

        final int fatigueScore = (int) Math.max(0, Math.min(100,
                (100 - qualityScore)
                        + (sleepHours < 5.5f ? 15 : 0)
                        + (awakeRatio > 0.25f ? 10 : 0)
                        + (stress >= 60 ? 10 : 0)
                        + (hr > 95 ? 10 : 0)
        ));
        if (fatigueScore >= 60) {
            risk = "Tinggi";
            riskReason = "Indikator tidur dan fisiologis menunjukkan pemulihan belum aman untuk kerja berisiko tinggi.";
        } else if (fatigueScore >= 35) {
            risk = "Sedang";
            riskReason = "Pemulihan belum stabil; tetap bisa bekerja dengan pengawasan fatigue dan jeda istirahat.";
        } else {
            risk = "Rendah";
            riskReason = "Indikator utama relatif stabil, risiko fatigue operasional lebih rendah.";
        }

        final String metricsLine =
                "Durasi: " + formatMinutesAsHourMinute(totalSleepMinutes)
                        + " | Deep: " + toPercent(deepRatio)
                        + " | REM: " + toPercent(remRatio)
                        + " | Awake: " + toPercent(awakeRatio);

        final int scoreColor;
        final int ringColor;
        final int qualityColor;
        if (qualityScore >= 78) {
            scoreColor = Color.parseColor("#36B44A");
            ringColor = Color.parseColor("#36B44A");
            qualityColor = Color.parseColor("#1C4D8F");
        } else if (qualityScore >= 55) {
            scoreColor = Color.parseColor("#F08A38");
            ringColor = Color.parseColor("#F08A38");
            qualityColor = Color.parseColor("#B06A1A");
        } else {
            scoreColor = Color.parseColor("#D14343");
            ringColor = Color.parseColor("#D14343");
            qualityColor = Color.parseColor("#B22727");
        }

        tvSleepQuality.setText(String.valueOf(qualityScore));
        tvSleepQuality.setTextColor(scoreColor);
        if (tvSleepQualitySide != null) {
            tvSleepQualitySide.setText(quality);
            tvSleepQualitySide.setTextColor(qualityColor);
        }
        if (tvInsightDurationDeep != null) {
            tvInsightDurationDeep.setText("Durasi Total: " + formatMinutesAsHourMinute(totalSleepMinutes) + "\nDeep Sleep: " + toPercent(deepRatio));
        }
        if (tvInsightRemAwake != null) {
            tvInsightRemAwake.setText("REM Sleep: " + toPercent(remRatio) + "\nAwake: " + toPercent(awakeRatio));
        }

        tvFatigueRisk.setText("Fatigue Risk: " + risk + "\nAlasan: " + riskReason);
        tvSleepFlag.setText(
                "Flag Status: " + flagCategory
                        + "\nAlasan: " + flagReason
        );
        if (insightQualityRing != null) {
            insightQualityRing.setIndicatorColor(ringColor);
            insightQualityRing.setTrackColor(Color.parseColor("#E6EDF9"));
            insightQualityRing.setProgress((int) Math.max(0, Math.min(100, qualityScore)));
        }
    }

    private InsightAnomalyResult evaluateWearAnomaly(
            final float sleepHours,
            final float deepRatio,
            final float remRatio,
            final float awakeRatio,
            final long totalSleepMinutes,
            final int hr,
            final int spo2,
            final int stress,
            final long sleepToday,
            final long sleepYesterday
    ) {
        int anomalyScore = 0;
        final List<String> evidences = new ArrayList<>();
        final boolean noPhysioSignal = hr <= 0 && spo2 <= 0 && stress <= 0 && totalSleepMinutes >= 120;
        if (noPhysioSignal) {
            anomalyScore += 45;
            evidences.add("sinyal HR/SpO2/stress tidak terbaca meski ada sesi tidur");
        }
        if (sleepHours > 14f || sleepHours < 2f) {
            anomalyScore += 35;
            evidences.add("durasi tidur sangat tidak wajar");
        }
        if (deepRatio + remRatio > 0.92f && sleepHours >= 4f) {
            anomalyScore += 20;
            evidences.add("komposisi fase terlalu ekstrem");
        }
        if (deepRatio < 0.05f && remRatio < 0.05f && sleepHours >= 4f) {
            anomalyScore += 25;
            evidences.add("fase tidur dalam/REM hampir tidak terbentuk");
        }
        if (awakeRatio > 0.45f && sleepHours >= 3f) {
            anomalyScore += 15;
            evidences.add("pola terbangun sangat tinggi");
        }
        if (hr > 0 && (hr < 35 || hr > 125)) {
            anomalyScore += 20;
            evidences.add("HR berada di luar pola tidur normal");
        }
        if (spo2 > 0 && (spo2 < 80 || spo2 > 100)) {
            anomalyScore += 15;
            evidences.add("SpO2 berada di luar rentang valid");
        }
        if (sleepYesterday > 0 && Math.abs(sleepToday - sleepYesterday) >= 360) {
            anomalyScore += 15;
            evidences.add("perubahan durasi sangat tajam vs hari sebelumnya");
        }

        final String category;
        final String reason;
        if (anomalyScore >= 70) {
            category = "Anomali Tinggi";
            if (noPhysioSignal) {
                reason = "Indikasi kuat wearable tidak dipakai normal di tubuh (kemungkinan diletakkan di objek seperti kipas/benda lain), atau sensor tidak menempel dengan benar.";
            } else {
                reason = "Indikasi kuat pemakaian tidak standar (misal longgar/berpindah posisi seperti ke kaki) atau perangkat berpindah pengguna. Bukti: " + joinEvidences(evidences);
            }
        } else if (anomalyScore >= 35) {
            category = "Perlu Verifikasi";
            reason = "Ada sinyal anomali pada pola tidur/biometrik. Perlu verifikasi cepat operator dan kondisi pemakaian wearable. Bukti: " + joinEvidences(evidences);
        } else {
            category = "Normal";
            reason = "Data tidur dan biometrik relatif konsisten. Indikasi terkuat: wearable dipakai wajar di tubuh.";
        }
        return new InsightAnomalyResult(category, reason);
    }

    private String joinEvidences(final List<String> evidences) {
        if (evidences == null || evidences.isEmpty()) {
            return "tidak ada indikator mayor.";
        }
        final int max = Math.min(3, evidences.size());
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < max; i++) {
            if (i > 0) {
                builder.append("; ");
            }
            builder.append(evidences.get(i));
        }
        return builder.toString();
    }

    private static class InsightAnomalyResult {
        private final String category;
        private final String reason;

        private InsightAnomalyResult(final String category, final String reason) {
            this.category = category;
            this.reason = reason;
        }
    }

    private String formatMinutesAsHourMinute(final long minutes) {
        final long h = minutes / 60;
        final long m = minutes % 60;
        return h + " jam " + m + " menit";
    }

    private String formatSleepMinutes(final long minutes) {
        final long safe = Math.max(0L, minutes);
        final long h = safe / 60;
        final long m = safe % 60;
        return String.format(Locale.ROOT, "%d jam, %02d menit", h, m);
    }

    private boolean isSleepRestBonusEnabled() {
        if (localStorage == null) {
            return true;
        }
        return localStorage.getSleepRestBonusEnabled();
    }

    private void updateSleepRestBonusIndicator(final boolean enabled) {
        if (vSleepBonusDot == null) {
            return;
        }
        final int color = enabled ? Color.parseColor("#22C55E") : Color.parseColor("#94A3B8");
        vSleepBonusDot.setBackgroundTintList(ColorStateList.valueOf(color));
        vSleepBonusDot.setAlpha(enabled ? 1f : 0.6f);
        vSleepBonusDot.setContentDescription(enabled ? "Bonus istirahat aktif" : "Bonus istirahat nonaktif");
    }

    private String toPercent(final float ratio) {
        return Math.round(ratio * 100f) + "%";
    }

    private boolean isUsableMacAddress(@Nullable final String mac) {
        if (mac == null) {
            return false;
        }
        final String trimmed = mac.trim();
        return !trimmed.isEmpty() && !"null".equalsIgnoreCase(trimmed) && !"00:00:00:00:00:00".equals(trimmed);
    }

    @Nullable
    private String resolveDeviceMacAddress(@NonNull final GBDevice device) {
        if (isUsableMacAddress(device.getAddress())) {
            return device.getAddress();
        }
        if (isUsableMacAddress(device.getVolatileAddress())) {
            return device.getVolatileAddress();
        }
        return null;
    }

    @Nullable
    private GBDevice getPrimaryDashboardDevice() {
        final List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        GBDevice miband9ActiveConnected = null;
        GBDevice firstConnectedUsable = null;
        GBDevice firstConnected = null;
        GBDevice firstUsable = null;

        for (GBDevice dev : devices) {
            if (dev.getDeviceCoordinator() == null || !dev.getDeviceCoordinator().supportsActivityTracking()) {
                continue;
            }
            final boolean hasUsableMac = isUsableMacAddress(resolveDeviceMacAddress(dev));
            if (dev.isConnected() && hasUsableMac && dev.getType() == DeviceType.MIBAND9ACTIVE && miband9ActiveConnected == null) {
                miband9ActiveConnected = dev;
            }
            if (dev.isConnected() && hasUsableMac && firstConnectedUsable == null) {
                firstConnectedUsable = dev;
            }
            if (dev.isConnected() && firstConnected == null) {
                firstConnected = dev;
            }
            if (hasUsableMac && firstUsable == null) {
                firstUsable = dev;
            }
        }

        if (miband9ActiveConnected != null) {
            return miband9ActiveConnected;
        }
        if (firstConnectedUsable != null) {
            return firstConnectedUsable;
        }
        if (firstConnected != null) {
            return firstConnected;
        }
        return firstUsable;
    }

    @SuppressLint("SetTextI18n")
    private void getDevice() {
        hydrateUploadIdentityFromLocalProfile();
        final GBDevice primaryDevice = getPrimaryDashboardDevice();
        if (primaryDevice != null) {
            textDevice.setText(": " + primaryDevice.getName());
            textOperator.setText(": -");

            if (isOfflineDeviceModeEnabled()) {
                applyLocalEmployeeProfile(primaryDevice);
                draw();
                return;
            }

            final String macAddress = resolveDeviceMacAddress(primaryDevice);
            if (!isUsableMacAddress(macAddress)) {
                toast(requireActivity(), "Your device mac address unavailable", Toast.LENGTH_SHORT, GB.ERROR);
                draw();
                return;
            }

            // Local-first: once device/auth profile was fetched successfully, reuse local cache.
            if (applyCachedDeviceRegistration(macAddress, primaryDevice)) {
                draw();
                return;
            }

            final long nowMs = System.currentTimeMillis();
            if (macAddress.equalsIgnoreCase(lastDeviceLookupMac)) {
                final long retryAfter = lastDeviceLookupSuccess ? DEVICE_LOOKUP_CACHE_MS : DEVICE_LOOKUP_FAIL_RETRY_MS;
                if (nowMs - lastDeviceLookupAt < retryAfter) {
                    draw();
                    return;
                }
            }

            String url = ApiRouteManager.getPreferredApiUrl(requireContext(), "/device/" + macAddress);

            new Thread(new Runnable() {
                @Override
                public void run() {
                    Http http = new Http(requireActivity(), url);
                    http.setMethod("get");
                    http.setToken(true);
                    http.send();

                    Activity activity = getActivity();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.runOnUiThread(new Runnable() {
                            @SuppressLint("SetTextI18n")
                            @Override
                            public void run() {
                                Integer code = http.getStatusCode();
                                if (code == 200) {
                                    try {
                                        JSONObject response = new JSONObject(http.getResponse());
                                        deviceId = response.getInt("id");
                                        cacheDeviceRegistration(macAddress, response);
                                        if (response.has("employee") && !response.getString("employee").equals("null")) {
                                            localStorage.setEmployee(response.getString("employee"));
                                            JSONObject jsonEmployee = new JSONObject(response.getString("employee"));
                                            if (!isDeviceOwnedByLoggedUser(jsonEmployee)) {
                                                applyLocalEmployeeProfile(primaryDevice);
                                                draw();
                                                showOwnershipMismatchDialog();
                                                return;
                                            }
                                            textOperator.setText(": " + jsonEmployee.getString("fullname"));
                                            textNama.setText(jsonEmployee.getString("fullname"));
                                            textNik.setText(jsonEmployee.getString("code"));
                                            textDepartemen.setText(jsonEmployee.getString("department_name"));
                                            textMess.setText(jsonEmployee.getString("mess_name"));
                                            employeeId = jsonEmployee.getInt("id");
                                            companyId = jsonEmployee.getInt("company_id");
                                            departmentId = jsonEmployee.getInt("department_id");
                                            employeePhoto = jsonEmployee.getString("photo");
                                            primaryDevice.setAlias(jsonEmployee.getString("fullname"));

                                            showImage();
                                        }
                                        if (response.has("shift") && !response.getString("shift").equals("null")) {
                                            localStorage.setShift(response.getString("shift"));
                                            JSONObject jsonShift = new JSONObject(response.getString("shift"));
                                            shiftId = jsonShift.getInt("id");
                                        }
                                        lastDeviceLookupMac = macAddress;
                                        lastDeviceLookupAt = System.currentTimeMillis();
                                        lastDeviceLookupSuccess = true;
                                        draw();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                } else if (code == 404) {
                                    // Some server deployments do not expose /device/{mac}; keep dashboard usable.
                                    LOG.warn("Device route not found for mac={}, skip profile lookup", macAddress);
                                    lastDeviceLookupMac = macAddress;
                                    lastDeviceLookupAt = System.currentTimeMillis();
                                    lastDeviceLookupSuccess = false;
                                    applyCachedDeviceRegistration(macAddress, primaryDevice);
                                    applyLocalEmployeeProfile(primaryDevice);
                                    draw();
                                } else if (code == 422 || code == 401) {
                                    try {
                                        JSONObject response = new JSONObject(http.getResponse());
                                        String msg = response.getString("message");
                                        toast(requireActivity(), msg, Toast.LENGTH_SHORT, GB.ERROR);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                    lastDeviceLookupMac = macAddress;
                                    lastDeviceLookupAt = System.currentTimeMillis();
                                    lastDeviceLookupSuccess = false;
                                    applyCachedDeviceRegistration(macAddress, primaryDevice);
                                    applyLocalEmployeeProfile(primaryDevice);
                                    draw();
                                } else {
                                    LOG.warn("Failed get device registration/auth-key. status={}, keep dashboard active", code);
                                    lastDeviceLookupMac = macAddress;
                                    lastDeviceLookupAt = System.currentTimeMillis();
                                    lastDeviceLookupSuccess = false;
                                    applyCachedDeviceRegistration(macAddress, primaryDevice);
                                    applyLocalEmployeeProfile(primaryDevice);
                                    draw();
                                }
                            }
                        });
                    }
                }
            }).start();
        } else {
            // Avoid false alarm while device is still connecting/initializing.
            applyLocalEmployeeProfile(null);
            draw();
        }
    }

    private void getBanner(View view) {
        final ArrayList<SlideModel> imageList = new ArrayList<>();
        final ImageSlider bannerSlider = view.findViewById(R.id.bannerSlider);
        final RelativeLayout bannerLayout = view.findViewById(R.id.bannerLayout);
        if (isOfflineDeviceModeEnabled()) {
            bannerLayout.setVisibility(View.GONE);
            return;
        }

        String url = ApiRouteManager.getPreferredApiUrl(requireContext(), "/banner");

        new Thread(new Runnable() {
            @Override
            public void run() {
                Http http = new Http(requireActivity(), url);
                http.setMethod("get");
                http.setToken(true);
                http.send();

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void run() {
                            Integer code = http.getStatusCode();
                            if (code == 200) {
                                try {
                                    JSONArray response = new JSONArray(http.getResponse());
                                    if (response.length() > 0) {
                                        for (int i = 0; i < response.length(); i++) {
                                            imageList.add(new SlideModel(response.get(i).toString(), ScaleTypes.FIT));
                                        }
                                        bannerLayout.setVisibility(View.VISIBLE);
                                        bannerSlider.setImageList(imageList);
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } else if (code == 422 || code == 401 || code == 404) {
                                try {
                                    JSONObject response = new JSONObject(http.getResponse());
                                    String msg = response.getString("message");
                                    LOG.warn("Banner API error: {}", msg);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } else {
                                LOG.warn("Error get banner. status={}", code);
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void startConnectionStatusMonitoring() {
        connectionHandler.removeCallbacks(connectionStatusChecker);
        connectionHandler.post(connectionStatusChecker);
    }

    private void stopConnectionStatusMonitoring() {
        connectionHandler.removeCallbacks(connectionStatusChecker);
    }

    private void checkConnectionAndApiStatus() {
        if (!connectionCheckInProgress.compareAndSet(false, true)) {
            return;
        }
        new Thread(() -> {
            try {
                final Activity activity = getActivity();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }

                if (isOfflineDeviceModeEnabled()) {
                    activity.runOnUiThread(() -> {
                        if (!isAdded()) {
                            return;
                        }
                        updateConnectionUiOfflineMode();
                        Activity host = getActivity();
                        if (host instanceof HomeActivity) {
                            ((HomeActivity) host).setFtwDigitalMenuVisible(false);
                        }
                        dismissPoorConnectionDialog();
                    });
                    return;
                }

                final boolean networkOk = isNetworkAvailable();
                final ApiProbe apiProbe = networkOk ? probeApiStatus(activity) : new ApiProbe(false, false);
                final boolean apiOk = apiProbe.reachable;
                final boolean apiSlow = apiProbe.slow;
                final boolean healthy = networkOk && apiOk && !apiSlow;
                if (networkOk && apiOk) {
                    flushPendingUploadQueueAsync(true);
                }
                final long nowMillis = System.currentTimeMillis();
                final boolean shouldShowPopup;
                final boolean showFtwMenu;

                if (!networkOk || !apiOk) {
                    if (poorSinceMillis == 0L) {
                        poorSinceMillis = nowMillis;
                    }
                    shouldShowPopup = !poorPopupShown && (nowMillis - poorSinceMillis >= POOR_CONNECTION_POPUP_DELAY_MS);
                    if (shouldShowPopup) {
                        poorPopupShown = true;
                    }
                    slowSinceMillis = 0L;
                    showFtwMenu = true;
                } else if (apiSlow) {
                    poorSinceMillis = 0L;
                    poorPopupShown = false;
                    shouldShowPopup = false;
                    if (slowSinceMillis == 0L) {
                        slowSinceMillis = nowMillis;
                    }
                    showFtwMenu = (nowMillis - slowSinceMillis) >= SLOW_FTW_UNLOCK_DELAY_MS;
                } else {
                    poorSinceMillis = 0L;
                    slowSinceMillis = 0L;
                    poorPopupShown = false;
                    shouldShowPopup = false;
                    showFtwMenu = false;
                }

                activity.runOnUiThread(() -> {
                    if (!isAdded()) {
                        return;
                    }

                    updateConnectionUi(networkOk, apiOk, apiSlow, true, showFtwMenu);

                    Activity host = getActivity();
                    if (host instanceof HomeActivity) {
                        ((HomeActivity) host).setFtwDigitalMenuVisible(showFtwMenu);
                    }

                    if (healthy || apiSlow) {
                        dismissPoorConnectionDialog();
                    } else if (shouldShowPopup) {
                        showPoorConnectionDialog();
                    }
                });
            } finally {
                connectionCheckInProgress.set(false);
            }
        }).start();
    }

    private boolean isNetworkAvailable() {
        final Context context = getContext();
        if (context == null) {
            return false;
        }
        try {
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager == null) {
                return false;
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                android.net.NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
                return networkInfo != null && networkInfo.isConnected();
            }

            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }

            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities == null) {
                return false;
            }

            return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        } catch (SecurityException e) {
            LOG.warn("Network state permission denied", e);
            return false;
        }
    }

    private String getNetworkTransportLabel() {
        final Context context = getContext();
        if (context == null) {
            return "unknown";
        }
        try {
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager == null) {
                return "unknown";
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                android.net.NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
                if (networkInfo == null || !networkInfo.isConnected()) {
                    return "offline";
                }
                int type = networkInfo.getType();
                if (type == ConnectivityManager.TYPE_WIFI) {
                    return "wifi";
                }
                if (type == ConnectivityManager.TYPE_MOBILE) {
                    return "cellular";
                }
                if (type == ConnectivityManager.TYPE_ETHERNET) {
                    return "ethernet";
                }
                return "other";
            }

            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return "offline";
            }

            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities == null) {
                return "unknown";
            }

            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                return "wifi";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                return "cellular";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                return "ethernet";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) {
                return "bluetooth";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                return "vpn";
            }
            return "other";
        } catch (SecurityException e) {
            LOG.warn("Network transport permission denied", e);
            return "unknown";
        }
    }

    private void sendNetworkProbeAsync(String apiEndpoint,
                                       String macAddress,
                                       int statusCode,
                                       long latencyMs,
                                       String resolvedUrl,
                                       String note) {
        if (isOfflineDeviceModeEnabled()) {
            return;
        }

        final Context context = getContext();
        if (context == null) {
            return;
        }

        final String token = localStorage == null ? "" : localStorage.getToken();
        if (TextUtils.isEmpty(token)) {
            return;
        }

        final boolean networkAvailable = isNetworkAvailable();
        final String networkTransport = getNetworkTransportLabel();
        final boolean apiReachable = statusCode > 0;
        final boolean apiSlow = latencyMs >= API_SLOW_THRESHOLD_MS;
        final String apiBase = extractApiBaseFromUrl(resolvedUrl);
        final String probeUrl = ApiRouteManager.getPreferredApiUrl(context, "/network-probe");
        final String appVersion = localStorage.getVersion();
        final int employeeIdValue = employeeId;
        final int deviceIdValue = deviceId;
        final String macValue = macAddress;
        final String endpointValue = apiEndpoint;
        final String noteValue = note;
        final long latencyValue = latencyMs;

        new Thread(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("measured_at", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
                if (employeeIdValue > 0) {
                    payload.put("employee_id", employeeIdValue);
                }
                if (deviceIdValue > 0) {
                    payload.put("device_id", deviceIdValue);
                }
                payload.put("mac_address", macValue);
                payload.put("app_version", appVersion);
                payload.put("network_transport", networkTransport);
                payload.put("is_network_available", networkAvailable);
                payload.put("is_api_reachable", apiReachable);
                payload.put("is_api_slow", apiSlow);
                payload.put("latency_ms", (int) Math.min(Integer.MAX_VALUE, Math.max(0L, latencyValue)));
                payload.put("api_base", apiBase);
                payload.put("api_endpoint", endpointValue);
                payload.put("trace_id", "mobile-" + System.currentTimeMillis());
                payload.put("note", noteValue);
                String payloadString = payload.toString();

                Http probeHttp = new Http(context, probeUrl);
                probeHttp.setMethod("post");
                probeHttp.setToken(true);
                probeHttp.setData(payloadString);
                probeHttp.enableResilientRetries();
                probeHttp.send();

                int statusCodeProbe = probeHttp.getStatusCode();
                if (statusCodeProbe < 200 || statusCodeProbe >= 300) {
                    boolean queuedForRetry = shouldQueueUploadRetry(statusCodeProbe)
                            && enqueueUploadForRetry(
                            "/network-probe",
                            payloadString,
                            getSignalUploadKey(macValue, endpointValue, employeeIdValue),
                            macValue,
                            "auto_retry_network_probe");
                    LOG.warn("Failed send network probe. endpoint={} status={} queued={}", endpointValue, statusCodeProbe, queuedForRetry);
                }
            } catch (Exception e) {
                LOG.warn("Failed send network probe for endpoint={}", endpointValue, e);
            }
        }).start();
    }

    // -------------------------------------------------------------------------
    // Queue-wait polling: keeps UI locked while queued items are being flushed
    // and navigates to TicketActivity (or sendDetail) once the item succeeds.
    // -------------------------------------------------------------------------

    /**
     * Call instead of re-enabling btnSync when an upload was queued for retry.
     * Keeps loading + button locked, shows countdown in tvConnectionAlert, and
     * polls ApiUploadQueueManager.flush() every QUEUE_WAIT_POLL_MS until the
     * specific item (identified by phase + uploadKey) leaves the queue.
     *
     * @param phase              "summary" or "detail"
     * @param device             the GBDevice (needed to call sendDetail after summary)
     * @param uploadKey          uniqueKey passed to ApiUploadQueueManager.enqueue
     * @param summaryFingerprint fingerprint to persist after summary success (null for detail)
     * @param macAddress         device mac used for markDetailUploaded / shouldSendDetail
     */
    private void startQueueWaitPolling(String phase, GBDevice device, String uploadKey,
                                       String summaryFingerprint, String macAddress) {
        queueWaitHandler.removeCallbacksAndMessages(null);
        queueWaitPhase              = phase;
        queueWaitDevice             = device;
        queueWaitUploadKey          = uploadKey;
        queueWaitSummaryFingerprint = summaryFingerprint;
        queueWaitMacAddress         = macAddress;
        queueWaitPollCount          = 0;

        btnSync.setEnabled(false);
        loading.setVisibility(View.VISIBLE);
        if (tvConnectionAlert != null) {
            tvConnectionAlert.setVisibility(View.VISIBLE);
            tvConnectionAlert.setText("Menunggu server... data dalam antrian");
        }
        queueWaitHandler.postDelayed(this::pollQueueProgress, QUEUE_WAIT_POLL_MS);
    }

    private void pollQueueProgress() {
        Context ctx = getContext();
        if (ctx == null || queueWaitPhase == null) return;

        queueWaitPollCount++;
        int elapsed = queueWaitPollCount * QUEUE_WAIT_POLL_MS / 1000;

        if (tvConnectionAlert != null) {
            tvConnectionAlert.setText("Menunggu server... " + elapsed + "s"
                    + " (percobaan ke-" + queueWaitPollCount + "/" + QUEUE_WAIT_MAX_POLLS + ")");
        }

        if (queueWaitPollCount > QUEUE_WAIT_MAX_POLLS) {
            abortQueueWait("Server sibuk. Data tersimpan dan akan dikirim otomatis.");
            return;
        }

        final String phase     = queueWaitPhase;
        final String uploadKey = queueWaitUploadKey;
        Activity activity = getActivity();

        new Thread(() -> {
            boolean wasPending = ApiUploadQueueManager.isPending(ctx, "/" + phase, uploadKey);
            ApiUploadQueueManager.FlushResult result = ApiUploadQueueManager.flush(ctx, 5);
            boolean stillPending = ApiUploadQueueManager.isPending(ctx, "/" + phase, uploadKey);

            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(() -> {
                    if (queueWaitPhase == null) return; // cancelled while flushing
                    // Item disappeared from queue and at least one request succeeded → our item was sent
                    if (wasPending && !stillPending && result.succeeded > 0) {
                        onQueueItemSent(phase);
                    } else if (!wasPending) {
                        // Item was never found (already removed before first poll) → treat as sent
                        onQueueItemSent(phase);
                    } else {
                        // Still pending → try again
                        queueWaitHandler.postDelayed(this::pollQueueProgress, QUEUE_WAIT_POLL_MS);
                    }
                });
            }
        }).start();
    }

    private void onQueueItemSent(String phase) {
        queueWaitPhase = null;
        queueWaitHandler.removeCallbacksAndMessages(null);

        if ("summary".equals(phase)) {
            if (!TextUtils.isEmpty(queueWaitSummaryFingerprint)) {
                localStorage.setLastSummaryFingerprint(queueWaitSummaryFingerprint);
                localStorage.setLastSummaryUploadedAt(System.currentTimeMillis());
            }
            toast(requireActivity(), "Data summary terkirim!", Toast.LENGTH_SHORT, GB.INFO);
            GBDevice device = queueWaitDevice;
            String mac = queueWaitMacAddress;
            if (device != null && shouldSendDetail(mac)) {
                sendDetail(device);
            } else {
                btnSync.setEnabled(true);
                loading.setVisibility(View.GONE);
                startActivity(new Intent(getActivity(), TicketActivity.class));
            }
        } else if ("detail".equals(phase)) {
            String mac = queueWaitMacAddress;
            if (!TextUtils.isEmpty(mac)) markDetailUploaded(mac);
            toast(requireActivity(), "Data detail terkirim!", Toast.LENGTH_SHORT, GB.INFO);
            btnSync.setEnabled(true);
            loading.setVisibility(View.GONE);
            startActivity(new Intent(getActivity(), TicketActivity.class));
        }
    }

    private void abortQueueWait(String message) {
        queueWaitHandler.removeCallbacksAndMessages(null);
        queueWaitPhase = null;
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(() -> {
                btnSync.setEnabled(true);
                loading.setVisibility(View.GONE);
                if (!TextUtils.isEmpty(message)) {
                    toast(requireActivity(), message, Toast.LENGTH_LONG, GB.WARN);
                }
            });
        }
    }

    // -------------------------------------------------------------------------

    private boolean shouldQueueUploadRetry(int statusCode) {
        return statusCode == 0
                || statusCode == 401
                || statusCode == 404
                || statusCode == 408
                || statusCode == 429
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504
                || statusCode >= 520;
    }

    private boolean enqueueUploadForRetry(String endpoint,
                                          String payload,
                                          String uniqueKey,
                                          String macAddress,
                                          String note) {
        Context context = getContext();
        if (context == null) {
            return false;
        }
        boolean isSummary = "/summary".equalsIgnoreCase(endpoint);
        boolean isSignal = "/network-probe".equalsIgnoreCase(endpoint);
        int maxAttempts = isSummary ? 0 : (isSignal ? 12 : 8);
        boolean highPriority = isSummary;
        boolean enqueued = ApiUploadQueueManager.enqueue(
                context,
                endpoint,
                payload,
                uniqueKey,
                macAddress,
                note,
                maxAttempts,
                highPriority
        );
        if (enqueued) {
            int pending = ApiUploadQueueManager.getPendingCount(context);
            LOG.warn("Upload queued endpoint={} key={} pending={}", endpoint, uniqueKey, pending);
        }
        return enqueued;
    }

    private void flushPendingUploadQueueAsync(boolean onlyWhenHealthy) {
        if (isOfflineDeviceModeEnabled()) {
            return;
        }
        Context context = getContext();
        if (context == null) {
            return;
        }
        if (onlyWhenHealthy && !isNetworkAvailable()) {
            return;
        }
        if (!uploadQueueFlushInProgress.compareAndSet(false, true)) {
            return;
        }

        new Thread(() -> {
            try {
                ApiUploadQueueManager.FlushResult result = ApiUploadQueueManager.flush(context, 20);
                if (result.succeeded > 0) {
                    Activity activity = getActivity();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.runOnUiThread(() ->
                                toast(activity,
                                        "Sinkron otomatis berhasil: " + result.succeeded + " data",
                                        Toast.LENGTH_SHORT,
                                        GB.INFO));
                    }
                }
            } catch (Exception e) {
                LOG.warn("Failed flush upload queue", e);
            } finally {
                uploadQueueFlushInProgress.set(false);
            }
        }).start();
    }

    private String extractApiBaseFromUrl(String resolvedUrl) {
        if (TextUtils.isEmpty(resolvedUrl)) {
            return "";
        }
        String lower = resolvedUrl.toLowerCase(Locale.ROOT);
        int idx = lower.indexOf("/api");
        if (idx <= 0) {
            return "";
        }
        return resolvedUrl.substring(0, idx + 4);
    }

    private ApiProbe probeApiStatus(Activity activity) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastApiHealthCheckAt < API_HEALTH_CACHE_MS) {
                return new ApiProbe(lastApiHealth, lastApiSlow);
            }
            final long minProbeInterval = (lastApiHealth && !lastApiSlow)
                    ? API_PROBE_HEALTHY_INTERVAL_MS
                    : API_PROBE_DEGRADED_INTERVAL_MS;
            if (now - lastApiProbeAttemptAt < minProbeInterval) {
                return new ApiProbe(lastApiHealth, lastApiSlow);
            }

            String url = ApiRouteManager.getPreferredApiUrl(activity, "/profile");
            lastApiProbeAttemptAt = now;
            long startedAt = System.currentTimeMillis();

            Http http = new Http(activity, url);
            http.setMethod("head");
            http.setToken(true);
            http.send();
            int code = http.getStatusCode();
            if (code == 405 || code == 501) {
                http = new Http(activity, url);
                http.setMethod("get");
                http.setToken(true);
                http.send();
                code = http.getStatusCode();
            }

            long latency = System.currentTimeMillis() - startedAt;
            lastApiHealth = code == 200;
            lastApiSlow = lastApiHealth && latency >= API_SLOW_THRESHOLD_MS;
            lastApiHealthCheckAt = now;
            return new ApiProbe(lastApiHealth, lastApiSlow);
        } catch (Exception e) {
            LOG.warn("API health check failed", e);
            return new ApiProbe(false, false);
        }
    }

    private void updateConnectionUi(boolean networkOk, boolean apiOk, boolean apiSlow, boolean checked, boolean ftwMenuVisible) {
        if (tvNetworkStatus == null || tvApiStatus == null || tvConnectionAlert == null
                || vNetworkDot == null || vApiDot == null) {
            return;
        }
        if (!checked) {
            tvNetworkStatus.setText("Memeriksa...");
            tvApiStatus.setText("Memeriksa...");
            setStatusDot(vNetworkDot, "#9CA3AF");
            setStatusDot(vApiDot, "#9CA3AF");
            tvConnectionAlert.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E5E7EB")));
            tvConnectionAlert.setTextColor(Color.parseColor("#475569"));
            tvConnectionAlert.setText("");
            return;
        }

        if (!networkOk || !apiOk) {
            tvNetworkStatus.setText(networkOk ? "Buruk" : "Buruk");
            setStatusDot(vNetworkDot, "#DC2626");
            tvApiStatus.setText("Down");
            setStatusDot(vApiDot, "#DC2626");
            tvConnectionAlert.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
            tvConnectionAlert.setTextColor(Color.parseColor("#B91C1C"));
            tvConnectionAlert.setText(withPendingQueue("Jaringan/API terdeteksi buruk. Jika berlangsung lama, silahkan isi FTW Digital."));
            return;
        }

        if (apiSlow) {
            tvNetworkStatus.setText("Lambat");
            setStatusDot(vNetworkDot, "#F59E0B");
            tvApiStatus.setText("Lambat");
            setStatusDot(vApiDot, "#F59E0B");
            tvConnectionAlert.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
            tvConnectionAlert.setTextColor(Color.parseColor("#92400E"));
            if (ftwMenuVisible) {
                tvConnectionAlert.setText(withPendingQueue("Jaringan lambat > 5 menit. FTW Digital sudah dibuka."));
            } else {
                tvConnectionAlert.setText(withPendingQueue("Jaringan lambat terdeteksi. FTW Digital akan dibuka jika lambat selama 5 menit."));
            }
            return;
        }

        tvNetworkStatus.setText("Bagus");
        setStatusDot(vNetworkDot, "#16A34A");
        tvApiStatus.setText("Normal");
        setStatusDot(vApiDot, "#16A34A");

        if (networkOk && apiOk) {
            tvConnectionAlert.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
            tvConnectionAlert.setTextColor(Color.parseColor("#15803D"));
            tvConnectionAlert.setText(withPendingQueue("Koneksi normal. Menu FTW Digital ditutup otomatis."));
        }
    }

    private void updateConnectionUiOfflineMode() {
        if (tvNetworkStatus == null || tvApiStatus == null || tvConnectionAlert == null
                || vNetworkDot == null || vApiDot == null) {
            return;
        }
        tvNetworkStatus.setText("Offline");
        setStatusDot(vNetworkDot, "#2563EB");
        tvApiStatus.setText("Bypass");
        setStatusDot(vApiDot, "#2563EB");
        tvConnectionAlert.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DBEAFE")));
        tvConnectionAlert.setTextColor(Color.parseColor("#1D4ED8"));
        tvConnectionAlert.setText(withPendingQueue("Offline Device Mode aktif: koneksi wearable tidak bergantung API/server."));
    }

    private String withPendingQueue(String baseMessage) {
        Context context = getContext();
        if (context == null) {
            return baseMessage;
        }
        int pending = ApiUploadQueueManager.getPendingCount(context);
        if (pending <= 0) {
            return baseMessage;
        }
        return baseMessage + " Pending upload: " + pending;
    }

    private static class ApiProbe {
        private final boolean reachable;
        private final boolean slow;

        private ApiProbe(boolean reachable, boolean slow) {
            this.reachable = reachable;
            this.slow = slow;
        }
    }

    private void setStatusDot(View dot, String colorHex) {
        dot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(colorHex)));
    }

    private void showPoorConnectionDialog() {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (poorConnectionDialog != null && poorConnectionDialog.isShowing()) {
            return;
        }
        poorConnectionDialog = new MaterialAlertDialogBuilder(activity)
                .setTitle("Peringatan Koneksi")
                .setMessage("Jaringan terdeteksi buruk, apabila berlangsung lama, silahkan isi FTW Digital.")
                .setCancelable(true)
                .setPositiveButton("Buka FTW Digital", (dialog, which) -> {
                    if (activity instanceof HomeActivity) {
                        ((HomeActivity) activity).changeViewPagerPostition(3);
                    }
                })
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void dismissPoorConnectionDialog() {
        if (poorConnectionDialog != null && poorConnectionDialog.isShowing()) {
            poorConnectionDialog.dismiss();
        }
        poorConnectionDialog = null;
    }

    private void dataActivity(GBDevice device, int tsFrom, int tsTo) {
        jsonActivity = new JSONArray();
        jsonSleep = new JSONArray();
        jsonStress = new JSONArray();
        jsonRespiratoryRate = new JSONArray();
        jsonPai = new JSONArray();
        jsonSpo2 = new JSONArray();
        jsonTemperature = new JSONArray();
        jsonCycling = new JSONArray();
        jsonWeight = new JSONArray();
        jsonHeartRateMax = new JSONArray();
        jsonHeartRateResting = new JSONArray();
        jsonHeartRateManual = new JSONArray();
        jsonHrvSummary = new JSONArray();
        jsonHrvValue = new JSONArray();
        jsonBodyEnergy = new JSONArray();

        try (DBHandler db = GBApplication.acquireDB()) {
            final DeviceCoordinator coordinator = device.getDeviceCoordinator();

            // Returns the sample provider for the device being supported.
            final SampleProvider<? extends ActivitySample> getProvider = coordinator.getSampleProvider(device, db.getDaoSession());
            // final List<? extends ActivitySample> getActivity = getProvider.getActivitySamples(tsFrom, tsTo);
            final List<? extends ActivitySample> getActivity = getProvider.getAllActivitySamples(tsFrom, tsTo);

            for (ActivitySample row : getActivity) {
                ActivityKind kind = row.getProvider() != null ? row.getKind() : ActivityKind.NOT_MEASURED;
                int rawKind = row.getProvider() != null ? row.getRawKind() : ActivityKind.NOT_MEASURED.getCode();
                float intensity = row.getProvider() != null ? row.getIntensity() : ActivitySample.NOT_MEASURED;
                int rawIntensity = row.getProvider() != null ? row.getRawIntensity() : ActivitySample.NOT_MEASURED;

                String[] provider1 = row.getProvider().toString().split("\\.");
                String[] provider2 = provider1[provider1.length - 1].toString().split("@");

                JSONObject obj = new JSONObject();
                obj.put("timestamp", row.getTimestamp());
                obj.put("kind", kind);
                obj.put("rawKind", rawKind);
                obj.put("intensity", intensity);
                obj.put("rawIntensity", rawIntensity);
                obj.put("steps", row.getSteps());
                obj.put("distanceCm", row.getDistanceCm());
                obj.put("activeCalories", row.getActiveCalories());
                obj.put("heartRate", row.getHeartRate());
                obj.put("provider", provider2[0]);
                jsonActivity.put(obj);
            }

            if (coordinator.supportsSleepMeasurement()) {
                final SleepAnalysis sleepAnalysis = new SleepAnalysis();
                final List<SleepAnalysis.SleepSession> getSleepSession = sleepAnalysis.calculateSleepSessions(getActivity);

                for (SleepAnalysis.SleepSession row : getSleepSession) {
                    JSONObject obj = new JSONObject();
                    obj.put("sleepStart", row.getSleepStart().getTime() / 1000);
                    obj.put("sleepEnd", row.getSleepEnd().getTime() / 1000);
                    obj.put("lightSleepDuration", row.getLightSleepDuration());
                    obj.put("deepSleepDuration", row.getDeepSleepDuration());
                    obj.put("remSleepDuration", row.getRemSleepDuration());
                    obj.put("totalSleepDuration", (row.getLightSleepDuration() + row.getDeepSleepDuration() + row.getRemSleepDuration()));
                    obj.put("awakeSleepDuration", row.getAwakeSleepDuration());
                    jsonSleep.put(obj);
                }
            }
            if (coordinator.supportsSleepRespiratoryRate()) {
                // Returns the sample provider for sleep respiratory rate data, for the device being supported.
                final TimeSampleProvider<? extends RespiratoryRateSample> getRespiratoryRateProvider = coordinator.getRespiratoryRateSampleProvider(device, db.getDaoSession());
                final List<? extends RespiratoryRateSample> getRespiratoryRate = getRespiratoryRateProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (RespiratoryRateSample row : getRespiratoryRate) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("respiratoryRate", row.getRespiratoryRate());
                    jsonRespiratoryRate.put(obj);
                }
            }
            if (coordinator.supportsStressMeasurement()) {
                // Returns the sample provider for stress data, for the device being supported.
                final TimeSampleProvider<? extends StressSample> getStressProvider = coordinator.getStressSampleProvider(device, db.getDaoSession());
                final List<? extends StressSample> getStress = getStressProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (StressSample row : getStress) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("type", row.getType());
                    obj.put("stress", row.getStress());
                    jsonStress.put(obj);
                }
            }
            if (coordinator.supportsPai()) {
                // Returns the sample provider for PAI data, for the device being supported.
                final TimeSampleProvider<? extends PaiSample> getPaiProvider = coordinator.getPaiSampleProvider(device, db.getDaoSession());
                final List<? extends PaiSample> getPai = getPaiProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (PaiSample row : getPai) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("paiLow", row.getPaiLow());
                    obj.put("paiModerate", row.getPaiModerate());
                    obj.put("paiHigh", row.getPaiHigh());
                    obj.put("timeLow", row.getTimeLow());
                    obj.put("timeModerate", row.getTimeModerate());
                    obj.put("timeHigh", row.getTimeHigh());
                    obj.put("paiToday", row.getPaiToday());
                    obj.put("paiTotal", row.getPaiTotal());
                    jsonPai.put(obj);
                }
            }
            if (coordinator.supportsSpo2(device)) {
                // Returns the sample provider for SpO2 data, for the device being supported.
                final TimeSampleProvider<? extends Spo2Sample> getSpo2Provider = coordinator.getSpo2SampleProvider(device, db.getDaoSession());
                final List<? extends Spo2Sample> getSpo2 = getSpo2Provider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (Spo2Sample row : getSpo2) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("type", row.getType());
                    obj.put("spo2", row.getSpo2());
                    jsonSpo2.put(obj);
                }
            }
            if (coordinator.supportsStepCounter()) {
                //
            }
            if (coordinator.supportsSpeedzones()) {
                //
            }
            if (coordinator.supportsRealtimeData()) {
                //
            }
            if (coordinator.supportsTemperatureMeasurement()) {
                // Returns the sample provider for temperature data, for the device being supported.
                final TimeSampleProvider<? extends TemperatureSample> getTemperatureProvider = coordinator.getTemperatureSampleProvider(device, db.getDaoSession());
                final List<? extends TemperatureSample> getTemperature = getTemperatureProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (TemperatureSample row : getTemperature) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("temperature", row.getTemperature());
                    obj.put("temperatureType", row.getTemperatureType());
                    jsonTemperature.put(obj);
                }
            }
            if (coordinator.supportsCyclingData()) {
                // Returns the sample provider for Cycling data, for the device being supported.
                final TimeSampleProvider<CyclingSample> getCyclingProvider = coordinator.getCyclingSampleProvider(device, db.getDaoSession());
                final List<CyclingSample> getCycling = getCyclingProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (CyclingSample row : getCycling) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("revolutionCount", row.getRevolutionCount());
                    obj.put("distance", row.getDistance());
                    obj.put("speed", row.getSpeed());
                    jsonCycling.put(obj);
                }
            }
            if (coordinator.supportsWeightMeasurement()) {
                // Returns the sample provider for weight data, for the device being supported.
                final TimeSampleProvider<? extends WeightSample> getWeightProvider = coordinator.getWeightSampleProvider(device, db.getDaoSession());
                List<? extends WeightSample> getWeight = getWeightProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (WeightSample row : getWeight) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("weightKg", row.getWeightKg());
                    jsonWeight.put(obj);
                }
            }
            if (coordinator.supportsHeartRateStats()) {
                // Returns the sample provider for max HR data, for the device being supported.
                final TimeSampleProvider<? extends HeartRateSample> getHeartRateMaxProvider = coordinator.getHeartRateMaxSampleProvider(device, db.getDaoSession());
                final List<? extends HeartRateSample> getHeartRateMax = getHeartRateMaxProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (HeartRateSample row : getHeartRateMax) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("hr", row.getHeartRate());
                    jsonHeartRateMax.put(obj);
                }

                // Returns the sample provider for resting HR data, for the device being supported.
                final TimeSampleProvider<? extends HeartRateSample> getHeartRateRestingProvider = coordinator.getHeartRateRestingSampleProvider(device, db.getDaoSession());
                final List<? extends HeartRateSample> getHeartRateResting = getHeartRateRestingProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (HeartRateSample row : getHeartRateResting) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("hr", row.getHeartRate());
                    jsonHeartRateResting.put(obj);
                }

                // Returns the sample provider for manual HR data, for the device being supported.
                final TimeSampleProvider<? extends HeartRateSample> getHeartRateManualProvider = coordinator.getHeartRateManualSampleProvider(device, db.getDaoSession());
                final List<? extends HeartRateSample> getHeartRateManual = getHeartRateManualProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (HeartRateSample row : getHeartRateManual) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("hr", row.getHeartRate());
                    jsonHeartRateManual.put(obj);
                }
            }
            if (coordinator.supportsHrvMeasurement()) {
                // Returns the sample provider for HRV summary, for the device being supported.
                final TimeSampleProvider<? extends HrvSummarySample> getHrvSummaryProvider = coordinator.getHrvSummarySampleProvider(device, db.getDaoSession());
                final List<? extends HrvSummarySample> getHrvSummary = getHrvSummaryProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (HrvSummarySample row : getHrvSummary) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("weeklyAverage", row.getWeeklyAverage());
                    obj.put("lastNightAverage", row.getLastNightAverage());
                    obj.put("lastNight5MinHigh", row.getLastNight5MinHigh());
                    obj.put("baselineLowUpper", row.getBaselineLowUpper());
                    obj.put("baselineBalancedLower", row.getBaselineBalancedLower());
                    obj.put("baselineBalancedUpper", row.getBaselineBalancedUpper());
                    obj.put("status", row.getStatus());
                    jsonHrvSummary.put(obj);
                }

                // Returns the sample provider for HRV values, for the device being supported.
                final TimeSampleProvider<? extends HrvValueSample> getHrvValueProvider = coordinator.getHrvValueSampleProvider(device, db.getDaoSession());
                final List<? extends HrvValueSample> getHrvValue = getHrvValueProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (HrvValueSample row : getHrvValue) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("value", row.getValue());
                    jsonHrvValue.put(obj);
                }
            }
            if (coordinator.supportsBodyEnergy()) {
                // Returns the sample provider for body energy data, for the device being supported.
                final TimeSampleProvider<? extends BodyEnergySample> getBodyEnergyProvider = coordinator.getBodyEnergySampleProvider(device, db.getDaoSession());
                final List<? extends BodyEnergySample> getBodyEnergy = getBodyEnergyProvider.getAllSamples(tsFrom * 1000L, tsTo * 1000L);

                for (BodyEnergySample row : getBodyEnergy) {
                    JSONObject obj = new JSONObject();
                    obj.put("timestamp", row.getTimestamp());
                    obj.put("energy", row.getEnergy());
                    jsonBodyEnergy.put(obj);
                }
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total distance: ", e);
        }
    }

    private JSONArray compactSeries(@Nullable JSONArray source, int maxPoints) {
        if (source == null) {
            return new JSONArray();
        }
        if (maxPoints <= 0 || source.length() <= maxPoints) {
            return source;
        }
        JSONArray trimmed = new JSONArray();
        int length = source.length();
        int step = (int) Math.ceil((double) length / (double) maxPoints);
        for (int i = 0; i < length; i += step) {
            trimmed.put(source.opt(i));
        }
        if (trimmed.length() == 0 && length > 0) {
            trimmed.put(source.opt(length - 1));
        }
        return trimmed;
    }

    private String getSummaryFingerprint(@NonNull String macAddress) {
        return macAddress
                + "|" + myData1.sleepFrom
                + "|" + myData1.sleepTo
                + "|" + myData1.sleepTotalMinutes
                + "|" + myData1.stepsTotal
                + "|" + myData1.heartRate
                + "|" + myData1.bloodOxygen
                + "|" + myData1.stress;
    }

    private String getSummaryUploadKey(@NonNull String macAddress) {
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date(myData1.timeTo * 1000L));
        return macAddress + "|" + employeeId + "|" + day + "|summary";
    }

    private boolean isP5MCompletedToday() {
        return hasP5MForDayOffset(0);
    }

    private boolean isP5MCompletedYesterday() {
        return hasP5MForDayOffset(1);
    }

    private boolean hasP5MForDayOffset(int dayOffset) {
        if (localStorage == null || textNik == null) {
            return false;
        }
        String nik = String.valueOf(textNik.getText()).trim();
        if (TextUtils.isEmpty(nik)) {
            return false;
        }

        Calendar targetDay = GregorianCalendar.getInstance();
        targetDay.set(Calendar.HOUR_OF_DAY, 0);
        targetDay.set(Calendar.MINUTE, 0);
        targetDay.set(Calendar.SECOND, 0);
        targetDay.set(Calendar.MILLISECOND, 0);
        targetDay.add(Calendar.DAY_OF_YEAR, -Math.max(0, dayOffset));

        if (hasP5MMarkerForDay(nik, targetDay)) {
            return true;
        }
        return hasP5MHistoryForDay(nik, targetDay);
    }

    private boolean hasP5MMarkerForDay(@NonNull String nik, @NonNull Calendar targetDay) {
        String marker = localStorage.getP5M();
        if (TextUtils.isEmpty(marker)) {
            return false;
        }
        String dayLabel = new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(targetDay.getTime());
        String expected = nik + "_" + dayLabel;
        return expected.equalsIgnoreCase(marker.trim());
    }

    private boolean hasP5MHistoryForDay(@NonNull String nik, @NonNull Calendar targetDay) {
        JSONArray history;
        try {
            history = new JSONArray(localStorage.getP5MHistory());
        } catch (Exception e) {
            history = new JSONArray();
        }

        Calendar dayStart = (Calendar) targetDay.clone();
        long startMs = dayStart.getTimeInMillis();
        long endMs = startMs + (24L * 60L * 60L * 1000L);

        for (int i = history.length() - 1; i >= 0; i--) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }

            String employeeCode = item.optString("employee_code", "").trim();
            if (!TextUtils.isEmpty(employeeCode) && !nik.equalsIgnoreCase(employeeCode)) {
                continue;
            }

            long submittedAt = item.optLong("submitted_at", 0L);
            if (submittedAt >= startMs && submittedAt < endMs) {
                return true;
            }
        }
        return false;
    }

    private String getRecentP5MLabel() {
        if (localStorage == null || textNik == null) {
            return "";
        }

        String nik = String.valueOf(textNik.getText()).trim();
        JSONArray history;
        try {
            history = new JSONArray(localStorage.getP5MHistory());
        } catch (Exception e) {
            history = new JSONArray();
        }

        long nowMs = System.currentTimeMillis();
        for (int i = history.length() - 1; i >= 0; i--) {
            JSONObject item = history.optJSONObject(i);
            if (item == null) {
                continue;
            }

            String employeeCode = item.optString("employee_code", "").trim();
            if (!TextUtils.isEmpty(nik) && !TextUtils.isEmpty(employeeCode)
                    && !nik.equalsIgnoreCase(employeeCode)) {
                continue;
            }

            long submittedAt = item.optLong("submitted_at", 0L);
            if (submittedAt > 0L && (nowMs - submittedAt) > P5M_RECENT_WINDOW_MS) {
                continue;
            }

            String label = item.optString("submitted_at_label", "").trim();
            if (!TextUtils.isEmpty(label)) {
                return label;
            }
            if (submittedAt > 0L) {
                return new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
                        .format(new Date(submittedAt));
            }
        }

        String marker = localStorage.getP5M();
        if (!TextUtils.isEmpty(marker)) {
            int separatorIndex = marker.indexOf('_');
            if (separatorIndex > 0 && separatorIndex < marker.length() - 1) {
                return marker.substring(separatorIndex + 1).trim();
            }
            return marker.trim();
        }
        return "";
    }

    private String getSignalUploadKey(@NonNull String macAddress,
                                      @NonNull String endpoint,
                                      int employeeIdValue) {
        long bucket = System.currentTimeMillis() / 60000L;
        String endpointKey = endpoint.replace("/", "");
        return macAddress + "|" + employeeIdValue + "|" + endpointKey + "|" + bucket + "|signal";
    }

    private String getDetailUploadKey(@NonNull String macAddress) {
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date(myData1.timeTo * 1000L));
        return macAddress + "|" + employeeId + "|" + day + "|detail";
    }

    private boolean shouldSendDetail(@NonNull String macAddress) {
        return !Objects.equals(localStorage.getLastDetailUploadKey(), getDetailUploadKey(macAddress));
    }

    private void markDetailUploaded(@NonNull String macAddress) {
        localStorage.setLastDetailUploadKey(getDetailUploadKey(macAddress));
    }

    private void sendDetail(GBDevice device) {
        hydrateUploadIdentityFromLocalProfile();
        btnSync.setEnabled(false);
        loading.setVisibility(View.VISIBLE);

        dataActivity(device, myData2.timeFrom, myData2.timeTo);
        final String macAddress = resolveDeviceMacAddress(device);
        if (!isUsableMacAddress(macAddress)) {
            toast(requireActivity(), "Your device mac address unavailable", Toast.LENGTH_SHORT, GB.ERROR);
            btnSync.setEnabled(true);
            loading.setVisibility(View.GONE);
            return;
        }
        final String detailUploadKey = getDetailUploadKey(macAddress);

        JSONObject params = new JSONObject();
        try {
            String networkTransport = getNetworkTransportLabel();
            boolean networkAvailable = isNetworkAvailable();
            params.put("device_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(myData2.timeTo * 1000L)));
            params.put("mac_address", macAddress);
            params.put("upload_key", detailUploadKey);
            params.put("app_version", localStorage.getVersion());
            params.put("user_activity", compactSeries(jsonActivity, MAX_ACTIVITY_POINTS_UPLOAD).toString());
            params.put("user_sleep", compactSeries(jsonSleep, MAX_SLEEP_POINTS_UPLOAD).toString());
            params.put("user_stress", compactSeries(jsonStress, MAX_STRESS_POINTS_UPLOAD).toString());
            params.put("user_respiratory_rate", compactSeries(jsonRespiratoryRate, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_pai", compactSeries(jsonPai, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_spo2", compactSeries(jsonSpo2, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_temperature", compactSeries(jsonTemperature, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_cycling", compactSeries(jsonCycling, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_weight", compactSeries(jsonWeight, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_heart_rate_max", compactSeries(jsonHeartRateMax, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_heart_rate_resting", compactSeries(jsonHeartRateResting, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_heart_rate_manual", compactSeries(jsonHeartRateManual, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_hrv_summary", compactSeries(jsonHrvSummary, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_hrv_value", compactSeries(jsonHrvValue, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("user_body_energy", compactSeries(jsonBodyEnergy, MAX_BIOMETRIC_POINTS_UPLOAD).toString());
            params.put("employee_id", employeeId);
            params.put("network_transport", networkTransport);
            params.put("is_network_available", networkAvailable);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String data = params.toString();
        String url = ApiRouteManager.getPreferredApiUrl(requireContext(), "/detail");

        new Thread(() -> {
            long startedAt = System.currentTimeMillis();
            Http http = new Http(requireActivity(), url);
            http.setMethod("post");
            http.setToken(true);
            http.setData(data);
            http.enableResilientRetries();
            http.send();
            long latencyMs = System.currentTimeMillis() - startedAt;
            int code = http.getStatusCode();
                boolean queuedForRetry = false;
                if (code < 200 || code >= 300) {
                    queuedForRetry = shouldQueueUploadRetry(code)
                        && enqueueUploadForRetry("/detail", data, detailUploadKey, macAddress, "auto_retry_detail");
                }
            sendNetworkProbeAsync("/detail", macAddress, code, latencyMs, http.getResolvedUrl(),
                    code == 200 ? "detail_upload_ok" : (queuedForRetry ? "detail_queued_retry" : "detail_upload_fail"));
            final boolean queuedForRetryFinal = queuedForRetry;

            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(() -> {
                        Integer codeUi = http.getStatusCode();
                        if (codeUi == 200) {
                            try {
                                JSONObject response = new JSONObject(http.getResponse());
                                toast(requireActivity(), "Success send activity details", Toast.LENGTH_SHORT, GB.INFO);
                                markDetailUploaded(macAddress);

                                startActivity(new Intent(getActivity(), TicketActivity.class));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                    } else if (codeUi == 422 || codeUi == 401 || codeUi == 404) {
                        if (queuedForRetryFinal) {
                            // 401/404 queued for retry → keep UI locked, poll queue
                            startQueueWaitPolling("detail", device, detailUploadKey, null, macAddress);
                            return; // don't re-enable button/hide loading
                        }
                        try {
                            JSONObject response = new JSONObject(http.getResponse());
                            String msg = response.getString("message");
                            toast(requireActivity(), msg, Toast.LENGTH_SHORT, GB.ERROR);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        if (queuedForRetryFinal) {
                            // Server/network error, data queued → keep UI locked, poll queue
                            startQueueWaitPolling("detail", device, detailUploadKey, null, macAddress);
                            return; // don't re-enable button/hide loading
                        }
                        toast(requireActivity(), "Error send activity details", Toast.LENGTH_SHORT, GB.ERROR);
                    }

                    btnSync.setEnabled(true);
                    loading.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    private void sendSummary(View view) {
        Animation anim = new AlphaAnimation(1, 0.5f);
        anim.setDuration(50);
        anim.setRepeatMode(Animation.REVERSE);
        btnSync.startAnimation(anim);
        hydrateUploadIdentityFromLocalProfile();
        if (isOfflineDeviceModeEnabled()) {
            toast(requireActivity(), "Offline Device Mode aktif: upload server dinonaktifkan.", Toast.LENGTH_SHORT, GB.WARN);
            return;
        }

        long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
        boolean dayIsToday = !(myData1.timeTo < currentTime);

        final GBDevice primaryDevice = getPrimaryDashboardDevice();
        if (primaryDevice != null) {
            if (!primaryDevice.isConnected()) {
                toast(requireActivity(), "Device not connected!", Toast.LENGTH_SHORT, GB.ERROR);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        assert getActivity() != null;
                        ((HomeActivity) getActivity()).changeViewPagerPostition(2);
                    }
                }, 1000);
                return;
            }
            if (!dayIsToday) {
                toast(requireActivity(), "Tanggal kirim harus hari ini!", Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
            if (myData1.sleepTotalMinutes == 0) {
                toast(requireActivity(), "Jam tidur belum tersedia!", Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
            if (isFit1 < 0 || isFit2 < 0 || isFit3 < 0) {
                toast(requireActivity(), "Fit to work harus diisi!", Toast.LENGTH_SHORT, GB.ERROR);
                return;
            }
            if (employeeId <= 0 || companyId <= 0 || departmentId <= 0) {
                toast(requireActivity(), "Profil operator belum lengkap (company/department). Silakan login ulang.", Toast.LENGTH_LONG, GB.ERROR);
                return;
            }
            if (!isP5MCompletedToday()) {
                if (isP5MCompletedYesterday()) {
                    String yesterdayLabel = new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault())
                            .format(new Date(System.currentTimeMillis() - (24L * 60L * 60L * 1000L)));
                    toast(requireActivity(),
                            "P5M hari ini belum diisi. Menggunakan P5M kemarin (" + yesterdayLabel + ") untuk lanjut upload.",
                            Toast.LENGTH_LONG,
                            GB.WARN);
                } else {
                    String recentP5MLabel = getRecentP5MLabel();
                    String message = "P5M wajib diisi sebelum upload jam tidur.";
                    if (!TextUtils.isEmpty(recentP5MLabel)) {
                        message = message + " Data P5M terakhir: " + recentP5MLabel + ".";
                    }
                    toast(requireActivity(),
                            message,
                            Toast.LENGTH_LONG,
                            GB.ERROR);
                    return;
                }
            }

            btnSync.setEnabled(false);
            loading.setVisibility(View.VISIBLE);

            dataActivity(primaryDevice, myData1.timeFrom, myData1.timeTo);

            final String macAddress = resolveDeviceMacAddress(primaryDevice);
            if (!isUsableMacAddress(macAddress)) {
                toast(requireActivity(), "Your device mac address unavailable", Toast.LENGTH_SHORT, GB.ERROR);
                btnSync.setEnabled(true);
                loading.setVisibility(View.GONE);
                return;
            }
            final String summaryFingerprint = getSummaryFingerprint(macAddress);
            final String summaryUploadKey = getSummaryUploadKey(macAddress);
            final long nowMs = System.currentTimeMillis();
            final String lastSummaryFingerprint = localStorage.getLastSummaryFingerprint();
            final long lastSummaryUploadedAt = localStorage.getLastSummaryUploadedAt();
            if (summaryFingerprint.equals(lastSummaryFingerprint)
                    && (nowMs - lastSummaryUploadedAt) < SUMMARY_DUPLICATE_BLOCK_MS) {
                toast(requireActivity(), "Data sama sudah terkirim, tunggu data wearable berubah.", Toast.LENGTH_SHORT, GB.WARN);
                btnSync.setEnabled(true);
                loading.setVisibility(View.GONE);
                return;
            }

            JSONObject params = new JSONObject();
            try {
                String networkTransport = getNetworkTransportLabel();
                boolean networkAvailable = isNetworkAvailable();
                params.put("active", myData1.activeMinutesTotal);
                params.put("active_text", textActive.getText());
                params.put("steps", myData1.stepsTotal);
                params.put("steps_text", textSteps.getText());
                params.put("heart_rate", myData1.heartRate);
                params.put("heart_rate_text", textHeartRate.getText());
                params.put("distance", myData1.distanceTotalMeters);
                params.put("distance_text", textDistance.getText());
                params.put("calories", myData1.calories);
                params.put("calories_text", textCalories.getText());
                params.put("spo2", myData1.bloodOxygen);
                params.put("spo2_text", textBloodOxygen.getText());
                params.put("stress", myData1.stress);
                params.put("stress_text", textStress.getText());
                params.put("sleep", myData1.sleepTotalMinutes);
                params.put("sleep_text", textSleep.getText());
                params.put("sleep_start", myData1.sleepFrom);
                params.put("sleep_end", myData1.sleepTo);
                params.put("sleep_type", myData1.sleepType);
                params.put("light_sleep", myData1.lightSleepTotalMinutes);
                params.put("deep_sleep", myData1.deepSleepTotalMinutes);
                params.put("rem_sleep", myData1.remSleepTotalMinutes);
                params.put("awake", myData1.awakeSleepTotalMinutes);
                params.put("wakeup", "0");
                params.put("status", "0");
                params.put("device_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
                params.put("mac_address", macAddress);
                params.put("upload_key", summaryUploadKey);
                params.put("app_version", localStorage.getVersion());
                params.put("device_id", deviceId);
                params.put("employee_id", employeeId);
                params.put("company_id", companyId);
                params.put("department_id", departmentId);
                params.put("shift_id", shiftId);
                params.put("is_fit1", isFit1);
                params.put("is_fit2", isFit2);
                params.put("is_fit3", isFit3);
                params.put("network_transport", networkTransport);
                params.put("is_network_available", networkAvailable);
            } catch (JSONException e) {
                e.printStackTrace();
            }

            String data = params.toString();
            String url = ApiRouteManager.getPreferredApiUrl(requireContext(), "/summary");

            new Thread(() -> {
                long startedAt = System.currentTimeMillis();
                Http http = new Http(requireActivity(), url);
                http.setMethod("post");
                http.setToken(true);
                http.setData(data);
                http.enableResilientRetries();
                http.send();
                long latencyMs = System.currentTimeMillis() - startedAt;
                int code = http.getStatusCode();
                boolean queuedForRetry = false;
                if (code < 200 || code >= 300) {
                    queuedForRetry = shouldQueueUploadRetry(code)
                            && enqueueUploadForRetry("/summary", data, summaryUploadKey, macAddress, "auto_retry_summary");
                }
                sendNetworkProbeAsync("/summary", macAddress, code, latencyMs, http.getResolvedUrl(),
                        code == 200 ? "summary_upload_ok" : (queuedForRetry ? "summary_queued_retry" : "summary_upload_fail"));
                final boolean queuedForRetryFinal = queuedForRetry;

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(() -> {
                        Integer codeUi = http.getStatusCode();
                        if (codeUi == 200) {
                            try {
                                JSONObject response = new JSONObject(http.getResponse());
                                toast(requireActivity(), "Success send activity summary", Toast.LENGTH_SHORT, GB.INFO);
                                localStorage.setLastSummaryFingerprint(summaryFingerprint);
                                localStorage.setLastSummaryUploadedAt(System.currentTimeMillis());

                                if (shouldSendDetail(macAddress)) {
                                    sendDetail(primaryDevice);
                                } else {
                                    startActivity(new Intent(getActivity(), TicketActivity.class));
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } else if (codeUi == 422 || codeUi == 401 || codeUi == 404) {
                            if (queuedForRetryFinal) {
                                // 401/404 queued for retry → keep UI locked, poll queue
                                startQueueWaitPolling("summary", primaryDevice, summaryUploadKey,
                                        summaryFingerprint, macAddress);
                                return; // don't re-enable button/hide loading
                            }
                            try {
                                JSONObject response = new JSONObject(http.getResponse());
                                String msg = response.getString("message");
                                toast(requireActivity(), msg, Toast.LENGTH_SHORT, GB.ERROR);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } else {
                            if (queuedForRetryFinal) {
                                // Server/network error, data queued → keep UI locked, poll queue
                                startQueueWaitPolling("summary", primaryDevice, summaryUploadKey,
                                        summaryFingerprint, macAddress);
                                return; // don't re-enable button/hide loading
                            }
                            toast(requireActivity(), "Error send activity summary", Toast.LENGTH_SHORT, GB.ERROR);
                        }

                        btnSync.setEnabled(true);
                        loading.setVisibility(View.GONE);
                    });
                }
            }).start();
        } else {
            toast(requireActivity(), "Belum ada perangkat terhubung", Toast.LENGTH_SHORT, GB.ERROR);
        }
    }

    private void reloadData(View view) {
        Animation anim = new AlphaAnimation(1, 0.5f);
        anim.setDuration(50);
        anim.setRepeatMode(Animation.REVERSE);
        btnReload.startAnimation(anim);

        final GBDevice primaryDevice = getPrimaryDashboardDevice();
        if (primaryDevice != null) {
            if (!primaryDevice.isConnected()) {
                GBApplication.deviceService(primaryDevice).connect();
            }
            Calendar today = GregorianCalendar.getInstance();
            now = (Calendar) today.clone();
            refresh();
        } else {
            toast(requireActivity(), "Belum ada perangkat terhubung", Toast.LENGTH_SHORT, GB.ERROR);
        }
    }

    private void showImage() {
        if (employeePhoto == null || employeePhoto.equals("null")) return;
        try {
            String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            if (targetFile.exists()) {
                Bitmap photo = BitmapFactory.decodeFile(targetFile.getPath());
                imageProfile.setImageBitmap(photo);
                imageProfile_.setImageBitmap(photo);
            } else {
                if (isOfflineDeviceModeEnabled()) {
                    return;
                }
                downloadImage();
            }
        } catch (IOException e) {
            LOG.error("show image error: ", e);
        }
    }

    private void downloadImage() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Context context = getContext();
                    if (context == null) {
                        return;
                    }

                    Bitmap photo = null;
                    List<String> imageUrls = ApiRouteManager.buildImageUrls(context, employeePhoto);
                    for (String imageUrlValue : imageUrls) {
                        try {
                            URL imageUrl = new URL(imageUrlValue);
                            photo = BitmapFactory.decodeStream(imageUrl.openConnection().getInputStream());
                            if (photo != null) {
                                ApiRouteManager.markBaseHealthy(context, imageUrlValue.replace("/image/", "/api/"));
                                break;
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    if (photo == null) {
                        return;
                    }

                    String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
                    File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
                    FileOutputStream fOut = new FileOutputStream(targetFile);

                    photo.compress(Bitmap.CompressFormat.PNG, 85, fOut);

                    fOut.flush();
                    fOut.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void run() {
                            try {
                                String fileName = FileUtils.makeValidFileName(employeePhoto.replace("avatar/", ""));
                                File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
                                Bitmap photo = BitmapFactory.decodeFile(targetFile.getPath());
                                imageProfile.setImageBitmap(photo);
                                imageProfile_.setImageBitmap(photo);
                            } catch (IOException e) {
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void take_share_screenshot(Context context, boolean share) {
        final TextView textNama_ = getView().findViewById(R.id.textNama_);
        final TextView textNik_ = getView().findViewById(R.id.textNik_);
        final TextView textDepartemen_ = getView().findViewById(R.id.textDepartemen_);
        final TextView textMess_ = getView().findViewById(R.id.textMess_);

        textNama_.setText(textNama.getText());
        textNik_.setText(textNik.getText());
        textDepartemen_.setText(textDepartemen.getText());
        textMess_.setText(textMess.getText());

        final LinearLayout layout = getView().findViewById(R.id.my_dashboard);
        int width = layout.getWidth();
        int height = layout.getHeight() - 370;
        Bitmap screenShot = getScreenShot(layout, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-" + "Dashboard-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");

        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            if (share) {
                shareScreenshot(targetFile, context);
            }
            // GB.toast(getActivity(), "Screenshot saved", Toast.LENGTH_LONG, GB.INFO);
        } catch (IOException e) {
            LOG.error("Error getting screenshot", e);
        }
    }

    private void shareScreenshot(File targetFile, Context context) {
        Uri contentUri = FileProvider.getUriForFile(context,
                context.getApplicationContext().getPackageName() + ".screenshot_provider", targetFile);
        getActivity().grantUriPermission(
                context.getApplicationContext().getPackageName(),
                contentUri,
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION
        );
        Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
        sharingIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        sharingIntent.setType("image/*");
        String shareBody = "Jam Tidur - " + textDate.getText() + " - " + textNik.getText() + " - " + textNama.getText();
        sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, getString(R.string.step_streaks_achievements_sharing_title));
        sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
        sharingIntent.putExtra(Intent.EXTRA_STREAM, contentUri);

        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.activity_error_no_app_for_png, Toast.LENGTH_LONG).show();
        }
    }

    private static Bitmap getScreenShot(View view, int width, int height, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }

    /**
     * This class serves as a data collection object for all data points used by the various
     * dashboard widgets. Since retrieving this data can be costly, this class makes sure it will
     * only be done once. It will be passed to every widget, making sure they have the necessary
     * data available.
     */
    private static class MyData implements Serializable {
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
        private long sleepRestBonus;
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
            sleepRestBonus = 0;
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

        private boolean shouldUseDevice(final GBDevice dev) {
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

            // No explicit preference and no list selection: use currently connected tracking device.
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
            // Dashboard should always show the last completed night sleep window.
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

            final Calendar dayBase = GregorianCalendar.getInstance();
            dayBase.setTimeInMillis(timeTo * 1000L);
            dayBase.set(Calendar.HOUR_OF_DAY, 0);
            dayBase.set(Calendar.MINUTE, 0);
            dayBase.set(Calendar.SECOND, 0);
            dayBase.set(Calendar.MILLISECOND, 0);
            final int dayStartSec = (int) (dayBase.getTimeInMillis() / 1000L);
            final int dayEndSec = dayStartSec + (24 * 3600);
            final int prevDayStartSec = dayStartSec - (24 * 3600);

            final long[] xiaomiToday = getXiaomiExactSleepSummary(device, db, dayStartSec, dayEndSec);
            final long[] xiaomiYesterday = getXiaomiExactSleepSummary(device, db, prevDayStartSec, dayStartSec);
            if (xiaomiToday != null) {
                // Use calendar-day aggregation for Xiaomi to avoid split/reset after midnight.
                totalS[0] = xiaomiToday[0];
                totalS[1] = xiaomiToday[1];
                totalS[2] = xiaomiToday[2];
                totalS[3] = xiaomiToday[3];

                totalT[0] = xiaomiToday[0];
                totalT[1] = xiaomiToday[1];
                totalT[2] = xiaomiToday[2];

                if (xiaomiYesterday != null) {
                    totalY[0] = xiaomiYesterday[0];
                    totalY[1] = xiaomiYesterday[1];
                    totalY[2] = xiaomiYesterday[2];
                }

                // No "rest stitching" for Xiaomi summary mode.
                totalR[0] = 0;
                totalR[1] = 0;
                totalR[2] = 0;
            }

            if (Objects.equals(sleepType, "day")) {
                totalT[0] = totalS[0];
                totalT[1] = totalS[1];
                totalT[2] = totalS[2];
            }

            long todayTotal = (totalT[0] + totalT[1] + totalT[2]);
            final long sessionTotal = (totalS[0] + totalS[1] + totalS[2]);
            if (todayTotal <= 0 && sessionTotal > 0) {
                // Keep dashboard "Tidur Hari Ini" consistent with available sleep session data.
                todayTotal = sessionTotal;
            }

            return new long[]{totalS[0], totalS[1], totalS[2], totalS[3], todayTotal, (totalY[0] + totalY[1] + totalY[2]), (totalR[0] + totalR[1] + totalR[2])};
        }

        private long[] getSleepTotalsForRange(
                final SampleProvider<? extends ActivitySample> provider,
                final ActivityAnalysis analysis,
                final int fromSec,
                final int toSec
        ) {
            if (provider == null || analysis == null || toSec <= fromSec) {
                return new long[]{0L, 0L, 0L, 0L};
            }
            ActivityAmounts amounts = analysis.calculateActivityAmounts(provider.getAllActivitySamples(fromSec, toSec));
            return getTotalsSleepForActivityAmounts(amounts);
        }

        private long getSleepTotalMinutesForRange(
                final SampleProvider<? extends ActivitySample> provider,
                final ActivityAnalysis analysis,
                final int fromSec,
                final int toSec
        ) {
            final long[] totals = getSleepTotalsForRange(provider, analysis, fromSec, toSec);
            return Math.max(0L, totals[0] + totals[1] + totals[2]);
        }

        private long getRestSleepMinutesForPreviousDay(
                final SampleProvider<? extends ActivitySample> provider,
                final ActivityAnalysis analysis,
                final int dayStartSec
        ) {
            final int previousDayStart = dayStartSec - (24 * 3600);
            final long restDay = getSleepTotalMinutesForRange(
                    provider,
                    analysis,
                    previousDayStart + (10 * 3600),
                    previousDayStart + (14 * 3600)
            );
            final long restNight = getSleepTotalMinutesForRange(
                    provider,
                    analysis,
                    previousDayStart + (22 * 3600),
                    dayStartSec + (2 * 3600)
            );
            return Math.max(0L, restDay + restNight);
        }

        private long[] getXiaomiExactSleepSummary(final GBDevice device, final DBHandler db, final int sleepFromSec, final int sleepToSec) {
            if (!(device.getDeviceCoordinator() instanceof XiaomiCoordinator)) {
                return null;
            }

            try {
                final XiaomiSleepTimeSampleProvider provider = new XiaomiSleepTimeSampleProvider(device, db.getDaoSession());
                final long rangeFrom = (sleepFromSec - (12L * 3600L)) * 1000L;
                final long rangeTo = (sleepToSec + (12L * 3600L)) * 1000L;
                final List<XiaomiSleepTimeSample> candidates = provider.getAllSamples(rangeFrom, rangeTo);
                if (candidates == null || candidates.isEmpty()) {
                    return null;
                }

                final long sleepFromMs = sleepFromSec * 1000L;
                final long sleepToMs = sleepToSec * 1000L;
                long sumLight = 0L;
                long sumDeep = 0L;
                long sumRem = 0L;
                long sumAwake = 0L;
                boolean hasAnySample = false;

                for (final XiaomiSleepTimeSample sample : candidates) {
                    if (sample == null || sample.getWakeupTime() == null) {
                        continue;
                    }

                    final long start = sample.getTimestamp();
                    final long end = sample.getWakeupTime();
                    if (end <= start) {
                        continue;
                    }

                    final boolean wakeupInRange = end >= sleepFromMs && end < sleepToMs;
                    final boolean overlapsRange = Math.max(start, sleepFromMs) < Math.min(end, sleepToMs);
                    if (!wakeupInRange && !overlapsRange) {
                        continue;
                    }
                    hasAnySample = true;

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
                        // Scale stage fields to exact totalDuration to keep consistency with watch summary.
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
                }

                if (!hasAnySample) {
                    return null;
                }

                return new long[]{Math.max(0L, sumLight), Math.max(0L, sumDeep), Math.max(0L, sumRem), Math.max(0L, sumAwake)};
            } catch (Exception e) {
                LOG.warn("Failed to use Xiaomi exact sleep summary, fallback to generic aggregation", e);
            }

            return null;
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
            sleepRestBonus = 0;
            try (DBHandler dbHandler = GBApplication.acquireDB()) {
                for (GBDevice dev : devices) {
                    if (shouldUseDevice(dev)) {
                        final Calendar dayBase = GregorianCalendar.getInstance();
                        dayBase.setTimeInMillis(timeTo * 1000L);
                        dayBase.set(Calendar.HOUR_OF_DAY, 0);
                        dayBase.set(Calendar.MINUTE, 0);
                        dayBase.set(Calendar.SECOND, 0);
                        dayBase.set(Calendar.MILLISECOND, 0);
                        final int dayStartSec = (int) (dayBase.getTimeInMillis() / 1000L);
                        final int dayEndSec = dayStartSec + (24 * 3600);
                        final int prevDayStartSec = dayStartSec - (24 * 3600);

                        final long[] exactToday = getXiaomiExactSleepSummary(dev, dbHandler, dayStartSec, dayEndSec);
                        final SampleProvider<? extends ActivitySample> provider = getProvider(dbHandler, dev);
                        final ActivityAnalysis analysis = new ActivityAnalysis();
                        if (exactToday != null) {
                            final long exactTodayTotal = exactToday[0] + exactToday[1] + exactToday[2];
                            sleepTotalMinutes += exactTodayTotal;
                            lightSleepTotalMinutes += exactToday[0];
                            deepSleepTotalMinutes += exactToday[1];
                            remSleepTotalMinutes += exactToday[2];
                            awakeSleepTotalMinutes += exactToday[3];
                            sleepToday += exactTodayTotal;

                            final long[] exactYesterday = getXiaomiExactSleepSummary(dev, dbHandler, prevDayStartSec, dayStartSec);
                            if (exactYesterday != null) {
                                sleepYesterday += (exactYesterday[0] + exactYesterday[1] + exactYesterday[2]);
                            }
                            sleepRest += getRestSleepMinutesForPreviousDay(provider, analysis, dayStartSec);
                            continue;
                        }

                        long[] sleep = getSleep(dev, dbHandler);
                        sleepTotalMinutes += (sleep[0] + sleep[1] + sleep[2]);
                        lightSleepTotalMinutes += sleep[0];
                        deepSleepTotalMinutes += sleep[1];
                        remSleepTotalMinutes += sleep[2];
                        awakeSleepTotalMinutes += sleep[3];
                        final long todayRange = getSleepTotalMinutesForRange(provider, analysis, dayStartSec, dayEndSec);
                        final long yesterdayRange = getSleepTotalMinutesForRange(provider, analysis, prevDayStartSec, dayStartSec);
                        sleepToday += todayRange > 0 ? todayRange : sleep[4];
                        sleepYesterday += yesterdayRange > 0 ? yesterdayRange : sleep[5];
                        sleepRest += getRestSleepMinutesForPreviousDay(provider, analysis, dayStartSec);
                    }
                }
            } catch (Exception e) {
                LOG.warn("Could not calculate total amount of sleep: ", e);
            }
            sleepRestBonus = Math.min(60L, Math.max(0L, sleepRest));
            return sleepTotalMinutes;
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
}
