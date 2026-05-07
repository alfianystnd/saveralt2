package id.icapps.savera.model;

import android.location.Location;
import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes15.dex */
public class WeatherSpec implements Parcelable, Serializable {
    public static final int VERSION = 4;
    private static final long serialVersionUID = 4;
    public AirQuality airQuality;
    public int cloudCover;
    public String currentCondition;
    public int currentConditionCode;
    public int currentHumidity;
    public int currentTemp;
    public int dewPoint;
    public int feelsLikeTemp;
    public ArrayList<Daily> forecasts;
    public ArrayList<Hourly> hourly;
    public int isCurrentLocation;
    public float latitude;
    public String location;
    public float longitude;
    public int moonPhase;
    public int moonRise;
    public int moonSet;
    public int precipProbability;
    public float pressure;
    public int sunRise;
    public int sunSet;
    public int timestamp;
    public int todayMaxTemp;
    public int todayMinTemp;
    public float uvIndex;
    public float visibility;
    public int windDirection;
    public float windSpeed;
    public static final Parcelable.Creator<WeatherSpec> CREATOR = new Parcelable.Creator<WeatherSpec>() { // from class: id.icapps.savera.model.WeatherSpec.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherSpec createFromParcel(Parcel in) {
            return new WeatherSpec(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WeatherSpec[] newArray(int size) {
            return new WeatherSpec[size];
        }
    };
    static final float[] beaufort = {2.0f, 6.0f, 12.0f, 20.0f, 29.0f, 39.0f, 50.0f, 62.0f, 75.0f, 89.0f, 103.0f, 118.0f};

    public WeatherSpec() {
        this.currentConditionCode = 3200;
        this.isCurrentLocation = -1;
        this.forecasts = new ArrayList<>();
        this.hourly = new ArrayList<>();
    }

    public static int toBeaufort(float speed) {
        int l = 0;
        while (l < beaufort.length && beaufort[l] < speed) {
            l++;
        }
        return l;
    }

    public int windSpeedAsBeaufort() {
        return toBeaufort(this.windSpeed);
    }

    public Location getLocation() {
        if (this.latitude == 0.0f && this.longitude == 0.0f) {
            return null;
        }
        Location location = new Location("weatherSpec");
        location.setLatitude(this.latitude);
        location.setLongitude(this.longitude);
        return location;
    }

    protected WeatherSpec(Parcel in) {
        this.currentConditionCode = 3200;
        this.isCurrentLocation = -1;
        this.forecasts = new ArrayList<>();
        this.hourly = new ArrayList<>();
        int version = in.readInt();
        if (version >= 2) {
            this.timestamp = in.readInt();
            this.location = in.readString();
            this.currentTemp = in.readInt();
            this.currentConditionCode = in.readInt();
            this.currentCondition = in.readString();
            this.currentHumidity = in.readInt();
            this.todayMaxTemp = in.readInt();
            this.todayMinTemp = in.readInt();
            this.windSpeed = in.readFloat();
            this.windDirection = in.readInt();
            if (version < 4) {
                ArrayList<Forecast> oldForecasts = new ArrayList<>();
                in.readList(oldForecasts, Forecast.class.getClassLoader());
                Iterator<Forecast> it = oldForecasts.iterator();
                while (it.hasNext()) {
                    Forecast forecast = it.next();
                    Daily d = new Daily();
                    d.minTemp = forecast.minTemp;
                    d.maxTemp = forecast.maxTemp;
                    d.conditionCode = forecast.conditionCode;
                    d.humidity = forecast.humidity;
                    this.forecasts.add(d);
                }
            } else {
                in.readList(this.forecasts, Daily.class.getClassLoader());
            }
        }
        if (version >= 3) {
            this.uvIndex = in.readFloat();
            this.precipProbability = in.readInt();
        }
        if (version >= 4) {
            this.dewPoint = in.readInt();
            this.pressure = in.readFloat();
            this.cloudCover = in.readInt();
            this.visibility = in.readFloat();
            this.sunRise = in.readInt();
            this.sunSet = in.readInt();
            this.moonRise = in.readInt();
            this.moonSet = in.readInt();
            this.moonPhase = in.readInt();
            this.latitude = in.readFloat();
            this.longitude = in.readFloat();
            this.feelsLikeTemp = in.readInt();
            this.isCurrentLocation = in.readInt();
            this.airQuality = (AirQuality) in.readParcelable(AirQuality.class.getClassLoader());
            in.readList(this.hourly, Hourly.class.getClassLoader());
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(4);
        dest.writeInt(this.timestamp);
        dest.writeString(this.location);
        dest.writeInt(this.currentTemp);
        dest.writeInt(this.currentConditionCode);
        dest.writeString(this.currentCondition);
        dest.writeInt(this.currentHumidity);
        dest.writeInt(this.todayMaxTemp);
        dest.writeInt(this.todayMinTemp);
        dest.writeFloat(this.windSpeed);
        dest.writeInt(this.windDirection);
        dest.writeList(this.forecasts);
        dest.writeFloat(this.uvIndex);
        dest.writeInt(this.precipProbability);
        dest.writeInt(this.dewPoint);
        dest.writeFloat(this.pressure);
        dest.writeInt(this.cloudCover);
        dest.writeFloat(this.visibility);
        dest.writeInt(this.sunRise);
        dest.writeInt(this.sunSet);
        dest.writeInt(this.moonRise);
        dest.writeInt(this.moonSet);
        dest.writeInt(this.moonPhase);
        dest.writeFloat(this.latitude);
        dest.writeFloat(this.longitude);
        dest.writeInt(this.feelsLikeTemp);
        dest.writeInt(this.isCurrentLocation);
        dest.writeParcelable(this.airQuality, 0);
        dest.writeList(this.hourly);
    }

    public Daily todayAsDaily() {
        Daily daily = new Daily();
        daily.minTemp = this.todayMinTemp;
        daily.maxTemp = this.todayMaxTemp;
        daily.conditionCode = this.currentConditionCode;
        daily.humidity = this.currentHumidity;
        daily.windSpeed = this.windSpeed;
        daily.windDirection = this.windDirection;
        daily.uvIndex = this.uvIndex;
        daily.precipProbability = this.precipProbability;
        daily.sunRise = this.sunRise;
        daily.sunSet = this.sunSet;
        daily.moonRise = this.moonRise;
        daily.moonSet = this.moonSet;
        daily.moonPhase = this.moonPhase;
        daily.airQuality = this.airQuality;
        return daily;
    }

    @Deprecated
    /* loaded from: classes15.dex */
    public static class Forecast implements Parcelable, Serializable {
        public static final Parcelable.Creator<Forecast> CREATOR = new Parcelable.Creator<Forecast>() { // from class: id.icapps.savera.model.WeatherSpec.Forecast.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Forecast createFromParcel(Parcel in) {
                return new Forecast(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Forecast[] newArray(int size) {
                return new Forecast[size];
            }
        };
        private static final long serialVersionUID = 1;
        public int conditionCode;
        public int humidity;
        public int maxTemp;
        public int minTemp;

        public Forecast() {
        }

        public Forecast(int minTemp, int maxTemp, int conditionCode, int humidity) {
            this.minTemp = minTemp;
            this.maxTemp = maxTemp;
            this.conditionCode = conditionCode;
            this.humidity = humidity;
        }

        Forecast(Parcel in) {
            this.minTemp = in.readInt();
            this.maxTemp = in.readInt();
            this.conditionCode = in.readInt();
            this.humidity = in.readInt();
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(this.minTemp);
            dest.writeInt(this.maxTemp);
            dest.writeInt(this.conditionCode);
            dest.writeInt(this.humidity);
        }
    }

    /* loaded from: classes15.dex */
    public static class AirQuality implements Parcelable, Serializable {
        public static final Parcelable.Creator<AirQuality> CREATOR = new Parcelable.Creator<AirQuality>() { // from class: id.icapps.savera.model.WeatherSpec.AirQuality.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public AirQuality createFromParcel(Parcel in) {
                return new AirQuality(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public AirQuality[] newArray(int size) {
                return new AirQuality[size];
            }
        };
        public static final int VERSION = 1;
        private static final long serialVersionUID = 1;
        public int aqi;

        /* renamed from: co */
        public float f614co;
        public int coAqi;
        public float no2;
        public int no2Aqi;

        /* renamed from: o3 */
        public float f615o3;
        public int o3Aqi;
        public float pm10;
        public int pm10Aqi;
        public float pm25;
        public int pm25Aqi;
        public float so2;
        public int so2Aqi;

        public AirQuality() {
            this.aqi = -1;
            this.f614co = -1.0f;
            this.no2 = -1.0f;
            this.f615o3 = -1.0f;
            this.pm10 = -1.0f;
            this.pm25 = -1.0f;
            this.so2 = -1.0f;
            this.coAqi = -1;
            this.no2Aqi = -1;
            this.o3Aqi = -1;
            this.pm10Aqi = -1;
            this.pm25Aqi = -1;
            this.so2Aqi = -1;
        }

        AirQuality(Parcel in) {
            this.aqi = -1;
            this.f614co = -1.0f;
            this.no2 = -1.0f;
            this.f615o3 = -1.0f;
            this.pm10 = -1.0f;
            this.pm25 = -1.0f;
            this.so2 = -1.0f;
            this.coAqi = -1;
            this.no2Aqi = -1;
            this.o3Aqi = -1;
            this.pm10Aqi = -1;
            this.pm25Aqi = -1;
            this.so2Aqi = -1;
            in.readInt();
            this.aqi = in.readInt();
            this.f614co = in.readFloat();
            this.no2 = in.readFloat();
            this.f615o3 = in.readFloat();
            this.pm10 = in.readFloat();
            this.pm25 = in.readFloat();
            this.so2 = in.readFloat();
            this.coAqi = in.readInt();
            this.no2Aqi = in.readInt();
            this.o3Aqi = in.readInt();
            this.pm10Aqi = in.readInt();
            this.pm25Aqi = in.readInt();
            this.so2Aqi = in.readInt();
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(1);
            dest.writeInt(this.aqi);
            dest.writeFloat(this.f614co);
            dest.writeFloat(this.no2);
            dest.writeFloat(this.f615o3);
            dest.writeFloat(this.pm10);
            dest.writeFloat(this.pm25);
            dest.writeFloat(this.so2);
            dest.writeInt(this.coAqi);
            dest.writeInt(this.no2Aqi);
            dest.writeInt(this.o3Aqi);
            dest.writeInt(this.pm10Aqi);
            dest.writeInt(this.pm25Aqi);
            dest.writeInt(this.so2Aqi);
        }
    }

    /* loaded from: classes15.dex */
    public static class Daily implements Parcelable, Serializable {
        public static final Parcelable.Creator<Daily> CREATOR = new Parcelable.Creator<Daily>() { // from class: id.icapps.savera.model.WeatherSpec.Daily.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Daily createFromParcel(Parcel in) {
                return new Daily(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Daily[] newArray(int size) {
                return new Daily[size];
            }
        };
        public static final int VERSION = 1;
        private static final long serialVersionUID = 1;
        public AirQuality airQuality;
        public int conditionCode;
        public int humidity;
        public int maxTemp;
        public int minTemp;
        public int moonPhase;
        public int moonRise;
        public int moonSet;
        public int precipProbability;
        public int sunRise;
        public int sunSet;
        public float uvIndex;
        public int windDirection;
        public float windSpeed;

        public Daily() {
        }

        Daily(Parcel in) {
            in.readInt();
            this.minTemp = in.readInt();
            this.maxTemp = in.readInt();
            this.conditionCode = in.readInt();
            this.humidity = in.readInt();
            this.windSpeed = in.readFloat();
            this.windDirection = in.readInt();
            this.uvIndex = in.readFloat();
            this.precipProbability = in.readInt();
            this.sunRise = in.readInt();
            this.sunSet = in.readInt();
            this.moonRise = in.readInt();
            this.moonSet = in.readInt();
            this.moonPhase = in.readInt();
            this.airQuality = (AirQuality) in.readParcelable(AirQuality.class.getClassLoader());
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(1);
            dest.writeInt(this.minTemp);
            dest.writeInt(this.maxTemp);
            dest.writeInt(this.conditionCode);
            dest.writeInt(this.humidity);
            dest.writeFloat(this.windSpeed);
            dest.writeInt(this.windDirection);
            dest.writeFloat(this.uvIndex);
            dest.writeInt(this.precipProbability);
            dest.writeInt(this.sunRise);
            dest.writeInt(this.sunSet);
            dest.writeInt(this.moonRise);
            dest.writeInt(this.moonSet);
            dest.writeInt(this.moonPhase);
            dest.writeParcelable(this.airQuality, 0);
        }

        public int windSpeedAsBeaufort() {
            return WeatherSpec.toBeaufort(this.windSpeed);
        }
    }

    /* loaded from: classes15.dex */
    public static class Hourly implements Parcelable, Serializable {
        public static final Parcelable.Creator<Hourly> CREATOR = new Parcelable.Creator<Hourly>() { // from class: id.icapps.savera.model.WeatherSpec.Hourly.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Hourly createFromParcel(Parcel in) {
                return new Hourly(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public Hourly[] newArray(int size) {
                return new Hourly[size];
            }
        };
        public static final int VERSION = 1;
        private static final long serialVersionUID = 1;
        public int conditionCode;
        public int humidity;
        public int precipProbability;
        public int temp;
        public int timestamp;
        public float uvIndex;
        public int windDirection;
        public float windSpeed;

        public Hourly() {
        }

        Hourly(Parcel in) {
            in.readInt();
            this.timestamp = in.readInt();
            this.temp = in.readInt();
            this.conditionCode = in.readInt();
            this.humidity = in.readInt();
            this.windSpeed = in.readFloat();
            this.windDirection = in.readInt();
            this.uvIndex = in.readFloat();
            this.precipProbability = in.readInt();
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(1);
            dest.writeInt(this.timestamp);
            dest.writeInt(this.temp);
            dest.writeInt(this.conditionCode);
            dest.writeInt(this.humidity);
            dest.writeFloat(this.windSpeed);
            dest.writeInt(this.windDirection);
            dest.writeFloat(this.uvIndex);
            dest.writeInt(this.precipProbability);
        }

        public int windSpeedAsBeaufort() {
            return WeatherSpec.toBeaufort(this.windSpeed);
        }
    }
}
