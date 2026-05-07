package id.icapps.savera.devices.colmi;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class ColmiR10Coordinator extends AbstractColmiR0xCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ColmiR10Coordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^COLMI R10_.*");
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_colmi_r10;
    }
}
