package id.icapps.savera.devices.huawei.huaweitalkbandb6;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.HuaweiBRCoordinator;
import id.icapps.savera.model.DeviceType;
import java.util.regex.Pattern;

/* loaded from: classes11.dex */
public class HuaweiTalkBandB6Coordinator extends HuaweiBRCoordinator {
    public HuaweiTalkBandB6Coordinator() {
        getHuaweiCoordinator().setTransactionCrypted(false);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public DeviceType getDeviceType() {
        return DeviceType.HUAWEITALKBANDB6;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("huawei b6-.*", 2);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_huawei_talk_band_b6;
    }
}
