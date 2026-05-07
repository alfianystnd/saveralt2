package id.icapps.savera.devices.huawei;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;

/* loaded from: classes15.dex */
public interface HuaweiCoordinatorSupplier {
    GBDevice getDevice();

    DeviceType getDeviceType();

    HuaweiCoordinator getHuaweiCoordinator();

    HuaweiDeviceType getHuaweiType();

    void setDevice(GBDevice gBDevice);

    /* loaded from: classes15.dex */
    public enum HuaweiDeviceType {
        AW(0),
        BR(1),
        BLE(2),
        SMART(5);

        final int huaweiType;

        HuaweiDeviceType(int huaweiType) {
            this.huaweiType = huaweiType;
        }

        public int getType() {
            return this.huaweiType;
        }
    }
}
