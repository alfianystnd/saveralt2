package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;

/* loaded from: classes10.dex */
public class SendNotificationRequest extends AbstractSendNotificationRequest {
    NotificationSpec notification;

    public SendNotificationRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected byte getNotificationType() {
        switch (this.notification.type) {
            case GENERIC_PHONE:
                return (byte) 0;
            case GENERIC_SMS:
            case GENERIC_EMAIL:
            default:
                return (byte) 1;
            case WECHAT:
                return (byte) 3;
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
            case TWITTER:
            case LINKEDIN:
            case WHATSAPP:
            case LINE:
            case KAKAO_TALK:
                return (byte) 4;
        }
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected byte getExtendedNotificationType() {
        switch (this.notification.type) {
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                return (byte) 1;
            case TWITTER:
                return (byte) 2;
            case LINKEDIN:
                return (byte) 3;
            case WHATSAPP:
                return (byte) 4;
            case LINE:
                return (byte) 5;
            case KAKAO_TALK:
                return (byte) 6;
            default:
                return (byte) 0;
        }
    }

    public NotificationSpec getNotification() {
        return this.notification;
    }

    public void setNotification(NotificationSpec notification) {
        this.notification = notification;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.AbstractSendNotificationRequest
    protected String getMessage() {
        String message = "";
        if (this.notification.phoneNumber != null && !this.notification.phoneNumber.isEmpty()) {
            message = "" + this.notification.phoneNumber + ": ";
        }
        if (this.notification.sender != null && !this.notification.sender.isEmpty()) {
            message = message + this.notification.sender + " - ";
        } else if (this.notification.title != null && !this.notification.title.isEmpty()) {
            message = message + this.notification.title + " - ";
        } else if (this.notification.subject != null && !this.notification.subject.isEmpty()) {
            message = message + this.notification.subject + " - ";
        }
        if (this.notification.body != null && !this.notification.body.isEmpty()) {
            return message + this.notification.body;
        }
        return message;
    }
}
