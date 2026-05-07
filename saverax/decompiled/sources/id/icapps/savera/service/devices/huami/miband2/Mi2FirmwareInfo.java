package id.icapps.savera.service.devices.huami.miband2;

import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes3.dex */
public class Mi2FirmwareInfo extends HuamiFirmwareInfo {
    private static final int FW_HEADER_OFFSET = 336;
    private static final byte FW_MAGIC = -8;
    private static final int FW_MAGIC_OFFSET = 381;
    private static final byte[] FW_HEADER = {-93, 104, 4, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, 2, PebbleColor.PictonBlue, PebbleColor.IslamicGreen, 88, -48, 80, -6, PebbleColor.LavenderIndigo, 12, P2P.f534id, -13, PebbleColor.LavenderIndigo};
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(41899, "1.0.0.39");
        crcToVersion.put(49197, "1.0.0.53");
        crcToVersion.put(32450, "1.0.1.28");
        crcToVersion.put(51770, "1.0.1.34");
        crcToVersion.put(3929, "1.0.1.39");
        crcToVersion.put(47364, "1.0.1.54");
        crcToVersion.put(44776, "1.0.1.59");
        crcToVersion.put(27318, "1.0.1.67");
        crcToVersion.put(54702, "1.0.1.69");
        crcToVersion.put(31698, "1.0.1.81");
        crcToVersion.put(53474, "1.0.1.81 (tph)");
        crcToVersion.put(46048, "1.0.1.81 (tph as7000)");
        crcToVersion.put(19930, "1.0.1.81 (tph india)");
        crcToVersion.put(45624, "Font");
        crcToVersion.put(6377, "Font (En)");
    }

    public Mi2FirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.startsWith(bytes, FT_HEADER)) {
            if (bytes[9] == 0 || bytes[9] == -1) {
                return HuamiFirmwareType.FONT;
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.equals(bytes, FW_HEADER, FW_HEADER_OFFSET) && bytes[FW_MAGIC_OFFSET] == -8) {
            return HuamiFirmwareType.FIRMWARE;
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && (device.getType() == DeviceType.MIBAND2 || device.getType() == DeviceType.MIBAND2_HRX);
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
