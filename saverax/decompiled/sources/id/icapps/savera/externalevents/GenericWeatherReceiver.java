package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes14.dex */
public class GenericWeatherReceiver extends BroadcastReceiver {
    public static final String ACTION_GENERIC_WEATHER = "id.icapps.savera.ACTION_GENERIC_WEATHER";
    public static final String EXTRA_WEATHER_JSON = "WeatherJson";
    public static final String EXTRA_WEATHER_SECONDARY_JSON = "WeatherSecondaryJson";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GenericWeatherReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            LOG.warn("Intent is null");
            return;
        }
        if (!ACTION_GENERIC_WEATHER.equals(intent.getAction())) {
            LOG.warn("Unknown action {}", intent.getAction());
            return;
        }
        Bundle bundle = intent.getExtras();
        if (bundle == null) {
            LOG.warn("Intent has no extras");
            return;
        }
        if (!bundle.containsKey(EXTRA_WEATHER_JSON)) {
            LOG.warn("Bundle key {} not found", EXTRA_WEATHER_JSON);
            return;
        }
        try {
            JSONObject primaryWeatherJson = new JSONObject((String) Objects.requireNonNull(bundle.getString(EXTRA_WEATHER_JSON)));
            WeatherSpec primaryWeather = weatherFromJson(primaryWeatherJson);
            ArrayList<WeatherSpec> weathers = new ArrayList<>();
            weathers.add(primaryWeather);
            if (bundle.containsKey(EXTRA_WEATHER_SECONDARY_JSON)) {
                JSONArray secondaryWeatherJson = new JSONArray(bundle.getString(EXTRA_WEATHER_SECONDARY_JSON, "[]"));
                for (int i = 0; i < secondaryWeatherJson.length(); i++) {
                    weathers.add(weatherFromJson(secondaryWeatherJson.getJSONObject(i)));
                }
            }
            LOG.info("Got generic weather for {} locations", Integer.valueOf(weathers.size()));
            Weather.getInstance().setWeatherSpec(weathers);
            GBApplication.deviceService().onSendWeather(weathers);
        } catch (Exception e) {
            C2505GB.toast("Gadgetbridge received broken or incompatible weather data", 0, 3, e);
        }
    }

    private WeatherSpec weatherFromJson(JSONObject weatherJson) throws JSONException {
        String str;
        String str2;
        WeatherSpec weatherSpec = new WeatherSpec();
        weatherSpec.timestamp = ((Integer) safelyGet(weatherJson, Integer.class, "timestamp", Integer.valueOf((int) (System.currentTimeMillis() / 1000)))).intValue();
        weatherSpec.location = (String) safelyGet(weatherJson, String.class, "location", "");
        weatherSpec.currentTemp = ((Integer) safelyGet(weatherJson, Integer.class, "currentTemp", 0)).intValue();
        weatherSpec.todayMinTemp = ((Integer) safelyGet(weatherJson, Integer.class, "todayMinTemp", 0)).intValue();
        weatherSpec.todayMaxTemp = ((Integer) safelyGet(weatherJson, Integer.class, "todayMaxTemp", 0)).intValue();
        weatherSpec.currentCondition = (String) safelyGet(weatherJson, String.class, "currentCondition", "");
        weatherSpec.currentConditionCode = ((Integer) safelyGet(weatherJson, Integer.class, "currentConditionCode", 0)).intValue();
        weatherSpec.currentHumidity = ((Integer) safelyGet(weatherJson, Integer.class, "currentHumidity", 0)).intValue();
        Double valueOf = Double.valueOf(0.0d);
        weatherSpec.windSpeed = ((Number) safelyGet(weatherJson, Number.class, "windSpeed", valueOf)).floatValue();
        weatherSpec.windDirection = ((Integer) safelyGet(weatherJson, Integer.class, "windDirection", 0)).intValue();
        weatherSpec.uvIndex = ((Number) safelyGet(weatherJson, Number.class, "uvIndex", valueOf)).floatValue();
        weatherSpec.precipProbability = ((Integer) safelyGet(weatherJson, Integer.class, "precipProbability", 0)).intValue();
        weatherSpec.dewPoint = ((Integer) safelyGet(weatherJson, Integer.class, "dewPoint", 0)).intValue();
        weatherSpec.pressure = ((Number) safelyGet(weatherJson, Number.class, "pressure", 0)).floatValue();
        weatherSpec.cloudCover = ((Integer) safelyGet(weatherJson, Integer.class, "cloudCover", 0)).intValue();
        weatherSpec.visibility = ((Number) safelyGet(weatherJson, Number.class, "visibility", 0)).floatValue();
        weatherSpec.sunRise = ((Integer) safelyGet(weatherJson, Integer.class, "sunRise", 0)).intValue();
        weatherSpec.sunSet = ((Integer) safelyGet(weatherJson, Integer.class, "sunSet", 0)).intValue();
        weatherSpec.moonRise = ((Integer) safelyGet(weatherJson, Integer.class, "moonRise", 0)).intValue();
        weatherSpec.moonSet = ((Integer) safelyGet(weatherJson, Integer.class, "moonSet", 0)).intValue();
        weatherSpec.moonPhase = ((Integer) safelyGet(weatherJson, Integer.class, "moonPhase", 0)).intValue();
        String str3 = "timestamp";
        weatherSpec.latitude = ((Number) safelyGet(weatherJson, Number.class, "latitude", 0)).floatValue();
        weatherSpec.longitude = ((Number) safelyGet(weatherJson, Number.class, "longitude", 0)).floatValue();
        weatherSpec.feelsLikeTemp = ((Integer) safelyGet(weatherJson, Integer.class, "feelsLikeTemp", 0)).intValue();
        String str4 = "moonPhase";
        weatherSpec.isCurrentLocation = ((Integer) safelyGet(weatherJson, Integer.class, "isCurrentLocation", -1)).intValue();
        if (weatherJson.has("airQuality")) {
            weatherSpec.airQuality = toAirQuality(weatherJson.getJSONObject("airQuality"));
        }
        String str5 = "airQuality";
        String str6 = "humidity";
        String str7 = "conditionCode";
        if (!weatherJson.has("forecasts")) {
            str = "humidity";
            str2 = "conditionCode";
        } else {
            JSONArray forecastArray = weatherJson.getJSONArray("forecasts");
            weatherSpec.forecasts = new ArrayList<>();
            int l = forecastArray.length();
            int i = 0;
            while (i < l) {
                int l2 = l;
                JSONObject forecastJson = forecastArray.getJSONObject(i);
                WeatherSpec.Daily forecast = new WeatherSpec.Daily();
                JSONArray forecastArray2 = forecastArray;
                String str8 = str7;
                forecast.conditionCode = ((Integer) safelyGet(forecastJson, Integer.class, str7, 0)).intValue();
                forecast.humidity = ((Integer) safelyGet(forecastJson, Integer.class, str6, 0)).intValue();
                String str9 = str6;
                forecast.maxTemp = ((Integer) safelyGet(forecastJson, Integer.class, "maxTemp", 0)).intValue();
                forecast.minTemp = ((Integer) safelyGet(forecastJson, Integer.class, "minTemp", 0)).intValue();
                forecast.windSpeed = ((Number) safelyGet(forecastJson, Number.class, "windSpeed", 0)).floatValue();
                forecast.windDirection = ((Integer) safelyGet(forecastJson, Integer.class, "windDirection", 0)).intValue();
                forecast.uvIndex = ((Number) safelyGet(forecastJson, Number.class, "uvIndex", valueOf)).floatValue();
                forecast.precipProbability = ((Integer) safelyGet(forecastJson, Integer.class, "precipProbability", 0)).intValue();
                forecast.sunRise = ((Integer) safelyGet(forecastJson, Integer.class, "sunRise", 0)).intValue();
                forecast.sunSet = ((Integer) safelyGet(forecastJson, Integer.class, "sunSet", 0)).intValue();
                forecast.moonRise = ((Integer) safelyGet(forecastJson, Integer.class, "moonRise", 0)).intValue();
                forecast.moonSet = ((Integer) safelyGet(forecastJson, Integer.class, "moonSet", 0)).intValue();
                String str10 = str4;
                forecast.moonPhase = ((Integer) safelyGet(forecastJson, Integer.class, str10, 0)).intValue();
                String str11 = str5;
                if (!forecastJson.has(str11)) {
                    str4 = str10;
                } else {
                    str4 = str10;
                    forecast.airQuality = toAirQuality(forecastJson.getJSONObject(str11));
                }
                weatherSpec.forecasts.add(forecast);
                i++;
                str5 = str11;
                l = l2;
                forecastArray = forecastArray2;
                str6 = str9;
                str7 = str8;
            }
            str = str6;
            str2 = str7;
        }
        if (weatherJson.has("hourly")) {
            JSONArray forecastArray3 = weatherJson.getJSONArray("hourly");
            weatherSpec.hourly = new ArrayList<>();
            int i2 = 0;
            int l3 = forecastArray3.length();
            while (i2 < l3) {
                JSONObject forecastJson2 = forecastArray3.getJSONObject(i2);
                WeatherSpec.Hourly forecast2 = new WeatherSpec.Hourly();
                String str12 = str3;
                forecast2.timestamp = ((Integer) safelyGet(forecastJson2, Integer.class, str12, 0)).intValue();
                forecast2.temp = ((Integer) safelyGet(forecastJson2, Integer.class, "temp", 0)).intValue();
                forecast2.conditionCode = ((Integer) safelyGet(forecastJson2, Integer.class, str2, 0)).intValue();
                forecast2.humidity = ((Integer) safelyGet(forecastJson2, Integer.class, str, 0)).intValue();
                forecast2.windSpeed = ((Number) safelyGet(forecastJson2, Number.class, "windSpeed", 0)).floatValue();
                forecast2.windDirection = ((Integer) safelyGet(forecastJson2, Integer.class, "windDirection", 0)).intValue();
                forecast2.uvIndex = ((Number) safelyGet(forecastJson2, Number.class, "uvIndex", valueOf)).floatValue();
                forecast2.precipProbability = ((Integer) safelyGet(forecastJson2, Integer.class, "precipProbability", 0)).intValue();
                weatherSpec.hourly.add(forecast2);
                i2++;
                forecastArray3 = forecastArray3;
                str3 = str12;
            }
        }
        return weatherSpec;
    }

    private WeatherSpec.AirQuality toAirQuality(JSONObject jsonObject) {
        WeatherSpec.AirQuality airQuality = new WeatherSpec.AirQuality();
        airQuality.aqi = ((Integer) safelyGet(jsonObject, Integer.class, "aqi", -1)).intValue();
        airQuality.f614co = ((Number) safelyGet(jsonObject, Number.class, "co", -1)).floatValue();
        airQuality.no2 = ((Number) safelyGet(jsonObject, Number.class, "no2", -1)).floatValue();
        airQuality.f615o3 = ((Number) safelyGet(jsonObject, Number.class, "o3", -1)).floatValue();
        airQuality.pm10 = ((Number) safelyGet(jsonObject, Number.class, "pm10", -1)).floatValue();
        airQuality.pm25 = ((Number) safelyGet(jsonObject, Number.class, "pm25", -1)).floatValue();
        airQuality.so2 = ((Number) safelyGet(jsonObject, Number.class, "so2", -1)).floatValue();
        airQuality.coAqi = ((Integer) safelyGet(jsonObject, Integer.class, "coAqi", -1)).intValue();
        airQuality.no2Aqi = ((Integer) safelyGet(jsonObject, Integer.class, "no2Aqi", -1)).intValue();
        airQuality.o3Aqi = ((Integer) safelyGet(jsonObject, Integer.class, "o3Aqi", -1)).intValue();
        airQuality.pm10Aqi = ((Integer) safelyGet(jsonObject, Integer.class, "pm10Aqi", -1)).intValue();
        airQuality.pm25Aqi = ((Integer) safelyGet(jsonObject, Integer.class, "pm25Aqi", -1)).intValue();
        airQuality.so2Aqi = ((Integer) safelyGet(jsonObject, Integer.class, "so2Aqi", -1)).intValue();
        return airQuality;
    }

    private <T> T safelyGet(JSONObject jSONObject, Class<T> cls, String str, T t) {
        try {
            if (jSONObject.has(str)) {
                T t2 = (T) jSONObject.get(str);
                if (cls.isInstance(t2)) {
                    return t2;
                }
            }
        } catch (Exception e) {
        }
        return t;
    }
}
