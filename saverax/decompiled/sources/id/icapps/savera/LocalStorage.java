package id.icapps.savera;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes3.dex */
public class LocalStorage {
    private static final String KEY_ADMIN = "ADMIN";
    private static final String KEY_API_ACTIVE_BASE_URL = "API_ACTIVE_BASE_URL";
    private static final String KEY_API_CONFIG_SYNCED_AT = "API_CONFIG_SYNCED_AT";
    private static final String KEY_API_LOCAL_URL = "API_LOCAL_URL";
    private static final String KEY_API_PREFERRED_ROUTE = "API_PREFERRED_ROUTE";
    private static final String KEY_API_PUBLIC_URL = "API_PUBLIC_URL";
    private static final String KEY_COMPANY_CODE = "COMPANY_CODE";
    private static final String KEY_DEVICE = "DEVICE";
    private static final String KEY_EMPLOYEE = "EMPLOYEE";
    private static final String KEY_FIT_1 = "FIT_1";
    private static final String KEY_FIT_2 = "FIT_2";
    private static final String KEY_FIT_3 = "FIT_3";
    private static final String KEY_LOCAL_PROFILE_PHOTO_PATH = "LOCAL_PROFILE_PHOTO_PATH";
    private static final String KEY_P5M = "P5M";
    private static final String KEY_PASSWORD = "PASSWORD";
    private static final String KEY_REMEMBER_ME = "REMEMBER_ME";
    private static final String KEY_SHIFT = "SHIFT";
    private static final String KEY_TOKEN = "TOKEN";
    private static final String KEY_USER = "USER";
    private static final String KEY_USER_CONTEXT_SYNCED_AT = "USER_CONTEXT_SYNCED_AT";
    private static final String KEY_VERSION = "VERSION";
    boolean admin;
    Context context;
    String device;
    SharedPreferences.Editor editor;
    String employee;
    String p5m;
    String password;
    SharedPreferences sharedPreferences;
    String shift;
    String token;
    String user;
    String version;

    public LocalStorage(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences("STORAGE_LOGIN_API", 0);
        this.editor = this.sharedPreferences.edit();
    }

    public String getToken() {
        this.token = this.sharedPreferences.getString(KEY_TOKEN, "");
        return this.token;
    }

    public void setToken(String token) {
        this.editor.putString(KEY_TOKEN, token);
        this.editor.commit();
        this.token = token;
    }

    public String getDevice() {
        this.device = this.sharedPreferences.getString("DEVICE", "");
        return this.device;
    }

    public void setDevice(String device) {
        this.editor.putString("DEVICE", device);
        this.editor.commit();
        this.device = device;
    }

    public String getVersion() {
        this.version = this.sharedPreferences.getString(KEY_VERSION, "");
        return this.version;
    }

    public void setVersion(String version) {
        this.editor.putString(KEY_VERSION, version);
        this.editor.commit();
        this.version = version;
    }

    public String getEmployee() {
        this.employee = this.sharedPreferences.getString(KEY_EMPLOYEE, "");
        return this.employee;
    }

    public void setEmployee(String employee) {
        this.editor.putString(KEY_EMPLOYEE, employee);
        this.editor.commit();
        this.employee = employee;
    }

    public String getShift() {
        this.shift = this.sharedPreferences.getString(KEY_SHIFT, "");
        return this.shift;
    }

    public void setShift(String shift) {
        this.editor.putString(KEY_SHIFT, shift);
        this.editor.commit();
        this.shift = shift;
    }

    public String getUser() {
        this.user = this.sharedPreferences.getString("USER", "");
        return this.user;
    }

    public void setUser(String user) {
        this.editor.putString("USER", user);
        this.editor.commit();
        this.user = user;
    }

    public String getPassword() {
        this.password = this.sharedPreferences.getString(KEY_PASSWORD, "");
        return this.password == null ? "" : this.password;
    }

    public void setPassword(String password) {
        this.editor.putString(KEY_PASSWORD, password == null ? "" : password);
        this.editor.commit();
        this.password = password != null ? password : "";
    }

    public boolean getRememberMe() {
        return this.sharedPreferences.getBoolean(KEY_REMEMBER_ME, false);
    }

    public void setRememberMe(boolean rememberMe) {
        this.editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
        this.editor.commit();
    }

    public void clearRememberedCredentials() {
        SharedPreferences.Editor clearEditor = this.sharedPreferences.edit();
        clearEditor.putBoolean(KEY_REMEMBER_ME, false);
        clearEditor.putString(KEY_PASSWORD, "");
        clearEditor.commit();
    }

    public String getP5M() {
        this.p5m = this.sharedPreferences.getString(KEY_P5M, "");
        return this.p5m;
    }

    public void setP5M(String p5m) {
        this.editor.putString(KEY_P5M, p5m);
        this.editor.commit();
        this.p5m = p5m;
    }

    public int getFit1() {
        return this.sharedPreferences.getInt(KEY_FIT_1, -1);
    }

    public void setFit1(int value) {
        this.editor.putInt(KEY_FIT_1, value);
        this.editor.commit();
    }

    public int getFit2() {
        return this.sharedPreferences.getInt(KEY_FIT_2, -1);
    }

    public void setFit2(int value) {
        this.editor.putInt(KEY_FIT_2, value);
        this.editor.commit();
    }

    public int getFit3() {
        return this.sharedPreferences.getInt(KEY_FIT_3, -1);
    }

    public void setFit3(int value) {
        this.editor.putInt(KEY_FIT_3, value);
        this.editor.commit();
    }

    public boolean getAdmin() {
        this.admin = this.sharedPreferences.getBoolean(KEY_ADMIN, false);
        return this.admin;
    }

    public void setAdmin(boolean admin) {
        this.editor.putBoolean(KEY_ADMIN, admin);
        this.editor.commit();
        this.admin = admin;
    }

    public String getApiPublicUrl() {
        return sanitizeBaseUrl(this.sharedPreferences.getString(KEY_API_PUBLIC_URL, this.context.getString(C1661R.string.base_url_public)));
    }

    public void setApiPublicUrl(String url) {
        this.editor.putString(KEY_API_PUBLIC_URL, sanitizeBaseUrl(url));
        this.editor.commit();
    }

    public String getApiLocalUrl() {
        return sanitizeBaseUrl(this.sharedPreferences.getString(KEY_API_LOCAL_URL, this.context.getString(C1661R.string.base_url_local)));
    }

    public void setApiLocalUrl(String url) {
        this.editor.putString(KEY_API_LOCAL_URL, sanitizeBaseUrl(url));
        this.editor.commit();
    }

    public String getApiPreferredRoute() {
        String preferredRoute = this.sharedPreferences.getString(KEY_API_PREFERRED_ROUTE, this.context.getString(C1661R.string.base_url_preferred_route));
        return normalizePreferredRoute(preferredRoute);
    }

    public void setApiPreferredRoute(String route) {
        this.editor.putString(KEY_API_PREFERRED_ROUTE, normalizePreferredRoute(route));
        this.editor.commit();
    }

    public String getApiActiveBaseUrl() {
        return sanitizeBaseUrl(this.sharedPreferences.getString(KEY_API_ACTIVE_BASE_URL, ""));
    }

    public void setApiActiveBaseUrl(String url) {
        this.editor.putString(KEY_API_ACTIVE_BASE_URL, sanitizeBaseUrl(url));
        this.editor.commit();
    }

    public boolean hasSyncedApiConfig() {
        return this.sharedPreferences.getLong(KEY_API_CONFIG_SYNCED_AT, 0L) > 0;
    }

    public void syncApiConfig(String publicUrl, String localUrl, String preferredRoute, String activeBaseUrl) {
        SharedPreferences.Editor syncEditor = this.sharedPreferences.edit();
        boolean changed = false;
        String sanitizedPublicUrl = sanitizeBaseUrl(publicUrl);
        if (!sanitizedPublicUrl.isEmpty()) {
            syncEditor.putString(KEY_API_PUBLIC_URL, sanitizedPublicUrl);
            changed = true;
        }
        String sanitizedLocalUrl = sanitizeBaseUrl(localUrl);
        if (!sanitizedLocalUrl.isEmpty()) {
            syncEditor.putString(KEY_API_LOCAL_URL, sanitizedLocalUrl);
            changed = true;
        }
        String normalizedPreferredRoute = normalizePreferredRoute(preferredRoute);
        if (!normalizedPreferredRoute.isEmpty()) {
            syncEditor.putString(KEY_API_PREFERRED_ROUTE, normalizedPreferredRoute);
            changed = true;
        }
        String sanitizedActiveBaseUrl = sanitizeBaseUrl(activeBaseUrl);
        if (!sanitizedActiveBaseUrl.isEmpty()) {
            syncEditor.putString(KEY_API_ACTIVE_BASE_URL, sanitizedActiveBaseUrl);
            changed = true;
        }
        if (changed) {
            syncEditor.putLong(KEY_API_CONFIG_SYNCED_AT, System.currentTimeMillis());
            syncEditor.commit();
        }
    }

    public long getUserContextSyncedAt() {
        return this.sharedPreferences.getLong(KEY_USER_CONTEXT_SYNCED_AT, 0L);
    }

    public void markUserContextSynced() {
        this.editor.putLong(KEY_USER_CONTEXT_SYNCED_AT, System.currentTimeMillis());
        this.editor.commit();
    }

    public boolean hasFreshUserContext(long maxAgeMs) {
        if (maxAgeMs <= 0) {
            return false;
        }
        long syncedAt = getUserContextSyncedAt();
        return syncedAt > 0 && System.currentTimeMillis() - syncedAt <= maxAgeMs;
    }

    public String getCompanyCode() {
        String storedCompany = getStoredCompanyCode();
        if (!storedCompany.isEmpty()) {
            return storedCompany;
        }
        return getConfiguredCompanyCode();
    }

    public String getStoredCompanyCode() {
        return sanitizeCompanyCode(this.sharedPreferences.getString(KEY_COMPANY_CODE, ""));
    }

    public String getConfiguredCompanyCode() {
        return sanitizeCompanyCode(this.context.getString(C1661R.string.base_company));
    }

    public void setCompanyCode(String companyCode) {
        String sanitized = sanitizeCompanyCode(companyCode);
        if (sanitized.isEmpty()) {
            return;
        }
        this.editor.putString(KEY_COMPANY_CODE, sanitized);
        this.editor.commit();
    }

    public String getLocalProfilePhotoPath() {
        String path = this.sharedPreferences.getString(KEY_LOCAL_PROFILE_PHOTO_PATH, "");
        return path == null ? "" : path.trim();
    }

    public void setLocalProfilePhotoPath(String path) {
        String sanitized = path == null ? "" : path.trim();
        this.editor.putString(KEY_LOCAL_PROFILE_PHOTO_PATH, sanitized);
        this.editor.commit();
    }

    private String sanitizeBaseUrl(String url) {
        return url == null ? "" : url.trim().replaceAll("/+$", "");
    }

    private String normalizePreferredRoute(String route) {
        return (route != null && "local".equalsIgnoreCase(route.trim())) ? "local" : "public";
    }

    private String sanitizeCompanyCode(String companyCode) {
        if (companyCode == null) {
            return "";
        }
        return companyCode.trim().toUpperCase();
    }
}
