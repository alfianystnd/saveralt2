package id.icapps.savera.devices.garmin.watches.instinct;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import id.icapps.savera.impl.GBDevice;
import java.util.regex.Pattern;

/* loaded from: classes7.dex */
public class GarminInstinctSolarCoordinator extends GarminCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^Instinct Solar$");
    }

    @Override // id.icapps.savera.devices.garmin.GarminCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getCannedRepliesSlotCount(GBDevice device) {
        return 16;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_garmin_instinct_solar;
    }
}
