package id.icapps.savera.service.devices.huami.amazfitbip;

import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.cmfwatchpro.CmfWatchProSupport;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.Prefs;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes14.dex */
public class AmazfitBipLiteFirmwareInfo extends HuamiFirmwareInfo {
    private static final byte[] FW_HEADER = {0, -104, 0, 32, CmfWatchProSupport.f655A5, 4, 0, 32, -83, 4, 0, 32, PebbleColor.MidnightGreen, 4, 0, 32};
    private static Map<Integer, String> crcToVersion = new HashMap();

    static {
        crcToVersion.put(11059, "1.1.6.02");
        crcToVersion.put(57510, "1.1.6.02");
        crcToVersion.put(61054, "8");
        crcToVersion.put(59577, "9 (Latin)");
    }

    public AmazfitBipLiteFirmwareInfo(byte[] bytes) {
        super(bytes);
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    protected HuamiFirmwareType determineFirmwareType(byte[] bytes) {
        if (ArrayUtils.startsWith(bytes, NEWRES_HEADER)) {
            if (bytes.length <= 100000 || bytes.length > 700000) {
                return HuamiFirmwareType.INVALID;
            }
            return HuamiFirmwareType.RES;
        }
        if (ArrayUtils.startsWith(bytes, FW_HEADER)) {
            if (searchString32BitAligned(bytes, "Amazfit Bip Lite")) {
                return HuamiFirmwareType.FIRMWARE;
            }
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
            for (GBDevice device : devices) {
                Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
                if (prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_RELAX_FIRMWARE_CHECKS, false) && searchString32BitAligned(bytes, "Amazfit Bip")) {
                    return HuamiFirmwareType.FIRMWARE;
                }
            }
            return HuamiFirmwareType.INVALID;
        }
        if (ArrayUtils.startsWith(bytes, WATCHFACE_HEADER)) {
            return HuamiFirmwareType.WATCHFACE;
        }
        if (ArrayUtils.startsWith(bytes, NEWFT_HEADER)) {
            if (bytes[10] == 1) {
                return HuamiFirmwareType.FONT;
            }
            if (bytes[10] == 2 || bytes[10] == 10) {
                return HuamiFirmwareType.FONT_LATIN;
            }
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public boolean isGenerallyCompatibleWith(GBDevice device) {
        return isHeaderValid() && device.getType() == DeviceType.AMAZFITBIP_LITE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo
    public Map<Integer, String> getCrcMap() {
        return crcToVersion;
    }
}
