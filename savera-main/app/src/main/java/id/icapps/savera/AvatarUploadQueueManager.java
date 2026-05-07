package id.icapps.savera;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.UUID;

public final class AvatarUploadQueueManager {
    private static final String TAG = "AvatarUploadQueue";
    private static final Object LOCK = new Object();
    private static final int MAX_QUEUE_ITEMS = 200;
    private static final int MAX_DEAD_LETTER_ITEMS = 100;
    private static final int DEFAULT_MAX_ATTEMPTS = 6;

    private AvatarUploadQueueManager() {
    }

    public static boolean enqueue(Context context,
                                  String localFilePath,
                                  String fileName,
                                  int companyId,
                                  int employeeId,
                                  String note) {
        if (context == null || TextUtils.isEmpty(localFilePath) || TextUtils.isEmpty(fileName)) {
            return false;
        }

        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            JSONArray queue = parseArray(storage.getAvatarUploadQueue());

            for (int i = 0; i < queue.length(); i++) {
                JSONObject row = queue.optJSONObject(i);
                if (row == null) {
                    continue;
                }
                if (localFilePath.equalsIgnoreCase(row.optString("file_path", ""))
                        && fileName.equalsIgnoreCase(row.optString("file_name", ""))) {
                    return false;
                }
            }

            if (queue.length() >= MAX_QUEUE_ITEMS) {
                JSONObject oldest = queue.optJSONObject(0);
                appendDeadLetter(storage, oldest, "queue_overflow");
                JSONArray trimmed = new JSONArray();
                for (int i = 1; i < queue.length(); i++) {
                    trimmed.put(queue.opt(i));
                }
                queue = trimmed;
            }

            long now = System.currentTimeMillis();
            JSONObject item = new JSONObject();
            try {
                item.put("id", UUID.randomUUID().toString());
                item.put("file_path", localFilePath);
                item.put("file_name", fileName);
                item.put("company_id", companyId);
                item.put("employee_id", employeeId);
                item.put("note", safe(note));
                item.put("created_at", now);
                item.put("next_retry_at", now);
                item.put("attempts", 0);
                item.put("max_attempts", DEFAULT_MAX_ATTEMPTS);
                item.put("last_status", 0);
                item.put("last_error", "");
                item.put("last_url", "");
            } catch (Exception e) {
                Log.w(TAG, "Failed building avatar queue item", e);
                return false;
            }

            queue.put(item);
            storage.setAvatarUploadQueue(queue.toString());
            return true;
        }
    }

    public static int getPendingCount(Context context) {
        if (context == null) {
            return 0;
        }
        synchronized (LOCK) {
            return parseArray(new LocalStorage(context).getAvatarUploadQueue()).length();
        }
    }

    public static FlushResult flush(Context context, int maxItems) {
        FlushResult result = new FlushResult();
        if (context == null || maxItems <= 0) {
            return result;
        }

        synchronized (LOCK) {
            LocalStorage storage = new LocalStorage(context);
            String token = storage.getToken();
            if (TextUtils.isEmpty(token)) {
                result.pending = parseArray(storage.getAvatarUploadQueue()).length();
                return result;
            }

            JSONArray queue = parseArray(storage.getAvatarUploadQueue());
            if (queue.length() == 0) {
                return result;
            }

            JSONArray nextQueue = new JSONArray();
            long now = System.currentTimeMillis();
            int processed = 0;

            for (int i = 0; i < queue.length(); i++) {
                JSONObject item = queue.optJSONObject(i);
                if (item == null) {
                    continue;
                }

                long nextRetryAt = item.optLong("next_retry_at", 0L);
                if (processed >= maxItems || nextRetryAt > now) {
                    nextQueue.put(item);
                    continue;
                }

                processed++;
                result.attempted++;

                UploadResult upload = uploadAvatar(context, item, token);
                if (upload.success) {
                    result.succeeded++;
                    continue;
                }

                int attempts = item.optInt("attempts", 0) + 1;
                int maxAttempts = item.optInt("max_attempts", DEFAULT_MAX_ATTEMPTS);
                itemRemoveTransient(item);
                try {
                    item.put("attempts", attempts);
                    item.put("last_status", upload.statusCode);
                    item.put("last_error", trim(upload.error, 250));
                    item.put("last_url", safe(upload.usedUrl));
                } catch (Exception ignored) {
                }

                if (upload.fatal || attempts >= maxAttempts) {
                    result.failed++;
                    appendDeadLetter(storage, item, upload.fatal ? "fatal" : "max_attempts_reached");
                    continue;
                }

                try {
                    item.put("next_retry_at", now + computeBackoffMs(attempts));
                } catch (Exception ignored) {
                }
                nextQueue.put(item);
            }

            storage.setAvatarUploadQueue(nextQueue.toString());
            result.pending = nextQueue.length();
            return result;
        }
    }

    private static UploadResult uploadAvatar(Context context, JSONObject item, String token) {
        String filePath = item.optString("file_path", "");
        String fileName = item.optString("file_name", "");
        int companyId = item.optInt("company_id", 0);
        int employeeId = item.optInt("employee_id", 0);

        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return UploadResult.fail(410, true, "file_not_found", "");
        }

        List<String> urls = ApiRouteManager.buildApiUrlsForPath(context, "/avatar", true, token);
        if (urls.isEmpty()) {
            urls.add(ApiRouteManager.getPreferredApiUrl(context, "/avatar"));
        }

        UploadResult last = UploadResult.fail(0, false, "no_attempt", "");
        for (String url : urls) {
            UploadResult current = uploadAvatarOnce(
                    context,
                    file,
                    fileName,
                    companyId,
                    employeeId,
                    token,
                    url
            );
            last = current;
            if (current.success) {
                ApiRouteManager.markBaseHealthy(context, url);
                return current;
            }
            if (!shouldRetry(current.statusCode)) {
                return current;
            }
        }

        return last;
    }

    private static UploadResult uploadAvatarOnce(Context context,
                                                 File file,
                                                 String fileName,
                                                 int companyId,
                                                 int employeeId,
                                                 String token,
                                                 String uploadUrl) {
        final String lineEnd = "\r\n";
        final String twoHyphens = "--";
        final String boundary = "*****";
        HttpURLConnection conn = null;
        FileInputStream fileInputStream = null;
        DataOutputStream dos = null;
        try {
            fileInputStream = new FileInputStream(file);
            URL sUrl = new URL(uploadUrl);
            conn = (HttpURLConnection) sUrl.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("ENCTYPE", "multipart/form-data");
            conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Connection", "Keep-Alive");
            conn.setRequestProperty("company", context.getResources().getString(R.string.base_company));
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setDoOutput(true);

            dos = new DataOutputStream(conn.getOutputStream());
            dos.writeBytes(twoHyphens + boundary + lineEnd);
            dos.writeBytes("Content-Disposition: form-data; name=\"photo\";filename=\"" + fileName + "\"" + lineEnd);
            dos.writeBytes(lineEnd);

            int bytesAvailable = fileInputStream.available();
            int maxBufferSize = 1024 * 1024;
            int bufferSize = Math.min(bytesAvailable, maxBufferSize);
            byte[] buffer = new byte[bufferSize];
            int bytesRead = fileInputStream.read(buffer, 0, bufferSize);
            while (bytesRead > 0) {
                dos.write(buffer, 0, bytesRead);
                bytesAvailable = fileInputStream.available();
                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                bytesRead = fileInputStream.read(buffer, 0, bufferSize);
            }

            dos.writeBytes(lineEnd);
            dos.writeBytes(twoHyphens + boundary + lineEnd);
            dos.writeBytes("Content-Disposition: form-data; name=\"company_id\"" + lineEnd);
            dos.writeBytes(lineEnd);
            dos.writeBytes(String.valueOf(companyId));
            dos.writeBytes(lineEnd);
            dos.writeBytes(twoHyphens + boundary + lineEnd);
            dos.writeBytes("Content-Disposition: form-data; name=\"employee_id\"" + lineEnd);
            dos.writeBytes(lineEnd);
            dos.writeBytes(String.valueOf(employeeId));
            dos.writeBytes(lineEnd);
            dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);
            dos.flush();

            int status = conn.getResponseCode();
            String body = readHttpBody(conn, status);
            if (status >= 200 && status < 300) {
                return UploadResult.success(uploadUrl);
            }
            return UploadResult.fail(status, false, body, uploadUrl);
        } catch (Exception e) {
            return UploadResult.fail(0, false, e.getMessage(), uploadUrl);
        } finally {
            try {
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
                if (dos != null) {
                    dos.close();
                }
            } catch (IOException ignored) {
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean shouldRetry(int statusCode) {
        return statusCode == 0
                || statusCode == 404
                || statusCode == 408
                || statusCode == 429
                || statusCode == 502
                || statusCode == 503
                || statusCode == 504
                || statusCode >= 520;
    }

    private static String readHttpBody(HttpURLConnection conn, int statusCode) {
        try {
            InputStreamReader isr;
            if (statusCode >= 200 && statusCode <= 299) {
                if (conn.getInputStream() == null) {
                    return "";
                }
                isr = new InputStreamReader(conn.getInputStream());
            } else {
                if (conn.getErrorStream() == null) {
                    return "";
                }
                isr = new InputStreamReader(conn.getErrorStream());
            }

            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();
            return sb.toString();
        } catch (IOException ignored) {
            return "";
        }
    }

    private static void appendDeadLetter(LocalStorage storage, JSONObject source, String reason) {
        if (storage == null || source == null) {
            return;
        }
        JSONArray dead = parseArray(storage.getAvatarUploadDeadLetter());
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
        storage.setAvatarUploadDeadLetter(dead.toString());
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

    private static long computeBackoffMs(int attempts) {
        int step = Math.max(1, attempts);
        long seconds = (long) Math.min(300, 2 * Math.pow(2, Math.min(7, step)));
        return seconds * 1000L;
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

    public static class FlushResult {
        public int attempted;
        public int succeeded;
        public int failed;
        public int pending;
    }

    private static class UploadResult {
        private final boolean success;
        private final boolean fatal;
        private final int statusCode;
        private final String error;
        private final String usedUrl;

        private UploadResult(boolean success, boolean fatal, int statusCode, String error, String usedUrl) {
            this.success = success;
            this.fatal = fatal;
            this.statusCode = statusCode;
            this.error = error == null ? "" : error;
            this.usedUrl = usedUrl == null ? "" : usedUrl;
        }

        private static UploadResult success(String url) {
            return new UploadResult(true, false, 200, "", url);
        }

        private static UploadResult fail(int statusCode, boolean fatal, String error, String usedUrl) {
            return new UploadResult(false, fatal, statusCode, error, usedUrl);
        }
    }
}
