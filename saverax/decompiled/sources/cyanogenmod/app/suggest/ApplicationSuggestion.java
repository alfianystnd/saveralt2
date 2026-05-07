package cyanogenmod.app.suggest;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import cyanogenmod.p002os.Concierge;

/* loaded from: classes19.dex */
public class ApplicationSuggestion implements Parcelable {
    public static final Parcelable.Creator<ApplicationSuggestion> CREATOR = new Parcelable.Creator<ApplicationSuggestion>() { // from class: cyanogenmod.app.suggest.ApplicationSuggestion.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApplicationSuggestion createFromParcel(Parcel in) {
            return new ApplicationSuggestion(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApplicationSuggestion[] newArray(int size) {
            return new ApplicationSuggestion[size];
        }
    };
    private Uri mDownloadUri;
    private String mName;
    private String mPackage;
    private Uri mThumbnailUri;

    public ApplicationSuggestion(String name, String pkg, Uri downloadUri, Uri thumbnailUri) {
        this.mName = name;
        this.mPackage = pkg;
        this.mDownloadUri = downloadUri;
        this.mThumbnailUri = thumbnailUri;
    }

    private ApplicationSuggestion(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 1) {
            this.mName = in.readString();
            this.mPackage = in.readString();
            this.mDownloadUri = (Uri) in.readParcelable(Uri.class.getClassLoader());
            this.mThumbnailUri = (Uri) in.readParcelable(Uri.class.getClassLoader());
        }
        parcelInfo.complete();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(out);
        out.writeString(this.mName);
        out.writeString(this.mPackage);
        out.writeParcelable(this.mDownloadUri, flags);
        out.writeParcelable(this.mThumbnailUri, flags);
        parcelInfo.complete();
    }

    public String getName() {
        return this.mName;
    }

    public String getPackageName() {
        return this.mPackage;
    }

    public Uri getDownloadUri() {
        return this.mDownloadUri;
    }

    public Uri getThumbailUri() {
        return this.mThumbnailUri;
    }
}
