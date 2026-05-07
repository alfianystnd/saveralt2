package id.icapps.savera.service.devices.garmin.communicator.p005v1;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.garmin.GarminSupport;
import id.icapps.savera.service.devices.garmin.communicator.ICommunicator;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CommunicatorV1 implements ICommunicator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CommunicatorV1.class);
    public static final UUID UUID_SERVICE_GARMIN_GFDI = UUID.fromString("6A4E2401-667B-11E3-949A-0800200C9A66");
    private final GarminSupport mSupport;

    public CommunicatorV1(GarminSupport garminSupport) {
        this.mSupport = garminSupport;
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onMtuChanged(int mtu) {
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void initializeDevice(TransactionBuilder builder) {
        LOG.error("Initialization is not implemented for V1");
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void sendMessage(String taskName, byte[] message) {
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return false;
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onHeartRateTest() {
        LOG.error("onHeartRateTest is not implemented for V1");
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        LOG.error("onEnableRealtimeHeartRateMeasurement is not implemented for V1");
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onEnableRealtimeSteps(boolean enable) {
        LOG.error("onEnableRealtimeSteps is not implemented for V1");
    }
}
