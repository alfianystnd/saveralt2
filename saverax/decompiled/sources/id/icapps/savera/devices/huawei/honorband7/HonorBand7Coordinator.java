package id.icapps.savera.devices.huawei.honorband7;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiLECoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes5.dex */
public class HonorBand7Coordinator extends HuaweiLECoordinator {
    @Override // id.icapps.savera.devices.huawei.HuaweiLECoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Honor";
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIBAND7;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("honor band 7-.*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_honor_band7;
    }
}
