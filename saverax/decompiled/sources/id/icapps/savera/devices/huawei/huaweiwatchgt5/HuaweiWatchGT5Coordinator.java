package id.icapps.savera.devices.huawei.huaweiwatchgt5;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes16.dex */
public class HuaweiWatchGT5Coordinator extends HuaweiBRCoordinator {
    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIWATCHGT5;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("(huawei watch gt 5-|huawei watch gt 5 pro-).*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_watchgt5;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsUnicodeEmojis() {
        return true;
    }
}
