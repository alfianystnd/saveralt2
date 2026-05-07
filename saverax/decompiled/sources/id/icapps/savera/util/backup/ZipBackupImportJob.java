package id.icapps.savera.util.backup;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.Device;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class ZipBackupImportJob extends AbstractZipBackupJob {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZipBackupImportJob.class);
    private final byte[] copyBuffer;
    private final Uri mUri;

    public ZipBackupImportJob(Context context, ZipBackupCallback callback, Uri uri) {
        super(context, callback);
        this.copyBuffer = new byte[8192];
        this.mUri = uri;
    }

    @Override // java.lang.Runnable
    public void run() {
        Iterator<Device> it;
        List<ZipEntry> devicePreferences;
        Throwable th;
        FileOutputStream fout;
        FileOutputStream fout2;
        Throwable th2;
        try {
            int i = 0;
            updateProgress(0, C1661R.string.backup_restore_importing_loading, new Object[0]);
            LOG.debug("Getting zip file from {}", this.mUri);
            ZipFile zipFile = getZipFromUri(getContext(), this.mUri);
            if (isAborted()) {
                return;
            }
            updateProgress(10, C1661R.string.backup_restore_importing_validating, new Object[0]);
            validateBackupFile(zipFile);
            LOG.debug("Valid zip file: {}", this.mUri);
            if (isAborted()) {
                return;
            }
            List<ZipEntry> externalFiles = new ArrayList<>();
            List<ZipEntry> devicePreferences2 = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements() && !isAborted()) {
                ZipEntry zipEntry = entries.nextElement();
                if (zipEntry.getName().startsWith("files/")) {
                    if (!zipEntry.getName().endsWith(".log") && !zipEntry.getName().endsWith(".log.zip")) {
                        externalFiles.add(zipEntry);
                    }
                } else if (zipEntry.getName().startsWith("preferences/device_")) {
                    devicePreferences2.add(zipEntry);
                }
            }
            LOG.debug("Got {} external files, {} device preferences", Integer.valueOf(externalFiles.size()), Integer.valueOf(devicePreferences2.size()));
            File externalFilesDir = FileUtils.getExternalFilesDir();
            List<String> failedFiles = new ArrayList<>();
            int i2 = 0;
            while (i2 < externalFiles.size() && !isAborted()) {
                ZipEntry externalFile = externalFiles.get(i2);
                File targetExternalFile = new File(externalFilesDir, externalFile.getName().replaceFirst("files/", ""));
                File parentFile = targetExternalFile.getParentFile();
                if (parentFile == null) {
                    LOG.warn("Parent file for {} is null", targetExternalFile);
                } else if (!parentFile.exists() && !parentFile.mkdirs()) {
                    LOG.warn("Failed to create parent dirs for {}", targetExternalFile);
                }
                try {
                    InputStream inputStream = zipFile.getInputStream(externalFile);
                    try {
                        fout = new FileOutputStream(targetExternalFile);
                        while (inputStream.available() > 0) {
                            try {
                                int bytes = inputStream.read(this.copyBuffer);
                                devicePreferences = devicePreferences2;
                                fout2 = fout;
                                try {
                                    fout2.write(this.copyBuffer, i, bytes);
                                    fout = fout2;
                                    devicePreferences2 = devicePreferences;
                                } catch (Throwable th3) {
                                    th2 = th3;
                                    try {
                                        fout2.close();
                                    } catch (Throwable th4) {
                                        th2.addSuppressed(th4);
                                    }
                                    throw th2;
                                    break;
                                }
                            } catch (Throwable th5) {
                                devicePreferences = devicePreferences2;
                                fout2 = fout;
                                th2 = th5;
                            }
                        }
                        devicePreferences = devicePreferences2;
                    } catch (Throwable th6) {
                        devicePreferences = devicePreferences2;
                        th = th6;
                    }
                    try {
                        fout.close();
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Exception e) {
                                LOG.error("Failed to restore file {}", externalFile);
                                failedFiles.add(externalFile.getName());
                                int progress = (int) (((i2 / externalFiles.size()) * 65.0f) + 10.0f);
                                updateProgress(progress, C1661R.string.backup_restore_importing_files_i_of_n, Integer.valueOf(i2 + 1), Integer.valueOf(externalFiles.size()));
                                i2++;
                                devicePreferences2 = devicePreferences;
                                i = 0;
                            }
                        }
                    } catch (Throwable th7) {
                        th = th7;
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable th8) {
                                th.addSuppressed(th8);
                            }
                        }
                        throw th;
                        break;
                    }
                } catch (Exception e2) {
                    devicePreferences = devicePreferences2;
                }
                int progress2 = (int) (((i2 / externalFiles.size()) * 65.0f) + 10.0f);
                updateProgress(progress2, C1661R.string.backup_restore_importing_files_i_of_n, Integer.valueOf(i2 + 1), Integer.valueOf(externalFiles.size()));
                i2++;
                devicePreferences2 = devicePreferences;
                i = 0;
            }
            if (isAborted()) {
                return;
            }
            LOG.debug("Importing database");
            updateProgress(75, C1661R.string.backup_restore_importing_database, new Object[0]);
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DBHelper helper = new DBHelper(getContext());
                SQLiteOpenHelper sqLiteOpenHelper = dbHandler.getHelper();
                InputStream databaseInputStream = zipFile.getInputStream(zipFile.getEntry(AbstractZipBackupJob.DATABASE_FILENAME));
                try {
                    helper.importDB(dbHandler, databaseInputStream);
                    helper.validateDB(sqLiteOpenHelper);
                    if (databaseInputStream != null) {
                        databaseInputStream.close();
                    }
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    if (isAborted()) {
                        return;
                    }
                    LOG.debug("Importing global preferences");
                    updateProgress(85, C1661R.string.backup_restore_importing_preferences, new Object[0]);
                    InputStream devicePrefsInputStream = zipFile.getInputStream(zipFile.getEntry(AbstractZipBackupJob.PREFS_GLOBAL_FILENAME));
                    try {
                        SharedPreferences globalPreferences = GBApplication.getPrefs().getPreferences();
                        JsonBackupPreferences jsonBackupPreferences = JsonBackupPreferences.fromJson(devicePrefsInputStream);
                        if (!jsonBackupPreferences.importInto(globalPreferences)) {
                            LOG.warn("Global preferences were not commited");
                        }
                        globalPreferences.edit().putInt("ckChangeLog_last_version_code", 12).apply();
                        if (devicePrefsInputStream != null) {
                            devicePrefsInputStream.close();
                        }
                        if (isAborted()) {
                            return;
                        }
                        dbHandler = GBApplication.acquireDB();
                        try {
                            List<Device> activeDevices = DBHelper.getActiveDevices(dbHandler.getDaoSession());
                            Iterator<Device> it2 = activeDevices.iterator();
                            while (it2.hasNext()) {
                                Device dbDevice = it2.next();
                                LOG.debug("Importing device preferences for {}", dbDevice.getIdentifier());
                                SharedPreferences devicePrefs = GBApplication.getDeviceSpecificSharedPrefs(dbDevice.getIdentifier());
                                if (devicePrefs == null || isAborted()) {
                                    it = it2;
                                } else {
                                    ZipEntry devicePrefsZipEntry = zipFile.getEntry(String.format(Locale.ROOT, AbstractZipBackupJob.PREFS_DEVICE_FILENAME, dbDevice.getIdentifier()));
                                    if (devicePrefsZipEntry != null) {
                                        devicePrefsInputStream = zipFile.getInputStream(devicePrefsZipEntry);
                                        try {
                                            JsonBackupPreferences jsonBackupPreferences2 = JsonBackupPreferences.fromJson(devicePrefsInputStream);
                                            if (jsonBackupPreferences2.importInto(devicePrefs)) {
                                                it = it2;
                                            } else {
                                                it = it2;
                                                LOG.warn("Device preferences for {} were not commited", dbDevice.getIdentifier());
                                            }
                                            if (devicePrefsInputStream != null) {
                                                devicePrefsInputStream.close();
                                            }
                                        } catch (Throwable th9) {
                                        }
                                    }
                                }
                                it2 = it;
                            }
                            if (dbHandler != null) {
                                dbHandler.close();
                            }
                            if (isAborted()) {
                                return;
                            }
                            LOG.info("Import complete");
                            if (failedFiles.isEmpty()) {
                                onSuccess(null);
                            } else {
                                String failedFilesListMessage = "- " + ZipBackupImportJob$$ExternalSyntheticBackport0.m645m("\n- ", failedFiles);
                                onSuccess(getContext().getString(C1661R.string.backup_restore_warning_files, Integer.valueOf(failedFiles.size()), failedFilesListMessage));
                            }
                        } finally {
                        }
                    } finally {
                        if (devicePrefsInputStream == null) {
                            throw th9;
                        }
                        try {
                            devicePrefsInputStream.close();
                            throw th9;
                        } catch (Throwable th10) {
                            th9.addSuppressed(th10);
                        }
                    }
                } finally {
                    if (databaseInputStream == null) {
                        throw th;
                    }
                    try {
                        databaseInputStream.close();
                        throw th;
                    } catch (Throwable th11) {
                        th.addSuppressed(th11);
                    }
                }
            } finally {
                if (dbHandler == null) {
                    throw th;
                }
                try {
                    dbHandler.close();
                    throw th;
                } catch (Throwable th12) {
                    th.addSuppressed(th12);
                }
            }
        } catch (Exception e3) {
            LOG.error("Import failed", (Throwable) e3);
            onFailure(e3.getLocalizedMessage());
        }
    }

    private ZipFile getZipFromUri(Context context, Uri uri) throws IOException {
        File tmpFile = File.createTempFile("gb-backup-zip-import", "zip", context.getCacheDir());
        tmpFile.deleteOnExit();
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        try {
            FileOutputStream outputStream = new FileOutputStream(tmpFile);
            try {
                if (inputStream == null) {
                    throw new IOException("Failed to get input stream");
                }
                while (true) {
                    int len = inputStream.read(this.copyBuffer);
                    if (len == -1) {
                        break;
                    }
                    outputStream.write(this.copyBuffer, 0, len);
                }
                outputStream.close();
                if (inputStream != null) {
                    inputStream.close();
                }
                return new ZipFile(tmpFile);
            } catch (Throwable th) {
                try {
                    outputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }

    private static void validateBackupFile(ZipFile zipFile) throws IOException {
        ZipEntry metadataEntry = zipFile.getEntry(AbstractZipBackupJob.METADATA_FILENAME);
        if (metadataEntry == null) {
            throw new IOException("Zip file has no metadata");
        }
        InputStream inputStream = zipFile.getInputStream(metadataEntry);
        ZipBackupMetadata zipBackupMetadata = (ZipBackupMetadata) GSON.fromJson((Reader) new InputStreamReader(inputStream, StandardCharsets.UTF_8), ZipBackupMetadata.class);
        if (zipBackupMetadata.getBackupVersion() > 1) {
            throw new IOException("Unsupported backup version " + zipBackupMetadata.getBackupVersion());
        }
        ZipEntry databaseEntry = zipFile.getEntry(AbstractZipBackupJob.DATABASE_FILENAME);
        if (databaseEntry == null) {
            throw new IOException("Zip file has no database");
        }
    }
}
