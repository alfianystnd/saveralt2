package id.icapps.savera.service.devices.huami.miband5;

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

/* loaded from: classes15.dex */
public class MiBand5FirmwareInfo extends HuamiFirmwareInfo {
    public static final int FW_HEADER_OFFSET = 16;
    public static final byte[] FW_HEADER = {49, 0, 0, 0, 0, 0, 0, 0, 0, 0, -100, PebbleColor.VividViolet, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, ZeTimeConstants.CMD_AUTO_HEARTRATE, 0, 4};
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(29062, "1.0.0.76");
        crcToVersion.put(26302, "1.0.1.16");
        crcToVersion.put(26666, "1.0.1.32");
        crcToVersion.put(54599, "1.0.2.08");
        crcToVersion.put(23572, "1.0.2.24");
        crcToVersion.put(8009, "1.0.0.76");
        crcToVersion.put(47040, "1.0.1.16");
        crcToVersion.put(49094, "1.0.1.32");
        crcToVersion.put(18506, "1.0.2.08");
        crcToVersion.put(22895, "1.0.2.24");
        crcToVersion.put(31978, MiBandConst.MI_1);
    }

    public MiBand5FirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.equals(bytes, RES_HEADER, 9) || ArrayUtils.equals(bytes, NEWRES_HEADER, 13) || ArrayUtils.equals(bytes, NEWRES_HEADER, 9)) {
            return HuamiFirmwareType.RES_COMPRESSED;
        }
        if (ArrayUtils.equals(bytes, FW_HEADER, 16)) {
            if (searchString32BitAligned(bytes, HuamiConst.MI_BAND5_NAME)) {
                return HuamiFirmwareType.FIRMWARE;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, UIHH_HEADER) && (bytes[4] == 1 || bytes[4] == 2)) {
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
        return isHeaderValid() && device.getType() == DeviceType.MIBAND5;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
