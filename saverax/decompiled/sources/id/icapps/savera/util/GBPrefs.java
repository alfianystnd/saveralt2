package id.icapps.savera.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;
import androidx.core.app.ActivityCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.impl.GBDevice;
import java.text.ParseException;
import java.util.Date;
import p010j$.time.LocalTime;

/* loaded from: classes3.dex */
public class GBPrefs extends Prefs {
    public static final String AUTO_EXPORT_ENABLED = "auto_export_enabled";
    public static final String AUTO_EXPORT_INTERVAL = "auto_export_interval";
    public static final String AUTO_EXPORT_LOCATION = "auto_export_location";
    public static boolean AUTO_RECONNECT_DEFAULT = true;
    private static final String AUTO_START = "general_autostartonboot";
    private static final boolean AUTO_START_DEFAULT = true;
    public static final String CALENDAR_BLACKLIST = "calendar_blacklist";
    public static final String CHART_MAX_HEART_RATE = "chart_max_heart_rate";
    public static final String CHART_MIN_HEART_RATE = "chart_min_heart_rate";
    public static final String DEVICE_AUTO_RECONNECT = "prefs_key_device_auto_reconnect";
    public static final String DEVICE_CONNECT_BACK = "prefs_key_device_reconnect_on_acl";
    public static final String LAST_DEVICE_ADDRESSES = "last_device_addresses";
    public static final String PACKAGE_BLACKLIST = "package_blacklist";
    public static final String PACKAGE_PEBBLEMSG_BLACKLIST = "package_pebblemsg_blacklist";
    public static final String PING_TONE = "ping_tone";
    public static final String PREF_ALLOW_INTENT_API = "prefs_key_allow_bluetooth_intent_api";
    public static final String RECONNECT_ONLY_TO_CONNECTED = "general_reconnectonlytoconnected";
    public static final boolean RECONNECT_SCAN_DEFAULT = false;
    public static final String RECONNECT_SCAN_KEY = "prefs_general_key_auto_reconnect_scan";
    public static final String RTL_CONTEXTUAL_ARABIC = "contextualArabic";
    public static final String RTL_SUPPORT = "rtl";
    private static final String TAG = "GBPrefs";
    private static final String USER_BIRTHDAY = "";
    public static final String USER_NAME = "mi_user_alias";
    public static final String USER_NAME_DEFAULT = "saverawatch-user";

    @Deprecated
    public GBPrefs(Prefs prefs) {
        this(prefs.getPreferences());
    }

    public GBPrefs(SharedPreferences sharedPrefs) {
        super(sharedPrefs);
    }

    public boolean getAutoReconnect(GBDevice device) {
        SharedPreferences deviceSpecificPreferences = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress());
        return deviceSpecificPreferences.getBoolean(DEVICE_AUTO_RECONNECT, AUTO_RECONNECT_DEFAULT);
    }

    public boolean getAutoReconnectByScan() {
        return getBoolean(RECONNECT_SCAN_KEY, false);
    }

    public boolean getAutoStart() {
        return getBoolean(AUTO_START, true);
    }

    public String getUserName() {
        return getString("mi_user_alias", USER_NAME_DEFAULT);
    }

    public Date getUserBirthday() {
        String date = getString("", null);
        if (date == null) {
            return null;
        }
        try {
            return DateTimeUtils.dayFromString(date);
        } catch (ParseException ex) {
            C2505GB.log("Error parsing date: " + date, 3, ex);
            return null;
        }
    }

    public int getUserGender() {
        return 0;
    }

    public float[] getLongLat(Context context) {
        Location lastKnownLocation;
        float latitude = getFloat("location_latitude", 0.0f);
        float longitude = getFloat("location_longitude", 0.0f);
        Log.i(TAG, "got longitude/latitude from preferences: " + latitude + "/" + longitude);
        if (ActivityCompat.checkSelfPermission(context, "android.permission.ACCESS_COARSE_LOCATION") == 0 && getBoolean("use_updated_location_if_available", false)) {
            LocationManager locationManager = (LocationManager) context.getSystemService("location");
            Criteria criteria = new Criteria();
            String provider = locationManager.getBestProvider(criteria, false);
            if (provider != null && (lastKnownLocation = locationManager.getLastKnownLocation(provider)) != null) {
                latitude = (float) lastKnownLocation.getLatitude();
                longitude = (float) lastKnownLocation.getLongitude();
                Log.i(TAG, "got longitude/latitude from last known location: " + latitude + "/" + longitude);
            }
        }
        return new float[]{longitude, latitude};
    }

    public boolean getNotificationTimesEnabled() {
        return getBoolean("notification_times_enabled", false);
    }

    public LocalTime getNotificationTimesStart() {
        return getLocalTime("notification_times_start", "08:00");
    }

    public LocalTime getNotificationTimesEnd() {
        return getLocalTime("notification_times_end", "22:00");
    }

    public boolean isMetricUnits() {
        return getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric").equals("metric");
    }
}
