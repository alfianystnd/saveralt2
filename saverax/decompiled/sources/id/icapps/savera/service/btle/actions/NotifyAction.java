package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.os.Build;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattDescriptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class NotifyAction extends BtLEAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotifyAction.class);
    protected final boolean enableFlag;
    private boolean hasWrittenDescriptor;

    public NotifyAction(BluetoothGattCharacteristic characteristic, boolean enable) {
        super(characteristic);
        this.hasWrittenDescriptor = false;
        this.enableFlag = enable;
    }

    private boolean writeDescriptor(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, byte[] value) {
        if (gatt == null) {
            LOG.error("gatt == null");
            return false;
        }
        if (descriptor == null) {
            LOG.error("descriptor == null");
            return false;
        }
        String charUuid = descriptor.getCharacteristic().getUuid().toString();
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                int result = gatt.writeDescriptor(descriptor, value);
                if (result != 0) {
                    LOG.error("Writing characteristic {} descriptor failed: {}", charUuid, Integer.valueOf(result));
                    return false;
                }
            } catch (SecurityException ex) {
                LOG.error("SecurityException while writing to characteristic {} descriptor: {}", charUuid, ex.getMessage(), ex);
                return false;
            }
        } else {
            if (!descriptor.setValue(value)) {
                LOG.error("Updating descriptor value on characteristic {} failed", charUuid);
                return false;
            }
            if (!gatt.writeDescriptor(descriptor)) {
                LOG.error("Writing descriptor on characteristic {} failed", charUuid);
                return false;
            }
        }
        LOG.debug("Successfully written characteristic {} descriptor", charUuid);
        return true;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        boolean result = gatt.setCharacteristicNotification(getCharacteristic(), this.enableFlag);
        if (result) {
            BluetoothGattDescriptor clientCharConfigDescriptor = getCharacteristic().getDescriptor(GattDescriptor.UUID_DESCRIPTOR_GATT_CLIENT_CHARACTERISTIC_CONFIGURATION);
            if (clientCharConfigDescriptor != null) {
                int properties = getCharacteristic().getProperties();
                if ((properties & 16) > 0) {
                    LOG.debug("use NOTIFICATION for Characteristic " + getCharacteristic().getUuid());
                    byte[] value = this.enableFlag ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE : BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE;
                    boolean result2 = writeDescriptor(gatt, clientCharConfigDescriptor, value);
                    this.hasWrittenDescriptor = true;
                    return result2;
                }
                if ((properties & 32) > 0) {
                    LOG.debug("use INDICATION for Characteristic " + getCharacteristic().getUuid());
                    byte[] value2 = this.enableFlag ? BluetoothGattDescriptor.ENABLE_INDICATION_VALUE : BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE;
                    boolean result3 = writeDescriptor(gatt, clientCharConfigDescriptor, value2);
                    this.hasWrittenDescriptor = true;
                    return result3;
                }
                LOG.debug("use neither NOTIFICATION nor INDICATION for Characteristic " + getCharacteristic().getUuid());
                this.hasWrittenDescriptor = false;
                return result;
            }
            LOG.warn("Descriptor CLIENT_CHARACTERISTIC_CONFIGURATION for characteristic " + getCharacteristic().getUuid() + " is null");
            this.hasWrittenDescriptor = false;
            return result;
        }
        LOG.error("Unable to enable notifications for " + getCharacteristic().getUuid());
        this.hasWrittenDescriptor = false;
        return result;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return this.hasWrittenDescriptor;
    }
}
