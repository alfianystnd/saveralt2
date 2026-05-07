package id.icapps.savera.activities.notifications;

import android.text.TextUtils;

import androidx.core.text.HtmlCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class NotificationInboxParser {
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
            items.add(item);
        }

        return items;
    }

    public static int parseUnreadCount(final JSONObject response) {
        if (response == null) {
            return 0;
        }
        return Math.max(0, response.optInt("unread_count", 0));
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
}
