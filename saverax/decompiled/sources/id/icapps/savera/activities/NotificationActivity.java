package id.icapps.savera.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spanned;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.text.HtmlCompat;
import androidx.core.view.WindowCompat;
import androidx.core.widget.NestedScrollView;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.C1661R;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.util.C2505GB;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import p010j$.time.OffsetDateTime;
import p010j$.time.format.DateTimeFormatter;

/* loaded from: classes5.dex */
public class NotificationActivity extends AppCompatActivity {
    private static final int MAX_RETRY = 2;
    private static final long RETRY_DELAY_MS = 2000;
    private LinearLayout listContainer;
    private LocalStorage localStorage;
    private ProgressBar progress;
    private NestedScrollView scrollView;
    private TextView textEmpty;
    private TextView textHeadline;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(C1661R.layout.activity_notification_center);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(true);
        this.localStorage = new LocalStorage(this);
        this.progress = (ProgressBar) findViewById(C1661R.id.progress);
        this.scrollView = (NestedScrollView) findViewById(C1661R.id.notificationScroll);
        this.listContainer = (LinearLayout) findViewById(C1661R.id.notificationListContainer);
        this.textEmpty = (TextView) findViewById(C1661R.id.textEmpty);
        this.textHeadline = (TextView) findViewById(C1661R.id.textHeadline);
        ImageButton btnBack = (ImageButton) findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NotificationActivity.this.m462x5dcb0508(view);
            }
        });
        ImageButton btnReload = (ImageButton) findViewById(C1661R.id.btnReload);
        btnReload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NotificationActivity.this.m463x4f74ab27(view);
            }
        });
        fetchNotifications();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m462x5dcb0508(View v) {
        onBackPressed();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m463x4f74ab27(View v) {
        fetchNotifications();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        fetchNotifications();
    }

    private void fetchNotifications() {
        fetchNotificationsWithRetry(0);
    }

    private void fetchNotificationsWithRetry(final int attempt) {
        bindLoading(true);
        final String url = getString(C1661R.string.base_url) + "/notifications";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                NotificationActivity.this.m459x324d786(url, attempt);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$fetchNotificationsWithRetry$3$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m459x324d786(String url, int attempt) {
        final Http http = new Http(this, url);
        http.setMethod("get");
        http.setToken(true);
        http.setBypassCache(true);
        http.send();
        final int code = http.getStatusCode() == null ? 0 : http.getStatusCode().intValue();
        if (code >= 500 && attempt < 2) {
            try {
                Thread.sleep((attempt + 1) * RETRY_DELAY_MS);
            } catch (InterruptedException e) {
            }
            fetchNotificationsWithRetry(attempt + 1);
        } else {
            runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    NotificationActivity.this.m458x117b3167(code, http);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$fetchNotificationsWithRetry$2$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m458x117b3167(int code, Http http) {
        bindLoading(false);
        if (code == 200) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                JSONArray data = response.optJSONArray("data");
                JSONObject meta = response.optJSONObject("meta");
                bindNotifications(data, meta);
                return;
            } catch (JSONException e) {
                bindError(getString(C1661R.string.notification_error_invalid_response));
                return;
            }
        }
        if (code == 401) {
            forceLogout();
        } else if (code == 404) {
            bindError(getString(C1661R.string.notification_error_context));
        } else {
            bindHttpError(http, C1661R.string.notification_error_load);
        }
    }

    private void bindNotifications(JSONArray rows, JSONObject meta) {
        String string;
        this.listContainer.removeAllViews();
        int unreadCount = meta != null ? meta.optInt("unread_count", 0) : 0;
        TextView textView = this.textHeadline;
        if (unreadCount > 0) {
            string = getString(C1661R.string.notification_headline, new Object[]{Integer.valueOf(unreadCount)});
        } else {
            string = getString(C1661R.string.notification_headline_empty);
        }
        textView.setText(string);
        if (rows == null || rows.length() == 0) {
            this.textEmpty.setVisibility(0);
            return;
        }
        this.textEmpty.setVisibility(8);
        int i = 0;
        while (i < rows.length()) {
            JSONObject row = rows.optJSONObject(i);
            if (row != null) {
                this.listContainer.addView(createNotificationCard(row, i == 0));
            }
            i++;
        }
    }

    private View createNotificationCard(final JSONObject row, boolean first) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundResource(C1661R.drawable.bg_premium_card);
        linearLayout.setPadding(m456dp(14), m456dp(14), m456dp(14), m456dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        if (!first) {
            params.topMargin = m456dp(12);
        }
        linearLayout.setLayoutParams(params);
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView(this);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        title.setText(row.optString(ThemesContract.ThemesColumns.TITLE, getString(C1661R.string.notification_title_default)));
        title.setTextSize(14.0f);
        title.setTextColor(Color.parseColor("#111111"));
        title.setTypeface(title.getTypeface(), 1);
        header.addView(title);
        final TextView status = new TextView(this);
        final int readStatus = row.optInt("status", 0);
        status.setText(getString(readStatus == 0 ? C1661R.string.notification_status_new : C1661R.string.notification_status_read));
        status.setTextSize(10.0f);
        status.setTextColor(Color.parseColor(readStatus == 0 ? "#B45309" : "#0C8A03"));
        header.addView(status);
        linearLayout.addView(header);
        TextView date = new TextView(this);
        date.setText(formatDate(row.optString("published_at", "")));
        date.setTextSize(11.0f);
        date.setTextColor(Color.parseColor("#6B7280"));
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(-1, -2);
        dateParams.topMargin = m456dp(6);
        date.setLayoutParams(dateParams);
        linearLayout.addView(date);
        TextView body = new TextView(this);
        body.setText(renderHtml(row.optString("message_html", "")));
        body.setTextSize(12.0f);
        body.setTextColor(Color.parseColor("#2E2E2E"));
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
        bodyParams.topMargin = m456dp(10);
        body.setLayoutParams(bodyParams);
        linearLayout.addView(body);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NotificationActivity.this.m457xa123dac8(row, readStatus, status, view);
            }
        });
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$createNotificationCard$4$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m457xa123dac8(JSONObject row, int readStatus, TextView status, View v) {
        markReadIfNeeded(row.optInt(PackageConfigHelper.DB_ID, 0), readStatus, status);
    }

    private void markReadIfNeeded(int id2, int currentStatus, final TextView statusView) {
        if (id2 <= 0 || currentStatus != 0) {
            return;
        }
        final String url = getString(C1661R.string.base_url) + "/notifications/" + id2 + "/read";
        new Thread(new Runnable() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                NotificationActivity.this.m461x42421de8(url, statusView);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$markReadIfNeeded$6$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m461x42421de8(String url, final TextView statusView) {
        final Http http = new Http(this, url);
        http.setMethod("post");
        http.setData("{}");
        http.setToken(true);
        http.send();
        runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.NotificationActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                NotificationActivity.this.m460x509877c9(http, statusView);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$markReadIfNeeded$5$id-icapps-savera-activities-NotificationActivity */
    public /* synthetic */ void m460x509877c9(Http http, TextView statusView) {
        int code = http.getStatusCode() == null ? 0 : http.getStatusCode().intValue();
        if (code == 200) {
            statusView.setText(getString(C1661R.string.notification_status_read));
            statusView.setTextColor(Color.parseColor("#0C8A03"));
            fetchNotifications();
        } else if (code == 401) {
            forceLogout();
        } else if (code == 404) {
            C2505GB.toast(this, getString(C1661R.string.notification_error_context), 0, 3);
        }
    }

    private void forceLogout() {
        this.localStorage.setToken("");
        Intent intent = new Intent(this, (Class<?>) LoginActivity.class);
        intent.addFlags(268468224);
        startActivity(intent);
        finish();
    }

    private void bindLoading(boolean loading) {
        this.progress.setVisibility(loading ? 0 : 8);
        this.scrollView.setAlpha(loading ? 0.55f : 1.0f);
    }

    private void bindHttpError(Http http, int fallbackResId) {
        try {
            JSONObject response = new JSONObject(http.getResponse());
            bindError(response.optString(C2505GB.DISPLAY_MESSAGE_MESSAGE, getString(fallbackResId)));
        } catch (JSONException e) {
            bindError(getString(fallbackResId));
        }
    }

    private void bindError(String message) {
        this.textEmpty.setVisibility(0);
        this.textEmpty.setText(message);
        C2505GB.toast(this, message, 0, 3);
    }

    private Spanned renderHtml(String html) {
        String safeHtml = (html == null || IzinActivity$$ExternalSyntheticBackport0.m445m(html)) ? "<p>-</p>" : html;
        return HtmlCompat.fromHtml(safeHtml, 0);
    }

    private String formatDate(String isoDate) {
        if (isoDate == null || IzinActivity$$ExternalSyntheticBackport0.m445m(isoDate)) {
            return "-";
        }
        try {
            OffsetDateTime value = OffsetDateTime.parse(isoDate);
            return value.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", new Locale(PackageConfigHelper.DB_ID, "ID")));
        } catch (Exception e) {
            return isoDate;
        }
    }

    /* renamed from: dp */
    private int m456dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
