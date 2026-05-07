package id.icapps.savera.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.icapps.savera.R;
import id.icapps.savera.activities.ArticleDetailActivity;
import id.icapps.savera.model.Article;

public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.ViewHolder> {
    private List<Article> articles;

    public ArticleAdapter(List<Article> articles) {
        this.articles = articles;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_article, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Article article = articles.get(position);
        holder.tvTitle.setText(article.getTitle());
        holder.tvDescription.setText(article.getDescription());
        holder.tvDate.setText(article.getCreatedAt());
        holder.tvTag.setText("Admin Update");
        holder.tvMeta.setText(estimateReadTime(article.getContent()));

        // TODO: Load image with Glide/Picasso if image URL available
        // For now use placeholder

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), ArticleDetailActivity.class);
            intent.putExtra("article_id", article.getId());
            intent.putExtra("article_title", article.getTitle());
            intent.putExtra("article_content", article.getContent());
            intent.putExtra("article_date", article.getCreatedAt());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public void updateData(List<Article> newArticles) {
        this.articles = newArticles;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvDescription, tvDate, tvTag, tvMeta;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivArticleImage);
            tvTitle = itemView.findViewById(R.id.tvArticleTitle);
            tvDescription = itemView.findViewById(R.id.tvArticleDescription);
            tvDate = itemView.findViewById(R.id.tvArticleDate);
            tvTag = itemView.findViewById(R.id.tvArticleTag);
            tvMeta = itemView.findViewById(R.id.tvArticleMeta);
        }
    }

    private String estimateReadTime(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "1 min baca";
        }
        int words = content.trim().split("\\s+").length;
        int minutes = Math.max(1, (int) Math.ceil(words / 180.0));
        return minutes + " min baca";
    }
}
