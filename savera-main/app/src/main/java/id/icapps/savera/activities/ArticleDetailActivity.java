package id.icapps.savera.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import id.icapps.savera.R;

public class ArticleDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvContent = findViewById(R.id.tvDetailContent);

        String title = getIntent().getStringExtra("article_title");
        String content = getIntent().getStringExtra("article_content");
        String date = getIntent().getStringExtra("article_date");

        tvTitle.setText(title);
        tvDate.setText(date);
        tvContent.setText(content);

        btnBack.setOnClickListener(v -> finish());
    }
}
