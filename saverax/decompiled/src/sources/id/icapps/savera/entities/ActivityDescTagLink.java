package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public class ActivityDescTagLink {
    private long activityDescriptionId;

    /* renamed from: id, reason: collision with root package name */
    private Long f179id;
    private long tagId;

    public ActivityDescTagLink() {
    }

    public ActivityDescTagLink(Long id2) {
        this.f179id = id2;
    }

    public ActivityDescTagLink(Long id2, long activityDescriptionId, long tagId) {
        this.f179id = id2;
        this.activityDescriptionId = activityDescriptionId;
        this.tagId = tagId;
    }

    public Long getId() {
        return this.f179id;
    }

    public void setId(Long id2) {
        this.f179id = id2;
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
