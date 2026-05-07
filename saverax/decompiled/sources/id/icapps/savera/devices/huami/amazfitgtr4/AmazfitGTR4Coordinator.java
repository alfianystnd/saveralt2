package id.icapps.savera.devices.huami.amazfitgtr4;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/* loaded from: classes3.dex */
public class AmazfitGTR4Coordinator extends ZeppOsCoordinator {
    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public String getDeviceBluetoothName() {
        return HuamiConst.AMAZFIT_GTR4_NAME;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public Set<Integer> getDeviceSources() {
        return new HashSet(Arrays.asList(7930112, 7930113, 7864577));
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    protected Map<Integer, String> getCrcMap() {
        return new HashMap<Integer, String>() { // from class: id.icapps.savera.devices.huami.amazfitgtr4.AmazfitGTR4Coordinator.1
            {
                put(1699, "3.17.0.2");
                put(20712, "3.18.1.1 (diff from 3.17.0.2)");
                put(49685, "3.23.3.1 (diff from 3.21.0.1)");
            }
        };
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_gtr4;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsContinuousFindDevice() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsGpxUploads() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsControlCenter() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsToDoList() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsWifiHotspot(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsFtpServer(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return true;
    }
}
