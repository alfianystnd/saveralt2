package id.icapps.savera.util.backup;

import java.util.Date;

/* loaded from: classes6.dex */
public class ZipBackupMetadata {
    private final String appId;
    private final int appVersionCode;
    private final String appVersionName;
    private final Date backupDate;
    private final int backupVersion;

    public ZipBackupMetadata(String appId, String appVersionName, int appVersionCode, int backupVersion, Date backupDate) {
        this.appId = appId;
        this.appVersionName = appVersionName;
        this.appVersionCode = appVersionCode;
        this.backupVersion = backupVersion;
        this.backupDate = backupDate;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getAppVersionName() {
        return this.appVersionName;
    }

    public int getAppVersionCode() {
        return this.appVersionCode;
    }

    public int getBackupVersion() {
        return this.backupVersion;
    }

    public Date getBackupDate() {
        return this.backupDate;
    }
}
