package id.icapps.savera.devices.huawei.huaweiwatchfit;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiLECoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes10.dex */
public class HuaweiWatchFitCoordinator extends HuaweiLECoordinator {
    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIWATCHFIT;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("huawei watch fit-.*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_watchfit;
    }
}
