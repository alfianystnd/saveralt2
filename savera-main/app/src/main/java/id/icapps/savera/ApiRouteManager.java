package id.icapps.savera;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ApiRouteManager {
    private static final String TAG = "ApiRouteManager";
    private static final int CONNECT_TIMEOUT_MS = 6_000;
    private static final int READ_TIMEOUT_MS = 8_000;
    private static final long ROUTE_CONFIG_REFRESH_MS = 3 * 60_000L;
    private static final long ROUTE_SCORE_TTL_MS = 45 * 60_000L;
    private static final long ROUTE_COOLDOWN_BASE_MS = 12_000L;
    private static final long ROUTE_COOLDOWN_MAX_MS = 5 * 60_000L;
    private static final Object ROUTE_SCORE_LOCK = new Object();
    private static final Map<String, RouteScoreState> ROUTE_SCORES = new HashMap<>();
    private static final Object ROUTE_REFRESH_LOCK = new Object();
    private static boolean routeRefreshInProgress = false;
    private static final String[] PRIMARY_KEYS = new String[]{
            "primary_base_url",
            "api_primary_base_url",
            "main_base_url",
            "base_url_primary",
            "primary_url"
    };
    private static final String[] SECONDARY_KEYS = new String[]{
            "secondary_base_url",
            "api_secondary_base_url",
            "backup_base_url",
            "base_url_secondary",
            "secondary_url"
    };
    private static final String[] LOCAL_BASE_KEYS = new String[]{
            "local_base_url",
            "api_local_base_url",
            "local_api_base_url",
            "local_api_url",
            "api_local_url",
            "local_server_url",
            "server_local_url",
            "server_local_base_url",
            "local_endpoint",
            "endpoint_local"
    };
    private static final String[] LOCAL_IP_KEYS = new String[]{
            "local_ip",
            "api_local_ip",
            "server_local_ip",
            "ip_local",
            "local_host",
            "server_local_host"
    };
    private static final String[] LOCAL_PORT_KEYS = new String[]{
            "local_port",
            "api_local_port",
            "server_local_port",
            "port_local"
    };
    private static final String[] FEATURE_FLAGS_KEYS = new String[]{
            "feature_flags",
            "flags",
            "featureFlags"
    };
    private static final String[] SLEEP_REST_BONUS_ENABLED_KEYS = new String[]{
            "sleep_rest_bonus_enabled",
            "enable_sleep_rest_bonus",
            "sleep_rest_bonus",
            "rest_sleep_bonus_enabled"
    };

    private ApiRouteManager() {
    }

    public static List<String> resolveApiBases(Context context, boolean allowRouteConfigRefresh, String token) {
        LocalStorage localStorage = new LocalStorage(context);
        if (allowRouteConfigRefresh && !TextUtils.isEmpty(token)) {
            maybeRefreshRouteConfig(context, localStorage, token);
        }
        return resolveApiBasesNoRefresh(context, localStorage);
    }

    public static List<String> buildApiUrlsForPath(Context context,
                                                   String apiPath,
                                                   boolean allowRouteConfigRefresh,
                                                   String token) {
        String path = normalizePath(apiPath);
        List<String> bases = resolveApiBases(context, allowRouteConfigRefresh, token);
        Set<String> urls = new LinkedHashSet<>();
        for (String base : bases) {
            urls.add(base + path);
        }
        return new ArrayList<>(urls);
    }

    public static List<String> buildCandidateUrls(Context context,
                                                  String originalUrl,
                                                  boolean allowRouteConfigRefresh,
                                                  String token) {
        List<String> candidates = new ArrayList<>();
        if (TextUtils.isEmpty(originalUrl)) {
            return candidates;
        }

        List<String> bases = resolveApiBases(context, allowRouteConfigRefresh, token);
        String apiPath = extractApiPath(originalUrl, bases);
        if (TextUtils.isEmpty(apiPath)) {
            candidates.add(originalUrl);
            return candidates;
        }

        Set<String> dedup = new LinkedHashSet<>();
        for (String base : bases) {
            dedup.add(base + apiPath);
        }
        dedup.add(originalUrl);
        candidates.addAll(dedup);
        return candidates;
    }

    public static List<String> buildImageUrls(Context context, String relativePath) {
        List<String> imageUrls = new ArrayList<>();
        if (TextUtils.isEmpty(relativePath)) {
            return imageUrls;
        }

        String cleanPath = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        Set<String> dedup = new LinkedHashSet<>();
        for (String apiBase : resolveApiBases(context, false, "")) {
            String imageBase = apiBase.replace("/api", "/image");
            dedup.add(imageBase + "/" + cleanPath);
        }
        imageUrls.addAll(dedup);
        return imageUrls;
    }

    public static String getPreferredApiBase(Context context) {
        List<String> bases = resolveApiBases(context, false, "");
        if (bases.isEmpty()) {
            return normalizeApiBase(context.getString(R.string.base_url));
        }
        return bases.get(0);
    }

    public static String getPreferredApiUrl(Context context, String apiPath) {
        return getPreferredApiBase(context) + normalizePath(apiPath);
    }

    public static void markBaseHealthy(Context context, String url) {
        if (TextUtils.isEmpty(url)) {
            return;
        }

        String normalized = normalizeApiBase(url);
        if (!TextUtils.isEmpty(normalized)) {
            new LocalStorage(context).setApiLastGoodBaseUrl(normalized);
            return;
        }

        int apiIdx = url.toLowerCase(Locale.ROOT).indexOf("/api");
        if (apiIdx > 0) {
            String base = normalizeApiBase(url.substring(0, apiIdx + 4));
            if (!TextUtils.isEmpty(base)) {
                new LocalStorage(context).setApiLastGoodBaseUrl(base);
            }
        }
    }

    public static void reportRequestOutcome(String url, int statusCode, long latencyMs) {
        String base = normalizeApiBase(url);
        if (TextUtils.isEmpty(base)) {
            return;
        }

        long now = System.currentTimeMillis();
        synchronized (ROUTE_SCORE_LOCK) {
            cleanupExpiredRouteScores(now);
            RouteScoreState state = ROUTE_SCORES.get(base);
            if (state == null) {
                state = new RouteScoreState();
                ROUTE_SCORES.put(base, state);
            }
            state.lastUpdatedAt = now;
            state.lastLatencyMs = Math.max(0L, latencyMs);

            if (isHealthyStatus(statusCode)) {
                state.consecutiveFailures = 0;
                state.cooldownUntil = 0L;
                state.score = clampScore(state.score + successBoost(statusCode, latencyMs));
                state.lastSuccessAt = now;
                return;
            }

            state.consecutiveFailures += 1;
            state.score = clampScore(state.score - failurePenalty(statusCode));
            long cooldown = computeCooldownMs(statusCode, state.consecutiveFailures);
            state.cooldownUntil = Math.max(state.cooldownUntil, now + cooldown);
        }
    }

    private static List<String> resolveApiBasesNoRefresh(Context context, LocalStorage storage) {
        Set<String> dedup = new LinkedHashSet<>();
        addBase(dedup, storage.getApiLastGoodBaseUrl());
        addBase(dedup, storage.getApiLocalBaseUrl());
        addBase(dedup, storage.getApiPrimaryBaseUrl());
        addBase(dedup, storage.getApiSecondaryBaseUrl());
        addBase(dedup, context.getString(R.string.base_url));
        addBase(dedup, context.getString(R.string.base_url_secondary));
        return sortBasesByRouteScore(new ArrayList<>(dedup));
    }

    private static void addBase(Set<String> destination, String value) {
        String normalized = normalizeApiBase(value);
        if (!TextUtils.isEmpty(normalized)) {
            destination.add(normalized);
        }
    }

    private static String normalizeApiBase(String value) {
        if (TextUtils.isEmpty(value)) {
            return "";
        }

        String normalized = value.trim();
        if (TextUtils.isEmpty(normalized) || "null".equalsIgnoreCase(normalized)) {
            return "";
        }

        if (!normalized.contains("://")) {
            normalized = "http://" + normalized;
        }

        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.endsWith("/api")) {
            return normalized;
        }
        if (lower.contains("/api/")) {
            int idx = lower.indexOf("/api/");
            return normalized.substring(0, idx + 4);
        }
        return normalized + "/api";
    }

    private static String normalizePath(String path) {
        if (TextUtils.isEmpty(path)) {
            return "";
        }
        if (path.startsWith("/")) {
            return path;
        }
        return "/" + path;
    }

    private static String extractApiPath(String originalUrl, List<String> bases) {
        if (TextUtils.isEmpty(originalUrl)) {
            return "";
        }

        if (originalUrl.startsWith("/")) {
            return originalUrl;
        }

        String lowerUrl = originalUrl.toLowerCase(Locale.ROOT);
        for (String base : bases) {
            String lowerBase = base.toLowerCase(Locale.ROOT);
            if (lowerUrl.equals(lowerBase)) {
                return "";
            }
            if (lowerUrl.startsWith(lowerBase + "/")) {
                return originalUrl.substring(base.length());
            }
        }

        int apiIdx = lowerUrl.indexOf("/api/");
        if (apiIdx >= 0) {
            return originalUrl.substring(apiIdx + 4);
        }

        if (lowerUrl.endsWith("/api")) {
            return "";
        }

        return "";
    }

    private static void maybeRefreshRouteConfig(Context context, LocalStorage storage, String token) {
        long now = System.currentTimeMillis();
        long lastChecked = storage.getApiRouteConfigCheckedAt();
        if (now - lastChecked < ROUTE_CONFIG_REFRESH_MS) {
            return;
        }

        synchronized (ROUTE_REFRESH_LOCK) {
            if (routeRefreshInProgress) {
                return;
            }

            long latestCheck = storage.getApiRouteConfigCheckedAt();
            if (now - latestCheck < ROUTE_CONFIG_REFRESH_MS) {
                return;
            }

            routeRefreshInProgress = true;
        }

        try {
            storage.setApiRouteConfigCheckedAt(now);
            fetchRouteConfig(context, storage, token);
        } finally {
            synchronized (ROUTE_REFRESH_LOCK) {
                routeRefreshInProgress = false;
            }
        }
    }

    private static void fetchRouteConfig(Context context, LocalStorage storage, String token) {
        List<String> bases = resolveApiBasesNoRefresh(context, storage);
        String company = context.getString(R.string.base_company);
        for (String base : bases) {
            JSONObject routeConfig = requestRouteConfig(base, token, company);
            if (routeConfig == null) {
                continue;
            }

            applyRouteConfig(storage, routeConfig);
            storage.setApiLastGoodBaseUrl(base);
            return;
        }
    }

    private static JSONObject requestRouteConfig(String apiBase, String token, String company) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(apiBase + "/route-config");
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Connection", "close");
            if (!TextUtils.isEmpty(company)) {
                conn.setRequestProperty("company", company);
            }
            conn.setRequestProperty("Authorization", "Bearer " + token);

            int code = conn.getResponseCode();
            if (code != 200 || conn.getInputStream() == null) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            return new JSONObject(sb.toString());
        } catch (Exception e) {
            Log.w(TAG, "Route config fetch failed from " + apiBase, e);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static void applyRemoteRoutingConfig(Context context, JSONObject payload) {
        if (context == null || payload == null) {
            return;
        }

        try {
            JSONObject routeConfig = payload;
            if (payload.has("route_config") && !payload.isNull("route_config")
                    && payload.opt("route_config") instanceof JSONObject) {
                routeConfig = payload.getJSONObject("route_config");
            }

            LocalStorage storage = new LocalStorage(context.getApplicationContext());
            applyRouteConfig(storage, routeConfig);
        } catch (Exception e) {
            Log.w(TAG, "Ignore invalid remote route config payload", e);
        }
    }

    private static void applyRouteConfig(LocalStorage storage, JSONObject routeConfig) {
        try {
            String primary = normalizeApiBase(optByAliases(routeConfig, PRIMARY_KEYS));
            String secondary = normalizeApiBase(optByAliases(routeConfig, SECONDARY_KEYS));
            String localBase = normalizeApiBase(optByAliases(routeConfig, LOCAL_BASE_KEYS));
            String localIp = optByAliases(routeConfig, LOCAL_IP_KEYS);
            String localPort = optByAliases(routeConfig, LOCAL_PORT_KEYS);
            Boolean sleepRestBonusEnabled = optBooleanByAliases(routeConfig, SLEEP_REST_BONUS_ENABLED_KEYS);
            if (sleepRestBonusEnabled == null) {
                JSONObject featureFlags = optJSONObjectByAliases(routeConfig, FEATURE_FLAGS_KEYS);
                sleepRestBonusEnabled = optBooleanByAliases(featureFlags, SLEEP_REST_BONUS_ENABLED_KEYS);
            }

            if (TextUtils.isEmpty(localBase)) {
                localBase = normalizeApiBase(buildLocalBaseFromIpPort(localIp, localPort));
            }

            if (!TextUtils.isEmpty(primary)) {
                storage.setApiPrimaryBaseUrl(primary);
            }
            if (!TextUtils.isEmpty(secondary)) {
                storage.setApiSecondaryBaseUrl(secondary);
            }
            if (!TextUtils.isEmpty(localBase)) {
                storage.setApiLocalBaseUrl(localBase);
            }
            if (sleepRestBonusEnabled != null) {
                storage.setSleepRestBonusEnabled(sleepRestBonusEnabled);
            }
        } catch (JSONException e) {
            Log.w(TAG, "Failed parsing route config payload", e);
        }
    }

    private static String optByAliases(JSONObject obj, String[] keys) throws JSONException {
        for (String key : keys) {
            String value = optClean(obj, key);
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }
        return "";
    }

    private static String optClean(JSONObject obj, String key) throws JSONException {
        if (!obj.has(key) || obj.isNull(key)) {
            return "";
        }
        String value = obj.getString(key);
        if (TextUtils.isEmpty(value) || "null".equalsIgnoreCase(value.trim())) {
            return "";
        }
        return value.trim();
    }

    private static JSONObject optJSONObjectByAliases(JSONObject obj, String[] keys) {
        if (obj == null || keys == null) {
            return null;
        }
        for (String key : keys) {
            if (TextUtils.isEmpty(key) || !obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object value = obj.opt(key);
            if (value instanceof JSONObject) {
                return (JSONObject) value;
            }
        }
        return null;
    }

    private static Boolean optBooleanByAliases(JSONObject obj, String[] keys) {
        if (obj == null || keys == null) {
            return null;
        }
        for (String key : keys) {
            if (TextUtils.isEmpty(key) || !obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Boolean parsed = parseFlexibleBoolean(obj.opt(key));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private static Boolean parseFlexibleBoolean(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Boolean) {
            return (Boolean) raw;
        }
        if (raw instanceof Number) {
            return ((Number) raw).intValue() != 0;
        }

        String text = String.valueOf(raw).trim().toLowerCase(Locale.ROOT);
        if (TextUtils.isEmpty(text) || "null".equals(text)) {
            return null;
        }

        if ("1".equals(text) || "true".equals(text) || "yes".equals(text) || "y".equals(text) || "on".equals(text)) {
            return true;
        }
        if ("0".equals(text) || "false".equals(text) || "no".equals(text) || "n".equals(text) || "off".equals(text)) {
            return false;
        }
        return null;
    }

    private static String buildLocalBaseFromIpPort(String localIp, String localPort) {
        if (TextUtils.isEmpty(localIp)) {
            return "";
        }

        String base = localIp.trim();
        if (!base.contains("://")) {
            base = "http://" + base;
        }

        if (!TextUtils.isEmpty(localPort) && !base.matches(".*:[0-9]+$")) {
            base = base + ":" + localPort.trim();
        }

        return base;
    }

    private static List<String> sortBasesByRouteScore(List<String> bases) {
        if (bases == null || bases.size() <= 1) {
            return bases;
        }

        long now = System.currentTimeMillis();
        Map<String, Integer> defaultOrder = new HashMap<>();
        for (int i = 0; i < bases.size(); i++) {
            defaultOrder.put(bases.get(i), i);
        }

        synchronized (ROUTE_SCORE_LOCK) {
            cleanupExpiredRouteScores(now);
        }

        Collections.sort(bases, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                RouteScoreState sa;
                RouteScoreState sb;
                synchronized (ROUTE_SCORE_LOCK) {
                    sa = ROUTE_SCORES.get(a);
                    sb = ROUTE_SCORES.get(b);
                }

                boolean aCooling = sa != null && sa.cooldownUntil > now;
                boolean bCooling = sb != null && sb.cooldownUntil > now;
                if (aCooling != bCooling) {
                    return aCooling ? 1 : -1;
                }

                int scoreA = sa == null ? 0 : sa.score;
                int scoreB = sb == null ? 0 : sb.score;
                if (scoreA != scoreB) {
                    return Integer.compare(scoreB, scoreA);
                }

                long successA = sa == null ? 0L : sa.lastSuccessAt;
                long successB = sb == null ? 0L : sb.lastSuccessAt;
                if (successA != successB) {
                    return Long.compare(successB, successA);
                }

                return Integer.compare(defaultOrder.get(a), defaultOrder.get(b));
            }
        });

        return bases;
    }

    private static void cleanupExpiredRouteScores(long nowMs) {
        List<String> keys = new ArrayList<>(ROUTE_SCORES.keySet());
        for (String key : keys) {
            RouteScoreState state = ROUTE_SCORES.get(key);
            if (state == null) {
                continue;
            }
            if (nowMs - state.lastUpdatedAt > ROUTE_SCORE_TTL_MS) {
                ROUTE_SCORES.remove(key);
            }
        }
    }

    private static boolean isHealthyStatus(int statusCode) {
        return statusCode >= 200 && statusCode < 500 && statusCode != 404;
    }

    private static int successBoost(int statusCode, long latencyMs) {
        int boost;
        if (statusCode >= 200 && statusCode < 300) {
            boost = 16;
        } else if (statusCode >= 300 && statusCode < 400) {
            boost = 10;
        } else {
            boost = 6;
        }

        if (latencyMs > 0 && latencyMs <= 700) {
            boost += 6;
        } else if (latencyMs > 700 && latencyMs <= 1500) {
            boost += 2;
        } else if (latencyMs >= 3000) {
            boost -= 4;
        }
        return boost;
    }

    private static int failurePenalty(int statusCode) {
        if (statusCode == 0) {
            return 20;
        }
        if (statusCode == 404) {
            return 30;
        }
        if (statusCode == 429) {
            return 24;
        }
        if (statusCode == 503 || statusCode == 504) {
            return 28;
        }
        if (statusCode == 502 || statusCode == 500) {
            return 24;
        }
        if (statusCode == 408 || statusCode == 425) {
            return 18;
        }
        if (statusCode == 401 || statusCode == 403) {
            return 8;
        }
        if (statusCode >= 500) {
            return 22;
        }
        return 12;
    }

    private static long computeCooldownMs(int statusCode, int consecutiveFailures) {
        int step = Math.max(0, consecutiveFailures - 1);
        long cooldown = ROUTE_COOLDOWN_BASE_MS * (1L << Math.min(4, step));

        if (statusCode == 404) {
            cooldown = Math.max(cooldown, 120_000L);
        } else if (statusCode == 429) {
            cooldown = Math.max(cooldown, 60_000L);
        } else if (statusCode == 503 || statusCode == 504) {
            cooldown = Math.max(cooldown, 45_000L);
        } else if (statusCode == 0) {
            cooldown = Math.max(cooldown, 20_000L);
        } else if (statusCode == 401 || statusCode == 403) {
            cooldown = Math.max(cooldown, 5_000L);
        }

        return Math.min(ROUTE_COOLDOWN_MAX_MS, cooldown);
    }

    private static int clampScore(int value) {
        return Math.max(-200, Math.min(200, value));
    }

    private static final class RouteScoreState {
        int score = 0;
        int consecutiveFailures = 0;
        long cooldownUntil = 0L;
        long lastUpdatedAt = 0L;
        long lastSuccessAt = 0L;
        long lastLatencyMs = 0L;
    }
}
