package id.icapps.savera.service.devices.miband;

import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.common.SimpleNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class NoNotificationStrategy implements NotificationStrategy {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NoNotificationStrategy.class);

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendDefaultNotification(TransactionBuilder builder, SimpleNotification simpleNotification, BtLEAction extraAction) {
        LOG.info("dummy notification stragegy: default notification");
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int flashTimes, int flashColour, int originalColour, long flashDuration, BtLEAction extraAction, TransactionBuilder builder) {
        LOG.info("dummy notification stragegy: custom notification: " + simpleNotification);
    }

    @Override // id.icapps.savera.service.devices.miband.NotificationStrategy
    public void stopCurrentNotification(TransactionBuilder builder) {
        LOG.info("dummy notification stragegy: stop notification");
    }
}
