package id.icapps.savera.activities.discovery;

import android.bluetooth.BluetoothDevice;
import android.os.ParcelUuid;

/* loaded from: classes9.dex */
public class GBScanEvent {
    private final BluetoothDevice device;
    private final short rssi;
    private final ParcelUuid[] serviceUuids;

    public GBScanEvent(BluetoothDevice device, short rssi, ParcelUuid[] serviceUuids) {
        this.device = device;
        this.rssi = rssi;
        this.serviceUuids = serviceUuids;
    }

    public BluetoothDevice getDevice() {
        return this.device;
    }

    public short getRssi() {
        return this.rssi;
    }

    public ParcelUuid[] getServiceUuids() {
        return this.serviceUuids;
    }
}
