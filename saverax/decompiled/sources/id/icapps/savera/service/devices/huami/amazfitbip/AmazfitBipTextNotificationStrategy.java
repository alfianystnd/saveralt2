package id.icapps.savera.service.devices.huami.amazfitbip;

import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertNotificationProfile;
import id.icapps.savera.service.btle.profiles.alertnotification.NewAlert;
import id.icapps.savera.service.btle.profiles.alertnotification.OverflowStrategy;
import id.icapps.savera.service.devices.common.SimpleNotification;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.huami.miband2.Mi2TextNotificationStrategy;

/* loaded from: classes14.dex */
class AmazfitBipTextNotificationStrategy extends Mi2TextNotificationStrategy {
    /* JADX INFO: Access modifiers changed from: package-private */
    public AmazfitBipTextNotificationStrategy(HuamiSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.huami.miband2.Mi2TextNotificationStrategy, id.icapps.savera.service.devices.huami.miband2.Mi2NotificationStrategy, id.icapps.savera.service.devices.miband.V2NotificationStrategy
    protected void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, BtLEAction extraAction, TransactionBuilder builder) {
        if (simpleNotification != null) {
            sendAlert(simpleNotification, builder);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.miband2.Mi2TextNotificationStrategy
    protected void sendAlert(SimpleNotification simpleNotification, TransactionBuilder builder) {
        AlertNotificationProfile<?> profile = new AlertNotificationProfile<>(getSupport());
        profile.setMaxLength(255);
        AlertCategory category = simpleNotification.getAlertCategory();
        switch (simpleNotification.getAlertCategory()) {
            case Email:
            case IncomingCall:
            case SMS:
                break;
            default:
                category = AlertCategory.SMS;
                break;
        }
        NewAlert alert = new NewAlert(category, 1, simpleNotification.getMessage());
        profile.newAlert(builder, alert, OverflowStrategy.TRUNCATE);
    }
}
