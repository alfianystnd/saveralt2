package id.icapps.savera.devices.roidmi;

import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.roidmi.RoidmiSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class Roidmi1Coordinator extends RoidmiCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Roidmi1Coordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        try {
            String name = candidate.getName();
            if (name == null) {
                return false;
            }
            if (name.contains("睿米车载蓝牙播放器")) {
                return true;
            }
            return false;
        } catch (Exception ex) {
            LOG.error("unable to check device support", (Throwable) ex);
            return false;
        }
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return RoidmiSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_roidmi;
    }
}
