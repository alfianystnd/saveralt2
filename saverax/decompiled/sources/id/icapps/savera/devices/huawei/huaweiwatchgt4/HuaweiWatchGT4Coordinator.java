package id.icapps.savera.devices.huawei.huaweiwatchgt4;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes17.dex */
public class HuaweiWatchGT4Coordinator extends HuaweiBRCoordinator {
    public HuaweiWatchGT4Coordinator() {
        getHuaweiCoordinator().setTransactionCrypted(true);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIWATCHGT4;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("(huawei watch gt 4-).*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_watchgt4;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsUnicodeEmojis() {
        return true;
    }
}
