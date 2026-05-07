package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class DeviceSettingsReceiver extends BroadcastReceiver {
    public static final String COMMAND = "id.icapps.savera.action.SET_DEVICE_SETTING";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceSettingsReceiver.class);
    private static final String MAC_ADDR_PATTERN = "^([0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}$";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (!COMMAND.equals(intent.getAction())) {
            LOG.warn("Unexpected action {}", intent.getAction());
        }
        String deviceAddress = intent.getStringExtra(GBDevice.EXTRA_DEVICE);
        if (deviceAddress == null) {
            LOG.warn("Missing device address");
            return;
        }
        if (!deviceAddress.matches(MAC_ADDR_PATTERN)) {
            LOG.warn("Device address '{}' does not match '{}'", deviceAddress, MAC_ADDR_PATTERN);
            return;
        }
        GBDevice targetDevice = GBApplication.app().getDeviceManager().getDeviceByAddress(deviceAddress);
        if (targetDevice == null) {
            LOG.warn("Unknown device {}", deviceAddress);
            return;
        }
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(targetDevice.getAddress());
        if (!prefs.getBoolean("third_party_apps_set_settings", false)) {
            LOG.warn("Setting device settings from 3rd party apps not allowed for {}", deviceAddress);
            return;
        }
        String key = intent.getStringExtra("key");
        Object value = intent.getExtras().get("value");
        if (key == null) {
            LOG.warn("No key specified");
            return;
        }
        LOG.info("Setting '{}' to '{}'", key, value);
        SharedPreferences.Editor editor = prefs.edit();
        if (value == null) {
            editor.remove(key);
        } else if (value instanceof Integer) {
            editor.putInt(key, ((Integer) value).intValue());
        } else if (value instanceof Boolean) {
            editor.putBoolean(key, ((Boolean) value).booleanValue());
        } else if (value instanceof String) {
            editor.putString(key, (String) value);
        } else if (value instanceof Float) {
            editor.putFloat(key, ((Float) value).floatValue());
        } else if (value instanceof Long) {
            editor.putLong(key, ((Long) value).longValue());
        } else if (value instanceof Set) {
            editor.putStringSet(key, (Set) value);
        } else {
            LOG.warn("Unknown preference value type {} for {}", value.getClass(), key);
        }
        editor.commit();
        GBApplication.deviceService().onSendConfiguration(key);
    }
}
