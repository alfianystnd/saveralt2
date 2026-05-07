package id.icapps.savera.devices;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.Instant;
import p010j$.time.LocalDate;

/* loaded from: classes3.dex */
public abstract class AbstractSampleProvider<T extends AbstractActivitySample> implements SampleProvider<T> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractSampleProvider.class);
    private static final WhereCondition[] NO_CONDITIONS = new WhereCondition[0];
    private final GBDevice mDevice;
    private final DaoSession mSession;

    protected abstract Property getDeviceIdentifierSampleProperty();

    protected abstract Property getRawKindSampleProperty();

    public abstract AbstractDao<T, ?> getSampleDao();

    protected abstract Property getTimestampSampleProperty();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSampleProvider(GBDevice device, DaoSession session) {
        this.mDevice = device;
        this.mSession = session;
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    public DaoSession getSession() {
        return this.mSession;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public List<T> getAllActivitySamples(int timestamp_from, int timestamp_to) {
        return getGBActivitySamples(timestamp_from, timestamp_to);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    @Deprecated
    public List<T> getActivitySamples(int timestamp_from, int timestamp_to) {
        if (getRawKindSampleProperty() != null) {
            return getGBActivitySamples(timestamp_from, timestamp_to);
        }
        return getActivitySamplesByActivityFilter(timestamp_from, timestamp_to, Collections.singleton(ActivityKind.ACTIVITY));
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public void addGBActivitySample(T activitySample) {
        getSampleDao().insertOrReplace(activitySample);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public void addGBActivitySamples(T[] activitySamples) {
        getSampleDao().insertOrReplaceInTx(activitySamples);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public T getLatestActivitySample() {
        QueryBuilder<T> qb = getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).orderDesc(getTimestampSampleProperty()).limit(1);
        List<T> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        T sample = samples.get(0);
        sample.setProvider(this);
        return sample;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public T getFirstActivitySample() {
        QueryBuilder<T> qb = getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).orderAsc(getTimestampSampleProperty()).limit(1);
        List<T> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        T sample = samples.get(0);
        sample.setProvider(this);
        return sample;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<T> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        QueryBuilder<T> qb = getSampleDao().queryBuilder();
        Property timestampProperty = getTimestampSampleProperty();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), timestampProperty.m412ge(Integer.valueOf(timestamp_from))).where(timestampProperty.m416le(Integer.valueOf(timestamp_to)), new WhereCondition[0]);
        List<T> samples = qb.build().list();
        for (T sample : samples) {
            sample.setProvider(this);
        }
        detachFromSession();
        return samples;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void detachFromSession() {
        getSampleDao().detachAll();
    }

    private List<T> getActivitySamplesByActivityFilter(int timestamp_from, int timestamp_to, Set<ActivityKind> activityFilter) {
        List<T> samples = getAllActivitySamples(timestamp_from, timestamp_to);
        List<T> filteredSamples = new ArrayList<>();
        for (T sample : samples) {
            if (activityFilter.contains(sample.getKind())) {
                filteredSamples.add(sample);
            }
        }
        return filteredSamples;
    }

    public void convertCumulativeSteps(List<T> samples, Property stepsSampleProperty) {
        T lastSample = getLastSampleWithStepsBefore(samples.get(0).getTimestamp(), stepsSampleProperty);
        if (lastSample != null && sameDay(lastSample, samples.get(0))) {
            if (samples.get(0).getSteps() > 0) {
                samples.get(0).setSteps(samples.get(0).getSteps() - lastSample.getSteps());
            }
            if (samples.get(0).getDistanceCm() > 0) {
                samples.get(0).setDistanceCm(samples.get(0).getDistanceCm() - lastSample.getDistanceCm());
            }
            if (samples.get(0).getActiveCalories() > 0) {
                samples.get(0).setActiveCalories(samples.get(0).getActiveCalories() - lastSample.getActiveCalories());
            }
        }
        int prevSteps = samples.get(0).getSteps();
        int prevDistance = samples.get(0).getDistanceCm();
        int prevActiveCalories = samples.get(0).getActiveCalories();
        samples.get(0).setTimestamp((samples.get(0).getTimestamp() / 60) * 60);
        for (int i = 1; i < samples.size(); i++) {
            T s1 = samples.get(i - 1);
            T s2 = samples.get(i);
            s2.setTimestamp((s2.getTimestamp() / 60) * 60);
            if (!sameDay(s1, s2)) {
                prevSteps = s2.getSteps() > 0 ? s2.getSteps() : 0;
                prevDistance = s2.getDistanceCm() > 0 ? s2.getDistanceCm() : 0;
                prevActiveCalories = s2.getActiveCalories() > 0 ? s2.getActiveCalories() : 0;
            } else {
                if (s2.getSteps() > 0) {
                    int bak = s2.getSteps();
                    s2.setSteps(s2.getSteps() - prevSteps);
                    prevSteps = bak;
                }
                int bak2 = s2.getDistanceCm();
                if (bak2 > 0) {
                    int bak3 = s2.getDistanceCm();
                    s2.setDistanceCm(s2.getDistanceCm() - prevDistance);
                    prevDistance = bak3;
                }
                int bak4 = s2.getActiveCalories();
                if (bak4 > 0) {
                    int bak5 = s2.getActiveCalories();
                    s2.setActiveCalories(s2.getActiveCalories() - prevActiveCalories);
                    prevActiveCalories = bak5;
                }
            }
        }
    }

    public T getLastSampleWithStepsBefore(int timestampTo, Property stepsSampleProperty) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        List<T> samples = getSampleDao().queryBuilder().where(getDeviceIdentifierSampleProperty().m411eq(dbDevice.getId()), getTimestampSampleProperty().m416le(Integer.valueOf(timestampTo)), stepsSampleProperty.m413gt(-1)).orderDesc(getTimestampSampleProperty()).limit(1).list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }

    public boolean sameDay(T s1, T s2) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis((s1.getTimestamp() * 1000) - 1000);
        LocalDate d1 = LocalDate.m678of(cal.get(1), cal.get(2) + 1, cal.get(5));
        cal.setTimeInMillis((s2.getTimestamp() * 1000) - 1000);
        LocalDate d2 = LocalDate.m678of(cal.get(1), cal.get(2) + 1, cal.get(5));
        return d1.equals(d2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<T> fillGaps(List<T> samples, int timestamp_from, int timestamp_to) {
        long minTo;
        if (samples.isEmpty()) {
            return samples;
        }
        long nanoStart = System.nanoTime();
        List<T> ret = new LinkedList<>(samples);
        int firstTimestamp = ret.get(0).getTimestamp();
        int i = 60;
        if (firstTimestamp - timestamp_from > 60) {
            for (int ts = timestamp_from; ts <= firstTimestamp + 60; ts += 60) {
                ret.add(0, createDummySample(ts));
            }
        }
        int lastTimestamp = ret.get(ret.size() - 1).getTimestamp();
        long minTo2 = Math.min(timestamp_to, System.currentTimeMillis() / 1000);
        if (minTo2 - lastTimestamp > 60) {
            for (int ts2 = lastTimestamp + 60; ts2 <= minTo2; ts2 += 60) {
                ret.add(createDummySample(ts2));
            }
        }
        ListIterator<T> it = ret.listIterator();
        T previousSample = it.next();
        while (it.hasNext()) {
            T sample = it.next();
            if (sample.getTimestamp() - previousSample.getTimestamp() <= i) {
                minTo = minTo2;
            } else {
                minTo = minTo2;
                LOG.trace("Filling gap between {} and {}", Instant.ofEpochSecond(previousSample.getTimestamp() + i), Instant.ofEpochSecond(sample.getTimestamp()));
                for (int ts3 = previousSample.getTimestamp() + 60; ts3 < sample.getTimestamp(); ts3 += 60) {
                    it.add(createDummySample(ts3));
                }
            }
            previousSample = sample;
            minTo2 = minTo;
            i = 60;
        }
        long nanoEnd = System.nanoTime();
        long executionTime = (nanoEnd - nanoStart) / 1000000;
        int dummyCount = ret.size() - samples.size();
        LOG.trace("Filled gaps with {} samples in {}ms", Integer.valueOf(dummyCount), Long.valueOf(executionTime));
        return ret;
    }

    private T createDummySample(int ts) {
        T dummySample = createActivitySample();
        dummySample.setTimestamp(ts);
        dummySample.setRawKind(ActivityKind.UNKNOWN.getCode());
        dummySample.setRawIntensity(-1);
        dummySample.setSteps(-1);
        dummySample.setHeartRate(-1);
        dummySample.setDistanceCm(-1);
        dummySample.setActiveCalories(-1);
        dummySample.setProvider(this);
        return dummySample;
    }
}
