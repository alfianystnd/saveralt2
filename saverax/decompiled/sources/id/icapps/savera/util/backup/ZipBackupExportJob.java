package id.icapps.savera.util.backup;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.Device;
import id.icapps.savera.util.FileUtils;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class ZipBackupExportJob extends AbstractZipBackupJob {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZipBackupExportJob.class);
    private final byte[] copyBuffer;
    private final Uri mUri;

    public ZipBackupExportJob(Context context, ZipBackupCallback callback, Uri uri) {
        super(context, callback);
        this.copyBuffer = new byte[8192];
        this.mUri = uri;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            OutputStream outputStream = getContext().getContentResolver().openOutputStream(this.mUri);
            try {
                ZipOutputStream zipOut = new ZipOutputStream(outputStream);
                try {
                    if (isAborted()) {
                        zipOut.close();
                        if (outputStream != null) {
                            outputStream.close();
                            return;
                        }
                        return;
                    }
                    updateProgress(0, C1661R.string.backup_restore_exporting_preferences, new Object[0]);
                    exportPreferences(zipOut);
                    if (isAborted()) {
                        zipOut.close();
                        if (outputStream != null) {
                            outputStream.close();
                            return;
                        }
                        return;
                    }
                    updateProgress(10, C1661R.string.backup_restore_exporting_database, new Object[0]);
                    exportDatabase(zipOut, getContext());
                    if (isAborted()) {
                        zipOut.close();
                        if (outputStream != null) {
                            outputStream.close();
                            return;
                        }
                        return;
                    }
                    updateProgress(25, C1661R.string.backup_restore_exporting_files, new Object[0]);
                    File externalFilesDir = FileUtils.getExternalFilesDir();
                    LOG.debug("Exporting external files from {}", externalFilesDir);
                    List<String> allExternalFiles = getAllRelativeFiles(externalFilesDir);
                    LOG.debug("Got {} files to export", Integer.valueOf(allExternalFiles.size()));
                    for (int i = 0; i < allExternalFiles.size() && !isAborted(); i++) {
                        String child = allExternalFiles.get(i);
                        exportSingleExternalFile(zipOut, externalFilesDir, child);
                        int progress = (int) Math.min(99.0f, ((i / allExternalFiles.size()) * 49.0f) + 50.0f);
                        updateProgress(progress, C1661R.string.backup_restore_exporting_files_i_of_n, Integer.valueOf(i + 1), Integer.valueOf(allExternalFiles.size()));
                    }
                    int i2 = C1661R.string.backup_restore_exporting_finishing;
                    updateProgress(99, i2, new Object[0]);
                    if (isAborted()) {
                        zipOut.close();
                        if (outputStream != null) {
                            outputStream.close();
                            return;
                        }
                        return;
                    }
                    addMetadata(zipOut);
                    zipOut.finish();
                    zipOut.flush();
                    if (isAborted()) {
                        zipOut.close();
                        if (outputStream != null) {
                            outputStream.close();
                            return;
                        }
                        return;
                    }
                    LOG.info("Export complete");
                    onSuccess(null);
                    zipOut.close();
                    if (outputStream != null) {
                        outputStream.close();
                    }
                } finally {
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Export failed", (Throwable) e);
            if (isAborted()) {
                return;
            }
            onFailure(e.getLocalizedMessage());
        }
    }

    private static void exportPreferences(ZipOutputStream zipOut) throws IOException {
        LOG.debug("Exporting global preferences");
        SharedPreferences globalPreferences = GBApplication.getPrefs().getPreferences();
        exportPreferences(zipOut, globalPreferences, AbstractZipBackupJob.PREFS_GLOBAL_FILENAME);
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                List<Device> activeDevices = DBHelper.getActiveDevices(dbHandler.getDaoSession());
                for (Device dbDevice : activeDevices) {
                    LOG.debug("Exporting device preferences for {}", dbDevice.getIdentifier());
                    SharedPreferences devicePrefs = GBApplication.getDeviceSpecificSharedPrefs(dbDevice.getIdentifier());
                    if (devicePrefs != null) {
                        exportPreferences(zipOut, devicePrefs, String.format(Locale.ROOT, AbstractZipBackupJob.PREFS_DEVICE_FILENAME, dbDevice.getIdentifier()));
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            throw new IOException("Failed to export device preferences", e);
        }
    }

    private static void exportPreferences(ZipOutputStream zipOut, SharedPreferences sharedPreferences, String zipEntryName) throws IOException {
        LOG.debug("Exporting preferences to {}", zipEntryName);
        JsonBackupPreferences jsonBackupPreferences = JsonBackupPreferences.exportFrom(sharedPreferences);
        String preferencesJson = jsonBackupPreferences.toJson();
        ZipEntry zipEntry = new ZipEntry(zipEntryName);
        zipOut.putNextEntry(zipEntry);
        zipOut.write(preferencesJson.getBytes(StandardCharsets.UTF_8));
    }

    private static void exportDatabase(ZipOutputStream zipOut, Context context) throws IOException {
        LOG.debug("Exporting database");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DBHelper helper = new DBHelper(context);
                helper.exportDB(dbHandler, baos);
                if (dbHandler != null) {
                    dbHandler.close();
                }
                ZipEntry zipEntry = new ZipEntry(AbstractZipBackupJob.DATABASE_FILENAME);
                zipOut.putNextEntry(zipEntry);
                zipOut.write(baos.toByteArray());
            } finally {
            }
        } catch (Exception e) {
            throw new IOException("Failed to export database", e);
        }
    }

    private static List<String> getAllRelativeFiles(File dir) {
        List<String> ret = new ArrayList<>();
        String[] childEntries = dir.list();
        if (childEntries == null) {
            LOG.warn("Files in external dir are null");
            return ret;
        }
        for (String child : childEntries) {
            getAllRelativeFilesAux(ret, dir, child);
        }
        return ret;
    }

    private static void getAllRelativeFilesAux(List<String> currentList, File externalFilesDir, String relativePath) {
        File file = new File(externalFilesDir, relativePath);
        if (!file.isDirectory()) {
            if (file.isFile()) {
                currentList.add(relativePath);
                return;
            } else {
                LOG.error("Unknown file type for {}", file);
                return;
            }
        }
        String[] childEntries = file.list();
        if (childEntries == null) {
            LOG.warn("Files in {} are null", file);
            return;
        }
        for (String child : childEntries) {
            getAllRelativeFilesAux(currentList, externalFilesDir, relativePath + "/" + child);
        }
    }

    private void exportSingleExternalFile(ZipOutputStream zipOut, File externalFilesDir, String relativePath) throws IOException {
        File file = new File(externalFilesDir, relativePath);
        if (!file.isFile()) {
            throw new IOException("Not a file: " + file);
        }
        LOG.trace("Exporting file: {}", relativePath);
        ZipEntry zipEntry = new ZipEntry("files/" + relativePath);
        zipOut.putNextEntry(zipEntry);
        try {
            InputStream in = new FileInputStream(new File(externalFilesDir, relativePath));
            while (true) {
                try {
                    int read = in.read(this.copyBuffer);
                    if (read > 0) {
                        zipOut.write(this.copyBuffer, 0, read);
                    } else {
                        in.close();
                        return;
                    }
                } finally {
                }
            }
        } catch (Exception e) {
            throw new IOException("Failed to write " + relativePath, e);
        }
    }

    private static void addMetadata(ZipOutputStream zipOut) throws IOException {
        LOG.debug("Adding metadata");
        ZipBackupMetadata metadata = new ZipBackupMetadata(BuildConfig.APPLICATION_ID, BuildConfig.VERSION_NAME, 12, 1, new Date());
        String metadataJson = GSON.toJson(metadata);
        ZipEntry zipEntry = new ZipEntry(AbstractZipBackupJob.METADATA_FILENAME);
        zipOut.putNextEntry(zipEntry);
        zipOut.write(metadataJson.getBytes(StandardCharsets.UTF_8));
    }
}
