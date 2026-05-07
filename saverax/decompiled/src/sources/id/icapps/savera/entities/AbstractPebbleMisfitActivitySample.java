package id.icapps.savera.entities;

import id.icapps.savera.devices.lefun.commands.NotificationCommand;
import id.icapps.savera.model.ActivityKind;

/* loaded from: classes9.dex */
public abstract class AbstractPebbleMisfitActivitySample extends AbstractActivitySample {
    private transient int intensity = 0;
    private transient int steps = 0;
    private transient ActivityKind activityKind = ActivityKind.UNKNOWN;

    public abstract int getRawPebbleMisfitSample();

    private void calculate() {
        int sample = getRawPebbleMisfitSample();
        if ((33791 & sample) == 1 && (65280 & sample) <= 18432) {
            this.intensity = (sample & 31744) >>> 10;
            if (this.intensity <= 13) {
                this.activityKind = ActivityKind.DEEP_SLEEP;
                return;
            }
            return;
        }
        if ((sample & 1) == 0) {
            this.steps = sample & NotificationCommand.MAX_MESSAGE_LENGTH;
        } else {
            this.steps = sample & 14;
        }
        this.intensity = this.steps;
        this.activityKind = ActivityKind.ACTIVITY;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getSteps() {
        calculate();
        return this.steps;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public ActivityKind getKind() {
        calculate();
        return this.activityKind;
    }

    @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
    public int getRawIntensity() {
        calculate();
        return this.intensity;
    }
}
