package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerZalewszczak extends AppMessageHandler {
    private static final int KEY_ICON = 0;
    private static final int KEY_TEMP = 1;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerZalewszczak(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
    }

    private int getIconForConditionCode(int conditionCode) {
        if (conditionCode < 300) {
            return 7;
        }
        if (conditionCode < 400) {
            return 6;
        }
        if (conditionCode == 511) {
            return 8;
        }
        if (conditionCode < 600) {
            return 6;
        }
        if (conditionCode < 700) {
            return 8;
        }
        if (conditionCode < 800) {
            return 10;
        }
        if (conditionCode == 800) {
            return 1;
        }
        if (conditionCode == 801) {
            return 2;
        }
        if (conditionCode < 900) {
            return 5;
        }
        return 0;
    }

    private byte[] encodeWeatherMessage(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>(2);
        pairs.add(new Pair<>(1, (weatherSpec.currentTemp - 273) + "C"));
        pairs.add(new Pair<>(0, Integer.valueOf(getIconForConditionCode(weatherSpec.currentConditionCode))));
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
        sendBytes.encodedBytes = encodeWeatherMessage(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeWeatherMessage(weatherSpec);
    }
}
