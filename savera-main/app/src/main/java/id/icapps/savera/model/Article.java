package id.icapps.savera.model;

public class Article {
    private int id;
    private String title;
    private String description;
    private String imageUrl;
    private String content;
    private String createdAt;

    public Article(int id, String title, String description, String imageUrl, String content, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
