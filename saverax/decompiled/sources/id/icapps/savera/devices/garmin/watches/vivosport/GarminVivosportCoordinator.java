package id.icapps.savera.devices.garmin.watches.vivosport;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes8.dex */
public class GarminVivosportCoordinator extends GarminCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^vívosport$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_garmin_vivosport;
    }
}
