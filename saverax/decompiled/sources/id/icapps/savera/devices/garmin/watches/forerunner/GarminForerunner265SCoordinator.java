package id.icapps.savera.devices.garmin.watches.forerunner;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes15.dex */
public class GarminForerunner265SCoordinator extends GarminCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^(Garmin )?Forerunner 265[sS]$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_garmin_forerunner_265s;
    }
}
