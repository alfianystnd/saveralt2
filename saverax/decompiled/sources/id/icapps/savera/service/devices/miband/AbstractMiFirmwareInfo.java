package id.icapps.savera.service.devices.miband;

import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;

/* loaded from: classes9.dex */
public abstract class AbstractMiFirmwareInfo {
    protected byte[] wholeFirmwareBytes;

    public abstract int getFirmwareLength();

    public abstract int getFirmwareOffset();

    public abstract int getFirmwareVersion();

    public abstract boolean isGenerallyCompatibleWith(GBDevice gBDevice);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract boolean isGenerallySupportedFirmware();

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract boolean isHeaderValid();

    public abstract boolean isSingleMiBandFirmware();

    public static AbstractMiFirmwareInfo determineFirmwareInfoFor(byte[] wholeFirmwareBytes) {
        AbstractMiFirmwareInfo[] candidates = getFirmwareInfoCandidatesFor(wholeFirmwareBytes);
        if (candidates.length == 0) {
            throw new IllegalArgumentException("Unsupported data (maybe not even a firmware?).");
        }
        if (candidates.length == 1) {
            return candidates[0];
        }
        throw new IllegalArgumentException("don't know for which device the firmware is, matches multiple devices");
    }

    private static AbstractMiFirmwareInfo[] getFirmwareInfoCandidatesFor(byte[] wholeFirmwareBytes) {
        AbstractMiFirmwareInfo[] candidates = new AbstractMiFirmwareInfo[3];
        int i = 0;
        Mi1FirmwareInfo mi1Info = Mi1FirmwareInfo.getInstance(wholeFirmwareBytes);
        if (mi1Info != null) {
            int i2 = 0 + 1;
            candidates[0] = mi1Info;
            i = i2;
        }
        Mi1AFirmwareInfo mi1aInfo = Mi1AFirmwareInfo.getInstance(wholeFirmwareBytes);
        if (mi1aInfo != null) {
            candidates[i] = mi1aInfo;
            i++;
        }
        Mi1SFirmwareInfo mi1sInfo = Mi1SFirmwareInfo.getInstance(wholeFirmwareBytes);
        if (mi1sInfo != null) {
            candidates[i] = mi1sInfo;
            i++;
        }
        return (AbstractMiFirmwareInfo[]) Arrays.copyOfRange(candidates, 0, i);
    }

    public AbstractMiFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.wholeFirmwareBytes = wholeFirmwareBytes;
    }

    public byte[] getFirmwareBytes() {
        return Arrays.copyOfRange(this.wholeFirmwareBytes, getFirmwareOffset(), getFirmwareOffset() + getFirmwareLength());
    }

    public int getFirmwareVersionMajor() {
        int version = getFirmwareVersion();
        if (version > 0) {
            return version >> 24;
        }
        throw new IllegalArgumentException("bad firmware version: " + version);
    }

    public void checkValid() throws IllegalArgumentException {
    }

    public AbstractMiFirmwareInfo getFirst() {
        if (isSingleMiBandFirmware()) {
            return this;
        }
        throw new UnsupportedOperationException(getClass().getName() + " must override getFirst() and getSecond()");
    }

    public AbstractMiFirmwareInfo getSecond() {
        if (isSingleMiBandFirmware()) {
            throw new UnsupportedOperationException(getClass().getName() + " only supports on firmware");
        }
        throw new UnsupportedOperationException(getClass().getName() + " must override getFirst() and getSecond()");
    }
}
