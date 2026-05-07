package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.PebbleUtils;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandler {
    protected final DevicePrefs devicePrefs;
    final PebbleProtocol mPebbleProtocol;
    final UUID mUUID;
    Map<String, Integer> messageKeys;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandler(UUID uuid, PebbleProtocol pebbleProtocol) {
        this.mUUID = uuid;
        this.mPebbleProtocol = pebbleProtocol;
        this.devicePrefs = GBApplication.getDevicePrefs(pebbleProtocol.getDevice());
    }

    public boolean isEnabled() {
        return true;
    }

    public UUID getUUID() {
        return this.mUUID;
    }

    public GBDeviceEvent[] handleMessage(ArrayList<Pair<Integer, Object>> pairs) {
        GBDeviceEventSendBytes sendBytesAck = new GBDeviceEventSendBytes();
        sendBytesAck.encodedBytes = this.mPebbleProtocol.encodeApplicationMessageAck(this.mUUID, this.mPebbleProtocol.last_id);
        return new GBDeviceEvent[]{sendBytesAck};
    }

    public GBDeviceEvent[] onAppStart() {
        return null;
    }

    public byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GBDevice getDevice() {
        return this.mPebbleProtocol.getDevice();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public JSONObject getAppKeys() throws IOException, JSONException {
        File destDir = PebbleUtils.getPbwCacheDir();
        File configurationFile = new File(destDir, this.mUUID.toString() + ".json");
        if (configurationFile.exists()) {
            String jsonstring = FileUtils.getStringFromFile(configurationFile);
            JSONObject json = new JSONObject(jsonstring);
            return json.getJSONObject("appKeys");
        }
        throw new IOException();
    }
}
