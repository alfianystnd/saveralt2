package id.icapps.savera.deviceevents;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;

/* loaded from: classes8.dex */
public class GBDeviceEventVersionInfo extends GBDeviceEvent {
    public String fwVersion;
    public String fwVersion2 = null;
    public String hwVersion;

    public GBDeviceEventVersionInfo() {
        this.fwVersion = "N/A";
        this.hwVersion = "N/A";
        if (GBApplication.getContext() != null) {
            this.fwVersion = GBApplication.getContext().getString(C1661R.string.n_a);
            this.hwVersion = GBApplication.getContext().getString(C1661R.string.n_a);
        }
    }

    @Override // id.icapps.savera.deviceevents.GBDeviceEvent
    public String toString() {
        return super.toString() + "fwVersion: " + this.fwVersion + "; fwVersion2: " + this.fwVersion2 + "; hwVersion: " + this.hwVersion;
    }
}
