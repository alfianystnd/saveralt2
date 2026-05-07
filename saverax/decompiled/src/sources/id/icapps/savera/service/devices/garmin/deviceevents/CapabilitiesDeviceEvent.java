package id.icapps.savera.service.devices.garmin.deviceevents;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.devices.vivomovehr.GarminCapability;
import java.util.Set;

/* loaded from: classes14.dex */
public class CapabilitiesDeviceEvent extends GBDeviceEvent {
    public Set<GarminCapability> capabilities;

    public CapabilitiesDeviceEvent(Set<GarminCapability> capabilities) {
        this.capabilities = capabilities;
    }
}
