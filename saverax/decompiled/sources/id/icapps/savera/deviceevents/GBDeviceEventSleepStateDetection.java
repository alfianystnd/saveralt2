package id.icapps.savera.deviceevents;

import id.icapps.savera.model.SleepState;
import java.util.Locale;

/* loaded from: classes8.dex */
public class GBDeviceEventSleepStateDetection extends GBDeviceEvent {
    public SleepState sleepState;

    @Override // id.icapps.savera.deviceevents.GBDeviceEvent
    public String toString() {
        return super.toString() + String.format(Locale.ROOT, "sleepState=%s", this.sleepState);
    }
}
