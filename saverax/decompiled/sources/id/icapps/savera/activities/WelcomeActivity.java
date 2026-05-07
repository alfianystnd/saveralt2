package id.icapps.savera.activities;

import android.app.Dialog;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.DialogFragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.Prefs;
import java.io.Serializable;
import java.util.ArrayList;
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
public class WelcomeActivity extends AppCompatActivity implements GBActivity {
    public static final String ACTION_REQUEST_LOCATION_PERMISSIONS = "id.icapps.savera.activities.controlcenter.requestlocationpermissions";
    public static final String ACTION_REQUEST_PERMISSIONS = "id.icapps.savera.activities.controlcenter.requestpermissions";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WelcomeActivity.class);
    private static PhoneStateListener fakeStateListener;
    private ActivitySample currentHRSample;
    private LocalStorage localStorage;
    private TextView textVersion;
    private boolean isLanguageInvalid = false;
    private boolean isThemeInvalid = false;
    private boolean activityTrackerAvailable = false;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.WelcomeActivity.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            String str = (String) Objects.requireNonNull(action);
            switch (str.hashCode()) {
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
                    WelcomeActivity.this.setLanguage(GBApplication.getLanguage(), true);
                    return;
                case 1:
                    WelcomeActivity.this.isThemeInvalid = true;
                    return;
                case 2:
                    WelcomeActivity.this.finish();
                    return;
                case 3:
                    WelcomeActivity.this.handleRealtimeSample(intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                    return;
                case 4:
                    WelcomeActivity.this.checkAndRequestPermissions();
                    return;
                case 5:
                    WelcomeActivity.this.checkAndRequestLocationPermissions();
                    return;
                default:
                    return;
            }
        }
    };
    private boolean pesterWithPermissions = true;
    public ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback() { // from class: id.icapps.savera.activities.WelcomeActivity$$ExternalSyntheticLambda1
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            WelcomeActivity.this.m1171lambda$new$1$idicappssaveraactivitiesWelcomeActivity((Map) obj);
        }
    });

    static {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
    }

    public ActivitySample getCurrentHRSample() {
        return this.currentHRSample;
    }

    private void setCurrentHRSample(ActivitySample sample) {
        if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
            this.currentHRSample = sample;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRealtimeSample(Serializable extra) {
        if (extra instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) extra;
            setCurrentHRSample(sample);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        AbstractGBActivity.init(this, 1);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(C1661R.layout.activity_welcome);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);
        this.localStorage = new LocalStorage(this);
        this.activityTrackerAvailable = false;
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getDevices();
        Iterator<GBDevice> it = devices.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            GBDevice dev = it.next();
            if (dev.getDeviceCoordinator().supportsActivityTracking()) {
                this.activityTrackerAvailable = true;
                break;
            }
        }
        this.textVersion = (TextView) findViewById(C1661R.id.textVersion);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_LANGUAGE_CHANGE);
        filterLocal.addAction(GBApplication.ACTION_THEME_CHANGE);
        filterLocal.addAction(GBApplication.ACTION_QUIT);
        filterLocal.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        filterLocal.addAction("id.icapps.savera.activities.controlcenter.requestpermissions");
        filterLocal.addAction("id.icapps.savera.activities.controlcenter.requestlocationpermissions");
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        Prefs prefs = GBApplication.getPrefs();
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
        GBApplication.deviceService().requestDeviceInfo();
        Button btnStart = (Button) findViewById(C1661R.id.btnStart);
        btnStart.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WelcomeActivity.this.m1172lambda$onCreate$0$idicappssaveraactivitiesWelcomeActivity(view);
            }
        });
        PackageManager manager = getPackageManager();
        try {
            PackageInfo info = manager.getPackageInfo(getPackageName(), 1);
            this.textVersion.setText("Versi " + info.versionName);
            this.localStorage.setVersion(info.versionName + " (Android)");
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-WelcomeActivity, reason: not valid java name */
    public /* synthetic */ void m1172lambda$onCreate$0$idicappssaveraactivitiesWelcomeActivity(View view) {
        if (this.localStorage.getToken().isEmpty()) {
            Intent intent = new Intent(this, (Class<?>) LoginActivity.class);
            startActivity(intent);
        } else {
            Intent intent2 = new Intent(this, (Class<?>) HomeActivity.class);
            startActivity(intent2);
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        handleShortcut(getIntent());
        if (this.isLanguageInvalid || this.isThemeInvalid) {
            this.isLanguageInvalid = false;
            this.isThemeInvalid = false;
            recreate();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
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
        if (ContextCompat.checkSelfPermission(this, "android.permission.WRITE_EXTERNAL_STORAGE") == -1) {
            wantedPermissions.add("android.permission.WRITE_EXTERNAL_STORAGE");
        }
        if (ContextCompat.checkSelfPermission(this, "android.permission.CAMERA") == -1) {
            wantedPermissions.add("android.permission.CAMERA");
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
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_notification_policy_access, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.NotifyPolicyPermissionsDialogFragment.1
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
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_notification_listener, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.NotifyListenerPermissionsDialogFragment.1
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
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_display_over_other_apps, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.DisplayOverOthersPermissionsDialogFragment.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    Intent enableIntent = new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                    DisplayOverOthersPermissionsDialogFragment.this.startActivity(enableIntent);
                }
            }).setNegativeButton(C1661R.string.dismiss, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.DisplayOverOthersPermissionsDialogFragment.1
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
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_location, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.LocationPermissionsDialogFragment.1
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
    /* renamed from: lambda$new$1$id-icapps-savera-activities-WelcomeActivity, reason: not valid java name */
    public /* synthetic */ void m1171lambda$new$1$idicappssaveraactivitiesWelcomeActivity(Map isGranted) {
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
            builder.setMessage((CharSequence) context.getString(C1661R.string.permission_request, getContext().getString(C1661R.string.app_name), getContext().getString(C1661R.string.f362ok))).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WelcomeActivity.PermissionsDialogFragment.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id2) {
                    Intent intent = new Intent("id.icapps.savera.activities.controlcenter.requestpermissions");
                    LocalBroadcastManager.getInstance(PermissionsDialogFragment.this.getContext()).sendBroadcast(intent);
                }
            });
            return builder.create();
        }
    }
}
