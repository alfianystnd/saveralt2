package id.icapps.savera.service.devices.withingssteelhr.communication;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattServer;
import id.icapps.savera.service.btle.BtLEServerAction;

/* loaded from: classes9.dex */
public class WithingsServerAction extends BtLEServerAction {
    private BluetoothGattCharacteristic characteristic;

    public WithingsServerAction(BluetoothDevice device, BluetoothGattCharacteristic characteristic) {
        super(device);
        this.characteristic = characteristic;
    }

    @Override // id.icapps.savera.service.btle.BtLEServerAction
    public boolean expectsResult() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.BtLEServerAction
    public boolean run(BluetoothGattServer server) {
        return server.notifyCharacteristicChanged(getDevice(), this.characteristic, false);
    }
}
