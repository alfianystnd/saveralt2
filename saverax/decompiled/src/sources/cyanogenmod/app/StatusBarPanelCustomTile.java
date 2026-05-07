package cyanogenmod.app;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.UserHandle;
import cyanogenmod.os.Concierge;

/* loaded from: classes19.dex */
public class StatusBarPanelCustomTile implements Parcelable {
    public static final Parcelable.Creator<StatusBarPanelCustomTile> CREATOR = new Parcelable.Creator<StatusBarPanelCustomTile>() { // from class: cyanogenmod.app.StatusBarPanelCustomTile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StatusBarPanelCustomTile createFromParcel(Parcel parcel) {
            return new StatusBarPanelCustomTile(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StatusBarPanelCustomTile[] newArray(int size) {
            return new StatusBarPanelCustomTile[size];
        }
    };
    private final CustomTile customTile;

    /* renamed from: id, reason: collision with root package name */
    private final int f18id;
    private final int initialPid;
    private final String key;
    private final String opPkg;
    private final String pkg;
    private final long postTime;
    private final String resPkg;
    private final String tag;
    private final int uid;
    private final UserHandle user;

    public StatusBarPanelCustomTile(String pkg, String resPkg, String opPkg, int id2, String tag, int uid, int initialPid, CustomTile customTile, UserHandle user) {
        this(pkg, resPkg, opPkg, id2, tag, uid, initialPid, customTile, user, System.currentTimeMillis());
    }

    public StatusBarPanelCustomTile(String pkg, String resPkg, String opPkg, int id2, String tag, int uid, int initialPid, CustomTile customTile, UserHandle user, long postTime) {
        if (pkg == null) {
            throw new NullPointerException();
        }
        if (customTile == null) {
            throw new NullPointerException();
        }
        this.pkg = pkg;
        this.resPkg = resPkg;
        this.opPkg = opPkg;
        this.f18id = id2;
        this.tag = tag;
        this.uid = uid;
        this.initialPid = initialPid;
        this.customTile = customTile;
        this.user = user;
        this.postTime = postTime;
        this.key = key();
    }

    public StatusBarPanelCustomTile(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        String tmpPkg = null;
        String tmpOpPkg = null;
        int tmpId = -1;
        String tmpTag = null;
        int tmpUid = -1;
        int tmpPid = -1;
        CustomTile tmpCustomTile = null;
        UserHandle tmpUser = null;
        long tmpPostTime = -1;
        if (parcelableVersion >= 1) {
            tmpPkg = in.readString();
            tmpOpPkg = in.readString();
            tmpId = in.readInt();
            if (in.readInt() != 0) {
                tmpTag = in.readString();
            } else {
                tmpTag = null;
            }
            tmpUid = in.readInt();
            tmpPid = in.readInt();
            tmpCustomTile = new CustomTile(in);
            tmpUser = UserHandle.readFromParcel(in);
            tmpPostTime = in.readLong();
        }
        String tmpResPkg = parcelableVersion >= 2 ? in.readString() : null;
        this.resPkg = tmpResPkg;
        this.pkg = tmpPkg;
        this.opPkg = tmpOpPkg;
        this.f18id = tmpId;
        this.tag = tmpTag;
        this.uid = tmpUid;
        this.initialPid = tmpPid;
        this.customTile = tmpCustomTile;
        this.user = tmpUser;
        this.postTime = tmpPostTime;
        this.key = key();
        parcelInfo.complete();
    }

    private String key() {
        return this.user.getIdentifier() + "|" + this.pkg + "|" + this.f18id + "|" + this.tag + "|" + this.uid;
    }

    public String persistableKey() {
        return this.user.getIdentifier() + "|" + this.pkg + "|" + this.tag;
    }

    public CustomTile getCustomTile() {
        return this.customTile;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(out);
        out.writeString(this.pkg);
        out.writeString(this.opPkg);
        out.writeInt(this.f18id);
        if (this.tag != null) {
            out.writeInt(1);
            out.writeString(this.tag);
        } else {
            out.writeInt(0);
        }
        out.writeInt(this.uid);
        out.writeInt(this.initialPid);
        this.customTile.writeToParcel(out, flags);
        this.user.writeToParcel(out, flags);
        out.writeLong(this.postTime);
        out.writeString(this.resPkg);
        parcelInfo.complete();
    }

    /* renamed from: clone, reason: merged with bridge method [inline-methods] */
    public StatusBarPanelCustomTile m435clone() {
        return new StatusBarPanelCustomTile(this.pkg, this.resPkg, this.opPkg, this.f18id, this.tag, this.uid, this.initialPid, this.customTile.m433clone(), this.user, this.postTime);
    }

    public int getUserId() {
        return this.user.getIdentifier();
    }

    public String getPackage() {
        return this.pkg;
    }

    public int getId() {
        return this.f18id;
    }

    public String getTag() {
        return this.tag;
    }

    public String getKey() {
        return this.key;
    }

    public int getUid() {
        return this.uid;
    }

    public String getResPkg() {
        return this.resPkg;
    }

    public String getOpPkg() {
        return this.opPkg;
    }

    public int getInitialPid() {
        return this.initialPid;
    }

    public UserHandle getUser() {
        return this.user;
    }

    public long getPostTime() {
        return this.postTime;
    }
}
