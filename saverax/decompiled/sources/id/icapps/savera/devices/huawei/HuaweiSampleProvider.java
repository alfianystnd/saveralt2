package id.icapps.savera.devices.huawei;

import android.content.SharedPreferences;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuaweiActivitySample;
import id.icapps.savera.entities.HuaweiActivitySampleDao;
import id.icapps.savera.entities.HuaweiWorkoutDataSample;
import id.icapps.savera.entities.HuaweiWorkoutDataSampleDao;
import id.icapps.savera.entities.HuaweiWorkoutSummarySample;
import id.icapps.savera.entities.HuaweiWorkoutSummarySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes15.dex */
public class HuaweiSampleProvider extends AbstractSampleProvider<HuaweiActivitySample> {

    /* loaded from: classes15.dex */
    private static class RawTypes {
        public static final int DEEP_SLEEP = 7;
        public static final int LIGHT_SLEEP = 6;
        public static final int NOT_MEASURED = -1;
        public static final int UNKNOWN = 1;

        private RawTypes() {
        }
    }

    public HuaweiSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case 6:
                return ActivityKind.LIGHT_SLEEP;
            case 7:
                return ActivityKind.DEEP_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case DEEP_SLEEP:
                return 7;
            case LIGHT_SLEEP:
                return 6;
            default:
                return -1;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<HuaweiActivitySample, ?> getSampleDao() {
        return getSession().getHuaweiActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return HuaweiActivitySampleDao.Properties.RawKind;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public Property getTimestampSampleProperty() {
        return HuaweiActivitySampleDao.Properties.Timestamp;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public Property getDeviceIdentifierSampleProperty() {
        return HuaweiActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public HuaweiActivitySample createActivitySample() {
        return new HuaweiActivitySample();
    }

    private int getLastFetchTimestamp(QueryBuilder<HuaweiActivitySample> qb) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return 0;
        }
        Property deviceProperty = HuaweiActivitySampleDao.Properties.DeviceId;
        Property timestampProperty = HuaweiActivitySampleDao.Properties.Timestamp;
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).orderDesc(timestampProperty).limit(1);
        List<HuaweiActivitySample> samples = qb.build().list();
        if (samples.isEmpty()) {
            return 0;
        }
        HuaweiActivitySample sample = samples.get(0);
        return sample.getTimestamp();
    }

    public int getLastSleepFetchTimestamp() {
        QueryBuilder<HuaweiActivitySample> qb = getSampleDao().queryBuilder();
        Property sourceProperty = HuaweiActivitySampleDao.Properties.Source;
        Property activityTypeProperty = HuaweiActivitySampleDao.Properties.RawKind;
        qb.where(qb.m420or(sourceProperty.m411eq(13), sourceProperty.m411eq(10), new WhereCondition[0]), qb.m420or(activityTypeProperty.m411eq(6), activityTypeProperty.m411eq(7), new WhereCondition[0]));
        return getLastFetchTimestamp(qb);
    }

    public int getLastStepFetchTimestamp() {
        QueryBuilder<HuaweiActivitySample> qb = getSampleDao().queryBuilder();
        Property sourceProperty = HuaweiActivitySampleDao.Properties.Source;
        qb.where(sourceProperty.m411eq(11), new WhereCondition[0]);
        return getLastFetchTimestamp(qb);
    }

    private HuaweiActivitySample copySample(HuaweiActivitySample sample) {
        HuaweiActivitySample sampleCopy = new HuaweiActivitySample(sample.getTimestamp(), sample.getDeviceId(), sample.getUserId(), sample.getOtherTimestamp(), sample.getSource(), sample.getRawKind(), sample.getRawIntensity(), sample.getSteps(), sample.getCalories(), sample.getDistance(), sample.getSpo(), sample.getHeartRate());
        sampleCopy.setProvider(sample.getProvider());
        return sampleCopy;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider, id.icapps.savera.devices.SampleProvider
    public void addGBActivitySample(HuaweiActivitySample activitySample) {
        HuaweiActivitySample start = copySample(activitySample);
        HuaweiActivitySample end = copySample(activitySample);
        end.setTimestamp(start.getOtherTimestamp());
        end.setSteps(-1);
        end.setCalories(-1);
        end.setDistance(-1);
        end.setSpo(-1);
        end.setHeartRate(-1);
        end.setOtherTimestamp(start.getTimestamp());
        getSampleDao().insertOrReplace(start);
        getSampleDao().insertOrReplace(end);
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider, id.icapps.savera.devices.SampleProvider
    public void addGBActivitySamples(HuaweiActivitySample[] activitySamples) {
        List<HuaweiActivitySample> newSamples = new ArrayList<>();
        for (HuaweiActivitySample sample : activitySamples) {
            HuaweiActivitySample start = copySample(sample);
            HuaweiActivitySample end = copySample(sample);
            end.setTimestamp(start.getOtherTimestamp());
            end.setSteps(-1);
            end.setCalories(-1);
            end.setDistance(-1);
            end.setSpo(-1);
            end.setHeartRate(-1);
            end.setOtherTimestamp(start.getTimestamp());
            newSamples.add(start);
            newSamples.add(end);
        }
        getSampleDao().insertOrReplaceInTx(newSamples);
    }

    private List<HuaweiActivitySample> getRawOrderedActivitySamples(int timestampFrom, int timestampTo) {
        QueryBuilder<HuaweiActivitySample> qb = getSampleDao().queryBuilder();
        Property timestampProperty = getTimestampSampleProperty();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), timestampProperty.m412ge(Integer.valueOf(timestampFrom))).where(timestampProperty.m416le(Integer.valueOf(timestampTo)), new WhereCondition[0]).orderAsc(timestampProperty);
        List<HuaweiActivitySample> samples = qb.build().list();
        for (HuaweiActivitySample sample : samples) {
            sample.setProvider(this);
        }
        detachFromSession();
        return samples;
    }

    private List<HuaweiWorkoutDataSample> getRawOrderedWorkoutSamplesWithHeartRate(int timestampFrom, int timestampTo) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        QueryBuilder<HuaweiWorkoutDataSample> qb = getSession().getHuaweiWorkoutDataSampleDao().queryBuilder();
        Property timestampProperty = HuaweiWorkoutDataSampleDao.Properties.Timestamp;
        Property heartRateProperty = HuaweiWorkoutDataSampleDao.Properties.HeartRate;
        Property deviceProperty = HuaweiWorkoutSummarySampleDao.Properties.DeviceId;
        qb.join(HuaweiWorkoutDataSampleDao.Properties.WorkoutId, HuaweiWorkoutSummarySample.class, HuaweiWorkoutSummarySampleDao.Properties.WorkoutId).where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]);
        qb.where(timestampProperty.m412ge(Integer.valueOf(timestampFrom)), timestampProperty.m416le(Integer.valueOf(timestampTo)), heartRateProperty.notEq(-1)).orderAsc(timestampProperty);
        List<HuaweiWorkoutDataSample> samples = qb.build().list();
        getSession().getHuaweiWorkoutSummarySampleDao().detachAll();
        return samples;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes15.dex */
    public static class SampleLoopState {
        public long deviceId;
        public int sleepModifier;
        public long userId;

        private SampleLoopState() {
            this.deviceId = 0L;
            this.userId = 0L;
            this.sleepModifier = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public List<HuaweiActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        List<HuaweiActivitySample> rawSamples = getRawOrderedActivitySamples(timestamp_from, timestamp_to);
        List<HuaweiWorkoutDataSample> workoutSamples = getRawOrderedWorkoutSamplesWithHeartRate(timestamp_from, timestamp_to);
        List<int[]> workoutSpans = getWorkoutSpans(rawSamples, workoutSamples, 5);
        List<HuaweiActivitySample> processedSamples = new ArrayList<>();
        Iterator<HuaweiActivitySample> itRawSamples = rawSamples.iterator();
        Iterator<HuaweiWorkoutDataSample> itWorkoutSamples = workoutSamples.iterator();
        HuaweiActivitySample nextRawSample = null;
        if (itRawSamples.hasNext()) {
            HuaweiActivitySample nextRawSample2 = itRawSamples.next();
            nextRawSample = nextRawSample2;
        }
        HuaweiWorkoutDataSample nextWorkoutSample = null;
        if (itWorkoutSamples.hasNext()) {
            HuaweiWorkoutDataSample nextWorkoutSample2 = itWorkoutSamples.next();
            nextWorkoutSample = nextWorkoutSample2;
        }
        SampleLoopState state = new SampleLoopState();
        if (nextRawSample != null) {
            state.deviceId = nextRawSample.getDeviceId();
            state.userId = nextRawSample.getUserId();
        }
        while (true) {
            if (nextRawSample != null || nextWorkoutSample != null) {
                if (nextRawSample == null || (nextWorkoutSample != null && nextWorkoutSample.getTimestamp() < nextRawSample.getTimestamp())) {
                    processWorkoutSample(processedSamples, state, nextWorkoutSample);
                    nextWorkoutSample = itWorkoutSamples.hasNext() ? itWorkoutSamples.next() : null;
                } else {
                    boolean sampleInWorkout = isInWorkout(workoutSpans, nextRawSample.getTimestamp());
                    if (sampleInWorkout) {
                        nextRawSample.setHeartRate(-1);
                        nextRawSample.setRawIntensity(0);
                    }
                    processRawSample(processedSamples, state, nextRawSample);
                    nextRawSample = itRawSamples.hasNext() ? itRawSamples.next() : null;
                }
            } else {
                return interpolate(processedSamples);
            }
        }
    }

    private List<int[]> getWorkoutSpans(List<HuaweiActivitySample> activity, List<HuaweiWorkoutDataSample> workout, int threshold) {
        List<int[]> validActivitySpans = new ArrayList<>();
        Iterator<HuaweiActivitySample> activityIterator = activity.iterator();
        Iterator<HuaweiWorkoutDataSample> workoutIterator = workout.iterator();
        HuaweiActivitySample currentActivity = activityIterator.hasNext() ? activityIterator.next() : null;
        HuaweiWorkoutDataSample currentWorkout = workoutIterator.hasNext() ? workoutIterator.next() : null;
        int consecutiveActivityCount = 0;
        Integer spanStart = null;
        int workoutEnd = 0;
        while (true) {
            if (currentActivity == null && currentWorkout == null) {
                break;
            }
            if (currentWorkout == null || (currentActivity != null && currentActivity.getTimestamp() < currentWorkout.getTimestamp())) {
                if (spanStart != null && (consecutiveActivityCount = consecutiveActivityCount + 1) > threshold) {
                    validActivitySpans.add(new int[]{spanStart.intValue(), workoutEnd});
                    spanStart = null;
                    consecutiveActivityCount = 0;
                }
                currentActivity = activityIterator.hasNext() ? activityIterator.next() : null;
            } else {
                if (spanStart == null) {
                    spanStart = Integer.valueOf(currentWorkout.getTimestamp());
                }
                workoutEnd = currentWorkout.getTimestamp();
                consecutiveActivityCount = 0;
                currentWorkout = workoutIterator.hasNext() ? workoutIterator.next() : null;
            }
        }
        if (spanStart != null) {
            validActivitySpans.add(new int[]{spanStart.intValue(), workoutEnd});
        }
        return validActivitySpans;
    }

    private boolean isInWorkout(List<int[]> validSpans, int timestamp) {
        for (int[] span : validSpans) {
            if (timestamp > span[0] && timestamp < span[1]) {
                return true;
            }
        }
        return false;
    }

    private List<HuaweiActivitySample> interpolate(List<HuaweiActivitySample> processedSamples) {
        List<HuaweiActivitySample> retv = new ArrayList<>();
        if (processedSamples.isEmpty()) {
            return retv;
        }
        HuaweiActivitySample lastSample = processedSamples.get(0);
        retv.add(lastSample);
        for (int i = 1; i < processedSamples.size() - 1; i++) {
            HuaweiActivitySample sample = processedSamples.get(i);
            int timediff = sample.getTimestamp() - lastSample.getTimestamp();
            if (timediff > 60) {
                if (lastSample.getRawKind() != -1 && sample.getRawKind() != lastSample.getRawKind()) {
                    HuaweiActivitySample postSample = new HuaweiActivitySample(lastSample.getTimestamp() + 1, lastSample.getDeviceId(), lastSample.getUserId(), 0, (byte) 0, -1, 0, -1, -1, -1, -1, -1);
                    postSample.setProvider(this);
                    retv.add(postSample);
                }
                if (sample.getRawKind() != -1 && sample.getRawKind() != lastSample.getRawKind()) {
                    HuaweiActivitySample preSample = new HuaweiActivitySample(sample.getTimestamp() - 1, sample.getDeviceId(), sample.getUserId(), 0, (byte) 0, -1, 0, -1, -1, -1, -1, -1);
                    preSample.setProvider(this);
                    retv.add(preSample);
                }
            }
            retv.add(sample);
            lastSample = sample;
        }
        int i2 = lastSample.getRawKind();
        if (i2 != -1) {
            HuaweiActivitySample postSample2 = new HuaweiActivitySample(lastSample.getTimestamp() + 1, lastSample.getDeviceId(), lastSample.getUserId(), 0, (byte) 0, -1, 0, -1, -1, -1, -1, -1);
            postSample2.setProvider(this);
            retv.add(postSample2);
        }
        return retv;
    }

    private void processRawSample(List<HuaweiActivitySample> processedSamples, SampleLoopState state, HuaweiActivitySample sample) {
        if (sample.getSource() == 13 && sample.getRawKind() == 1) {
            return;
        }
        HuaweiActivitySample lastSample = null;
        boolean isStartMarker = sample.getTimestamp() < sample.getOtherTimestamp();
        if (sample.getRawKind() == 8) {
            SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            if (isStartMarker && prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_IGNORE_WAKEUP_STATUS_START, false)) {
                return;
            }
            if (!isStartMarker && prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_IGNORE_WAKEUP_STATUS_END, false)) {
                return;
            }
        }
        if (sample.getTimestamp() > sample.getOtherTimestamp()) {
            sample.setTimestamp(sample.getTimestamp() - 1);
        }
        if (!processedSamples.isEmpty()) {
            HuaweiActivitySample lastSample2 = processedSamples.get(processedSamples.size() - 1);
            lastSample = lastSample2;
        }
        if (lastSample != null && lastSample.getTimestamp() == sample.getTimestamp()) {
            if (lastSample.getRawKind() == -1) {
                lastSample.setRawKind(sample.getRawKind());
            }
            if (isStartMarker && sample.getRawKind() != -1) {
                lastSample.setRawKind(sample.getRawKind());
                lastSample.setOtherTimestamp(sample.getOtherTimestamp());
            }
            if (lastSample.getRawIntensity() == -1) {
                lastSample.setRawIntensity(sample.getRawIntensity());
            }
            if (lastSample.getSteps() == -1) {
                lastSample.setSteps(sample.getSteps());
            }
            if (lastSample.getCalories() == -1) {
                lastSample.setCalories(sample.getCalories());
            }
            if (lastSample.getDistance() == -1) {
                lastSample.setDistance(sample.getDistance());
            }
            if (lastSample.getSpo() == -1) {
                lastSample.setSpo(sample.getSpo());
            }
            if (lastSample.getHeartRate() == -1) {
                lastSample.setHeartRate(sample.getHeartRate());
            }
            if (lastSample.getSource() != sample.getSource()) {
                lastSample.setSource((byte) 0);
            }
        } else {
            if (state.sleepModifier != 0) {
                sample.setRawKind(state.sleepModifier);
            }
            processedSamples.add(sample);
        }
        if (sample.getSource() == 13 || sample.getSource() == 10) {
            if (sample.getRawKind() == 6 || sample.getRawKind() == 7) {
                if (isStartMarker) {
                    state.sleepModifier = sample.getRawKind();
                } else {
                    state.sleepModifier = 0;
                }
            }
        }
    }

    private void processWorkoutSample(List<HuaweiActivitySample> processedSamples, SampleLoopState state, HuaweiWorkoutDataSample workoutSample) {
        processRawSample(processedSamples, state, convertWorkoutSampleToActivitySample(workoutSample, state));
    }

    private HuaweiActivitySample convertWorkoutSampleToActivitySample(HuaweiWorkoutDataSample workoutSample, SampleLoopState state) {
        int hr = workoutSample.getHeartRate() & 255;
        HuaweiActivitySample newSample = new HuaweiActivitySample(workoutSample.getTimestamp(), state.deviceId, state.userId, 0, (byte) 0, -1, -1, -1, -1, -1, -1, hr);
        newSample.setProvider(this);
        return newSample;
    }
}
