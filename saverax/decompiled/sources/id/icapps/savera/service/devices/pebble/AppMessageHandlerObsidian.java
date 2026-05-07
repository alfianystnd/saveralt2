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
public class AppMessageHandlerObsidian extends AppMessageHandler {
    private static final String ICON_01d = "a";
    private static final String ICON_02d = "b";
    private static final String ICON_03d = "c";
    private static final String ICON_04d = "d";
    private static final String ICON_09d = "e";
    private static final String ICON_10d = "f";
    private static final String ICON_11d = "g";
    private static final String ICON_13d = "h";
    private static final String ICON_50d = "i";

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerObsidian(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        char c;
        this.messageKeys = new HashMap();
        try {
            JSONObject appKeys = getAppKeys();
            Iterator<String> appKeysIterator = appKeys.keys();
            while (appKeysIterator.hasNext()) {
                String current = appKeysIterator.next();
                switch (current.hashCode()) {
                    case -1697720030:
                        if (current.equals("MSG_KEY_WEATHER_ICON")) {
                            c = 3;
                            break;
                        }
                        break;
                    case -1697390467:
                        if (current.equals("MSG_KEY_WEATHER_TEMP")) {
                            c = 2;
                            break;
                        }
                        break;
                    case -1479458248:
                        if (current.equals("CONFIG_WEATHER_UNIT_LOCAL")) {
                            c = 1;
                            break;
                        }
                        break;
                    case -1209041325:
                        if (current.equals("CONFIG_WEATHER_REFRESH")) {
                            c = 0;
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
                        this.messageKeys.put(current, Integer.valueOf(appKeys.getInt(current)));
                        break;
                }
            }
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the timestyle watchface configuration.", 1, 3);
        }
    }

    private String getIconForConditionCode(int conditionCode, boolean isNight) {
        String iconToLoad;
        int generalCondition = conditionCode / 100;
        switch (generalCondition) {
            case 2:
                iconToLoad = ICON_11d;
                break;
            case 3:
                iconToLoad = ICON_09d;
                break;
            case 4:
            default:
                iconToLoad = ICON_02d;
                break;
            case 5:
                if (conditionCode == 500) {
                    iconToLoad = ICON_09d;
                    break;
                } else if (conditionCode < 505) {
                    iconToLoad = ICON_10d;
                    break;
                } else if (conditionCode == 511) {
                    iconToLoad = ICON_10d;
                    break;
                } else {
                    iconToLoad = ICON_09d;
                    break;
                }
            case 6:
                if (conditionCode == 600 || conditionCode == 620) {
                    iconToLoad = ICON_13d;
                    break;
                } else if (conditionCode > 610 && conditionCode < 620) {
                    iconToLoad = ICON_13d;
                    break;
                } else {
                    iconToLoad = ICON_13d;
                    break;
                }
                break;
            case 7:
                iconToLoad = ICON_03d;
                break;
            case 8:
                if (conditionCode == 800) {
                    iconToLoad = ICON_01d;
                    break;
                } else if (conditionCode < 803) {
                    iconToLoad = ICON_02d;
                    break;
                } else {
                    iconToLoad = "d";
                    break;
                }
        }
        return !isNight ? iconToLoad : iconToLoad.toUpperCase();
    }

    private byte[] encodeObsidianWeather(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>();
        pairs.add(new Pair<>(this.messageKeys.get("CONFIG_WEATHER_REFRESH"), 60));
        pairs.add(new Pair<>(this.messageKeys.get("CONFIG_WEATHER_UNIT_LOCAL"), 1));
        pairs.add(new Pair<>(this.messageKeys.get("MSG_KEY_WEATHER_ICON"), getIconForConditionCode(weatherSpec.currentConditionCode, false)));
        pairs.add(new Pair<>(this.messageKeys.get("MSG_KEY_WEATHER_TEMP"), Integer.valueOf(weatherSpec.currentTemp - 273)));
        return this.mPebbleProtocol.encodeApplicationMessagePush((short) 48, this.mUUID, pairs, null);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] onAppStart() {
        WeatherSpec weatherSpec = Weather.getInstance().getWeatherSpec();
        if (weatherSpec == null) {
            return new GBDeviceEvent[]{null};
        }
        GBDeviceEventSendBytes sendBytes = new GBDeviceEventSendBytes();
        sendBytes.encodedBytes = encodeObsidianWeather(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeObsidianWeather(weatherSpec);
    }
}
