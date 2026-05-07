package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public enum Command {
    EnableNewIncomingAlertNotification(0),
    EnableUnreadCategoryStatusNotification(1),
    DisableNewIncomingAlertNotification(2),
    DisbleUnreadCategoryStatusNotification(3),
    NotifyNewIncomingAlertImmediately(4),
    NotifyUnreadCategoryStatusImmediately(5);


    /* renamed from: id, reason: collision with root package name */
    private final int f199id;

    Command(int id2) {
        this.f199id = id2;
    }

    public int getId() {
        return this.f199id;
    }
}
