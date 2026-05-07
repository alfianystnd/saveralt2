package id.icapps.savera.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class GBZipFile {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBZipFile.class);
    public static final byte[] ZIP_HEADER = {80, 75, 3, 4};
    private final byte[] zipBytes;

    public GBZipFile(byte[] zipBytes) {
        this.zipBytes = zipBytes;
    }

    public GBZipFile(InputStream inputStream) throws IOException {
        this.zipBytes = readAllBytes(inputStream);
    }

    public static boolean isZipFile(byte[] data) {
        return ArrayUtils.equals(data, ZIP_HEADER, 0);
    }

    public byte[] getFileFromZip(String path) throws ZipFileException {
        ZipEntry zipEntry;
        try {
            InputStream is = new ByteArrayInputStream(this.zipBytes);
            try {
                ZipInputStream zipInputStream = new ZipInputStream(is);
                do {
                    try {
                        zipEntry = zipInputStream.getNextEntry();
                        if (zipEntry == null) {
                            throw new ZipFileException(String.format("Path in ZIP file was not found: %s", path));
                        }
                    } finally {
                    }
                } while (!zipEntry.getName().equals(path));
                if (zipEntry.isDirectory()) {
                    throw new ZipFileException(String.format("Path in ZIP file is a directory: %s", path));
                }
                byte[] readAllBytes = readAllBytes(zipInputStream);
                zipInputStream.close();
                is.close();
                return readAllBytes;
            } finally {
            }
        } catch (ZipException e) {
            throw new ZipFileException("The ZIP file might be corrupted", e);
        } catch (IOException e2) {
            throw new ZipFileException("General IO error", e2);
        }
    }

    public boolean fileExists(String path) throws ZipFileException {
        ZipEntry zipEntry;
        try {
            InputStream is = new ByteArrayInputStream(this.zipBytes);
            try {
                ZipInputStream zipInputStream = new ZipInputStream(is);
                do {
                    try {
                        zipEntry = zipInputStream.getNextEntry();
                        if (zipEntry == null) {
                            zipInputStream.close();
                            is.close();
                            return false;
                        }
                    } finally {
                    }
                } while (!zipEntry.getName().equals(path));
                if (zipEntry.isDirectory()) {
                    zipInputStream.close();
                    is.close();
                    return false;
                }
                zipInputStream.close();
                is.close();
                return true;
            } catch (Throwable th) {
                try {
                    is.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (ZipException e) {
            throw new ZipFileException("The ZIP file might be corrupted", e);
        } catch (IOException e2) {
            throw new ZipFileException("General IO error", e2);
        }
    }

    public static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        while (true) {
            int n = is.read(buf, 0, buf.length);
            if (n != -1) {
                buffer.write(buf, 0, n);
            } else {
                return buffer.toByteArray();
            }
        }
    }
}
