package no.nordicsemi.android.dfu.internal;

import android.util.Log;
import com.google.gson.Gson;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import no.nordicsemi.android.dfu.internal.manifest.FileInfo;
import no.nordicsemi.android.dfu.internal.manifest.Manifest;
import no.nordicsemi.android.dfu.internal.manifest.ManifestFile;
import no.nordicsemi.android.dfu.internal.manifest.SoftDeviceBootloaderFileInfo;

/* loaded from: classes19.dex */
public class ArchiveInputStream extends InputStream {
    private static final String APPLICATION_BIN = "application.bin";
    private static final String APPLICATION_HEX = "application.hex";
    private static final String APPLICATION_INIT = "application.dat";
    private static final String BOOTLOADER_BIN = "bootloader.bin";
    private static final String BOOTLOADER_HEX = "bootloader.hex";
    private static final String MANIFEST = "manifest.json";
    private static final String SOFTDEVICE_BIN = "softdevice.bin";
    private static final String SOFTDEVICE_HEX = "softdevice.hex";
    private static final String SYSTEM_INIT = "system.dat";
    private static final String TAG = "DfuArchiveInputStream";
    private byte[] applicationBytes;
    private byte[] applicationInitBytes;
    private int applicationSize;
    private byte[] bootloaderBytes;
    private int bootloaderSize;
    private int bytesRead;
    private int bytesReadFromCurrentSource;
    private int bytesReadFromMarkedSource;
    private final CRC32 crc32;
    private byte[] currentSource;
    private final Map<String, byte[]> entries;
    private Manifest manifest;
    private byte[] markedSource;
    private byte[] softDeviceAndBootloaderBytes;
    private byte[] softDeviceBytes;
    private int softDeviceSize;
    private byte[] systemInitBytes;
    private int type;
    private final ZipInputStream zipInputStream;

    public ArchiveInputStream(InputStream stream, int mbrSize, int types) throws IOException {
        if (stream.available() > 10485760) {
            throw new IOException("File too large: " + stream.available() + " bytes (max 10 MB)");
        }
        this.zipInputStream = new ZipInputStream(stream);
        this.crc32 = new CRC32();
        this.entries = new HashMap();
        this.bytesRead = 0;
        this.bytesReadFromCurrentSource = 0;
        try {
            parseZip(mbrSize);
            boolean valid = false;
            if (this.manifest != null) {
                if (this.manifest.getApplicationInfo() != null && (types == 0 || (types & 4) > 0)) {
                    FileInfo application = this.manifest.getApplicationInfo();
                    this.applicationBytes = this.entries.get(application.getBinFileName());
                    this.applicationInitBytes = this.entries.get(application.getDatFileName());
                    if (this.applicationBytes == null) {
                        throw new IOException("Application file " + application.getBinFileName() + " not found.");
                    }
                    this.applicationSize = this.applicationBytes.length;
                    this.currentSource = this.applicationBytes;
                    valid = true;
                }
                if (this.manifest.getBootloaderInfo() != null && (types == 0 || (types & 2) > 0)) {
                    if (this.systemInitBytes != null) {
                        throw new IOException("Manifest: softdevice and bootloader specified. Use softdevice_bootloader instead.");
                    }
                    FileInfo bootloader = this.manifest.getBootloaderInfo();
                    this.bootloaderBytes = this.entries.get(bootloader.getBinFileName());
                    this.systemInitBytes = this.entries.get(bootloader.getDatFileName());
                    if (this.bootloaderBytes == null) {
                        throw new IOException("Bootloader file " + bootloader.getBinFileName() + " not found.");
                    }
                    this.bootloaderSize = this.bootloaderBytes.length;
                    this.currentSource = this.bootloaderBytes;
                    valid = true;
                }
                if (this.manifest.getSoftdeviceInfo() != null && (types == 0 || (types & 1) > 0)) {
                    FileInfo softdevice = this.manifest.getSoftdeviceInfo();
                    this.softDeviceBytes = this.entries.get(softdevice.getBinFileName());
                    this.systemInitBytes = this.entries.get(softdevice.getDatFileName());
                    if (this.softDeviceBytes == null) {
                        throw new IOException("SoftDevice file " + softdevice.getBinFileName() + " not found.");
                    }
                    this.softDeviceSize = this.softDeviceBytes.length;
                    this.currentSource = this.softDeviceBytes;
                    valid = true;
                }
                if (this.manifest.getSoftdeviceBootloaderInfo() != null && (types == 0 || ((types & 1) > 0 && (types & 2) > 0))) {
                    if (this.systemInitBytes != null) {
                        throw new IOException("Manifest: The softdevice_bootloader may not be used together with softdevice or bootloader.");
                    }
                    SoftDeviceBootloaderFileInfo system = this.manifest.getSoftdeviceBootloaderInfo();
                    this.softDeviceAndBootloaderBytes = this.entries.get(system.getBinFileName());
                    this.systemInitBytes = this.entries.get(system.getDatFileName());
                    if (this.softDeviceAndBootloaderBytes == null) {
                        throw new IOException("File " + system.getBinFileName() + " not found.");
                    }
                    this.softDeviceSize = system.getSoftdeviceSize();
                    this.bootloaderSize = system.getBootloaderSize();
                    this.currentSource = this.softDeviceAndBootloaderBytes;
                    valid = true;
                }
                if (!valid) {
                    throw new IOException("Manifest file must specify at least one file.");
                }
            } else {
                if (types == 0 || (types & 4) > 0) {
                    this.applicationBytes = this.entries.get(APPLICATION_HEX);
                    if (this.applicationBytes == null) {
                        this.applicationBytes = this.entries.get(APPLICATION_BIN);
                    }
                    if (this.applicationBytes != null) {
                        this.applicationSize = this.applicationBytes.length;
                        this.applicationInitBytes = this.entries.get(APPLICATION_INIT);
                        this.currentSource = this.applicationBytes;
                        valid = true;
                    }
                }
                if (types == 0 || (types & 2) > 0) {
                    this.bootloaderBytes = this.entries.get(BOOTLOADER_HEX);
                    if (this.bootloaderBytes == null) {
                        this.bootloaderBytes = this.entries.get(BOOTLOADER_BIN);
                    }
                    if (this.bootloaderBytes != null) {
                        this.bootloaderSize = this.bootloaderBytes.length;
                        this.systemInitBytes = this.entries.get(SYSTEM_INIT);
                        this.currentSource = this.bootloaderBytes;
                        valid = true;
                    }
                }
                if (types == 0 || (types & 1) > 0) {
                    this.softDeviceBytes = this.entries.get(SOFTDEVICE_HEX);
                    if (this.softDeviceBytes == null) {
                        this.softDeviceBytes = this.entries.get(SOFTDEVICE_BIN);
                    }
                    if (this.softDeviceBytes != null) {
                        this.softDeviceSize = this.softDeviceBytes.length;
                        this.systemInitBytes = this.entries.get(SYSTEM_INIT);
                        this.currentSource = this.softDeviceBytes;
                        valid = true;
                    }
                }
                if (!valid) {
                    throw new IOException("The ZIP file must contain an Application, a Soft Device and/or a Bootloader.");
                }
            }
            mark(0);
        } finally {
            this.type = getContentType();
            this.zipInputStream.close();
        }
    }

    private String validateFilename(String filename, String intendedDir) throws IOException {
        File f = new File(filename);
        String canonicalPath = f.getCanonicalPath();
        File iD = new File(intendedDir);
        String canonicalID = iD.getCanonicalPath();
        if (canonicalPath.startsWith(canonicalID)) {
            return canonicalPath.substring(1);
        }
        throw new IllegalStateException("File is outside extraction target directory.");
    }

    private void parseZip(int mbrSize) throws IOException {
        byte[] buffer = new byte[1024];
        String manifestData = null;
        while (true) {
            ZipEntry ze = this.zipInputStream.getNextEntry();
            if (ze == null) {
                break;
            }
            String filename = validateFilename(ze.getName(), ".");
            if (ze.isDirectory()) {
                Log.w(TAG, "A directory found in the ZIP: " + filename + "!");
            } else {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                while (true) {
                    int count = this.zipInputStream.read(buffer);
                    if (count == -1) {
                        break;
                    } else {
                        baos.write(buffer, 0, count);
                    }
                }
                byte[] source = baos.toByteArray();
                if (filename.toLowerCase(Locale.US).endsWith("hex")) {
                    HexInputStream is = new HexInputStream(source, mbrSize);
                    source = new byte[is.available()];
                    is.read(source);
                    is.close();
                }
                if (MANIFEST.equals(filename)) {
                    manifestData = new String(source, StandardCharsets.UTF_8);
                } else {
                    this.entries.put(filename, source);
                }
            }
        }
        if (this.entries.isEmpty()) {
            throw new FileNotFoundException("No files found in the ZIP. Check if the URI provided is valid and the ZIP contains required files on root level, not in a directory.");
        }
        if (manifestData != null) {
            ManifestFile manifestFile = (ManifestFile) new Gson().fromJson(manifestData, ManifestFile.class);
            this.manifest = manifestFile.getManifest();
            if (this.manifest == null) {
                Log.w(TAG, "Manifest failed to be parsed. Did you add \n-keep class no.nordicsemi.android.dfu.** { *; }\nto your proguard rules?");
                return;
            }
            return;
        }
        Log.w(TAG, "Manifest not found in the ZIP. It is recommended to use a distribution file created with: https://github.com/NordicSemiconductor/pc-nrfutil/ (for Legacy DFU use version 0.5.x)");
    }

    @Override // java.io.InputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        this.softDeviceBytes = null;
        this.bootloaderBytes = null;
        this.applicationBytes = null;
        this.softDeviceAndBootloaderBytes = null;
        this.applicationSize = 0;
        this.bootloaderSize = 0;
        this.softDeviceSize = 0;
        this.currentSource = null;
        this.bytesReadFromCurrentSource = 0;
        this.bytesRead = 0;
        this.zipInputStream.close();
    }

    @Override // java.io.InputStream
    public long skip(long n) {
        return 0L;
    }

    @Override // java.io.InputStream
    public int read() {
        byte[] buffer = new byte[1];
        if (read(buffer) == -1) {
            return -1;
        }
        return buffer[0] & 255;
    }

    @Override // java.io.InputStream
    public int read(byte[] buffer) {
        return read(buffer, 0, buffer.length);
    }

    @Override // java.io.InputStream
    public int read(byte[] buffer, int offset, int length) {
        int size = rawRead(buffer, offset, length);
        if (length > size && startNextFile() != null) {
            return rawRead(buffer, offset + size, length - size) + size;
        }
        return size;
    }

    private int rawRead(byte[] buffer, int offset, int length) {
        if (this.currentSource == null || offset < 0 || length < 0) {
            return -1;
        }
        int maxSize = this.currentSource.length - this.bytesReadFromCurrentSource;
        int size = Math.min(length, maxSize);
        System.arraycopy(this.currentSource, this.bytesReadFromCurrentSource, buffer, offset, size);
        this.bytesReadFromCurrentSource += size;
        this.bytesRead += size;
        this.crc32.update(buffer, offset, size);
        return size;
    }

    @Override // java.io.InputStream
    public boolean markSupported() {
        return true;
    }

    @Override // java.io.InputStream
    public void mark(int readlimit) {
        this.markedSource = this.currentSource;
        this.bytesReadFromMarkedSource = this.bytesReadFromCurrentSource;
    }

    @Override // java.io.InputStream
    public void reset() {
        this.currentSource = this.markedSource;
        int i = this.bytesReadFromMarkedSource;
        this.bytesReadFromCurrentSource = i;
        this.bytesRead = i;
        this.crc32.reset();
        if (this.currentSource == this.bootloaderBytes && this.softDeviceBytes != null) {
            this.crc32.update(this.softDeviceBytes);
            this.bytesRead += this.softDeviceSize;
        }
        if (this.currentSource != null && this.bytesReadFromCurrentSource > 0) {
            this.crc32.update(this.currentSource, 0, this.bytesReadFromCurrentSource);
        }
    }

    public void fullReset() {
        if (this.softDeviceBytes != null && this.bootloaderBytes != null && this.currentSource == this.bootloaderBytes) {
            this.currentSource = this.softDeviceBytes;
        }
        this.bytesReadFromCurrentSource = 0;
        mark(0);
        reset();
    }

    public int getBytesRead() {
        return this.bytesRead;
    }

    public long getCrc32() {
        return this.crc32.getValue();
    }

    public int getContentType() {
        this.type = 0;
        if (this.softDeviceAndBootloaderBytes != null) {
            this.type |= 3;
        }
        if (this.softDeviceSize > 0) {
            this.type |= 1;
        }
        if (this.bootloaderSize > 0) {
            this.type |= 2;
        }
        if (this.applicationSize > 0) {
            this.type |= 4;
        }
        return this.type;
    }

    public int setContentType(int type) {
        this.type = type;
        if ((type & 4) > 0 && this.applicationBytes == null) {
            this.type &= -5;
        }
        if ((type & 3) == 3) {
            if (this.softDeviceBytes == null && this.softDeviceAndBootloaderBytes == null) {
                this.type &= -2;
            }
            if (this.bootloaderBytes == null && this.softDeviceAndBootloaderBytes == null) {
                this.type &= -2;
            }
        } else if (this.softDeviceAndBootloaderBytes != null) {
            this.type &= -4;
        }
        if ((type & 3) > 0 && this.softDeviceAndBootloaderBytes != null) {
            this.currentSource = this.softDeviceAndBootloaderBytes;
        } else if ((type & 1) > 0) {
            this.currentSource = this.softDeviceBytes;
        } else if ((type & 2) > 0) {
            this.currentSource = this.bootloaderBytes;
        } else if ((type & 4) > 0) {
            this.currentSource = this.applicationBytes;
        }
        this.bytesReadFromCurrentSource = 0;
        mark(0);
        reset();
        return this.type;
    }

    private byte[] startNextFile() {
        byte[] ret;
        if (this.currentSource == this.softDeviceBytes && this.bootloaderBytes != null && (this.type & 2) > 0) {
            ret = this.bootloaderBytes;
            this.currentSource = ret;
        } else {
            byte[] ret2 = this.currentSource;
            if (ret2 != this.applicationBytes && this.applicationBytes != null && (this.type & 4) > 0) {
                ret = this.applicationBytes;
                this.currentSource = ret;
            } else {
                ret = null;
                this.currentSource = null;
            }
        }
        this.bytesReadFromCurrentSource = 0;
        return ret;
    }

    @Override // java.io.InputStream
    public int available() {
        if (this.softDeviceAndBootloaderBytes != null && this.softDeviceSize == 0 && this.bootloaderSize == 0 && (this.type & 3) > 0) {
            return (this.softDeviceAndBootloaderBytes.length + applicationImageSize()) - this.bytesRead;
        }
        return ((softDeviceImageSize() + bootloaderImageSize()) + applicationImageSize()) - this.bytesRead;
    }

    public int softDeviceImageSize() {
        if ((this.type & 1) > 0) {
            return this.softDeviceSize;
        }
        return 0;
    }

    public int bootloaderImageSize() {
        if ((this.type & 2) > 0) {
            return this.bootloaderSize;
        }
        return 0;
    }

    public int applicationImageSize() {
        if ((this.type & 4) > 0) {
            return this.applicationSize;
        }
        return 0;
    }

    public byte[] getSystemInit() {
        return this.systemInitBytes;
    }

    public byte[] getApplicationInit() {
        return this.applicationInitBytes;
    }

    public boolean isSecureDfuRequired() {
        return this.manifest != null && this.manifest.isSecureDfuRequired();
    }
}
