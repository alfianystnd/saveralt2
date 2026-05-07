package id.icapps.savera.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.Http;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.adapter.ArticleAdapter;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.externalevents.opentracks.Track;
import id.icapps.savera.model.Article;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MyZonaPintar extends Fragment {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MyZonaPintar.class);
    private ArticleAdapter articleAdapter;
    private List<Article> articleList;
    private int companyId;
    private int employeeId;
    private LinearLayout emptyState;
    private LocalStorage localStorage;
    private ProgressBar progress;
    private RecyclerView recyclerView;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(C1661R.layout.my_zonapintar, container, false);
        this.recyclerView = (RecyclerView) view.findViewById(C1661R.id.articlesRecyclerView);
        this.progress = (ProgressBar) view.findViewById(C1661R.id.progress);
        this.emptyState = (LinearLayout) view.findViewById(C1661R.id.emptyState);
        this.articleList = new ArrayList();
        this.articleAdapter = new ArticleAdapter(getContext(), this.articleList);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        this.recyclerView.setAdapter(this.articleAdapter);
        this.localStorage = new LocalStorage(view.getContext());
        if (!this.localStorage.getEmployee().isEmpty() && !IzinActivity$$ExternalSyntheticBackport0.m445m(this.localStorage.getEmployee())) {
            try {
                JSONObject jsonEmployee = new JSONObject(this.localStorage.getEmployee());
                if (jsonEmployee.has(PackageConfigHelper.DB_ID) && !jsonEmployee.getString(PackageConfigHelper.DB_ID).equals(BuildConfig.GIT_HASH_SHORT)) {
                    this.companyId = jsonEmployee.getInt("company_id");
                    this.employeeId = jsonEmployee.getInt(PackageConfigHelper.DB_ID);
                }
            } catch (JSONException e) {
                LOG.error("Error parsing employee data", (Throwable) e);
            }
        }
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyZonaPintar$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyZonaPintar.this.m1163lambda$onCreateView$0$idicappssaveraactivitiesMyZonaPintar(view2);
            }
        });
        ImageButton btnReload = (ImageButton) view.findViewById(C1661R.id.btnReload);
        btnReload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyZonaPintar$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MyZonaPintar.this.m1164lambda$onCreateView$1$idicappssaveraactivitiesMyZonaPintar(view2);
            }
        });
        loadArticles();
        return view;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-MyZonaPintar, reason: not valid java name */
    public /* synthetic */ void m1163lambda$onCreateView$0$idicappssaveraactivitiesMyZonaPintar(View v) {
        if (getActivity() != null) {
            ((HomeActivity) getActivity()).changeViewPagerPostition(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$1$id-icapps-savera-activities-MyZonaPintar, reason: not valid java name */
    public /* synthetic */ void m1164lambda$onCreateView$1$idicappssaveraactivitiesMyZonaPintar(View v) {
        loadArticles();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        loadArticles();
    }

    private void loadArticles() {
        this.progress.setVisibility(0);
        this.emptyState.setVisibility(8);
        this.recyclerView.setVisibility(8);
        final String url = getString(C1661R.string.base_url) + "/articles?company_id=" + this.companyId + "&employee_id=" + this.employeeId + "&type=Zona+Operator+Pintar";
        final Context context = getContext();
        if (context == null) {
            this.progress.setVisibility(8);
            this.emptyState.setVisibility(0);
        } else {
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.MyZonaPintar$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MyZonaPintar.this.m1162lambda$loadArticles$3$idicappssaveraactivitiesMyZonaPintar(context, url);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$loadArticles$3$id-icapps-savera-activities-MyZonaPintar, reason: not valid java name */
    public /* synthetic */ void m1162lambda$loadArticles$3$idicappssaveraactivitiesMyZonaPintar(Context context, String url) {
        final Http http = new Http(context, url);
        http.setMethod("get");
        http.setToken(true);
        http.setBypassCache(true);
        http.send();
        if (getActivity() != null && !getActivity().isFinishing() && !getActivity().isDestroyed()) {
            getActivity().runOnUiThread(new Runnable() { // from class: id.icapps.savera.activities.MyZonaPintar$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    MyZonaPintar.this.m1161lambda$loadArticles$2$idicappssaveraactivitiesMyZonaPintar(http);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$loadArticles$2$id-icapps-savera-activities-MyZonaPintar, reason: not valid java name */
    public /* synthetic */ void m1161lambda$loadArticles$2$idicappssaveraactivitiesMyZonaPintar(Http http) {
        this.progress.setVisibility(8);
        Integer code = http.getStatusCode();
        if (code.intValue() == 200) {
            try {
                JSONObject response = new JSONObject(http.getResponse());
                LOG.debug("API Response: " + response.toString());
                JSONArray articlesArray = response.optJSONArray("data");
                if (articlesArray != null && articlesArray.length() > 0) {
                    LOG.debug("Articles array length: " + articlesArray.length());
                    List<Article> articles = parseArticles(articlesArray);
                    this.articleList.clear();
                    this.articleList.addAll(articles);
                    this.articleAdapter.notifyDataSetChanged();
                    this.recyclerView.setVisibility(0);
                    this.emptyState.setVisibility(8);
                } else {
                    LOG.debug("No articles found in response");
                    showEmptyState();
                }
                return;
            } catch (JSONException e) {
                LOG.error("Error parsing articles response", (Throwable) e);
                showEmptyState();
                return;
            }
        }
        LOG.error("Failed to load articles, status code: " + code);
        showEmptyState();
    }

    private List<Article> parseArticles(JSONArray articlesArray) throws JSONException {
        List<Article> articles = new ArrayList<>();
        for (int i = 0; i < articlesArray.length(); i++) {
            JSONObject articleObj = articlesArray.getJSONObject(i);
            Article article = new Article();
            String category = getSafeString(articleObj, Track.CATEGORY, "");
            if (category.isEmpty()) {
                category = getSafeString(articleObj, "type", "Zona Operator Pintar");
            }
            article.setId(articleObj.optInt(PackageConfigHelper.DB_ID, 0));
            article.setTitle(getSafeString(articleObj, ThemesContract.ThemesColumns.TITLE, ""));
            article.setContent(getSafeString(articleObj, "content", ""));
            article.setImageUrl(getSafeString(articleObj, "image_url", ""));
            article.setCategory(category);
            article.setPublishedDate(getSafeString(articleObj, "published_date", ""));
            article.setAuthor(getSafeString(articleObj, ThemesContract.ThemesColumns.AUTHOR, "Pembuat Artikel"));
            article.setUpdatedAt(getSafeString(articleObj, "updated_at", ""));
            LOG.debug("Parsed Article [" + i + "]: ID=" + article.getId() + " | Title=" + article.getTitle() + " | ImageUrl=" + article.getImageUrl());
            articles.add(article);
        }
        Collections.sort(articles, new Comparator() { // from class: id.icapps.savera.activities.MyZonaPintar$$ExternalSyntheticLambda2
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return MyZonaPintar.lambda$parseArticles$4((Article) obj, (Article) obj2);
            }
        });
        return articles;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$parseArticles$4(Article a, Article b) {
        String ua = a.getUpdatedAt() != null ? a.getUpdatedAt() : "";
        String ub = b.getUpdatedAt() != null ? b.getUpdatedAt() : "";
        return ub.compareTo(ua);
    }

    private String getSafeString(JSONObject object, String key, String defaultValue) {
        String value = object.optString(key, defaultValue);
        if (value == null) {
            return defaultValue;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(trimmed)) {
            return defaultValue;
        }
        return trimmed;
    }

    private void showEmptyState() {
        this.recyclerView.setVisibility(8);
        this.emptyState.setVisibility(0);
    }
}
