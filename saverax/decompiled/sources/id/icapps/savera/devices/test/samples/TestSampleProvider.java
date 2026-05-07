package id.icapps.savera.devices.test.samples;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.test.TestDeviceRand;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: classes5.dex */
public class TestSampleProvider extends AbstractSampleProvider<TestActivitySample> {
    public TestSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<TestActivitySample, ?> getSampleDao() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return ActivityKind.fromCode(rawType);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return activityKind.getCode();
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 100.0f;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public TestActivitySample createActivitySample() {
        throw new UnsupportedOperationException("read-only sample provider");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public List<TestActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        boolean isSleep;
        int steps;
        long ts;
        List<TestActivitySample> samples;
        long wakeHour;
        int[] sleepStages;
        List<TestActivitySample> samples2 = new ArrayList<>();
        int[] sleepStages2 = {ActivityKind.LIGHT_SLEEP.getCode(), ActivityKind.DEEP_SLEEP.getCode()};
        if (getDevice().getDeviceCoordinator().supportsRemSleep()) {
            sleepStages2 = ArrayUtils.add(sleepStages2, ActivityKind.REM_SLEEP.getCode());
        }
        int sleepStageDurationRemaining = TestDeviceRand.randInt(timestamp_from * 1000, 30, 90);
        float dayActivityFactor = TestDeviceRand.randFloat(timestamp_from * 1000, 0.0f, 1.0f);
        int steps2 = (int) (TestDeviceRand.randInt(timestamp_from * 1000, 0, 100) * dayActivityFactor);
        int intensity = TestDeviceRand.randInt(timestamp_from * 1000, 0, 100);
        int hr = TestDeviceRand.randInt(timestamp_from * 1000, 90, HPlusWeatherCode.PARTLY_CLOUDY_NIGHT);
        long bedtimeHour = TestDeviceRand.randInt(timestamp_from, 21, 22);
        int sleepStageCurrent = 0;
        long bedtimeMinute = TestDeviceRand.randInt(timestamp_from, 0, 59);
        int sleepStageDirection = 1;
        int sleepStageDurationRemaining2 = sleepStageDurationRemaining;
        long wakeHour2 = TestDeviceRand.randInt(timestamp_from, 6, 9);
        boolean isActive = false;
        int intensity2 = intensity;
        int hr2 = hr;
        long wakeMinute = TestDeviceRand.randInt(timestamp_from, 0, 59);
        Calendar cal = GregorianCalendar.getInstance();
        long j = 1000;
        long ts2 = timestamp_from * 1000;
        while (true) {
            List<TestActivitySample> samples3 = samples2;
            int[] sleepStages3 = sleepStages2;
            if (ts2 >= timestamp_to * j) {
                return samples3;
            }
            cal.setTimeInMillis(ts2);
            int h = cal.get(11);
            int m = cal.get(12);
            Calendar cal2 = cal;
            long ts3 = ts2;
            if (h == bedtimeHour) {
                isSleep = ((long) m) >= bedtimeMinute;
            } else if (h > bedtimeHour) {
                isSleep = true;
            } else if (h == wakeHour2) {
                isSleep = ((long) m) <= wakeMinute;
            } else if (h >= wakeHour2) {
                isSleep = false;
            } else {
                isSleep = true;
            }
            if (isSleep) {
                isActive = false;
                steps = steps2;
                ts = ts3;
            } else if (isActive) {
                steps = steps2;
                ts = ts3;
                isActive = TestDeviceRand.randBool(ts, 0.8f);
            } else {
                steps = steps2;
                ts = ts3;
                isActive = TestDeviceRand.randBool(ts, 0.05f);
            }
            if (TestDeviceRand.randBool(ts, 0.85f)) {
                samples = samples3;
                samples.add(new TestActivitySample((int) (ts / 1000), isSleep ? sleepStages3[sleepStageCurrent] : ActivityKind.UNKNOWN.getCode(), isActive ? steps : 0, intensity2, hr2));
            } else {
                samples = samples3;
            }
            if (isSleep) {
                sleepStageDurationRemaining2--;
                if (sleepStageDurationRemaining2 <= 0) {
                    j = 1000;
                    wakeHour = wakeHour2;
                    int sleepStageDurationRemaining3 = TestDeviceRand.randInt(ts * 1000, 30, 90);
                    int sleepStageCurrent2 = sleepStageCurrent + sleepStageDirection;
                    if (sleepStageCurrent2 != 0) {
                        sleepStages = sleepStages3;
                        if (sleepStageCurrent2 != sleepStages.length - 1) {
                            sleepStageDurationRemaining2 = sleepStageDurationRemaining3;
                            sleepStageCurrent = sleepStageCurrent2;
                        }
                    } else {
                        sleepStages = sleepStages3;
                    }
                    sleepStageDirection *= -1;
                    sleepStageDurationRemaining2 = sleepStageDurationRemaining3;
                    sleepStageCurrent = sleepStageCurrent2;
                } else {
                    wakeHour = wakeHour2;
                    sleepStages = sleepStages3;
                    j = 1000;
                }
            } else {
                wakeHour = wakeHour2;
                sleepStages = sleepStages3;
                j = 1000;
            }
            intensity2 += TestDeviceRand.randInt(ts, -1, 1);
            hr2 += TestDeviceRand.randInt(ts, -2, 2);
            ts2 = ts + 60000;
            steps2 = steps + ((int) (TestDeviceRand.randInt(ts, -r1, 100 - r1) * dayActivityFactor));
            sleepStages2 = sleepStages;
            wakeHour2 = wakeHour;
            cal = cal2;
            samples2 = samples;
        }
    }

    /* loaded from: classes5.dex */
    public class TestActivitySample extends AbstractActivitySample {

        /* renamed from: hr */
        private final int f578hr;
        private final int intensity;
        private final int kind;
        private final int steps;
        private final int timestamp;

        public TestActivitySample(int timestamp, int kind, int steps, int intensity, int hr) {
            this.timestamp = timestamp;
            this.kind = kind;
            this.steps = steps;
            this.intensity = intensity;
            this.f578hr = hr;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public SampleProvider<?> getProvider() {
            return TestSampleProvider.this;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample
        public void setTimestamp(int timestamp) {
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample
        public void setUserId(long userId) {
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample
        public void setDeviceId(long deviceId) {
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample
        public long getDeviceId() {
            return 0L;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample
        public long getUserId() {
            return 0L;
        }

        @Override // id.icapps.savera.model.TimeStamped
        public int getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public ActivityKind getKind() {
            return ActivityKind.fromCode(this.kind);
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getRawKind() {
            return this.kind;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public float getIntensity() {
            return this.intensity / 100.0f;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getHeartRate() {
            return this.f578hr;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getRawIntensity() {
            return this.intensity;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getSteps() {
            return this.steps;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getDistanceCm() {
            return this.steps * 67;
        }

        @Override // id.icapps.savera.entities.AbstractActivitySample, id.icapps.savera.model.ActivitySample
        public int getActiveCalories() {
            return (int) Math.round(this.steps * 0.04d);
        }
    }
}
