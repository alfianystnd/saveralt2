package net.osmand.aidlapi.navigation;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes6.dex */
public class OnVoiceNavigationParams extends AidlParams {
    public static final Parcelable.Creator<OnVoiceNavigationParams> CREATOR = new Parcelable.Creator<OnVoiceNavigationParams>() { // from class: net.osmand.aidlapi.navigation.OnVoiceNavigationParams.1
        @Override // android.os.Parcelable.Creator
        public OnVoiceNavigationParams createFromParcel(Parcel in) {
            return new OnVoiceNavigationParams(in);
        }

        @Override // android.os.Parcelable.Creator
        public OnVoiceNavigationParams[] newArray(int size) {
            return new OnVoiceNavigationParams[size];
        }
    };
    private ArrayList<String> cmds = new ArrayList<>();
    private ArrayList<String> played = new ArrayList<>();

    public OnVoiceNavigationParams() {
    }

    public OnVoiceNavigationParams(List<String> cmds, List<String> played) {
        if (cmds != null) {
            this.cmds.addAll(cmds);
        }
        if (played != null) {
            this.played.addAll(played);
        }
    }

    public OnVoiceNavigationParams(Parcel in) {
        readFromParcel(in);
    }

    public List<String> getCommands() {
        return this.cmds;
    }

    public List<String> getPlayed() {
        return this.played;
    }

    @Override // net.osmand.aidlapi.AidlParams
    public void writeToBundle(Bundle bundle) {
        bundle.putStringArrayList("cmds", this.cmds);
        bundle.putStringArrayList("played", this.played);
    }

    @Override // net.osmand.aidlapi.AidlParams
    protected void readFromBundle(Bundle bundle) {
        this.cmds = bundle.getStringArrayList("cmds");
        if (this.cmds == null) {
            this.cmds = new ArrayList<>();
        }
        this.played = bundle.getStringArrayList("played");
        if (this.played == null) {
            this.played = new ArrayList<>();
        }
    }
}
