package id.icapps.savera.devices.huami.amazfitgtrmini;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* loaded from: classes3.dex */
public class AmazfitGTRMiniCoordinator extends ZeppOsCoordinator {
    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public String getDeviceBluetoothName() {
        return HuamiConst.AMAZFIT_GTR_MINI_NAME;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public Set<Integer> getDeviceSources() {
        return new HashSet(Arrays.asList(250, 251));
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_gtr_mini;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean sendAgpsAsFileTransfer() {
        return false;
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
        return false;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsFtpServer(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return false;
    }
}
