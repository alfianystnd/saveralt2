package id.icapps.savera.util.backup;

import android.content.Context;
import android.os.Handler;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import id.icapps.savera.util.gson.GsonUtcDateAdapter;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes6.dex */
public abstract class AbstractZipBackupJob implements Runnable {
    public static final String DATABASE_FILENAME = "database/Gadgetbridge";
    public static final String EXTERNAL_FILES_FOLDER = "files";
    protected static final Gson GSON = new GsonBuilder().registerTypeAdapter(Date.class, new GsonUtcDateAdapter()).setPrettyPrinting().serializeNulls().create();
    public static final String METADATA_FILENAME = "saverawatch.json";
    public static final String PREFS_DEVICE_FILENAME = "preferences/device_%s.json";
    public static final String PREFS_GLOBAL_FILENAME = "preferences/global.json";
    public static final int VERSION = 1;
    private final AtomicBoolean aborted = new AtomicBoolean(false);
    private long lastProgressUpdateMessage;
    private long lastProgressUpdateTs;
    private final ZipBackupCallback mCallback;
    private final Context mContext;
    private final Handler mHandler;

    public AbstractZipBackupJob(Context context, ZipBackupCallback callback) {
        this.mContext = context;
        this.mHandler = new Handler(context.getMainLooper());
        this.mCallback = callback;
    }

    public Context getContext() {
        return this.mContext;
    }

    public void abort() {
        this.aborted.set(true);
    }

    public boolean isAborted() {
        return this.aborted.get();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updateProgress(final int percentage, final int message, final Object... formatArgs) {
        long now = System.currentTimeMillis();
        if (percentage != 100 && now - this.lastProgressUpdateTs < 1000 && this.lastProgressUpdateMessage == message) {
            return;
        }
        this.lastProgressUpdateTs = now;
        this.lastProgressUpdateMessage = message;
        this.mHandler.post(new Runnable() { // from class: id.icapps.savera.util.backup.AbstractZipBackupJob$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AbstractZipBackupJob.this.m721x65d87ea9(percentage, message, formatArgs);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateProgress$0$id-icapps-savera-util-backup-AbstractZipBackupJob, reason: not valid java name */
    public /* synthetic */ void m721x65d87ea9(int percentage, int message, Object[] formatArgs) {
        this.mCallback.onProgress(percentage, getContext().getString(message, formatArgs));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onSuccess$1$id-icapps-savera-util-backup-AbstractZipBackupJob, reason: not valid java name */
    public /* synthetic */ void m720x5b25be5e(String warnings) {
        this.mCallback.onSuccess(warnings);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onSuccess(final String warnings) {
        this.mHandler.post(new Runnable() { // from class: id.icapps.savera.util.backup.AbstractZipBackupJob$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                AbstractZipBackupJob.this.m720x5b25be5e(warnings);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onFailure$2$id-icapps-savera-util-backup-AbstractZipBackupJob, reason: not valid java name */
    public /* synthetic */ void m719x7144e826(String errorMessage) {
        this.mCallback.onFailure(errorMessage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onFailure(final String errorMessage) {
        this.mHandler.post(new Runnable() { // from class: id.icapps.savera.util.backup.AbstractZipBackupJob$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                AbstractZipBackupJob.this.m719x7144e826(errorMessage);
            }
        });
    }
}
