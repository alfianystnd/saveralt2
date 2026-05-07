package id.icapps.savera.util;

import android.content.SharedPreferences;
import android.util.Log;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import p010j$.time.LocalDate;
import p010j$.time.LocalTime;

/* loaded from: classes3.dex */
public class Prefs {
    private static final String TAG = "Prefs";
    private final SharedPreferences preferences;

    public Prefs(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public String getString(String key, String defaultValue) {
        String value = this.preferences.getString(key, defaultValue);
        if (value == null || "".equals(value)) {
            return defaultValue;
        }
        return value;
    }

    public Set<String> getStringSet(String key, Set<String> defaultValue) {
        Set<String> value = this.preferences.getStringSet(key, defaultValue);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return value;
    }

    public int getInt(String key, int defaultValue) {
        try {
            return this.preferences.getInt(key, defaultValue);
        } catch (Exception ex) {
            try {
                String value = this.preferences.getString(key, String.valueOf(defaultValue));
                if ("".equals(value)) {
                    return defaultValue;
                }
                return Integer.parseInt(value);
            } catch (Exception e) {
                logReadError(key, ex);
                return defaultValue;
            }
        }
    }

    public long getLong(String key, long defaultValue) {
        try {
            return this.preferences.getLong(key, defaultValue);
        } catch (Exception ex) {
            try {
                String value = this.preferences.getString(key, String.valueOf(defaultValue));
                if ("".equals(value)) {
                    return defaultValue;
                }
                return Long.parseLong(value);
            } catch (Exception e) {
                logReadError(key, ex);
                return defaultValue;
            }
        }
    }

    public float getFloat(String key, float defaultValue) {
        try {
            return this.preferences.getFloat(key, defaultValue);
        } catch (Exception ex) {
            try {
                String value = this.preferences.getString(key, String.valueOf(defaultValue));
                if ("".equals(value)) {
                    return defaultValue;
                }
                return Float.parseFloat(value);
            } catch (Exception e) {
                logReadError(key, ex);
                return defaultValue;
            }
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        try {
            return this.preferences.getBoolean(key, defaultValue);
        } catch (Exception ex) {
            try {
                String value = this.preferences.getString(key, String.valueOf(defaultValue));
                if ("".equals(value)) {
                    return defaultValue;
                }
                return Boolean.parseBoolean(value);
            } catch (Exception e) {
                logReadError(key, ex);
                return defaultValue;
            }
        }
    }

    public List<String> getList(String key, List<String> defaultValue, String separatorRegex) {
        String stringValue = this.preferences.getString(key, null);
        if (stringValue == null) {
            return defaultValue;
        }
        return Arrays.asList(stringValue.split(separatorRegex));
    }

    public List<String> getList(String key, List<String> defaultValue) {
        return getList(key, defaultValue, ",");
    }

    @Deprecated
    public Date getTimePreference(String key, String defaultValue) {
        String time = getString(key, defaultValue);
        DateFormat df = new SimpleDateFormat("HH:mm", Locale.ROOT);
        try {
            return df.parse(time);
        } catch (Exception e) {
            Log.e(TAG, "Error reading datetime preference value: " + key + "; returning default current time", e);
            return new Date();
        }
    }

    public LocalTime getLocalTime(String key, String defaultValue) {
        String time = getString(key, defaultValue);
        DateFormat df = new SimpleDateFormat("HH:mm", Locale.ROOT);
        try {
            Date parse = df.parse(time);
            Calendar calendar = GregorianCalendar.getInstance();
            calendar.setTime(parse);
            return LocalTime.m703of(calendar.get(11), calendar.get(12), 0);
        } catch (Exception e) {
            Log.e(TAG, "Error reading localtime preference value: " + key + "; returning default current time", e);
            return LocalTime.now();
        }
    }

    public LocalDate getLocalDate(String key, String defaultValue) {
        String time = getString(key, defaultValue);
        try {
            return LocalDate.parse(time);
        } catch (Exception e) {
            Log.e(TAG, "Error reading localdate preference value: " + key + "; returning default current day", e);
            return LocalDate.now();
        }
    }

    private void logReadError(String key, Exception ex) {
        Log.e(TAG, "Error reading preference value: " + key + "; returning default value", ex);
    }

    public boolean contains(String key) {
        return this.preferences.contains(key);
    }

    public SharedPreferences getPreferences() {
        return this.preferences;
    }

    public static void putStringSet(SharedPreferences.Editor editor, String preference, HashSet<String> value) {
        editor.putStringSet(preference, null);
        editor.commit();
        editor.putStringSet(preference, new HashSet(value));
    }
}
