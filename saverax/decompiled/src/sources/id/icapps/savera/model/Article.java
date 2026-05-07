package id.icapps.savera.model;

import java.io.Serializable;

/* loaded from: classes15.dex */
public class Article implements Serializable {
    private String author;
    private String category;
    private String content;

    /* renamed from: id, reason: collision with root package name */
    private int f193id;
    private String imageUrl;
    private String publishedDate;
    private String title;
    private String updatedAt;

    public Article() {
    }

    public Article(int id2, String title, String content, String imageUrl, String category, String publishedDate, String author) {
        this.f193id = id2;
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.category = category;
        this.publishedDate = publishedDate;
        this.author = author;
    }

    public int getId() {
        return this.f193id;
    }

    public void setId(int id2) {
        this.f193id = id2;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublishedDate() {
        return this.publishedDate;
    }

    public void setPublishedDate(String publishedDate) {
        this.publishedDate = publishedDate;
    }

    public String getAuthor() {
        return this.author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
