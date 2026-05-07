package id.icapps.savera.service.devices.pebble.webview;

import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import androidx.core.app.ActivityCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.Prefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class CurrentPosition {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CurrentPosition.class);
    float accuracy;
    double altitude;
    private Location lastKnownLocation;
    private float latitude;
    private float longitude;
    float speed;
    long timestamp;

    /* JADX INFO: Access modifiers changed from: package-private */
    public float getLatitude() {
        return this.latitude;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public float getLongitude() {
        return this.longitude;
    }

    public Location getLastKnownLocation() {
        return this.lastKnownLocation;
    }

    public CurrentPosition() {
        Location lastKnownLocation;
        Prefs prefs = GBApplication.getPrefs();
        this.latitude = prefs.getFloat("location_latitude", 0.0f);
        this.longitude = prefs.getFloat("location_longitude", 0.0f);
        this.lastKnownLocation = new Location("preferences");
        this.lastKnownLocation.setLatitude(this.latitude);
        this.lastKnownLocation.setLongitude(this.longitude);
        LOG.info("got longitude/latitude from preferences: " + this.latitude + "/" + this.longitude);
        this.timestamp = System.currentTimeMillis() - 86400000;
        if (ActivityCompat.checkSelfPermission(GBApplication.getContext(), "android.permission.ACCESS_COARSE_LOCATION") == 0 && prefs.getBoolean("use_updated_location_if_available", false)) {
            LocationManager locationManager = (LocationManager) GBApplication.getContext().getSystemService("location");
            Criteria criteria = new Criteria();
            String provider = locationManager != null ? locationManager.getBestProvider(criteria, false) : null;
            if (provider != null && (lastKnownLocation = locationManager.getLastKnownLocation(provider)) != null) {
                this.lastKnownLocation = lastKnownLocation;
                this.timestamp = lastKnownLocation.getTime();
                this.timestamp = System.currentTimeMillis() - 1000;
                this.latitude = (float) lastKnownLocation.getLatitude();
                this.longitude = (float) lastKnownLocation.getLongitude();
                this.accuracy = lastKnownLocation.getAccuracy();
                this.altitude = (float) lastKnownLocation.getAltitude();
                this.speed = lastKnownLocation.getSpeed();
            }
        }
    }
}
