package id.icapps.savera.devices.garmin.watches.fenix;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes11.dex */
public class GarminFenix5XPlusCoordinator extends GarminCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^fenix 5X Plus$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_garmin_fenix_5x_plus;
    }
}
