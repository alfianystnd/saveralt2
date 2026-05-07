package id.icapps.savera.service.devices.miband;

import id.icapps.savera.devices.miband.VibrationProfile;
import id.icapps.savera.service.btle.BtLEAction;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.common.SimpleNotification;

/* loaded from: classes9.dex */
public interface NotificationStrategy {
    void sendCustomNotification(VibrationProfile vibrationProfile, SimpleNotification simpleNotification, int i, int i2, int i3, long j, BtLEAction btLEAction, TransactionBuilder transactionBuilder);

    void sendDefaultNotification(TransactionBuilder transactionBuilder, SimpleNotification simpleNotification, BtLEAction btLEAction);

    void stopCurrentNotification(TransactionBuilder transactionBuilder);
}
