package id.icapps.savera.service.btle.profiles.alertnotification;

/* loaded from: classes4.dex */
public class NewAlert {
    private final AlertCategory category;
    private byte customIcon;
    private final String message;
    private final int numAlerts;

    public NewAlert(AlertCategory category, int numAlerts, String message) {
        this.customIcon = (byte) -1;
        this.category = category;
        this.numAlerts = numAlerts;
        this.message = message;
    }

    public NewAlert(AlertCategory category, int numAlerts, String message, byte customIcon) {
        this.customIcon = (byte) -1;
        this.category = category;
        this.numAlerts = numAlerts;
        this.message = message;
        this.customIcon = customIcon;
    }

    public AlertCategory getCategory() {
        return this.category;
    }

    public int getNumAlerts() {
        return this.numAlerts;
    }

    public String getMessage() {
        return this.message;
    }

    public byte getCustomIcon() {
        return this.customIcon;
    }
}
