package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.BtLEAction;

/* loaded from: classes3.dex */
public class ReadAction extends BtLEAction {
    public ReadAction(BluetoothGattCharacteristic characteristic) {
        super(characteristic);
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        int properties = getCharacteristic().getProperties();
        if ((properties & 2) > 0) {
            return gatt.readCharacteristic(getCharacteristic());
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return true;
    }
}
