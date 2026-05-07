package cyanogenmod.weather;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import cyanogenmod.p002os.Concierge;
import java.util.UUID;

/* loaded from: classes19.dex */
public final class WeatherLocation implements Parcelable {
    public static final Parcelable.Creator<WeatherLocation> CREATOR = new Parcelable.Creator<WeatherLocation>() { // from class: cyanogenmod.weather.WeatherLocation.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherLocation createFromParcel(Parcel in) {
            return new WeatherLocation(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherLocation[] newArray(int size) {
            return new WeatherLocation[size];
        }
    };
    private String mCity;
    private String mCityId;
    private String mCountry;
    private String mCountryId;
    private String mKey;
    private String mPostal;
    private String mState;

    private WeatherLocation() {
    }

    /* loaded from: classes19.dex */
    public static class Builder {
        String mCity;
        String mCityId;
        String mCountry;
        String mCountryId;
        String mPostal;
        String mState;

        public Builder(String cityId, String cityName) {
            this.mCityId = "";
            this.mCity = "";
            this.mState = "";
            this.mPostal = "";
            this.mCountryId = "";
            this.mCountry = "";
            if (cityId == null || cityName == null) {
                throw new IllegalArgumentException("Illegal to set city id AND city to null");
            }
            this.mCityId = cityId;
            this.mCity = cityName;
        }

        public Builder(String cityName) {
            this.mCityId = "";
            this.mCity = "";
            this.mState = "";
            this.mPostal = "";
            this.mCountryId = "";
            this.mCountry = "";
            if (cityName == null) {
                throw new IllegalArgumentException("City name can't be null");
            }
            this.mCity = cityName;
        }

        public Builder setCountryId(String countryId) {
            if (countryId == null) {
                throw new IllegalArgumentException("Country ID can't be null");
            }
            this.mCountryId = countryId;
            return this;
        }

        public Builder setCountry(String country) {
            if (country == null) {
                throw new IllegalArgumentException("Country can't be null");
            }
            this.mCountry = country;
            return this;
        }

        public Builder setPostalCode(String postalCode) {
            if (postalCode == null) {
                throw new IllegalArgumentException("Postal code/ZIP can't be null");
            }
            this.mPostal = postalCode;
            return this;
        }

        public Builder setState(String state) {
            if (state == null) {
                throw new IllegalArgumentException("State can't be null");
            }
            this.mState = state;
            return this;
        }

        public WeatherLocation build() {
            WeatherLocation weatherLocation = new WeatherLocation();
            weatherLocation.mCityId = this.mCityId;
            weatherLocation.mCity = this.mCity;
            weatherLocation.mState = this.mState;
            weatherLocation.mPostal = this.mPostal;
            weatherLocation.mCountryId = this.mCountryId;
            weatherLocation.mCountry = this.mCountry;
            weatherLocation.mKey = UUID.randomUUID().toString();
            return weatherLocation;
        }
    }

    public String getCityId() {
        return this.mCityId;
    }

    public String getCity() {
        return this.mCity;
    }

    public String getState() {
        return this.mState;
    }

    public String getPostalCode() {
        return this.mPostal;
    }

    public String getCountryId() {
        return this.mCountryId;
    }

    public String getCountry() {
        return this.mCountry;
    }

    private WeatherLocation(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 5) {
            this.mKey = in.readString();
            this.mCityId = in.readString();
            this.mCity = in.readString();
            this.mState = in.readString();
            this.mPostal = in.readString();
            this.mCountryId = in.readString();
            this.mCountry = in.readString();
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
        dest.writeString(this.mCityId);
        dest.writeString(this.mCity);
        dest.writeString(this.mState);
        dest.writeString(this.mPostal);
        dest.writeString(this.mCountryId);
        dest.writeString(this.mCountry);
        parcelInfo.complete();
    }

    public String toString() {
        return "{ City ID: " + this.mCityId + " City: " + this.mCity + " State: " + this.mState + " Postal/ZIP Code: " + this.mPostal + " Country Id: " + this.mCountryId + " Country: " + this.mCountry + "}";
    }

    public int hashCode() {
        int result = (1 * 31) + (this.mKey != null ? this.mKey.hashCode() : 0);
        return result;
    }

    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        WeatherLocation location = (WeatherLocation) obj;
        return TextUtils.equals(this.mKey, location.mKey);
    }
}
