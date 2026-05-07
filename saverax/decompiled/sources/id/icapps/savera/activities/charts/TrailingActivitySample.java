package id.icapps.savera.activities.charts;

import id.icapps.savera.entities.AbstractActivitySample;

/* loaded from: classes15.dex */
public class TrailingActivitySample extends AbstractActivitySample {
    private long deviceId;
    private int timestamp;
    private long userId;

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getDeviceId() {
        return this.deviceId;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample
    public long getUserId() {
        return this.userId;
    }

    @Override // id.icapps.savera.model.TimeStamped
    public int getTimestamp() {
        return this.timestamp;
    }
}
