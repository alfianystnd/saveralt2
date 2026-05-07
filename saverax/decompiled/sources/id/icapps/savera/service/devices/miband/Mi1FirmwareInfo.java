package id.icapps.savera.service.devices.miband;

import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Mi1FirmwareInfo extends AbstractMi1FirmwareInfo {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Mi1FirmwareInfo.class);

    public static Mi1FirmwareInfo getInstance(byte[] wholeFirmwareBytes) {
        Mi1FirmwareInfo info = new Mi1FirmwareInfo(wholeFirmwareBytes);
        if (info.isGenerallySupportedFirmware()) {
            return info;
        }
        LOG.info("firmware not supported");
        return null;
    }

    protected Mi1FirmwareInfo(byte[] wholeFirmwareBytes) {
        super(wholeFirmwareBytes);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMi1FirmwareInfo
    protected int getSupportedMajorVersion() {
        return 1;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        String hwVersion = device.getModel();
        return MiBandConst.MI_1.equals(hwVersion);
    }
}
