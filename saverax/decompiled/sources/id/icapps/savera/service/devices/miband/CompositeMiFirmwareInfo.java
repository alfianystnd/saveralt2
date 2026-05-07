package id.icapps.savera.service.devices.miband;

import id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class CompositeMiFirmwareInfo<T extends AbstractMiFirmwareInfo> extends AbstractMiFirmwareInfo {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CompositeMiFirmwareInfo.class);
    private final T fw1Info;
    private final T fw2Info;

    /* JADX INFO: Access modifiers changed from: protected */
    public CompositeMiFirmwareInfo(byte[] wholeFirmwareBytes, T info1, T info2) {
        super(wholeFirmwareBytes);
        this.fw1Info = info1;
        this.fw2Info = info2;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public void checkValid() throws IllegalArgumentException {
        super.checkValid();
        if (getFirst().getFirmwareOffset() == getSecond().getFirmwareOffset()) {
            throw new IllegalArgumentException("Illegal firmware offsets: " + getLengthsOffsetsString());
        }
        if (getFirst().getFirmwareOffset() < 0 || getSecond().getFirmwareOffset() < 0 || getFirst().getFirmwareLength() <= 0 || getSecond().getFirmwareLength() <= 0) {
            throw new IllegalArgumentException("Illegal firmware offsets/lengths: " + getLengthsOffsetsString());
        }
        int firstEndIndex = getFirst().getFirmwareOffset() + getFirst().getFirmwareLength();
        if (getSecond().getFirmwareOffset() < firstEndIndex) {
            throw new IllegalArgumentException("Invalid firmware, second fw starts before first fw ends: " + firstEndIndex + "," + getSecond().getFirmwareOffset());
        }
        int secondEndIndex = getSecond().getFirmwareOffset();
        if (this.wholeFirmwareBytes.length < firstEndIndex || this.wholeFirmwareBytes.length < secondEndIndex) {
            throw new IllegalArgumentException("Invalid firmware size, or invalid offsets/lengths: " + getLengthsOffsetsString());
        }
        getFirst().checkValid();
        getSecond().checkValid();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public String getLengthsOffsetsString() {
        return getFirst().getFirmwareOffset() + "," + getFirst().getFirmwareLength() + "; " + getSecond().getFirmwareOffset() + "," + getSecond().getFirmwareLength();
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public T getFirst() {
        return this.fw1Info;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public T getSecond() {
        return this.fw2Info;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallySupportedFirmware() {
        try {
            if (isHeaderValid()) {
                return this.fw1Info.isGenerallySupportedFirmware() && this.fw2Info.isGenerallySupportedFirmware() && this.fw1Info.getFirmwareBytes().length > 0 && this.fw2Info.getFirmwareBytes().length > 0;
            }
            LOG.info("unrecognized header");
            return false;
        } catch (IllegalArgumentException ex) {
            LOG.warn("not supported 1S firmware: " + ex.getLocalizedMessage(), (Throwable) ex);
            return false;
        } catch (IndexOutOfBoundsException ex2) {
            LOG.warn("invalid firmware or bug: " + ex2.getLocalizedMessage(), (Throwable) ex2);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareOffset() {
        throw new UnsupportedOperationException("call this method on getFirmwareXInfo()");
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareLength() {
        throw new UnsupportedOperationException("call this method on getFirmwareXInfo()");
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareVersion() {
        throw new UnsupportedOperationException("call this method on getFirmwareXInfo()");
    }
}
