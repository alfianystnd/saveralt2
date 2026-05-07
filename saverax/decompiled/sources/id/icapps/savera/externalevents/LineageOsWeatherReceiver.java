package id.icapps.savera.externalevents;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import lineageos.weather.LineageWeatherManager;
import lineageos.weather.WeatherInfo;
import lineageos.weather.WeatherLocation;
import lineageos.weather.util.WeatherUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class LineageOsWeatherReceiver extends BroadcastReceiver implements LineageWeatherManager.WeatherUpdateRequestListener, LineageWeatherManager.LookupCityRequestListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LineageOsWeatherReceiver.class);
    private WeatherLocation weatherLocation;
    private PendingIntent mPendingIntent = null;
    private Context mContext = GBApplication.getContext();

    public LineageOsWeatherReceiver() {
        this.weatherLocation = null;
        LineageWeatherManager weatherManager = LineageWeatherManager.getInstance(this.mContext);
        if (weatherManager == null) {
            return;
        }
        Prefs prefs = GBApplication.getPrefs();
        String city = prefs.getString("weather_city", null);
        String cityId = prefs.getString("weather_cityid", null);
        if ((cityId == null || cityId.equals("")) && city != null && !city.equals("")) {
            lookupCity(city);
        } else if (city != null && cityId != null) {
            this.weatherLocation = new WeatherLocation.Builder(cityId, city).build();
            enablePeriodicAlarm(true);
        }
    }

    private void lookupCity(String city) {
        LineageWeatherManager weatherManager = LineageWeatherManager.getInstance(this.mContext);
        if (weatherManager != null && city != null && !city.equals("") && weatherManager.getActiveWeatherServiceProviderLabel() != null) {
            weatherManager.lookupCity(city, this);
        }
    }

    private void enablePeriodicAlarm(boolean enable) {
        if (this.mPendingIntent == null || !enable) {
            if (this.mPendingIntent == null && !enable) {
                return;
            }
            AlarmManager am = (AlarmManager) this.mContext.getSystemService("alarm");
            if (am == null) {
                LOG.warn("could not get alarm manager!");
                return;
            }
            if (enable) {
                Intent intent = new Intent("GB_UPDATE_WEATHER");
                intent.setPackage(BuildConfig.APPLICATION_ID);
                this.mPendingIntent = PendingIntentUtils.getBroadcast(this.mContext, 0, intent, 0, false);
                am.setInexactRepeating(0, AbstractComponentTracker.LINGERING_TIMEOUT + Calendar.getInstance().getTimeInMillis(), 3600000L, this.mPendingIntent);
                return;
            }
            am.cancel(this.mPendingIntent);
            this.mPendingIntent = null;
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Prefs prefs = GBApplication.getPrefs();
        String city = prefs.getString("weather_city", null);
        String cityId = prefs.getString("weather_cityid", null);
        if (city != null && !city.equals("") && cityId == null) {
            lookupCity(city);
        } else {
            requestWeather();
        }
    }

    private void requestWeather() {
        LineageWeatherManager weatherManager = LineageWeatherManager.getInstance(GBApplication.getContext());
        if (weatherManager.getActiveWeatherServiceProviderLabel() != null && this.weatherLocation != null) {
            weatherManager.requestWeatherUpdate(this.weatherLocation, this);
        }
    }

    private static int LineageOSToYahooCondition(int cmCondition) {
        if (cmCondition <= 11) {
            return cmCondition;
        }
        if (cmCondition <= 37) {
            int yahooCondition = cmCondition + 1;
            return yahooCondition;
        }
        if (cmCondition <= 40) {
            int yahooCondition2 = cmCondition + 2;
            return yahooCondition2;
        }
        if (cmCondition <= 44) {
            int yahooCondition3 = cmCondition + 3;
            return yahooCondition3;
        }
        return 3200;
    }

    @Override // lineageos.weather.LineageWeatherManager.WeatherUpdateRequestListener
    public void onWeatherRequestCompleted(int status, WeatherInfo weatherInfo) {
        if (weatherInfo != null) {
            LOG.info("weather: " + weatherInfo.toString());
            WeatherSpec weatherSpec = new WeatherSpec();
            weatherSpec.timestamp = (int) (weatherInfo.getTimestamp() / 1000);
            weatherSpec.location = weatherInfo.getCity();
            if (weatherInfo.getTemperatureUnit() == 2) {
                weatherSpec.currentTemp = ((int) WeatherUtils.fahrenheitToCelsius(weatherInfo.getTemperature())) + 273;
                weatherSpec.todayMaxTemp = ((int) WeatherUtils.fahrenheitToCelsius(weatherInfo.getTodaysHigh())) + 273;
                weatherSpec.todayMinTemp = ((int) WeatherUtils.fahrenheitToCelsius(weatherInfo.getTodaysLow())) + 273;
            } else {
                weatherSpec.currentTemp = ((int) weatherInfo.getTemperature()) + 273;
                weatherSpec.todayMaxTemp = ((int) weatherInfo.getTodaysHigh()) + 273;
                weatherSpec.todayMinTemp = ((int) weatherInfo.getTodaysLow()) + 273;
            }
            if (weatherInfo.getWindSpeedUnit() == 2) {
                weatherSpec.windSpeed = ((float) weatherInfo.getWindSpeed()) * 1.609344f;
            } else {
                weatherSpec.windSpeed = (float) weatherInfo.getWindSpeed();
            }
            weatherSpec.windDirection = (int) weatherInfo.getWindDirection();
            weatherSpec.currentConditionCode = Weather.mapToOpenWeatherMapCondition(LineageOSToYahooCondition(weatherInfo.getConditionCode()));
            weatherSpec.currentCondition = Weather.getConditionString(weatherSpec.currentConditionCode);
            weatherSpec.currentHumidity = (int) weatherInfo.getHumidity();
            weatherSpec.forecasts = new ArrayList<>();
            List<WeatherInfo.DayForecast> forecasts = weatherInfo.getForecasts();
            for (int i = 1; i < forecasts.size(); i++) {
                WeatherInfo.DayForecast cmForecast = forecasts.get(i);
                WeatherSpec.Daily gbForecast = new WeatherSpec.Daily();
                if (weatherInfo.getTemperatureUnit() == 2) {
                    gbForecast.maxTemp = ((int) WeatherUtils.fahrenheitToCelsius(cmForecast.getHigh())) + 273;
                    gbForecast.minTemp = ((int) WeatherUtils.fahrenheitToCelsius(cmForecast.getLow())) + 273;
                } else {
                    gbForecast.maxTemp = ((int) cmForecast.getHigh()) + 273;
                    gbForecast.minTemp = ((int) cmForecast.getLow()) + 273;
                }
                gbForecast.conditionCode = Weather.mapToOpenWeatherMapCondition(LineageOSToYahooCondition(cmForecast.getConditionCode()));
                weatherSpec.forecasts.add(gbForecast);
            }
            ArrayList<WeatherSpec> weatherSpecs = new ArrayList<>(Collections.singletonList(weatherSpec));
            Weather.getInstance().setWeatherSpec(weatherSpecs);
            GBApplication.deviceService().onSendWeather(weatherSpecs);
            return;
        }
        LOG.info("request has returned null for WeatherInfo");
    }

    @Override // lineageos.weather.LineageWeatherManager.LookupCityRequestListener
    public void onLookupCityRequestCompleted(int result, List<WeatherLocation> list) {
        if (list != null) {
            this.weatherLocation = list.get(0);
            String cityId = this.weatherLocation.getCityId();
            String city = this.weatherLocation.getCity();
            SharedPreferences.Editor editor = GBApplication.getPrefs().getPreferences().edit();
            editor.putString("weather_city", city).apply();
            editor.putString("weather_cityid", cityId).apply();
            enablePeriodicAlarm(true);
            requestWeather();
            return;
        }
        enablePeriodicAlarm(false);
    }
}
