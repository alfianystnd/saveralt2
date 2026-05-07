package id.icapps.savera.service.btle.profiles;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.GattCharacteristic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ValueDecoder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ValueDecoder.class);

    public static int decodeInt(BluetoothGattCharacteristic characteristic) {
        return characteristic.getIntValue(17, 0).intValue();
    }

    public static int decodePercent(BluetoothGattCharacteristic characteristic) {
        int percent = characteristic.getIntValue(17, 0).intValue();
        if (percent > 100 || percent < 0) {
            LOG.warn("Unexpected percent value: " + percent + ": " + GattCharacteristic.toString(characteristic));
            return Math.min(100, Math.max(0, percent));
        }
        return percent;
    }
}
