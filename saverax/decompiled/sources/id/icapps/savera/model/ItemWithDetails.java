package id.icapps.savera.model;

import android.graphics.Bitmap;
import android.os.Parcelable;

/* loaded from: classes15.dex */
public interface ItemWithDetails extends Parcelable, Comparable<ItemWithDetails> {
    boolean equals(Object obj);

    String getDetails();

    int getIcon();

    String getName();

    Bitmap getPreview();
}
