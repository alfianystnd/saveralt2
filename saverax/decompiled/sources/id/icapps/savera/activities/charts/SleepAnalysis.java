package id.icapps.savera.activities.charts;

import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes15.dex */
public class SleepAnalysis {
    public static final long MAX_WAKE_PHASE_LENGTH = 7200;
    public static final long MIN_SESSION_LENGTH = 300;

    public List<SleepSession> calculateSleepSessions(List<? extends ActivitySample> samples) {
        ActivitySample sample;
        Date sleepEnd;
        SleepAnalysis sleepAnalysis = this;
        List<SleepSession> result = new ArrayList<>();
        ActivitySample previousSample = null;
        Date sleepStart = null;
        Date sleepEnd2 = null;
        long lightSleepDuration = 0;
        long deepSleepDuration = 0;
        long remSleepDuration = 0;
        long awakeSleepDuration = 0;
        long durationSinceLastSleep = 0;
        for (ActivitySample sample2 : samples) {
            if (sleepAnalysis.isSleep(sample2)) {
                if (sleepStart == null) {
                    sleepStart = sleepAnalysis.getDateFromSample(sample2);
                }
                sleepEnd = sleepAnalysis.getDateFromSample(sample2);
                durationSinceLastSleep = 0;
                sample = sample2;
            } else {
                if (lightSleepDuration + deepSleepDuration + remSleepDuration + awakeSleepDuration <= 300) {
                    sample = sample2;
                } else {
                    sample = sample2;
                    result.add(new SleepSession(sleepStart, sleepEnd2, lightSleepDuration, deepSleepDuration, remSleepDuration, awakeSleepDuration));
                }
                sleepStart = null;
                sleepEnd = null;
                lightSleepDuration = 0;
                deepSleepDuration = 0;
                remSleepDuration = 0;
                awakeSleepDuration = 0;
            }
            if (previousSample == null) {
                sleepEnd2 = sleepEnd;
            } else {
                long durationSinceLastSample = sample.getTimestamp() - previousSample.getTimestamp();
                if (sample.getKind() == ActivityKind.LIGHT_SLEEP) {
                    lightSleepDuration += durationSinceLastSample;
                    sleepEnd2 = sleepEnd;
                } else if (sample.getKind() == ActivityKind.DEEP_SLEEP) {
                    deepSleepDuration += durationSinceLastSample;
                    sleepEnd2 = sleepEnd;
                } else if (sample.getKind() == ActivityKind.REM_SLEEP) {
                    remSleepDuration += durationSinceLastSample;
                    sleepEnd2 = sleepEnd;
                } else if (sample.getKind() == ActivityKind.AWAKE_SLEEP) {
                    awakeSleepDuration += durationSinceLastSample;
                    sleepEnd2 = sleepEnd;
                } else {
                    durationSinceLastSleep += durationSinceLastSample;
                    if (sleepStart != null && durationSinceLastSleep > MAX_WAKE_PHASE_LENGTH) {
                        if (lightSleepDuration + deepSleepDuration + remSleepDuration + awakeSleepDuration > 300) {
                            result.add(new SleepSession(sleepStart, sleepEnd, lightSleepDuration, deepSleepDuration, remSleepDuration, awakeSleepDuration));
                        }
                        sleepStart = null;
                        sleepEnd2 = null;
                        lightSleepDuration = 0;
                        deepSleepDuration = 0;
                        remSleepDuration = 0;
                        awakeSleepDuration = 0;
                    } else {
                        sleepEnd2 = sleepEnd;
                    }
                }
            }
            previousSample = sample;
            sleepAnalysis = this;
        }
        if (lightSleepDuration + deepSleepDuration + remSleepDuration + awakeSleepDuration > 300) {
            result.add(new SleepSession(sleepStart, sleepEnd2, lightSleepDuration, deepSleepDuration, remSleepDuration, awakeSleepDuration));
        }
        return result;
    }

    private boolean isSleep(ActivitySample sample) {
        return sample.getKind() == ActivityKind.DEEP_SLEEP || sample.getKind() == ActivityKind.LIGHT_SLEEP || sample.getKind() == ActivityKind.REM_SLEEP || sample.getKind() == ActivityKind.AWAKE_SLEEP;
    }

    private Date getDateFromSample(ActivitySample sample) {
        return new Date(sample.getTimestamp() * 1000);
    }

    /* loaded from: classes15.dex */
    public static class SleepSession {
        private final long awakeSleepDuration;
        private final long deepSleepDuration;
        private final long lightSleepDuration;
        private final long remSleepDuration;
        private final Date sleepEnd;
        private final Date sleepStart;

        private SleepSession(Date sleepStart, Date sleepEnd, long lightSleepDuration, long deepSleepDuration, long remSleepDuration, long awakeSleepDuration) {
            this.sleepStart = sleepStart;
            this.sleepEnd = sleepEnd;
            this.lightSleepDuration = lightSleepDuration;
            this.deepSleepDuration = deepSleepDuration;
            this.remSleepDuration = remSleepDuration;
            this.awakeSleepDuration = awakeSleepDuration;
        }

        public Date getSleepStart() {
            return this.sleepStart;
        }

        public Date getSleepEnd() {
            return this.sleepEnd;
        }

        public long getLightSleepDuration() {
            return this.lightSleepDuration;
        }

        public long getDeepSleepDuration() {
            return this.deepSleepDuration;
        }

        public long getRemSleepDuration() {
            return this.remSleepDuration;
        }

        public long getAwakeSleepDuration() {
            return this.awakeSleepDuration;
        }
    }
}
