package id.icapps.savera.service.devices.watch9.operations;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.watch9.Watch9Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.watch9.Watch9DeviceSupport;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class InitOperation extends AbstractBTLEOperation<Watch9DeviceSupport> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) InitOperation.class);
    private final TransactionBuilder builder;
    private final BluetoothGattCharacteristic cmdCharacteristic;
    private final boolean needsAuth;

    public InitOperation(boolean needsAuth, Watch9DeviceSupport support, TransactionBuilder builder) {
        super(support);
        this.cmdCharacteristic = getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE);
        this.needsAuth = needsAuth;
        this.builder = builder;
        builder.setCallback(this);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        this.builder.notify(this.cmdCharacteristic, true);
        if (this.needsAuth) {
            this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
            getSupport().authorizationRequest(this.builder, this.needsAuth);
        } else {
            this.builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
            getSupport().initialize(this.builder);
            getSupport().performImmediately(this.builder);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        byte[] value;
        UUID characteristicUUID = characteristic.getUuid();
        if (Watch9Constants.UUID_CHARACTERISTIC_WRITE.equals(characteristicUUID) && this.needsAuth) {
            try {
                value = characteristic.getValue();
                getSupport().logMessageContent(value);
            } catch (Exception e) {
                C2505GB.toast(getContext(), "Error authenticating Watch 9", 1, 3, e);
            }
            if (ArrayUtils.equals(value, Watch9Constants.RESP_AUTHORIZATION_TASK, 5) && value[8] == 1) {
                TransactionBuilder builder = getSupport().createTransactionBuilder("authInit");
                builder.setCallback(this);
                builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
                getSupport().initialize(builder).performImmediately(builder);
                return true;
            }
            return super.onCharacteristicChanged(gatt, characteristic);
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        return super.onCharacteristicChanged(gatt, characteristic);
    }
}
