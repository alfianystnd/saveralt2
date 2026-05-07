package id.icapps.savera.service.btle.profiles.alertnotification;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.AbstractBleProfile;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class AlertNotificationProfile<T extends AbstractBTLEDeviceSupport> extends AbstractBleProfile<T> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AlertNotificationProfile.class);
    private int maxLength;

    public AlertNotificationProfile(T support) {
        super(support);
        this.maxLength = 18;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public void configure(TransactionBuilder builder, AlertNotificationControl control) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_NOTIFICATION_CONTROL_POINT);
        if (characteristic != null) {
            builder.write(characteristic, control.getControlMessage());
        }
    }

    public void updateAlertLevel(TransactionBuilder builder, AlertLevel level) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        if (characteristic != null) {
            builder.write(characteristic, new byte[]{BLETypeConversions.fromUint8(level.getId())});
        }
    }

    public void newAlert(TransactionBuilder builder, NewAlert alert, OverflowStrategy strategy) {
        BluetoothGattCharacteristic characteristic = getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_NEW_ALERT);
        if (characteristic != null) {
            String message = StringUtils.ensureNotNull(alert.getMessage());
            if (message.length() > this.maxLength && strategy == OverflowStrategy.TRUNCATE) {
                message = StringUtils.truncate(message, this.maxLength);
            }
            int numChunks = message.length() / this.maxLength;
            if (message.length() % this.maxLength > 0) {
                numChunks++;
            }
            boolean hasAlerted = false;
            for (int i = 0; i < numChunks; i++) {
                try {
                    int offset = this.maxLength * i;
                    int restLength = message.length() - offset;
                    message = message.substring(offset, Math.min(this.maxLength, restLength) + offset);
                    if (hasAlerted && message.length() == 0) {
                        break;
                    }
                    builder.write(characteristic, getAlertMessage(alert, message, 1));
                    hasAlerted = true;
                } catch (IOException e) {
                    LOG.error("Error writing alert message to ByteArrayOutputStream");
                    return;
                }
            }
            if (!hasAlerted) {
                builder.write(characteristic, getAlertMessage(alert, "", 1));
                return;
            }
            return;
        }
        LOG.warn("NEW_ALERT characteristic not available");
    }

    public void newAlert(TransactionBuilder builder, NewAlert alert) {
        newAlert(builder, alert, OverflowStrategy.TRUNCATE);
    }

    protected byte[] getAlertMessage(NewAlert alert, String message, int chunk) throws IOException {
        ByteArrayOutputStream stream = new ByteArrayOutputStream(100);
        stream.write(BLETypeConversions.fromUint8(alert.getCategory().getId()));
        stream.write(BLETypeConversions.fromUint8(alert.getNumAlerts()));
        if (alert.getCategory() == AlertCategory.CustomHuami) {
            stream.write(BLETypeConversions.fromUint8(alert.getCustomIcon()));
        }
        if (message.length() > 0) {
            stream.write(BLETypeConversions.toUtf8s(message));
        }
        return stream.toByteArray();
    }
}
