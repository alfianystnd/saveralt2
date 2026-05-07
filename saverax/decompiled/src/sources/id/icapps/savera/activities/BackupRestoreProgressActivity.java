package id.icapps.savera.activities;

import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.documentfile.provider.DocumentFile;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.BackupRestoreProgressActivity;
import id.icapps.savera.util.backup.AbstractZipBackupJob;
import id.icapps.savera.util.backup.ZipBackupCallback;
import id.icapps.savera.util.backup.ZipBackupExportJob;
import id.icapps.savera.util.backup.ZipBackupImportJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class BackupRestoreProgressActivity extends AbstractGBActivity {
    public static final String EXTRA_ACTION = "action";
    public static final String EXTRA_URI = "uri";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BackupRestoreProgressActivity.class);
    private String action;
    private boolean jobFinished = false;
    private Thread mThread;
    private AbstractZipBackupJob mZipBackupJob;
    private Uri uri;

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        char c;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup_restore_progress);
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            LOG.error("No extras");
            finish();
            return;
        }
        this.uri = (Uri) extras.getParcelable("uri");
        if (this.uri == null) {
            LOG.error("No uri");
            finish();
            return;
        }
        this.action = extras.getString(EXTRA_ACTION);
        if (this.action == null) {
            LOG.error("No action");
            finish();
            return;
        }
        TextView backupRestoreHint = (TextView) findViewById(R.id.backupRestoreHint);
        ProgressBar backupRestoreProgressBar = (ProgressBar) findViewById(R.id.backupRestoreProgressBar);
        TextView backupRestoreProgressText = (TextView) findViewById(R.id.backupRestoreProgressText);
        TextView backupRestoreProgressPercentage = (TextView) findViewById(R.id.backupRestoreProgressPercentage);
        ZipBackupCallback zipBackupCallback = new AnonymousClass1(backupRestoreProgressBar, backupRestoreProgressText, backupRestoreProgressPercentage, backupRestoreHint);
        String str = this.action;
        boolean z = true;
        switch (str.hashCode()) {
            case -1289153612:
                if (str.equals("export")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -1184795739:
                if (str.equals("import")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                backupRestoreHint.setText(getString(R.string.backup_restore_do_not_exit, new Object[]{getString(R.string.backup_restore_importing)}));
                this.mZipBackupJob = new ZipBackupImportJob(GBApplication.getContext(), zipBackupCallback, this.uri);
                break;
            case 1:
                backupRestoreHint.setText(getString(R.string.backup_restore_do_not_exit, new Object[]{getString(R.string.backup_restore_exporting)}));
                this.mZipBackupJob = new ZipBackupExportJob(GBApplication.getContext(), zipBackupCallback, this.uri);
                break;
            default:
                LOG.error("Unknown action {}", this.action);
                finish();
                return;
        }
        this.mThread = new Thread(this.mZipBackupJob, "gb-backup-restore");
        this.mThread.start();
        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(z) { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity.2
            @Override // androidx.activity.OnBackPressedCallback
            public void handleOnBackPressed() {
                BackupRestoreProgressActivity.this.confirmExit();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.activities.BackupRestoreProgressActivity$1, reason: invalid class name */
    /* loaded from: classes5.dex */
    public class AnonymousClass1 implements ZipBackupCallback {
        final /* synthetic */ TextView val$backupRestoreHint;
        final /* synthetic */ ProgressBar val$backupRestoreProgressBar;
        final /* synthetic */ TextView val$backupRestoreProgressPercentage;
        final /* synthetic */ TextView val$backupRestoreProgressText;

        AnonymousClass1(ProgressBar progressBar, TextView textView, TextView textView2, TextView textView3) {
            this.val$backupRestoreProgressBar = progressBar;
            this.val$backupRestoreProgressText = textView;
            this.val$backupRestoreProgressPercentage = textView2;
            this.val$backupRestoreHint = textView3;
        }

        @Override // id.icapps.savera.util.backup.ZipBackupCallback
        public void onProgress(int progress, String message) {
            this.val$backupRestoreProgressBar.setIndeterminate(progress == 0);
            this.val$backupRestoreProgressBar.setProgress(progress);
            this.val$backupRestoreProgressText.setText(message);
            this.val$backupRestoreProgressPercentage.setText(BackupRestoreProgressActivity.this.getString(R.string.battery_percentage_str, new Object[]{String.valueOf(progress)}));
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // id.icapps.savera.util.backup.ZipBackupCallback
        public void onSuccess(String warnings) {
            char c;
            BackupRestoreProgressActivity.this.jobFinished = true;
            this.val$backupRestoreHint.setVisibility(8);
            this.val$backupRestoreProgressBar.setProgress(100);
            this.val$backupRestoreProgressPercentage.setText(BackupRestoreProgressActivity.this.getString(R.string.battery_percentage_str, new Object[]{"100"}));
            String str = BackupRestoreProgressActivity.this.action;
            switch (str.hashCode()) {
                case -1289153612:
                    if (str.equals("export")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -1184795739:
                    if (str.equals("import")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    this.val$backupRestoreProgressText.setText(R.string.backup_restore_import_complete);
                    StringBuilder message = new StringBuilder();
                    message.append(BackupRestoreProgressActivity.this.getString(R.string.backup_restore_restart_summary, new Object[]{BackupRestoreProgressActivity.this.getString(R.string.app_name)}));
                    if (warnings != null) {
                        message.append("\n\n").append(warnings);
                    }
                    new MaterialAlertDialogBuilder(BackupRestoreProgressActivity.this).setCancelable(false).setIcon(R.drawable.ic_sync).setTitle(R.string.backup_restore_restart_title).setMessage((CharSequence) message.toString()).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$1$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnCancelListener
                        public final void onCancel(DialogInterface dialogInterface) {
                            BackupRestoreProgressActivity.AnonymousClass1.this.m449x7a736916(dialogInterface);
                        }
                    }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$1$$ExternalSyntheticLambda1
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            BackupRestoreProgressActivity.AnonymousClass1.this.m450x34e90997(dialogInterface, i);
                        }
                    }).show();
                    return;
                case 1:
                    this.val$backupRestoreProgressText.setText(R.string.backup_restore_export_complete);
                    return;
                default:
                    return;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onSuccess$0$id-icapps-savera-activities-BackupRestoreProgressActivity$1, reason: not valid java name */
        public /* synthetic */ void m449x7a736916(DialogInterface dialog) {
            BackupRestoreProgressActivity.this.finish();
            GBApplication.restart();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onSuccess$1$id-icapps-savera-activities-BackupRestoreProgressActivity$1, reason: not valid java name */
        public /* synthetic */ void m450x34e90997(DialogInterface dialog, int which) {
            BackupRestoreProgressActivity.this.finish();
            GBApplication.restart();
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code restructure failed: missing block: B:19:0x0024, code lost:
        
            if (r0.equals("export") != false) goto L12;
         */
        @Override // id.icapps.savera.util.backup.ZipBackupCallback
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public void onFailure(java.lang.String r5) {
            /*
                r4 = this;
                id.icapps.savera.activities.BackupRestoreProgressActivity r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.this
                r1 = 1
                id.icapps.savera.activities.BackupRestoreProgressActivity.access$002(r0, r1)
                id.icapps.savera.activities.BackupRestoreProgressActivity r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.this
                java.lang.String r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.access$100(r0)
                int r2 = r0.hashCode()
                java.lang.String r3 = "export"
                switch(r2) {
                    case -1289153612: goto L20;
                    case -1184795739: goto L16;
                    default: goto L15;
                }
            L15:
                goto L27
            L16:
                java.lang.String r1 = "import"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L15
                r1 = 0
                goto L28
            L20:
                boolean r0 = r0.equals(r3)
                if (r0 == 0) goto L15
                goto L28
            L27:
                r1 = -1
            L28:
                switch(r1) {
                    case 0: goto L34;
                    case 1: goto L2c;
                    default: goto L2b;
                }
            L2b:
                goto L3c
            L2c:
                android.widget.TextView r0 = r4.val$backupRestoreHint
                int r1 = id.icapps.savera.R.string.backup_restore_error_export
                r0.setText(r1)
                goto L3c
            L34:
                android.widget.TextView r0 = r4.val$backupRestoreHint
                int r1 = id.icapps.savera.R.string.backup_restore_error_import
                r0.setText(r1)
            L3c:
                android.widget.TextView r0 = r4.val$backupRestoreProgressText
                r0.setText(r5)
                android.widget.TextView r0 = r4.val$backupRestoreProgressPercentage
                r1 = 8
                r0.setVisibility(r1)
                id.icapps.savera.activities.BackupRestoreProgressActivity r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.this
                java.lang.String r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.access$100(r0)
                boolean r0 = r3.equals(r0)
                if (r0 == 0) goto L65
                id.icapps.savera.activities.BackupRestoreProgressActivity r0 = id.icapps.savera.activities.BackupRestoreProgressActivity.this
                id.icapps.savera.activities.BackupRestoreProgressActivity r1 = id.icapps.savera.activities.BackupRestoreProgressActivity.this
                android.net.Uri r1 = id.icapps.savera.activities.BackupRestoreProgressActivity.access$200(r1)
                androidx.documentfile.provider.DocumentFile r0 = androidx.documentfile.provider.DocumentFile.fromSingleUri(r0, r1)
                if (r0 == 0) goto L65
                r0.delete()
            L65:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.BackupRestoreProgressActivity.AnonymousClass1.onFailure(java.lang.String):void");
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            confirmExit();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmExit() {
        if (this.jobFinished) {
            finish();
            return;
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(R.drawable.ic_warning).setTitle(R.string.backup_restore_abort_title).setPositiveButton(R.string.backup_restore_abort_title, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BackupRestoreProgressActivity.this.m448x875cff65(dialogInterface, i);
            }
        }).setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BackupRestoreProgressActivity.lambda$confirmExit$3(dialogInterface, i);
            }
        });
        if ("import".equals(this.action)) {
            builder.setMessage(R.string.backup_restore_abort_import_confirmation);
        } else {
            builder.setMessage(R.string.backup_restore_abort_export_confirmation);
        }
        builder.show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$confirmExit$2$id-icapps-savera-activities-BackupRestoreProgressActivity, reason: not valid java name */
    public /* synthetic */ void m448x875cff65(DialogInterface dialog, int which) {
        if (this.mZipBackupJob != null) {
            LOG.info("Aborting {}", this.action);
            final Handler handler = new Handler(getMainLooper());
            this.mZipBackupJob.abort();
            new Thread(new Runnable() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    BackupRestoreProgressActivity.this.m447x76a732a4(handler);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$confirmExit$1$id-icapps-savera-activities-BackupRestoreProgressActivity, reason: not valid java name */
    public /* synthetic */ void m447x76a732a4(Handler handler) {
        try {
            this.mThread.join(60000L);
        } catch (InterruptedException e) {
        }
        handler.post(new Runnable() { // from class: id.icapps.savera.activities.BackupRestoreProgressActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                BackupRestoreProgressActivity.this.m446x65f165e3();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$confirmExit$0$id-icapps-savera-activities-BackupRestoreProgressActivity, reason: not valid java name */
    public /* synthetic */ void m446x65f165e3() {
        DocumentFile documentFile;
        LOG.info("Aborted {}", this.action);
        if ("export".equals(this.action) && (documentFile = DocumentFile.fromSingleUri(this, this.uri)) != null) {
            documentFile.delete();
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$confirmExit$3(DialogInterface dialog, int which) {
    }
}
