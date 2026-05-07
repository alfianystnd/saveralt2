package id.icapps.savera.devices.nothing;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes3.dex */
public class Ear1Coordinator extends AbstractEarCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Nothing ear (1)", 16);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_nothingear1;
    }

    @Override // id.icapps.savera.devices.nothing.AbstractEarCoordinator
    public boolean incrementCounter() {
        return false;
    }

    @Override // id.icapps.savera.devices.nothing.AbstractEarCoordinator
    public boolean supportsLightAncAndTransparency() {
        return true;
    }
}
