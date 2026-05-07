package id.icapps.savera.activities;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.NavUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.files.FileManagerActivity;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.PeriodicExporter;
import id.icapps.savera.entities.Device;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.ImportExportSharedPreferences;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class DataManagementActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DataManagementActivity.class);
    private static SharedPreferences sharedPrefs;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_data_management);
        final ActivityResultLauncher<String> backupZipFileChooser = registerForActivityResult(new ActivityResultContracts.CreateDocument(DfuBaseService.MIME_TYPE_ZIP), new ActivityResultCallback() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda2
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                DataManagementActivity.this.m439xaf7ae2a((Uri) obj);
            }
        });
        Button backupToZipButton = (Button) findViewById(C1661R.id.backupToZipButton);
        backupToZipButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DataManagementActivity.lambda$onCreate$1(ActivityResultLauncher.this, view);
            }
        });
        final ActivityResultLauncher<String[]> restoreFileChooser = registerForActivityResult(new ActivityResultContracts.OpenDocument(), new ActivityResultCallback() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda4
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                DataManagementActivity.this.m441xc25a17a6((Uri) obj);
            }
        });
        Button restoreFromZipButton = (Button) findViewById(C1661R.id.restoreFromZipButton);
        restoreFromZipButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ActivityResultLauncher.this.launch(new String[]{DfuBaseService.MIME_TYPE_ZIP});
            }
        });
        TextView dbPath = (TextView) findViewById(C1661R.id.activity_data_management_path);
        dbPath.setText(getExternalPath());
        Button exportDBButton = (Button) findViewById(C1661R.id.exportDataButton);
        exportDBButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.exportDB();
            }
        });
        Button importDBButton = (Button) findViewById(C1661R.id.importDataButton);
        importDBButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.importDB();
            }
        });
        Button showContentDataButton = (Button) findViewById(C1661R.id.showContentDataButton);
        showContentDataButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DataManagementActivity.this.m442x1e0b4c64(view);
            }
        });
        int oldDBVisibility = hasOldActivityDatabase() ? 0 : 8;
        TextView deleteOldActivityTitle = (TextView) findViewById(C1661R.id.mergeOldActivityDataTitle);
        deleteOldActivityTitle.setVisibility(oldDBVisibility);
        Button deleteOldActivityDBButton = (Button) findViewById(C1661R.id.deleteOldActivityDB);
        deleteOldActivityDBButton.setVisibility(oldDBVisibility);
        deleteOldActivityDBButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.deleteOldActivityDbFile();
            }
        });
        Button deleteDBButton = (Button) findViewById(C1661R.id.emptyDBButton);
        deleteDBButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.deleteActivityDatabase();
            }
        });
        TextView dbPath2 = (TextView) findViewById(C1661R.id.activity_data_management_path2);
        dbPath2.setText(getExternalPath());
        Button cleanExportDirectoryButton = (Button) findViewById(C1661R.id.cleanExportDirectoryButton);
        cleanExportDirectoryButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.cleanExportDirectory();
            }
        });
        GBApplication gbApp = GBApplication.app();
        Prefs prefs = GBApplication.getPrefs();
        boolean autoExportEnabled = prefs.getBoolean(GBPrefs.AUTO_EXPORT_ENABLED, false);
        int autoExportInterval = prefs.getInt(GBPrefs.AUTO_EXPORT_INTERVAL, 0);
        int testExportVisibility = (autoExportInterval <= 0 || !autoExportEnabled) ? 8 : 0;
        boolean isExportEnabled = autoExportInterval > 0 && autoExportEnabled;
        TextView autoExportLocation_label = (TextView) findViewById(C1661R.id.autoExportLocation_label);
        autoExportLocation_label.setVisibility(testExportVisibility);
        TextView autoExportLocation_path = (TextView) findViewById(C1661R.id.autoExportLocation_path);
        autoExportLocation_path.setVisibility(testExportVisibility);
        autoExportLocation_path.setText(getAutoExportLocationUserString() + " (" + getAutoExportLocationPreferenceString() + ")");
        TextView autoExportEnabled_label = (TextView) findViewById(C1661R.id.autoExportEnabled);
        if (isExportEnabled) {
            autoExportEnabled_label.setText(getString(C1661R.string.activity_db_management_autoexport_enabled_yes));
        } else {
            autoExportEnabled_label.setText(getString(C1661R.string.activity_db_management_autoexport_enabled_no));
        }
        TextView autoExportScheduled = (TextView) findViewById(C1661R.id.autoExportScheduled);
        autoExportScheduled.setVisibility(testExportVisibility);
        long setAutoExportScheduledTimestamp = gbApp.getAutoExportScheduledTimestamp();
        if (setAutoExportScheduledTimestamp > 0) {
            autoExportScheduled.setText(getString(C1661R.string.activity_db_management_autoexport_scheduled_yes, new Object[]{DateTimeUtils.formatDateTime(new Date(setAutoExportScheduledTimestamp))}));
        } else {
            autoExportScheduled.setText(getResources().getString(C1661R.string.activity_db_management_autoexport_scheduled_no));
        }
        TextView autoExport_lastTime_label = (TextView) findViewById(C1661R.id.autoExport_lastTime_label);
        long lastAutoExportTimestamp = gbApp.getLastAutoExportTimestamp();
        autoExport_lastTime_label.setVisibility(8);
        autoExport_lastTime_label.setText(getString(C1661R.string.autoExport_lastTime_label, new Object[]{DateTimeUtils.formatDateTime(new Date(lastAutoExportTimestamp))}));
        if (lastAutoExportTimestamp > 0) {
            autoExport_lastTime_label.setVisibility(testExportVisibility);
            autoExport_lastTime_label.setVisibility(testExportVisibility);
        }
        final Context context = getApplicationContext();
        Button testExportDBButton = (Button) findViewById(C1661R.id.testExportDBButton);
        testExportDBButton.setVisibility(testExportVisibility);
        testExportDBButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DataManagementActivity.this.sendBroadcast(new Intent(context, (Class<?>) PeriodicExporter.class));
                C2505GB.toast(context, context.getString(C1661R.string.activity_DB_test_export_message), 0, 1);
            }
        });
        sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-DataManagementActivity */
    public /* synthetic */ void m439xaf7ae2a(Uri uri) {
        LOG.info("Got target backup file: {}", uri);
        if (uri != null) {
            Intent startBackupIntent = new Intent(this, (Class<?>) BackupRestoreProgressActivity.class);
            startBackupIntent.putExtra("uri", uri);
            startBackupIntent.putExtra(BackupRestoreProgressActivity.EXTRA_ACTION, "export");
            startActivity(startBackupIntent);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onCreate$1(ActivityResultLauncher backupZipFileChooser, View v) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
        String defaultFilename = String.format(Locale.ROOT, "gadgetbridge_%s.zip", sdf.format(new Date()));
        backupZipFileChooser.launch(defaultFilename);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$4$id-icapps-savera-activities-DataManagementActivity */
    public /* synthetic */ void m441xc25a17a6(final Uri uri) {
        LOG.info("Got restore file: {}", uri);
        if (uri == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.dbmanagementactivity_import_data_title).setMessage(C1661R.string.dbmanagementactivity_overwrite_database_confirmation).setPositiveButton(C1661R.string.dbmanagementactivity_overwrite, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DataManagementActivity.this.m440x66a8e2e8(uri, dialogInterface, i);
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DataManagementActivity.lambda$onCreate$3(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-DataManagementActivity */
    public /* synthetic */ void m440x66a8e2e8(Uri uri, DialogInterface dialog, int which) {
        GBApplication.deviceService().disconnect();
        Intent startBackupIntent = new Intent(this, (Class<?>) BackupRestoreProgressActivity.class);
        startBackupIntent.putExtra("uri", uri);
        startBackupIntent.putExtra(BackupRestoreProgressActivity.EXTRA_ACTION, "import");
        startActivity(startBackupIntent);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onCreate$3(DialogInterface dialog, int which) {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$6$id-icapps-savera-activities-DataManagementActivity */
    public /* synthetic */ void m442x1e0b4c64(View v) {
        Intent fileManagerIntent = new Intent(this, (Class<?>) FileManagerActivity.class);
        startActivity(fileManagerIntent);
    }

    private String getAutoExportLocationPreferenceString() {
        String autoExportLocation = GBApplication.getPrefs().getString(GBPrefs.AUTO_EXPORT_LOCATION, null);
        if (autoExportLocation == null) {
            return "";
        }
        return autoExportLocation;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getAutoExportLocationUri() {
        String autoExportLocation = getAutoExportLocationPreferenceString();
        if (autoExportLocation == null) {
            return "";
        }
        Uri uri = Uri.parse(autoExportLocation);
        try {
            return AndroidUtils.getFilePath(getApplicationContext(), uri);
        } catch (IllegalArgumentException e) {
            LOG.error("getFilePath did not work, trying to resolve content provider path");
            try {
                Cursor cursor = getContentResolver().query(uri, new String[]{"_display_name"}, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    return cursor.getString(cursor.getColumnIndex("_display_name"));
                }
            } catch (Exception exception) {
                LOG.error("Error getting export path", (Throwable) exception);
            }
            return "";
        }
    }

    private String getAutoExportLocationUserString() {
        String location = getAutoExportLocationUri();
        if (location == "") {
            return getString(C1661R.string.activity_db_management_autoexport_location);
        }
        return location;
    }

    private boolean hasOldActivityDatabase() {
        return new DBHelper(this).existsDB("ActivityDatabase");
    }

    private String getExternalPath() {
        try {
            return FileUtils.getExternalFilesDir().getAbsolutePath();
        } catch (Exception ex) {
            LOG.warn("Unable to get external files dir", (Throwable) ex);
            return getString(C1661R.string.dbmanagementactivvity_cannot_access_export_path);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exportShared() {
        try {
            File myPath = FileUtils.getExternalFilesDir();
            File myFile = new File(myPath, "Export_preference");
            ImportExportSharedPreferences.exportToFile(sharedPrefs, myFile);
        } catch (IOException ex) {
            C2505GB.toast(this, getString(C1661R.string.dbmanagementactivity_error_exporting_shared, new Object[]{ex.getMessage()}), 1, 3, ex);
        }
        try {
            DBHandler lockHandler = GBApplication.acquireDB();
            try {
                List<Device> activeDevices = DBHelper.getActiveDevices(lockHandler.getDaoSession());
                for (Device dbDevice : activeDevices) {
                    SharedPreferences deviceSharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(dbDevice.getIdentifier());
                    if (sharedPrefs != null) {
                        File myPath2 = FileUtils.getExternalFilesDir();
                        File myFile2 = new File(myPath2, "Export_preference_" + FileUtils.makeValidFileName(dbDevice.getIdentifier()));
                        try {
                            ImportExportSharedPreferences.exportToFile(deviceSharedPrefs, myFile2);
                        } catch (Exception e) {
                        }
                    }
                }
                if (lockHandler != null) {
                    lockHandler.close();
                }
            } finally {
            }
        } catch (Exception e2) {
            C2505GB.toast("Error exporting device specific preferences", 0, 3, e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importShared() {
        try {
            ImportExportSharedPreferences.importFromFile(sharedPrefs, new File(FileUtils.getExternalFilesDir(), "Export_preference"));
        } catch (Exception ex) {
            C2505GB.toast(this, getString(C1661R.string.dbmanagementactivity_error_importing_db, new Object[]{ex.getMessage()}), 1, 3, ex);
        }
        try {
            DBHandler lockHandler = GBApplication.acquireDB();
            try {
                List<Device> activeDevices = DBHelper.getActiveDevices(lockHandler.getDaoSession());
                for (Device dbDevice : activeDevices) {
                    SharedPreferences deviceSharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(dbDevice.getIdentifier());
                    if (sharedPrefs != null) {
                        File myPath = FileUtils.getExternalFilesDir();
                        File myFile = new File(myPath, "Export_preference_" + FileUtils.makeValidFileName(dbDevice.getIdentifier()));
                        if (!myFile.exists()) {
                            myFile = new File(myPath, "Export_preference_" + dbDevice.getIdentifier());
                            LOG.info("Trying to import with older filename");
                        } else {
                            LOG.info("Trying to import with new filename");
                        }
                        try {
                            ImportExportSharedPreferences.importFromFile(deviceSharedPrefs, myFile);
                        } catch (Exception e) {
                        }
                    }
                }
                if (lockHandler != null) {
                    lockHandler.close();
                }
            } finally {
            }
        } catch (Exception e2) {
            C2505GB.toast("Error importing device specific preferences", 0, 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exportDB() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.dbmanagementactivity_export_data_title).setMessage(C1661R.string.dbmanagementactivity_export_confirmation).setPositiveButton(C1661R.string.activity_DB_ExportButton, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    DBHandler dbHandler = GBApplication.acquireDB();
                    try {
                        DataManagementActivity.this.exportShared();
                        DBHelper helper = new DBHelper(DataManagementActivity.this);
                        File dir = FileUtils.getExternalFilesDir();
                        File destFile = helper.exportDB(dbHandler, dir);
                        C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_exported_to, new Object[]{destFile.getAbsolutePath()}), 1, 1);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } finally {
                    }
                } catch (Exception ex) {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_error_exporting_db, new Object[]{ex.getMessage()}), 1, 3, ex);
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importDB() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.dbmanagementactivity_import_data_title).setMessage(C1661R.string.dbmanagementactivity_overwrite_database_confirmation).setPositiveButton(C1661R.string.dbmanagementactivity_overwrite, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    DBHandler dbHandler = GBApplication.acquireDB();
                    try {
                        DBHelper helper = new DBHelper(DataManagementActivity.this);
                        File dir = FileUtils.getExternalFilesDir();
                        SQLiteOpenHelper sqLiteOpenHelper = dbHandler.getHelper();
                        File sourceFile = new File(dir, sqLiteOpenHelper.getDatabaseName());
                        helper.importDB(dbHandler, sourceFile);
                        helper.validateDB(sqLiteOpenHelper);
                        C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_import_successful), 1, 1);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } finally {
                    }
                } catch (Exception ex) {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_error_importing_db, new Object[]{ex.getMessage()}), 1, 3, ex);
                }
                DataManagementActivity.this.importShared();
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteActivityDatabase() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.dbmanagementactivity_delete_activity_data_title).setMessage(C1661R.string.dbmanagementactivity_really_delete_entire_db).setPositiveButton(C1661R.string.Delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (GBApplication.deleteActivityDatabase(DataManagementActivity.this)) {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_database_successfully_deleted), 0, 1);
                } else {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_db_deletion_failed), 0, 1);
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteOldActivityDbFile() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setTitle(C1661R.string.dbmanagementactivity_delete_old_activity_db).setIcon(C1661R.drawable.ic_warning).setMessage(C1661R.string.dbmanagementactivity_delete_old_activitydb_confirmation).setPositiveButton(C1661R.string.Delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (GBApplication.deleteOldActivityDatabase(DataManagementActivity.this)) {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_old_activity_db_successfully_deleted), 0, 1);
                } else {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_old_activity_db_deletion_failed), 0, 1);
                }
            }
        });
        new MaterialAlertDialogBuilder(this).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        new MaterialAlertDialogBuilder(this).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cleanExportDirectory() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setIcon(C1661R.drawable.ic_warning).setTitle(C1661R.string.activity_DB_clean_export_directory_warning_title).setMessage((CharSequence) getString(C1661R.string.activity_DB_clean_export_directory_warning_message)).setPositiveButton(C1661R.string.Delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    File externalFilesDir = FileUtils.getExternalFilesDir();
                    String autoexportFile = DataManagementActivity.this.getAutoExportLocationUri();
                    for (File file : externalFilesDir.listFiles()) {
                        if (file.isFile() && !FileUtils.getExtension(file.toString()).toLowerCase().equals("gpx") && !file.toString().equals(autoexportFile)) {
                            DataManagementActivity.LOG.debug("Deleting file: " + file);
                            try {
                                file.delete();
                            } catch (Exception exception) {
                                DataManagementActivity.LOG.error("Error erasing file: " + exception);
                            }
                        }
                    }
                    C2505GB.toast(DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_export_finished), 0, 1);
                } catch (Exception ex) {
                    C2505GB.toast(DataManagementActivity.this, DataManagementActivity.this.getString(C1661R.string.dbmanagementactivity_error_cleaning_export_directory, new Object[]{ex.getMessage()}), 1, 3, ex);
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DataManagementActivity.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
