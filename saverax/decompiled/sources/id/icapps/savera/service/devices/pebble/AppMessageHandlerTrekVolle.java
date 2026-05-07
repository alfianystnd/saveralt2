package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerTrekVolle extends AppMessageHandler {
    private Integer MESSAGE_KEY_WEATHER_CONDITIONS;
    private Integer MESSAGE_KEY_WEATHER_ICON;
    private Integer MESSAGE_KEY_WEATHER_LOCATION;
    private Integer MESSAGE_KEY_WEATHER_TEMPERATURE;
    private Integer MESSAGE_KEY_WEATHER_TEMPERATURE_MAX;
    private Integer MESSAGE_KEY_WEATHER_TEMPERATURE_MIN;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerTrekVolle(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        try {
            JSONObject appKeys = getAppKeys();
            this.MESSAGE_KEY_WEATHER_TEMPERATURE = Integer.valueOf(appKeys.getInt("WEATHER_TEMPERATURE"));
            this.MESSAGE_KEY_WEATHER_CONDITIONS = Integer.valueOf(appKeys.getInt("WEATHER_CONDITIONS"));
            this.MESSAGE_KEY_WEATHER_ICON = Integer.valueOf(appKeys.getInt("WEATHER_ICON"));
            this.MESSAGE_KEY_WEATHER_TEMPERATURE_MIN = Integer.valueOf(appKeys.getInt("WEATHER_TEMPERATURE_MIN"));
            this.MESSAGE_KEY_WEATHER_TEMPERATURE_MAX = Integer.valueOf(appKeys.getInt("WEATHER_TEMPERATURE_MAX"));
            this.MESSAGE_KEY_WEATHER_LOCATION = Integer.valueOf(appKeys.getInt("WEATHER_LOCATION"));
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the TrekVolle watchface configuration.", 1, 3);
        }
    }

    private int getIconForConditionCode(int conditionCode, boolean isNight) {
        return 2;
    }

    private byte[] encodeTrekVolleWeather(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>();
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_TEMPERATURE, Integer.valueOf(weatherSpec.currentTemp - 273)));
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_CONDITIONS, weatherSpec.currentCondition));
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_ICON, Integer.valueOf(getIconForConditionCode(weatherSpec.currentConditionCode, false))));
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_TEMPERATURE_MAX, Integer.valueOf(weatherSpec.todayMaxTemp - 273)));
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_TEMPERATURE_MIN, Integer.valueOf(weatherSpec.todayMinTemp - 273)));
        pairs.add(new Pair<>(this.MESSAGE_KEY_WEATHER_LOCATION, weatherSpec.location));
        return this.mPebbleProtocol.encodeApplicationMessagePush((short) 48, this.mUUID, pairs, null);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] onAppStart() {
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            return new GBDeviceEvent[]{null};
        }
        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
        sendBytes.encodedBytes = encodeTrekVolleWeather(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeTrekVolleWeather(weatherSpec);
    }
}
