package id.icapps.savera.devices.xiaomi.redmismartbandpro;

import id.icapps.savera.C1661R;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes11.dex */
public class RedmiSmartBandProCoordinator extends XiaomiCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Redmi Band Pro [A-Z0-9]{4}$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_redmi_smart_band_pro;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_default;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_default_disabled;
    }

    @Override // id.icapps.savera.devices.xiaomi.XiaomiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public PasswordCapabilityImpl.Mode getPasswordCapability() {
        return PasswordCapabilityImpl.Mode.NUMBERS_4_DIGITS_0_TO_9;
    }

    @Override // id.icapps.savera.devices.xiaomi.XiaomiCoordinator
    public boolean checkDecryptionMac() {
        return false;
    }

    @Override // id.icapps.savera.devices.xiaomi.XiaomiCoordinator
    public boolean supportsAlarms() {
        return false;
    }
}
