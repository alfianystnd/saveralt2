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
public class AppMessageHandlerSquare extends AppMessageHandler {
    private int CfgKeyCelsiusTemperature;
    private int CfgKeyConditions;
    private int CfgKeyUseCelsius;
    private int CfgKeyWeatherLocation;
    private int CfgKeyWeatherMode;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerSquare(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
        try {
            JSONObject appKeys = getAppKeys();
            this.CfgKeyCelsiusTemperature = appKeys.getInt("CfgKeyCelsiusTemperature");
            this.CfgKeyConditions = appKeys.getInt("CfgKeyConditions");
            this.CfgKeyWeatherMode = appKeys.getInt("CfgKeyWeatherMode");
            this.CfgKeyUseCelsius = appKeys.getInt("CfgKeyUseCelsius");
            this.CfgKeyWeatherLocation = appKeys.getInt("CfgKeyWeatherLocation");
        } catch (IOException e) {
        } catch (JSONException e2) {
            C2505GB.toast("There was an error accessing the Square watchface configuration.", 1, 3);
        }
    }

    private byte[] encodeSquareWeatherMessage(WeatherSpec weatherSpec) {
        if (weatherSpec == null) {
            return null;
        }
        ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>(2);
        pairs.add(new Pair<>(Integer.valueOf(this.CfgKeyWeatherMode), 1));
        pairs.add(new Pair<>(Integer.valueOf(this.CfgKeyConditions), weatherSpec.currentCondition));
        pairs.add(new Pair<>(Integer.valueOf(this.CfgKeyUseCelsius), 1));
        pairs.add(new Pair<>(Integer.valueOf(this.CfgKeyCelsiusTemperature), Integer.valueOf(weatherSpec.currentTemp - 273)));
        pairs.add(new Pair<>(Integer.valueOf(this.CfgKeyWeatherLocation), weatherSpec.location));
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
        sendBytes.encodedBytes = encodeSquareWeatherMessage(weatherSpec);
        return new GBDeviceEvent[]{sendBytes};
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return encodeSquareWeatherMessage(weatherSpec);
    }
}
