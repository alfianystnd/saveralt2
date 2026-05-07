package id.icapps.savera.devices.huawei.huaweibandaw70;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier;
import id.icapps.savera.devices.huawei.HuaweiLECoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes9.dex */
public class HuaweiBandAw70Coordinator extends HuaweiLECoordinator {
    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIBANDAW70;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("(huawei band 3e-|huawei band 4e-).*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_band_aw70;
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiLECoordinator, id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public HuaweiCoordinatorSupplier.HuaweiDeviceType getHuaweiType() {
        return HuaweiCoordinatorSupplier.HuaweiDeviceType.AW;
    }
}
