package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public class Tag {
    private String description;

    /* renamed from: id, reason: collision with root package name */
    private Long f189id;
    private String name;
    private long userId;

    public Tag() {
    }

    public Tag(Long id2) {
        this.f189id = id2;
    }

    public Tag(Long id2, String name, String description, long userId) {
        this.f189id = id2;
        this.name = name;
        this.description = description;
        this.userId = userId;
    }

    public Long getId() {
        return this.f189id;
    }

    public void setId(Long id2) {
        this.f189id = id2;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
}
