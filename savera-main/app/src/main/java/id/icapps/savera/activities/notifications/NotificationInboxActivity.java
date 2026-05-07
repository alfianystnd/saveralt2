package id.icapps.savera.activities.notifications;

import static id.icapps.savera.util.GB.toast;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.util.GB;

public class NotificationInboxActivity extends AppCompatActivity {
    public static final String ACTION_NOTIFICATION_STATE_CHANGED = "id.icapps.savera.notifications.STATE_CHANGED";
    public static final String EXTRA_UNREAD_COUNT = "extra_unread_count";
    private static final int NOTIFICATION_DAYS = 30;
    private static final int NOTIFICATION_LIST_LIMIT = 30;

    private ProgressBar progressBar;
    private TextView tvInboxMeta;
    private TextView tvEmpty;
    private TextView tvFilterAll;
    private TextView tvFilterUnread;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private NotificationInboxAdapter adapter;
    private LocalStorage localStorage;
    private final List<NotificationInboxItem> allItems = new ArrayList<>();
    private int unreadCount = 0;
    private boolean unreadOnly = false;

    @Override
    protected void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_inbox);

        final Toolbar toolbar = findViewById(R.id.toolbarNotificationInbox);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("List Absen 30 Hari");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressNotificationInbox);
        tvInboxMeta = findViewById(R.id.tvNotificationInboxMeta);
        tvEmpty = findViewById(R.id.tvNotificationInboxEmpty);
        tvFilterAll = findViewById(R.id.tvFilterAll);
        tvFilterUnread = findViewById(R.id.tvFilterUnread);
        recyclerView = findViewById(R.id.rvNotificationInbox);
        swipeRefreshLayout = findViewById(R.id.swipeNotificationInbox);
        localStorage = new LocalStorage(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationInboxAdapter(this::openDetail);
        recyclerView.setAdapter(adapter);
        swipeRefreshLayout.setOnRefreshListener(this::loadNotifications);
        swipeRefreshLayout.setColorSchemeColors(
                0xFF0284C7,
                0xFF0F766E,
                0xFFEA580C
        );
        tvFilterAll.setOnClickListener(v -> {
            unreadOnly = false;
            applyCurrentFilter();
        });
        tvFilterUnread.setOnClickListener(v -> {
            unreadOnly = true;
            applyCurrentFilter();
        });

        clearNotificationCacheLocal();
        loadNotifications();
    }

    private void loadNotifications() {
        setLoading(true);

        new Thread(() -> {
            final Http http = loadNotificationFeed();
            final int code = http == null ? 0 : http.getStatusCode();
            if (code >= 200 && code < 300) {
                List<NotificationInboxItem> items = new ArrayList<>();
                int parsedUnreadCount = 0;
                try {
                    final JSONObject response = new JSONObject(http.getResponse());
                    items = NotificationInboxParser.parseItems(response);
                    parsedUnreadCount = NotificationInboxParser.parseUnreadCount(response);
                    saveCache(response);
                } catch (JSONException ignored) {
                }

                final List<NotificationInboxItem> finalItems = items;
                final int finalUnreadCount = parsedUnreadCount;
                runOnUiThread(() -> {
                    setLoading(false);
                    unreadCount = finalUnreadCount;
                    tvInboxMeta.setText(finalUnreadCount > 0
                            ? finalUnreadCount + " data belum dibaca"
                            : "Menampilkan data absen 30 hari terakhir");
                    replaceItems(finalItems);
                    broadcastUnreadCount();
                });
                return;
            }

            String message = "Gagal memuat data absen";
            if (code == 401) {
                message = "Sesi login berakhir, silakan login ulang";
            } else if (code == 404) {
                message = "Endpoint notifikasi belum tersedia";
            } else if (http != null) {
                try {
                    final JSONObject response = new JSONObject(http.getResponse());
                    message = response.optString("message", message);
                } catch (JSONException ignored) {
                }
            }

            final String finalMessage = message;
            runOnUiThread(() -> {
                setLoading(false);
                if (adapter.getItemCount() == 0 && !loadCachedNotifications()) {
                    unreadCount = 0;
                    replaceItems(new ArrayList<>());
                    tvInboxMeta.setText("Tidak dapat mengambil data absen");
                    broadcastUnreadCount();
                } else {
                    tvInboxMeta.setText("Menampilkan cache terakhir");
                }
                toast(this, finalMessage, Toast.LENGTH_LONG, GB.ERROR);
            });
        }).start();
    }

    private void openDetail(final NotificationInboxItem item) {
        if (item == null) {
            return;
        }

        if (item.isUnread() && item.id > 0) {
            markNotificationReadAsync(item.id);
            item.status = 1;
            unreadCount = Math.max(0, unreadCount - 1);
            tvInboxMeta.setText(unreadCount > 0
                    ? unreadCount + " data belum dibaca"
                    : "Menampilkan data absen 30 hari terakhir");
            applyCurrentFilter();
            broadcastUnreadCount();
        }

        if (item.hasCompactAttendanceFields()) {
            return;
        }

        final Intent intent = new Intent(this, NotificationDetailActivity.class);
        intent.putExtra("notification_id", item.id);
        intent.putExtra("notification_title", item.title);
        intent.putExtra("notification_message", item.message);
        intent.putExtra("notification_html", item.htmlContent);
        intent.putExtra("notification_kind", item.kind);
        intent.putExtra("notification_created_at", item.createdAt);
        startActivity(intent);
    }

    private void markNotificationReadAsync(final long notificationId) {
        new Thread(() -> {
            final String url = ApiRouteManager.getPreferredApiBase(this) + "/notifications/" + notificationId + "/read";
            final Http http = new Http(this, url);
            http.setMethod("post");
            http.setToken(true);
            http.send();
        }).start();
    }

    private void setLoading(final boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (!loading) {
            swipeRefreshLayout.setRefreshing(false);
        }
        recyclerView.setVisibility(loading && adapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
    }

    private void updateEmptyState(final boolean empty, final String message) {
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        tvEmpty.setText(TextUtils.isEmpty(message) ? "Belum ada notifikasi" : message);
    }

    private void broadcastUnreadCount() {
        final Intent intent = new Intent(ACTION_NOTIFICATION_STATE_CHANGED);
        intent.putExtra(EXTRA_UNREAD_COUNT, unreadCount);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private boolean loadCachedNotifications() {
        final String rawCache = localStorage.getNotificationInboxCache();
        if (TextUtils.isEmpty(rawCache)) {
            return false;
        }

        try {
            final JSONObject response = new JSONObject(rawCache);
            final List<NotificationInboxItem> items = NotificationInboxParser.parseItems(response);
            unreadCount = NotificationInboxParser.parseUnreadCount(response);
            tvInboxMeta.setText(buildCachedMeta(unreadCount, localStorage.getNotificationInboxCachedAt()));
            replaceItems(items);
            broadcastUnreadCount();
            return true;
        } catch (JSONException ignored) {
            return false;
        }
    }

    private void saveCache(final JSONObject response) {
        if (response == null) {
            return;
        }
        localStorage.setNotificationInboxCache(response.toString());
        localStorage.setNotificationInboxCachedAt(System.currentTimeMillis());
    }

    private String buildCachedMeta(final int unread, final long cachedAt) {
        final String base = unread > 0
                ? unread + " data belum dibaca"
                : "Menampilkan data absen 30 hari terakhir";
        if (cachedAt <= 0L) {
            return base + " (cache)";
        }

        final long ageMinutes = Math.max(0L, (System.currentTimeMillis() - cachedAt) / 60000L);
        if (ageMinutes < 1L) {
            return base + " (cache baru saja)";
        }
        if (ageMinutes < 60L) {
            return String.format(Locale.getDefault(), "%s (cache %d menit lalu)", base, ageMinutes);
        }
        final long ageHours = Math.max(1L, ageMinutes / 60L);
        return String.format(Locale.getDefault(), "%s (cache %d jam lalu)", base, ageHours);
    }

    private Http loadNotificationFeed() {
        final String[] urls = buildNotificationUrls();
        for (final String url : urls) {
            final Http http = new Http(this, url);
            http.setMethod("get");
            http.setToken(true);
            http.send();
            final int code = http.getStatusCode();
            if (code >= 200 && code < 300) {
                return http;
            }
            if (code != 404) {
                return http;
            }
        }
        return null;
    }

    private String[] buildNotificationUrls() {
        final String base = ApiRouteManager.getPreferredApiBase(this);
        return new String[]{
                base + "/notifications?days=" + NOTIFICATION_DAYS
                        + "&limit=" + NOTIFICATION_LIST_LIMIT
                        + "&scope=attendance&compact=1&fields=nrp,jam_in,jam_out",
                base + "/notifications?days=" + NOTIFICATION_DAYS
                        + "&limit=" + NOTIFICATION_LIST_LIMIT,
                base + "/notifications?months=1"
                        + "&limit=" + NOTIFICATION_LIST_LIMIT
        };
    }

    private void clearNotificationCacheLocal() {
        localStorage.setNotificationInboxCache("");
        localStorage.setNotificationInboxCachedAt(0L);
        unreadCount = 0;
        allItems.clear();
        adapter.setItems(new ArrayList<>());
        broadcastUnreadCount();
    }

    private void replaceItems(final List<NotificationInboxItem> items) {
        allItems.clear();
        if (items != null) {
            allItems.addAll(items);
        }
        applyCurrentFilter();
    }

    private void applyCurrentFilter() {
        final List<NotificationInboxItem> visibleItems = new ArrayList<>();
        for (final NotificationInboxItem item : allItems) {
            if (!unreadOnly || item.isUnread()) {
                visibleItems.add(item);
            }
        }
        adapter.setItems(visibleItems);
        updateFilterUi();
        updateEmptyState(
                visibleItems.isEmpty(),
                unreadOnly ? "Tidak ada notifikasi yang belum dibaca" : "Belum ada notifikasi untuk ditampilkan"
        );
    }

    private void updateFilterUi() {
        styleFilter(tvFilterAll, !unreadOnly);
        styleFilter(tvFilterUnread, unreadOnly);
    }

    private void styleFilter(final TextView view, final boolean active) {
        if (view == null) {
            return;
        }
        view.setBackgroundColor(active ? 0xFFFFFFFF : 0xFFE2E8F0);
        view.setTextColor(active ? 0xFF0F172A : 0xFF334155);
    }
}
