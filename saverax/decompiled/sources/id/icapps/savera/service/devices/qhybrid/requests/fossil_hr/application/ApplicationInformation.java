package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.application;

/* loaded from: classes5.dex */
public class ApplicationInformation implements Comparable<ApplicationInformation> {
    String appName;
    byte fileHandle;
    int hash;
    String version;

    public ApplicationInformation(String appName, String version, int hash, byte fileHandle) {
        this.appName = appName;
        this.version = version;
        this.hash = hash;
        this.fileHandle = fileHandle;
    }

    public String getAppName() {
        return this.appName;
    }

    public String getAppVersion() {
        return this.version;
    }

    public byte getFileHandle() {
        return this.fileHandle;
    }

    @Override // java.lang.Comparable
    public int compareTo(ApplicationInformation o) {
        return this.appName.toLowerCase().compareTo(o.getAppName().toLowerCase());
    }
}
