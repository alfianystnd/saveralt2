package id.icapps.savera.devices.huami.amazfitgtr3pro;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* loaded from: classes7.dex */
public class AmazfitGTR3ProCoordinator extends ZeppOsCoordinator {
    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public String getDeviceBluetoothName() {
        return HuamiConst.AMAZFIT_GTR3_PRO_NAME;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public Set<Integer> getDeviceSources() {
        return new HashSet(Arrays.asList(229, 230, 242, 6095106));
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_gtr3_pro;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean sendAgpsAsFileTransfer() {
        return false;
    }

    @Override // id.icapps.savera.devices.huami.zeppos.ZeppOsCoordinator
    public boolean supportsBluetoothPhoneCalls(GBDevice device) {
        return true;
    }
}
