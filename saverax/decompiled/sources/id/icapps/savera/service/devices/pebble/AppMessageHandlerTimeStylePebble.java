package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerTimeStylePebble extends AppMessageHandler {
    private static final int ICON_CLEAR_DAY = 0;
    private static final int ICON_CLEAR_NIGHT = 1;
    private static final int ICON_CLOUDY_DAY = 2;
    private static final int ICON_HEAVY_RAIN = 3;
    private static final int ICON_HEAVY_SNOW = 4;
    private static final int ICON_LIGHT_RAIN = 5;
    private static final int ICON_LIGHT_SNOW = 6;
    private static final int ICON_PARTLY_CLOUDY = 8;
    private static final int ICON_PARTLY_CLOUDY_NIGHT = 7;
    private static final int ICON_RAINING_AND_SNOWING = 9;
    private static final int ICON_THUNDERSTORM = 10;
    private static final int ICON_WEATHER_GENERIC = 11;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerTimeStylePebble(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        char c;
        this.messageKeys = new HashMap();
        try {
            JSONObject appKeys = getAppKeys();
            Iterator<String> appKeysIterator = appKeys.keys();
            while (appKeysIterator.hasNext()) {
                String current = appKeysIterator.next();
                switch (current.hashCode()) {
                    case -1882771200:
                        if (current.equals("WeatherTemperature")) {
                            c = 4;
                            break;
                        }
                        break;
                    case -1485967138:
                        if (current.equals("WeatherUseNightIcon")) {
                            c = 6;
                            break;
                        }
                        break;
                    case -1346286681:
                        if (current.equals("WeatherCondition")) {
                            c = 0;
                            break;
                        }
                        break;
                    case -1169648185:
                        if (current.equals("SettingUseMetric")) {
                            c = 5;
                            break;
                        }
                        break;
                    case -794098599:
                        if (current.equals("WeatherForecastLowTemp")) {
                            c = 3;
                            break;
                        }
                        break;
                    case 1301275557:
                        if (current.equals("WeatherForecastHighTemp")) {
                            c = 2;
                            break;
                        }
                        break;
                    case 1527013356:
                        if (current.equals("WeatherForecastCondition")) {
                            c = 1;
                            break;
                        }
                        break;
                }
                c = 65535;
                switch (c) {
                    case 0:
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                        this.messageKeys.put(current, Integer.valueOf(appKeys.getInt(current)));
                        break;
                }
            }
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the timestyle watchface configuration.", 1, 3);
        }
    }

    private int getIconForConditionCode(int i, boolean z) {
        switch (i / 100) {
            case 2:
                return 10;
            case 3:
                return 5;
            case 4:
            default:
                return 11;
            case 5:
                if (i == 500) {
                    return 5;
                }
                if (i < 505) {
                    return 3;
                }
                if (i == 511) {
                    return 9;
                }
                return 5;
            case 6:
                if (i == 600 || i == 620) {
                    return 6;
                }
                if (i > 610 && i < 620) {
                    return 9;
                }
                return 4;
            case 7:
                return 2;
            case 8:
                if (i == 800) {
                    return z ? 1 : 0;
                }
                if (i < 803) {
                    return !z ? 8 : 7;
                }
                return 2;
        }
    }

    private byte[] encodeTimeStylePebbleWeather(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>();
        pairs.add(new Pair<>(this.messageKeys.get("SettingUseMetric"), 1));
        pairs.add(new Pair<>(this.messageKeys.get("WeatherUseNightIcon"), 0));
        pairs.add(new Pair<>(this.messageKeys.get("WeatherTemperature"), Integer.valueOf(weatherSpec.currentTemp - 273)));
        pairs.add(new Pair<>(this.messageKeys.get("WeatherCondition"), Integer.valueOf(getIconForConditionCode(weatherSpec.currentConditionCode, false))));
        if (weatherSpec.forecasts.size() > 0) {
            WeatherSpec.Daily tomorrow = weatherSpec.forecasts.get(0);
            pairs.add(new Pair<>(this.messageKeys.get("WeatherForecastCondition"), Integer.valueOf(getIconForConditionCode(tomorrow.conditionCode, false))));
        }
        pairs.add(new Pair<>(this.messageKeys.get("WeatherForecastHighTemp"), Integer.valueOf(weatherSpec.todayMaxTemp - 273)));
        pairs.add(new Pair<>(this.messageKeys.get("WeatherForecastLowTemp"), Integer.valueOf(weatherSpec.todayMinTemp - 273)));
        return this.mPebbleProtocol.encodeApplicationMessagePush((short) 48, this.mUUID, pairs, null);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] onAppStart() {
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            return new GBDeviceEvent[]{null};
        }
        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
        sendBytes.encodedBytes = encodeTimeStylePebbleWeather(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeTimeStylePebbleWeather(weatherSpec);
    }
}
