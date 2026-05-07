package id.icapps.savera.util;

import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.bouncycastle.shaded.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class GBTarFile {
    public static final int TAR_BLOCK_SIZE = 512;
    public static final int TAR_HEADER_FILE_NAME_LENGTH = 100;
    public static final int TAR_HEADER_FILE_NAME_OFFSET = 0;
    public static final int TAR_HEADER_FILE_SIZE_LENGTH = 12;
    public static final int TAR_HEADER_FILE_SIZE_OFFSET = 124;
    public static final int TAR_MAGIC_BYTES_OFFSET = 257;
    private final byte[] tarBytes;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBTarFile.class);
    public static final byte[] TAR_MAGIC_BYTES = {MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 115, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, MakibesHR3Constants.CMD_SEND_NOTIFICATION, 0};

    public GBTarFile(byte[] tarBytes) {
        this.tarBytes = tarBytes;
    }

    public static boolean isTarFile(byte[] data) {
        return ArrayUtils.equals(data, TAR_MAGIC_BYTES, 257);
    }

    public List<String> listFileNames() {
        List<String> fileNames = new ArrayList<>();
        for (TarHeader header : listHeaders()) {
            fileNames.add(header.fileName);
        }
        return fileNames;
    }

    public boolean containsFile(String fileName) {
        for (TarHeader header : listHeaders()) {
            if (fileName.equals(header.fileName)) {
                return true;
            }
        }
        return false;
    }

    private List<TarHeader> listHeaders() {
        List<TarHeader> headers = new ArrayList<>();
        int offset = 0;
        while (ArrayUtils.equals(this.tarBytes, TAR_MAGIC_BYTES, offset + 257)) {
            TarHeader tarHeader = new TarHeader(Arrays.copyOfRange(this.tarBytes, offset, offset + 512));
            headers.add(tarHeader);
            offset += ((((tarHeader.fileSize + 512) - 1) / 512) + 1) * 512;
        }
        return headers;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes3.dex */
    public static class TarHeader {
        final String fileName;
        final int fileSize;

        public TarHeader(byte[] header) {
            this.fileName = parseString(header, 0, 100);
            this.fileSize = Integer.parseInt(parseString(header, 124, 12).trim(), 8);
        }

        private static String parseString(byte[] data, int offset, int maxLength) {
            int length = 0;
            while (length < maxLength && offset + length < data.length && data[offset + length] != 0) {
                length++;
            }
            return new String(data, offset, length, StandardCharsets.US_ASCII);
        }
    }
}
