package id.icapps.savera.service.devices.huami.amazfitbips;

import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipFirmwareInfo;
import id.icapps.savera.service.devices.huami.miband4.MiBand4FirmwareInfo;
import id.icapps.savera.util.ArrayUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes17.dex */
public class AmazfitBipSFirmwareInfo extends HuamiFirmwareInfo {
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(5017, "2.1.1.08");
        crcToVersion.put(4638, "2.1.1.16");
        crcToVersion.put(63673, "2.1.1.26");
        crcToVersion.put(22035, "2.1.1.36");
        crcToVersion.put(21575, "2.1.1.46");
        crcToVersion.put(61709, "2.1.1.72");
        crcToVersion.put(21734, "2.1.1.76");
        crcToVersion.put(61617, "2.1.1.08");
        crcToVersion.put(5887, "2.1.1.16");
        crcToVersion.put(15177, "2.1.1.26-36");
        crcToVersion.put(18775, "2.1.1.46");
        crcToVersion.put(48133, "2.1.1.72");
        crcToVersion.put(29102, "2.1.1.76");
        crcToVersion.put(62927, "3 (KO/JP)");
        crcToVersion.put(30818, "3");
        crcToVersion.put(62532, "18344,eb2f43f,126");
        crcToVersion.put(31510, "19226,f3a8ad3,135");
        crcToVersion.put(41742, "19439,3aa3392,135");
    }

    public AmazfitBipSFirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
        for (GBDevice device : devices) {
            if (device.getFirmwareVersion().startsWith("2.")) {
                if (ArrayUtils.equals(bytes, MiBand4FirmwareInfo.FW_HEADER, 16)) {
                    if (searchString32BitAligned(bytes, "Amazfit Bip S")) {
                        return HuamiFirmwareType.FIRMWARE;
                    }
                    return HuamiFirmwareType.INVALID;
                }
            } else if (device.getFirmwareVersion().startsWith("4.") && ArrayUtils.startsWith(bytes, AmazfitBipFirmwareInfo.FW_HEADER)) {
                if (searchString32BitAligned(bytes, "Amazfit Bip S")) {
                    return HuamiFirmwareType.FIRMWARE;
                }
                return HuamiFirmwareType.INVALID;
            }
        }
        if (ArrayUtils.equals(bytes, NEWRES_HEADER, 9) || ArrayUtils.equals(bytes, NEWRES_HEADER, 13)) {
            return HuamiFirmwareType.RES_COMPRESSED;
        }
        if (ArrayUtils.startsWith(bytes, WATCHFACE_HEADER)) {
            return HuamiFirmwareType.WATCHFACE;
        }
        if (ArrayUtils.startsWith(bytes, GPS_ALMANAC_HEADER)) {
            return HuamiFirmwareType.GPS_ALMANAC;
        }
        if (ArrayUtils.startsWith(bytes, GPS_CEP_HEADER)) {
            return HuamiFirmwareType.GPS_CEP;
        }
        if (ArrayUtils.startsWith(bytes, AGPS_UIHH_HEADER)) {
            return HuamiFirmwareType.AGPS_UIHH;
        }
        if (ArrayUtils.startsWith(bytes, NEWFT_HEADER)) {
            if (bytes[10] == 1 || bytes[10] == 6 || bytes[10] == 3) {
                return HuamiFirmwareType.FONT;
            }
            if (bytes[10] == 2 || bytes[10] == 10) {
                return HuamiFirmwareType.FONT_LATIN;
            }
        }
        for (byte[] gpsHeader : GPS_HEADERS) {
            if (ArrayUtils.startsWith(bytes, gpsHeader)) {
                return HuamiFirmwareType.GPS;
            }
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.AMAZFITBIPS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
