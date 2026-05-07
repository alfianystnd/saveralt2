package id.icapps.savera.util;

import android.graphics.Color;
import android.util.SparseArray;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class PebbleUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleUtils.class);

    public static String getPlatformName(String hwRev) {
        if (hwRev == null || hwRev.isEmpty()) {
            return "aplite";
        }
        if (hwRev.startsWith("snowy")) {
            return "basalt";
        }
        if (hwRev.startsWith("spalding")) {
            return "chalk";
        }
        if (hwRev.startsWith("silk")) {
            return "diorite";
        }
        if (!hwRev.startsWith("robert")) {
            return "aplite";
        }
        return "emery";
    }

    public static String getModel(String hwRev) {
        if (hwRev == null || hwRev.isEmpty()) {
            return "pebble_black";
        }
        if (hwRev.startsWith("snowy")) {
            return "pebble_time_black";
        }
        if (hwRev.startsWith("spalding")) {
            return "pebble_time_round_black_20mm";
        }
        if (hwRev.startsWith("silk")) {
            return "pebble2_black";
        }
        if (!hwRev.startsWith("robert")) {
            return "pebble_black";
        }
        return "pebble_time2_black";
    }

    public static int getFwMajor(String fwString) {
        return fwString.charAt(1) - '0';
    }

    public static boolean hasHRM(String hwRev) {
        String platformName = getPlatformName(hwRev);
        return "diorite".equals(platformName) || "emery".equals(platformName);
    }

    public static boolean hasHealth(String hwRev) {
        String platformName = getPlatformName(hwRev);
        return !"aplite".equals(platformName);
    }

    public static byte getPebbleColor(int color) {
        int colorRed = ((color >> 16) & 255) / 85;
        int colorGreen = ((color >> 8) & 255) / 85;
        int colorBlue = (color & 255) / 85;
        return (byte) (((colorRed & 3) << 4) | 192 | ((colorGreen & 3) << 2) | (colorBlue & 3));
    }

    public static byte getPebbleColor(String colorHex) {
        return getPebbleColor(Color.parseColor(colorHex));
    }

    public static File getPbwCacheDir() throws IOException {
        return new File(FileUtils.getExternalFilesDir(), "pbw-cache");
    }

    public static JSONObject getAppConfigurationKeys(UUID uuid) {
        try {
            File destDir = getPbwCacheDir();
            File configurationFile = new File(destDir, uuid.toString() + ".json");
            if (configurationFile.exists()) {
                String jsonString = FileUtils.getStringFromFile(configurationFile);
                JSONObject json = new JSONObject(jsonString);
                return json.getJSONObject("appKeys");
            }
            return null;
        } catch (IOException | JSONException e) {
            LOG.warn("Unable to parse configuration JSON file", (Throwable) e);
            return null;
        }
    }

    public static String parseIncomingAppMessage(String msg, UUID uuid, int transactionId) {
        char c;
        JSONObject jsAppMessage = new JSONObject();
        JSONObject knownKeys = getAppConfigurationKeys(uuid);
        SparseArray<String> appKeysMap = new SparseArray<>();
        if (knownKeys == null || msg == null) {
            msg = "[]";
        } else {
            Iterator<String> key = knownKeys.keys();
            while (key.hasNext()) {
                String inKey = key.next();
                appKeysMap.put(knownKeys.optInt(inKey), inKey);
            }
        }
        try {
            JSONArray incoming = new JSONArray(msg);
            JSONObject outgoing = new JSONObject();
            for (int i = 0; i < incoming.length(); i++) {
                JSONObject in = incoming.getJSONObject(i);
                String outKey = null;
                Object outValue = null;
                Iterator<String> key2 = in.keys();
                while (key2.hasNext()) {
                    String inKey2 = key2.next();
                    switch (inKey2.hashCode()) {
                        case 106079:
                            if (inKey2.equals("key")) {
                                c = 0;
                                break;
                            }
                            break;
                        case 111972721:
                            if (inKey2.equals("value")) {
                                c = 1;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            outKey = appKeysMap.get(in.optInt(inKey2));
                            break;
                        case 1:
                            outValue = in.get(inKey2);
                            break;
                    }
                }
                if (outKey != null && outValue != null) {
                    outgoing.put(outKey, outValue);
                }
            }
            jsAppMessage.put("payload", outgoing);
            JSONObject data = new JSONObject();
            data.put("transactionId", transactionId);
            jsAppMessage.put("data", data);
        } catch (Exception e) {
            LOG.warn("Unable to parse incoming app message", (Throwable) e);
        }
        return jsAppMessage.toString();
    }
}
