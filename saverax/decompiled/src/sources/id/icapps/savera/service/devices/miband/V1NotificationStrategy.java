package id.icapps.savera.service.devices.miband;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.common.SimpleNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class V1NotificationStrategy implements NotificationStrategy {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) V1NotificationStrategy.class);
    static final byte[] startVibrate = {8, 1};
    static final byte[] stopVibrate = {19};
    private final AbstractBTLEDeviceSupport support;

    public V1NotificationStrategy(AbstractBTLEDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendDefaultNotification(TransactionBuilder builder, SimpleNotification simpleNotification, BtLEAction extraAction) {
        BluetoothGattCharacteristic characteristic = this.support.getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        builder.write(characteristic, getDefaultNotification());
        builder.add(extraAction);
    }

    private byte[] getDefaultNotification() {
        return getNotification(250L, 1, 1, -1, -1, 250L);
    }

    private byte[] getNotification(long vibrateDuration, int vibrateTimes, int flashTimes, int flashColour, int originalColour, long flashDuration) {
        byte[] vibrate = startVibrate;
        return vibrate;
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int flashTimes, int flashColour, int originalColour, long flashDuration, BtLEAction extraAction, TransactionBuilder builder) {
        BluetoothGattCharacteristic controlPoint = this.support.getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        for (short i = 0; i < vibrationProfile.getRepeat(); i = (short) (i + 1)) {
            int[] onOffSequence = vibrationProfile.getOnOffSequence();
            int j = 0;
            while (j < onOffSequence.length) {
                int on = onOffSequence[j];
                int on2 = Math.min(500, on);
                builder.write(controlPoint, startVibrate);
                builder.wait(on2);
                builder.write(controlPoint, stopVibrate);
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
    public void stopCurrentNotification(TransactionBuilder builder) {
        BluetoothGattCharacteristic controlPoint = this.support.getCharacteristic(MiBandService.UUID_CHARACTERISTIC_CONTROL_POINT);
        builder.write(controlPoint, stopVibrate);
    }
}
