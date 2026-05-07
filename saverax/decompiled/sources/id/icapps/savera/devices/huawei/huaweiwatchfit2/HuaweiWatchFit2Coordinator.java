package id.icapps.savera.devices.huawei.huaweiwatchfit2;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes6.dex */
public class HuaweiWatchFit2Coordinator extends HuaweiBRCoordinator {
    public HuaweiWatchFit2Coordinator() {
        getHuaweiCoordinator().setTransactionCrypted(true);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEIWATCHFIT2;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("(huawei watch fit 2-).*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_watchfit2;
    }
}
