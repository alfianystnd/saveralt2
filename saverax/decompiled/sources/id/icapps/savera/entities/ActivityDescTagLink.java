package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public class ActivityDescTagLink {
    private long activityDescriptionId;

    /* renamed from: id */
    private Long f581id;
    private long tagId;

    public ActivityDescTagLink() {
    }

    public ActivityDescTagLink(Long id2) {
        this.f581id = id2;
    }

    public ActivityDescTagLink(Long id2, long activityDescriptionId, long tagId) {
        this.f581id = id2;
        this.activityDescriptionId = activityDescriptionId;
        this.tagId = tagId;
    }

    public Long getId() {
        return this.f581id;
    }

    public void setId(Long id2) {
        this.f581id = id2;
    }

    public long getActivityDescriptionId() {
        return this.activityDescriptionId;
    }

    public void setActivityDescriptionId(long activityDescriptionId) {
        this.activityDescriptionId = activityDescriptionId;
    }

    public long getTagId() {
        return this.tagId;
    }

    public void setTagId(long tagId) {
        this.tagId = tagId;
    }
}
