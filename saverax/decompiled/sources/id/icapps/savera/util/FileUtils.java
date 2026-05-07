package id.icapps.savera.util;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBEnvironment;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import p010j$.util.Objects;

/* loaded from: classes3.dex */
public class FileUtils {
    private static final List<String> KNOWN_PACKAGES = Arrays.asList(BuildConfig.APPLICATION_ID, "id.icapps.savera.nightly", "id.icapps.savera.nightly_nopebble", "com.espruino.saverawatch.banglejs", "com.espruino.saverawatch.banglejs.nightly");
    private static final String TAG = "FileUtils";

    public static void copyFile(File sourceFile, File destFile) throws IOException {
        if (!sourceFile.exists()) {
            throw new IOException("Does not exist: " + sourceFile.getAbsolutePath());
        }
        FileInputStream in = new FileInputStream(sourceFile);
        try {
            FileOutputStream out = new FileOutputStream(destFile);
            try {
                copyFile(in, out);
                out.close();
                in.close();
            } finally {
            }
        } catch (Throwable th) {
            try {
                in.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static void copyFile(FileInputStream sourceStream, FileOutputStream destStream) throws IOException {
        FileChannel fromChannel = sourceStream.getChannel();
        try {
            FileChannel toChannel = destStream.getChannel();
            try {
                fromChannel.transferTo(0L, fromChannel.size(), toChannel);
                if (toChannel != null) {
                    toChannel.close();
                }
                if (fromChannel != null) {
                    fromChannel.close();
                }
            } finally {
            }
        } catch (Throwable th) {
            if (fromChannel != null) {
                try {
                    fromChannel.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void copyStreamToFile(InputStream inputStream, File destFile) throws IOException {
        FileOutputStream fout = new FileOutputStream(destFile);
        try {
            byte[] buf = new byte[4096];
            while (inputStream.available() > 0) {
                int bytes = inputStream.read(buf);
                fout.write(buf, 0, bytes);
            }
            fout.close();
        } catch (Throwable th) {
            try {
                fout.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void copyStringToFile(String string, File dst, String mode) throws IOException {
        boolean append = Objects.equals(mode, "append");
        BufferedWriter writer = new BufferedWriter(new FileWriter(dst, append));
        try {
            writer.write(string);
            writer.close();
        } catch (Throwable th) {
            try {
                writer.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void copyFileToStream(File src, OutputStream dst) throws IOException {
        FileInputStream in = new FileInputStream(src);
        try {
            byte[] buf = new byte[4096];
            while (in.available() > 0) {
                int bytes = in.read(buf);
                dst.write(buf, 0, bytes);
            }
            in.close();
        } catch (Throwable th) {
            try {
                in.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void copyURItoFile(Context ctx, Uri uri, File destFile) throws IOException {
        if (uri.getPath().equals(destFile.getPath())) {
            return;
        }
        ContentResolver cr = ctx.getContentResolver();
        InputStream in = cr.openInputStream(uri);
        if (in == null) {
            throw new IOException("unable to open input stream: " + uri);
        }
        InputStream fin = new BufferedInputStream(in);
        try {
            copyStreamToFile(fin, destFile);
            fin.close();
            fin.close();
        } catch (Throwable th) {
            try {
                fin.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void copyFileToURI(Context context, File src, Uri dst) throws IOException {
        OutputStream out = context.getContentResolver().openOutputStream(dst);
        if (out == null) {
            throw new IOException("Unable to open output stream for " + dst.toString());
        }
        OutputStream bufOut = new BufferedOutputStream(out);
        try {
            copyFileToStream(src, bufOut);
            bufOut.close();
        } catch (Throwable th) {
            try {
                bufOut.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static String getStringFromFile(File file) throws IOException {
        return getStringFromFile(file, StandardCharsets.UTF_8.name());
    }

    public static String getStringFromFile(File file, String encoding) throws IOException {
        FileInputStream fin = new FileInputStream(file);
        BufferedReader reader = new BufferedReader(new InputStreamReader(fin, encoding));
        try {
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = reader.readLine();
                if (line != null) {
                    sb.append(line).append(org.apache.commons.lang3.StringUtils.f882LF);
                } else {
                    String sb2 = sb.toString();
                    reader.close();
                    return sb2;
                }
            }
        } catch (Throwable th) {
            try {
                reader.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static File getExternalFilesDir() throws IOException {
        List<File> dirs = getWritableExternalFilesDirs();
        for (File dir : dirs) {
            if (canWriteTo(dir)) {
                return dir;
            }
        }
        throw new IOException("no writable external directory found");
    }

    public static File getExternalFile(String child) throws IOException {
        File file = new File(getExternalFilesDir(), child);
        File dir = file.getParentFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create directory " + file.getParent());
        }
        return file;
    }

    private static boolean canWriteTo(File dir) {
        File file = new File(dir, "gbtest");
        try {
            FileOutputStream test = new FileOutputStream(file);
            try {
                test.close();
            } catch (IOException e) {
            }
            file.delete();
            return true;
        } catch (FileNotFoundException e2) {
            C2505GB.log("Cannot write to directory: " + dir.getAbsolutePath(), 1, e2);
            return false;
        }
    }

    private static List<File> getWritableExternalFilesDirs() throws IOException {
        File[] dirs;
        Context context = GBApplication.getContext();
        try {
            dirs = context.getExternalFilesDirs(null);
        } catch (NullPointerException | UnsupportedOperationException ex) {
            File dir = context.getExternalFilesDir(null);
            if (dir != null) {
                dirs = new File[]{dir};
            } else {
                throw ex;
            }
        }
        if (dirs == null) {
            throw new IOException("Unable to access external files dirs: null");
        }
        List<File> result = new ArrayList<>(dirs.length);
        if (dirs.length == 0) {
            throw new IOException("Unable to access external files dirs: 0");
        }
        for (File dir2 : dirs) {
            if (dir2 != null) {
                if (!dir2.exists() && !dir2.mkdirs()) {
                    C2505GB.log("Unable to create directories: " + dir2.getAbsolutePath(), 1, null);
                } else {
                    if (!GBEnvironment.env().isLocalTest()) {
                        String storageState = Environment.getExternalStorageState(dir2);
                        if (!"mounted".equals(storageState)) {
                            C2505GB.log("ignoring '" + storageState + "' external storage dir: " + dir2, 1, null);
                        }
                    }
                    result.add(dir2);
                }
            }
        }
        return result;
    }

    public static byte[] readAll(InputStream in, long maxLen) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(8192, in.available()));
        byte[] buf = new byte[8192];
        long totalRead = 0;
        do {
            int read = in.read(buf);
            if (read > 0) {
                out.write(buf, 0, read);
                totalRead += read;
            } else {
                return out.toByteArray();
            }
        } while (totalRead <= maxLen);
        throw new IOException("Too much data to read into memory. Got already " + totalRead);
    }

    public static boolean deleteRecursively(File dir) {
        if (!dir.exists()) {
            return true;
        }
        if (dir.isFile()) {
            return dir.delete();
        }
        for (File sub : dir.listFiles()) {
            if (!deleteRecursively(sub)) {
                return false;
            }
        }
        return dir.delete();
    }

    public static File createTempDir(String prefix) throws IOException {
        File parent = new File(System.getProperty("java.io.tmpdir", "/tmp"));
        for (int i = 1; i < 100; i++) {
            String name = prefix + ((int) (Math.random() * 100000.0d));
            File dir = new File(parent, name);
            if (dir.mkdirs()) {
                return dir;
            }
        }
        throw new IOException("Cannot create temporary directory in " + parent);
    }

    public static String makeValidFileName(String name) {
        return name.replaceAll("[\u0000/:\\r\\n\\\\]", "_");
    }

    public static String getExtension(String file) {
        int i = file.lastIndexOf(46);
        if (i <= 0) {
            return "";
        }
        String extension = file.substring(i + 1);
        return extension;
    }

    public static Uri getUriForAsset(String assetPath, Context context) throws IOException {
        File tempFile = File.createTempFile("tmpfile" + System.currentTimeMillis(), null);
        tempFile.deleteOnExit();
        FileOutputStream fos = new FileOutputStream(tempFile);
        InputStream asset = context.getAssets().open(assetPath);
        byte[] buffer = new byte[1024];
        while (true) {
            int read = asset.read(buffer);
            if (read != -1) {
                fos.write(buffer, 0, read);
            } else {
                fos.close();
                return Uri.fromFile(tempFile);
            }
        }
    }

    public static File tryFixPath(File file) {
        if (file == null || (file.isFile() && file.canRead())) {
            return file;
        }
        try {
            File externalFilesDir = getExternalFilesDir();
            String absolutePath = file.getAbsolutePath();
            for (String knownPackage : KNOWN_PACKAGES) {
                int i = absolutePath.indexOf(knownPackage);
                if (i >= 0) {
                    String relativePath = absolutePath.substring(knownPackage.length() + i + 1);
                    if (relativePath.startsWith("files/")) {
                        relativePath = relativePath.substring(6);
                    }
                    File fixedFile = new File(externalFilesDir, relativePath);
                    if (fixedFile.exists()) {
                        return fixedFile;
                    }
                }
            }
            return null;
        } catch (IOException e) {
            return null;
        }
    }
}
