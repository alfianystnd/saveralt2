package id.icapps.savera.devices.colmi;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class ColmiR02Coordinator extends AbstractColmiR0xCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ColmiR02Coordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("R02_.*");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_colmi_r02;
    }
}
