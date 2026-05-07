package id.icapps.savera.deviceevents;

import id.icapps.savera.model.WearingState;
import java.util.Locale;

/* loaded from: classes8.dex */
public class GBDeviceEventWearState extends GBDeviceEvent {
    public WearingState wearingState = WearingState.UNKNOWN;

    @Override // id.icapps.savera.deviceevents.GBDeviceEvent
    public String toString() {
        return super.toString() + String.format(Locale.ROOT, "wearingState=%s", this.wearingState);
    }
}
