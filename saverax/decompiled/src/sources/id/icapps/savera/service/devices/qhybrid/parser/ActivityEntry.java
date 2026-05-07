package id.icapps.savera.service.devices.qhybrid.parser;

import id.icapps.savera.entities.HybridHRActivitySample;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes13.dex */
public class ActivityEntry {
    public int calories;
    public int heartRate;
    public int heartRateQuality;

    /* renamed from: id, reason: collision with root package name */
    public int f209id;
    public boolean isActive;
    public int maxVariability;
    public int stepCount;
    public int timestamp;
    public int variability;
    public WEARING_STATE wearingState;

    public HybridHRActivitySample toDAOActivitySample(long userId, long deviceId) {
        return new HybridHRActivitySample(this.timestamp, deviceId, userId, this.stepCount, this.calories, this.variability, this.maxVariability, this.heartRateQuality, this.isActive, this.wearingState.value, this.heartRate);
    }

    /* loaded from: classes13.dex */
    public enum WEARING_STATE {
        WEARING((byte) 0, ActivityKind.NOT_MEASURED),
        NOT_WEARING((byte) 1, ActivityKind.NOT_WORN),
        UNKNOWN((byte) 2, ActivityKind.UNKNOWN);

        final ActivityKind activityKind;
        final byte value;

        WEARING_STATE(byte value, ActivityKind activityKind) {
            this.value = value;
            this.activityKind = activityKind;
        }

        public ActivityKind getActivityKind() {
            return this.activityKind;
        }

        public static WEARING_STATE fromValue(byte value) {
            switch (value) {
                case 0:
                    return WEARING;
                case 1:
                    return NOT_WEARING;
                case 2:
                    return UNKNOWN;
                default:
                    throw new RuntimeException("value " + ((int) value) + " not valid state value");
            }
        }
    }
}
