package id.icapps.savera.service.devices.miband;

import id.icapps.savera.util.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class AbstractMi1FirmwareInfo extends AbstractMiFirmwareInfo {
    private static final int MI1_FW_BASE_OFFSET = 1056;
    private static final int SINGLE_FW_HEADER_OFFSET = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractMi1FirmwareInfo.class);
    private static final byte[] SINGLE_FW_HEADER = {0, -104, 0, 32, -119, 4, 0, 32};

    protected abstract int getSupportedMajorVersion();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractMi1FirmwareInfo(byte[] wholeFirmwareBytes) {
        super(wholeFirmwareBytes);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isSingleMiBandFirmware() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareOffset() {
        return 0;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareLength() {
        return this.wholeFirmwareBytes.length;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareVersion() {
        return (this.wholeFirmwareBytes[getOffsetFirmwareVersionMajor()] << 24) | (this.wholeFirmwareBytes[getOffsetFirmwareVersionMinor()] << 16) | (this.wholeFirmwareBytes[getOffsetFirmwareVersionRevision()] << 8) | this.wholeFirmwareBytes[getOffsetFirmwareVersionBuild()];
    }

    private int getOffsetFirmwareVersionMajor() {
        return 1059;
    }

    private int getOffsetFirmwareVersionMinor() {
        return 1058;
    }

    private int getOffsetFirmwareVersionRevision() {
        return 1057;
    }

    private int getOffsetFirmwareVersionBuild() {
        return MI1_FW_BASE_OFFSET;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallySupportedFirmware() {
        try {
        } catch (IllegalArgumentException ex) {
            LOG.warn("invalid firmware or bug: " + ex.getLocalizedMessage(), (Throwable) ex);
        } catch (IndexOutOfBoundsException ex2) {
            LOG.warn("not supported firmware: " + ex2.getLocalizedMessage(), (Throwable) ex2);
        }
        if (!isHeaderValid()) {
            LOG.info("unrecognized header");
            return false;
        }
        int majorVersion = getFirmwareVersionMajor();
        if (majorVersion == getSupportedMajorVersion()) {
            return true;
        }
        LOG.info("Only major version " + getSupportedMajorVersion() + " is supported: " + majorVersion);
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isHeaderValid() {
        return ArrayUtils.equals(this.wholeFirmwareBytes, SINGLE_FW_HEADER, 0);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public void checkValid() throws IllegalArgumentException {
        super.checkValid();
        if (this.wholeFirmwareBytes.length < SINGLE_FW_HEADER.length) {
            throw new IllegalArgumentException("firmware too small: " + this.wholeFirmwareBytes.length);
        }
    }
}
