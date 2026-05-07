package id.icapps.savera.activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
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
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import cyanogenmod.alarmclock.ClockContract;
import cyanogenmod.providers.DataUsageContract;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.activities.MyDashboard;
import id.icapps.savera.activities.charts.ActivityAnalysis;
import id.icapps.savera.activities.charts.SleepAnalysis;
import id.icapps.savera.activities.charts.StepAnalysis;
import id.icapps.savera.activities.dashboard.AbstractDashboardWidget;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySession;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.FormatUtils;
import id.icapps.savera.util.ImageUtils;
import id.icapps.savera.util.PendingUploadQueue;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;
import p010j$.util.Map;
import p010j$.util.Objects;
import p010j$.util.concurrent.ConcurrentHashMap;
import p010j$.util.function.Function$CC;

/* loaded from: classes5.dex */
public class MyDashboard extends Fragment {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final String ACTION_CONFIG_CHANGE = "id.icapps.savera.activities.dashboardfragment.action.config_change";
    public static final String ACTION_PROFILE_CONTEXT_UPDATED = "id.icapps.savera.activities.dashboardfragment.action.profile_context_updated";
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int MAX_NETWORK_ATTEMPTS = 3;
    private static final int MAX_PENDING_UPLOADS_PER_FLUSH_LOCAL = 4;
    private static final int MAX_PENDING_UPLOADS_PER_FLUSH_PUBLIC = 2;
    private static final long PENDING_UPLOAD_FLUSH_JITTER_MS = 300;
    private static final long PENDING_UPLOAD_GAP_MS_LOCAL = 350;
    private static final long PENDING_UPLOAD_GAP_MS_PUBLIC = 1200;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final long RETRY_BACKOFF_BASE_MS = 750;
    private static final int SERVER_STATUS_DISCONNECTED = 3;
    private static final int SERVER_STATUS_LOCAL = 1;
    private static final int SERVER_STATUS_PUBLIC = 2;
    private TextView arrowLeft;
    private TextView arrowRight;
    private Button btnFit1Tdk;
    private Button btnFit1Ya;
    private Button btnFit2Tdk;
    private Button btnFit2Ya;
    private Button btnFit3Tdk;
    private Button btnFit3Ya;
    private ImageButton btnNotification;
    private ImageButton btnP5m;
    private ImageButton btnReload;
    private ImageButton btnSync;
    private ImageButton btnZona;
    private int companyId;
    private int departmentId;
    private int deviceId;
    private int employeeId;
    private String employeePhoto;
    private ImageView imageProfile;
    private ImageView imageProfile_;
    private int isFit1;
    private int isFit2;
    private int isFit3;
    private ProgressBar loading;
    private CircularProgressIndicator loadingSleep;
    private LocalStorage localStorage;
    private boolean mode_24h;
    private MyData myData1;
    private MyData myData2;
    private NestedScrollView scrollView;
    private View serverStatusIndicator;
    private int shiftId;
    private TextView textActive;
    private TextView textBloodOxygen;
    private TextView textBloodPressure;
    private TextView textCalories;
    private TextView textDate;
    private TextView textDepartemen;
    private TextView textDevice;
    private TextView textDistance;
    private TextView textHeartRate;
    private TextView textInfo;
    private TextView textMess;
    private TextView textMoving;
    private TextView textNama;
    private TextView textNik;
    private TextView textNotificationBadge;
    private TextView textOperator;
    private TextView textPAI;
    private TextView textRest;
    private TextView textSleep;
    private TextView textSleepType;
    private TextView textStanding;
    private TextView textSteps;
    private TextView textStress;
    private TextView textTime;
    private TextView textToday;
    private TextView textVOMax;
    private TextView textWeight;
    private TextView textYesterday;
    private RelativeLayout uploadProgressOverlay;
    private TextView uploadProgressText;
    private TextView uploadProgressTitle;
    private TextView uploadQueueStatus;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MyDashboard.class);
    private static Calendar now = GregorianCalendar.getInstance();
    private final Map<String, AbstractDashboardWidget> widgetMap = new HashMap();
    private boolean isConfigChanged = false;
    private final AtomicBoolean pendingUploadFlushRunning = new AtomicBoolean(false);
    private JSONArray jsonActivity = new JSONArray();
    private JSONArray jsonSleep = new JSONArray();
    private JSONArray jsonStress = new JSONArray();
    private JSONArray jsonSpo2 = new JSONArray();
    private JSONArray jsonHeartRateMax = new JSONArray();
    private JSONArray jsonHeartRateResting = new JSONArray();
    private JSONArray jsonHeartRateManual = new JSONArray();
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.MyDashboard.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                return;
            }
            switch (action.hashCode()) {
                case -1255344875:
                    if (action.equals(MyDashboard.ACTION_PROFILE_CONTEXT_UPDATED)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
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
                    if (MyDashboard.this.myData1.showAllDevices || MyDashboard.this.myData1.showDeviceList.contains(dev.getAddress())) {
                        MyDashboard.this.refresh();
                        return;
                    }
                    return;
                case 1:
                    MyDashboard.this.isConfigChanged = true;
                    return;
                case 2:
                    MyDashboard.this.syncEmployeeContextFromLocalStorage();
                    MyDashboard.this.showImage();
                    return;
                default:
                    return;
            }
        }
    };

    public MyDashboard() {
        this.myData1 = new MyData();
        this.myData2 = new MyData();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(C1661R.layout.my_dashboard, container, false);
        Prefs prefs = GBApplication.getPrefs();
        this.mode_24h = prefs.getBoolean("dashboard_widget_today_24h", true);
        this.textNama = (TextView) view.findViewById(C1661R.id.textNama);
        this.textNik = (TextView) view.findViewById(C1661R.id.textNik);
        this.textDepartemen = (TextView) view.findViewById(C1661R.id.textDepartemen);
        this.textMess = (TextView) view.findViewById(C1661R.id.textMess);
        this.textInfo = (TextView) view.findViewById(C1661R.id.textInfo);
        this.textSteps = (TextView) view.findViewById(C1661R.id.textSteps);
        this.textDistance = (TextView) view.findViewById(C1661R.id.textDistance);
        this.textActive = (TextView) view.findViewById(C1661R.id.textActive);
        this.textSleep = (TextView) view.findViewById(C1661R.id.textSleep);
        this.textSleepType = (TextView) view.findViewById(C1661R.id.textSleepType);
        this.textHeartRate = (TextView) view.findViewById(C1661R.id.textHeartRate);
        this.textCalories = (TextView) view.findViewById(C1661R.id.textCalories);
        this.textMoving = (TextView) view.findViewById(C1661R.id.textMoving);
        this.textStanding = (TextView) view.findViewById(C1661R.id.textStanding);
        this.textBloodOxygen = (TextView) view.findViewById(C1661R.id.textBloodOxygen);
        this.textBloodPressure = (TextView) view.findViewById(C1661R.id.textBloodPressure);
        this.textStress = (TextView) view.findViewById(C1661R.id.textStress);
        this.textPAI = (TextView) view.findViewById(C1661R.id.textPAI);
        this.textWeight = (TextView) view.findViewById(C1661R.id.textWeight);
        this.textVOMax = (TextView) view.findViewById(C1661R.id.textVOMax);
        this.textDate = (TextView) view.findViewById(C1661R.id.dashboard_date);
        this.textOperator = (TextView) view.findViewById(C1661R.id.textOperator);
        this.textDevice = (TextView) view.findViewById(C1661R.id.textDevice);
        this.textTime = (TextView) view.findViewById(C1661R.id.textTime);
        this.textToday = (TextView) view.findViewById(C1661R.id.textToday);
        this.textYesterday = (TextView) view.findViewById(C1661R.id.textYesterday);
        this.textRest = (TextView) view.findViewById(C1661R.id.textRest);
        this.textNotificationBadge = (TextView) view.findViewById(C1661R.id.textNotificationBadge);
        this.serverStatusIndicator = view.findViewById(C1661R.id.viewServerStatusIndicator);
        this.scrollView = (NestedScrollView) view.findViewById(C1661R.id.my_scroll);
        this.localStorage = new LocalStorage(view.getContext());
        syncEmployeeContextFromLocalStorage();
        if (!this.localStorage.getShift().isEmpty() && !IzinActivity$$ExternalSyntheticBackport0.m445m(this.localStorage.getShift())) {
            try {
                JSONObject jsonShift = new JSONObject(this.localStorage.getShift());
                if (jsonShift.has(PackageConfigHelper.DB_ID) && !jsonShift.getString(PackageConfigHelper.DB_ID).equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.shiftId = jsonShift.getInt(PackageConfigHelper.DB_ID);
                }
            } catch (JSONException e) {
                LOG.warn("Could not restore shift from local storage", (Throwable) e);
            }
        }
        this.imageProfile_ = (ImageView) view.findViewById(C1661R.id.imageProfile_);
        this.imageProfile = (ImageView) view.findViewById(C1661R.id.imageProfile);
        this.imageProfile.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard.2
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyDashboard.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyDashboard.this.getActivity()).changeViewPagerPostition(4);
            }
        });
        showImage();
        if (getActivity() == null) {
            throw new AssertionError();
        }
        now = ((HomeActivity) getActivity()).getDateNow();
        this.arrowLeft = (TextView) view.findViewById(C1661R.id.arrow_left);
        this.arrowLeft.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1126lambda$onCreateView$0$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.arrowRight = (TextView) view.findViewById(C1661R.id.arrow_right);
        this.arrowRight.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1127lambda$onCreateView$1$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.loading = (ProgressBar) view.findViewById(C1661R.id.progressbar);
        this.loading.setProgress(0);
        this.loading.setIndeterminate(true);
        this.loading.setVisibility(8);
        this.loadingSleep = (CircularProgressIndicator) view.findViewById(C1661R.id.loadingSleep);
        this.loadingSleep.setProgress(0);
        this.uploadProgressOverlay = (RelativeLayout) view.findViewById(C1661R.id.uploadProgressOverlay);
        this.uploadProgressTitle = (TextView) view.findViewById(C1661R.id.uploadProgressTitle);
        this.uploadProgressText = (TextView) view.findViewById(C1661R.id.uploadProgressText);
        this.uploadQueueStatus = (TextView) view.findViewById(C1661R.id.uploadQueueStatus);
        this.uploadProgressOverlay = (RelativeLayout) view.findViewById(C1661R.id.uploadProgressOverlay);
        this.uploadProgressTitle = (TextView) view.findViewById(C1661R.id.uploadProgressTitle);
        this.uploadProgressText = (TextView) view.findViewById(C1661R.id.uploadProgressText);
        this.uploadQueueStatus = (TextView) view.findViewById(C1661R.id.uploadQueueStatus);
        this.btnFit1Ya = (Button) view.findViewById(C1661R.id.btnFit1Ya);
        this.btnFit2Ya = (Button) view.findViewById(C1661R.id.btnFit2Ya);
        this.btnFit3Ya = (Button) view.findViewById(C1661R.id.btnFit3Ya);
        this.btnFit1Tdk = (Button) view.findViewById(C1661R.id.btnFit1Tdk);
        this.btnFit2Tdk = (Button) view.findViewById(C1661R.id.btnFit2Tdk);
        this.btnFit3Tdk = (Button) view.findViewById(C1661R.id.btnFit3Tdk);
        this.btnFit1Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit2Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit3Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit1Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit2Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit3Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.isFit1 = -1;
        this.isFit2 = -1;
        this.isFit3 = -1;
        this.btnFit1Ya.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1129lambda$onCreateView$2$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnFit2Ya.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1130lambda$onCreateView$3$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnFit3Ya.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1131lambda$onCreateView$4$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnFit1Tdk.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1132lambda$onCreateView$5$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnFit2Tdk.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1133lambda$onCreateView$6$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnFit3Tdk.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1134lambda$onCreateView$7$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnNotification = (ImageButton) view.findViewById(C1661R.id.btnNotification);
        this.btnNotification.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1135lambda$onCreateView$8$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnP5m = (ImageButton) view.findViewById(C1661R.id.btnP5m);
        this.btnP5m.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1136lambda$onCreateView$9$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnZona = (ImageButton) view.findViewById(C1661R.id.btnZona);
        this.btnZona.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.m1128lambda$onCreateView$10$idicappssaveraactivitiesMyDashboard(view2);
            }
        });
        this.btnSync = (ImageButton) view.findViewById(C1661R.id.btnSync);
        this.btnSync.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyDashboard.this.sendSummary(view2);
            }
        });
        this.btnReload = (ImageButton) view.findViewById(C1661R.id.btnReload);
        this.btnReload.setOnClickListener(new ViewOnClickListenerC17963());
        if (savedInstanceState != null && savedInstanceState.containsKey("dashboard_data") && this.myData1.isEmpty()) {
            this.myData1 = (MyData) savedInstanceState.getSerializable("dashboard_data");
        } else if (this.myData1.isEmpty()) {
            reloadPreferences();
        }
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction("id.icapps.savera.activities.dashboardfragment.action.config_change");
        filterLocal.addAction(ACTION_PROFILE_CONTEXT_UPDATED);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filterLocal);
        getBanner(view);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1126lambda$onCreateView$0$idicappssaveraactivitiesMyDashboard(View v) {
        now.add(5, -1);
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$1$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1127lambda$onCreateView$1$idicappssaveraactivitiesMyDashboard(View v) {
        Calendar today = GregorianCalendar.getInstance();
        if (!DateTimeUtils.isSameDay(today, now)) {
            now.add(5, 1);
            refresh();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$2$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1129lambda$onCreateView$2$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit1 = 1;
        this.localStorage.setFit1(1);
        this.btnFit1Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        this.btnFit1Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$3$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1130lambda$onCreateView$3$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit2 = 1;
        this.localStorage.setFit2(1);
        this.btnFit2Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        this.btnFit2Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$4$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1131lambda$onCreateView$4$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit3 = 1;
        this.localStorage.setFit3(1);
        this.btnFit3Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        this.btnFit3Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$5$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1132lambda$onCreateView$5$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit1 = 0;
        this.localStorage.setFit1(0);
        this.btnFit1Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit1Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$6$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1133lambda$onCreateView$6$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit2 = 0;
        this.localStorage.setFit2(0);
        this.btnFit2Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit2Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$7$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1134lambda$onCreateView$7$idicappssaveraactivitiesMyDashboard(View v) {
        this.isFit3 = 0;
        this.localStorage.setFit3(0);
        this.btnFit3Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_stress_relaxed));
        this.btnFit3Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$8$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1135lambda$onCreateView$8$idicappssaveraactivitiesMyDashboard(View v) {
        startActivity(new Intent(getActivity(), (Class<?>) NotificationActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$9$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1136lambda$onCreateView$9$idicappssaveraactivitiesMyDashboard(View v) {
        if (getActivity() == null) {
            throw new AssertionError();
        }
        ((HomeActivity) getActivity()).changeViewPagerPostition(8);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$10$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1128lambda$onCreateView$10$idicappssaveraactivitiesMyDashboard(View v) {
        if (getActivity() == null) {
            throw new AssertionError();
        }
        ((HomeActivity) getActivity()).changeViewPagerPostition(9);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.activities.MyDashboard$3 */
    /* loaded from: classes5.dex */
    public class ViewOnClickListenerC17963 implements View.OnClickListener {
        ViewOnClickListenerC17963() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Context context = MyDashboard.this.getContext();
            if (context == null || PendingUploadQueue.isEmpty(context)) {
                MyDashboard.this.take_share_screenshot(MyDashboard.this.getActivity(), true);
            } else {
                new AlertDialog.Builder(MyDashboard.this.requireActivity()).setTitle("Retry Upload").setMessage("Ada " + PendingUploadQueue.snapshot(context).length() + " data tertunda. Retry sekarang?").setPositiveButton("Retry", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.MyDashboard$3$$ExternalSyntheticLambda0
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        MyDashboard.ViewOnClickListenerC17963.this.m1146lambda$onClick$0$idicappssaveraactivitiesMyDashboard$3(dialogInterface, i);
                    }
                }).setNegativeButton("Batal", (DialogInterface.OnClickListener) null).show();
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onClick$0$id-icapps-savera-activities-MyDashboard$3, reason: not valid java name */
        public /* synthetic */ void m1146lambda$onClick$0$idicappssaveraactivitiesMyDashboard$3(DialogInterface dialog, int which) {
            MyDashboard.this.flushPendingUploads();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        syncEmployeeContextFromLocalStorage();
        showImage();
        updateServerStatusIndicatorFromActiveRoute();
        flushPendingUploads();
        refreshNotificationBadge();
        if (this.isConfigChanged) {
            this.isConfigChanged = false;
            fullRefresh();
        } else if (this.myData1.isEmpty() || !this.widgetMap.containsKey("today")) {
            refresh();
        }
    }

    private void refreshNotificationBadge() {
        if (!isAdded()) {
            return;
        }
        final String url = getString(C1661R.string.base_url) + "/notifications";
        final Context context = getContext();
        if (context == null) {
            return;
        }
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                MyDashboard.this.m449xee77b601(context, url);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refreshNotificationBadge$12$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m449xee77b601(Context context, String url) {
        final Http http = new Http(context, url);
        http.setMethod("get");
        http.setToken(true);
        http.setBypassCache(true);
        http.send();
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                MyDashboard.this.m448x61d78b00(http);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$refreshNotificationBadge$11$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m448x61d78b00(Http http) {
        int code = http.getStatusCode() == null ? 0 : http.getStatusCode().intValue();
        if (code != 200) {
            showNotificationBadge(0);
            updateServerStatusIndicator(3);
            return;
        }
        try {
            JSONObject response = new JSONObject(http.getResponse());
            JSONObject meta = response.optJSONObject("meta");
            int unreadCount = meta != null ? meta.optInt("unread_count", 0) : 0;
            showNotificationBadge(unreadCount);
            updateServerStatusIndicatorFromActiveRoute();
        } catch (JSONException e) {
            showNotificationBadge(0);
            updateServerStatusIndicatorFromActiveRoute();
        }
    }

    private void updateServerStatusIndicatorFromActiveRoute() {
        ConnectivityManager cm;
        NetworkInfo netInfo;
        if (this.localStorage == null) {
            updateServerStatusIndicator(3);
            return;
        }
        Context context = getContext();
        if (context != null && (cm = (ConnectivityManager) context.getSystemService("connectivity")) != null && ((netInfo = cm.getActiveNetworkInfo()) == null || !netInfo.isConnected())) {
            updateServerStatusIndicator(3);
            return;
        }
        String localBaseUrl = this.localStorage.getApiLocalUrl();
        String publicBaseUrl = this.localStorage.getApiPublicUrl();
        String activeBaseUrl = this.localStorage.getApiActiveBaseUrl();
        if (activeBaseUrl == null || activeBaseUrl.isEmpty()) {
            updateServerStatusIndicator(3);
            return;
        }
        if (!localBaseUrl.isEmpty() && localBaseUrl.equalsIgnoreCase(activeBaseUrl)) {
            updateServerStatusIndicator(1);
        } else if (!publicBaseUrl.isEmpty() && publicBaseUrl.equalsIgnoreCase(activeBaseUrl)) {
            updateServerStatusIndicator(2);
        } else {
            updateServerStatusIndicator(2);
        }
    }

    private void updateServerStatusIndicator(int status) {
        int drawableRes;
        if (this.serverStatusIndicator == null) {
            return;
        }
        if (status == 1) {
            drawableRes = C1661R.drawable.bg_server_status_green;
        } else if (status == 2) {
            drawableRes = C1661R.drawable.bg_server_status_blue;
        } else {
            drawableRes = C1661R.drawable.bg_server_status_red;
        }
        this.serverStatusIndicator.setBackgroundResource(drawableRes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncEmployeeContextFromLocalStorage() {
        String employeeJson = this.localStorage.getEmployee();
        if (employeeJson.isEmpty() || IzinActivity$$ExternalSyntheticBackport0.m445m(employeeJson)) {
            return;
        }
        try {
            JSONObject jsonEmployee = new JSONObject(employeeJson);
            this.textNama.setText(getEmployeeField(jsonEmployee, "fullname", "-"));
            this.textNik.setText(getEmployeeField(jsonEmployee, "code", "-"));
            this.textDepartemen.setText(getEmployeeField(jsonEmployee, "department_name", "-"));
            this.textMess.setText(getEmployeeField(jsonEmployee, "mess_name", "-"));
            String profilePhoto = getEmployeeField(jsonEmployee, "photo", "");
            if (!profilePhoto.isEmpty()) {
                this.employeePhoto = profilePhoto;
            }
        } catch (JSONException e) {
            LOG.warn("Could not parse employee context from local storage", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getEmployeeField(JSONObject employee, String field, String fallback) {
        if (employee == null) {
            return fallback;
        }
        String value = employee.optString(field, fallback);
        if (value == null) {
            return fallback;
        }
        String normalized = value.trim();
        if (normalized.isEmpty() || BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(normalized)) {
            return fallback;
        }
        return normalized;
    }

    private void showNotificationBadge(int unreadCount) {
        if (this.textNotificationBadge == null) {
            return;
        }
        if (unreadCount <= 0) {
            this.textNotificationBadge.setVisibility(8);
        } else {
            this.textNotificationBadge.setVisibility(0);
            this.textNotificationBadge.setText(unreadCount > 99 ? "99+" : String.valueOf(unreadCount));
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
        getDevice();
        if (isDeveloperMode()) {
            populateDeveloperSampleData();
        }
        if (getActivity() == null) {
            throw new AssertionError();
        }
        ((HomeActivity) getActivity()).setDateNow(now);
        if (((HomeActivity) getActivity()).getScrollDown()) {
            ((HomeActivity) getActivity()).setScrollDown(false);
            this.scrollView.postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.4
                @Override // java.lang.Runnable
                public void run() {
                    MyDashboard.this.scrollView.fullScroll(130);
                }
            }, 1000L);
        }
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
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void draw() {
        Calendar today = GregorianCalendar.getInstance();
        today.get(11);
        this.textDate.setText(new SimpleDateFormat("E, dd MMM yyyy", Locale.getDefault()).format(now.getTime()));
        if (DateTimeUtils.isSameDay(today, now)) {
            this.arrowRight.setAlpha(0.5f);
        } else {
            this.arrowRight.setAlpha(1.0f);
        }
        long totalActiveMinutes = this.myData1.getActiveMinutesTotal();
        String valueActive = String.format(Locale.ROOT, "%d:%02d", Integer.valueOf((int) Math.floor(((float) totalActiveMinutes) / 60.0f)), Integer.valueOf((int) (((float) totalActiveMinutes) % 60.0f)));
        this.textActive.setText(valueActive);
        long totalSleepMinutes = this.myData1.getSleepMinutesTotal();
        String valueSleep = String.format(Locale.ROOT, "%d:%02d", Integer.valueOf((int) Math.floor(((float) totalSleepMinutes) / 60.0f)), Integer.valueOf((int) (((float) totalSleepMinutes) % 60.0f)));
        this.textSleep.setText(valueSleep);
        this.textSleepType.setText("Total Sleep\n(" + this.myData1.sleepType + ")");
        this.loadingSleep.setProgress((int) Math.floor(((float) totalSleepMinutes) / 60.0f));
        this.textSteps.setText(String.valueOf(this.myData1.getStepsTotal()));
        this.textDistance.setText(FormatUtils.getFormattedDistanceLabel(this.myData1.getDistanceTotal()));
        this.textHeartRate.setText(String.format("%s bpm", Integer.valueOf(this.myData1.getHeartRate())));
        this.textCalories.setText(String.format("%s kcal", Integer.valueOf(this.myData1.getCalories())));
        this.textMoving.setText("-");
        this.textStanding.setText("-");
        this.textBloodOxygen.setText(String.format("%s%%", Integer.valueOf(this.myData1.getBloodOxygen())));
        this.textBloodPressure.setText("-");
        this.textStress.setText(String.valueOf(this.myData1.getStress()));
        this.textPAI.setText("-");
        this.textWeight.setText("-");
        this.textVOMax.setText("-");
        if (totalSleepMinutes >= 360) {
            this.textInfo.setText("Langsung bekerja");
            this.textInfo.setTextColor(getResources().getColor(C1661R.color.hrv_status_balanced));
        } else if (totalSleepMinutes >= 345) {
            this.textInfo.setText("Dapat bekerja");
            this.textInfo.setTextColor(getResources().getColor(C1661R.color.hrv_status_balanced));
        } else if (totalSleepMinutes >= 300) {
            this.textInfo.setText("Istirahat minimal 1 jam (jam savera)\natau dipulangkan");
            this.textInfo.setTextColor(getResources().getColor(C1661R.color.hrv_status_unbalanced));
        } else if (totalSleepMinutes >= 270) {
            this.textInfo.setText("Istirahat minimal 2 jam (jam savera)\natau dipulangkan");
            this.textInfo.setTextColor(getResources().getColor(C1661R.color.hrv_status_unbalanced));
        } else {
            this.textInfo.setText("Langsung dipulangkan");
            this.textInfo.setTextColor(getResources().getColor(C1661R.color.hrv_status_char_line_color));
        }
        String tsFrom = new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date(this.myData1.sleepFrom * 1000));
        String tsTo = new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date(this.myData1.sleepTo * 1000));
        this.textTime.setText(tsFrom + " - " + tsTo);
        String sleepToday = String.format(Locale.ROOT, "%d jam, %02d menit", Integer.valueOf((int) Math.floor(((float) this.myData1.sleepToday) / 60.0f)), Integer.valueOf((int) (((float) this.myData1.sleepToday) % 60.0f)));
        this.textToday.setText(sleepToday);
        String sleepYesterday = String.format(Locale.ROOT, "%d jam, %02d menit", Integer.valueOf((int) Math.floor(((float) this.myData1.sleepYesterday) / 60.0f)), Integer.valueOf((int) (((float) this.myData1.sleepYesterday) % 60.0f)));
        this.textYesterday.setText(sleepYesterday);
        String sleepRest = String.format(Locale.ROOT, "%d jam, %02d menit", Integer.valueOf((int) Math.floor(((float) this.myData1.sleepRest) / 60.0f)), Integer.valueOf((int) (((float) this.myData1.sleepRest) % 60.0f)));
        this.textRest.setText(sleepRest);
    }

    private void getDevice() {
        String macAddress;
        final List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices.toArray().length > 0) {
            this.textDevice.setText(": " + devices.get(0).getName());
            this.textOperator.setText(": -");
            this.employeeId = 0;
            this.companyId = 0;
            this.departmentId = 0;
            this.shiftId = 0;
            this.deviceId = 0;
            if (devices.get(0).getAddress() == null) {
                macAddress = "";
            } else {
                macAddress = devices.get(0).getAddress().trim().toUpperCase(Locale.ROOT);
            }
            final String url = getString(C1661R.string.base_url) + "/device/" + macAddress;
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.5
                @Override // java.lang.Runnable
                public void run() {
                    final Http http = new Http(MyDashboard.this.requireActivity(), url);
                    http.setMethod("get");
                    http.setToken(true);
                    http.setCacheTtlSeconds(900);
                    http.send();
                    Activity activity = MyDashboard.this.getActivity();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.5.1
                            static final /* synthetic */ boolean $assertionsDisabled = false;

                            @Override // java.lang.Runnable
                            public void run() {
                                Integer code = http.getStatusCode();
                                if (code.intValue() == 200) {
                                    try {
                                        JSONObject response = new JSONObject(http.getResponse());
                                        MyDashboard.this.deviceId = response.getInt(PackageConfigHelper.DB_ID);
                                        if (response.has("employee") && !response.get("employee").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
                                            JSONObject jsonEmployee = new JSONObject(response.get("employee").toString());
                                            String fullName = MyDashboard.this.getEmployeeField(jsonEmployee, "fullname", "-");
                                            String employeeCode = MyDashboard.this.getEmployeeField(jsonEmployee, "code", "-");
                                            String departmentName = MyDashboard.this.getEmployeeField(jsonEmployee, "department_name", "-");
                                            String messName = MyDashboard.this.getEmployeeField(jsonEmployee, "mess_name", "-");
                                            String profilePhoto = MyDashboard.this.getEmployeeField(jsonEmployee, "photo", "");
                                            MyDashboard.this.textOperator.setText(": " + fullName);
                                            MyDashboard.this.textNama.setText(fullName);
                                            MyDashboard.this.textNik.setText(employeeCode);
                                            MyDashboard.this.textDepartemen.setText(departmentName);
                                            MyDashboard.this.textMess.setText(messName);
                                            MyDashboard.this.employeeId = jsonEmployee.getInt(PackageConfigHelper.DB_ID);
                                            MyDashboard.this.companyId = jsonEmployee.getInt("company_id");
                                            MyDashboard.this.departmentId = jsonEmployee.getInt("department_id");
                                            if (!profilePhoto.isEmpty()) {
                                                MyDashboard.this.employeePhoto = profilePhoto;
                                            }
                                            ((GBDevice) devices.get(0)).setAlias(fullName);
                                            MyDashboard.this.localStorage.setEmployee(response.get("employee").toString());
                                            MyDashboard.this.showImage();
                                        }
                                        if (response.has("shift") && !response.get("shift").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
                                            JSONObject jsonShift = response.optJSONObject("shift");
                                            if (jsonShift == null) {
                                                jsonShift = new JSONObject(response.get("shift").toString());
                                            }
                                            MyDashboard.this.shiftId = jsonShift.getInt(PackageConfigHelper.DB_ID);
                                        }
                                        MyDashboard.this.localStorage.markUserContextSynced();
                                        MyDashboard.this.draw();
                                        return;
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                        return;
                                    }
                                }
                                if (code.intValue() == 422 || code.intValue() == 401 || code.intValue() == 404) {
                                    try {
                                        String msg = new JSONObject(http.getResponse()).getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                                        C2505GB.toast(MyDashboard.this.requireActivity(), msg, 0, 3);
                                        return;
                                    } catch (JSONException e2) {
                                        e2.printStackTrace();
                                        return;
                                    }
                                }
                                C2505GB.toast(MyDashboard.this.requireActivity(), "Error get device registration auth key", 0, 3);
                                if (MyDashboard.this.getActivity() == null) {
                                    throw new AssertionError();
                                }
                                ((HomeActivity) MyDashboard.this.getActivity()).changeViewPagerPostition(2);
                            }
                        });
                    }
                }
            }).start();
            return;
        }
        C2505GB.toast(requireActivity(), "Device not found", 0, 3);
    }

    private void getBanner(View view) {
        final ArrayList<SlideModel> imageList = new ArrayList<>();
        final ImageSlider bannerSlider = (ImageSlider) view.findViewById(C1661R.id.bannerSlider);
        final RelativeLayout bannerLayout = (RelativeLayout) view.findViewById(C1661R.id.bannerLayout);
        final String url = getString(C1661R.string.base_url) + "/banner";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.6
            @Override // java.lang.Runnable
            public void run() {
                final Http http = new Http(MyDashboard.this.requireActivity(), url);
                http.setMethod("get");
                http.setToken(true);
                http.setCacheTtlSeconds(3600);
                http.send();
                Activity activity = MyDashboard.this.getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Integer code = http.getStatusCode();
                            if (code.intValue() == 200) {
                                try {
                                    JSONArray response = new JSONArray(http.getResponse());
                                    if (response.length() > 0) {
                                        for (int i = 0; i < response.length(); i++) {
                                            imageList.add(new SlideModel(response.get(i).toString(), ScaleTypes.FIT));
                                        }
                                        bannerLayout.setVisibility(0);
                                        bannerSlider.setImageList(imageList);
                                        return;
                                    }
                                    return;
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    return;
                                }
                            }
                            if (code.intValue() == 404) {
                                bannerLayout.setVisibility(8);
                                MyDashboard.LOG.warn("Banner endpoint not available (404), hiding banner section");
                            } else {
                                if (code.intValue() == 422 || code.intValue() == 401) {
                                    try {
                                        String msg = new JSONObject(http.getResponse()).getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                                        C2505GB.toast(MyDashboard.this.requireActivity(), msg, 0, 3);
                                        return;
                                    } catch (JSONException e2) {
                                        e2.printStackTrace();
                                        return;
                                    }
                                }
                                C2505GB.toast(MyDashboard.this.requireActivity(), "Error get banner", 0, 3);
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void dataActivity(GBDevice device, int tsFrom, int tsTo) {
        this.jsonActivity = new JSONArray();
        this.jsonSleep = new JSONArray();
        this.jsonStress = new JSONArray();
        this.jsonSpo2 = new JSONArray();
        this.jsonHeartRateMax = new JSONArray();
        this.jsonHeartRateResting = new JSONArray();
        this.jsonHeartRateManual = new JSONArray();
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DeviceCoordinator coordinator = device.getDeviceCoordinator();
                SampleProvider<? extends ActivitySample> getProvider = coordinator.getSampleProvider(device, db.getDaoSession());
                List<? extends ActivitySample> getActivity = getProvider.getAllActivitySamples(tsFrom, tsTo);
                for (Iterator<? extends ActivitySample> it = getActivity.iterator(); it.hasNext(); it = it) {
                    ActivitySample row = it.next();
                    ActivityKind kind = row.getProvider() != null ? row.getKind() : ActivityKind.NOT_MEASURED;
                    int rawKind = row.getProvider() != null ? row.getRawKind() : ActivityKind.NOT_MEASURED.getCode();
                    float intensity = row.getProvider() != null ? row.getIntensity() : -1.0f;
                    int rawIntensity = row.getProvider() != null ? row.getRawIntensity() : -1;
                    SampleProvider<? extends ActivitySample> getProvider2 = getProvider;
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
                    obj.put(SonyWena3Constants.DB_FIELD_HEART_RATE, row.getHeartRate());
                    obj.put("provider", provider2[0]);
                    this.jsonActivity.put(obj);
                    getProvider = getProvider2;
                }
                if (coordinator.supportsSleepMeasurement()) {
                    SleepAnalysis sleepAnalysis = new SleepAnalysis();
                    List<SleepAnalysis.SleepSession> getSleepSession = sleepAnalysis.calculateSleepSessions(getActivity);
                    Iterator<SleepAnalysis.SleepSession> it2 = getSleepSession.iterator();
                    while (it2.hasNext()) {
                        SleepAnalysis.SleepSession row2 = it2.next();
                        JSONObject obj2 = new JSONObject();
                        obj2.put("sleepStart", row2.getSleepStart().getTime() / 1000);
                        obj2.put("sleepEnd", row2.getSleepEnd().getTime() / 1000);
                        obj2.put("lightSleepDuration", row2.getLightSleepDuration());
                        obj2.put("deepSleepDuration", row2.getDeepSleepDuration());
                        obj2.put("remSleepDuration", row2.getRemSleepDuration());
                        obj2.put("totalSleepDuration", row2.getLightSleepDuration() + row2.getDeepSleepDuration() + row2.getRemSleepDuration());
                        obj2.put("awakeSleepDuration", row2.getAwakeSleepDuration());
                        this.jsonSleep.put(obj2);
                        getSleepSession = getSleepSession;
                        it2 = it2;
                        getActivity = getActivity;
                        sleepAnalysis = sleepAnalysis;
                    }
                }
                if (coordinator.supportsStressMeasurement()) {
                    TimeSampleProvider<? extends StressSample> getStressProvider = coordinator.getStressSampleProvider(device, db.getDaoSession());
                    List<? extends StressSample> getStress = getStressProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
                    for (StressSample row3 : getStress) {
                        JSONObject obj3 = new JSONObject();
                        obj3.put("timestamp", row3.getTimestamp());
                        obj3.put("type", row3.getType());
                        obj3.put(SonyWena3Constants.DB_FIELD_STRESS, row3.getStress());
                        this.jsonStress.put(obj3);
                    }
                }
                if (coordinator.supportsSpo2(device)) {
                    TimeSampleProvider<? extends Spo2Sample> getSpo2Provider = coordinator.getSpo2SampleProvider(device, db.getDaoSession());
                    List<? extends Spo2Sample> getSpo2 = getSpo2Provider.getAllSamples(tsFrom * 1000, tsTo * 1000);
                    for (Spo2Sample row4 : getSpo2) {
                        JSONObject obj4 = new JSONObject();
                        obj4.put("timestamp", row4.getTimestamp());
                        obj4.put("type", row4.getType());
                        obj4.put("spo2", row4.getSpo2());
                        this.jsonSpo2.put(obj4);
                    }
                }
                coordinator.supportsStepCounter();
                coordinator.supportsSpeedzones();
                coordinator.supportsRealtimeData();
                if (coordinator.supportsHeartRateStats()) {
                    TimeSampleProvider<? extends HeartRateSample> getHeartRateMaxProvider = coordinator.getHeartRateMaxSampleProvider(device, db.getDaoSession());
                    List<? extends HeartRateSample> getHeartRateMax = getHeartRateMaxProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
                    for (HeartRateSample row5 : getHeartRateMax) {
                        JSONObject obj5 = new JSONObject();
                        obj5.put("timestamp", row5.getTimestamp());
                        obj5.put("hr", row5.getHeartRate());
                        this.jsonHeartRateMax.put(obj5);
                    }
                    TimeSampleProvider<? extends HeartRateSample> getHeartRateRestingProvider = coordinator.getHeartRateRestingSampleProvider(device, db.getDaoSession());
                    List<? extends HeartRateSample> getHeartRateResting = getHeartRateRestingProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
                    for (HeartRateSample row6 : getHeartRateResting) {
                        JSONObject obj6 = new JSONObject();
                        obj6.put("timestamp", row6.getTimestamp());
                        obj6.put("hr", row6.getHeartRate());
                        this.jsonHeartRateResting.put(obj6);
                    }
                    TimeSampleProvider<? extends HeartRateSample> getHeartRateManualProvider = coordinator.getHeartRateManualSampleProvider(device, db.getDaoSession());
                    List<? extends HeartRateSample> getHeartRateManual = getHeartRateManualProvider.getAllSamples(tsFrom * 1000, tsTo * 1000);
                    for (HeartRateSample row7 : getHeartRateManual) {
                        JSONObject obj7 = new JSONObject();
                        obj7.put("timestamp", row7.getTimestamp());
                        obj7.put("hr", row7.getHeartRate());
                        this.jsonHeartRateManual.put(obj7);
                    }
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.warn("Could not calculate total distance: ", (Throwable) e);
        }
    }

    private void sendDetail(GBDevice device) {
        sendDetail(device, buildDetailPayload(device), false, true);
    }

    private void sendDetail(final GBDevice device, final String data, final boolean fromQueue, final boolean openTicketOnSuccess) {
        this.btnSync.setEnabled(false);
        this.loading.setVisibility(0);
        final String url = getString(C1661R.string.base_url) + "/detail";
        final Context context = getContext();
        if (context == null) {
            this.btnSync.setEnabled(true);
            this.loading.setVisibility(8);
        } else {
            if (isDeveloperMode()) {
                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda17
                        @Override // java.lang.Runnable
                        public final void run() {
                            MyDashboard.this.m1139lambda$sendDetail$15$idicappssaveraactivitiesMyDashboard(openTicketOnSuccess);
                        }
                    });
                    return;
                }
                return;
            }
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda18
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m1141lambda$sendDetail$17$idicappssaveraactivitiesMyDashboard(context, url, data, openTicketOnSuccess, fromQueue, device);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendDetail$15$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1139lambda$sendDetail$15$idicappssaveraactivitiesMyDashboard(final boolean openTicketOnSuccess) {
        new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                MyDashboard.this.m1138lambda$sendDetail$14$idicappssaveraactivitiesMyDashboard(openTicketOnSuccess);
            }
        }, 500L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendDetail$14$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1138lambda$sendDetail$14$idicappssaveraactivitiesMyDashboard(final boolean openTicketOnSuccess) {
        updateUploadProgress("Upload selesai!", 2, 2);
        C2505GB.toast(requireActivity(), "✅ [DEV] Success send activity details", 0, 1);
        new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda15
            @Override // java.lang.Runnable
            public final void run() {
                MyDashboard.this.m1137lambda$sendDetail$13$idicappssaveraactivitiesMyDashboard(openTicketOnSuccess);
            }
        }, 800L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendDetail$13$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1137lambda$sendDetail$13$idicappssaveraactivitiesMyDashboard(boolean openTicketOnSuccess) {
        showUploadProgressOverlay(false);
        this.btnSync.setEnabled(true);
        this.loading.setVisibility(8);
        if (openTicketOnSuccess) {
            startActivity(new Intent(getActivity(), (Class<?>) TicketActivity.class));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendDetail$17$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1141lambda$sendDetail$17$idicappssaveraactivitiesMyDashboard(Context context, final String url, final String data, final boolean openTicketOnSuccess, final boolean fromQueue, final GBDevice device) {
        final Http http = new Http(context, url);
        http.setMethod("post");
        http.setToken(true);
        http.setData(data);
        http.send();
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m1140lambda$sendDetail$16$idicappssaveraactivitiesMyDashboard(http, openTicketOnSuccess, fromQueue, url, data, device);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendDetail$16$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1140lambda$sendDetail$16$idicappssaveraactivitiesMyDashboard(Http http, boolean openTicketOnSuccess, boolean fromQueue, String url, String data, GBDevice device) {
        Integer code = http.getStatusCode();
        if (code.intValue() == 200) {
            try {
                new JSONObject(http.getResponse());
                updateUploadProgress("Upload selesai!", 2, 2);
                C2505GB.toast(requireActivity(), "Success send activity details", 0, 1);
                refreshUploadNotificationState();
                if (openTicketOnSuccess) {
                    startActivity(new Intent(getActivity(), (Class<?>) TicketActivity.class));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else if (code.intValue() == 422 || code.intValue() == 401 || code.intValue() == 404) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                String msg = response.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                C2505GB.toast(requireActivity(), msg, 0, 3);
            } catch (JSONException e2) {
                e2.printStackTrace();
            }
        } else if (!fromQueue && shouldQueueUpload(code)) {
            boolean queued = queuePendingUpload("detail", url, data, detailQueueKey(device));
            showUploadPendingNotification();
            C2505GB.toast(requireActivity(), queued ? "Jaringan lambat, detail akan dikirim ulang otomatis" : "Detail sudah ada di antrean sinkronisasi", 0, 1);
        } else {
            showUploadPendingNotification();
            C2505GB.toast(requireActivity(), "Error send activity details", 0, 3);
        }
        showUploadProgressOverlay(false);
        this.btnSync.setEnabled(true);
        this.loading.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendSummary(View view) {
        GBDevice deviceToUse;
        if (!this.btnSync.isEnabled() || this.uploadProgressOverlay.getVisibility() == 0) {
            return;
        }
        if (isDeveloperMode()) {
            this.myData1.stepsTotal = 8547;
            this.myData1.activeMinutesTotal = 124L;
            this.myData1.heartRate = 72;
            this.myData1.sleepToday = 420L;
            this.myData1.sleepYesterday = 390L;
            this.myData1.sleepRest = 30L;
            this.myData1.sleepFrom = ((int) (System.currentTimeMillis() / 1000)) - 28800;
            this.myData1.sleepTo = ((int) (System.currentTimeMillis() / 1000)) - 3600;
            this.myData1.sleepTotalMinutes = 420L;
            this.myData1.lightSleepTotalMinutes = 240L;
            this.myData1.deepSleepTotalMinutes = 180L;
            this.myData1.remSleepTotalMinutes = 0L;
            this.myData1.awakeSleepTotalMinutes = 0L;
            this.myData2.stepsTotal = 7823;
            this.myData2.activeMinutesTotal = 98L;
            this.myData2.heartRate = 70;
            this.isFit1 = 1;
            this.isFit2 = 1;
            this.isFit3 = 1;
            this.localStorage.setFit1(1);
            this.localStorage.setFit2(1);
            this.localStorage.setFit3(1);
            String p5mKey = ((Object) this.textNik.getText()) + "_" + ((Object) this.textDate.getText());
            this.localStorage.setP5M(p5mKey);
        }
        Animation anim = new AlphaAnimation(1.0f, 0.5f);
        anim.setDuration(50L);
        anim.setRepeatMode(2);
        this.btnSync.startAnimation(anim);
        showUploadProgressOverlay(true);
        updateUploadProgress("Memulai upload...", 0, 2);
        long currentTime = Calendar.getInstance().getTimeInMillis() / 1000;
        boolean dayIsToday = ((long) this.myData1.timeTo) >= currentTime;
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices.toArray().length > 0) {
            deviceToUse = devices.get(0);
            if (!deviceToUse.isConnected()) {
                showUploadProgressOverlay(false);
                C2505GB.toast(requireActivity(), "Device not connected!", 0, 3);
                new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.7
                    static final /* synthetic */ boolean $assertionsDisabled = false;

                    @Override // java.lang.Runnable
                    public void run() {
                        if (MyDashboard.this.getActivity() == null) {
                            throw new AssertionError();
                        }
                        ((HomeActivity) MyDashboard.this.getActivity()).changeViewPagerPostition(2);
                    }
                }, 1000L);
                return;
            }
        } else if (isDeveloperMode()) {
            deviceToUse = new GBDevice("00:11:22:33:44:55", "Developer Mi Band", "Mi Band Dev", null, DeviceType.MIBAND7);
            deviceToUse.setState(GBDevice.State.INITIALIZED);
        } else {
            showUploadProgressOverlay(false);
            C2505GB.toast(requireActivity(), "No device connected!", 0, 3);
            return;
        }
        if (!dayIsToday) {
            showUploadProgressOverlay(false);
            C2505GB.toast(requireActivity(), "Tanggal kirim harus hari ini!", 0, 3);
            return;
        }
        if (!isDeveloperMode() && this.myData1.sleepTotalMinutes == 0) {
            showUploadProgressOverlay(false);
            C2505GB.toast(requireActivity(), "Jam tidur belum tersedia!", 0, 3);
            return;
        }
        if (!isDeveloperMode() && (this.isFit1 < 0 || this.isFit2 < 0 || this.isFit3 < 0)) {
            showUploadProgressOverlay(false);
            C2505GB.toast(requireActivity(), "Fit to work harus diisi!", 0, 3);
            return;
        }
        if (!isDeveloperMode() && !Objects.equals(this.localStorage.getP5M(), ((Object) this.textNik.getText()) + "_" + ((Object) this.textDate.getText()))) {
            showUploadProgressOverlay(false);
            C2505GB.toast(requireActivity(), "Anda belum mengisi P5M!", 0, 3);
            new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.8
                static final /* synthetic */ boolean $assertionsDisabled = false;

                @Override // java.lang.Runnable
                public void run() {
                    if (MyDashboard.this.getActivity() == null) {
                        throw new AssertionError();
                    }
                    ((HomeActivity) MyDashboard.this.getActivity()).changeViewPagerPostition(8);
                }
            }, 1000L);
        } else {
            this.btnSync.setEnabled(false);
            this.loading.setVisibility(0);
            String summaryData = buildSummaryPayload(deviceToUse);
            String detailData = buildDetailPayload(deviceToUse);
            sendSummary(deviceToUse, summaryData, detailData);
        }
    }

    private void sendSummary(final GBDevice device, final String summaryData, final String detailData) {
        final String url = getString(C1661R.string.base_url) + "/summary";
        final Context context = getContext();
        if (context == null) {
            this.btnSync.setEnabled(true);
            this.loading.setVisibility(8);
        } else {
            if (isDeveloperMode()) {
                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda19
                        @Override // java.lang.Runnable
                        public final void run() {
                            MyDashboard.this.m1143lambda$sendSummary$19$idicappssaveraactivitiesMyDashboard(device, detailData);
                        }
                    });
                    return;
                }
                return;
            }
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda20
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m1145lambda$sendSummary$21$idicappssaveraactivitiesMyDashboard(context, url, summaryData, device, detailData);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendSummary$19$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1143lambda$sendSummary$19$idicappssaveraactivitiesMyDashboard(final GBDevice device, final String detailData) {
        new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                MyDashboard.this.m1142lambda$sendSummary$18$idicappssaveraactivitiesMyDashboard(device, detailData);
            }
        }, 500L);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendSummary$18$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1142lambda$sendSummary$18$idicappssaveraactivitiesMyDashboard(GBDevice device, String detailData) {
        C2505GB.toast(requireActivity(), "✅ [DEV] Success send activity summary", 0, 1);
        updateUploadProgress("Mengirim detail...", 1, 2);
        sendDetail(device, detailData, false, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendSummary$21$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1145lambda$sendSummary$21$idicappssaveraactivitiesMyDashboard(Context context, final String url, final String summaryData, final GBDevice device, final String detailData) {
        final Http http = new Http(context, url);
        http.setMethod("post");
        http.setToken(true);
        http.setData(summaryData);
        http.send();
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda25
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m1144lambda$sendSummary$20$idicappssaveraactivitiesMyDashboard(http, device, detailData, url, summaryData);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendSummary$20$id-icapps-savera-activities-MyDashboard, reason: not valid java name */
    public /* synthetic */ void m1144lambda$sendSummary$20$idicappssaveraactivitiesMyDashboard(Http http, GBDevice device, String detailData, String url, String summaryData) {
        Integer code = http.getStatusCode();
        if (code.intValue() == 200) {
            try {
                new JSONObject(http.getResponse());
                C2505GB.toast(requireActivity(), "Success send activity summary", 0, 1);
                updateUploadProgress("Mengirim detail...", 1, 2);
                sendDetail(device, detailData, false, true);
                refreshUploadNotificationState();
                return;
            } catch (JSONException e) {
                e.printStackTrace();
                showUploadProgressOverlay(false);
                this.btnSync.setEnabled(true);
                this.loading.setVisibility(8);
                return;
            }
        }
        if (code.intValue() == 422 || code.intValue() == 401 || code.intValue() == 404) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                String msg = response.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE);
                C2505GB.toast(requireActivity(), msg, 0, 3);
            } catch (JSONException e2) {
                e2.printStackTrace();
            }
            showUploadProgressOverlay(false);
            this.btnSync.setEnabled(true);
            this.loading.setVisibility(8);
            return;
        }
        if (shouldQueueUpload(code)) {
            boolean summaryQueued = queuePendingUpload("summary", url, summaryData, summaryQueueKey(device));
            boolean detailQueued = queuePendingUpload("detail", getString(C1661R.string.base_url) + "/detail", detailData, detailQueueKey(device));
            showUploadPendingNotification();
            boolean anyQueued = summaryQueued || detailQueued;
            C2505GB.toast(requireActivity(), anyQueued ? "Jaringan lambat, data akan dikirim ulang otomatis" : "Data sudah ada di antrean sinkronisasi", 0, 1);
            showUploadProgressOverlay(false);
            this.btnSync.setEnabled(true);
            this.loading.setVisibility(8);
            return;
        }
        showUploadPendingNotification();
        C2505GB.toast(requireActivity(), "Error send activity summary", 0, 3);
        showUploadProgressOverlay(false);
        this.btnSync.setEnabled(true);
        this.loading.setVisibility(8);
    }

    private String buildSummaryPayload(GBDevice device) {
        dataActivity(device, this.myData1.timeFrom, this.myData1.timeTo);
        JSONObject params = new JSONObject();
        try {
            params.put(DataUsageContract.ACTIVE, this.myData1.activeMinutesTotal);
            params.put("steps", this.myData1.stepsTotal);
            params.put(MiBandConst.PREF_MI2_DISPLAY_ITEM_HEART_RATE, this.myData1.heartRate);
            params.put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, this.myData1.distanceTotalMeters);
            params.put("calories", this.myData1.calories);
            params.put("spo2", this.myData1.bloodOxygen);
            params.put(SonyWena3Constants.DB_FIELD_STRESS, this.myData1.stress);
            params.put("sleep", this.myData1.sleepTotalMinutes);
            params.put("sleep_start", this.myData1.sleepFrom);
            params.put("sleep_end", this.myData1.sleepTo);
            params.put("sleep_type", this.myData1.sleepType);
            params.put("light_sleep", this.myData1.lightSleepTotalMinutes);
            params.put("deep_sleep", this.myData1.deepSleepTotalMinutes);
            params.put("rem_sleep", this.myData1.remSleepTotalMinutes);
            params.put("awake", this.myData1.awakeSleepTotalMinutes);
            params.put("wakeup", "0");
            params.put("status", "0");
            params.put("device_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            params.put("mac_address", device.getAddress());
            params.put("app_version", this.localStorage.getVersion());
            params.put("user_activity", this.jsonActivity.toString());
            params.put("user_sleep", this.jsonSleep.toString());
            params.put("user_stress", this.jsonStress.toString());
            params.put("user_spo2", this.jsonSpo2.toString());
            params.put("user_heart_rate_max", this.jsonHeartRateMax.toString());
            params.put("user_heart_rate_resting", this.jsonHeartRateResting.toString());
            params.put("user_heart_rate_manual", this.jsonHeartRateManual.toString());
            params.put("device_id", this.deviceId);
            params.put("employee_id", this.employeeId);
            params.put("company_id", this.companyId);
            params.put("department_id", this.departmentId);
            params.put("shift_id", this.shiftId);
            params.put("is_fit1", this.isFit1);
            params.put("is_fit2", this.isFit2);
            params.put("is_fit3", this.isFit3);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return params.toString();
    }

    private String buildDetailPayload(GBDevice device) {
        dataActivity(device, this.myData2.timeFrom, this.myData2.timeTo);
        JSONObject params = new JSONObject();
        try {
            params.put("device_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(this.myData2.timeTo * 1000)));
            params.put("mac_address", device.getAddress());
            params.put("app_version", this.localStorage.getVersion());
            params.put("user_activity", this.jsonActivity.toString());
            params.put("user_sleep", this.jsonSleep.toString());
            params.put("user_stress", this.jsonStress.toString());
            params.put("user_spo2", this.jsonSpo2.toString());
            params.put("user_heart_rate_max", this.jsonHeartRateMax.toString());
            params.put("user_heart_rate_resting", this.jsonHeartRateResting.toString());
            params.put("user_heart_rate_manual", this.jsonHeartRateManual.toString());
            params.put("employee_id", this.employeeId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return params.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void flushPendingUploads() {
        final Context context = getContext();
        if (context != null && !PendingUploadQueue.isEmpty(context) && this.pendingUploadFlushRunning.compareAndSet(false, true)) {
            showUploadProgressOverlay(true);
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m446x7a5d378(context);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$flushPendingUploads$22$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m446x7a5d378(Context context) {
        try {
            sleepQuietly(((long) (Math.random() * 300.0d)) + 300);
            JSONArray queue = PendingUploadQueue.snapshot(context);
            int totalItems = queue.length();
            int flushLimit = maxPendingUploadsPerFlush();
            long gapMs = pendingUploadGapMs();
            int processed = 0;
            updateUploadProgress("Memproses antrian upload...", 0, totalItems);
            for (int i = 0; i < queue.length(); i++) {
                JSONObject item = queue.optJSONObject(i);
                if (item != null) {
                    updateUploadProgress("Mengirim data ke server...", processed + 1, totalItems);
                    if (!sendQueuedUpload(item)) {
                        break;
                    }
                    processed++;
                    updateUploadProgress("Data terkirim", processed, totalItems);
                    if (processed >= flushLimit) {
                        break;
                    } else {
                        sleepQuietly(gapMs);
                    }
                }
            }
            if (PendingUploadQueue.isEmpty(context)) {
                C2505GB.removeUploadFailedNotification(context);
            } else {
                showUploadPendingNotification();
            }
        } finally {
            this.pendingUploadFlushRunning.set(false);
            showUploadProgressOverlay(false);
        }
    }

    private int maxPendingUploadsPerFlush() {
        return isLocalRouteActive() ? 4 : 2;
    }

    private long pendingUploadGapMs() {
        return isLocalRouteActive() ? PENDING_UPLOAD_GAP_MS_LOCAL : PENDING_UPLOAD_GAP_MS_PUBLIC;
    }

    private boolean isLocalRouteActive() {
        if (this.localStorage == null) {
            return false;
        }
        String localBaseUrl = this.localStorage.getApiLocalUrl();
        String activeBaseUrl = this.localStorage.getApiActiveBaseUrl();
        return !localBaseUrl.isEmpty() && localBaseUrl.equalsIgnoreCase(activeBaseUrl);
    }

    private void sleepQuietly(long delayMs) {
        try {
            Thread.sleep(Math.max(delayMs, 0L));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean sendQueuedUpload(JSONObject item) {
        Context context = getContext();
        if (context == null) {
            return false;
        }
        String url = item.optString("url", "");
        String payload = item.optString("payload", "");
        String fingerprint = item.optString("fingerprint", "");
        if (url.isEmpty() || payload.isEmpty()) {
            return true;
        }
        PendingUploadQueue.markSending(context, fingerprint);
        Http http = new Http(context, url);
        http.setMethod("post");
        http.setToken(true);
        http.setData(payload);
        http.send();
        Integer code = http.getStatusCode();
        if (code != null && code.intValue() == 200) {
            PendingUploadQueue.markSentAndRemove(context, fingerprint);
            refreshUploadNotificationState();
            return true;
        }
        PendingUploadQueue.markFailed(context, fingerprint, code == null ? 0 : code.intValue(), "Upload retry belum berhasil");
        showUploadPendingNotification();
        return false;
    }

    private boolean queuePendingUpload(String kind, String url, String payload, String dedupeKey) {
        try {
            Context context = getContext();
            if (context == null) {
                return false;
            }
            return PendingUploadQueue.enqueue(context, PendingUploadQueue.createItem(kind, url, payload, dedupeKey));
        } catch (JSONException e) {
            LOG.error("Failed to queue pending upload", (Throwable) e);
            return false;
        }
    }

    private String summaryQueueKey(GBDevice device) {
        return "summary|" + this.employeeId + "|" + device.getAddress() + "|" + this.myData1.timeFrom + "|" + this.myData1.timeTo;
    }

    private String detailQueueKey(GBDevice device) {
        return "detail|" + this.employeeId + "|" + device.getAddress() + "|" + this.myData2.timeFrom + "|" + this.myData2.timeTo;
    }

    private boolean shouldQueueUpload(Integer code) {
        return code == null || code.intValue() == 0 || code.intValue() == 408 || code.intValue() == 429 || code.intValue() == 500 || code.intValue() == 502 || code.intValue() == 503 || code.intValue() == 504;
    }

    private void showUploadPendingNotification() {
        Context context = getContext();
        if (context != null) {
            C2505GB.updateUploadFailedNotification(buildUploadPendingNotificationText(context), context);
        }
    }

    private void refreshUploadNotificationState() {
        Context context = getContext();
        if (context != null) {
            if (PendingUploadQueue.isEmpty(context)) {
                C2505GB.removeUploadFailedNotification(context);
            } else {
                showUploadPendingNotification();
            }
        }
    }

    private String buildUploadPendingNotificationText(Context context) {
        JSONObject summary = PendingUploadQueue.summary(context);
        int pending = summary.optInt(PendingUploadQueue.STATUS_PENDING, 0);
        int sending = summary.optInt(PendingUploadQueue.STATUS_SENDING, 0);
        int failed = summary.optInt(PendingUploadQueue.STATUS_FAILED, 0);
        return "Sinkronisasi tertunda. Pending " + pending + ", sending " + sending + ", gagal " + failed + ".";
    }

    private void showUploadProgressOverlay(final boolean show) {
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda26
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m450xbc6ca3f3(show);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$showUploadProgressOverlay$23$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m450xbc6ca3f3(boolean show) {
        if (this.uploadProgressOverlay != null) {
            this.uploadProgressOverlay.setVisibility(show ? 0 : 8);
            if (this.btnSync != null) {
                this.btnSync.setEnabled(!show);
            }
            if (this.btnReload != null) {
                this.btnReload.setEnabled(!show);
            }
            if (this.btnP5m != null) {
                this.btnP5m.setEnabled(!show);
            }
            if (this.btnZona != null) {
                this.btnZona.setEnabled(!show);
            }
            if (this.btnNotification != null) {
                this.btnNotification.setEnabled(!show);
            }
            if (this.scrollView != null) {
                this.scrollView.setEnabled(!show);
            }
            if (!show) {
                if (this.uploadProgressTitle != null) {
                    this.uploadProgressTitle.setText("Mengirim Data...");
                }
                if (this.uploadProgressText != null) {
                    this.uploadProgressText.setText("Mohon tunggu, jangan tutup aplikasi");
                }
                if (this.uploadQueueStatus != null) {
                    this.uploadQueueStatus.setVisibility(8);
                }
            }
        }
    }

    private void updateUploadProgress(final String message, final int current, final int total) {
        Activity activity = getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            activity.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda23
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m451x511c35c8(message, total, current);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateUploadProgress$24$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m451x511c35c8(String message, int total, int current) {
        if (this.uploadProgressText != null) {
            this.uploadProgressText.setText(message);
        }
        if (this.uploadQueueStatus != null && total > 0) {
            this.uploadQueueStatus.setVisibility(0);
            this.uploadQueueStatus.setText("Proses: " + current + " dari " + total + " data");
        }
    }

    private void reloadData(View view) {
        Animation anim = new AlphaAnimation(1.0f, 0.5f);
        anim.setDuration(50L);
        anim.setRepeatMode(2);
        this.btnReload.startAnimation(anim);
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        if (devices.toArray().length > 0) {
            if (!devices.get(0).isConnected()) {
                GBApplication.deviceService(devices.get(0)).connect();
            }
            Calendar today = GregorianCalendar.getInstance();
            now = (Calendar) today.clone();
            refresh();
            return;
        }
        C2505GB.toast(requireActivity(), "Device not found", 0, 3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showImage() {
        Bitmap localPhoto;
        String localPhotoPath = this.localStorage.getLocalProfilePhotoPath();
        if (!localPhotoPath.isEmpty() && (localPhoto = ImageUtils.decodeSampledBitmapFromFile(localPhotoPath, 320, 320)) != null) {
            this.imageProfile.setImageBitmap(localPhoto);
            this.imageProfile_.setImageBitmap(localPhoto);
            return;
        }
        if (this.employeePhoto == null || this.employeePhoto.equals(BuildConfig.GIT_HASH_SHORT)) {
            return;
        }
        try {
            String fileName = FileUtils.makeValidFileName(this.employeePhoto.replace("avatar/", ""));
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            if (targetFile.exists()) {
                Bitmap photo = ImageUtils.decodeSampledBitmapFromFile(targetFile.getPath(), 320, 320);
                this.imageProfile.setImageBitmap(photo);
                this.imageProfile_.setImageBitmap(photo);
            } else {
                downloadImage();
            }
        } catch (IOException e) {
            LOG.error("show image error: ", (Throwable) e);
        }
    }

    private void downloadImage() {
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard.9
            /* JADX WARN: Code restructure failed: missing block: B:46:0x00c1, code lost:
            
                id.icapps.savera.activities.MyDashboard.LOG.error("download image error: unexpected status {}", java.lang.Integer.valueOf(r5));
             */
            /* JADX WARN: Code restructure failed: missing block: B:47:0x00ce, code lost:
            
                if (r2 == null) goto L83;
             */
            /* JADX WARN: Code restructure failed: missing block: B:49:0x00d0, code lost:
            
                r2.disconnect();
             */
            @Override // java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void run() {
                /*
                    Method dump skipped, instructions count: 292
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.MyDashboard.RunnableC18029.run():void");
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldRetryNetwork(int statusCode) {
        return statusCode == 408 || statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sleepBeforeRetry(int attempt) {
        long delay = attempt * RETRY_BACKOFF_BASE_MS;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void take_share_screenshot(Context context, boolean share) {
        TextView textNama_ = (TextView) getView().findViewById(C1661R.id.textNama_);
        TextView textNik_ = (TextView) getView().findViewById(C1661R.id.textNik_);
        TextView textDepartemen_ = (TextView) getView().findViewById(C1661R.id.textDepartemen_);
        TextView textMess_ = (TextView) getView().findViewById(C1661R.id.textMess_);
        textNama_.setText(this.textNama.getText());
        textNik_.setText(this.textNik.getText());
        textDepartemen_.setText(this.textDepartemen.getText());
        textMess_.setText(this.textMess.getText());
        LinearLayout layout = (LinearLayout) getView().findViewById(C1661R.id.my_dashboard);
        int width = layout.getWidth();
        int height = layout.getHeight() - 370;
        Bitmap screenShot = getScreenShot(layout, width, height, context);
        String fileName = FileUtils.makeValidFileName("Screenshot-Dashboard-" + DateTimeUtils.formatIso8601(new Date(Calendar.getInstance().getTimeInMillis())) + ".png");
        try {
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            FileOutputStream fOut = new FileOutputStream(targetFile);
            screenShot.compress(Bitmap.CompressFormat.PNG, 85, fOut);
            fOut.flush();
            fOut.close();
            if (share) {
                shareScreenshot(targetFile, context);
            }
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
        String shareBody = "Jam Tidur - " + ((Object) this.textDate.getText()) + " - " + ((Object) this.textNik.getText()) + " - " + ((Object) this.textNama.getText());
        sharingIntent.putExtra("android.intent.extra.SUBJECT", getString(C1661R.string.step_streaks_achievements_sharing_title));
        sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
        sharingIntent.putExtra("android.intent.extra.STREAM", contentUri);
        try {
            startActivity(Intent.createChooser(sharingIntent, "Share via"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, C1661R.string.activity_error_no_app_for_png, 1).show();
        }
    }

    private static Bitmap getScreenShot(View view, int width, int height, Context context) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(GBApplication.getWindowBackgroundColor(context));
        view.draw(canvas);
        return bitmap;
    }

    private boolean isDeveloperMode() {
        if (this.localStorage == null) {
            return false;
        }
        String user = this.localStorage.getUser();
        return "developer".equals(user);
    }

    private void populateDeveloperSampleData() {
        Activity act;
        if (isDeveloperMode() && (act = getActivity()) != null && !act.isFinishing() && !act.isDestroyed()) {
            act.runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyDashboard$$ExternalSyntheticLambda24
                @Override // java.lang.Runnable
                public final void run() {
                    MyDashboard.this.m447xd12fc2e6();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$populateDeveloperSampleData$25$id-icapps-savera-activities-MyDashboard */
    public /* synthetic */ void m447xd12fc2e6() {
        this.myData1.stepsTotal = 8547;
        this.myData1.activeMinutesTotal = 124L;
        this.myData1.heartRate = 72;
        this.myData1.sleepToday = 420L;
        this.myData1.sleepYesterday = 390L;
        this.myData1.sleepRest = 30L;
        this.myData1.sleepFrom = ((int) (System.currentTimeMillis() / 1000)) - 28800;
        this.myData1.sleepTo = ((int) (System.currentTimeMillis() / 1000)) - 3600;
        this.myData1.sleepTotalMinutes = 420L;
        this.myData1.lightSleepTotalMinutes = 240L;
        this.myData1.deepSleepTotalMinutes = 180L;
        this.myData1.remSleepTotalMinutes = 0L;
        this.myData1.awakeSleepTotalMinutes = 0L;
        this.myData2.stepsTotal = 7823;
        this.myData2.activeMinutesTotal = 98L;
        this.myData2.heartRate = 70;
        this.isFit1 = 1;
        this.isFit2 = 1;
        this.isFit3 = 1;
        this.btnFit1Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_dark));
        this.btnFit1Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        this.btnFit2Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_dark));
        this.btnFit2Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        this.btnFit3Ya.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_dark));
        this.btnFit3Tdk.setBackgroundColor(getResources().getColor(C1661R.color.chart_deep_sleep_light));
        String p5mKey = ((Object) this.textNik.getText()) + "_" + ((Object) this.textDate.getText());
        this.localStorage.setP5M(p5mKey);
        try {
            this.jsonActivity = new JSONArray();
            long baseTime = (System.currentTimeMillis() / 1000) - 86400;
            for (int i = 0; i < 24; i++) {
                JSONObject activity = new JSONObject();
                activity.put("timestamp", (i * 3600) + baseTime);
                activity.put("steps", ((int) (Math.random() * 200.0d)) + 300);
                activity.put("intensity", ((int) (Math.random() * 50.0d)) + 50);
                activity.put(MiBandConst.PREF_MI2_DISPLAY_ITEM_HEART_RATE, ((int) (Math.random() * 20.0d)) + 65);
                this.jsonActivity.put(activity);
            }
            this.jsonSleep = new JSONArray();
            JSONObject sleep = new JSONObject();
            sleep.put("start", this.myData1.sleepFrom);
            sleep.put("end", this.myData1.sleepTo);
            sleep.put("deep_sleep", 180);
            sleep.put("light_sleep", 240);
            this.jsonSleep.put(sleep);
            this.jsonStress = new JSONArray();
            for (int i2 = 0; i2 < 10; i2++) {
                JSONObject stress = new JSONObject();
                stress.put("timestamp", (i2 * 7200) + baseTime);
                stress.put("value", ((int) (Math.random() * 40.0d)) + 20);
                this.jsonStress.put(stress);
            }
            this.jsonSpo2 = new JSONArray();
            for (int i3 = 0; i3 < 5; i3++) {
                JSONObject spo2 = new JSONObject();
                spo2.put("timestamp", (i3 * 14400) + baseTime);
                spo2.put("value", ((int) (Math.random() * 4.0d)) + 95);
                this.jsonSpo2.put(spo2);
            }
            this.jsonHeartRateMax = new JSONArray();
            JSONObject hrMax = new JSONObject();
            hrMax.put("timestamp", baseTime);
            hrMax.put("value", 145);
            this.jsonHeartRateMax.put(hrMax);
            this.jsonHeartRateResting = new JSONArray();
            JSONObject hrResting = new JSONObject();
            hrResting.put("timestamp", baseTime);
            hrResting.put("value", 58);
            this.jsonHeartRateResting.put(hrResting);
            this.jsonHeartRateManual = new JSONArray();
        } catch (JSONException e) {
            LOG.error("Error generating sample data", (Throwable) e);
        }
        draw();
        C2505GB.toast(requireActivity(), "✅ Sample data generated for testing!", 1, 1);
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

        /* JADX INFO: Access modifiers changed from: private */
        public int getStepsTotal() {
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
                MyDashboard.LOG.warn("Could not calculate total amount of steps: ", (Throwable) e);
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

        /* JADX INFO: Access modifiers changed from: private */
        public long getSleepMinutesTotal() {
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
                MyDashboard.LOG.warn("Could not calculate total amount of sleep: ", (Throwable) e);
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

        /* JADX INFO: Access modifiers changed from: private */
        public float getDistanceTotal() {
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
                MyDashboard.LOG.warn("Could not calculate total distance: ", (Throwable) e);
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

        /* JADX INFO: Access modifiers changed from: private */
        public long getActiveMinutesTotal() {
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
                MyDashboard.LOG.warn("Could not calculate total amount of activity: ", (Throwable) e);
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

        /* JADX INFO: Access modifiers changed from: private */
        public int getHeartRate() {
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
                MyDashboard.LOG.warn("Could not calculate total heart rate: ", (Throwable) e);
            }
            return this.heartRate;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getCalories() {
            return this.calories;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String getStress() {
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
                MyDashboard.LOG.warn("Could not calculate total stress: ", (Throwable) e);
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

        /* JADX INFO: Access modifiers changed from: private */
        public int getBloodOxygen() {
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
                MyDashboard.LOG.warn("Could not calculate total blood oxygen: ", (Throwable) e);
            }
            return this.bloodOxygen;
        }

        private int getBloodPressure() {
            return this.bloodPressure;
        }

        private List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device) {
            SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
            return provider.getAllActivitySamples(this.timeFrom, this.timeTo);
        }

        protected SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
            DeviceCoordinator coordinator = device.getDeviceCoordinator();
            return coordinator.getSampleProvider(device, db.getDaoSession());
        }

        private List<BaseActivitySummary> getWorkoutSamples(DBHandler db) {
            return db.getDaoSession().getBaseActivitySummaryDao().queryBuilder().where(BaseActivitySummaryDao.Properties.StartTime.m413gt(new Date(this.timeFrom * 1000)), BaseActivitySummaryDao.Properties.EndTime.m417lt(new Date(this.timeTo * 1000))).build().list();
        }

        private void put(String key, Serializable value) {
            this.genericData.put(key, value);
        }

        private Serializable get(String key) {
            return this.genericData.get(key);
        }

        private Serializable computeIfAbsent(String key, final Supplier<Serializable> supplier) {
            return (Serializable) Map.EL.computeIfAbsent(this.genericData, key, new Function() { // from class: id.icapps.savera.activities.MyDashboard$MyData$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return MyDashboard.MyData.lambda$computeIfAbsent$0(Supplier.this, (String) obj);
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
}
