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
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerHealthify extends AppMessageHandler {
    private Integer KEY_CONDITIONS;
    private Integer KEY_TEMPERATURE;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerHealthify(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        try {
            JSONObject appKeys = getAppKeys();
            this.KEY_TEMPERATURE = Integer.valueOf(appKeys.getInt("TEMPERATURE"));
            this.KEY_CONDITIONS = Integer.valueOf(appKeys.getInt("CONDITIONS"));
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the Helthify watchface configuration.", 1, 3);
        }
    }

    private byte[] encodeHelthifyWeatherMessage(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>(2);
        pairs.add(new Pair<>(this.KEY_CONDITIONS, weatherSpec.currentCondition));
        pairs.add(new Pair<>(this.KEY_TEMPERATURE, Integer.valueOf(weatherSpec.currentTemp - 273)));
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
        sendBytes.encodedBytes = encodeHelthifyWeatherMessage(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeHelthifyWeatherMessage(weatherSpec);
    }
}
