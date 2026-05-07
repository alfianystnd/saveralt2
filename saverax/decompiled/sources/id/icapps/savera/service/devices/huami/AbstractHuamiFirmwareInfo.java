package id.icapps.savera.service.devices.huami;

import android.graphics.Bitmap;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;

/* loaded from: classes9.dex */
public abstract class AbstractHuamiFirmwareInfo {
    private byte[] bytes;
    private int crc16;
    private int crc32;
    protected HuamiFirmwareType firmwareType;

    protected abstract HuamiFirmwareType determineFirmwareType(byte[] bArr);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract Map<Integer, String> getCrcMap();

    public abstract boolean isGenerallyCompatibleWith(GBDevice gBDevice);

    public abstract String toVersion(int i);

    public AbstractHuamiFirmwareInfo(byte[] bytes) {
        setBytes(bytes);
        this.firmwareType = determineFirmwareType(bytes);
    }

    public boolean isHeaderValid() {
        return getFirmwareType() != HuamiFirmwareType.INVALID;
    }

    public void checkValid() throws IllegalArgumentException {
    }

    public int[] getWhitelistedVersions() {
        return ArrayUtils.toIntArray(getCrcMap().keySet());
    }

    public int getSize() {
        return this.bytes.length;
    }

    public byte[] getBytes() {
        return this.bytes;
    }

    public int getCrc16() {
        return this.crc16;
    }

    public int getCrc32() {
        return this.crc32;
    }

    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
        this.crc16 = CheckSums.getCRC16(bytes);
        this.crc32 = CheckSums.getCRC32(bytes);
    }

    public int getFirmwareVersion() {
        return getCrc16();
    }

    public HuamiFirmwareType getFirmwareType() {
        return this.firmwareType;
    }

    public void unsetFwBytes() {
        this.bytes = null;
    }

    public Bitmap getPreview() {
        return null;
    }

    public static boolean searchString32BitAligned(byte[] fwbytes, String findString) {
        ByteBuffer stringBuf = ByteBuffer.wrap((findString + "\u0000").getBytes());
        stringBuf.order(ByteOrder.BIG_ENDIAN);
        int[] findArray = new int[stringBuf.remaining() / 4];
        for (int i = 0; i < findArray.length; i++) {
            findArray[i] = stringBuf.getInt();
        }
        ByteBuffer buf = ByteBuffer.wrap(fwbytes);
        buf.order(ByteOrder.BIG_ENDIAN);
        while (buf.remaining() > 3) {
            int arrayPos = 0;
            while (arrayPos < findArray.length && buf.remaining() > 3 && buf.getInt() == findArray[arrayPos]) {
                arrayPos++;
            }
            if (arrayPos == findArray.length) {
                return true;
            }
        }
        return false;
    }
}
