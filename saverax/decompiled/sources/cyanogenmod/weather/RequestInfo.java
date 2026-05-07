package cyanogenmod.weather;

import android.location.Location;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import cyanogenmod.p002os.Concierge;
import cyanogenmod.weather.IRequestInfoListener;
import java.util.UUID;

/* loaded from: classes19.dex */
public final class RequestInfo implements Parcelable {
    public static final Parcelable.Creator<RequestInfo> CREATOR = new Parcelable.Creator<RequestInfo>() { // from class: cyanogenmod.weather.RequestInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RequestInfo createFromParcel(Parcel in) {
            return new RequestInfo(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RequestInfo[] newArray(int size) {
            return new RequestInfo[size];
        }
    };
    public static final int TYPE_LOOKUP_CITY_NAME_REQ = 3;
    public static final int TYPE_WEATHER_BY_GEO_LOCATION_REQ = 1;
    public static final int TYPE_WEATHER_BY_WEATHER_LOCATION_REQ = 2;
    private String mCityName;
    private boolean mIsQueryOnly;
    private String mKey;
    private IRequestInfoListener mListener;
    private Location mLocation;
    private int mRequestType;
    private int mTempUnit;
    private WeatherLocation mWeatherLocation;

    private RequestInfo() {
    }

    /* loaded from: classes19.dex */
    static class Builder {
        private String mCityName;
        private IRequestInfoListener mListener;
        private Location mLocation;
        private int mRequestType;
        private WeatherLocation mWeatherLocation;
        private int mTempUnit = 2;
        private boolean mIsQueryOnly = false;

        public Builder(IRequestInfoListener listener) {
            this.mListener = listener;
        }

        public Builder setCityName(String cityName) {
            if (cityName == null) {
                throw new IllegalArgumentException("City name can't be null");
            }
            this.mCityName = cityName;
            this.mRequestType = 3;
            this.mLocation = null;
            this.mWeatherLocation = null;
            return this;
        }

        public Builder setLocation(Location location) {
            if (location == null) {
                throw new IllegalArgumentException("Location can't be null");
            }
            this.mLocation = new Location(location);
            this.mCityName = null;
            this.mWeatherLocation = null;
            this.mRequestType = 1;
            return this;
        }

        public Builder setWeatherLocation(WeatherLocation weatherLocation) {
            if (weatherLocation == null) {
                throw new IllegalArgumentException("WeatherLocation can't be null");
            }
            this.mWeatherLocation = weatherLocation;
            this.mLocation = null;
            this.mCityName = null;
            this.mRequestType = 2;
            return this;
        }

        public Builder setTemperatureUnit(int unit) {
            if (!isValidTempUnit(unit)) {
                throw new IllegalArgumentException("Invalid temperature unit");
            }
            this.mTempUnit = unit;
            return this;
        }

        public Builder queryOnly() {
            switch (this.mRequestType) {
                case 1:
                case 2:
                    this.mIsQueryOnly = true;
                    return this;
                default:
                    this.mIsQueryOnly = false;
                    return this;
            }
        }

        public RequestInfo build() {
            RequestInfo info = new RequestInfo();
            info.mListener = this.mListener;
            info.mRequestType = this.mRequestType;
            info.mCityName = this.mCityName;
            info.mWeatherLocation = this.mWeatherLocation;
            info.mLocation = this.mLocation;
            info.mTempUnit = this.mTempUnit;
            info.mIsQueryOnly = this.mIsQueryOnly;
            info.mKey = UUID.randomUUID().toString();
            return info;
        }

        private boolean isValidTempUnit(int unit) {
            switch (unit) {
                case 1:
                case 2:
                    return true;
                default:
                    return false;
            }
        }
    }

    private RequestInfo(Parcel parcel) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(parcel);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 5) {
            this.mKey = parcel.readString();
            this.mRequestType = parcel.readInt();
            switch (this.mRequestType) {
                case 1:
                    this.mLocation = (Location) Location.CREATOR.createFromParcel(parcel);
                    this.mTempUnit = parcel.readInt();
                    break;
                case 2:
                    this.mWeatherLocation = WeatherLocation.CREATOR.createFromParcel(parcel);
                    this.mTempUnit = parcel.readInt();
                    break;
                case 3:
                    this.mCityName = parcel.readString();
                    break;
            }
            this.mIsQueryOnly = parcel.readInt() == 1;
            this.mListener = IRequestInfoListener.Stub.asInterface(parcel.readStrongBinder());
        }
        parcelInfo.complete();
    }

    public int getRequestType() {
        return this.mRequestType;
    }

    public Location getLocation() {
        return new Location(this.mLocation);
    }

    public WeatherLocation getWeatherLocation() {
        return this.mWeatherLocation;
    }

    public IRequestInfoListener getRequestListener() {
        return this.mListener;
    }

    public String getCityName() {
        return this.mCityName;
    }

    public int getTemperatureUnit() {
        switch (this.mRequestType) {
            case 1:
            case 2:
                return this.mTempUnit;
            default:
                return -1;
        }
    }

    public boolean isQueryOnlyWeatherRequest() {
        switch (this.mRequestType) {
            case 1:
            case 2:
                return this.mIsQueryOnly;
            default:
                return false;
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(dest);
        dest.writeString(this.mKey);
        dest.writeInt(this.mRequestType);
        switch (this.mRequestType) {
            case 1:
                this.mLocation.writeToParcel(dest, 0);
                dest.writeInt(this.mTempUnit);
                break;
            case 2:
                this.mWeatherLocation.writeToParcel(dest, 0);
                dest.writeInt(this.mTempUnit);
                break;
            case 3:
                dest.writeString(this.mCityName);
                break;
        }
        dest.writeInt(this.mIsQueryOnly ? 1 : 0);
        dest.writeStrongBinder(this.mListener.asBinder());
        parcelInfo.complete();
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("{ Request for ");
        switch (this.mRequestType) {
            case 1:
                builder.append("Location: ").append(this.mLocation);
                builder.append(" Temp Unit: ");
                if (this.mTempUnit == 2) {
                    builder.append("Fahrenheit");
                    break;
                } else {
                    builder.append(" Celsius");
                    break;
                }
            case 2:
                builder.append("WeatherLocation: ").append(this.mWeatherLocation);
                builder.append(" Temp Unit: ");
                if (this.mTempUnit == 2) {
                    builder.append("Fahrenheit");
                    break;
                } else {
                    builder.append(" Celsius");
                    break;
                }
            case 3:
                builder.append("Lookup City: ").append(this.mCityName);
                break;
        }
        return builder.append(" }").toString();
    }

    public int hashCode() {
        int result = (1 * 31) + (this.mKey != null ? this.mKey.hashCode() : 0);
        return result;
    }

    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        RequestInfo info = (RequestInfo) obj;
        return TextUtils.equals(this.mKey, info.mKey);
    }
}
