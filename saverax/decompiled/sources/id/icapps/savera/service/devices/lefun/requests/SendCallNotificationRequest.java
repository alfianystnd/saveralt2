package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.model.CallSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;

/* loaded from: classes10.dex */
public class SendCallNotificationRequest extends AbstractSendNotificationRequest {
    private CallSpec callNotification;

    public SendCallNotificationRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    public CallSpec getCallNotification() {
        return this.callNotification;
    }

    public void setCallNotification(CallSpec callNotification) {
        this.callNotification = callNotification;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected String getMessage() {
        String message = "";
        if (this.callNotification.number != null && !this.callNotification.number.isEmpty()) {
            message = this.callNotification.number;
        }
        if (this.callNotification.name != null && !this.callNotification.name.isEmpty()) {
            if (message.length() > 0) {
                message = message + " - ";
            }
            return message + this.callNotification.name;
        }
        return message;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected byte getNotificationType() {
        return (byte) 0;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected byte getExtendedNotificationType() {
        return (byte) 0;
    }
}
