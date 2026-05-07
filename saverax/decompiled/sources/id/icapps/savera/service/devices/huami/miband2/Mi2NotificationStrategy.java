package id.icapps.savera.service.devices.huami.miband2;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.devices.common.SimpleNotification;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.miband.V2NotificationStrategy;

/* loaded from: classes3.dex */
public class Mi2NotificationStrategy extends V2NotificationStrategy<HuamiSupport> {
    private final BluetoothGattCharacteristic alertLevelCharacteristic;

    public Mi2NotificationStrategy(HuamiSupport support) {
        super(support);
        this.alertLevelCharacteristic = support.getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.V2NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, BtLEAction extraAction, TransactionBuilder builder) {
        startNotify(builder, vibrationProfile.getAlertLevel(), simpleNotification);
        BluetoothGattCharacteristic alert = getSupport().getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_ALERT_LEVEL);
        byte repeat = (byte) (vibrationProfile.getRepeat() * (vibrationProfile.getOnOffSequence().length / 2));
        int waitDuration = 0;
        if (repeat > 0) {
            short vibration = (short) vibrationProfile.getOnOffSequence()[0];
            short pause = (short) vibrationProfile.getOnOffSequence()[1];
            waitDuration = (vibration + pause) * repeat;
            builder.write(alert, new byte[]{-1, (byte) (vibration & 255), (byte) ((vibration >> 8) & 255), (byte) (pause & 255), (byte) ((pause >> 8) & 255), repeat});
        }
        if (simpleNotification == null || simpleNotification.getAlertCategory() != AlertCategory.IncomingCall) {
            builder.wait(Math.max(waitDuration, 4000));
        }
        if (extraAction != null) {
            builder.add(extraAction);
        }
    }

    protected void startNotify(TransactionBuilder builder, int alertLevel, SimpleNotification simpleNotification) {
        builder.write(this.alertLevelCharacteristic, new byte[]{(byte) alertLevel});
    }

    protected void stopNotify(TransactionBuilder builder) {
        builder.write(this.alertLevelCharacteristic, new byte[]{0});
    }

    @Override // id.icapps.savera.service.devices.miband.V2NotificationStrategy, id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int flashTimes, int flashColour, int originalColour, long flashDuration, BtLEAction extraAction, TransactionBuilder builder) {
        sendCustomNotification(vibrationProfile, simpleNotification, extraAction, builder);
    }
}
