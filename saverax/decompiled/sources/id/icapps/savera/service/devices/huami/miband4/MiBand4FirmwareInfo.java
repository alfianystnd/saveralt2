package id.icapps.savera.service.devices.huami.miband4;

import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes16.dex */
public class MiBand4FirmwareInfo extends HuamiFirmwareInfo {
    public static final int FW_HEADER_OFFSET = 16;
    public static final byte[] FW_HEADER = {49, 0, 0, 0, 0, 0, 0, 0, 0, 0, -100, PebbleColor.VividViolet, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, ZeTimeConstants.CMD_AUTO_HEARTRATE, 0, 4};
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(8969, "1.0.5.22");
        crcToVersion.put(43437, "1.0.5.66");
        crcToVersion.put(31632, "1.0.6.00");
        crcToVersion.put(6856, "1.0.7.14");
        crcToVersion.put(50145, "1.0.7.60");
        crcToVersion.put(22570, "1.0.9.48-58");
        crcToVersion.put(27412, "1.0.5.22");
        crcToVersion.put(5466, "1.0.5.66");
        crcToVersion.put(20047, "1.0.6.00");
        crcToVersion.put(62914, "1.0.7.14");
        crcToVersion.put(17303, "1.0.7.60");
        crcToVersion.put(57922, "1.0.9.58");
        crcToVersion.put(31978, MiBandConst.MI_1);
    }

    public MiBand4FirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.equals(bytes, RES_HEADER, 9) || ArrayUtils.equals(bytes, NEWRES_HEADER, 13) || ArrayUtils.equals(bytes, NEWRES_HEADER, 9)) {
            return HuamiFirmwareType.RES_COMPRESSED;
        }
        if (ArrayUtils.equals(bytes, FW_HEADER, 16)) {
            if (searchString32BitAligned(bytes, HuamiConst.MI_BAND4_NAME)) {
                return HuamiFirmwareType.FIRMWARE;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, WATCHFACE_HEADER)) {
            return HuamiFirmwareType.WATCHFACE;
        }
        if (ArrayUtils.startsWith(bytes, NEWFT_HEADER) && (bytes[10] == 3 || bytes[10] == 6)) {
            return HuamiFirmwareType.FONT;
        }
        if (ArrayUtils.startsWith(bytes, RES_HEADER)) {
            return HuamiFirmwareType.RES;
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.MIBAND4;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
