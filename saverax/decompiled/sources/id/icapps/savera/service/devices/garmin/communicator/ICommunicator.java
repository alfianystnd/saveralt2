package id.icapps.savera.service.devices.garmin.communicator;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;

/* loaded from: classes5.dex */
public interface ICommunicator {

    /* loaded from: classes5.dex */
    public interface Callback {
        void onMessage(byte[] bArr);
    }

    void initializeDevice(TransactionBuilder transactionBuilder);

    boolean onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic);

    void onEnableRealtimeHeartRateMeasurement(boolean z);

    void onEnableRealtimeSteps(boolean z);

    void onHeartRateTest();

    void onMtuChanged(int i);

    void sendMessage(String str, byte[] bArr);
}
