package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import java.util.ArrayList;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.gelin.android.weather.notification.ParcelableWeather2;

/* loaded from: classes14.dex */
public class WeatherNotificationReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WeatherNotificationReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null || !intent.getAction().contains("WEATHER_UPDATE_2")) {
            LOG.info("Wrong action");
            return;
        }
        ParcelableWeather2 parcelableWeather2 = null;
        try {
            parcelableWeather2 = (ParcelableWeather2) intent.getParcelableExtra("ru.gelin.android.weather.notification.EXTRA_WEATHER");
        } catch (RuntimeException e) {
            LOG.error("cannot get ParcelableWeather2", (Throwable) e);
        }
        if (parcelableWeather2 != null) {
            Weather weather = Weather.getInstance();
            weather.setReconstructedOWMForecast(parcelableWeather2.reconstructedOWMForecast);
            WeatherSpec weatherSpec = parcelableWeather2.weatherSpec;
            LOG.info("weather in " + weatherSpec.location + " is " + weatherSpec.currentCondition + " (" + (weatherSpec.currentTemp - 273) + "°C)");
            ArrayList<WeatherSpec> weatherSpecs = new ArrayList<>(Collections.singletonList(weatherSpec));
            Weather.getInstance().setWeatherSpec(weatherSpecs);
            GBApplication.deviceService().onSendWeather(weatherSpecs);
        }
    }
}
