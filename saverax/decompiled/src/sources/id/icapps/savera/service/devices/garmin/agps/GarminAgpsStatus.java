package id.icapps.savera.service.devices.garmin.agps;

import id.icapps.savera.R;

/* loaded from: classes10.dex */
public enum GarminAgpsStatus {
    MISSING(R.string.agps_status_missing),
    PENDING(R.string.agps_status_pending),
    CURRENT(R.string.agps_status_current),
    ERROR(R.string.agps_status_error);

    private final int text;

    GarminAgpsStatus(int text) {
        this.text = text;
    }

    public int getText() {
        return this.text;
    }
}
