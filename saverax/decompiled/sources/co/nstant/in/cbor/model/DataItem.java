package co.nstant.in.cbor.model;

import p010j$.util.Objects;

/* loaded from: classes.dex */
public class DataItem {
    private final MajorType majorType;
    private Tag tag;

    /* JADX INFO: Access modifiers changed from: protected */
    public DataItem(MajorType majorType) {
        this.majorType = majorType;
        Objects.requireNonNull(majorType, "majorType is null");
    }

    public MajorType getMajorType() {
        return this.majorType;
    }

    public void setTag(long tag) {
        if (tag < 0) {
            throw new IllegalArgumentException("tag number must be 0 or greater");
        }
        this.tag = new Tag(tag);
    }

    public void setTag(Tag tag) {
        Objects.requireNonNull(tag, "tag is null");
        this.tag = tag;
    }

    public void removeTag() {
        this.tag = null;
    }

    public Tag getTag() {
        return this.tag;
    }

    public boolean hasTag() {
        return this.tag != null;
    }

    public boolean equals(Object object) {
        if (!(object instanceof DataItem)) {
            return false;
        }
        DataItem other = (DataItem) object;
        return this.tag != null ? this.tag.equals(other.tag) && this.majorType == other.majorType : other.tag == null && this.majorType == other.majorType;
    }

    public int hashCode() {
        return Objects.hash(this.majorType, this.tag);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    public DataItem getOuterTaggable() {
        DataItem item = this;
        while (item.getTag() != null) {
            item = item.getTag();
        }
        return item;
    }
}
