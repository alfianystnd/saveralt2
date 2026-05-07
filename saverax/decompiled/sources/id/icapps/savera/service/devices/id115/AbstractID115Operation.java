package id.icapps.savera.service.devices.id115;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.id115.ID115Constants;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.UUID;

/* loaded from: classes5.dex */
public abstract class AbstractID115Operation extends AbstractBTLEOperation<ID115Support> {
    protected BluetoothGattCharacteristic controlCharacteristic;
    protected BluetoothGattCharacteristic notifyCharacteristic;

    abstract void handleResponse(byte[] bArr);

    abstract boolean isHealthOperation();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractID115Operation(ID115Support support) {
        super(support);
        if (isHealthOperation()) {
            this.controlCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_WRITE_HEALTH);
            this.notifyCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_NOTIFY_HEALTH);
        } else {
            this.controlCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_WRITE_NORMAL);
            this.notifyCharacteristic = getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_NOTIFY_NORMAL);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("AbstractID115Operation starting...");
        TransactionBuilder builder = performInitialized("disabling some notifications");
        enableNotifications(builder, true);
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        this.operationStatus = OperationStatus.FINISHED;
        if (getDevice() != null && getDevice().isConnected()) {
            unsetBusy();
            try {
                TransactionBuilder builder = performInitialized("reenabling disabled notifications");
                enableNotifications(builder, false);
                builder.setCallback(null);
                builder.queue(getQueue());
            } catch (IOException ex) {
                C2505GB.toast(getContext(), "Error enabling ID115 notifications, you may need to connect and disconnect", 1, 3, ex);
            }
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (this.notifyCharacteristic.getUuid().equals(characteristicUUID)) {
            handleResponse(characteristic.getValue());
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    void enableNotifications(TransactionBuilder builder, boolean enable) {
        if (isHealthOperation()) {
            builder.notify(getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_NOTIFY_HEALTH), enable);
        } else {
            builder.notify(getCharacteristic(ID115Constants.UUID_CHARACTERISTIC_NOTIFY_NORMAL), enable);
        }
    }
}
