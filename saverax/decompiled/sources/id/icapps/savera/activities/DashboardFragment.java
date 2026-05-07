package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.gridlayout.widget.GridLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.card.MaterialCardView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.dashboard.AbstractDashboardWidget;
import id.icapps.savera.activities.dashboard.DashboardActiveTimeWidget;
import id.icapps.savera.activities.dashboard.DashboardBodyEnergyWidget;
import id.icapps.savera.activities.dashboard.DashboardCalendarActivity;
import id.icapps.savera.activities.dashboard.DashboardDistanceWidget;
import id.icapps.savera.activities.dashboard.DashboardGoalsWidget;
import id.icapps.savera.activities.dashboard.DashboardHrvWidget;
import id.icapps.savera.activities.dashboard.DashboardSleepWidget;
import id.icapps.savera.activities.dashboard.DashboardStepsWidget;
import id.icapps.savera.activities.dashboard.DashboardStressBreakdownWidget;
import id.icapps.savera.activities.dashboard.DashboardStressSegmentedWidget;
import id.icapps.savera.activities.dashboard.DashboardStressSimpleWidget;
import id.icapps.savera.activities.dashboard.DashboardTodayWidget;
import id.icapps.savera.activities.dashboard.DashboardVO2MaxAnyWidget;
import id.icapps.savera.activities.dashboard.DashboardVO2MaxCyclingWidget;
import id.icapps.savera.activities.dashboard.DashboardVO2MaxRunningWidget;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.util.DashboardUtils;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.Prefs;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;
import p010j$.util.Map;
import p010j$.util.concurrent.ConcurrentHashMap;
import p010j$.util.function.Function$CC;

/* loaded from: classes5.dex */
public class DashboardFragment extends Fragment implements MenuProvider {
    public static final String ACTION_CONFIG_CHANGE = "id.icapps.savera.activities.dashboardfragment.action.config_change";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DashboardFragment.class);
    private TextView arrowRight;
    private ActivityResultLauncher<Intent> calendarLauncher;
    private GridLayout gridLayout;
    private TextView textViewDate;
    private final Calendar day = GregorianCalendar.getInstance();
    private final Map<String, AbstractDashboardWidget> widgetMap = new HashMap();
    private DashboardData dashboardData = new DashboardData();
    private boolean isConfigChanged = false;
    private final ActivityResultCallback<ActivityResult> calendarCallback = new ActivityResultCallback() { // from class: id.icapps.savera.activities.DashboardFragment$$ExternalSyntheticLambda3
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            DashboardFragment.this.m1106lambda$new$0$idicappssaveraactivitiesDashboardFragment((ActivityResult) obj);
        }
    };
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.DashboardFragment.1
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
                    if (dev != null) {
                        if (DashboardFragment.this.dashboardData.showAllDevices || DashboardFragment.this.dashboardData.showDeviceList.contains(dev.getAddress())) {
                            DashboardFragment.this.refresh();
                            return;
                        }
                        return;
                    }
                    return;
                case 1:
                    DashboardFragment.this.isConfigChanged = true;
                    return;
                default:
                    return;
            }
        }
    };

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onMenuClosed(Menu menu) {
        MenuProvider.CC.$default$onMenuClosed(this, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onPrepareMenu(Menu menu) {
        MenuProvider.CC.$default$onPrepareMenu(this, menu);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-DashboardFragment, reason: not valid java name */
    public /* synthetic */ void m1106lambda$new$0$idicappssaveraactivitiesDashboardFragment(ActivityResult result) {
        if (result.getResultCode() == -1 && result.getData() != null) {
            long timeMillis = result.getData().getLongExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, 0L);
            if (timeMillis != 0) {
                this.day.setTimeInMillis(timeMillis);
                fullRefresh();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View dashboardView = inflater.inflate(C1661R.layout.fragment_dashboard, container, false);
        this.textViewDate = (TextView) dashboardView.findViewById(C1661R.id.dashboard_date);
        this.gridLayout = (GridLayout) dashboardView.findViewById(C1661R.id.dashboard_gridlayout);
        this.calendarLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this.calendarCallback);
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        if (displayMetrics.widthPixels / displayMetrics.density >= 600.0f) {
            this.gridLayout.setColumnCount(4);
        }
        TextView arrowLeft = (TextView) dashboardView.findViewById(C1661R.id.arrow_left);
        arrowLeft.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DashboardFragment$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DashboardFragment.this.m435xe4736edc(view);
            }
        });
        this.arrowRight = (TextView) dashboardView.findViewById(C1661R.id.arrow_right);
        this.arrowRight.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DashboardFragment$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DashboardFragment.this.m436x59ed951d(view);
            }
        });
        if (savedInstanceState != null && savedInstanceState.containsKey("dashboard_data") && this.dashboardData.isEmpty()) {
            this.dashboardData = (DashboardData) savedInstanceState.getSerializable("dashboard_data");
        } else if (this.dashboardData.isEmpty()) {
            reloadPreferences();
        }
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction("id.icapps.savera.activities.dashboardfragment.action.config_change");
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filterLocal);
        return dashboardView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$1$id-icapps-savera-activities-DashboardFragment */
    public /* synthetic */ void m435xe4736edc(View v) {
        this.day.add(5, -1);
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$2$id-icapps-savera-activities-DashboardFragment */
    public /* synthetic */ void m436x59ed951d(View v) {
        Calendar today = GregorianCalendar.getInstance();
        if (!DateTimeUtils.isSameDay(today, this.day)) {
            this.day.add(5, 1);
            refresh();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.isConfigChanged) {
            this.isConfigChanged = false;
            fullRefresh();
        } else if (this.dashboardData.isEmpty() || !this.widgetMap.containsKey("today")) {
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
        outState.putSerializable("dashboard_data", this.dashboardData);
    }

    @Override // androidx.core.view.MenuProvider
    public void onCreateMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(C1661R.menu.dashboard_menu, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public boolean onMenuItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == C1661R.id.dashboard_show_calendar) {
            Intent intent = new Intent(requireActivity(), (Class<?>) DashboardCalendarActivity.class);
            intent.putExtra(DashboardCalendarActivity.EXTRA_TIMESTAMP, this.day.getTimeInMillis());
            this.calendarLauncher.launch(intent);
            return true;
        }
        if (itemId == C1661R.id.dashboard_settings) {
            startActivity(new Intent(requireActivity(), (Class<?>) DashboardPreferencesActivity.class));
            return true;
        }
        return false;
    }

    private void fullRefresh() {
        this.gridLayout.removeAllViews();
        this.widgetMap.clear();
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refresh() {
        this.day.set(11, 23);
        this.day.set(12, 59);
        this.day.set(13, 59);
        this.dashboardData.clear();
        reloadPreferences();
        draw();
    }

    private void reloadPreferences() {
        Prefs prefs = GBApplication.getPrefs();
        this.dashboardData.showAllDevices = prefs.getBoolean("dashboard_devices_all", true);
        this.dashboardData.showDeviceList = prefs.getStringSet("dashboard_devices_multiselect", new HashSet<>());
        this.dashboardData.hrIntervalSecs = prefs.getInt("dashboard_widget_today_hr_interval", 1) * 60;
        this.dashboardData.timeTo = (int) (this.day.getTimeInMillis() / 1000);
        this.dashboardData.timeFrom = DateTimeUtils.shiftDays(this.dashboardData.timeTo, -1);
    }

    private void draw() {
        char c;
        AbstractDashboardWidget widget;
        Prefs prefs = GBApplication.getPrefs();
        String defaultWidgetsOrder = DashboardFragment$$ExternalSyntheticBackport0.m437m(",", getResources().getStringArray(C1661R.array.pref_dashboard_widgets_order_default));
        String widgetsOrderPref = prefs.getString("pref_dashboard_widgets_order", defaultWidgetsOrder);
        String[] widgetsOrder = widgetsOrderPref.split(",");
        Calendar today = GregorianCalendar.getInstance();
        if (DateTimeUtils.isSameDay(today, this.day)) {
            this.textViewDate.setText(requireContext().getString(C1661R.string.activity_summary_today));
            this.arrowRight.setAlpha(0.5f);
        } else {
            this.textViewDate.setText(DateTimeUtils.formatDate(this.day.getTime()));
            this.arrowRight.setAlpha(1.0f);
        }
        boolean cardsEnabled = prefs.getBoolean("dashboard_cards_enabled", true);
        for (String widgetName : widgetsOrder) {
            AbstractDashboardWidget widget2 = this.widgetMap.get(widgetName);
            if (widget2 == null) {
                int columnSpan = 1;
                switch (widgetName.hashCode()) {
                    case -812619221:
                        if (widgetName.equals("vo2max")) {
                            c = CharUtils.f879CR;
                            break;
                        }
                        break;
                    case 103596:
                        if (widgetName.equals("hrv")) {
                            c = '\n';
                            break;
                        }
                        break;
                    case 12143261:
                        if (widgetName.equals("stress_simple")) {
                            c = 6;
                            break;
                        }
                        break;
                    case 98526144:
                        if (widgetName.equals("goals")) {
                            c = 1;
                            break;
                        }
                        break;
                    case 109522647:
                        if (widgetName.equals("sleep")) {
                            c = 5;
                            break;
                        }
                        break;
                    case 109761319:
                        if (widgetName.equals("steps")) {
                            c = 2;
                            break;
                        }
                        break;
                    case 110534465:
                        if (widgetName.equals("today")) {
                            c = 0;
                            break;
                        }
                        break;
                    case 288459765:
                        if (widgetName.equals(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE)) {
                            c = 3;
                            break;
                        }
                        break;
                    case 354953898:
                        if (widgetName.equals("bodyenergy")) {
                            c = '\t';
                            break;
                        }
                        break;
                    case 1209639254:
                        if (widgetName.equals("stress_breakdown")) {
                            c = '\b';
                            break;
                        }
                        break;
                    case 1388169743:
                        if (widgetName.equals("vo2max_cycling")) {
                            c = '\f';
                            break;
                        }
                        break;
                    case 1479304775:
                        if (widgetName.equals("stress_segmented")) {
                            c = 7;
                            break;
                        }
                        break;
                    case 1711524779:
                        if (widgetName.equals("vo2max_running")) {
                            c = 11;
                            break;
                        }
                        break;
                    case 2044911315:
                        if (widgetName.equals("activetime")) {
                            c = 4;
                            break;
                        }
                        break;
                }
                c = 65535;
                switch (c) {
                    case 0:
                        widget = DashboardTodayWidget.newInstance(this.dashboardData);
                        columnSpan = prefs.getBoolean("dashboard_widget_today_2columns", true) ? 2 : 1;
                        break;
                    case 1:
                        widget = DashboardGoalsWidget.newInstance(this.dashboardData);
                        columnSpan = prefs.getBoolean("dashboard_widget_goals_2columns", true) ? 2 : 1;
                        break;
                    case 2:
                        widget = DashboardStepsWidget.newInstance(this.dashboardData);
                        break;
                    case 3:
                        widget = DashboardDistanceWidget.newInstance(this.dashboardData);
                        break;
                    case 4:
                        widget = DashboardActiveTimeWidget.newInstance(this.dashboardData);
                        break;
                    case 5:
                        widget = DashboardSleepWidget.newInstance(this.dashboardData);
                        break;
                    case 6:
                        widget = DashboardStressSimpleWidget.newInstance(this.dashboardData);
                        break;
                    case 7:
                        widget = DashboardStressSegmentedWidget.newInstance(this.dashboardData);
                        break;
                    case '\b':
                        widget = DashboardStressBreakdownWidget.newInstance(this.dashboardData);
                        break;
                    case '\t':
                        widget = DashboardBodyEnergyWidget.newInstance(this.dashboardData);
                        break;
                    case '\n':
                        widget = DashboardHrvWidget.newInstance(this.dashboardData);
                        break;
                    case 11:
                        widget = DashboardVO2MaxRunningWidget.newInstance(this.dashboardData);
                        break;
                    case '\f':
                        widget = DashboardVO2MaxCyclingWidget.newInstance(this.dashboardData);
                        break;
                    case '\r':
                        widget = DashboardVO2MaxAnyWidget.newInstance(this.dashboardData);
                        break;
                    default:
                        LOG.error("Unknown dashboard widget {}", widgetName);
                        continue;
                }
                createWidget(widget, cardsEnabled, columnSpan);
                this.widgetMap.put(widgetName, widget);
            } else {
                widget2.update();
            }
        }
    }

    private void createWidget(AbstractDashboardWidget widgetObj, boolean cardsEnabled, int columnSpan) {
        float scale = requireContext().getResources().getDisplayMetrics().density;
        FragmentContainerView fragment = new FragmentContainerView(requireActivity());
        int fragmentId = View.generateViewId();
        fragment.setId(fragmentId);
        getChildFragmentManager().beginTransaction().replace(fragmentId, widgetObj).commitAllowingStateLoss();
        GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams(GridLayout.spec(Integer.MIN_VALUE, GridLayout.FILL, 1.0f), GridLayout.spec(Integer.MIN_VALUE, columnSpan, GridLayout.FILL, 1.0f));
        layoutParams.width = 0;
        int pixels_8dp = (int) ((8.0f * scale) + 0.5f);
        layoutParams.setMargins(pixels_8dp, pixels_8dp, pixels_8dp, pixels_8dp);
        if (cardsEnabled) {
            MaterialCardView card = new MaterialCardView(requireActivity());
            int pixels_4dp = (int) ((4.0f * scale) + 0.5f);
            card.setRadius(pixels_4dp);
            card.setCardElevation(pixels_4dp);
            card.setContentPadding(pixels_4dp, pixels_4dp, pixels_4dp, pixels_4dp);
            card.setLayoutParams(layoutParams);
            card.addView(fragment);
            this.gridLayout.addView(card);
            return;
        }
        fragment.setLayoutParams(layoutParams);
        this.gridLayout.addView(fragment);
    }

    /* loaded from: classes5.dex */
    public static class DashboardData implements Serializable {
        private float activeMinutesGoalFactor;
        private long activeMinutesTotal;
        private float distanceGoalFactor;
        private float distanceTotalMeters;
        public final List<GeneralizedActivity> generalizedActivities = DesugarCollections.synchronizedList(new ArrayList());
        private final Map<String, Serializable> genericData = new ConcurrentHashMap();
        public int hrIntervalSecs;
        public boolean showAllDevices;
        public Set<String> showDeviceList;
        private float sleepGoalFactor;
        private long sleepTotalMinutes;
        private float stepsGoalFactor;
        private int stepsTotal;
        public int timeFrom;
        public int timeTo;

        public void clear() {
            this.stepsTotal = 0;
            this.stepsGoalFactor = 0.0f;
            this.sleepTotalMinutes = 0L;
            this.sleepGoalFactor = 0.0f;
            this.distanceTotalMeters = 0.0f;
            this.distanceGoalFactor = 0.0f;
            this.activeMinutesTotal = 0L;
            this.activeMinutesGoalFactor = 0.0f;
            this.generalizedActivities.clear();
            this.genericData.clear();
        }

        public boolean isEmpty() {
            return this.stepsTotal == 0 && this.stepsGoalFactor == 0.0f && this.sleepTotalMinutes == 0 && this.sleepGoalFactor == 0.0f && this.distanceTotalMeters == 0.0f && this.distanceGoalFactor == 0.0f && this.activeMinutesTotal == 0 && this.activeMinutesGoalFactor == 0.0f && this.genericData.isEmpty() && this.generalizedActivities.isEmpty();
        }

        public synchronized int getStepsTotal() {
            if (this.stepsTotal == 0) {
                this.stepsTotal = DashboardUtils.getStepsTotal(this);
            }
            return this.stepsTotal;
        }

        public synchronized float getStepsGoalFactor() {
            if (this.stepsGoalFactor == 0.0f) {
                this.stepsGoalFactor = DashboardUtils.getStepsGoalFactor(this);
            }
            return this.stepsGoalFactor;
        }

        public synchronized float getDistanceTotal() {
            if (this.distanceTotalMeters == 0.0f) {
                this.distanceTotalMeters = DashboardUtils.getDistanceTotal(this);
            }
            return this.distanceTotalMeters;
        }

        public synchronized float getDistanceGoalFactor() {
            if (this.distanceGoalFactor == 0.0f) {
                this.distanceGoalFactor = DashboardUtils.getDistanceGoalFactor(this);
            }
            return this.distanceGoalFactor;
        }

        public synchronized long getActiveMinutesTotal() {
            if (this.activeMinutesTotal == 0) {
                this.activeMinutesTotal = DashboardUtils.getActiveMinutesTotal(this);
            }
            return this.activeMinutesTotal;
        }

        public synchronized float getActiveMinutesGoalFactor() {
            if (this.activeMinutesGoalFactor == 0.0f) {
                this.activeMinutesGoalFactor = DashboardUtils.getActiveMinutesGoalFactor(this);
            }
            return this.activeMinutesGoalFactor;
        }

        public synchronized long getSleepMinutesTotal() {
            if (this.sleepTotalMinutes == 0) {
                this.sleepTotalMinutes = DashboardUtils.getSleepMinutesTotal(this);
            }
            return this.sleepTotalMinutes;
        }

        public synchronized float getSleepMinutesGoalFactor() {
            if (this.sleepGoalFactor == 0.0f) {
                this.sleepGoalFactor = DashboardUtils.getSleepMinutesGoalFactor(this);
            }
            return this.sleepGoalFactor;
        }

        public void put(String key, Serializable value) {
            this.genericData.put(key, value);
        }

        public Serializable get(String key) {
            return this.genericData.get(key);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ Serializable lambda$computeIfAbsent$0(Supplier supplier, String absent) {
            return (Serializable) supplier.get();
        }

        public Serializable computeIfAbsent(String key, final Supplier<Serializable> supplier) {
            return (Serializable) Map.EL.computeIfAbsent(this.genericData, key, new Function() { // from class: id.icapps.savera.activities.DashboardFragment$DashboardData$$ExternalSyntheticLambda0
                @Override // java.util.function.Function
                public /* synthetic */ Function andThen(Function function) {
                    return Function$CC.$default$andThen(this, function);
                }

                @Override // java.util.function.Function
                public final Object apply(Object obj) {
                    return DashboardFragment.DashboardData.lambda$computeIfAbsent$0(Supplier.this, (String) obj);
                }

                @Override // java.util.function.Function
                public /* synthetic */ Function compose(Function function) {
                    return Function$CC.$default$compose(this, function);
                }
            });
        }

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
