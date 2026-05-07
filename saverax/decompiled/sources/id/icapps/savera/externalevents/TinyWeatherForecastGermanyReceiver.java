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
import java.util.Collections;

/* loaded from: classes14.dex */
public class TinyWeatherForecastGermanyReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Bundle bundle;
        if (intent != null && (bundle = intent.getExtras()) != null) {
            try {
                WeatherSpec weatherSpec = (WeatherSpec) bundle.getParcelable("WeatherSpec");
                if (weatherSpec != null) {
                    ArrayList<WeatherSpec> weatherSpecs = new ArrayList<>(Collections.singletonList(weatherSpec));
                    weatherSpec.timestamp = (int) (System.currentTimeMillis() / 1000);
                    Weather.getInstance().setWeatherSpec(weatherSpecs);
                    GBApplication.deviceService().onSendWeather(weatherSpecs);
                }
            } catch (Exception e) {
                C2505GB.toast("Gadgetbridge received broken or incompatible weather data", 0, 3, e);
            }
        }
    }
}
