package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;

/* loaded from: classes11.dex */
public abstract class AbstractGattCallback implements GattCallback {
    @Override // id.icapps.savera.service.btle.GattCallback
    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onServicesDiscovered(BluetoothGatt gatt) {
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public boolean onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        return false;
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onReadRemoteRssi(BluetoothGatt gatt, int rssi, int status) {
    }

    @Override // id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
    }
}
