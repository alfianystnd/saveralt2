package id.icapps.savera.externalevents.gps.providers;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;
import id.icapps.savera.externalevents.gps.GBLocationProvider;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class PhoneLocationProvider extends GBLocationProvider {
    private static final int INTERVAL_MIN_DISTANCE = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PhoneLocationProvider.class);
    private final String provider;

    public PhoneLocationProvider(Context context, LocationListener locationListener, String provider) {
        super(context, locationListener);
        this.provider = provider;
    }

    @Override // id.icapps.savera.externalevents.gps.GBLocationProvider
    public void start(int interval) {
        LOG.info("Starting phone gps location provider");
        if (!C2505GB.checkPermission(getContext(), "android.permission.ACCESS_FINE_LOCATION") && !C2505GB.checkPermission(getContext(), "android.permission.ACCESS_COARSE_LOCATION")) {
            C2505GB.toast("Location permission not granted", 0, 3);
            return;
        }
        LocationManager locationManager = (LocationManager) getContext().getSystemService("location");
        locationManager.removeUpdates(getLocationListener());
        locationManager.requestLocationUpdates(this.provider, interval > 0 ? interval : 1000L, 0.0f, getLocationListener(), Looper.getMainLooper());
        Location lastKnownLocation = locationManager.getLastKnownLocation(C2505GB.NOTIFICATION_CHANNEL_ID_GPS);
        LOG.debug("Last known gps location: {}", lastKnownLocation);
    }

    @Override // id.icapps.savera.externalevents.gps.GBLocationProvider
    public void stop() {
        LOG.info("Stopping phone gps location provider");
        LocationManager locationManager = (LocationManager) getContext().getSystemService("location");
        locationManager.removeUpdates(getLocationListener());
    }
}
