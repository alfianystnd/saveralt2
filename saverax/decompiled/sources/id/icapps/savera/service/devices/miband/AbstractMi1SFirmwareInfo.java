package id.icapps.savera.service.devices.miband;

import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes9.dex */
public abstract class AbstractMi1SFirmwareInfo extends AbstractMiFirmwareInfo {
    public AbstractMi1SFirmwareInfo(byte[] wholeFirmwareBytes) {
        super(wholeFirmwareBytes);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return MiBandConst.MI_1S.equals(device.getModel());
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isSingleMiBandFirmware() {
        return false;
    }
}
