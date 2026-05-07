package id.icapps.savera.service.devices.common;

import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.profiles.alertnotification.AlertCategory;

/* loaded from: classes9.dex */
public class SimpleNotification {
    private final AlertCategory alertCategory;
    private final String message;
    private final NotificationType notificationType;

    public SimpleNotification(String message, AlertCategory alertCategory, NotificationType notificationType) {
        this.message = message;
        this.alertCategory = alertCategory;
        this.notificationType = notificationType;
    }

    public AlertCategory getAlertCategory() {
        return this.alertCategory;
    }

    public NotificationType getNotificationType() {
        return this.notificationType;
    }

    public String getMessage() {
        return this.message;
    }
}
