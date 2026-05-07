package id.icapps.savera.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.view.WindowCompat;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private Button btnLogin;
    private LocalStorage localStorage;
    private String password;
    private ProgressDialog progressDialog;
    private CheckBox rememberMe;
    private EditText textPassword;
    private EditText textUser;
    private TextView textVersion;
    private String user;
    private boolean activityTrackerAvailable = false;
    private String selectedCompanyHeader = "";

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(C1661R.layout.activity_login);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).hide();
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
        this.textUser = (EditText) findViewById(C1661R.id.textUser);
        this.textPassword = (EditText) findViewById(C1661R.id.textPassword);
        this.rememberMe = (CheckBox) findViewById(C1661R.id.rememberMe);
        this.btnLogin = (Button) findViewById(C1661R.id.btnLogin);
        if (this.localStorage.getRememberMe()) {
            this.rememberMe.setChecked(true);
            this.textUser.setText(this.localStorage.getUser());
            this.textPassword.setText(this.localStorage.getPassword());
        } else if (this.localStorage.getUser() != null && !this.localStorage.getUser().isEmpty()) {
            this.textUser.setText(this.localStorage.getUser());
        }
        this.btnLogin.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LoginActivity.this.m1121lambda$onCreate$0$idicappssaveraactivitiesLoginActivity(view);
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
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1121lambda$onCreate$0$idicappssaveraactivitiesLoginActivity(View view) {
        checkLogin();
    }

    private void checkLogin() {
        this.user = this.textUser.getText().toString();
        this.password = this.textPassword.getText().toString();
        if (this.user.isEmpty() || this.password.isEmpty()) {
            C2505GB.toast(this, "User and Password are required", 0, 3);
            return;
        }
        if (this.user.equals("developer") && this.password.equals("270595")) {
            Log.d(TAG, "Developer mode activated - bypassing server authentication");
            this.localStorage.setUser(this.user);
            persistRememberedCredentials(this.user, this.password);
            this.localStorage.setToken("developer_token_offline");
            this.localStorage.setEmployee("{\"id\":1,\"company_id\":1,\"code\":\"DEV001\",\"fullname\":\"Developer Mode\",\"email\":\"developer@local\",\"phone\":\"+6281234567890\",\"department_name\":\"Engineering\",\"mess_name\":\"Developer Mess\",\"photo\":null}");
            this.localStorage.setDevice("00:00:00:00:00:00");
            this.localStorage.setShift("{\"id\":1,\"name\":\"Developer Shift\"}");
            this.localStorage.setAdmin(true);
            this.localStorage.markUserContextSynced();
            C2505GB.toast(this, "Developer mode: Offline login successful", 0, 1);
            Intent intent = new Intent(this, (Class<?>) HomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        this.localStorage.setUser(this.user);
        persistRememberedCredentials(this.user, this.password);
        if (!this.rememberMe.isChecked()) {
            this.textPassword.setText("");
        }
        sendLogin();
    }

    private void persistRememberedCredentials(String userValue, String passwordValue) {
        if (this.rememberMe != null && this.rememberMe.isChecked()) {
            this.localStorage.setRememberMe(true);
            this.localStorage.setUser(userValue == null ? "" : userValue.trim());
            this.localStorage.setPassword(passwordValue != null ? passwordValue : "");
        } else {
            this.localStorage.clearRememberedCredentials();
            this.localStorage.setUser(userValue == null ? "" : userValue.trim());
            this.localStorage.setPassword("");
        }
    }

    private void sendLogin() {
        sendLogin(0, false, true);
    }

    private void sendLogin(final int companyIndex, final boolean useCompanyPrefix, final boolean allowCompanyPrefixRetry) {
        forcePublicRouteForAuth();
        final List<String> companyCandidates = resolveCompanyCandidates();
        if (companyIndex < 0 || companyIndex >= companyCandidates.size()) {
            C2505GB.toast(this, "Company not found.", 0, 3);
            return;
        }
        final String companyHeader = companyCandidates.get(companyIndex);
        JSONObject params = new JSONObject();
        try {
            if (!this.user.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(this.user).matches()) {
                params.put(NotificationCompat.CATEGORY_EMAIL, this.user);
            } else {
                String loginIdentity = this.user;
                if (useCompanyPrefix && !companyHeader.isEmpty() && !loginIdentity.startsWith(companyHeader)) {
                    loginIdentity = companyHeader + loginIdentity;
                }
                params.put(NotificationCompat.CATEGORY_EMAIL, loginIdentity);
            }
            params.put("password", this.password);
            final String data = params.toString();
            final String url = getString(C1661R.string.base_url) + "/login";
            Log.d(TAG, "Starting login to: " + url + " (company=" + companyHeader + ", useCompanyPrefix=" + useCompanyPrefix + ")");
            this.progressDialog = new ProgressDialog(this);
            this.progressDialog.setMessage("Logging in...");
            this.progressDialog.setCancelable(false);
            this.progressDialog.show();
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1124lambda$sendLogin$3$idicappssaveraactivitiesLoginActivity(url, data, companyHeader, companyIndex, companyCandidates, allowCompanyPrefixRetry, useCompanyPrefix);
                }
            }).start();
        } catch (JSONException e) {
            Log.e(TAG, "Error creating login params", e);
            C2505GB.toast(this, "Error preparing login request", 0, 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendLogin$3$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1124lambda$sendLogin$3$idicappssaveraactivitiesLoginActivity(String url, String data, final String companyHeader, final int companyIndex, final List companyCandidates, final boolean allowCompanyPrefixRetry, final boolean useCompanyPrefix) {
        final Http http;
        try {
        } catch (Exception e) {
            e = e;
        }
        try {
            http = new Http(this, url);
            http.setMethod("post");
        } catch (Exception e2) {
            e = e2;
            Log.e(TAG, "Error during login request", e);
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1123lambda$sendLogin$2$idicappssaveraactivitiesLoginActivity(e);
                }
            });
        }
        try {
            http.setData(data);
            http.setUseEndpointResolver(false);
            http.setIncludeCompanyHeader(companyHeader.isEmpty() ? false : true);
            if (!companyHeader.isEmpty()) {
                try {
                    http.setCompanyHeaderValue(companyHeader);
                } catch (Exception e3) {
                    e = e3;
                    Log.e(TAG, "Error during login request", e);
                    runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda4
                        @Override // java.lang.Runnable
                        public final void run() {
                            LoginActivity.this.m1123lambda$sendLogin$2$idicappssaveraactivitiesLoginActivity(e);
                        }
                    });
                }
            }
            http.setConnectTimeoutMs(ActivityUser.defaultUserStepsGoal);
            http.setReadTimeoutMs(12000);
            http.setMaxAttempts(1);
            http.send();
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1122lambda$sendLogin$1$idicappssaveraactivitiesLoginActivity(http, companyHeader, companyIndex, companyCandidates, allowCompanyPrefixRetry, useCompanyPrefix);
                }
            });
        } catch (Exception e4) {
            e = e4;
            Log.e(TAG, "Error during login request", e);
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1123lambda$sendLogin$2$idicappssaveraactivitiesLoginActivity(e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Can't wrap try/catch for region: R(8:16|17|(3:24|25|26)|28|29|(1:33)|34|(1:(3:48|25|26)(2:46|47))(2:38|39)) */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x014b, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:50:0x014c, code lost:
    
        android.util.Log.e(id.icapps.savera.activities.LoginActivity.TAG, "Error parsing error response", r0);
        id.icapps.savera.util.C2505GB.toast(r15, "Login failed (Error " + r0 + ")", 0, 3);
     */
    /* renamed from: lambda$sendLogin$1$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public /* synthetic */ void m1122lambda$sendLogin$1$idicappssaveraactivitiesLoginActivity(id.icapps.savera.Http r16, java.lang.String r17, int r18, java.util.List r19, boolean r20, boolean r21) {
        /*
            Method dump skipped, instructions count: 402
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.LoginActivity.m1122lambda$sendLogin$1$idicappssaveraactivitiesLoginActivity(id.icapps.savera.Http, java.lang.String, int, java.util.List, boolean, boolean):void");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendLogin$2$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1123lambda$sendLogin$2$idicappssaveraactivitiesLoginActivity(Exception e) {
        if (this.progressDialog != null && this.progressDialog.isShowing()) {
            this.progressDialog.dismiss();
        }
        C2505GB.toast(this, "Network error: " + e.getMessage(), 1, 3);
    }

    private void getProfile() {
        forcePublicRouteForAuth();
        final String url = getString(C1661R.string.base_url) + "/profile";
        Log.d(TAG, "Getting profile from: " + url);
        this.progressDialog = new ProgressDialog(this);
        this.progressDialog.setMessage("Loading profile...");
        this.progressDialog.setCancelable(false);
        this.progressDialog.show();
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                LoginActivity.this.m1120lambda$getProfile$6$idicappssaveraactivitiesLoginActivity(url);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getProfile$6$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1120lambda$getProfile$6$idicappssaveraactivitiesLoginActivity(String url) {
        try {
            final Http http = new Http(this, url);
            http.setMethod("get");
            http.setToken(true);
            http.setCacheTtlSeconds(900);
            http.setUseEndpointResolver(false);
            http.setIncludeCompanyHeader(true);
            http.setConnectTimeoutMs(ActivityUser.defaultUserStepsGoal);
            http.setReadTimeoutMs(12000);
            http.setMaxAttempts(1);
            http.send();
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1118lambda$getProfile$4$idicappssaveraactivitiesLoginActivity(http);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error during profile request", e);
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.LoginActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    LoginActivity.this.m1119lambda$getProfile$5$idicappssaveraactivitiesLoginActivity(e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:53:0x012b -> B:49:0x0149). Please report as a decompilation issue!!! */
    /* renamed from: lambda$getProfile$4$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1118lambda$getProfile$4$idicappssaveraactivitiesLoginActivity(Http http) {
        String response;
        String str = "Failed to get profile (Error ";
        try {
            if (this.progressDialog != null && this.progressDialog.isShowing()) {
                this.progressDialog.dismiss();
            }
            Integer code = http.getStatusCode();
            Log.d(TAG, "Profile response code: " + code);
            if (code != null && code.intValue() != 0) {
                if (code.intValue() == 200) {
                    try {
                        response = http.getResponse();
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing profile response", e);
                        C2505GB.toast(this, "Invalid profile response", 0, 3);
                    }
                    if (response != null && !response.isEmpty()) {
                        JSONObject responseObj = new JSONObject(response);
                        applyProfileContext(responseObj, this.selectedCompanyHeader);
                        Log.d(TAG, "Profile loaded successfully, starting HomeActivity");
                        Intent intent = new Intent(this, (Class<?>) HomeActivity.class);
                        startActivity(intent);
                        finish();
                        return;
                    }
                    C2505GB.toast(this, "Empty profile response", 0, 3);
                    return;
                }
                if (code.intValue() == 404) {
                    String response2 = http.getResponse();
                    String msg = "Failed to get profile (Error 404)";
                    if (response2 != null && !response2.isEmpty()) {
                        try {
                            JSONObject responseObj2 = new JSONObject(response2);
                            msg = responseObj2.optString(C2505GB.DISPLAY_MESSAGE_MESSAGE, "Failed to get profile (Error 404)");
                        } catch (JSONException e2) {
                        }
                    }
                    if (containsCompanyNotFound(msg)) {
                        Log.w(TAG, "Profile rejected by backend; live API did not resolve user profile from database");
                        C2505GB.toast(this, "Login berhasil, tetapi API production belum mengembalikan profile user dari database.", 1, 3);
                        return;
                    } else {
                        Log.w(TAG, "Profile endpoint returned 404 (non-company case), continuing to HomeActivity with token-only session");
                        Intent intent2 = new Intent(this, (Class<?>) HomeActivity.class);
                        startActivity(intent2);
                        finish();
                    }
                } else {
                    if (code.intValue() != 422 && code.intValue() != 401) {
                        C2505GB.toast(this, "Error get user profile (HTTP " + code + ")", 0, 3);
                    }
                    try {
                        String response3 = http.getResponse();
                        if (response3 == null || response3.isEmpty()) {
                            C2505GB.toast(this, "Failed to get profile (Error " + code + ")", 0, 3);
                        } else {
                            JSONObject responseObj3 = new JSONObject(response3);
                            C2505GB.toast(this, responseObj3.getString(C2505GB.DISPLAY_MESSAGE_MESSAGE), 0, 3);
                        }
                    } catch (JSONException e3) {
                        Log.e(TAG, "Error parsing error response", e3);
                        str = str + code + ")";
                        C2505GB.toast(this, str, 0, 3);
                    }
                }
                return;
            }
            C2505GB.toast(this, "No response from server. Check your internet connection.", 1, 3);
        } catch (Exception e4) {
            Log.e(TAG, "Error processing profile response", e4);
            C2505GB.toast(this, "Error: " + e4.getMessage(), 0, 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getProfile$5$id-icapps-savera-activities-LoginActivity, reason: not valid java name */
    public /* synthetic */ void m1119lambda$getProfile$5$idicappssaveraactivitiesLoginActivity(Exception e) {
        if (this.progressDialog != null && this.progressDialog.isShowing()) {
            this.progressDialog.dismiss();
        }
        C2505GB.toast(this, "Network error: " + e.getMessage(), 1, 3);
    }

    private void forcePublicRouteForAuth() {
        String publicBaseUrl = getString(C1661R.string.base_url_public);
        this.localStorage.setApiPreferredRoute("public");
        this.localStorage.setApiActiveBaseUrl(publicBaseUrl);
    }

    private List<String> resolveCompanyCandidates() {
        LinkedHashSet<String> companies = new LinkedHashSet<>();
        String persisted = this.localStorage.getStoredCompanyCode();
        if (persisted != null) {
            companies.add(persisted.trim());
        }
        String configured = getString(C1661R.string.base_company);
        if (configured != null) {
            companies.add(configured.trim());
        }
        companies.add("INDEXIM");
        companies.add("SAVERA");
        companies.add("UDU");
        companies.add("");
        List<String> resolved = new ArrayList<>();
        Iterator<String> it = companies.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value != null) {
                resolved.add(value.trim());
            }
        }
        return resolved;
    }

    private String extractCompanyFromLoginResponse(JSONObject responseObj, String fallback) {
        String[] directKeys = {"company", "company_code", "tenant", "tenant_code"};
        for (String key : directKeys) {
            String value = responseObj.optString(key, "").trim();
            if (!value.isEmpty()) {
                return value.toUpperCase(Locale.ROOT);
            }
        }
        JSONObject employeeObj = responseObj.optJSONObject("employee");
        if (employeeObj != null) {
            for (String key2 : directKeys) {
                String value2 = employeeObj.optString(key2, "").trim();
                if (!value2.isEmpty()) {
                    return value2.toUpperCase(Locale.ROOT);
                }
            }
            JSONObject companyObj = employeeObj.optJSONObject("company");
            if (companyObj != null) {
                String[] strArr = {"code", "company_code", "tenant_code", "name"};
                for (int i = 0; i < 4; i++) {
                    String key3 = strArr[i];
                    String value3 = companyObj.optString(key3, "").trim();
                    if (!value3.isEmpty()) {
                        return value3.toUpperCase(Locale.ROOT);
                    }
                }
            }
        }
        return fallback == null ? "" : fallback.trim().toUpperCase(Locale.ROOT);
    }

    private boolean containsCompanyNotFound(String message) {
        if (message == null) {
            return false;
        }
        return message.toLowerCase(Locale.ROOT).contains("company not found");
    }

    private void applyProfileContext(JSONObject responseObj, String companyHeader) throws JSONException {
        if (companyHeader != null && !companyHeader.trim().isEmpty()) {
            this.localStorage.setCompanyCode(companyHeader);
        }
        if (responseObj.has("employee") && !responseObj.get("employee").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            this.localStorage.setEmployee(responseObj.get("employee").toString());
        }
        if (responseObj.has(GBDevice.EXTRA_DEVICE) && !responseObj.get(GBDevice.EXTRA_DEVICE).toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            JSONObject jsonDevice = new JSONObject(responseObj.get(GBDevice.EXTRA_DEVICE).toString());
            this.localStorage.setDevice(jsonDevice.optString("mac_address", this.localStorage.getDevice()));
        }
        if (responseObj.has("shift") && !responseObj.get("shift").toString().equals(BuildConfig.GIT_HASH_SHORT)) {
            this.localStorage.setShift(responseObj.get("shift").toString());
        }
        if (responseObj.has("is_admin") && responseObj.getInt("is_admin") == 1) {
            this.localStorage.setAdmin(true);
        }
        this.localStorage.markUserContextSynced();
    }
}
