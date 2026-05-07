package cyanogenmod.hardware;

import android.os.Parcel;
import android.os.Parcelable;
import cyanogenmod.os.Concierge;

/* loaded from: classes19.dex */
public class DisplayMode implements Parcelable {
    public static final Parcelable.Creator<DisplayMode> CREATOR = new Parcelable.Creator<DisplayMode>() { // from class: cyanogenmod.hardware.DisplayMode.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DisplayMode createFromParcel(Parcel in) {
            return new DisplayMode(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DisplayMode[] newArray(int size) {
            return new DisplayMode[size];
        }
    };

    /* renamed from: id, reason: collision with root package name */
    public final int f21id;
    public final String name;

    public DisplayMode(int id2, String name) {
        this.f21id = id2;
        this.name = name;
    }

    private DisplayMode(Parcel parcel) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(parcel);
        int parcelableVersion = parcelInfo.getParcelVersion();
        int tmpId = -1;
        String tmpName = null;
        if (parcelableVersion >= 2) {
            tmpId = parcel.readInt();
            if (parcel.readInt() != 0) {
                tmpName = parcel.readString();
            }
        }
        this.f21id = tmpId;
        this.name = tmpName;
        parcelInfo.complete();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(out);
        out.writeInt(this.f21id);
        if (this.name != null) {
            out.writeInt(1);
            out.writeString(this.name);
        } else {
            out.writeInt(0);
        }
        parcelInfo.complete();
    }
}
