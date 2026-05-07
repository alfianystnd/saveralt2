package net.osmand.aidlapi.search;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;
import net.osmand.aidlapi.AidlParams;

/* loaded from: classes12.dex */
public class SearchResult extends AidlParams {
    public static final Parcelable.Creator<SearchResult> CREATOR = new Parcelable.Creator<SearchResult>() { // from class: net.osmand.aidlapi.search.SearchResult.1
        @Override // android.os.Parcelable.Creator
        public SearchResult createFromParcel(Parcel in) {
            return new SearchResult(in);
        }

        @Override // android.os.Parcelable.Creator
        public SearchResult[] newArray(int size) {
            return new SearchResult[size];
        }
    };
    private String alternateName;
    private double latitude;
    private String localName;
    private String localTypeName;
    private double longitude;
    private ArrayList<String> otherNames = new ArrayList<>();

    public SearchResult(double latitude, double longitude, String localName, String localTypeName, String alternateName, List<String> otherNames) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.localName = localName;
        this.localTypeName = localTypeName;
        this.alternateName = alternateName;
        if (otherNames != null) {
            this.otherNames.addAll(otherNames);
        }
    }

    public SearchResult(Parcel in) {
        readFromParcel(in);
    }

    public double getLatitude() {
        return this.latitude;
    }

    public double getLongitude() {
        return this.longitude;
    }

    public String getLocalName() {
        return this.localName;
    }

    public String getLocalTypeName() {
        return this.localTypeName;
    }

    public String getAlternateName() {
        return this.alternateName;
    }

    public List<String> getOtherNames() {
        return this.otherNames;
    }

    @Override // net.osmand.aidlapi.AidlParams
    public void writeToBundle(Bundle bundle) {
        bundle.putDouble("latitude", this.latitude);
        bundle.putDouble("longitude", this.longitude);
        bundle.putString("localName", this.localName);
        bundle.putString("localTypeName", this.localTypeName);
        bundle.putString("alternateName", this.alternateName);
        bundle.putStringArrayList("otherNames", this.otherNames);
    }

    @Override // net.osmand.aidlapi.AidlParams
    protected void readFromBundle(Bundle bundle) {
        this.latitude = bundle.getDouble("latitude");
        this.longitude = bundle.getDouble("longitude");
        this.localName = bundle.getString("localName");
        this.localTypeName = bundle.getString("localTypeName");
        this.alternateName = bundle.getString("alternateName");
        this.otherNames = bundle.getStringArrayList("otherName");
    }
}
