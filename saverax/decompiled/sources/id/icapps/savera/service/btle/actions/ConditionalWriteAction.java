package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;

/* loaded from: classes3.dex */
public abstract class ConditionalWriteAction extends WriteAction {
    protected abstract byte[] checkCondition();

    public ConditionalWriteAction(BluetoothGattCharacteristic characteristic) {
        super(characteristic, null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.actions.WriteAction
    public boolean writeValue(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
        byte[] conditionalValue = checkCondition();
        if (conditionalValue != null) {
            return super.writeValue(gatt, characteristic, conditionalValue);
        }
        return true;
    }
}
