package id.icapps.savera.devices.huami.miband7;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/* loaded from: classes15.dex */
public class MiBand7Coordinator extends ZeppOsCoordinator {
    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator, id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Xiaomi";
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public String getDeviceBluetoothName() {
        return HuamiConst.XIAOMI_SMART_BAND7_NAME;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public Set<Integer> getDeviceSources() {
        return new HashSet(Arrays.asList(260, 262, 263, 264, 265));
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    protected Map<Integer, String> getCrcMap() {
        return new HashMap<Integer, String>() { // from class: id.icapps.savera.devices.huami.miband7.MiBand7Coordinator.1
            {
                put(26036, "1.20.3.1");
                put(55449, "1.27.0.4");
                put(14502, "2.0.0.2");
                put(25658, "2.1.0.1");
            }
        };
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsAgpsUpdates() {
        return false;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsScreenshots(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_miband7;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miband6;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miband6_disabled;
    }
}
