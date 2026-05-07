package id.icapps.savera.devices.huawei.honormagicwatch2;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes17.dex */
public class HonorMagicWatch2Coordinator extends HuaweiBRCoordinator {
    public HonorMagicWatch2Coordinator() {
        getHuaweiCoordinator().setTransactionCrypted(false);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiBRCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Honor";
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HONORMAGICWATCH2;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("honor magicwatch 2-.*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_honor_magicwatch2;
    }
}
