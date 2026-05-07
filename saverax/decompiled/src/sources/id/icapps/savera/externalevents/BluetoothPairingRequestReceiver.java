package id.icapps.savera.externalevents;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.DeviceCommunicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class BluetoothPairingRequestReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BluetoothConnectReceiver.class);
    final DeviceCommunicationService service;

    public BluetoothPairingRequestReceiver(DeviceCommunicationService service) {
        this.service = service;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        BluetoothDevice device;
        String action = intent.getAction();
        if (!action.equals("android.bluetooth.device.action.PAIRING_REQUEST") || (device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE")) == null) {
            return;
        }
        try {
            GBDevice gbDevice = this.service.getDeviceByAddress(device.getAddress());
            DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
            try {
                if (coordinator.getBondingStyle() == 0) {
                    LOG.info("Aborting unwanted pairing request");
                    abortBroadcast();
                }
            } catch (Exception e) {
                LOG.warn("Could not abort pairing request process");
            }
        } catch (DeviceCommunicationService.DeviceNotFoundException e2) {
            e2.printStackTrace();
        }
    }
}
