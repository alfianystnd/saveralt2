package net.osmand.aidlapi.navigation;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes6.dex */
public class ANavigationUpdateParams extends AidlParams {
    public static final Parcelable.Creator<ANavigationUpdateParams> CREATOR = new Parcelable.Creator<ANavigationUpdateParams>() { // from class: net.osmand.aidlapi.navigation.ANavigationUpdateParams.1
        @Override // android.os.Parcelable.Creator
        public ANavigationUpdateParams createFromParcel(Parcel in) {
            return new ANavigationUpdateParams(in);
        }

        @Override // android.os.Parcelable.Creator
        public ANavigationUpdateParams[] newArray(int size) {
            return new ANavigationUpdateParams[size];
        }
    };
    private boolean subscribeToUpdates = true;
    private long callbackId = -1;

    public ANavigationUpdateParams() {
    }

    protected ANavigationUpdateParams(Parcel in) {
        readFromParcel(in);
    }

    public long getCallbackId() {
        return this.callbackId;
    }

    public void setCallbackId(long callbackId) {
        this.callbackId = callbackId;
    }

    public void setSubscribeToUpdates(boolean subscribeToUpdates) {
        this.subscribeToUpdates = subscribeToUpdates;
    }

    public boolean isSubscribeToUpdates() {
        return this.subscribeToUpdates;
    }

    @Override // net.osmand.aidlapi.AidlParams
    protected void readFromBundle(Bundle bundle) {
        this.callbackId = bundle.getLong("callbackId");
        this.subscribeToUpdates = bundle.getBoolean("subscribeToUpdates");
    }

    @Override // net.osmand.aidlapi.AidlParams
    public void writeToBundle(Bundle bundle) {
        bundle.putLong("callbackId", this.callbackId);
        bundle.putBoolean("subscribeToUpdates", this.subscribeToUpdates);
    }
}
