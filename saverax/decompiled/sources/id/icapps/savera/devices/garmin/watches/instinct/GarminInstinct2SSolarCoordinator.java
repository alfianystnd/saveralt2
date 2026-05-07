package id.icapps.savera.devices.garmin.watches.instinct;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import java.util.regex.Pattern;

/* loaded from: classes7.dex */
public class GarminInstinct2SSolarCoordinator extends GarminCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Instinct 2S Solar$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_garmin_instinct_2s_solar;
    }
}
