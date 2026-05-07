package id.icapps.savera.service.devices.huami.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.actions.AbortTransactionAction;

/* loaded from: classes12.dex */
public abstract class StopNotificationAction extends AbortTransactionAction {
    private final BluetoothGattCharacteristic alertLevelCharacteristic;

    public StopNotificationAction(BluetoothGattCharacteristic alertLevelCharacteristic) {
        this.alertLevelCharacteristic = alertLevelCharacteristic;
    }

    @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction, id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        if (super.run(gatt)) {
            return true;
        }
        this.alertLevelCharacteristic.setValue(new byte[]{0});
        gatt.writeCharacteristic(this.alertLevelCharacteristic);
        return false;
    }
}
