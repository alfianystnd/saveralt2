package id.icapps.savera.service.devices.qhybrid.requests.fossil.notification;

/* loaded from: classes8.dex */
public enum NotificationType {
    INCOMING_CALL(1),
    TEXT(2),
    NOTIFICATION(3),
    EMAIL(4),
    CALENDAR(5),
    MISSED_CALL(6),
    DISMISS_NOTIFICATION(7);

    private int type;

    NotificationType(int type) {
        this.type = type;
    }

    public int getType() {
        return this.type;
    }
}
