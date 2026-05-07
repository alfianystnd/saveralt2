package id.icapps.savera.activities;

import android.R;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultCaller;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.MenuProvider;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.C1010R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.discovery.DiscoveryActivityV2;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.RecordedDataTypes;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.GBChangeLog;
import id.icapps.savera.util.Prefs;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class ControlCenterv2 extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, GBActivity {
    public static final String ACTION_REQUEST_LOCATION_PERMISSIONS = "id.icapps.savera.activities.controlcenter.requestlocationpermissions";
    public static final String ACTION_REQUEST_PERMISSIONS = "id.icapps.savera.activities.controlcenter.requestpermissions";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ControlCenterv2.class);
    public static final int MENU_REFRESH_CODE = 1;
    private static PhoneStateListener fakeStateListener;
    private AlertDialog clDialog;
    private FragmentStateAdapter pagerAdapter;
    private SwipeRefreshLayout swipeLayout;
    private ViewPager2 viewPager;
    private boolean isLanguageInvalid = false;
    private boolean isThemeInvalid = false;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.ControlCenterv2.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            String str = (String) Objects.requireNonNull(action);
            switch (str.hashCode()) {
                case -1611344103:
                    if (str.equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -565442869:
                    if (str.equals(GBApplication.ACTION_LANGUAGE_CHANGE)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -314016982:
                    if (str.equals("id.icapps.savera.activities.controlcenter.requestlocationpermissions")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 370938491:
                    if (str.equals(GBApplication.ACTION_QUIT)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 995900178:
                    if (str.equals(GBApplication.ACTION_THEME_CHANGE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1030670441:
                    if (str.equals(DeviceService.ACTION_REALTIME_SAMPLES)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 1816803583:
                    if (str.equals("id.icapps.savera.activities.controlcenter.requestpermissions")) {
                        c = 4;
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
                    ControlCenterv2.this.setLanguage(GBApplication.getLanguage(), true);
                    return;
                case 1:
                    ControlCenterv2.this.isThemeInvalid = true;
                    return;
                case 2:
                    ControlCenterv2.this.finish();
                    return;
                case 3:
                    GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    ControlCenterv2.this.handleRealtimeSample(device, intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                    return;
                case 4:
                    ControlCenterv2.this.checkAndRequestPermissions();
                    return;
                case 5:
                    ControlCenterv2.this.checkAndRequestLocationPermissions();
                    return;
                case 6:
                    GBDevice dev = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    if (dev != null && !dev.isBusy()) {
                        ControlCenterv2.this.swipeLayout.setRefreshing(false);
                        return;
                    }
                    return;
                default:
                    return;
            }
        }
    };
    private boolean pesterWithPermissions = true;
    private final Map<GBDevice, ActivitySample> currentHRSample = new HashMap();
    public ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback() { // from class: id.icapps.savera.activities.ControlCenterv2$$ExternalSyntheticLambda3
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            ControlCenterv2.this.m1102lambda$new$3$idicappssaveraactivitiesControlCenterv2((Map) obj);
        }
    });

    static {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
    }

    public ActivitySample getCurrentHRSample(GBDevice device) {
        return this.currentHRSample.get(device);
    }

    private void setCurrentHRSample(GBDevice device, ActivitySample sample) {
        if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
            this.currentHRSample.put(device, sample);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRealtimeSample(GBDevice device, Serializable extra) {
        if (extra instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) extra;
            setCurrentHRSample(device, sample);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        boolean activityTrackerAvailable;
        AbstractGBActivity.init(this, 1);
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_main);
        Prefs prefs = GBApplication.getPrefs();
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        Iterator<GBDevice> it = devices.iterator();
        while (true) {
            if (!it.hasNext()) {
                activityTrackerAvailable = false;
                break;
            }
            GBDevice dev = it.next();
            if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                activityTrackerAvailable = true;
                break;
            }
        }
        if (savedInstanceState != null && savedInstanceState.getBoolean("cl")) {
            GBChangeLog cl = GBChangeLog.createChangeLog(this);
            try {
                if (cl.hasChanges(false)) {
                    this.clDialog = cl.getMaterialLogDialog();
                } else {
                    this.clDialog = cl.getMaterialFullLogDialog();
                }
                this.clDialog.show();
            } catch (Exception e) {
                C2505GB.toast(getBaseContext(), getString(C1661R.string.error_showing_changelog), 1, 3);
            }
        }
        NavigationView drawerNavigationView = (NavigationView) findViewById(C1661R.id.nav_view);
        drawerNavigationView.setNavigationItemSelectedListener(this);
        final BottomNavigationView navigationView = (BottomNavigationView) findViewById(C1661R.id.bottom_nav_bar);
        if (activityTrackerAvailable && prefs.getBoolean("display_bottom_navigation_bar", true)) {
            navigationView.setVisibility(0);
        } else {
            navigationView.setVisibility(8);
        }
        navigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() { // from class: id.icapps.savera.activities.ControlCenterv2$$ExternalSyntheticLambda0
            @Override // com.google.android.material.navigation.NavigationBarView.OnItemSelectedListener
            public final boolean onNavigationItemSelected(MenuItem menuItem) {
                return ControlCenterv2.this.m1103lambda$onCreate$0$idicappssaveraactivitiesControlCenterv2(menuItem);
            }
        });
        MaterialToolbar toolbar = (MaterialToolbar) findViewById(C1661R.id.toolbar);
        setSupportActionBar(toolbar);
        DrawerLayout drawer = (DrawerLayout) findViewById(C1661R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, C1661R.string.controlcenter_navigation_drawer_open, C1661R.string.controlcenter_navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();
        if (GBApplication.areDynamicColorsEnabled()) {
            TypedValue typedValue = new TypedValue();
            Resources.Theme theme = getTheme();
            theme.resolveAttribute(C1010R.attr.colorSurface, typedValue, true);
            int toolbarBackground = typedValue.data;
            toolbar.setBackgroundColor(toolbarBackground);
        } else {
            toolbar.setBackgroundColor(getResources().getColor(C1661R.color.primarydark_light));
            toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        }
        this.viewPager = (ViewPager2) findViewById(C1661R.id.dashboard_viewpager);
        this.pagerAdapter = new MainFragmentsPagerAdapter(this);
        this.viewPager.setAdapter(this.pagerAdapter);
        if (!prefs.getBoolean("dashboard_as_default_view", true) || !activityTrackerAvailable) {
            this.viewPager.setCurrentItem(1, false);
            navigationView.getMenu().getItem(1).setChecked(true);
        }
        this.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: id.icapps.savera.activities.ControlCenterv2.2
            private MenuProvider existingMenuProvider = null;

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(int position) {
                navigationView.getMenu().getItem(position).setChecked(true);
                if (this.existingMenuProvider != null) {
                    ControlCenterv2.this.removeMenuProvider(this.existingMenuProvider);
                }
                ActivityResultCaller findFragmentByTag = ControlCenterv2.this.getSupportFragmentManager().findFragmentByTag("f" + position);
                if (findFragmentByTag instanceof MenuProvider) {
                    this.existingMenuProvider = (MenuProvider) findFragmentByTag;
                    ControlCenterv2.this.addMenuProvider(this.existingMenuProvider);
                }
            }
        });
        this.viewPager.getChildAt(0).setOnTouchListener(new View.OnTouchListener() { // from class: id.icapps.savera.activities.ControlCenterv2$$ExternalSyntheticLambda1
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return ControlCenterv2.this.m1104lambda$onCreate$1$idicappssaveraactivitiesControlCenterv2(view, motionEvent);
            }
        });
        this.swipeLayout = (SwipeRefreshLayout) findViewById(C1661R.id.dashboard_swipe_layout);
        this.swipeLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() { // from class: id.icapps.savera.activities.ControlCenterv2$$ExternalSyntheticLambda2
            @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
            public final void onRefresh() {
                ControlCenterv2.this.m1105lambda$onCreate$2$idicappssaveraactivitiesControlCenterv2();
            }
        });
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_LANGUAGE_CHANGE);
        filterLocal.addAction(GBApplication.ACTION_THEME_CHANGE);
        filterLocal.addAction(GBApplication.ACTION_QUIT);
        filterLocal.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        filterLocal.addAction("id.icapps.savera.activities.controlcenter.requestpermissions");
        filterLocal.addAction("id.icapps.savera.activities.controlcenter.requestlocationpermissions");
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        this.pesterWithPermissions = prefs.getBoolean("permission_pestering", true);
        boolean shouldPromptPermissionsAtStartup = this.pesterWithPermissions && !prefs.getBoolean("startup_permission_prompt_done", false);
        if (shouldPromptPermissionsAtStartup) {
            prefs.getPreferences().edit().putBoolean("startup_permission_prompt_done", true).apply();
        }
        boolean displayPermissionDialog = !prefs.getBoolean("permission_dialog_displayed", false);
        prefs.getPreferences().edit().putBoolean("permission_dialog_displayed", true).apply();
        Set<String> set = NotificationManagerCompat.getEnabledListenerPackages(this);
        if (shouldPromptPermissionsAtStartup && !set.contains(getPackageName())) {
            DialogFragment dialog = new NotifyListenerPermissionsDialogFragment();
            dialog.show(getSupportFragmentManager(), "NotifyListenerPermissionsDialogFragment");
        }
        if (Build.VERSION.SDK_INT >= 23) {
            if (shouldPromptPermissionsAtStartup && !((NotificationManager) getSystemService("notification")).isNotificationPolicyAccessGranted()) {
                DialogFragment dialog2 = new NotifyPolicyPermissionsDialogFragment();
                dialog2.show(getSupportFragmentManager(), "NotifyPolicyPermissionsDialogFragment");
            }
            if (!Settings.canDrawOverlays(getApplicationContext()) && shouldPromptPermissionsAtStartup) {
                DialogFragment dialog3 = new DisplayOverOthersPermissionsDialogFragment();
                dialog3.show(getSupportFragmentManager(), "DisplayOverOthersPermissionsDialogFragment");
            }
            if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_BACKGROUND_LOCATION") == -1 && shouldPromptPermissionsAtStartup) {
                DialogFragment dialog4 = new LocationPermissionsDialogFragment();
                dialog4.show(getSupportFragmentManager(), "LocationPermissionsDialogFragment");
            }
            if (getWantedPermissions().isEmpty()) {
                displayPermissionDialog = false;
            }
            if (displayPermissionDialog && shouldPromptPermissionsAtStartup) {
                DialogFragment dialog5 = new PermissionsDialogFragment();
                dialog5.show(getSupportFragmentManager(), "PermissionsDialogFragment");
            } else if (shouldPromptPermissionsAtStartup) {
                checkAndRequestPermissions();
            }
        }
        GBChangeLog cl2 = GBChangeLog.createChangeLog(this);
        boolean showChangelog = prefs.getBoolean("show_changelog", true);
        if (showChangelog && cl2.isFirstRun() && cl2.hasChanges(cl2.isFirstRunEver())) {
            try {
                cl2.getMaterialLogDialog().show();
            } catch (Exception e2) {
                C2505GB.toast(this, getString(C1661R.string.error_showing_changelog), 1, 3);
            }
        }
        GBApplication.deviceService().requestDeviceInfo();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-ControlCenterv2, reason: not valid java name */
    public /* synthetic */ boolean m1103lambda$onCreate$0$idicappssaveraactivitiesControlCenterv2(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == C1661R.id.bottom_nav_dashboard) {
            this.viewPager.setCurrentItem(0, true);
        } else if (itemId == C1661R.id.bottom_nav_devices) {
            this.viewPager.setCurrentItem(1, true);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-ControlCenterv2, reason: not valid java name */
    public /* synthetic */ boolean m1104lambda$onCreate$1$idicappssaveraactivitiesControlCenterv2(View v, MotionEvent event) {
        if (event.getAction() == 2) {
            this.swipeLayout.setEnabled(false);
        } else {
            this.swipeLayout.setEnabled(true);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-ControlCenterv2, reason: not valid java name */
    public /* synthetic */ void m1105lambda$onCreate$2$idicappssaveraactivitiesControlCenterv2() {
        GBApplication.deviceService().onFetchRecordedData(RecordedDataTypes.TYPE_SYNC);
        List<GBDevice> devices1 = GBApplication.app().getDeviceManager().getDevices();
        for (GBDevice dev : devices1) {
            if (dev.getDeviceCoordinator().supportsActivityTracking() && dev.isInitialized()) {
                return;
            }
        }
        this.swipeLayout.setRefreshing(false);
        C2505GB.toast(getString(C1661R.string.info_no_devices_connected), 1, 2);
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        if (this.clDialog != null) {
            outState.putBoolean("cl", this.clDialog.isShowing());
        }
        super.onSaveInstanceState(outState);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        handleShortcut(getIntent());
        if (this.isLanguageInvalid || this.isThemeInvalid) {
            this.isLanguageInvalid = false;
            this.isThemeInvalid = false;
            recreate();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    @Override // com.google.android.material.navigation.NavigationView.OnNavigationItemSelectedListener
    public boolean onNavigationItemSelected(MenuItem item) {
        DrawerLayout drawer = (DrawerLayout) findViewById(C1661R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        int itemId = item.getItemId();
        if (itemId == C1661R.id.action_settings) {
            Intent settingsIntent = new Intent(this, (Class<?>) SettingsActivity.class);
            startActivityForResult(settingsIntent, 1);
            return false;
        }
        if (itemId == C1661R.id.action_debug) {
            Intent debugIntent = new Intent(this, (Class<?>) DebugActivity.class);
            startActivity(debugIntent);
            return false;
        }
        if (itemId == C1661R.id.action_data_management) {
            Intent dbIntent = new Intent(this, (Class<?>) DataManagementActivity.class);
            startActivity(dbIntent);
            return false;
        }
        if (itemId == C1661R.id.device_action_discover) {
            launchDiscoveryActivity();
            return false;
        }
        if (itemId == C1661R.id.action_quit) {
            GBApplication.quit();
            return false;
        }
        if (itemId == C1661R.id.donation_link) {
            Intent i = new Intent("android.intent.action.VIEW", Uri.parse("https://liberapay.com/Gadgetbridge"));
            i.setFlags(268468224);
            startActivity(i);
            return false;
        }
        if (itemId == C1661R.id.external_changelog) {
            GBChangeLog cl = GBChangeLog.createChangeLog(this);
            try {
                if (cl.hasChanges(false)) {
                    this.clDialog = cl.getMaterialLogDialog();
                } else {
                    this.clDialog = cl.getMaterialFullLogDialog();
                }
                this.clDialog.show();
            } catch (Exception e) {
                C2505GB.toast(getBaseContext(), getString(C1661R.string.error_showing_changelog), 1, 3);
            }
            return false;
        }
        if (itemId != C1661R.id.about) {
            return false;
        }
        Intent aboutIntent = new Intent(this, (Class<?>) AboutActivity.class);
        startActivity(aboutIntent);
        return false;
    }

    private void launchDiscoveryActivity() {
        startActivity(new Intent(this, (Class<?>) DiscoveryActivityV2.class));
    }

    private void handleShortcut(Intent intent) {
        String btDeviceAddress;
        GBDevice candidate;
        if (DeviceService.ACTION_CONNECT.equals(intent.getAction()) && (btDeviceAddress = intent.getStringExtra(GBDevice.EXTRA_DEVICE)) != null && (candidate = DeviceHelper.getInstance().findAvailableDevice(btDeviceAddress, this)) != null && !candidate.isConnected()) {
            GBApplication.deviceService(candidate).connect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAndRequestLocationPermissions() {
        if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_BACKGROUND_LOCATION") != 0) {
            LOG.error("No permission to access background location!");
            C2505GB.toast(getString(C1661R.string.error_no_location_access), 0, 3);
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_BACKGROUND_LOCATION"}, 0);
        }
    }

    private List<String> getWantedPermissions() {
        List<String> wantedPermissions = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, "android.permission.BLUETOOTH") == -1) {
            wantedPermissions.add("android.permission.BLUETOOTH");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.BLUETOOTH_ADMIN") == -1) {
            wantedPermissions.add("android.permission.BLUETOOTH_ADMIN");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_CONTACTS") == -1) {
            wantedPermissions.add("android.permission.READ_CONTACTS");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.CALL_PHONE") == -1) {
            wantedPermissions.add("android.permission.CALL_PHONE");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_CALL_LOG") == -1) {
            wantedPermissions.add("android.permission.READ_CALL_LOG");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_PHONE_STATE") == -1) {
            wantedPermissions.add("android.permission.READ_PHONE_STATE");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.PROCESS_OUTGOING_CALLS") == -1) {
            wantedPermissions.add("android.permission.PROCESS_OUTGOING_CALLS");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.RECEIVE_SMS") == -1) {
            wantedPermissions.add("android.permission.RECEIVE_SMS");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_SMS") == -1) {
            wantedPermissions.add("android.permission.READ_SMS");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.SEND_SMS") == -1) {
            wantedPermissions.add("android.permission.SEND_SMS");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_EXTERNAL_STORAGE") == -1) {
            wantedPermissions.add("android.permission.READ_EXTERNAL_STORAGE");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.READ_CALENDAR") == -1) {
            wantedPermissions.add("android.permission.READ_CALENDAR");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == -1) {
            wantedPermissions.add("android.permission.ACCESS_FINE_LOCATION");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == -1) {
            wantedPermissions.add("android.permission.ACCESS_COARSE_LOCATION");
        }
        try {
            if (ContextCompat.checkSelfPermission(this, "android.permission.MEDIA_CONTENT_CONTROL") == -1) {
                wantedPermissions.add("android.permission.MEDIA_CONTENT_CONTROL");
            }
        } catch (Exception e) {
        }
        if (Build.VERSION.SDK_INT >= 26 && this.pesterWithPermissions && ContextCompat.checkSelfPermission(this, "android.permission.ANSWER_PHONE_CALLS") == -1) {
            wantedPermissions.add("android.permission.ANSWER_PHONE_CALLS");
        }
        if (Build.VERSION.SDK_INT >= 29 && Build.VERSION.SDK_INT <= 31) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_BACKGROUND_LOCATION") == -1) {
                wantedPermissions.add("android.permission.ACCESS_BACKGROUND_LOCATION");
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") == -1) {
                wantedPermissions.add("android.permission.ACCESS_FINE_LOCATION");
            }
        }
        if (Build.VERSION.SDK_INT >= 30 && ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.QUERY_ALL_PACKAGES") == -1) {
            wantedPermissions.add("android.permission.QUERY_ALL_PACKAGES");
        }
        if (Build.VERSION.SDK_INT >= 31) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_SCAN") == -1) {
                wantedPermissions.add("android.permission.BLUETOOTH_SCAN");
            }
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.BLUETOOTH_CONNECT") == -1) {
                wantedPermissions.add("android.permission.BLUETOOTH_CONNECT");
            }
        }
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(getApplicationContext(), "android.permission.POST_NOTIFICATIONS") == -1) {
            wantedPermissions.add("android.permission.POST_NOTIFICATIONS");
        }
        return wantedPermissions;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAndRequestPermissions() {
        List<String> wantedPermissions = getWantedPermissions();
        if (!wantedPermissions.isEmpty()) {
            Prefs prefs = GBApplication.getPrefs();
            if (!prefs.getBoolean("permissions_asked", false)) {
                prefs.getPreferences().edit().putBoolean("permissions_asked", true).apply();
            } else {
                Set<String> shouldNotAsk = new HashSet<>();
                for (String wantedPermission : wantedPermissions) {
                    if (!shouldShowRequestPermissionRationale(wantedPermission)) {
                        shouldNotAsk.add(wantedPermission);
                    }
                }
                wantedPermissions.removeAll(shouldNotAsk);
            }
            if (!wantedPermissions.isEmpty()) {
                C2505GB.toast(this, getString(C1661R.string.permission_granting_mandatory), 1, 3);
                if (Build.VERSION.SDK_INT < 31) {
                    ActivityCompat.requestPermissions(this, (String[]) wantedPermissions.toArray(new String[0]), 0);
                } else {
                    this.requestMultiplePermissionsLauncher.launch((String[]) wantedPermissions.toArray(new String[0]));
                }
            }
        }
        if (Build.VERSION.SDK_INT < 31 && fakeStateListener == null) {
            fakeStateListener = new PhoneStateListener();
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService("phone");
            telephonyManager.listen(fakeStateListener, 32);
            telephonyManager.listen(fakeStateListener, 0);
        }
    }

    @Override // id.icapps.savera.activities.GBActivity
    public void setLanguage(Locale language, boolean invalidateLanguage) {
        if (invalidateLanguage) {
            this.isLanguageInvalid = true;
        }
        AndroidUtils.setLanguage(this, language);
    }

    /* loaded from: classes5.dex */
    public static class NotifyPolicyPermissionsDialogFragment extends DialogFragment {
        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
            final Context context = getContext();
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_notification_policy_access, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.NotifyPolicyPermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    try {
                        NotifyPolicyPermissionsDialogFragment.this.startActivity(new Intent("android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS"));
                    } catch (ActivityNotFoundException e) {
                        C2505GB.toast(context, "'Notification Policy' activity not found", 1, 3);
                    }
                }
            });
            return builder.create();
        }
    }

    /* loaded from: classes5.dex */
    public static class NotifyListenerPermissionsDialogFragment extends DialogFragment {
        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
            final Context context = getContext();
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_notification_listener, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.NotifyListenerPermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    try {
                        NotifyListenerPermissionsDialogFragment.this.startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                    } catch (ActivityNotFoundException e) {
                        C2505GB.toast(context, "'Notification Listener Settings' activity not found", 1, 3);
                    }
                }
            });
            return builder.create();
        }
    }

    /* loaded from: classes5.dex */
    public static class DisplayOverOthersPermissionsDialogFragment extends DialogFragment {
        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
            Context context = getContext();
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_display_over_other_apps, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.DisplayOverOthersPermissionsDialogFragment.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    Intent enableIntent = new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                    DisplayOverOthersPermissionsDialogFragment.this.startActivity(enableIntent);
                }
            }).setNegativeButton(C1661R.string.dismiss, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.DisplayOverOthersPermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                }
            });
            return builder.create();
        }
    }

    /* loaded from: classes5.dex */
    public static class LocationPermissionsDialogFragment extends DialogFragment {
        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
            Context context = getContext();
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_location, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.LocationPermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    Intent intent = new Intent("id.icapps.savera.activities.controlcenter.requestlocationpermissions");
                    LocalBroadcastManager.getInstance(LocationPermissionsDialogFragment.this.getContext()).sendBroadcast(intent);
                }
            });
            return builder.create();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$3$id-icapps-savera-activities-ControlCenterv2, reason: not valid java name */
    public /* synthetic */ void m1102lambda$new$3$idicappssaveraactivitiesControlCenterv2(Map isGranted) {
        if (!isGranted.containsValue(true)) {
            C2505GB.toast(this, getString(C1661R.string.permission_granting_mandatory), 1, 3);
        }
    }

    /* loaded from: classes5.dex */
    public static class PermissionsDialogFragment extends DialogFragment {
        @Override // androidx.fragment.app.DialogFragment
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getActivity());
            Context context = getContext();
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_request, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ControlCenterv2.PermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    Intent intent = new Intent("id.icapps.savera.activities.controlcenter.requestpermissions");
                    LocalBroadcastManager.getInstance(PermissionsDialogFragment.this.getContext()).sendBroadcast(intent);
                }
            });
            return builder.create();
        }
    }

    /* loaded from: classes5.dex */
    private class MainFragmentsPagerAdapter extends FragmentStateAdapter {
        public MainFragmentsPagerAdapter(FragmentActivity fa) {
            super(fa);
        }

        @Override // androidx.viewpager2.adapter.FragmentStateAdapter
        public Fragment createFragment(int position) {
            if (position == 0) {
                return new DashboardFragment();
            }
            return new DevicesFragment();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return 2;
        }
    }
}
