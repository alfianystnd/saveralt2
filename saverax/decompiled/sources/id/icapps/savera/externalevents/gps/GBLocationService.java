package id.icapps.savera.externalevents.gps;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes4.dex */
public class GBLocationService extends BroadcastReceiver {
    public static final String ACTION_START = "GBLocationService.START";
    public static final String ACTION_STOP = "GBLocationService.STOP";
    public static final String ACTION_STOP_ALL = "GBLocationService.STOP_ALL";
    public static final String EXTRA_INTERVAL = "extra_interval";
    public static final String EXTRA_TYPE = "extra_type";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBLocationService.class);
    private final Context context;
    private final Map<GBDevice, List<GBLocationProvider>> providersByDevice = new HashMap();

    public GBLocationService(Context context) {
        this.context = context;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        char c;
        if (intent.getAction() == null) {
            LOG.warn("Action is null");
            return;
        }
        GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
        String action = intent.getAction();
        switch (action.hashCode()) {
            case -1387812501:
                if (action.equals(ACTION_STOP)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -72527879:
                if (action.equals(ACTION_START)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 89860269:
                if (action.equals(ACTION_STOP_ALL)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                if (device == null) {
                    LOG.error("Device is null for {}", intent.getAction());
                    return;
                }
                GBLocationProviderType providerType = GBLocationProviderType.valueOf(intent.hasExtra(EXTRA_TYPE) ? intent.getStringExtra(EXTRA_TYPE) : "GPS");
                int updateInterval = intent.getIntExtra(EXTRA_INTERVAL, 1000);
                LOG.debug("Starting location provider {} for {}", providerType, device.getAliasOrName());
                if (!this.providersByDevice.containsKey(device)) {
                    this.providersByDevice.put(device, new ArrayList());
                }
                updateNotification();
                List<GBLocationProvider> existingProviders = this.providersByDevice.get(device);
                GBLocationListener locationListener = new GBLocationListener(device);
                GBLocationProvider locationProvider = providerType.newInstance(context, locationListener);
                locationProvider.start(updateInterval);
                ((List) Objects.requireNonNull(existingProviders)).add(locationProvider);
                return;
            case 1:
                if (device != null) {
                    stopDevice(device);
                    updateNotification();
                    return;
                } else {
                    stopAll();
                    return;
                }
            case 2:
                stopAll();
                return;
            default:
                LOG.warn("Unknown action {}", intent.getAction());
                return;
        }
    }

    public void stopDevice(GBDevice device) {
        LOG.debug("Stopping location providers for {}", device.getAliasOrName());
        List<GBLocationProvider> providers = this.providersByDevice.remove(device);
        if (providers != null) {
            for (GBLocationProvider provider : providers) {
                provider.stop();
            }
        }
    }

    public IntentFilter buildFilter() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_START);
        intentFilter.addAction(ACTION_STOP);
        return intentFilter;
    }

    public void stopAll() {
        LOG.info("Stopping location service for all devices");
        List<GBDevice> gbDevices = new ArrayList<>(this.providersByDevice.keySet());
        for (GBDevice d : gbDevices) {
            stopDevice(d);
        }
        updateNotification();
    }

    public static void start(Context context, GBDevice device, GBLocationProviderType providerType, int updateInterval) {
        Intent intent = new Intent(ACTION_START);
        intent.putExtra(GBDevice.EXTRA_DEVICE, device);
        intent.putExtra(EXTRA_TYPE, providerType.name());
        intent.putExtra(EXTRA_INTERVAL, updateInterval);
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }

    public static void stop(Context context, GBDevice device) {
        Intent intent = new Intent(ACTION_STOP);
        intent.putExtra(GBDevice.EXTRA_DEVICE, device);
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }

    private void updateNotification() {
        if (!this.providersByDevice.isEmpty()) {
            Intent notificationIntent = new Intent(this.context, (Class<?>) GBLocationService.class);
            notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
            notificationIntent.setFlags(268468224);
            PendingIntent pendingIntent = PendingIntentUtils.getActivity(this.context, 0, notificationIntent, 0, false);
            NotificationCompat.Builder nb = new NotificationCompat.Builder(this.context, C2505GB.NOTIFICATION_CHANNEL_ID_GPS).setTicker(this.context.getString(C1661R.string.notification_gps_title)).setVisibility(1).setContentTitle(this.context.getString(C1661R.string.notification_gps_title)).setContentText(this.context.getString(C1661R.string.notification_gps_text, Integer.valueOf(this.providersByDevice.size()))).setContentIntent(pendingIntent).setSmallIcon(C1661R.drawable.ic_gps_location).setOngoing(true);
            C2505GB.notify(7, nb.build(), this.context);
            return;
        }
        C2505GB.removeNotification(7, this.context);
    }
}
