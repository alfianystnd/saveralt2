package id.icapps.savera.activities.notifications;

import android.os.Bundle;
import android.text.TextUtils;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import id.icapps.savera.R;

public class NotificationDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_detail);

        final Toolbar toolbar = findViewById(R.id.toolbarNotificationDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detail Notifikasi");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        final TextView tvTitle = findViewById(R.id.tvNotificationDetailTitle);
        final TextView tvMeta = findViewById(R.id.tvNotificationDetailMeta);
        final WebView webView = findViewById(R.id.webNotificationDetail);

        final String title = getIntent().getStringExtra("notification_title");
        final String message = getIntent().getStringExtra("notification_message");
        final String html = getIntent().getStringExtra("notification_html");
        final String kind = getIntent().getStringExtra("notification_kind");
        final String createdAt = getIntent().getStringExtra("notification_created_at");

        tvTitle.setText(TextUtils.isEmpty(title) ? "Notifikasi" : title);
        final String metaKind = TextUtils.isEmpty(kind) ? "info" : kind;
        final String metaTime = TextUtils.isEmpty(createdAt) ? "-" : createdAt;
        tvMeta.setText(metaKind + " | " + metaTime);

        final WebSettings settings = webView.getSettings();
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setDomStorageEnabled(false);
        settings.setJavaScriptEnabled(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.loadDataWithBaseURL(null, wrapHtml(html, message), "text/html", "UTF-8", null);
    }

    private String wrapHtml(final String html, final String message) {
        String content = html;
        if (TextUtils.isEmpty(content)) {
            content = message;
        }
        if (TextUtils.isEmpty(content)) {
            content = "-";
        }

        if (!looksLikeHtml(content)) {
            content = "<p>" + TextUtils.htmlEncode(content).replace("\n", "<br/>") + "</p>";
        }

        return "<html><head>"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\" />"
                + "<style>"
                + "body{font-family:sans-serif;background:#f8fafc;color:#0f172a;padding:16px;line-height:1.6;}"
                + "table{width:100%;border-collapse:collapse;margin:12px 0;background:#ffffff;}"
                + "th,td{border:1px solid #cbd5e1;padding:10px;text-align:left;vertical-align:top;}"
                + "th{background:#e2e8f0;font-weight:700;}"
                + "p,ul,ol{margin:0 0 12px 0;}"
                + "blockquote{margin:12px 0;padding:12px 14px;background:#e0f2fe;border-left:4px solid #0284c7;}"
                + "img{max-width:100%;height:auto;}"
                + "</style></head><body>"
                + content
                + "</body></html>";
    }

    private boolean looksLikeHtml(final String value) {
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
