package id.icapps.savera.devices.fitpro.colacao;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.fitpro.FitProDeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.regex.Pattern;

/* loaded from: classes10.dex */
public class ColaCao21Coordinator extends FitProDeviceCoordinator {
    @Override // id.icapps.savera.devices.fitpro.FitProDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("ColaCao21");
    }

    @Override // id.icapps.savera.devices.fitpro.FitProDeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }

    @Override // id.icapps.savera.devices.fitpro.FitProDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_colacao21;
    }
}
