package cyanogenmod.profiles;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;
import com.android.internal.policy.IKeyguardService;
import cyanogenmod.p002os.Concierge;

/* loaded from: classes19.dex */
public final class LockSettings implements Parcelable {
    private boolean mDirty;
    private int mValue;
    private static final String TAG = LockSettings.class.getSimpleName();
    public static final Parcelable.Creator<LockSettings> CREATOR = new Parcelable.Creator<LockSettings>() { // from class: cyanogenmod.profiles.LockSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LockSettings createFromParcel(Parcel in) {
            return new LockSettings(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LockSettings[] newArray(int size) {
            return new LockSettings[size];
        }
    };

    public LockSettings(Parcel parcel) {
        readFromParcel(parcel);
    }

    public LockSettings() {
        this(0);
    }

    public LockSettings(int value) {
        this.mValue = value;
        this.mDirty = false;
    }

    public int getValue() {
        return this.mValue;
    }

    public void setValue(int value) {
        this.mValue = value;
        this.mDirty = true;
    }

    public boolean isDirty() {
        return this.mDirty;
    }

    public void processOverride(Context context, IKeyguardService iKeyguardService) {
        DevicePolicyManager devicePolicyManager = (DevicePolicyManager) context.getSystemService("device_policy");
        boolean z = true;
        if (devicePolicyManager == null || !devicePolicyManager.requireSecureKeyguard()) {
            switch (this.mValue) {
                case 2:
                    z = false;
                    break;
            }
        }
        try {
            iKeyguardService.setKeyguardEnabled(z);
        } catch (RemoteException e) {
            Log.w(TAG, "unable to set keyguard enabled state to: " + z, e);
        }
    }

    public void writeXmlString(StringBuilder builder, Context context) {
        builder.append(this.mValue);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        parcel.writeInt(this.mValue);
        parcel.writeInt(this.mDirty ? 1 : 0);
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            this.mValue = in.readInt();
            this.mDirty = in.readInt() != 0;
        }
        parcelInfo.complete();
    }
}
