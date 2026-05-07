package id.icapps.savera.service.devices.lefun.requests;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.lefun.LefunConstants;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;

/* loaded from: classes10.dex */
public abstract class MultiFetchRequest extends Request {
    protected int lastRecord;
    protected int totalRecords;

    protected abstract String getOperationName();

    /* JADX INFO: Access modifiers changed from: protected */
    public MultiFetchRequest(LefunDeviceSupport support) {
        super(support, null);
        this.lastRecord = 0;
        this.totalRecords = -1;
        this.removeAfterHandling = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        this.builder = performInitialized(getClass().getSimpleName());
        if (getDevice().isBusy()) {
            throw new IllegalStateException("Device is busy");
        }
        this.builder.add(new SetDeviceBusyAction(getDevice(), getOperationName(), getContext()));
        this.builder.wait(1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        if (this.lastRecord == this.totalRecords) {
            this.removeAfterHandling = true;
        }
        try {
            super.operationFinished();
            TransactionBuilder builder = performInitialized("Finishing operation");
            builder.setCallback(null);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to reset callback", 0, 3, e);
        }
        unsetBusy();
        this.operationStatus = OperationStatus.FINISHED;
        getSupport().runNextQueuedRequest();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (characteristic.getUuid().equals(LefunConstants.UUID_CHARACTERISTIC_LEFUN_NOTIFY)) {
            byte[] data = characteristic.getValue();
            if (data.length >= 4 && data[0] == 90) {
                try {
                    handleResponse(data);
                    return true;
                } catch (IllegalArgumentException e) {
                    log("Failed to handle response");
                    operationFinished();
                }
            }
            getSupport().logMessageContent(data);
            log("Invalid response received");
            return false;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public boolean isSelfQueue() {
        return true;
    }
}
