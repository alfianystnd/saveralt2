package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.AbstractGattCallback;
import id.icapps.savera.service.btle.BtLEQueue;
import id.icapps.savera.service.btle.GattCallback;
import id.icapps.savera.service.btle.GattListenerAction;
import p010j$.util.Objects;

/* loaded from: classes3.dex */
public abstract class AbstractGattListenerWriteAction extends WriteAction implements GattListenerAction {
    private final BtLEQueue queue;

    protected abstract boolean onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic);

    public AbstractGattListenerWriteAction(BtLEQueue queue, BluetoothGattCharacteristic characteristic, byte[] value) {
        super(characteristic, value);
        this.queue = queue;
        Objects.requireNonNull(queue, "queue must not be null");
    }

    @Override // id.icapps.savera.service.btle.GattListenerAction
    public GattCallback getGattCallback() {
        return new AbstractGattCallback() { // from class: id.icapps.savera.service.btle.actions.AbstractGattListenerWriteAction.1
            @Override // id.icapps.savera.service.btle.AbstractGattCallback, id.icapps.savera.service.btle.GattCallback
            public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
                return AbstractGattListenerWriteAction.this.onCharacteristicChanged(gatt, characteristic);
            }
        };
    }
}
