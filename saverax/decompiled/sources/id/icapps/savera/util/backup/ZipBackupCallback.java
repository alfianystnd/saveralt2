package id.icapps.savera.util.backup;

/* loaded from: classes6.dex */
public interface ZipBackupCallback {
    void onFailure(String str);

    void onProgress(int i, String str);

    void onSuccess(String str);
}
