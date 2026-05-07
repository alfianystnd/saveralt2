package id.icapps.savera;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import id.icapps.savera.util.ApiEndpointResolver;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/* loaded from: classes3.dex */
public class Http {
    private static final String CACHE_PREFS = "STORAGE_HTTP_CACHE";
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int MAX_ATTEMPTS = 3;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final long RETRY_BACKOFF_BASE_MS = 750;
    private static final long SLOW_PUBLIC_RESPONSE_MS = 4000;
    Context context;
    private LocalStorage localStorage;
    private String url;
    private String method = "GET";
    private String data = null;
    private String response = null;
    private Integer statusCode = 0;
    private Boolean token = false;
    private boolean bypassCache = false;
    private int cacheTtlSeconds = 0;
    private boolean useEndpointResolver = true;
    private boolean includeCompanyHeader = true;
    private String companyHeaderValue = null;
    private int connectTimeoutMs = CONNECT_TIMEOUT_MS;
    private int readTimeoutMs = 30000;
    private int maxAttempts = 3;

    public Http(Context context, String url) {
        this.context = context;
        this.url = url;
        this.localStorage = new LocalStorage(context);
    }

    public void setMethod(String method) {
        this.method = method.toUpperCase();
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setToken(Boolean token) {
        this.token = token;
    }

    public void setBypassCache(boolean bypassCache) {
        this.bypassCache = bypassCache;
    }

    public void setCacheTtlSeconds(int cacheTtlSeconds) {
        this.cacheTtlSeconds = Math.max(cacheTtlSeconds, 0);
    }

    public void setUseEndpointResolver(boolean useEndpointResolver) {
        this.useEndpointResolver = useEndpointResolver;
    }

    public void setIncludeCompanyHeader(boolean includeCompanyHeader) {
        this.includeCompanyHeader = includeCompanyHeader;
    }

    public void setCompanyHeaderValue(String companyHeaderValue) {
        this.companyHeaderValue = companyHeaderValue;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = Math.max(connectTimeoutMs, 1000);
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = Math.max(readTimeoutMs, 1000);
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = Math.max(maxAttempts, 1);
    }

    public String getResponse() {
        return this.response;
    }

    public Integer getStatusCode() {
        return this.statusCode;
    }

    /* JADX WARN: Code restructure failed: missing block: B:172:0x03f1, code lost:
    
        r7 = r15;
        r8 = r21;
     */
    /* JADX WARN: Code restructure failed: missing block: B:189:0x02cf, code lost:
    
        if (r16 == null) goto L289;
     */
    /* JADX WARN: Code restructure failed: missing block: B:190:0x02d1, code lost:
    
        r16.disconnect();
     */
    /* JADX WARN: Code restructure failed: missing block: B:191:0x02d4, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:193:?, code lost:
    
        return;
     */
    /* JADX WARN: Removed duplicated region for block: B:105:0x0379 A[Catch: all -> 0x03a3, TRY_LEAVE, TryCatch #0 {all -> 0x03a3, blocks: (B:103:0x0375, B:105:0x0379), top: B:102:0x0375 }] */
    /* JADX WARN: Removed duplicated region for block: B:108:0x039d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:137:0x01ab A[Catch: all -> 0x02d5, RuntimeException -> 0x02dc, IOException -> 0x02e1, TryCatch #22 {IOException -> 0x02e1, RuntimeException -> 0x02dc, all -> 0x02d5, blocks: (B:201:0x018c, B:203:0x0196, B:138:0x01b2, B:140:0x01b6, B:143:0x01f5, B:144:0x020c, B:146:0x0212, B:148:0x0242, B:150:0x0246, B:151:0x025e, B:153:0x0262, B:155:0x027a, B:157:0x027e, B:159:0x0288, B:162:0x0294, B:164:0x029a, B:165:0x029f, B:167:0x02a5, B:173:0x02b2, B:175:0x02be, B:180:0x02cc, B:137:0x01ab), top: B:200:0x018c }] */
    /* JADX WARN: Removed duplicated region for block: B:140:0x01b6 A[Catch: all -> 0x02d5, RuntimeException -> 0x02dc, IOException -> 0x02e1, TryCatch #22 {IOException -> 0x02e1, RuntimeException -> 0x02dc, all -> 0x02d5, blocks: (B:201:0x018c, B:203:0x0196, B:138:0x01b2, B:140:0x01b6, B:143:0x01f5, B:144:0x020c, B:146:0x0212, B:148:0x0242, B:150:0x0246, B:151:0x025e, B:153:0x0262, B:155:0x027a, B:157:0x027e, B:159:0x0288, B:162:0x0294, B:164:0x029a, B:165:0x029f, B:167:0x02a5, B:173:0x02b2, B:175:0x02be, B:180:0x02cc, B:137:0x01ab), top: B:200:0x018c }] */
    /* JADX WARN: Removed duplicated region for block: B:194:0x0170 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x03e2 A[Catch: MalformedURLException -> 0x03e7, TRY_ENTER, TryCatch #20 {MalformedURLException -> 0x03e7, blocks: (B:40:0x03e2, B:41:0x03e6, B:109:0x039d), top: B:108:0x039d }] */
    /* JADX WARN: Removed duplicated region for block: B:54:0x03ba  */
    /* JADX WARN: Removed duplicated region for block: B:62:0x03b1 A[EDGE_INSN: B:62:0x03b1->B:63:0x03b1 BREAK  A[LOOP:2: B:18:0x005a->B:59:0x03ca], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x03fa A[Catch: MalformedURLException -> 0x0454, TryCatch #12 {MalformedURLException -> 0x0454, blocks: (B:6:0x001b, B:8:0x001f, B:9:0x0030, B:10:0x0034, B:12:0x003a, B:65:0x03f4, B:67:0x03fa, B:72:0x0401, B:74:0x0405, B:76:0x040f, B:80:0x041a, B:82:0x0420, B:85:0x0426, B:277:0x0029), top: B:5:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:74:0x0405 A[Catch: MalformedURLException -> 0x0454, TryCatch #12 {MalformedURLException -> 0x0454, blocks: (B:6:0x001b, B:8:0x001f, B:9:0x0030, B:10:0x0034, B:12:0x003a, B:65:0x03f4, B:67:0x03fa, B:72:0x0401, B:74:0x0405, B:76:0x040f, B:80:0x041a, B:82:0x0420, B:85:0x0426, B:277:0x0029), top: B:5:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0420 A[Catch: MalformedURLException -> 0x0454, TryCatch #12 {MalformedURLException -> 0x0454, blocks: (B:6:0x001b, B:8:0x001f, B:9:0x0030, B:10:0x0034, B:12:0x003a, B:65:0x03f4, B:67:0x03fa, B:72:0x0401, B:74:0x0405, B:76:0x040f, B:80:0x041a, B:82:0x0420, B:85:0x0426, B:277:0x0029), top: B:5:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:89:0x042b A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void send() {
        /*
            Method dump skipped, instructions count: 1113
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.Http.send():void");
    }

    private boolean loadCachedResponse() {
        if (!shouldCache()) {
            return false;
        }
        SharedPreferences prefs = this.context.getSharedPreferences(CACHE_PREFS, 0);
        String cacheKey = cacheKey();
        long cachedAt = prefs.getLong(cacheKey + ":ts", 0L);
        long cacheAgeMs = System.currentTimeMillis() - cachedAt;
        long cacheTtlMs = this.cacheTtlSeconds * 1000;
        if (cachedAt <= 0 || cacheAgeMs > cacheTtlMs) {
            return false;
        }
        this.response = prefs.getString(cacheKey + ":body", null);
        if (this.response == null) {
            return false;
        }
        this.statusCode = 200;
        if (BuildConfig.DEBUG) {
            Log.d("HttpURL", "Cache hit: " + this.url);
            return true;
        }
        return true;
    }

    private void storeCachedResponse() {
        if (!shouldCache() || this.statusCode == null || this.statusCode.intValue() != 200 || this.response == null) {
            return;
        }
        SharedPreferences prefs = this.context.getSharedPreferences(CACHE_PREFS, 0);
        prefs.edit().putString(cacheKey() + ":body", this.response).putLong(cacheKey() + ":ts", System.currentTimeMillis()).apply();
    }

    private boolean shouldCache() {
        return !this.bypassCache && "GET".equals(this.method) && this.cacheTtlSeconds > 0;
    }

    private String cacheKey() {
        String tokenPart = this.token.booleanValue() ? "token:" + hashOrEmpty(this.localStorage.getToken()) : "public";
        return this.method + "|" + this.url + "|" + tokenPart + "|company:" + this.localStorage.getCompanyCode();
    }

    private String resolveCompanyHeader() {
        if (this.companyHeaderValue != null && !this.companyHeaderValue.trim().isEmpty()) {
            return this.companyHeaderValue.trim().toUpperCase();
        }
        String storedCompany = this.localStorage.getStoredCompanyCode();
        if (!storedCompany.isEmpty()) {
            return storedCompany;
        }
        return this.localStorage.getConfiguredCompanyCode();
    }

    private List<String> resolveCompanyHeaderCandidates() {
        List<String> candidates = new ArrayList<>();
        if (!this.includeCompanyHeader) {
            candidates.add("");
            return candidates;
        }
        if (this.companyHeaderValue != null && !this.companyHeaderValue.trim().isEmpty()) {
            candidates.add(this.companyHeaderValue.trim().toUpperCase(Locale.ROOT));
            return candidates;
        }
        LinkedHashSet<String> ordered = new LinkedHashSet<>();
        ordered.add(this.localStorage.getStoredCompanyCode());
        ordered.add(this.localStorage.getConfiguredCompanyCode());
        ordered.add("INDEXIM");
        ordered.add("SAVERA");
        ordered.add("UDU");
        ordered.add("");
        Iterator<String> it = ordered.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if (value != null) {
                candidates.add(value.trim().toUpperCase(Locale.ROOT));
            }
        }
        if (candidates.isEmpty()) {
            candidates.add("");
        }
        return candidates;
    }

    private boolean containsCompanyNotFound() {
        return this.statusCode != null && this.statusCode.intValue() == 404 && this.response != null && this.response.toLowerCase(Locale.ROOT).contains("company not found");
    }

    private boolean hasNextCompanyCandidate(List<String> candidates, String current) {
        int index = candidates.indexOf(current);
        return index >= 0 && index + 1 < candidates.size();
    }

    private String hashOrEmpty(String value) {
        if (value == null || value.isEmpty()) {
            return "empty";
        }
        return Integer.toHexString(value.hashCode());
    }

    private boolean shouldRetry(int statusCode) {
        return statusCode == 408 || statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    private void syncApiConfig(HttpURLConnection conn, URL candidateUrl, long durationMs) {
        if (conn == null || candidateUrl == null) {
            return;
        }
        String publicBaseUrl = headerValue(conn, "X-Savera-Public-Base-Url");
        String localBaseUrl = headerValue(conn, "X-Savera-Local-Base-Url");
        String preferredRoute = headerValue(conn, "X-Savera-Preferred-Route");
        String activeBaseUrl = ApiEndpointResolver.apiBaseUrl(candidateUrl);
        this.localStorage.syncApiConfig(publicBaseUrl, localBaseUrl, preferredRoute, activeBaseUrl);
        boolean usedPublicRoute = false;
        boolean requestSucceeded = this.statusCode != null && this.statusCode.intValue() >= 200 && this.statusCode.intValue() <= 299;
        if (!publicBaseUrl.isEmpty() && publicBaseUrl.equalsIgnoreCase(activeBaseUrl)) {
            usedPublicRoute = true;
        }
        boolean hasLocalRoute = true ^ localBaseUrl.isEmpty();
        if (requestSucceeded && usedPublicRoute && hasLocalRoute && durationMs >= SLOW_PUBLIC_RESPONSE_MS) {
            this.localStorage.setApiActiveBaseUrl(localBaseUrl);
        }
    }

    private String headerValue(HttpURLConnection conn, String name) {
        String value = conn.getHeaderField(name);
        return value == null ? "" : value.trim();
    }

    private void sleepBeforeRetry(int attempt) {
        long delay = attempt * RETRY_BACKOFF_BASE_MS;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
