package id.icapps.savera.service.devices.huami.miband6;

import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes14.dex */
public class MiBand6FirmwareInfo extends HuamiFirmwareInfo {
    public static final int FW_HEADER_OFFSET = 16;
    public static final byte[] FW_HEADER = {49, 0, 0, 0, 0, 0, 0, 0, 0, 0, -100, PebbleColor.VividViolet, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, ZeTimeConstants.CMD_AUTO_HEARTRATE, 0, 4};
    private static final Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(47447, "1.0.1.36");
        crcToVersion.put(41380, "1.0.4.38");
        crcToVersion.put(8209, "1.0.6.10-16");
        crcToVersion.put(54803, "1.0.1.36");
        crcToVersion.put(14596, "1.0.4.38");
        crcToVersion.put(63397, "1.0.6.10");
        crcToVersion.put(19391, "1.0.6.16");
    }

    public MiBand6FirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.equals(bytes, NEWRES_HEADER, 13) || ArrayUtils.equals(bytes, NEWRES_HEADER, 9)) {
            return HuamiFirmwareType.RES_COMPRESSED;
        }
        if (ArrayUtils.equals(bytes, FW_HEADER, 16)) {
            if (searchString32BitAligned(bytes, HuamiConst.MI_BAND6_NAME)) {
                return HuamiFirmwareType.FIRMWARE;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, UIHH_HEADER) && (bytes[4] == 1 || bytes[4] == 2)) {
            return HuamiFirmwareType.WATCHFACE;
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.MIBAND6;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
