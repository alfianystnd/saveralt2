package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattServer;
import id.icapps.savera.util.DateTimeUtils;
import java.util.Date;

/* loaded from: classes11.dex */
public abstract class BtLEServerAction {
    private final long creationTimestamp = System.currentTimeMillis();
    private final BluetoothDevice device;

    public abstract boolean expectsResult();

    public abstract boolean run(BluetoothGattServer bluetoothGattServer);

    public BtLEServerAction(BluetoothDevice device) {
        this.device = device;
    }

    public BluetoothDevice getDevice() {
        return this.device;
    }

    protected String getCreationTime() {
        return DateTimeUtils.formatDateTime(new Date(this.creationTimestamp));
    }

    public String toString() {
        return getCreationTime() + ":" + getClass().getSimpleName() + " on device: " + getDevice().getAddress();
    }
}
