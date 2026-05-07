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

/* loaded from: classes8.dex */
class AppMessageHandlerYWeather extends AppMessageHandler {
    private Integer KEY_LOCATION_NAME;
    private Integer KEY_WEATHER_D1_ICON;
    private Integer KEY_WEATHER_D1_MAXTEMP;
    private Integer KEY_WEATHER_D1_MINTEMP;
    private Integer KEY_WEATHER_D2_ICON;
    private Integer KEY_WEATHER_D2_MAXTEMP;
    private Integer KEY_WEATHER_D2_MINTEMP;
    private Integer KEY_WEATHER_D3_ICON;
    private Integer KEY_WEATHER_D3_MAXTEMP;
    private Integer KEY_WEATHER_D3_MINTEMP;
    private Integer KEY_WEATHER_ICON;
    private Integer KEY_WEATHER_TEMP;
    private Integer KEY_WEATHER_TODAY_MAXTEMP;
    private Integer KEY_WEATHER_TODAY_MINTEMP;
    private Integer KEY_WEATHER_WIND_DIRECTION;
    private Integer KEY_WEATHER_WIND_SPEED;
    private static int CLEAR_DAY = 0;
    private static int CLEAR_NIGHT = 1;
    private static int WINDY = 2;
    private static int COLD = 3;
    private static int HOT = 4;
    private static int PARTLY_CLOUDY_DAY = 5;
    private static int PARTLY_CLOUDY_NIGHT = 6;
    private static int FOG = 7;
    private static int RAIN = 8;
    private static int SNOW = 9;
    private static int SLEET = 10;
    private static int SNOW_SLEET = 11;
    private static int RAIN_SLEET = 12;
    private static int RAIN_SNOW = 13;
    private static int CLOUDY = 14;
    private static int STORM = 15;

    /* renamed from: NA */
    private static int f691NA = 16;
    private static int DRIZZLE = 17;

    AppMessageHandlerYWeather(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        try {
            JSONObject appKeys = getAppKeys();
            this.KEY_LOCATION_NAME = Integer.valueOf(appKeys.getInt("city"));
            this.KEY_WEATHER_TEMP = Integer.valueOf(appKeys.getInt("temperature"));
            this.KEY_WEATHER_ICON = Integer.valueOf(appKeys.getInt("icon"));
            this.KEY_WEATHER_WIND_SPEED = Integer.valueOf(appKeys.getInt("wind"));
            this.KEY_WEATHER_WIND_DIRECTION = Integer.valueOf(appKeys.getInt("wdirection"));
            this.KEY_WEATHER_TODAY_MINTEMP = Integer.valueOf(appKeys.getInt("low"));
            this.KEY_WEATHER_TODAY_MAXTEMP = Integer.valueOf(appKeys.getInt("high"));
            this.KEY_WEATHER_D1_ICON = Integer.valueOf(appKeys.getInt("code1"));
            this.KEY_WEATHER_D1_MINTEMP = Integer.valueOf(appKeys.getInt("low1"));
            this.KEY_WEATHER_D1_MAXTEMP = Integer.valueOf(appKeys.getInt("high1"));
            this.KEY_WEATHER_D2_ICON = Integer.valueOf(appKeys.getInt("code2"));
            this.KEY_WEATHER_D2_MINTEMP = Integer.valueOf(appKeys.getInt("low2"));
            this.KEY_WEATHER_D2_MAXTEMP = Integer.valueOf(appKeys.getInt("high2"));
            this.KEY_WEATHER_D3_ICON = Integer.valueOf(appKeys.getInt("code3"));
            this.KEY_WEATHER_D3_MINTEMP = Integer.valueOf(appKeys.getInt("low3"));
            this.KEY_WEATHER_D3_MAXTEMP = Integer.valueOf(appKeys.getInt("high3"));
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the YWeather watchface configuration.", 1, 3);
        }
    }

    private int getIconForConditionCode(int conditionCode, boolean isNight) {
        if (conditionCode == 800 || conditionCode == 951) {
            return isNight ? CLEAR_NIGHT : CLEAR_DAY;
        }
        if (conditionCode > 800 && conditionCode < 900) {
            return isNight ? PARTLY_CLOUDY_NIGHT : PARTLY_CLOUDY_DAY;
        }
        if (conditionCode >= 300 && conditionCode < 313) {
            return DRIZZLE;
        }
        if (conditionCode >= 313 && conditionCode < 400) {
            return DRIZZLE;
        }
        if (conditionCode >= 500 && conditionCode < 600) {
            return RAIN;
        }
        if (conditionCode >= 700 && conditionCode < 732) {
            return CLOUDY;
        }
        if (conditionCode == 741 || conditionCode == 751 || conditionCode == 761 || conditionCode == 762) {
            return FOG;
        }
        if (conditionCode == 771) {
            return WINDY;
        }
        if (conditionCode == 781) {
            return STORM;
        }
        if (conditionCode >= 200 && conditionCode < 300) {
            return STORM;
        }
        if (conditionCode == 600 || conditionCode == 601 || conditionCode == 602) {
            return SNOW;
        }
        if (conditionCode == 611 || conditionCode == 612) {
            return SLEET;
        }
        if (conditionCode == 615 || conditionCode == 616 || conditionCode == 620 || conditionCode == 621 || conditionCode == 622) {
            return RAIN_SNOW;
        }
        if (conditionCode == 906) {
            return SLEET;
        }
        if (conditionCode >= 907 && conditionCode < 957) {
            return STORM;
        }
        if (conditionCode == 905) {
            return STORM;
        }
        if (conditionCode == 900) {
            return STORM;
        }
        if (conditionCode == 901 || conditionCode == 902 || conditionCode == 962) {
            return STORM;
        }
        if (conditionCode == 903) {
            return COLD;
        }
        if (conditionCode == 904) {
            return HOT;
        }
        return 0;
    }

    private String formatWindDirection(float wdirection) {
        if (Float.isNaN(wdirection)) {
            return "n/a";
        }
        if (wdirection >= 348.75d || wdirection <= 11.25d) {
            return "N";
        }
        if (wdirection > 11.25d && wdirection <= 33.75d) {
            return "NNE";
        }
        if (wdirection > 33.75d && wdirection <= 56.25d) {
            return "NE";
        }
        if (wdirection > 56.25d && wdirection <= 78.75d) {
            return "ENE";
        }
        if (wdirection > 78.75d && wdirection <= 101.25d) {
            return "E";
        }
        if (wdirection > 101.25d && wdirection <= 123.75d) {
            return "ESE";
        }
        if (wdirection > 123.75d && wdirection <= 146.25d) {
            return "SE";
        }
        if (wdirection > 146.25d && wdirection <= 168.75d) {
            return "SSE";
        }
        if (wdirection > 168.75d && wdirection <= 191.25d) {
            return "S";
        }
        if (wdirection > 191.25d && wdirection <= 213.75d) {
            return "SSW";
        }
        if (wdirection > 213.75d && wdirection <= 236.25d) {
            return "SW";
        }
        if (wdirection > 236.25d && wdirection <= 258.75d) {
            return "WSW";
        }
        if (wdirection > 258.75d && wdirection <= 281.25d) {
            return "W";
        }
        if (wdirection > 281.25d && wdirection <= 303.75d) {
            return "WNW";
        }
        if (wdirection <= 303.75d || wdirection > 326.25d) {
            return (((double) wdirection) <= 326.25d || ((double) wdirection) > 348.75d) ? "n/a" : "NNW";
        }
        return "NW";
    }

    private byte[] encodeYWeatherMessage(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>(2);
        pairs.add(new Pair<>(this.KEY_LOCATION_NAME, weatherSpec.location));
        pairs.add(new Pair<>(this.KEY_WEATHER_TEMP, String.format(Locale.ENGLISH, "%.0f°", Double.valueOf(weatherSpec.currentTemp - 273.15d))));
        pairs.add(new Pair<>(this.KEY_WEATHER_TODAY_MINTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(weatherSpec.todayMinTemp - 273.15d))));
        pairs.add(new Pair<>(this.KEY_WEATHER_TODAY_MAXTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(weatherSpec.todayMaxTemp - 273.15d))));
        pairs.add(new Pair<>(this.KEY_WEATHER_ICON, Integer.valueOf(getIconForConditionCode(weatherSpec.currentConditionCode, false))));
        pairs.add(new Pair<>(this.KEY_WEATHER_WIND_SPEED, String.format(Locale.ENGLISH, "%.0f", Float.valueOf(weatherSpec.windSpeed))));
        pairs.add(new Pair<>(this.KEY_WEATHER_WIND_DIRECTION, formatWindDirection(weatherSpec.windDirection)));
        if (weatherSpec.forecasts.size() > 0) {
            WeatherSpec.Daily day1 = weatherSpec.forecasts.get(0);
            pairs.add(new Pair<>(this.KEY_WEATHER_D1_ICON, Integer.valueOf(getIconForConditionCode(day1.conditionCode, false))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D1_MINTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day1.minTemp - 273.15d))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D1_MAXTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day1.maxTemp - 273.15d))));
        }
        if (weatherSpec.forecasts.size() > 1) {
            WeatherSpec.Daily day2 = weatherSpec.forecasts.get(1);
            pairs.add(new Pair<>(this.KEY_WEATHER_D2_ICON, Integer.valueOf(getIconForConditionCode(day2.conditionCode, false))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D2_MINTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day2.minTemp - 273.15d))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D2_MAXTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day2.maxTemp - 273.15d))));
        }
        if (weatherSpec.forecasts.size() > 2) {
            WeatherSpec.Daily day3 = weatherSpec.forecasts.get(2);
            pairs.add(new Pair<>(this.KEY_WEATHER_D3_ICON, Integer.valueOf(getIconForConditionCode(day3.conditionCode, false))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D3_MINTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day3.minTemp - 273.15d))));
            pairs.add(new Pair<>(this.KEY_WEATHER_D3_MAXTEMP, String.format(Locale.ENGLISH, "%.0f°C", Double.valueOf(day3.maxTemp - 273.15d))));
        }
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
        sendBytes.encodedBytes = encodeYWeatherMessage(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeYWeatherMessage(weatherSpec);
    }
}
