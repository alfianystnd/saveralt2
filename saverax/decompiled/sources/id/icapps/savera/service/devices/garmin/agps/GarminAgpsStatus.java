package id.icapps.savera.service.devices.garmin.agps;

import id.icapps.savera.C1661R;

/* loaded from: classes10.dex */
public enum GarminAgpsStatus {
    MISSING(C1661R.string.agps_status_missing),
    PENDING(C1661R.string.agps_status_pending),
    CURRENT(C1661R.string.agps_status_current),
    ERROR(C1661R.string.agps_status_error);

    private final int text;

    GarminAgpsStatus(int text) {
        this.text = text;
    }

    public int getText() {
        return this.text;
    }
}
