package net.osmand.aidlapi.navigation;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes6.dex */
public class ADirectionInfo extends AidlParams {
    public static final Parcelable.Creator<ADirectionInfo> CREATOR = new Parcelable.Creator<ADirectionInfo>() { // from class: net.osmand.aidlapi.navigation.ADirectionInfo.1
        @Override // android.os.Parcelable.Creator
        public ADirectionInfo createFromParcel(Parcel in) {
            return new ADirectionInfo(in);
        }

        @Override // android.os.Parcelable.Creator
        public ADirectionInfo[] newArray(int size) {
            return new ADirectionInfo[size];
        }
    };
    private int distanceTo;
    private boolean isLeftSide;
    private int turnType;

    public ADirectionInfo(int distanceTo, int turnType, boolean isLeftSide) {
        this.distanceTo = distanceTo;
        this.turnType = turnType;
        this.isLeftSide = isLeftSide;
    }

    protected ADirectionInfo(Parcel in) {
        readFromParcel(in);
    }

    public int getDistanceTo() {
        return this.distanceTo;
    }

    public int getTurnType() {
        return this.turnType;
    }

    public boolean isLeftSide() {
        return this.isLeftSide;
    }

    public void setDistanceTo(int distanceTo) {
        this.distanceTo = distanceTo;
    }

    public void setTurnType(int turnType) {
        this.turnType = turnType;
    }

    public void setLeftSide(boolean leftSide) {
        this.isLeftSide = leftSide;
    }

    @Override // net.osmand.aidlapi.AidlParams
    protected void readFromBundle(Bundle bundle) {
        this.distanceTo = bundle.getInt("distanceTo");
        this.turnType = bundle.getInt("turnType");
        this.isLeftSide = bundle.getBoolean("isLeftSide");
    }

    @Override // net.osmand.aidlapi.AidlParams
    public void writeToBundle(Bundle bundle) {
        bundle.putInt("distanceTo", this.distanceTo);
        bundle.putInt("turnType", this.turnType);
        bundle.putBoolean("isLeftSide", this.isLeftSide);
    }
}
