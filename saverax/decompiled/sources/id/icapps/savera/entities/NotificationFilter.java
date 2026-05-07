package id.icapps.savera.entities;

/* loaded from: classes9.dex */
public class NotificationFilter {
    private String appIdentifier;

    /* renamed from: id */
    private Long f595id;
    private int notificationFilterMode;
    private int notificationFilterSubMode;

    public NotificationFilter() {
    }

    public NotificationFilter(Long id2) {
        this.f595id = id2;
    }

    public NotificationFilter(String appIdentifier, Long id2, int notificationFilterMode, int notificationFilterSubMode) {
        this.appIdentifier = appIdentifier;
        this.f595id = id2;
        this.notificationFilterMode = notificationFilterMode;
        this.notificationFilterSubMode = notificationFilterSubMode;
    }

    public String getAppIdentifier() {
        return this.appIdentifier;
    }

    public void setAppIdentifier(String appIdentifier) {
        this.appIdentifier = appIdentifier;
    }

    public Long getId() {
        return this.f595id;
    }

    public void setId(Long id2) {
        this.f595id = id2;
    }

    public int getNotificationFilterMode() {
        return this.notificationFilterMode;
    }

    public void setNotificationFilterMode(int notificationFilterMode) {
        this.notificationFilterMode = notificationFilterMode;
    }

    public int getNotificationFilterSubMode() {
        return this.notificationFilterSubMode;
    }

    public void setNotificationFilterSubMode(int notificationFilterSubMode) {
        this.notificationFilterSubMode = notificationFilterSubMode;
    }
}
