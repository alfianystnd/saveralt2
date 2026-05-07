package id.icapps.savera.service.devices.pebble.webview;

import android.webkit.JavascriptInterface;
import com.bumptech.glide.load.Key;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.PebbleUtils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Iterator;
import java.util.Scanner;
import java.util.UUID;
import org.apache.commons.lang3.BooleanUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class JSInterface {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) JSInterface.class);
    private GBDevice device;
    private Integer lastTransaction;
    private UUID mUuid;

    public JSInterface(GBDevice device, UUID mUuid) {
        LOG.debug("Creating JS interface for UUID: " + mUuid.toString());
        this.device = device;
        this.mUuid = mUuid;
        this.lastTransaction = 0;
    }

    private boolean isLocationEnabledForWatchApp() {
        return true;
    }

    @JavascriptInterface
    public void gbLog(String msg) {
        LOG.debug("WEBVIEW webpage log: " + msg);
    }

    @JavascriptInterface
    public String sendAppMessage(String msg, String needsTransactionMsg) {
        JSONObject out;
        boolean needsTransaction = BooleanUtils.TRUE.equals(needsTransactionMsg);
        LOG.debug("from WEBVIEW: " + msg + " needs a transaction: " + needsTransaction);
        JSONObject knownKeys = PebbleUtils.getAppConfigurationKeys(this.mUuid);
        if (knownKeys == null) {
            LOG.warn("No app configuration keys for: " + this.mUuid);
            return null;
        }
        try {
            JSONObject in = new JSONObject(msg);
            out = new JSONObject();
            Iterator<String> key = in.keys();
            while (key.hasNext()) {
                boolean passKey = false;
                String inKey = key.next();
                String outKey = null;
                int pebbleAppIndex = knownKeys.optInt(inKey, -1);
                if (pebbleAppIndex != -1) {
                    passKey = true;
                    outKey = String.valueOf(pebbleAppIndex);
                } else {
                    Scanner scanner = new Scanner(inKey);
                    if (scanner.hasNextInt() && inKey.equals("" + scanner.nextInt())) {
                        passKey = true;
                        outKey = inKey;
                    }
                }
                if (passKey) {
                    Object obj = in.get(inKey);
                    out.put(outKey, obj);
                } else {
                    C2505GB.toast("Discarded key " + inKey + ", not found in the local configuration and is not an integer key.", 0, 2);
                }
            }
            LOG.info("WEBVIEW message to pebble: " + out.toString());
        } catch (JSONException e) {
            LOG.warn("Error building the appmessage JSON object", (Throwable) e);
        }
        if (!needsTransaction) {
            GBApplication.deviceService().onAppConfiguration(this.mUuid, out.toString(), null);
            return null;
        }
        this.lastTransaction = Integer.valueOf(this.lastTransaction.intValue() + 1);
        GBApplication.deviceService().onAppConfiguration(this.mUuid, out.toString(), this.lastTransaction);
        return this.lastTransaction.toString();
    }

    @JavascriptInterface
    public String getActiveWatchInfo() {
        JSONObject wi = new JSONObject();
        try {
            wi.put("firmware", this.device.getFirmwareVersion());
            wi.put("platform", PebbleUtils.getPlatformName(this.device.getModel()));
            wi.put("model", PebbleUtils.getModel(this.device.getModel()));
            wi.put(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "en");
        } catch (JSONException e) {
            LOG.warn("Error building the ActiveWathcInfo JSON object", (Throwable) e);
        }
        return wi.toString();
    }

    @JavascriptInterface
    public String getAppConfigurationFile() {
        LOG.debug("WEBVIEW loading config file of " + this.mUuid.toString());
        try {
            File destDir = PebbleUtils.getPbwCacheDir();
            File configurationFile = new File(destDir, this.mUuid.toString() + "_config.js");
            if (configurationFile.exists()) {
                return "file:///" + configurationFile.getAbsolutePath();
            }
            return null;
        } catch (IOException e) {
            LOG.warn("Error loading config file", (Throwable) e);
            return null;
        }
    }

    @JavascriptInterface
    public String getAppStoredPreset() {
        try {
            File destDir = PebbleUtils.getPbwCacheDir();
            File configurationFile = new File(destDir, this.mUuid.toString() + "_preset.json");
            if (configurationFile.exists()) {
                return FileUtils.getStringFromFile(configurationFile);
            }
            return null;
        } catch (IOException e) {
            C2505GB.toast("Error reading presets", 1, 3);
            LOG.warn("Error reading presets", (Throwable) e);
            return null;
        }
    }

    @JavascriptInterface
    public void saveAppStoredPreset(String msg) {
        try {
            File destDir = PebbleUtils.getPbwCacheDir();
            File presetsFile = new File(destDir, this.mUuid.toString() + "_preset.json");
            Writer writer = new BufferedWriter(new FileWriter(presetsFile));
            writer.write(msg);
            writer.close();
            C2505GB.toast("Presets stored", 0, 1);
        } catch (IOException e) {
            C2505GB.toast("Error storing presets", 1, 3);
            LOG.warn("Error storing presets", (Throwable) e);
        }
    }

    @JavascriptInterface
    public String getAppUUID() {
        return this.mUuid.toString();
    }

    @JavascriptInterface
    public String getAppLocalstoragePrefix() {
        String prefix = this.device.getAddress() + this.mUuid.toString();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = prefix.getBytes(Key.STRING_CHARSET_NAME);
            digest.update(bytes, 0, bytes.length);
            byte[] bytes2 = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte aByte : bytes2) {
                sb.append(String.format("%02X", Byte.valueOf(aByte)));
            }
            return sb.toString().toLowerCase();
        } catch (UnsupportedEncodingException | NoSuchAlgorithmException e) {
            LOG.warn("Error definining local storage prefix", (Throwable) e);
            return prefix;
        }
    }

    @JavascriptInterface
    public String getWatchToken() {
        return "gb" + this.mUuid.toString();
    }

    @JavascriptInterface
    public String getCurrentPosition() {
        if (!isLocationEnabledForWatchApp()) {
            return "";
        }
        JSONObject geoPosition = new JSONObject();
        JSONObject coords = new JSONObject();
        try {
            CurrentPosition currentPosition = new CurrentPosition();
            geoPosition.put("timestamp", currentPosition.timestamp);
            coords.put("latitude", currentPosition.getLatitude());
            coords.put("longitude", currentPosition.getLongitude());
            coords.put("accuracy", currentPosition.accuracy);
            coords.put("altitude", currentPosition.altitude);
            coords.put("speed", currentPosition.speed);
            geoPosition.put("coords", coords);
        } catch (JSONException e) {
            LOG.warn(e.getMessage());
        }
        LOG.info("WEBVIEW - geo position" + geoPosition.toString());
        return geoPosition.toString();
    }

    @JavascriptInterface
    public void eventFinished(String event) {
        LOG.debug("WEBVIEW event finished: " + event);
    }
}
