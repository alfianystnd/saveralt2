package id.icapps.savera;

import android.content.Context;
import android.content.SharedPreferences;

public class LocalStorage {
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    Context context;
    String token;
    String device;
    String version;
    String employee;
    String shift;
    String user;
    String password;
    String p5m;
    String p5mHistory;
    String zonaPintarArticles;
    String zonaPintarUpdatedAt;
    String ftwManualQueue;
    String ftwManualHistory;
    String ftwManualLastSyncDate;
    String lastSummaryFingerprint;
    long lastSummaryUploadedAt;
    String lastDetailUploadKey;
    String deviceRegistrationCache;
    String apiPrimaryBaseUrl;
    String apiSecondaryBaseUrl;
    String apiLocalBaseUrl;
    String apiLastGoodBaseUrl;
    long apiRouteConfigCheckedAt;
    String apiUploadQueue;
    String apiUploadDeadLetter;
    String avatarUploadQueue;
    String avatarUploadDeadLetter;
    String notificationInboxCache;
    long notificationInboxCachedAt;
    boolean admin;

    public LocalStorage(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences("STORAGE_LOGIN_API", Context.MODE_PRIVATE);
        this.editor = sharedPreferences.edit();
    }

    public String getToken() {
        this.token = sharedPreferences.getString("TOKEN", "");
        return this.token;
    }

    public void setToken(String token) {
        editor.putString("TOKEN", token);
        editor.commit();
        this.token = token;
    }

    public String getDevice() {
        this.device = sharedPreferences.getString("DEVICE", "");
        return this.device;
    }

    public void setDevice(String device) {
        editor.putString("DEVICE", device);
        editor.commit();
        this.device = device;
    }

    public String getVersion() {
        this.version = sharedPreferences.getString("VERSION", "");
        return this.version;
    }

    public void setVersion(String version) {
        editor.putString("VERSION", version);
        editor.commit();
        this.version = version;
    }

    public String getEmployee() {
        this.employee = sharedPreferences.getString("EMPLOYEE", "");
        return this.employee;
    }

    public void setEmployee(String employee) {
        editor.putString("EMPLOYEE", employee);
        editor.commit();
        this.employee = employee;
    }

    public String getShift() {
        this.shift = sharedPreferences.getString("SHIFT", "");
        return this.shift;
    }

    public void setShift(String shift) {
        editor.putString("SHIFT", shift);
        editor.commit();
        this.shift = shift;
    }

    public String getUser() {
        this.user = sharedPreferences.getString("USER", "");
        return this.user;
    }

    public void setUser(String user) {
        editor.putString("USER", user);
        editor.commit();
        this.user = user;
    }

    public String getPassword() {
        this.password = sharedPreferences.getString("PSWD", "");
        return this.password;
    }

    public void setPassword(String password) {
        editor.putString("PSWD", password);
        editor.commit();
        this.password = password;
    }

    public String getP5M() {
        this.p5m = sharedPreferences.getString("P5M", "");
        return this.p5m;
    }

    public void setP5M(String p5m) {
        editor.putString("P5M", p5m);
        editor.commit();
        this.p5m = p5m;
    }

    public String getP5MHistory() {
        this.p5mHistory = sharedPreferences.getString("P5M_HISTORY", "[]");
        return this.p5mHistory;
    }

    public void setP5MHistory(String p5mHistory) {
        editor.putString("P5M_HISTORY", p5mHistory);
        editor.commit();
        this.p5mHistory = p5mHistory;
    }

    public String getZonaPintarArticles() {
        this.zonaPintarArticles = sharedPreferences.getString("ZONA_PINTAR_ARTICLES", "[]");
        return this.zonaPintarArticles;
    }

    public void setZonaPintarArticles(String zonaPintarArticles) {
        editor.putString("ZONA_PINTAR_ARTICLES", zonaPintarArticles);
        editor.commit();
        this.zonaPintarArticles = zonaPintarArticles;
    }

    public String getZonaPintarUpdatedAt() {
        this.zonaPintarUpdatedAt = sharedPreferences.getString("ZONA_PINTAR_UPDATED_AT", "");
        return this.zonaPintarUpdatedAt;
    }

    public void setZonaPintarUpdatedAt(String zonaPintarUpdatedAt) {
        editor.putString("ZONA_PINTAR_UPDATED_AT", zonaPintarUpdatedAt);
        editor.commit();
        this.zonaPintarUpdatedAt = zonaPintarUpdatedAt;
    }

    public String getFtwManualQueue() {
        this.ftwManualQueue = sharedPreferences.getString("FTW_MANUAL_QUEUE", "[]");
        return this.ftwManualQueue;
    }

    public void setFtwManualQueue(String ftwManualQueue) {
        editor.putString("FTW_MANUAL_QUEUE", ftwManualQueue);
        editor.commit();
        this.ftwManualQueue = ftwManualQueue;
    }

    public String getFtwManualHistory() {
        this.ftwManualHistory = sharedPreferences.getString("FTW_MANUAL_HISTORY", "[]");
        return this.ftwManualHistory;
    }

    public void setFtwManualHistory(String ftwManualHistory) {
        editor.putString("FTW_MANUAL_HISTORY", ftwManualHistory);
        editor.commit();
        this.ftwManualHistory = ftwManualHistory;
    }

    public String getFtwManualLastSyncDate() {
        this.ftwManualLastSyncDate = sharedPreferences.getString("FTW_MANUAL_LAST_SYNC_DATE", "");
        return this.ftwManualLastSyncDate;
    }

    public void setFtwManualLastSyncDate(String ftwManualLastSyncDate) {
        editor.putString("FTW_MANUAL_LAST_SYNC_DATE", ftwManualLastSyncDate);
        editor.commit();
        this.ftwManualLastSyncDate = ftwManualLastSyncDate;
    }

    public boolean getAdmin() {
        this.admin = sharedPreferences.getBoolean("ADMIN", false);
        return this.admin;
    }

    public void setAdmin(boolean admin) {
        editor.putBoolean("ADMIN", admin);
        editor.commit();
        this.admin = admin;
    }

    public boolean getMultiDeviceSecretEnabled() {
        return sharedPreferences.getBoolean("MULTI_DEVICE_SECRET_ENABLED", false);
    }

    public void setMultiDeviceSecretEnabled(boolean enabled) {
        editor.putBoolean("MULTI_DEVICE_SECRET_ENABLED", enabled);
        editor.commit();
    }

    public boolean getOfflineDeviceMode() {
        return sharedPreferences.getBoolean("OFFLINE_DEVICE_MODE", false);
    }

    public void setOfflineDeviceMode(boolean enabled) {
        editor.putBoolean("OFFLINE_DEVICE_MODE", enabled);
        editor.commit();
    }

    public boolean getSleepRestBonusEnabled() {
        return sharedPreferences.getBoolean("SLEEP_REST_BONUS_ENABLED", true);
    }

    public void setSleepRestBonusEnabled(boolean enabled) {
        editor.putBoolean("SLEEP_REST_BONUS_ENABLED", enabled);
        editor.commit();
    }

    public String getLastSummaryFingerprint() {
        this.lastSummaryFingerprint = sharedPreferences.getString("LAST_SUMMARY_FINGERPRINT", "");
        return this.lastSummaryFingerprint;
    }

    public void setLastSummaryFingerprint(String lastSummaryFingerprint) {
        editor.putString("LAST_SUMMARY_FINGERPRINT", lastSummaryFingerprint);
        editor.commit();
        this.lastSummaryFingerprint = lastSummaryFingerprint;
    }

    public long getLastSummaryUploadedAt() {
        this.lastSummaryUploadedAt = sharedPreferences.getLong("LAST_SUMMARY_UPLOADED_AT", 0L);
        return this.lastSummaryUploadedAt;
    }

    public void setLastSummaryUploadedAt(long lastSummaryUploadedAt) {
        editor.putLong("LAST_SUMMARY_UPLOADED_AT", lastSummaryUploadedAt);
        editor.commit();
        this.lastSummaryUploadedAt = lastSummaryUploadedAt;
    }

    public String getLastDetailUploadKey() {
        this.lastDetailUploadKey = sharedPreferences.getString("LAST_DETAIL_UPLOAD_KEY", "");
        return this.lastDetailUploadKey;
    }

    public void setLastDetailUploadKey(String lastDetailUploadKey) {
        editor.putString("LAST_DETAIL_UPLOAD_KEY", lastDetailUploadKey);
        editor.commit();
        this.lastDetailUploadKey = lastDetailUploadKey;
    }

    public String getDeviceRegistrationCache() {
        this.deviceRegistrationCache = sharedPreferences.getString("DEVICE_REGISTRATION_CACHE", "");
        return this.deviceRegistrationCache;
    }

    public void setDeviceRegistrationCache(String deviceRegistrationCache) {
        editor.putString("DEVICE_REGISTRATION_CACHE", deviceRegistrationCache);
        editor.commit();
        this.deviceRegistrationCache = deviceRegistrationCache;
    }

    public String getApiPrimaryBaseUrl() {
        this.apiPrimaryBaseUrl = sharedPreferences.getString("API_PRIMARY_BASE_URL", "");
        return this.apiPrimaryBaseUrl;
    }

    public void setApiPrimaryBaseUrl(String apiPrimaryBaseUrl) {
        editor.putString("API_PRIMARY_BASE_URL", apiPrimaryBaseUrl == null ? "" : apiPrimaryBaseUrl.trim());
        editor.commit();
        this.apiPrimaryBaseUrl = apiPrimaryBaseUrl;
    }

    public String getApiSecondaryBaseUrl() {
        this.apiSecondaryBaseUrl = sharedPreferences.getString("API_SECONDARY_BASE_URL", "");
        return this.apiSecondaryBaseUrl;
    }

    public void setApiSecondaryBaseUrl(String apiSecondaryBaseUrl) {
        editor.putString("API_SECONDARY_BASE_URL", apiSecondaryBaseUrl == null ? "" : apiSecondaryBaseUrl.trim());
        editor.commit();
        this.apiSecondaryBaseUrl = apiSecondaryBaseUrl;
    }

    public String getApiLocalBaseUrl() {
        this.apiLocalBaseUrl = sharedPreferences.getString("API_LOCAL_BASE_URL", "");
        return this.apiLocalBaseUrl;
    }

    public void setApiLocalBaseUrl(String apiLocalBaseUrl) {
        editor.putString("API_LOCAL_BASE_URL", apiLocalBaseUrl == null ? "" : apiLocalBaseUrl.trim());
        editor.commit();
        this.apiLocalBaseUrl = apiLocalBaseUrl;
    }

    public String getApiLastGoodBaseUrl() {
        this.apiLastGoodBaseUrl = sharedPreferences.getString("API_LAST_GOOD_BASE_URL", "");
        return this.apiLastGoodBaseUrl;
    }

    public void setApiLastGoodBaseUrl(String apiLastGoodBaseUrl) {
        editor.putString("API_LAST_GOOD_BASE_URL", apiLastGoodBaseUrl == null ? "" : apiLastGoodBaseUrl.trim());
        editor.commit();
        this.apiLastGoodBaseUrl = apiLastGoodBaseUrl;
    }

    public long getApiRouteConfigCheckedAt() {
        this.apiRouteConfigCheckedAt = sharedPreferences.getLong("API_ROUTE_CONFIG_CHECKED_AT", 0L);
        return this.apiRouteConfigCheckedAt;
    }

    public void setApiRouteConfigCheckedAt(long apiRouteConfigCheckedAt) {
        editor.putLong("API_ROUTE_CONFIG_CHECKED_AT", apiRouteConfigCheckedAt);
        editor.commit();
        this.apiRouteConfigCheckedAt = apiRouteConfigCheckedAt;
    }

    public String getApiUploadQueue() {
        this.apiUploadQueue = sharedPreferences.getString("API_UPLOAD_QUEUE", "[]");
        return this.apiUploadQueue;
    }

    public void setApiUploadQueue(String apiUploadQueue) {
        editor.putString("API_UPLOAD_QUEUE", apiUploadQueue == null ? "[]" : apiUploadQueue);
        editor.commit();
        this.apiUploadQueue = apiUploadQueue;
    }

    public String getApiUploadDeadLetter() {
        this.apiUploadDeadLetter = sharedPreferences.getString("API_UPLOAD_DEAD_LETTER", "[]");
        return this.apiUploadDeadLetter;
    }

    public void setApiUploadDeadLetter(String apiUploadDeadLetter) {
        editor.putString("API_UPLOAD_DEAD_LETTER", apiUploadDeadLetter == null ? "[]" : apiUploadDeadLetter);
        editor.commit();
        this.apiUploadDeadLetter = apiUploadDeadLetter;
    }

    public String getAvatarUploadQueue() {
        this.avatarUploadQueue = sharedPreferences.getString("AVATAR_UPLOAD_QUEUE", "[]");
        return this.avatarUploadQueue;
    }

    public void setAvatarUploadQueue(String avatarUploadQueue) {
        editor.putString("AVATAR_UPLOAD_QUEUE", avatarUploadQueue == null ? "[]" : avatarUploadQueue);
        editor.commit();
        this.avatarUploadQueue = avatarUploadQueue;
    }

    public String getAvatarUploadDeadLetter() {
        this.avatarUploadDeadLetter = sharedPreferences.getString("AVATAR_UPLOAD_DEAD_LETTER", "[]");
        return this.avatarUploadDeadLetter;
    }

    public void setAvatarUploadDeadLetter(String avatarUploadDeadLetter) {
        editor.putString("AVATAR_UPLOAD_DEAD_LETTER", avatarUploadDeadLetter == null ? "[]" : avatarUploadDeadLetter);
        editor.commit();
        this.avatarUploadDeadLetter = avatarUploadDeadLetter;
    }

    public String getNotificationInboxCache() {
        this.notificationInboxCache = sharedPreferences.getString("NOTIFICATION_INBOX_CACHE", "");
        return this.notificationInboxCache;
    }

    public void setNotificationInboxCache(String notificationInboxCache) {
        editor.putString("NOTIFICATION_INBOX_CACHE", notificationInboxCache == null ? "" : notificationInboxCache);
        editor.commit();
        this.notificationInboxCache = notificationInboxCache;
    }

    public long getNotificationInboxCachedAt() {
        this.notificationInboxCachedAt = sharedPreferences.getLong("NOTIFICATION_INBOX_CACHED_AT", 0L);
        return this.notificationInboxCachedAt;
    }

    public void setNotificationInboxCachedAt(long notificationInboxCachedAt) {
        editor.putLong("NOTIFICATION_INBOX_CACHED_AT", notificationInboxCachedAt);
        editor.commit();
        this.notificationInboxCachedAt = notificationInboxCachedAt;
    }

    public boolean getUsageAccessPrompted() {
        return sharedPreferences.getBoolean("USAGE_ACCESS_PROMPTED", false);
    }

    public void setUsageAccessPrompted(boolean prompted) {
        editor.putBoolean("USAGE_ACCESS_PROMPTED", prompted);
        editor.commit();
    }
}
