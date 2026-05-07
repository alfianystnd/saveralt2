package id.icapps.savera;

import android.content.Context;
import android.util.Log;
import android.text.TextUtils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPOutputStream;

public class Http {
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final long RETRY_BACKOFF_MAX_MS = 8_000L;
    Context context;
    private String url, method = "GET", data = null, response = null;
    private Integer statusCode = 0;
    private Boolean token = false;
    private LocalStorage localStorage;
    private int maxRetries = 0;
    private long retryBaseDelayMs = 700L;
    private int attemptCount = 0;
    private String idempotencyKey = "";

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

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey == null ? "" : idempotencyKey.trim();
    }

    public void setRetryPolicy(int maxRetries, long retryBaseDelayMs) {
        this.maxRetries = Math.max(0, maxRetries);
        this.retryBaseDelayMs = Math.max(100L, retryBaseDelayMs);
    }

    public void enableResilientRetries() {
        setRetryPolicy(2, 700L);
    }

    public int getAttemptCount() {
        return this.attemptCount;
    }

    public String getResponse() {
        return this.response;
    }

    public Integer getStatusCode() {
        return this.statusCode;
    }

    public String getResolvedUrl() {
        return this.url;
    }

    private boolean methodAllowsRequestBody() {
        return "POST".equals(this.method)
                || "PUT".equals(this.method)
                || "PATCH".equals(this.method)
                || "DELETE".equals(this.method);
    }

    public void send() {
        String tokenValue = this.token ? this.localStorage.getToken() : "";
        List<String> candidates = ApiRouteManager.buildCandidateUrls(this.context, this.url, this.token, tokenValue);
        if (candidates.isEmpty()) {
            candidates = new ArrayList<>();
            candidates.add(this.url);
        }

        int attemptsPerRoute = Math.max(1, this.maxRetries + 1);
        this.attemptCount = 0;

        for (int i = 0; i < candidates.size(); i++) {
            String candidateUrl = candidates.get(i);
            for (int attempt = 1; attempt <= attemptsPerRoute; attempt++) {
                this.attemptCount++;
                AttemptResult result = sendAttempt(candidateUrl, tokenValue);
                this.statusCode = result.statusCode;
                this.response = result.response;
                ApiRouteManager.reportRequestOutcome(candidateUrl, this.statusCode, result.latencyMs);

                if (isHealthyRouteStatus(this.statusCode)) {
                    ApiRouteManager.markBaseHealthy(this.context, candidateUrl);
                }
                maybeApplyRemoteRouteConfig();

                boolean success = this.statusCode >= 200 && this.statusCode < 300;
                if (success) {
                    this.url = candidateUrl;
                    return;
                }

                boolean canRetrySameRoute = attempt < attemptsPerRoute && isRetriableStatusCode(this.statusCode);
                if (canRetrySameRoute) {
                    sleepBackoff(attempt);
                    continue;
                }
                break;
            }

            boolean hasNext = i < candidates.size() - 1;
            if (!hasNext || !shouldRetryOnOtherRoute(this.statusCode)) {
                this.url = candidateUrl;
                return;
            }
        }
    }

    private AttemptResult sendAttempt(String candidateUrl, String tokenValue) {
        HttpURLConnection conn = null;
        long startedAt = System.currentTimeMillis();
        try {
            URL sUrl = new URL(candidateUrl);
            conn = (HttpURLConnection) sUrl.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setDoInput(true);
            conn.setRequestMethod(this.method);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Connection", "close");
            conn.setRequestProperty("company", this.context.getResources().getString(R.string.base_company));

            String routeBase = extractApiBase(candidateUrl);
            if (!TextUtils.isEmpty(routeBase)) {
                conn.setRequestProperty("X-Route-Base", routeBase);
            }

            if (this.token) {
                conn.setRequestProperty("Authorization", "Bearer " + tokenValue);
            }

            String resolvedIdempotencyKey = resolveIdempotencyKey(candidateUrl);
            if (!TextUtils.isEmpty(resolvedIdempotencyKey)) {
                conn.setRequestProperty("Idempotency-Key", resolvedIdempotencyKey);
                conn.setRequestProperty("X-Idempotency-Key", resolvedIdempotencyKey);
            }

            if (methodAllowsRequestBody()) {
                conn.setDoOutput(true);
            }

            if (this.data != null && methodAllowsRequestBody()) {
                conn.setRequestProperty("Content-Encoding", "gzip");
                byte[] rawPayload = data.getBytes(StandardCharsets.UTF_8);
                OutputStream os = conn.getOutputStream();
                GZIPOutputStream gzipOutputStream = new GZIPOutputStream(os);
                gzipOutputStream.write(rawPayload);
                gzipOutputStream.finish();
                gzipOutputStream.flush();
                gzipOutputStream.close();
            }

            int code = conn.getResponseCode();
            String body = readResponseBody(conn, code);

            Log.d("HttpURL", "Url: " + sUrl);
            Log.d("HttpURL", "status: " + code);
            if (BuildConfig.DEBUG && this.data != null && this.data.length() <= 2048) {
                Log.d("HttpURL", "request: " + this.data);
            }
            if (BuildConfig.DEBUG && body != null && body.length() <= 2048) {
                Log.d("HttpURL", "response: " + body);
            }
            long latencyMs = Math.max(0L, System.currentTimeMillis() - startedAt);
            return new AttemptResult(code, body, latencyMs);
        } catch (IOException e) {
            Log.e("HttpURL", "Request failed: " + candidateUrl, e);
            long latencyMs = Math.max(0L, System.currentTimeMillis() - startedAt);
            return new AttemptResult(0, "", latencyMs);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readResponseBody(HttpURLConnection conn, int statusCode) throws IOException {
        InputStreamReader isr = null;
        if (statusCode >= 200 && statusCode <= 299) {
            java.io.InputStream input = conn.getInputStream();
            if (input != null) {
                isr = new InputStreamReader(input, StandardCharsets.UTF_8);
            }
        } else if (conn.getErrorStream() != null) {
            isr = new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8);
        }

        if (isr == null) {
            return "";
        }

        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();
        return sb.toString();
    }

    private boolean shouldRetryOnOtherRoute(int statusCode) {
        if (statusCode == 404) {
            return true;
        }
        return isRetriableStatusCode(statusCode);
    }

    private boolean isRetriableStatusCode(int statusCode) {
        return statusCode == 0
                || statusCode == 408
                || statusCode == 425
                || statusCode == 429
                || statusCode == 500
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504;
    }

    private boolean isHealthyRouteStatus(int statusCode) {
        return statusCode >= 200 && statusCode < 500 && statusCode != 404;
    }

    private String extractApiBase(String value) {
        if (TextUtils.isEmpty(value)) {
            return "";
        }
        String lower = value.toLowerCase(Locale.ROOT);
        int idx = lower.indexOf("/api");
        if (idx <= 0) {
            return "";
        }
        return value.substring(0, idx + 4);
    }

    private void sleepBackoff(int attempt) {
        long rawDelay = this.retryBaseDelayMs * (1L << Math.max(0, attempt - 1));
        long delay = Math.min(RETRY_BACKOFF_MAX_MS, rawDelay);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private void maybeApplyRemoteRouteConfig() {
        if (this.statusCode < 200 || this.statusCode >= 300 || this.response == null) {
            return;
        }

        String payload = this.response.trim();
        if (!payload.startsWith("{")) {
            return;
        }

        try {
            ApiRouteManager.applyRemoteRoutingConfig(this.context, new JSONObject(payload));
        } catch (Exception ignored) {
            // Ignore invalid payload to keep request flow stable.
        }
    }

    private String resolveIdempotencyKey(String candidateUrl) {
        if (!methodAllowsRequestBody()) {
            return "";
        }

        if (!TextUtils.isEmpty(this.idempotencyKey)) {
            return this.idempotencyKey;
        }

        if (TextUtils.isEmpty(this.data)) {
            return "";
        }

        String endpointPath = extractApiPathForIdempotency(candidateUrl);
        String payloadHash = sha256Hex(this.data);
        if (TextUtils.isEmpty(payloadHash)) {
            return "";
        }
        String signature = this.method + "|" + endpointPath + "|" + payloadHash;
        String digest = sha256Hex(signature);
        if (TextUtils.isEmpty(digest)) {
            return "";
        }
        return "mbl-" + digest.substring(0, Math.min(40, digest.length()));
    }

    private String extractApiPathForIdempotency(String candidateUrl) {
        if (TextUtils.isEmpty(candidateUrl)) {
            return "/";
        }
        String lower = candidateUrl.toLowerCase(Locale.ROOT);
        int apiIdx = lower.indexOf("/api/");
        if (apiIdx >= 0) {
            return candidateUrl.substring(apiIdx + 4);
        }
        if (lower.endsWith("/api")) {
            return "/";
        }

        try {
            URL urlObj = new URL(candidateUrl);
            String path = urlObj.getPath();
            return TextUtils.isEmpty(path) ? "/" : path;
        } catch (Exception ignored) {
            return "/";
        }
    }

    private String sha256Hex(String value) {
        if (value == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format(Locale.ROOT, "%02x", b));
            }
            return hex.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    private static class AttemptResult {
        private final int statusCode;
        private final String response;
        private final long latencyMs;

        private AttemptResult(int statusCode, String response, long latencyMs) {
            this.statusCode = statusCode;
            this.response = response;
            this.latencyMs = latencyMs;
        }
    }
}
