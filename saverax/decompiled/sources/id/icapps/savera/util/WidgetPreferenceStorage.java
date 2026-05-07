package id.icapps.savera.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class WidgetPreferenceStorage {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WidgetPreferenceStorage.class);
    boolean isWidgetInPrefs = false;
    String PREFS_WIDGET_SETTINGS = "widget_settings";

    public String getSavedDeviceAddress(Context context, int appWidgetId) {
        String savedDeviceAddress = null;
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedWidgetsPreferencesData = sharedPrefs.getString(this.PREFS_WIDGET_SETTINGS, "");
        JSONArray savedWidgetsPreferencesDataArray = null;
        try {
            savedWidgetsPreferencesDataArray = new JSONArray(savedWidgetsPreferencesData);
        } catch (JSONException e) {
            LOG.error(e.getMessage());
        }
        LOG.debug("widget JSON loaded: " + savedWidgetsPreferencesDataArray);
        if (savedWidgetsPreferencesDataArray == null) {
            return null;
        }
        for (int i = 0; i < savedWidgetsPreferencesDataArray.length(); i++) {
            try {
                JSONArray a = savedWidgetsPreferencesDataArray.getJSONArray(i);
                if (appWidgetId == a.getInt(0)) {
                    this.isWidgetInPrefs = true;
                    savedDeviceAddress = a.getString(1);
                }
            } catch (JSONException e2) {
                LOG.error(e2.getMessage());
            }
        }
        return savedDeviceAddress;
    }

    public void removeWidgetById(Context context, int appWidgetId) {
        LOG.debug("widget trying to remove: " + appWidgetId);
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedWidgetsPreferencesData = sharedPrefs.getString(this.PREFS_WIDGET_SETTINGS, "");
        JSONArray savedWidgetsPreferencesDataArray = null;
        try {
            savedWidgetsPreferencesDataArray = new JSONArray(savedWidgetsPreferencesData);
        } catch (JSONException e) {
            LOG.error(e.getMessage());
        }
        if (savedWidgetsPreferencesDataArray == null) {
            return;
        }
        for (int i = 0; i < savedWidgetsPreferencesDataArray.length(); i++) {
            try {
                JSONArray a = savedWidgetsPreferencesDataArray.getJSONArray(i);
                if (appWidgetId == a.getInt(0)) {
                    C2505GB.toast("Removing widget preferences: " + appWidgetId, 0, 1);
                    savedWidgetsPreferencesDataArray.remove(i);
                }
            } catch (JSONException e2) {
                LOG.error(e2.getMessage());
            }
        }
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putString(this.PREFS_WIDGET_SETTINGS, savedWidgetsPreferencesDataArray.toString());
        editor.apply();
    }

    public void saveWidgetPrefs(Context context, String AppWidgetId, String HwAddress) {
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedWidgetsPreferencesData = sharedPrefs.getString(this.PREFS_WIDGET_SETTINGS, "");
        JSONArray savedWidgetsPreferencesDataArray = null;
        try {
            savedWidgetsPreferencesDataArray = new JSONArray(savedWidgetsPreferencesData);
        } catch (JSONException e) {
            LOG.error(e.getMessage());
        }
        if (savedWidgetsPreferencesDataArray == null) {
            savedWidgetsPreferencesDataArray = new JSONArray();
        }
        try {
            savedWidgetsPreferencesDataArray.put(new JSONArray(new String[]{AppWidgetId, HwAddress}));
        } catch (JSONException e2) {
            LOG.error(e2.getMessage());
        }
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putString(this.PREFS_WIDGET_SETTINGS, savedWidgetsPreferencesDataArray.toString());
        editor.apply();
    }

    public boolean isWidgetInPrefs() {
        return this.isWidgetInPrefs;
    }

    public void deleteWidgetsPrefs(Context context) {
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putString(this.PREFS_WIDGET_SETTINGS, "");
        editor.apply();
    }

    public void showAppWidgetsPrefs(Context context) {
        SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedWidgetsPreferencesData = sharedPrefs.getString(this.PREFS_WIDGET_SETTINGS, "");
        JSONArray savedWidgetsPreferencesDataArray = null;
        try {
            savedWidgetsPreferencesDataArray = new JSONArray(savedWidgetsPreferencesData);
        } catch (JSONException e) {
            LOG.error(e.getMessage());
        }
        C2505GB.toast("Saved app widget preferences: " + savedWidgetsPreferencesDataArray, 0, 1);
    }

    public GBDevice getDeviceForWidget(int appWidgetId) {
        String savedDeviceAddress;
        Context context = GBApplication.getContext();
        if ((context instanceof GBApplication) && (savedDeviceAddress = getSavedDeviceAddress(context, appWidgetId)) != null) {
            return getDeviceByMAC(context.getApplicationContext(), savedDeviceAddress);
        }
        return null;
    }

    private GBDevice getDeviceByMAC(Context appContext, String HwAddress) {
        GBApplication gbApp = (GBApplication) appContext;
        List<? extends GBDevice> devices = gbApp.getDeviceManager().getDevices();
        for (GBDevice device : devices) {
            if (device.getAddress().equals(HwAddress)) {
                return device;
            }
        }
        return null;
    }
}
