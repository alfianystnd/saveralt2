package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import java.io.IOException;
import java.util.UUID;

/* loaded from: classes11.dex */
public abstract class AbstractBTLEOperation<T extends AbstractBTLEDeviceSupport> implements GattCallback, BTLEOperation {
    private final T mSupport;
    private String name;
    protected OperationStatus operationStatus = OperationStatus.INITIAL;

    protected abstract void doPerform() throws IOException;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractBTLEOperation(T support) {
        this.mSupport = support;
    }

    @Override // id.icapps.savera.service.btle.BTLEOperation
    public final void perform() throws IOException {
        this.operationStatus = OperationStatus.STARTED;
        prePerform();
        this.operationStatus = OperationStatus.RUNNING;
        doPerform();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void prePerform() throws IOException {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void operationFinished() throws IOException {
    }

    public TransactionBuilder performInitialized(String taskName) throws IOException {
        TransactionBuilder builder = this.mSupport.performInitialized(taskName);
        builder.setCallback(this);
        return builder;
    }

    public TransactionBuilder createTransactionBuilder(String taskName) {
        TransactionBuilder builder = getSupport().createTransactionBuilder(taskName);
        builder.setCallback(this);
        return builder;
    }

    public void performImmediately(TransactionBuilder builder) throws IOException {
        this.mSupport.performImmediately(builder);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Context getContext() {
        return this.mSupport.getContext();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GBDevice getDevice() {
        return this.mSupport.getDevice();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setName(String name) {
        this.name = name;
    }

    @Override // id.icapps.savera.service.btle.BTLEOperation
    public String getName() {
        if (this.name != null) {
            return this.name;
        }
        String busyTask = getDevice().getBusyTask();
        if (busyTask != null) {
            return busyTask;
        }
        return getClass().getSimpleName();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BluetoothGattCharacteristic getCharacteristic(UUID uuid) {
        return this.mSupport.getCharacteristic(uuid);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BtLEQueue getQueue() {
        return this.mSupport.getQueue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void unsetBusy() {
        if (getDevice().isBusy()) {
            getDevice().unsetBusyTask();
            getDevice().sendDeviceUpdateIntent(getContext());
        }
    }

    public boolean isOperationRunning() {
        return this.operationStatus == OperationStatus.RUNNING;
    }

    public boolean isOperationFinished() {
        return this.operationStatus == OperationStatus.FINISHED;
    }

    public T getSupport() {
        return this.mSupport;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
        this.mSupport.onConnectionStateChange(gatt, status, newState);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onServicesDiscovered(BluetoothGatt gatt) {
        this.mSupport.onServicesDiscovered(gatt);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return this.mSupport.onCharacteristicRead(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return this.mSupport.onCharacteristicWrite(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return this.mSupport.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        return this.mSupport.onDescriptorRead(gatt, descriptor, status);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        return this.mSupport.onDescriptorWrite(gatt, descriptor, status);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onReadRemoteRssi(BluetoothGatt gatt, int rssi, int status) {
        this.mSupport.onReadRemoteRssi(gatt, rssi, status);
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        this.mSupport.onMtuChanged(gatt, mtu, status);
    }
}
