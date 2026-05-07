package id.icapps.savera.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import id.icapps.savera.ApiRouteManager;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.R;
import id.icapps.savera.adapter.ArticleAdapter;
import id.icapps.savera.model.Article;

public class MyZonaPintar extends Fragment {
    private static final String TAG = "MyZonaPintar";
    private static final int ARTICLE_LIMIT = 30;

    private RecyclerView recyclerView;
    private ProgressBar progress;
    private TextView tvSourceStatus;
    private TextView tvFeaturedTitle;
    private TextView tvFeaturedDesc;
    private Button btnOpenFeatured;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private LocalStorage localStorage;
    private List<Article> articles;
    private ArticleAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.my_zonapintar, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        progress = view.findViewById(R.id.progress);
        tvSourceStatus = view.findViewById(R.id.tvSourceStatus);
        tvFeaturedTitle = view.findViewById(R.id.tvFeaturedTitle);
        tvFeaturedDesc = view.findViewById(R.id.tvFeaturedDesc);
        btnOpenFeatured = view.findViewById(R.id.btnOpenFeatured);

        localStorage = new LocalStorage(view.getContext());

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            assert getActivity() != null;
            ((HomeActivity) getActivity()).changeViewPagerPostition(0);
        });

        ImageButton btnReload = view.findViewById(R.id.btnReload);
        btnReload.setOnClickListener(v -> loadArticles(true));

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        articles = new ArrayList<>();
        adapter = new ArticleAdapter(articles);
        recyclerView.setAdapter(adapter);

        btnOpenFeatured.setOnClickListener(v -> openFeaturedArticle());

        loadArticles(false);
        return view;
    }

    private void loadArticles(boolean forceRefreshLocalSeed) {
        if (forceRefreshLocalSeed) {
            progress.setVisibility(View.VISIBLE);
        }
        List<Article> loaded = readArticlesFromCache();
        if (loaded.isEmpty()) {
            seedDefaultArticlesToCache();
            loaded = readArticlesFromCache();
            tvSourceStatus.setText("Sumber: konten lokal default");
        } else {
            String updatedAt = localStorage.getZonaPintarUpdatedAt();
            if (updatedAt == null || updatedAt.trim().isEmpty()) {
                tvSourceStatus.setText("Sumber: cache lokal");
            } else {
                tvSourceStatus.setText("Sumber: cache admin web (" + updatedAt + ")");
            }
        }

        applyArticles(loaded);
        fetchArticlesFromServerAsync();
    }

    private void fetchArticlesFromServerAsync() {
        if (getContext() == null || !isAdded()) {
            progress.setVisibility(View.GONE);
            return;
        }

        final Context appContext = requireContext().getApplicationContext();
        final String url = ApiRouteManager.getPreferredApiBase(requireContext()) + "/zona-pintar/articles?limit=" + ARTICLE_LIMIT;
        final LocalStorage storage = localStorage;

        new Thread(() -> {
            String statusText = "";
            List<Article> serverArticles = new ArrayList<>();
            String payloadToCache = "";
            String updatedAt = "";
            boolean success = false;

            try {
                Http http = new Http(appContext, url);
                http.setMethod("GET");
                http.setToken(true);
                http.enableResilientRetries();
                http.send();

                int statusCode = http.getStatusCode();
                String body = http.getResponse();
                if (statusCode >= 200 && statusCode < 300 && !TextUtils.isEmpty(body)) {
                    JSONObject root = new JSONObject(body);
                    JSONArray data = extractArticleArray(root);
                    if (data != null) {
                        serverArticles = parseArticles(data);
                        if (!serverArticles.isEmpty()) {
                            payloadToCache = data.toString();
                            updatedAt = formatUpdatedAtForUi(extractUpdatedAt(root));
                            if (TextUtils.isEmpty(updatedAt)) {
                                updatedAt = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date());
                            }
                            success = true;
                            statusText = "Sumber: server database (" + updatedAt + ")";
                        } else {
                            statusText = "Sumber: server kosong, pakai cache lokal";
                        }
                    } else {
                        statusText = "Sumber: format data server belum sesuai";
                    }
                } else {
                    statusText = "Sumber: cache lokal (server belum terjangkau)";
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed fetching Zona Pintar articles from server", e);
                statusText = "Sumber: cache lokal (server belum terjangkau)";
            }

            final boolean applyServerData = success;
            final List<Article> finalServerArticles = serverArticles;
            final String finalPayloadToCache = payloadToCache;
            final String finalUpdatedAt = updatedAt;
            final String finalStatusText = statusText;

            mainHandler.post(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }

                if (applyServerData) {
                    storage.setZonaPintarArticles(finalPayloadToCache);
                    storage.setZonaPintarUpdatedAt(finalUpdatedAt);
                    applyArticles(finalServerArticles);
                }

                if (!TextUtils.isEmpty(finalStatusText)) {
                    tvSourceStatus.setText(finalStatusText);
                }
                progress.setVisibility(View.GONE);
            });
        }).start();
    }

    private List<Article> parseArticles(JSONArray array) {
        List<Article> result = new ArrayList<>();
        if (array == null) {
            return result;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            result.add(new Article(
                    item.optInt("id", i + 1),
                    item.optString("title", "Tanpa Judul"),
                    item.optString("description", ""),
                    item.optString("image_url", ""),
                    item.optString("content", ""),
                    normalizeArticleDate(item)
            ));
        }
        return result;
    }

    private String normalizeArticleDate(JSONObject item) {
        String publishedAt = item.optString("published_at", "");
        if (!TextUtils.isEmpty(publishedAt)) {
            return formatUpdatedAtForUi(publishedAt);
        }
        String createdAt = item.optString("created_at", "");
        if (!TextUtils.isEmpty(createdAt)) {
            return formatUpdatedAtForUi(createdAt);
        }
        return item.optString("date", "-");
    }

    private JSONArray extractArticleArray(JSONObject root) {
        if (root == null) {
            return null;
        }

        Object dataValue = root.opt("data");
        if (dataValue instanceof JSONArray) {
            return (JSONArray) dataValue;
        }
        if (dataValue instanceof JSONObject) {
            JSONObject dataObject = (JSONObject) dataValue;
            Object items = dataObject.opt("items");
            if (items instanceof JSONArray) {
                return (JSONArray) items;
            }
            Object articles = dataObject.opt("articles");
            if (articles instanceof JSONArray) {
                return (JSONArray) articles;
            }
            Object nestedData = dataObject.opt("data");
            if (nestedData instanceof JSONArray) {
                return (JSONArray) nestedData;
            }
        }
        Object articlesValue = root.opt("articles");
        if (articlesValue instanceof JSONArray) {
            return (JSONArray) articlesValue;
        }
        Object itemsValue = root.opt("items");
        if (itemsValue instanceof JSONArray) {
            return (JSONArray) itemsValue;
        }

        return null;
    }

    private String extractUpdatedAt(JSONObject root) {
        if (root == null) {
            return "";
        }

        String topLevel = root.optString("updated_at", "");
        if (!TextUtils.isEmpty(topLevel)) {
            return topLevel;
        }

        Object dataValue = root.opt("data");
        if (dataValue instanceof JSONObject) {
            JSONObject dataObject = (JSONObject) dataValue;
            String nested = dataObject.optString("updated_at", "");
            if (!TextUtils.isEmpty(nested)) {
                return nested;
            }
        }
        return "";
    }

    private void applyArticles(List<Article> loaded) {
        articles.clear();
        articles.addAll(loaded);
        adapter.notifyDataSetChanged();
        bindFeaturedCard();
    }

    private void bindFeaturedCard() {
        if (articles.isEmpty()) {
            tvFeaturedTitle.setText("Belum ada artikel");
            tvFeaturedDesc.setText("Konten akan muncul setelah sinkronisasi dari admin web.");
            btnOpenFeatured.setEnabled(false);
            return;
        }
        Article top = articles.get(0);
        tvFeaturedTitle.setText(top.getTitle());
        tvFeaturedDesc.setText(top.getDescription());
        btnOpenFeatured.setEnabled(true);
    }

    private void openFeaturedArticle() {
        if (articles.isEmpty() || getContext() == null) {
            return;
        }
        Article article = articles.get(0);
        Intent intent = new Intent(getContext(), ArticleDetailActivity.class);
        intent.putExtra("article_id", article.getId());
        intent.putExtra("article_title", article.getTitle());
        intent.putExtra("article_content", article.getContent());
        intent.putExtra("article_date", article.getCreatedAt());
        startActivity(intent);
    }

    private List<Article> readArticlesFromCache() {
        List<Article> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(localStorage.getZonaPintarArticles());
            result.addAll(parseArticles(array));
        } catch (Exception ignored) {
        }
        return result;
    }

    private void seedDefaultArticlesToCache() {
        JSONArray array = new JSONArray();
        try {
            array.put(buildArticleJson(1,
                    "5 Tips Kerja Aman untuk Operator",
                    "Gunakan APD, cek area kerja, dan laporkan hazard sebelum mulai shift.",
                    "Gunakan APD lengkap sesuai area kerja. Cek area sebelum start, pastikan tidak ada potensi bahaya. " +
                            "Laporkan hazard sekecil apapun ke pengawas untuk ditindaklanjuti cepat.",
                    "Safety Briefing"));
            array.put(buildArticleJson(2,
                    "Protokol Fatigue di Awal Shift",
                    "Lakukan self-check, minum air cukup, dan komunikasikan kondisi tidak fit.",
                    "Sebelum mulai kerja, lakukan pengecekan kondisi fisik dan fokus. " +
                            "Jika ada gejala fatigue, segera komunikasi ke supervisor dan gunakan prosedur FTW.",
                    "Fatigue Management"));
            array.put(buildArticleJson(3,
                    "Cara Lapor Hazard yang Efektif",
                    "Foto kondisi, beri lokasi jelas, dan deskripsikan tingkat risikonya.",
                    "Laporan hazard yang bagus harus jelas: lokasi, kronologi, dampak, dan rekomendasi awal. " +
                            "Semakin lengkap data, semakin cepat mitigasi dilakukan oleh tim HSE.",
                    "HSE Update"));

            localStorage.setZonaPintarArticles(array.toString());
            localStorage.setZonaPintarUpdatedAt(new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date()));
        } catch (Exception ignored) {
        }
    }

    private JSONObject buildArticleJson(int id, String title, String description, String content, String category) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("title", title);
        obj.put("description", description);
        obj.put("content", content);
        obj.put("category", category);
        obj.put("image_url", "");
        obj.put("created_at", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        return obj;
    }

    private String formatUpdatedAtForUi(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return "";
        }

        String value = raw.trim();
        String[] patterns = new String[]{
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
        };

        for (String pattern : patterns) {
            try {
                SimpleDateFormat inFormat = new SimpleDateFormat(pattern, Locale.US);
                Date parsed = inFormat.parse(value);
                if (parsed != null) {
                    return new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(parsed);
                }
            } catch (Exception ignored) {
            }
        }

        return value;
    }
}
