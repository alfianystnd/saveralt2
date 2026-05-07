package id.icapps.savera.devices.casio.gwb5600;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes9.dex */
public class CasioGMWB5000DeviceCoordinator extends CasioGWB5600DeviceCoordinator {
    @Override // id.icapps.savera.devices.casio.gwb5600.CasioGWB5600DeviceCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("CASIO GMW-B5000");
    }

    @Override // id.icapps.savera.devices.casio.gwb5600.CasioGWB5600DeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_casiogmwb5000;
    }
}
