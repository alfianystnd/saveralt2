package id.icapps.savera.devices.nothing;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes3.dex */
public class CmfBudsPro2Coordinator extends AbstractEarCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^CMF Buds Pro 2$");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_nothing_cmf_buds_pro_2;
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
