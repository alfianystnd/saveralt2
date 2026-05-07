package id.icapps.savera.adapter;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.ArticleDetailActivity;
import id.icapps.savera.model.Article;
import java.util.List;

/* loaded from: classes17.dex */
public class ArticleAdapter extends RecyclerView.Adapter<ArticleViewHolder> {
    private List<Article> articleList;
    private Context context;

    public ArticleAdapter(Context context, List<Article> articleList) {
        this.context = context;
        this.articleList = articleList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ArticleViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.context).inflate(C1661R.layout.item_article, parent, false);
        return new ArticleViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ArticleViewHolder holder, int position) {
        final Article article = this.articleList.get(position);
        holder.titleTextView.setText(article.getTitle());
        holder.categoryTextView.setText(getDisplayValue(article.getCategory(), "Zona Operator Pintar"));
        holder.authorTextView.setText(getDisplayValue(article.getAuthor(), "Pembuat Artikel"));
        holder.dateTextView.setText(getDisplayValue(article.getPublishedDate(), ""));
        String preview = article.getContent();
        if (preview != null) {
            String preview2 = Html.fromHtml(preview, 0).toString().trim();
            if (preview2.length() > 120) {
                preview2 = preview2.substring(0, 120) + "…";
            }
            holder.previewTextView.setText(preview2);
        }
        String imageUrl = article.getImageUrl();
        Log.d("ArticleAdapter", "Article ID: " + article.getId() + " | ImageURL: " + imageUrl);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this.context).load(imageUrl).placeholder(C1661R.drawable.bg_zona_pintar).error(C1661R.drawable.bg_zona_pintar).centerCrop().transition(DrawableTransitionOptions.withCrossFade()).into(holder.imageView);
        } else {
            Glide.with(this.context).load(Integer.valueOf(C1661R.drawable.bg_zona_pintar)).centerCrop().into(holder.imageView);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.ArticleAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ArticleAdapter.this.m560x450ff77b(article, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$0$id-icapps-savera-adapter-ArticleAdapter */
    public /* synthetic */ void m560x450ff77b(Article article, View v) {
        Intent intent = new Intent(this.context, (Class<?>) ArticleDetailActivity.class);
        intent.putExtra("article", article);
        this.context.startActivity(intent);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.articleList.size();
    }

    public void updateArticles(List<Article> newArticles) {
        this.articleList = newArticles;
        notifyDataSetChanged();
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

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ArticleViewHolder extends RecyclerView.ViewHolder {
        TextView authorTextView;
        TextView categoryTextView;
        TextView dateTextView;
        ImageView imageView;
        TextView previewTextView;
        TextView titleTextView;

        public ArticleViewHolder(View itemView) {
            super(itemView);
            this.imageView = (ImageView) itemView.findViewById(C1661R.id.articleImage);
            this.titleTextView = (TextView) itemView.findViewById(C1661R.id.articleTitle);
            this.categoryTextView = (TextView) itemView.findViewById(C1661R.id.articleCategory);
            this.previewTextView = (TextView) itemView.findViewById(C1661R.id.articlePreview);
            this.authorTextView = (TextView) itemView.findViewById(C1661R.id.articleAuthor);
            this.dateTextView = (TextView) itemView.findViewById(C1661R.id.articleDate);
        }
    }
}
