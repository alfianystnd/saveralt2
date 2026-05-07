package id.icapps.savera.adapter;

import org.apache.commons.lang3.StringUtils;

/* loaded from: classes17.dex */
public class SpinnerWithIconItem {

    /* renamed from: id, reason: collision with root package name */
    Long f23id;
    int imageId;
    String text;

    public SpinnerWithIconItem(String text, Long id2, int imageId) {
        this.text = text;
        this.f23id = id2;
        this.imageId = imageId;
    }

    public String getText() {
        return this.text;
    }

    public int getImageId() {
        return this.imageId;
    }

    public Long getId() {
        return this.f23id;
    }

    public String toString() {
        return this.text + StringUtils.SPACE + this.f23id + StringUtils.SPACE + this.imageId;
    }
}
