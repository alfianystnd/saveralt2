package id.icapps.savera.service.devices.miband;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.common.SimpleNotification;

/* loaded from: classes9.dex */
public class V2NotificationStrategy<T extends AbstractBTLEDeviceSupport> implements NotificationStrategy {
    private final T support;

    public V2NotificationStrategy(T support) {
        this.support = support;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public T getSupport() {
        return this.support;
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendDefaultNotification(TransactionBuilder builder, SimpleNotification simpleNotification, BtLEAction extraAction) {
        VibrationProfile profile = VibrationProfile.getProfile(VibrationProfile.ID_MEDIUM, (short) 3);
        sendCustomNotification(profile, simpleNotification, extraAction, builder);
    }

    protected void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, BtLEAction extraAction, TransactionBuilder builder) {
        BluetoothGattCharacteristic alert = this.support.getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        for (short i = 0; i < vibrationProfile.getRepeat(); i = (short) (i + 1)) {
            int[] onOffSequence = vibrationProfile.getOnOffSequence();
            int j = 0;
            while (j < onOffSequence.length) {
                int on = onOffSequence[j];
                int on2 = Math.min(500, on);
                builder.write(alert, new byte[]{1});
                builder.wait(on2);
                builder.write(alert, new byte[]{0});
                int j2 = j + 1;
                if (j2 < onOffSequence.length) {
                    int off = Math.max(onOffSequence[j2], 25);
                    builder.wait(off);
                }
                if (extraAction != null) {
                    builder.add(extraAction);
                }
                j = j2 + 1;
            }
        }
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int flashTimes, int flashColour, int originalColour, long flashDuration, BtLEAction extraAction, TransactionBuilder builder) {
        sendCustomNotification(vibrationProfile, simpleNotification, extraAction, builder);
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void stopCurrentNotification(TransactionBuilder builder) {
        BluetoothGattCharacteristic alert = this.support.getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        builder.write(alert, new byte[]{0});
    }
}
