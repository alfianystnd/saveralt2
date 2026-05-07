package id.icapps.savera.externalevents.gps.providers;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import id.icapps.savera.externalevents.gps.GBLocationProvider;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class MockLocationProvider extends GBLocationProvider {
    private static final float COORD_DIFF = 2.0E-4f;
    private static final int DEFAULT_INTERVAL = 1000;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MockLocationProvider.class);
    private final Handler handler;
    private Location previousLocation;
    private boolean running;

    public MockLocationProvider(Context context, LocationListener locationListener) {
        super(context, locationListener);
        this.previousLocation = new CurrentPosition().getLastKnownLocation();
        this.running = false;
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override // id.icapps.savera.externalevents.gps.GBLocationProvider
    public void start(final int interval) {
        LOG.info("Starting mock location provider");
        this.running = true;
        this.handler.postDelayed(new Runnable() { // from class: id.icapps.savera.externalevents.gps.providers.MockLocationProvider.1
            @Override // java.lang.Runnable
            public void run() {
                if (!MockLocationProvider.this.running) {
                    return;
                }
                Location newLocation = new Location(MockLocationProvider.this.previousLocation);
                newLocation.setLatitude(MockLocationProvider.this.previousLocation.getLatitude() + 1.9999999494757503E-4d);
                newLocation.setTime(System.currentTimeMillis());
                newLocation.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
                MockLocationProvider.this.getLocationListener().onLocationChanged(newLocation);
                MockLocationProvider.this.previousLocation = newLocation;
                if (MockLocationProvider.this.running) {
                    MockLocationProvider.this.handler.postDelayed(this, interval);
                }
            }
        }, interval > 0 ? interval : 1000L);
    }

    @Override // id.icapps.savera.externalevents.gps.GBLocationProvider
    public void stop() {
        LOG.info("Stopping mock location provider");
        this.running = false;
        this.handler.removeCallbacksAndMessages(null);
    }
}
