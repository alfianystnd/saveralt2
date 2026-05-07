package id.icapps.savera.devices.huawei.honorwatchgs3;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes7.dex */
public class HonorWatchGS3Coordinator extends HuaweiBRCoordinator {
    public HonorWatchGS3Coordinator() {
        getHuaweiCoordinator().setTransactionCrypted(false);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiBRCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Honor";
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HONORWATCHGS3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("honor watch gs 3-.*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_honor_watchgs3;
    }
}
