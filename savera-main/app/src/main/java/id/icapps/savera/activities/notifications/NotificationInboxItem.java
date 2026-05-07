package id.icapps.savera.activities.notifications;

public class NotificationInboxItem {
    public long id;
    public String title = "";
    public String message = "";
    public String htmlContent = "";
    public String kind = "";
    public int status = 0;
    public String createdAt = "";

    public boolean isUnread() {
        return status == 0;
    }
}
