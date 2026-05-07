package net.osmand.aidlapi.gpx;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes3.dex */
public class AGpxBitmap extends AidlParams {
    public static final Parcelable.Creator<AGpxBitmap> CREATOR = new Parcelable.Creator<AGpxBitmap>() { // from class: net.osmand.aidlapi.gpx.AGpxBitmap.1
        @Override // android.os.Parcelable.Creator
        public AGpxBitmap createFromParcel(Parcel in) {
            return new AGpxBitmap(in);
        }

        @Override // android.os.Parcelable.Creator
        public AGpxBitmap[] newArray(int size) {
            return new AGpxBitmap[size];
        }
    };
    private Bitmap bitmap;

    public AGpxBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public AGpxBitmap(Parcel in) {
        readFromParcel(in);
    }

    public Bitmap getBitmap() {
        return this.bitmap;
    }

    @Override // net.osmand.aidlapi.AidlParams
    public void writeToBundle(Bundle bundle) {
        bundle.putParcelable("bitmap", this.bitmap);
    }

    @Override // net.osmand.aidlapi.AidlParams
    protected void readFromBundle(Bundle bundle) {
        bundle.setClassLoader(Bitmap.class.getClassLoader());
        this.bitmap = (Bitmap) bundle.getParcelable("bitmap");
    }
}
