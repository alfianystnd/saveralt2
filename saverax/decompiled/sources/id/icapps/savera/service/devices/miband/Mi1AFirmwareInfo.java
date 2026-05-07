package id.icapps.savera.service.devices.miband;

import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class Mi1AFirmwareInfo extends AbstractMi1FirmwareInfo {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Mi1AFirmwareInfo.class);

    public static Mi1AFirmwareInfo getInstance(byte[] wholeFirmwareBytes) {
        Mi1AFirmwareInfo info = new Mi1AFirmwareInfo(wholeFirmwareBytes);
        if (info.isGenerallySupportedFirmware()) {
            return info;
        }
        LOG.info("firmware not supported");
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Mi1AFirmwareInfo(byte[] wholeFirmwareBytes) {
        super(wholeFirmwareBytes);
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMi1FirmwareInfo
    protected int getSupportedMajorVersion() {
        return 5;
    }

    @Override // id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        String hwVersion = device.getModel();
        return MiBandConst.MI_1A.equals(hwVersion);
    }
}
