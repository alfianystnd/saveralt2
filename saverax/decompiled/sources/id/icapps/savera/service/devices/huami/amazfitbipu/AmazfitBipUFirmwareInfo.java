package id.icapps.savera.service.devices.huami.amazfitbipu;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.miband4.MiBand4FirmwareInfo;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes15.dex */
public class AmazfitBipUFirmwareInfo extends HuamiFirmwareInfo {
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(50652, "1.0.2.95");
        crcToVersion.put(52508, "1.0.2.95");
        crcToVersion.put(60101, "8");
    }

    public AmazfitBipUFirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.equals(bytes, MiBand4FirmwareInfo.FW_HEADER, 16)) {
            if (searchString32BitAligned(bytes, "\u0000\u0000Amazfit Bip U")) {
                return HuamiFirmwareType.FIRMWARE;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, NEWRES_HEADER)) {
            return HuamiFirmwareType.RES;
        }
        if (ArrayUtils.startsWith(bytes, UIHH_HEADER) && (bytes[4] == 1 || bytes[4] == 2)) {
            return HuamiFirmwareType.WATCHFACE;
        }
        if (ArrayUtils.startsWith(bytes, NEWFT_HEADER) && (bytes[10] == 1 || bytes[10] == 6 || bytes[10] == 3)) {
            return HuamiFirmwareType.FONT;
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.AMAZFITBIPU;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
