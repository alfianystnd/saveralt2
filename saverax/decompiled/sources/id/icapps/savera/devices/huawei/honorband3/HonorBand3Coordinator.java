package id.icapps.savera.devices.huawei.honorband3;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiLECoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes16.dex */
public class HonorBand3Coordinator extends HuaweiLECoordinator {
    @Override // id.icapps.savera.devices.huawei.HuaweiLECoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Honor";
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HONORBAND3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("honor band 3-.*", 2);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiLECoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_honor_band3;
    }
}
