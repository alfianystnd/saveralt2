package id.icapps.savera;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class ApiUploadQueueManager {
    private static final String TAG = "ApiUploadQueue";
    private static final Object LOCK = new Object();
    private static final int MAX_QUEUE_ITEMS = 1000;
    private static final int MAX_DEAD_LETTER_ITEMS = 300;
    private static final int DEFAULT_MAX_ATTEMPTS = 8;
    private static final int PRIORITY_DEFAULT = 10;
    private static final int PRIORITY_P5M = 150;
    private static final int PRIORITY_DETAIL = 200;
    private static final int PRIORITY_SIGNAL = 300;
    private static final int PRIORITY_SUMMARY = 400;

    private ApiUploadQueueManager() {
    }

    public static boolean enqueue(Context context,
                                  String endpoint,
                                  String payload,
                                  String uniqueKey,
                                  String macAddress,
                                  String note) {
        return enqueue(context, endpoint, payload, uniqueKey, macAddress, note, DEFAULT_MAX_ATTEMPTS, false);
    }

    public static boolean enqueue(Context context,
                                  String endpoint,
                                  String payload,
                                  String uniqueKey,
                                  String macAddress,
                                  String note,
                                  int maxAttempts,
                                  boolean highPriority) {
        if (context == null || TextUtils.isEmpty(endpoint) || TextUtils.isEmpty(payload)) {
            return false;
        }

        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            JSONArray queue = parseArray(storage.getApiUploadQueue());
            String normalizedEndpoint = normalizeEndpoint(endpoint);
            String normalizedUniqueKey = safe(uniqueKey);

            for (int i = 0; i < queue.length(); i++) {
                JSONObject row = queue.optJSONObject(i);
                if (row == null) {
                    continue;
                }
                if (normalizedEndpoint.equalsIgnoreCase(row.optString("endpoint"))
                        && !TextUtils.isEmpty(normalizedUniqueKey)
                        && normalizedUniqueKey.equalsIgnoreCase(row.optString("unique_key"))) {
                    return false;
                }
            }

            if (queue.length() >= MAX_QUEUE_ITEMS) {
                int oldestIndex = findOldestIndex(queue);
                JSONObject oldest = queue.optJSONObject(oldestIndex);
                appendDeadLetter(storage, oldest, "queue_overflow");
                JSONArray trimmed = new JSONArray();
                for (int i = 0; i < queue.length(); i++) {
                    if (i == oldestIndex) {
                        continue;
                    }
                    trimmed.put(queue.opt(i));
                }
                queue = trimmed;
            }

            long now = System.currentTimeMillis();
            JSONObject item = new JSONObject();
            try {
                item.put("id", UUID.randomUUID().toString());
                item.put("endpoint", normalizedEndpoint);
                item.put("payload", payload);
                item.put("unique_key", normalizedUniqueKey);
                item.put("mac_address", safe(macAddress));
                item.put("note", safe(note));
                item.put("created_at", now);
                item.put("next_retry_at", now);
                item.put("attempts", 0);
                item.put("max_attempts", maxAttempts <= 0 ? 0 : maxAttempts);
                item.put("priority", resolvePriority(normalizedEndpoint, highPriority));
                item.put("last_status", 0);
                item.put("last_error", "");
                item.put("last_url", "");
                item.put("last_latency_ms", 0);
            } catch (Exception e) {
                Log.w(TAG, "Failed building upload queue item", e);
                return false;
            }

            queue.put(item);
            storage.setApiUploadQueue(queue.toString());
            return true;
        }
    }

    public static int getPendingCount(Context context) {
        if (context == null) {
            return 0;
        }
        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            return parseArray(storage.getApiUploadQueue()).length();
        }
    }

    public static FlushResult flush(Context context, int maxItems) {
        FlushResult result = new FlushResult();
        if (context == null || maxItems <= 0) {
            return result;
        }

        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            if (TextUtils.isEmpty(storage.getToken())) {
                result.pending = parseArray(storage.getApiUploadQueue()).length();
                return result;
            }

            JSONArray queue = parseArray(storage.getApiUploadQueue());
            if (queue.length() == 0) {
                return result;
            }

            List<JSONObject> orderedItems = new ArrayList<>();
            for (int i = 0; i < queue.length(); i++) {
                JSONObject item = queue.optJSONObject(i);
                if (item != null) {
                    orderedItems.add(item);
                }
            }
            sortQueueItems(orderedItems);

            JSONArray nextQueue = new JSONArray();
            long now = System.currentTimeMillis();
            int processed = 0;

            for (JSONObject item : orderedItems) {
                long nextRetryAt = item.optLong("next_retry_at", 0L);
                if (processed >= maxItems || nextRetryAt > now) {
                    nextQueue.put(item);
                    continue;
                }

                processed++;
                result.attempted++;

                String endpoint = normalizeEndpoint(item.optString("endpoint"));
                String payload = item.optString("payload", "");
                String url = ApiRouteManager.getPreferredApiUrl(context, endpoint);
                long startedAt = System.currentTimeMillis();

                Http http = new Http(context, url);
                http.setMethod("post");
                http.setToken(true);
                http.setData(payload);
                http.enableResilientRetries();
                http.send();

                int statusCode = http.getStatusCode();
                long latencyMs = System.currentTimeMillis() - startedAt;
                if (statusCode >= 200 && statusCode < 300) {
                    result.succeeded++;
                    continue;
                }

                if (isFatalStatus(statusCode)) {
                    result.failed++;
                    itemRemoveTransient(item);
                    try {
                        item.put("last_status", statusCode);
                        item.put("last_error", trim(http.getResponse(), 250));
                        item.put("last_url", safe(http.getResolvedUrl()));
                        item.put("last_latency_ms", latencyMs);
                    } catch (Exception ignored) {
                    }
                    appendDeadLetter(storage, item, "fatal_status_" + statusCode);
                    continue;
                }

                int attempts = item.optInt("attempts", 0) + 1;
                int maxAttempts = item.optInt("max_attempts", DEFAULT_MAX_ATTEMPTS);
                itemRemoveTransient(item);
                try {
                    item.put("attempts", attempts);
                    item.put("last_status", statusCode);
                    item.put("last_error", trim(http.getResponse(), 250));
                    item.put("last_url", safe(http.getResolvedUrl()));
                    item.put("last_latency_ms", latencyMs);
                } catch (Exception ignored) {
                }

                if (maxAttempts > 0 && attempts >= maxAttempts) {
                    result.failed++;
                    appendDeadLetter(storage, item, "max_attempts_reached");
                    continue;
                }

                try {
                    item.put("next_retry_at", now + computeBackoffMs(item, attempts, now));
                } catch (Exception ignored) {
                }

                nextQueue.put(item);
            }

            storage.setApiUploadQueue(nextQueue.toString());
            result.pending = nextQueue.length();
            return result;
        }
    }

    private static void appendDeadLetter(LocalStorage storage, JSONObject source, String reason) {
        if (storage == null || source == null) {
            return;
        }
        JSONArray dead = parseArray(storage.getApiUploadDeadLetter());
        JSONObject copy;
        try {
            copy = new JSONObject(source.toString());
        } catch (Exception e) {
            copy = new JSONObject();
            try {
                copy.put("payload_raw", safe(source.toString()));
            } catch (Exception ignored) {
            }
        }
        try {
            copy.put("dead_reason", safe(reason));
            copy.put("dead_at", System.currentTimeMillis());
        } catch (Exception ignored) {
        }
        dead.put(copy);

        if (dead.length() > MAX_DEAD_LETTER_ITEMS) {
            JSONArray trimmed = new JSONArray();
            int start = dead.length() - MAX_DEAD_LETTER_ITEMS;
            for (int i = start; i < dead.length(); i++) {
                trimmed.put(dead.opt(i));
            }
            dead = trimmed;
        }

        storage.setApiUploadDeadLetter(dead.toString());
    }

    private static void itemRemoveTransient(JSONObject item) {
        if (item == null) {
            return;
        }
        item.remove("dead_reason");
        item.remove("dead_at");
    }

    private static JSONArray parseArray(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return new JSONArray();
        }
        try {
            return new JSONArray(raw);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private static long computeBackoffMs(JSONObject item, int attempts, long nowMs) {
        String endpoint = item == null ? "" : item.optString("endpoint", "");
        long createdAt = item == null ? nowMs : item.optLong("created_at", nowMs);
        long elapsedMs = Math.max(0L, nowMs - createdAt);

        // Summary is critical: aggressive retry for first hour, then keep retrying.
        if ("/summary".equalsIgnoreCase(endpoint)) {
            if (elapsedMs < 5 * 60_000L) {
                return 15_000L;
            }
            if (elapsedMs < 60 * 60_000L) {
                return 60_000L;
            }
            return 5 * 60_000L;
        }
        if ("/network-probe".equalsIgnoreCase(endpoint)) {
            if (elapsedMs < 60 * 60_000L) {
                return 20_000L;
            }
            return 2 * 60_000L;
        }
        if ("/p5m/checkpoint".equalsIgnoreCase(endpoint)) {
            if (elapsedMs < 60 * 60_000L) {
                return 45_000L;
            }
            return 3 * 60_000L;
        }
        if ("/detail".equalsIgnoreCase(endpoint)) {
            if (elapsedMs < 10 * 60_000L) {
                return 25_000L;
            }
            if (elapsedMs < 60 * 60_000L) {
                return 60_000L;
            }
            return 3 * 60_000L;
        }

        int step = Math.max(1, attempts);
        long seconds = (long) Math.min(300, 2 * Math.pow(2, Math.min(8, step)));
        return seconds * 1000L;
    }

    private static boolean isFatalStatus(int statusCode) {
        if (statusCode <= 0) {
            return false;
        }
        if (statusCode >= 500) {
            return false;
        }
        if (statusCode == 401 || statusCode == 404 || statusCode == 408 || statusCode == 429) {
            return false;
        }
        return statusCode >= 400;
    }

    private static String normalizeEndpoint(String endpoint) {
        String value = safe(endpoint);
        if (TextUtils.isEmpty(value)) {
            return "";
        }
        return value.startsWith("/") ? value : "/" + value;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static String trim(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }

    private static int findOldestIndex(JSONArray queue) {
        if (queue == null || queue.length() == 0) {
            return 0;
        }
        int idx = 0;
        long oldest = Long.MAX_VALUE;
        for (int i = 0; i < queue.length(); i++) {
            JSONObject row = queue.optJSONObject(i);
            long createdAt = row == null ? Long.MAX_VALUE : row.optLong("created_at", Long.MAX_VALUE);
            if (createdAt < oldest) {
                oldest = createdAt;
                idx = i;
            }
        }
        return idx;
    }

    private static int resolvePriority(String endpoint, boolean highPriority) {
        int endpointPriority;
        if ("/summary".equalsIgnoreCase(endpoint)) {
            endpointPriority = PRIORITY_SUMMARY;
        } else if ("/p5m/checkpoint".equalsIgnoreCase(endpoint)) {
            endpointPriority = PRIORITY_P5M;
        } else if ("/network-probe".equalsIgnoreCase(endpoint)) {
            endpointPriority = PRIORITY_SIGNAL;
        } else if ("/detail".equalsIgnoreCase(endpoint)) {
            endpointPriority = PRIORITY_DETAIL;
        } else {
            endpointPriority = PRIORITY_DEFAULT;
        }
        return highPriority ? endpointPriority + 50 : endpointPriority;
    }

    private static void sortQueueItems(List<JSONObject> rows) {
        Collections.sort(rows, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject a, JSONObject b) {
                int pa = a == null ? 0 : a.optInt("priority", PRIORITY_DEFAULT);
                int pb = b == null ? 0 : b.optInt("priority", PRIORITY_DEFAULT);
                if (pa != pb) {
                    return Integer.compare(pb, pa);
                }

                long ca = a == null ? Long.MAX_VALUE : a.optLong("created_at", Long.MAX_VALUE);
                long cb = b == null ? Long.MAX_VALUE : b.optLong("created_at", Long.MAX_VALUE);
                if (ca != cb) {
                    return Long.compare(ca, cb);
                }

                String ia = a == null ? "" : a.optString("id", "");
                String ib = b == null ? "" : b.optString("id", "");
                return ia.compareTo(ib);
            }
        });
    }

    /**
     * Returns true if a queue item with the given endpoint + uniqueKey still exists
     * (pending or failed but not yet exhausted). Used by UI polling to detect when
     * a queued item has been successfully sent and removed.
     */
    public static boolean isPending(Context context, String endpoint, String uniqueKey) {
        if (context == null || TextUtils.isEmpty(endpoint) || TextUtils.isEmpty(uniqueKey)) {
            return false;
        }
        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            JSONArray queue = parseArray(storage.getApiUploadQueue());
            String normalizedEndpoint = normalizeEndpoint(endpoint);
            String normalizedKey = safe(uniqueKey);
            for (int i = 0; i < queue.length(); i++) {
                JSONObject item = queue.optJSONObject(i);
                if (item == null) continue;
                if (normalizedEndpoint.equalsIgnoreCase(item.optString("endpoint"))
                        && normalizedKey.equalsIgnoreCase(item.optString("unique_key"))) {
                    return true;
                }
            }
            return false;
        }
    }

    public static class FlushResult {
        public int attempted;
        public int succeeded;
        public int failed;
        public int pending;
    }
}
