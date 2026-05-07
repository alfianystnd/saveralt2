package id.icapps.savera.deviceevents;

import android.content.SharedPreferences;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class GBDeviceEventUpdatePreferences extends GBDeviceEvent {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDeviceEventUpdatePreferences.class);
    public final Map<String, Object> preferences;

    public GBDeviceEventUpdatePreferences() {
        this.preferences = new HashMap();
    }

    public GBDeviceEventUpdatePreferences(Map<String, Object> preferences) {
        this.preferences = preferences;
    }

    public GBDeviceEventUpdatePreferences(String key, Object value) {
        this.preferences = new HashMap();
        this.preferences.put(key, value);
    }

    public GBDeviceEventUpdatePreferences withPreference(String key, Object value) {
        this.preferences.put(key, value);
        return this;
    }

    public GBDeviceEventUpdatePreferences withPreferences(Map<String, Object> preferences) {
        this.preferences.putAll(preferences);
        return this;
    }

    public void update(SharedPreferences prefs) {
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : this.preferences.keySet()) {
            Object value = this.preferences.get(key);
            LOG.debug("Updating {} = {}", key, value);
            if (value == null) {
                editor.remove(key);
            } else if (value instanceof Short) {
                editor.putInt(key, ((Short) value).shortValue());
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
        }
        editor.apply();
    }
}
