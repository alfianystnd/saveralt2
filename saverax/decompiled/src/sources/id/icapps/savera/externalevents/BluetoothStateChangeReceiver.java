package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.GBPrefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class BluetoothStateChangeReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BluetoothStateChangeReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if ("android.bluetooth.adapter.action.STATE_CHANGED".equals(action)) {
            if (intent.getIntExtra("android.bluetooth.adapter.extra.STATE", -1) == 12) {
                Intent refreshIntent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                LocalBroadcastManager.getInstance(context).sendBroadcast(refreshIntent);
                GBPrefs prefs = GBApplication.getPrefs();
                if (!DeviceCommunicationService.isRunning(context) && !prefs.getAutoStart()) {
                    LOG.debug("DeviceCommunicationService not running, ignoring bluetooth on");
                    return;
                } else {
                    if (!prefs.getBoolean("general_autoconnectonbluetooth", false)) {
                        return;
                    }
                    LOG.info("Bluetooth turned on (ACTION_STATE_CHANGED) => connecting...");
                    GBApplication.deviceService().connect();
                    return;
                }
            }
            if (intent.getIntExtra("android.bluetooth.adapter.extra.STATE", -1) == 10) {
                if (!DeviceCommunicationService.isRunning(context)) {
                    LOG.debug("DeviceCommunicationService not running, ignoring bluetooth off");
                } else {
                    LOG.info("Bluetooth turned off => disconnecting...");
                    GBApplication.deviceService().disconnect();
                }
            }
        }
    }
}
