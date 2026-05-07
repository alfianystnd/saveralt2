package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerM7S extends AppMessageHandler {
    private static final int CLEAR = 73;
    private static final int CLOUDY = 34;
    private static final int DRIZZLE = 45;
    private static final int EXTREME_COLD = 90;
    private static final int EXTREME_HEAT = 93;
    private static final int EXTREME_WIND = 66;
    private static final int FOG = 60;
    private static final int HAIL = 51;
    private static final int HAZE = 63;
    private static final int HURRICANE = 88;
    private static final int LIGHT_RAIN = 36;
    private static final int RAIN = 36;
    private static final int SNOW = 57;
    private static final int THUNDERSTORM = 70;
    private static final int TORNADO = 88;
    private static final int WIND = 66;
    private Integer KEY_LOCATION_NAME;
    private Integer KEY_WEATHER_DATA_TIME;
    private Integer KEY_WEATHER_ICON;
    private Integer KEY_WEATHER_STRING_1;
    private Integer KEY_WEATHER_STRING_2;
    private Integer KEY_WEATHER_TEMP;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerM7S(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        try {
            JSONObject appKeys = getAppKeys();
            this.KEY_LOCATION_NAME = Integer.valueOf(appKeys.getInt("KEY_LOCATION_NAME"));
            this.KEY_WEATHER_TEMP = Integer.valueOf(appKeys.getInt("KEY_WEATHER_TEMP"));
            this.KEY_WEATHER_STRING_1 = Integer.valueOf(appKeys.getInt("KEY_WEATHER_STRING_1"));
            this.KEY_WEATHER_STRING_2 = Integer.valueOf(appKeys.getInt("KEY_WEATHER_STRING_2"));
            this.KEY_WEATHER_ICON = Integer.valueOf(appKeys.getInt("KEY_WEATHER_ICON"));
            this.KEY_WEATHER_DATA_TIME = Integer.valueOf(appKeys.getInt("KEY_WEATHER_DATA_TIME"));
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the M7S watchface configuration.", 1, 3);
        }
    }

    private int getIconForConditionCode(int conditionCode) {
        if (conditionCode != 800 && conditionCode != 951) {
            if (conditionCode > 800 && conditionCode < 900) {
                return 34;
            }
            if (conditionCode < 300 || conditionCode >= 313) {
                if (conditionCode >= 313 && conditionCode < 400) {
                    return 36;
                }
                if (conditionCode >= 500 && conditionCode < 600) {
                    return 36;
                }
                if (conditionCode >= 700 && conditionCode < 732) {
                    return 63;
                }
                if (conditionCode == 741) {
                    return 60;
                }
                if (conditionCode == 751 || conditionCode == 761 || conditionCode == 762) {
                    return 63;
                }
                if (conditionCode == 771) {
                    return 66;
                }
                if (conditionCode == 781) {
                    return 88;
                }
                if (conditionCode >= 200 && conditionCode < 300) {
                    return 70;
                }
                if (conditionCode >= 600 && conditionCode < 700) {
                    return 57;
                }
                if (conditionCode == 906) {
                    return 51;
                }
                if ((conditionCode >= 907 && conditionCode < 957) || conditionCode == 905) {
                    return 66;
                }
                if (conditionCode == 900 || conditionCode == 901 || conditionCode == 902 || conditionCode == 962) {
                    return 88;
                }
                if (conditionCode == 903) {
                    return EXTREME_COLD;
                }
                if (conditionCode == 904) {
                    return EXTREME_HEAT;
                }
                return 0;
            }
            return 45;
        }
        return 73;
    }

    private byte[] encodeM7SWeatherMessage(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        String wString1 = String.format(Locale.ENGLISH, "%.0f / %.0f__C \n%.0f %s", Double.valueOf(weatherSpec.todayMaxTemp - 273.15d), Double.valueOf(weatherSpec.todayMinTemp - 273.15d), Float.valueOf(weatherSpec.windSpeed), "km/h");
        String wString2 = String.format(Locale.ENGLISH, "%d %%", Integer.valueOf(weatherSpec.currentHumidity));
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>(2);
        pairs.add(new Pair<>(this.KEY_LOCATION_NAME, weatherSpec.location));
        pairs.add(new Pair<>(this.KEY_WEATHER_TEMP, Integer.valueOf((int) Math.round(weatherSpec.currentTemp - 273.15d))));
        pairs.add(new Pair<>(this.KEY_WEATHER_DATA_TIME, Integer.valueOf(weatherSpec.timestamp)));
        pairs.add(new Pair<>(this.KEY_WEATHER_STRING_1, wString1));
        pairs.add(new Pair<>(this.KEY_WEATHER_STRING_2, wString2));
        pairs.add(new Pair<>(this.KEY_WEATHER_ICON, Integer.valueOf(getIconForConditionCode(weatherSpec.currentConditionCode))));
        byte[] weatherMessage = this.mPebbleProtocol.encodeApplicationMessagePush((short) 48, this.mUUID, pairs, null);
        ByteBuffer buf = ByteBuffer.allocate(weatherMessage.length);
        buf.put(weatherMessage);
        return buf.array();
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] onAppStart() {
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            return new GBDeviceEvent[]{null};
        }
        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
        sendBytes.encodedBytes = encodeM7SWeatherMessage(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeM7SWeatherMessage(weatherSpec);
    }
}
