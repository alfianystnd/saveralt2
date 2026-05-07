package id.icapps.savera.activities.notifications;

public class NotificationInboxItem {
    public long id;
    public String title = "";
    public String message = "";
    public String htmlContent = "";
    public String kind = "";
    public int status = 0;
    public String createdAt = "";
    public String nrp = "";
    public String jamIn = "";
    public String jamOut = "";

    public boolean isUnread() {
        return status == 0;
    }

    public boolean hasCompactAttendanceFields() {
        return !isBlank(nrp) || !isBlank(jamIn) || !isBlank(jamOut);
    }

    private boolean isBlank(final String value) {
        return value == null || value.trim().isEmpty();
    }
}
