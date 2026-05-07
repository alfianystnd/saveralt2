package id.icapps.savera.service.devices.huami.amazfitneo;

import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes6.dex */
public class AmazfitNeoFirmwareInfo extends HuamiFirmwareInfo {
    public static final int FW_HEADER_OFFSET = 144;
    public static final byte[] FW_HEADER = {6, 104, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 104, -124, 104, -63, 104, 2, MakibesHR3Constants.RPRT_BATTERY, 1, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 1, MakibesHR3Constants.RPRT_BATTERY, 65, ColmiR0xConstants.CMD_MANUAL_HEART_RATE};
    private static Map<Integer, String> crcToVersion = new HashMap();

    public AmazfitNeoFirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.equals(bytes, FW_HEADER, 144)) {
            if (searchString32BitAligned(bytes, HuamiConst.AMAZFIT_NEO_NAME)) {
                return HuamiFirmwareType.FIRMWARE;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, FT_HEADER)) {
            return HuamiFirmwareType.FONT;
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.AMAZFITNEO;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiFirmwareInfo
    protected String searchFirmwareVersion(byte[] fwbytes) {
        return null;
    }
}
