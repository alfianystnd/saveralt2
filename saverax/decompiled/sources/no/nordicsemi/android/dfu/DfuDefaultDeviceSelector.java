package no.nordicsemi.android.dfu;

import android.bluetooth.BluetoothDevice;

/* loaded from: classes19.dex */
class DfuDefaultDeviceSelector implements DfuDeviceSelector {
    @Override // no.nordicsemi.android.dfu.DfuDeviceSelector
    public boolean matches(BluetoothDevice device, int rssi, byte[] scanRecord, String originalAddress, String incrementedAddress) {
        return originalAddress.equals(device.getAddress()) || incrementedAddress.equals(device.getAddress());
    }
}
