package id.icapps.savera.activities.notifications;

import android.text.TextUtils;

import androidx.core.text.HtmlCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NotificationInboxParser {
    private static final Pattern NRP_PATTERN = Pattern.compile("(?i)\\b(?:nrp|nik|employee[_\\s-]*code)\\b\\s*[:=]\\s*([A-Za-z0-9._-]+)");
    private static final Pattern JAM_IN_PATTERN = Pattern.compile("(?i)\\b(?:jam\\s*in|check\\s*in|clock\\s*in|time\\s*in|in_time|jam_masuk)\\b\\s*[:=]\\s*([0-2]?\\d:[0-5]\\d(?::[0-5]\\d)?)");
    private static final Pattern JAM_OUT_PATTERN = Pattern.compile("(?i)\\b(?:jam\\s*out|check\\s*out|clock\\s*out|time\\s*out|out_time|jam_keluar)\\b\\s*[:=]\\s*([0-2]?\\d:[0-5]\\d(?::[0-5]\\d)?)");

    private NotificationInboxParser() {
    }

    public static List<NotificationInboxItem> parseItems(final JSONObject response) {
        final List<NotificationInboxItem> items = new ArrayList<>();
        if (response == null) {
            return items;
        }

        final JSONArray data = response.optJSONArray("data");
        if (data == null) {
            return items;
        }

        for (int i = 0; i < data.length(); i++) {
            final JSONObject row = data.optJSONObject(i);
            if (row == null) {
                continue;
            }
            final JSONObject payload = row.optJSONObject("payload");

            final NotificationInboxItem item = new NotificationInboxItem();
            item.id = row.optLong("id", 0L);
            item.title = optFirst(row, payload, "title", "subject", "name", "heading");
            if (TextUtils.isEmpty(item.title)) {
                item.title = "Notifikasi";
            }
            item.kind = optFirst(row, payload, "kind", "type", "category");
            item.status = row.optInt("status", row.optInt("is_read", 0) == 1 ? 1 : 0);
            item.createdAt = optFirst(row, payload, "created_at", "createdAt", "publish_at", "published_at", "date");
            item.nrp = optFirst(row, payload, "nrp", "employee_code", "nik", "nik_or_username", "employee_nrp", "code");
            item.jamIn = normalizeTime(optFirst(
                    row,
                    payload,
                    "jam_in",
                    "jamIn",
                    "check_in",
                    "checkIn",
                    "clock_in",
                    "clockIn",
                    "time_in",
                    "in_time",
                    "jam_masuk"
            ));
            item.jamOut = normalizeTime(optFirst(
                    row,
                    payload,
                    "jam_out",
                    "jamOut",
                    "check_out",
                    "checkOut",
                    "clock_out",
                    "clockOut",
                    "time_out",
                    "out_time",
                    "jam_keluar"
            ));

            final String rawHtml = optFirst(
                    row,
                    payload,
                    "message_html",
                    "html",
                    "content_html",
                    "body_html",
                    "description_html",
                    "message"
            );
            item.htmlContent = rawHtml;

            String summary = optFirst(
                    row,
                    payload,
                    "message_plain",
                    "message_text",
                    "content_text",
                    "description",
                    "message"
            );
            if (looksLikeHtml(summary)) {
                summary = HtmlCompat.fromHtml(summary, HtmlCompat.FROM_HTML_MODE_LEGACY).toString();
            }
            item.message = summary == null ? "" : summary.trim();

            fillCompactAttendanceFromText(item, rawHtml);
            if (item.hasCompactAttendanceFields()) {
                item.title = TextUtils.isEmpty(item.nrp) ? "NRP -" : item.nrp;
                item.message = "Jam In: " + defaultDash(item.jamIn) + "  |  Jam Out: " + defaultDash(item.jamOut);
                item.htmlContent = "";
            }
            items.add(item);
        }

        return items;
    }

    public static int parseUnreadCount(final JSONObject response) {
        if (response == null) {
            return 0;
        }
        final int rootUnread = response.optInt("unread_count", -1);
        if (rootUnread >= 0) {
            return rootUnread;
        }
        final JSONObject meta = response.optJSONObject("meta");
        if (meta == null) {
            return 0;
        }
        return Math.max(0, meta.optInt("unread_count", 0));
    }

    private static String optFirst(final JSONObject row, final JSONObject payload, final String... keys) {
        if (keys == null) {
            return "";
        }

        for (final String key : keys) {
            final String rowValue = optString(row, key);
            if (!TextUtils.isEmpty(rowValue)) {
                return rowValue;
            }

            final String payloadValue = optString(payload, key);
            if (!TextUtils.isEmpty(payloadValue)) {
                return payloadValue;
            }
        }
        return "";
    }

    private static String optString(final JSONObject source, final String key) {
        if (source == null || TextUtils.isEmpty(key)) {
            return "";
        }

        final String value = source.optString(key, "");
        if (TextUtils.isEmpty(value)) {
            return "";
        }

        final String trimmed = value.trim();
        return "null".equalsIgnoreCase(trimmed) ? "" : trimmed;
    }

    private static boolean looksLikeHtml(final String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }
        final String trimmed = value.trim().toLowerCase();
        return trimmed.contains("<p")
                || trimmed.contains("<br")
                || trimmed.contains("<div")
                || trimmed.contains("<table")
                || trimmed.contains("<tr")
                || trimmed.contains("<td")
                || trimmed.contains("<ul")
                || trimmed.contains("<ol")
                || trimmed.contains("<strong")
                || trimmed.contains("<html");
    }

    private static void fillCompactAttendanceFromText(final NotificationInboxItem item, final String rawHtml) {
        if (item == null) {
            return;
        }
        final String merged = mergeText(item.message, rawHtml);
        if (TextUtils.isEmpty(merged)) {
            return;
        }

        if (TextUtils.isEmpty(item.nrp)) {
            item.nrp = firstGroup(NRP_PATTERN, merged);
        }
        if (TextUtils.isEmpty(item.jamIn)) {
            item.jamIn = normalizeTime(firstGroup(JAM_IN_PATTERN, merged));
        }
        if (TextUtils.isEmpty(item.jamOut)) {
            item.jamOut = normalizeTime(firstGroup(JAM_OUT_PATTERN, merged));
        }
    }

    private static String mergeText(final String plainMessage, final String rawHtml) {
        if (TextUtils.isEmpty(plainMessage) && TextUtils.isEmpty(rawHtml)) {
            return "";
        }
        final StringBuilder builder = new StringBuilder();
        if (!TextUtils.isEmpty(plainMessage)) {
            builder.append(plainMessage.trim());
        }
        if (!TextUtils.isEmpty(rawHtml)) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(HtmlCompat.fromHtml(rawHtml, HtmlCompat.FROM_HTML_MODE_LEGACY));
        }
        return builder.toString().trim();
    }

    private static String firstGroup(final Pattern pattern, final String text) {
        if (pattern == null || TextUtils.isEmpty(text)) {
            return "";
        }
        final Matcher matcher = pattern.matcher(text);
        if (!matcher.find() || matcher.groupCount() < 1) {
            return "";
        }
        final String value = matcher.group(1);
        return value == null ? "" : value.trim();
    }

    private static String normalizeTime(final String raw) {
        if (TextUtils.isEmpty(raw)) {
            return "";
        }
        String value = raw.trim();
        int spaceIndex = value.indexOf(' ');
        if (spaceIndex > 0) {
            value = value.substring(0, spaceIndex);
        }
        if (value.length() >= 8 && value.charAt(2) == ':' && value.charAt(5) == ':') {
            return value;
        }
        if (value.length() >= 5 && value.charAt(2) == ':') {
            return value.substring(0, 5);
        }
        return value;
    }

    private static String defaultDash(final String value) {
        return TextUtils.isEmpty(value) ? "-" : value;
    }
}
