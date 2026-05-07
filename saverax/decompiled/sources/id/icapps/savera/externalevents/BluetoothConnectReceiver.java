package id.icapps.savera.externalevents;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.GBPrefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class BluetoothConnectReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BluetoothConnectReceiver.class);
    final DeviceCommunicationService service;

    public BluetoothConnectReceiver(DeviceCommunicationService service) {
        this.service = service;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null || !action.equals("android.bluetooth.device.action.ACL_CONNECTED") || !intent.hasExtra("android.bluetooth.device.extra.DEVICE")) {
            return;
        }
        BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
        if (device == null) {
            LOG.error("Got no device for {}", action);
            return;
        }
        LOG.info("connection attempt detected from {}", device.getAddress());
        GBDevice gbDevice = GBApplication.app().getDeviceManager().getDeviceByAddress(device.getAddress());
        if (gbDevice == null) {
            LOG.info("Connected device {} unknown", device.getAddress());
            return;
        }
        SharedPreferences deviceSpecificPreferences = GBApplication.getDeviceSpecificSharedPrefs(gbDevice.getAddress());
        boolean reactToConnection = deviceSpecificPreferences.getBoolean(GBPrefs.DEVICE_CONNECT_BACK, false);
        if (!(reactToConnection | (gbDevice.getState() == GBDevice.State.WAITING_FOR_RECONNECT) | (gbDevice.getState() == GBDevice.State.WAITING_FOR_SCAN))) {
            LOG.info("Ignoring connection attempt from {}", device.getAddress());
        } else {
            LOG.info("Will re-connect to {} ({})", gbDevice.getAddress(), gbDevice.getName());
            GBApplication.deviceService(gbDevice).connect();
        }
    }
}
