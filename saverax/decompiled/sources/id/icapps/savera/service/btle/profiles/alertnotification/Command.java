package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public enum Command {
    EnableNewIncomingAlertNotification(0),
    EnableUnreadCategoryStatusNotification(1),
    DisableNewIncomingAlertNotification(2),
    DisbleUnreadCategoryStatusNotification(3),
    NotifyNewIncomingAlertImmediately(4),
    NotifyUnreadCategoryStatusImmediately(5);


    /* renamed from: id */
    private final int f646id;

    Command(int id2) {
        this.f646id = id2;
    }

    public int getId() {
        return this.f646id;
    }
}
