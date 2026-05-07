package cyanogenmod.weatherservice;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import cyanogenmod.p002os.Concierge;
import cyanogenmod.weather.WeatherInfo;
import cyanogenmod.weather.WeatherLocation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/* loaded from: classes19.dex */
public final class ServiceRequestResult implements Parcelable {
    public static final Parcelable.Creator<ServiceRequestResult> CREATOR = new Parcelable.Creator<ServiceRequestResult>() { // from class: cyanogenmod.weatherservice.ServiceRequestResult.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ServiceRequestResult createFromParcel(Parcel in) {
            return new ServiceRequestResult(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ServiceRequestResult[] newArray(int size) {
            return new ServiceRequestResult[size];
        }
    };
    private String mKey;
    private List<WeatherLocation> mLocationLookupList;
    private WeatherInfo mWeatherInfo;

    private ServiceRequestResult() {
    }

    private ServiceRequestResult(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 5) {
            this.mKey = in.readString();
            int hasWeatherInfo = in.readInt();
            if (hasWeatherInfo == 1) {
                this.mWeatherInfo = WeatherInfo.CREATOR.createFromParcel(in);
            }
            int hasLocationLookupList = in.readInt();
            if (hasLocationLookupList == 1) {
                this.mLocationLookupList = new ArrayList();
                for (int listSize = in.readInt(); listSize > 0; listSize--) {
                    this.mLocationLookupList.add(WeatherLocation.CREATOR.createFromParcel(in));
                }
            }
        }
        parcelInfo.complete();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(dest);
        dest.writeString(this.mKey);
        if (this.mWeatherInfo != null) {
            dest.writeInt(1);
            this.mWeatherInfo.writeToParcel(dest, 0);
        } else {
            dest.writeInt(0);
        }
        if (this.mLocationLookupList != null) {
            dest.writeInt(1);
            dest.writeInt(this.mLocationLookupList.size());
            for (WeatherLocation lookup : this.mLocationLookupList) {
                lookup.writeToParcel(dest, 0);
            }
        } else {
            dest.writeInt(0);
        }
        parcelInfo.complete();
    }

    /* loaded from: classes19.dex */
    public static class Builder {
        private List<WeatherLocation> mLocationLookupList;
        private WeatherInfo mWeatherInfo;

        public Builder() {
            this.mWeatherInfo = null;
            this.mLocationLookupList = null;
        }

        public Builder(WeatherInfo weatherInfo) {
            if (weatherInfo == null) {
                throw new IllegalArgumentException("WeatherInfo can't be null");
            }
            this.mWeatherInfo = weatherInfo;
        }

        public Builder(List<WeatherLocation> locations) {
            if (locations == null) {
                throw new IllegalArgumentException("Weather location list can't be null");
            }
            this.mLocationLookupList = locations;
        }

        public ServiceRequestResult build() {
            ServiceRequestResult result = new ServiceRequestResult();
            result.mWeatherInfo = this.mWeatherInfo;
            result.mLocationLookupList = this.mLocationLookupList;
            result.mKey = UUID.randomUUID().toString();
            return result;
        }
    }

    public WeatherInfo getWeatherInfo() {
        return this.mWeatherInfo;
    }

    public List<WeatherLocation> getLocationLookupList() {
        return new ArrayList(this.mLocationLookupList);
    }

    public int hashCode() {
        int result = (1 * 31) + (this.mKey != null ? this.mKey.hashCode() : 0);
        return result;
    }

    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ServiceRequestResult request = (ServiceRequestResult) obj;
        return TextUtils.equals(this.mKey, request.mKey);
    }
}
