package id.icapps.savera.externalevents.gps;

import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.os.SystemClock;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class GBLocationListener implements LocationListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBLocationListener.class);
    private static final double SPEED_THRESHOLD = 0.2777777777777778d;
    private final GBDevice device;
    private Location previousLocation;

    public GBLocationListener(GBDevice device) {
        this.device = device;
    }

    @Override // android.location.LocationListener
    public void onLocationChanged(Location location) {
        LOG.info("Location changed: {}", location);
        location.setTime(getLocationTimestamp(location));
        boolean hasValidSpeed = location.hasSpeed() && ((double) location.getSpeed()) > SPEED_THRESHOLD;
        if (this.previousLocation != null && !hasValidSpeed) {
            long timeInterval = location.getTime() - this.previousLocation.getTime();
            float distanceInMeters = this.previousLocation.distanceTo(location);
            location.setSpeed((distanceInMeters / ((float) timeInterval)) * 1000.0f);
        }
        this.previousLocation = location;
        GBApplication.deviceService(this.device).onSetGpsLocation(location);
    }

    @Override // android.location.LocationListener
    public void onProviderDisabled(String provider) {
        LOG.info("onProviderDisabled: {}", provider);
    }

    @Override // android.location.LocationListener
    public void onProviderEnabled(String provider) {
        LOG.info("onProviderDisabled: {}", provider);
    }

    @Override // android.location.LocationListener
    public void onStatusChanged(String provider, int status, Bundle extras) {
        LOG.info("onStatusChanged: {}, {}", provider, Integer.valueOf(status));
    }

    private static long getLocationTimestamp(Location location) {
        long nanosSinceLocation = SystemClock.elapsedRealtimeNanos() - location.getElapsedRealtimeNanos();
        return System.currentTimeMillis() - (nanosSinceLocation / 100000);
    }
}
