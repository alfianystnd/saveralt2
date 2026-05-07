package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.Logging;
import id.icapps.savera.service.btle.BtLEAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class WriteAction extends BtLEAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WriteAction.class);
    private final byte[] value;

    public WriteAction(BluetoothGattCharacteristic characteristic, byte[] value) {
        super(characteristic);
        this.value = value;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        BluetoothGattCharacteristic characteristic = getCharacteristic();
        int properties = characteristic.getProperties();
        if ((properties & 8) > 0 || (properties & 4) > 0) {
            return writeValue(gatt, characteristic, this.value);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean writeValue(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, byte[] value) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("writing to characteristic: " + characteristic.getUuid() + ": " + Logging.formatBytes(value));
        }
        if (characteristic.setValue(value)) {
            return gatt.writeCharacteristic(characteristic);
        }
        return false;
    }

    public final byte[] getValue() {
        return this.value;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return true;
    }
}
