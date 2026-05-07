package cyanogenmod.weather;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import cyanogenmod.p002os.Concierge;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/* loaded from: classes19.dex */
public final class WeatherInfo implements Parcelable {
    public static final Parcelable.Creator<WeatherInfo> CREATOR = new Parcelable.Creator<WeatherInfo>() { // from class: cyanogenmod.weather.WeatherInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherInfo createFromParcel(Parcel source) {
            return new WeatherInfo(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherInfo[] newArray(int size) {
            return new WeatherInfo[size];
        }
    };
    private String mCity;
    private int mConditionCode;
    private List<DayForecast> mForecastList;
    private double mHumidity;
    private String mKey;
    private int mTempUnit;
    private double mTemperature;
    private long mTimestamp;
    private double mTodaysHighTemp;
    private double mTodaysLowTemp;
    private double mWindDirection;
    private double mWindSpeed;
    private int mWindSpeedUnit;

    private WeatherInfo() {
    }

    /* loaded from: classes19.dex */
    public static class Builder {
        private String mCity;
        private int mTempUnit;
        private double mTemperature;
        private int mConditionCode = 3200;
        private double mTodaysHighTemp = Double.NaN;
        private double mTodaysLowTemp = Double.NaN;
        private double mHumidity = Double.NaN;
        private double mWindSpeed = Double.NaN;
        private double mWindDirection = Double.NaN;
        private int mWindSpeedUnit = 2;
        private long mTimestamp = -1;
        private List<DayForecast> mForecastList = new ArrayList(0);

        public Builder(String cityName, double temperature, int tempUnit) {
            if (cityName == null) {
                throw new IllegalArgumentException("City name can't be null");
            }
            if (Double.isNaN(temperature)) {
                throw new IllegalArgumentException("Invalid temperature");
            }
            if (!isValidTempUnit(tempUnit)) {
                throw new IllegalArgumentException("Invalid temperature unit");
            }
            this.mCity = cityName;
            this.mTemperature = temperature;
            this.mTempUnit = tempUnit;
        }

        public Builder setTimestamp(long timeStamp) {
            this.mTimestamp = timeStamp;
            return this;
        }

        public Builder setHumidity(double humidity) {
            if (Double.isNaN(humidity)) {
                throw new IllegalArgumentException("Invalid humidity value");
            }
            this.mHumidity = humidity;
            return this;
        }

        public Builder setWind(double windSpeed, double windDirection, int windSpeedUnit) {
            if (Double.isNaN(windSpeed)) {
                throw new IllegalArgumentException("Invalid wind speed value");
            }
            if (Double.isNaN(windDirection)) {
                throw new IllegalArgumentException("Invalid wind direction value");
            }
            if (!isValidWindSpeedUnit(windSpeedUnit)) {
                throw new IllegalArgumentException("Invalid speed unit");
            }
            this.mWindSpeed = windSpeed;
            this.mWindSpeedUnit = windSpeedUnit;
            this.mWindDirection = windDirection;
            return this;
        }

        public Builder setWeatherCondition(int conditionCode) {
            if (!WeatherInfo.isValidWeatherCode(conditionCode)) {
                throw new IllegalArgumentException("Invalid weather condition code");
            }
            this.mConditionCode = conditionCode;
            return this;
        }

        public Builder setForecast(List<DayForecast> forecasts) {
            if (forecasts == null) {
                throw new IllegalArgumentException("Forecast list can't be null");
            }
            this.mForecastList = forecasts;
            return this;
        }

        public Builder setTodaysHigh(double todaysHigh) {
            if (Double.isNaN(todaysHigh)) {
                throw new IllegalArgumentException("Invalid temperature value");
            }
            this.mTodaysHighTemp = todaysHigh;
            return this;
        }

        public Builder setTodaysLow(double todaysLow) {
            if (Double.isNaN(todaysLow)) {
                throw new IllegalArgumentException("Invalid temperature value");
            }
            this.mTodaysLowTemp = todaysLow;
            return this;
        }

        public WeatherInfo build() {
            WeatherInfo info = new WeatherInfo();
            info.mCity = this.mCity;
            info.mConditionCode = this.mConditionCode;
            info.mTemperature = this.mTemperature;
            info.mTempUnit = this.mTempUnit;
            info.mHumidity = this.mHumidity;
            info.mWindSpeed = this.mWindSpeed;
            info.mWindDirection = this.mWindDirection;
            info.mWindSpeedUnit = this.mWindSpeedUnit;
            info.mTimestamp = this.mTimestamp == -1 ? System.currentTimeMillis() : this.mTimestamp;
            info.mForecastList = this.mForecastList;
            info.mTodaysHighTemp = this.mTodaysHighTemp;
            info.mTodaysLowTemp = this.mTodaysLowTemp;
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

        private boolean isValidWindSpeedUnit(int unit) {
            switch (unit) {
                case 1:
                case 2:
                    return true;
                default:
                    return false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isValidWeatherCode(int code) {
        if ((code < 0 || code > 44) && code != 3200) {
            return false;
        }
        return true;
    }

    public String getCity() {
        return this.mCity;
    }

    public int getConditionCode() {
        return this.mConditionCode;
    }

    public double getHumidity() {
        return this.mHumidity;
    }

    public long getTimestamp() {
        return this.mTimestamp;
    }

    public double getWindDirection() {
        return this.mWindDirection;
    }

    public double getWindSpeed() {
        return this.mWindSpeed;
    }

    public int getWindSpeedUnit() {
        return this.mWindSpeedUnit;
    }

    public double getTemperature() {
        return this.mTemperature;
    }

    public int getTemperatureUnit() {
        return this.mTempUnit;
    }

    public double getTodaysHigh() {
        return this.mTodaysHighTemp;
    }

    public double getTodaysLow() {
        return this.mTodaysLowTemp;
    }

    public List<DayForecast> getForecasts() {
        return new ArrayList(this.mForecastList);
    }

    private WeatherInfo(Parcel parcel) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(parcel);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 5) {
            this.mKey = parcel.readString();
            this.mCity = parcel.readString();
            this.mConditionCode = parcel.readInt();
            this.mTemperature = parcel.readDouble();
            this.mTempUnit = parcel.readInt();
            this.mHumidity = parcel.readDouble();
            this.mWindSpeed = parcel.readDouble();
            this.mWindDirection = parcel.readDouble();
            this.mWindSpeedUnit = parcel.readInt();
            this.mTodaysHighTemp = parcel.readDouble();
            this.mTodaysLowTemp = parcel.readDouble();
            this.mTimestamp = parcel.readLong();
            this.mForecastList = new ArrayList();
            for (int forecastListSize = parcel.readInt(); forecastListSize > 0; forecastListSize--) {
                this.mForecastList.add(DayForecast.CREATOR.createFromParcel(parcel));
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
        dest.writeString(this.mCity);
        dest.writeInt(this.mConditionCode);
        dest.writeDouble(this.mTemperature);
        dest.writeInt(this.mTempUnit);
        dest.writeDouble(this.mHumidity);
        dest.writeDouble(this.mWindSpeed);
        dest.writeDouble(this.mWindDirection);
        dest.writeInt(this.mWindSpeedUnit);
        dest.writeDouble(this.mTodaysHighTemp);
        dest.writeDouble(this.mTodaysLowTemp);
        dest.writeLong(this.mTimestamp);
        dest.writeInt(this.mForecastList.size());
        for (DayForecast dayForecast : this.mForecastList) {
            dayForecast.writeToParcel(dest, 0);
        }
        parcelInfo.complete();
    }

    /* loaded from: classes19.dex */
    public static class DayForecast implements Parcelable {
        public static final Parcelable.Creator<DayForecast> CREATOR = new Parcelable.Creator<DayForecast>() { // from class: cyanogenmod.weather.WeatherInfo.DayForecast.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public DayForecast createFromParcel(Parcel source) {
                return new DayForecast(source);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public DayForecast[] newArray(int size) {
                return new DayForecast[size];
            }
        };
        int mConditionCode;
        double mHigh;
        String mKey;
        double mLow;

        private DayForecast() {
        }

        /* loaded from: classes19.dex */
        public static class Builder {
            int mConditionCode;
            double mLow = Double.NaN;
            double mHigh = Double.NaN;

            public Builder(int conditionCode) {
                if (!WeatherInfo.isValidWeatherCode(conditionCode)) {
                    throw new IllegalArgumentException("Invalid weather condition code");
                }
                this.mConditionCode = conditionCode;
            }

            public Builder setHigh(double high) {
                if (Double.isNaN(high)) {
                    throw new IllegalArgumentException("Invalid high forecast temperature");
                }
                this.mHigh = high;
                return this;
            }

            public Builder setLow(double low) {
                if (Double.isNaN(low)) {
                    throw new IllegalArgumentException("Invalid low forecast temperature");
                }
                this.mLow = low;
                return this;
            }

            public DayForecast build() {
                DayForecast forecast = new DayForecast();
                forecast.mLow = this.mLow;
                forecast.mHigh = this.mHigh;
                forecast.mConditionCode = this.mConditionCode;
                forecast.mKey = UUID.randomUUID().toString();
                return forecast;
            }
        }

        public double getLow() {
            return this.mLow;
        }

        public double getHigh() {
            return this.mHigh;
        }

        public int getConditionCode() {
            return this.mConditionCode;
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            Concierge.ParcelInfo parcelInfo = Concierge.prepareParcel(dest);
            dest.writeString(this.mKey);
            dest.writeDouble(this.mLow);
            dest.writeDouble(this.mHigh);
            dest.writeInt(this.mConditionCode);
            parcelInfo.complete();
        }

        private DayForecast(Parcel parcel) {
            Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(parcel);
            int parcelableVersion = parcelInfo.getParcelVersion();
            if (parcelableVersion >= 5) {
                this.mKey = parcel.readString();
                this.mLow = parcel.readDouble();
                this.mHigh = parcel.readDouble();
                this.mConditionCode = parcel.readInt();
            }
            parcelInfo.complete();
        }

        public String toString() {
            return "{Low temp: " + this.mLow + " High temp: " + this.mHigh + " Condition code: " + this.mConditionCode + "}";
        }

        public int hashCode() {
            int result = (1 * 31) + (this.mKey != null ? this.mKey.hashCode() : 0);
            return result;
        }

        public boolean equals(Object obj) {
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            DayForecast forecast = (DayForecast) obj;
            return TextUtils.equals(this.mKey, forecast.mKey);
        }
    }

    public String toString() {
        StringBuilder builder = new StringBuilder().append(" City Name: ").append(this.mCity).append(" Condition Code: ").append(this.mConditionCode).append(" Temperature: ").append(this.mTemperature).append(" Temperature Unit: ").append(this.mTempUnit).append(" Humidity: ").append(this.mHumidity).append(" Wind speed: ").append(this.mWindSpeed).append(" Wind direction: ").append(this.mWindDirection).append(" Wind Speed Unit: ").append(this.mWindSpeedUnit).append(" Today's high temp: ").append(this.mTodaysHighTemp).append(" Today's low temp: ").append(this.mTodaysLowTemp).append(" Timestamp: ").append(this.mTimestamp).append(" Forecasts: [");
        for (DayForecast dayForecast : this.mForecastList) {
            builder.append(dayForecast.toString());
        }
        return builder.append("]}").toString();
    }

    public int hashCode() {
        int result = (1 * 31) + (this.mKey != null ? this.mKey.hashCode() : 0);
        return result;
    }

    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        WeatherInfo info = (WeatherInfo) obj;
        return TextUtils.equals(this.mKey, info.mKey);
    }
}
