package id.icapps.savera.service.devices.huami.miband2;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertNotificationProfile;
import id.icapps.savera.service.btle.profiles.alertnotification.NewAlert;
import id.icapps.savera.service.btle.profiles.alertnotification.OverflowStrategy;
import id.icapps.savera.service.devices.common.SimpleNotification;
import id.icapps.savera.service.devices.huami.HuamiIcon;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.StringUtils;

/* loaded from: classes3.dex */
public class Mi2TextNotificationStrategy extends Mi2NotificationStrategy {
    private final BluetoothGattCharacteristic newAlertCharacteristic;

    public Mi2TextNotificationStrategy(HuamiSupport support) {
        super(support);
        this.newAlertCharacteristic = support.getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_NEW_ALERT);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband2.Mi2NotificationStrategy, id.icapps.savera.service.devices.miband.V2NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, BtLEAction extraAction, TransactionBuilder builder) {
        if (simpleNotification != null && simpleNotification.getAlertCategory() == AlertCategory.IncomingCall) {
            sendAlert(simpleNotification, builder);
            return;
        }
        super.sendCustomNotification(vibrationProfile, simpleNotification, extraAction, builder);
        if (simpleNotification != null && !StringUtils.isEmpty(simpleNotification.getMessage())) {
            sendAlert(simpleNotification, builder);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.miband2.Mi2NotificationStrategy
    protected void startNotify(TransactionBuilder builder, int alertLevel, SimpleNotification simpleNotification) {
        builder.write(this.newAlertCharacteristic, getNotifyMessage(simpleNotification));
    }

    protected byte[] getNotifyMessage(SimpleNotification simpleNotification) {
        if (simpleNotification == null || simpleNotification.getNotificationType() == null || simpleNotification.getAlertCategory() == AlertCategory.SMS) {
            return new byte[]{BLETypeConversions.fromUint8(AlertCategory.SMS.getId()), BLETypeConversions.fromUint8(1)};
        }
        byte customIconId = HuamiIcon.mapToIconId(simpleNotification.getNotificationType());
        return customIconId == 34 ? new byte[]{BLETypeConversions.fromUint8(AlertCategory.Email.getId()), BLETypeConversions.fromUint8(1)} : new byte[]{BLETypeConversions.fromUint8(AlertCategory.CustomHuami.getId()), BLETypeConversions.fromUint8(1), customIconId};
    }

    protected void sendAlert(SimpleNotification simpleNotification, TransactionBuilder builder) {
        AlertNotificationProfile<?> profile = new AlertNotificationProfile<>(getSupport());
        AlertCategory category = AlertCategory.SMS;
        if (simpleNotification.getAlertCategory() == AlertCategory.IncomingCall) {
            category = simpleNotification.getAlertCategory();
        }
        NewAlert alert = new NewAlert(category, 1, simpleNotification.getMessage());
        profile.newAlert(builder, alert, OverflowStrategy.MAKE_MULTIPLE);
    }

    @Override // id.icapps.savera.service.devices.miband.V2NotificationStrategy, id.icapps.savera.service.devices.miband.NotificationStrategy
    public void stopCurrentNotification(TransactionBuilder builder) {
        BluetoothGattCharacteristic alert = getSupport().getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_NEW_ALERT);
        builder.write(alert, new byte[]{(byte) AlertCategory.IncomingCall.getId(), 0});
    }
}
