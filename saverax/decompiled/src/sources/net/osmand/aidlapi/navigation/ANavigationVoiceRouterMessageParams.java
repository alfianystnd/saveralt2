package net.osmand.aidlapi.navigation;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes6.dex */
public class ANavigationVoiceRouterMessageParams extends AidlParams {
    public static final Parcelable.Creator<ANavigationVoiceRouterMessageParams> CREATOR = new Parcelable.Creator<ANavigationVoiceRouterMessageParams>() { // from class: net.osmand.aidlapi.navigation.ANavigationVoiceRouterMessageParams.1
        @Override // android.os.Parcelable.Creator
        public ANavigationVoiceRouterMessageParams createFromParcel(Parcel in) {
            return new ANavigationVoiceRouterMessageParams(in);
        }

        @Override // android.os.Parcelable.Creator
        public ANavigationVoiceRouterMessageParams[] newArray(int size) {
            return new ANavigationVoiceRouterMessageParams[size];
        }
    };
    private long callbackId = -1;
    private boolean subscribeToUpdates = true;

    public ANavigationVoiceRouterMessageParams() {
    }

    protected ANavigationVoiceRouterMessageParams(Parcel in) {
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
