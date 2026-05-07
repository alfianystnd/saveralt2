package id.icapps.savera.service.devices.miband;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Mi1SFirmwareInfoFW1 extends AbstractMi1SFirmwareInfo {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Mi1SFirmwareInfoFW1.class);
    private static final int MI1S_FW_BASE_OFFSET = 1092;

    /* JADX INFO: Access modifiers changed from: package-private */
    public Mi1SFirmwareInfoFW1(byte[] wholeFirmwareBytes) {
        super(wholeFirmwareBytes);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isHeaderValid() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareOffset() {
        return ((this.wholeFirmwareBytes[12] & 255) << 24) | ((this.wholeFirmwareBytes[13] & 255) << 16) | ((this.wholeFirmwareBytes[14] & 255) << 8) | (this.wholeFirmwareBytes[15] & 255);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareLength() {
        return ((this.wholeFirmwareBytes[16] & 255) << 24) | ((this.wholeFirmwareBytes[17] & 255) << 16) | ((this.wholeFirmwareBytes[18] & 255) << 8) | (this.wholeFirmwareBytes[19] & 255);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public int getFirmwareVersion() {
        return ((this.wholeFirmwareBytes[8] & 255) << 24) | ((this.wholeFirmwareBytes[9] & 255) << 16) | ((this.wholeFirmwareBytes[10] & 255) << 8) | (this.wholeFirmwareBytes[11] & 255);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallySupportedFirmware() {
        try {
            int majorVersion = getFirmwareVersionMajor();
            if (majorVersion == 4) {
                return true;
            }
            LOG.warn("Only major version 4 is supported for 1S fw1: " + majorVersion);
            return false;
        } catch (IllegalArgumentException ex) {
            LOG.warn("not supported 1S firmware 1: " + ex.getLocalizedMessage(), (Throwable) ex);
            return false;
        }
    }
}
