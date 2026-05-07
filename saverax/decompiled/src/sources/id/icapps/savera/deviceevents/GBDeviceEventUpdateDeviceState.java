package id.icapps.savera.deviceevents;

import id.icapps.savera.impl.GBDevice;

/* loaded from: classes8.dex */
public class GBDeviceEventUpdateDeviceState extends GBDeviceEvent {
    public GBDevice.State state;

    public GBDeviceEventUpdateDeviceState(GBDevice.State state) {
        this.state = state;
    }
}
