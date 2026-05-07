package cyanogenmod.app;

import android.content.ComponentName;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import cyanogenmod.p002os.Concierge;

/* loaded from: classes19.dex */
public class LiveLockScreenInfo implements Parcelable {
    public static final Parcelable.Creator<LiveLockScreenInfo> CREATOR = new Parcelable.Creator<LiveLockScreenInfo>() { // from class: cyanogenmod.app.LiveLockScreenInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LiveLockScreenInfo createFromParcel(Parcel source) {
            return new LiveLockScreenInfo(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LiveLockScreenInfo[] newArray(int size) {
            return new LiveLockScreenInfo[0];
        }
    };
    public static final int PRIORITY_DEFAULT = 0;
    public static final int PRIORITY_HIGH = 1;
    public static final int PRIORITY_LOW = -1;
    public static final int PRIORITY_MAX = 2;
    public static final int PRIORITY_MIN = -2;
    public ComponentName component;
    public int priority;

    public LiveLockScreenInfo(ComponentName component, int priority) {
        this.component = component;
        this.priority = priority;
    }

    public LiveLockScreenInfo() {
        this.component = null;
        this.priority = 0;
    }

    private LiveLockScreenInfo(Parcel source) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(source);
        parcelInfo.getParcelVersion();
        this.priority = source.readInt();
        String component = source.readString();
        this.component = !TextUtils.isEmpty(component) ? ComponentName.unflattenFromString(component) : null;
        parcelInfo.complete();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(dest);
        dest.writeInt(this.priority);
        dest.writeString(this.component != null ? this.component.flattenToString() : "");
        parcelInfo.complete();
    }

    public String toString() {
        return "LiveLockScreenInfo: priority=" + this.priority + ", component=" + this.component;
    }

    /* renamed from: clone, reason: merged with bridge method [inline-methods] */
    public LiveLockScreenInfo m1096clone() {
        LiveLockScreenInfo that = new LiveLockScreenInfo();
        cloneInto(that);
        return that;
    }

    public void cloneInto(LiveLockScreenInfo that) {
        that.component = this.component.clone();
        that.priority = this.priority;
    }

    /* loaded from: classes19.dex */
    public static class Builder {
        private ComponentName mComponent;
        private int mPriority;

        public Builder setPriority(int priority) {
            if (priority < -2 || priority > 2) {
                throw new IllegalArgumentException("Invalid priorty given (" + priority + "): -2 <= priority <= -2");
            }
            this.mPriority = priority;
            return this;
        }

        public Builder setComponent(ComponentName component) {
            if (component == null) {
                throw new IllegalArgumentException("Cannot call setComponent with a null component");
            }
            this.mComponent = component;
            return this;
        }

        public LiveLockScreenInfo build() {
            return new LiveLockScreenInfo(this.mComponent, this.mPriority);
        }
    }
}
