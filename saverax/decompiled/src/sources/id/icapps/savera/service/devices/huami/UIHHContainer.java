package id.icapps.savera.service.devices.huami;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.util.CheckSums;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class UIHHContainer {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UIHHContainer.class);
    public static final byte[] UIHH_HEADER = {ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 73, HPlusConstants.CMD_SET_UNITS, HPlusConstants.CMD_SET_UNITS};
    public List<FileEntry> files = new ArrayList();

    public List<FileEntry> getFiles() {
        return this.files;
    }

    public byte[] getFile(FileType fileType) {
        for (FileEntry file : this.files) {
            if (file.getType() == fileType) {
                return file.getContent();
            }
        }
        return null;
    }

    public void addFile(FileType type, byte[] bytes) {
        this.files.add(new FileEntry(type, bytes));
    }

    public byte[] toRawBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        for (FileEntry file : this.files) {
            try {
                baos.write(file.buildHeader());
                baos.write(file.getContent());
            } catch (IOException e) {
                LOG.error("Failed to generate UIHH bytes", (Throwable) e);
                return null;
            }
        }
        byte[] contentBytes = baos.toByteArray();
        byte[] headerBytes = buildHeader(contentBytes);
        return ArrayUtils.addAll(headerBytes, contentBytes);
    }

    public static UIHHContainer fromRawBytes(byte[] bytes) {
        if (bytes.length < 32) {
            LOG.error("bytes array too small {}", Integer.valueOf(bytes.length));
            return null;
        }
        if (!id.icapps.savera.util.ArrayUtils.startsWith(bytes, UIHH_HEADER)) {
            LOG.error("UIHH header not found");
            return null;
        }
        int crc32 = BLETypeConversions.toUint32(ArrayUtils.subarray(bytes, 12, 16));
        int length = BLETypeConversions.toUint32(ArrayUtils.subarray(bytes, 22, 26));
        if (length + 32 != bytes.length) {
            LOG.error("Length mismatch between header and bytes: {}/{}", Integer.valueOf(length), Integer.valueOf(bytes.length));
            return null;
        }
        if (crc32 != CheckSums.getCRC32(ArrayUtils.subarray(bytes, 32, bytes.length))) {
            LOG.error("CRC mismatch for content");
            return null;
        }
        int i = 32;
        UIHHContainer ret = new UIHHContainer();
        while (i < bytes.length) {
            if (i + 10 >= bytes.length) {
                LOG.error("Not enough bytes remaining");
                return null;
            }
            if (bytes[i] != 1) {
                LOG.error("Expected 1 at position {}", Integer.valueOf(i));
                return null;
            }
            int i2 = i + 1;
            FileType type = FileType.fromValue(bytes[i2]);
            if (type == null) {
                LOG.error("Unknown type byte {} at position {}", String.format("0x%x", Byte.valueOf(bytes[i2]), Integer.valueOf(i2)));
                return null;
            }
            int i3 = i2 + 1;
            int fileLength = BLETypeConversions.toUint32(ArrayUtils.subarray(bytes, i3, i3 + 4));
            int i4 = i3 + 4;
            int fileCrc32 = BLETypeConversions.toUint32(ArrayUtils.subarray(bytes, i4, i4 + 4));
            int i5 = i4 + 4;
            if (i5 + fileLength > bytes.length) {
                LOG.error("Not enough bytes remaining to read a {} byte file", Integer.valueOf(fileLength));
                return null;
            }
            byte[] fileContent = ArrayUtils.subarray(bytes, i5, i5 + fileLength);
            if (fileCrc32 != CheckSums.getCRC32(fileContent)) {
                LOG.error("CRC mismatch for {}", type);
                return null;
            }
            i = i5 + fileLength;
            ret.getFiles().add(new FileEntry(type, fileContent));
        }
        return ret;
    }

    private static byte[] buildHeader(byte[] content) {
        ByteBuffer buf = ByteBuffer.allocate(32);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put(UIHH_HEADER);
        buf.put(new byte[]{4, 0, 0, 0, 0, 0, 0, 1});
        buf.putInt(CheckSums.getCRC32(content));
        buf.put(new byte[]{0, 0, 0, 0, 0, 0});
        buf.putInt(content.length);
        buf.put(new byte[]{0, 0, 0, 0, 0, 0});
        return buf.array();
    }

    /* loaded from: classes9.dex */
    public enum FileType {
        FIRMWARE_ZIP(HuamiFirmwareType.FIRMWARE.getValue(), "firmware.zip"),
        FIRMWARE_CHANGELOG(16, "changelog.txt"),
        GPS_ALM_BIN(HuamiFirmwareType.GPS_ALMANAC.getValue(), "gps_alm.bin"),
        GLN_ALM_BIN(15, "gln_alm.bin"),
        LLE_BDS_LLE(134, "lle_bds.lle"),
        LLE_GPS_LLE(135, "lle_gps.lle"),
        LLE_GLO_LLE(SyslogConstants.LOG_LOCAL1, "lle_glo.lle"),
        LLE_GAL_LLE(137, "lle_gal.lle"),
        LLE_QZSS_LLE(138, "lle_qzss.lle"),
        AGPS_EPO_GR_3(-116, "EPO_GR_3.DAT"),
        AGPS_EPO_GAL_7(-115, "EPO_GAL_7.DAT"),
        AGPS_EPO_BDS_3(-114, "EPO_BDS_3.DAT");

        private final String name;
        private final byte value;

        FileType(int value, String name) {
            this.value = (byte) value;
            this.name = name;
        }

        public byte getValue() {
            return this.value;
        }

        public static FileType fromValue(byte value) {
            for (FileType fileType : values()) {
                if (fileType.getValue() == value) {
                    return fileType;
                }
            }
            return null;
        }
    }

    /* loaded from: classes9.dex */
    public static class FileEntry {
        private final byte[] content;
        private final FileType type;

        public FileEntry(FileType type, byte[] content) {
            this.type = type;
            this.content = content;
        }

        public FileType getType() {
            return this.type;
        }

        public byte[] getContent() {
            return this.content;
        }

        public byte[] buildHeader() {
            ByteBuffer buf = ByteBuffer.allocate(10);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            buf.put((byte) 1);
            buf.put(this.type.getValue());
            buf.putInt(this.content.length);
            buf.putInt(CheckSums.getCRC32(this.content));
            return buf.array();
        }
    }
}
