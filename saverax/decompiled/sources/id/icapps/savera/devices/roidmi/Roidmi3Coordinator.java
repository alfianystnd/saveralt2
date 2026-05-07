package id.icapps.savera.devices.roidmi;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.roidmi.RoidmiSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class Roidmi3Coordinator extends RoidmiCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Roidmi3Coordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        String name;
        try {
            name = candidate.getName();
        } catch (Exception ex) {
            LOG.error("unable to check device support", (Throwable) ex);
        }
        if (name == null) {
            return false;
        }
        if (name.contains("Roidmi Music Blue C") || name.contains("Roidmi C BLE")) {
            return true;
        }
        if (!name.contains("Mojietu Music Blue C")) {
            return false;
        }
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRgbLedColor() {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return RoidmiSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_roidmi3;
    }
}
