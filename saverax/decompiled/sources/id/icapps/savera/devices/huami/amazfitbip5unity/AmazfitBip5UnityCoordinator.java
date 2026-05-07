package id.icapps.savera.devices.huami.amazfitbip5unity;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* loaded from: classes7.dex */
public class AmazfitBip5UnityCoordinator extends ZeppOsCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public String getDeviceBluetoothName() {
        return HuamiConst.AMAZFIT_BIP5_UNITY_NAME;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public Set<Integer> getDeviceSources() {
        return new HashSet(Arrays.asList(8782081, 8782088, 8782089));
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsContinuousFindDevice() {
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
    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_bip5_unity;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }
}
