package id.icapps.savera.activities;

import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.model.Article;

/* loaded from: classes5.dex */
public class ArticleDetailActivity extends AppCompatActivity {
    private TextView articleAuthor;
    private TextView articleCategory;
    private TextView articleContent;
    private TextView articleDate;
    private ImageView articleImage;
    private TextView articleTitle;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_article_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        ImageButton btnBack = (ImageButton) findViewById(C1661R.id.btnBack);
        this.articleImage = (ImageView) findViewById(C1661R.id.articleDetailImage);
        this.articleTitle = (TextView) findViewById(C1661R.id.articleDetailTitle);
        this.articleCategory = (TextView) findViewById(C1661R.id.articleDetailCategory);
        this.articleAuthor = (TextView) findViewById(C1661R.id.articleDetailAuthor);
        this.articleDate = (TextView) findViewById(C1661R.id.articleDetailDate);
        this.articleContent = (TextView) findViewById(C1661R.id.articleDetailContent);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ArticleDetailActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ArticleDetailActivity.this.m429x5a69fee8(view);
            }
        });
        Article article = (Article) getIntent().getSerializableExtra("article");
        if (article != null) {
            displayArticle(article);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-ArticleDetailActivity */
    public /* synthetic */ void m429x5a69fee8(View v) {
        finish();
    }

    private void displayArticle(Article article) {
        this.articleTitle.setText(article.getTitle());
        this.articleCategory.setText(getDisplayValue(article.getCategory(), "Zona Operator Pintar"));
        this.articleAuthor.setText(getDisplayValue(article.getAuthor(), "Pembuat Artikel"));
        this.articleDate.setText(getDisplayValue(article.getPublishedDate(), ""));
        if (article.getContent() != null) {
            this.articleContent.setText(Html.fromHtml(article.getContent(), 0));
        }
        String imageUrl = article.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with((FragmentActivity) this).load(imageUrl).placeholder(C1661R.drawable.bg_zona_pintar).error(C1661R.drawable.bg_zona_pintar).centerCrop().transition(DrawableTransitionOptions.withCrossFade()).into(this.articleImage);
        } else {
            Glide.with((FragmentActivity) this).load(Integer.valueOf(C1661R.drawable.bg_zona_pintar)).centerCrop().into(this.articleImage);
        }
    }

    private String getDisplayValue(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || BuildConfig.GIT_HASH_SHORT.equalsIgnoreCase(trimmed)) {
            return fallback;
        }
        return trimmed;
    }
}
