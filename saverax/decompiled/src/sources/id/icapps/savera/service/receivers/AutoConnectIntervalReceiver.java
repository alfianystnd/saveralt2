package id.icapps.savera.service.receivers;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.PendingIntentUtils;
import java.util.Calendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class AutoConnectIntervalReceiver extends BroadcastReceiver {
    final DeviceCommunicationService service;
    static int mDelay = 4;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AutoConnectIntervalReceiver.class);

    public AutoConnectIntervalReceiver(DeviceCommunicationService service) {
        this.service = service;
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(DeviceManager.ACTION_DEVICES_CHANGED);
        LocalBroadcastManager.getInstance(service).registerReceiver(this, filterLocal);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) {
            return;
        }
        GBDevice[] devices = this.service.getGBDevices();
        int i = 0;
        if (action.equals(DeviceManager.ACTION_DEVICES_CHANGED)) {
            boolean scheduleAutoConnect = false;
            boolean allDevicesInitialized = true;
            int length = devices.length;
            while (i < length) {
                GBDevice device = devices[i];
                if (!device.isInitialized()) {
                    allDevicesInitialized = false;
                    if (device.getState() == GBDevice.State.WAITING_FOR_RECONNECT) {
                        scheduleAutoConnect = true;
                    }
                }
                i++;
            }
            if (allDevicesInitialized) {
                LOG.info("will reset connection delay, all devices are initialized!");
                mDelay = 4;
                return;
            } else {
                if (scheduleAutoConnect) {
                    scheduleReconnect();
                    return;
                }
                return;
            }
        }
        if (action.equals("GB_RECONNECT")) {
            int length2 = devices.length;
            while (i < length2) {
                GBDevice device2 = devices[i];
                if (device2.getState() == GBDevice.State.WAITING_FOR_RECONNECT) {
                    LOG.info("Will re-connect to " + device2.getAddress() + "(" + device2.getName() + ")");
                    GBApplication.deviceService(device2).connect();
                }
                i++;
            }
        }
    }

    public void scheduleReconnect() {
        mDelay *= 2;
        if (mDelay > 64) {
            mDelay = 64;
        }
        scheduleReconnect(mDelay);
    }

    public void scheduleReconnect(int delay) {
        LOG.info("scheduling reconnect in " + delay + " seconds");
        AlarmManager am = (AlarmManager) GBApplication.getContext().getSystemService("alarm");
        Intent intent = new Intent("GB_RECONNECT");
        intent.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent pendingIntent = PendingIntentUtils.getBroadcast(GBApplication.getContext(), 0, intent, 0, false);
        if (Build.VERSION.SDK_INT >= 23) {
            am.setAndAllowWhileIdle(0, Calendar.getInstance().getTimeInMillis() + (delay * 1000), pendingIntent);
        } else {
            am.set(0, Calendar.getInstance().getTimeInMillis() + (delay * 1000), pendingIntent);
        }
    }

    public void destroy() {
        LocalBroadcastManager.getInstance(this.service).unregisterReceiver(this);
    }
}
