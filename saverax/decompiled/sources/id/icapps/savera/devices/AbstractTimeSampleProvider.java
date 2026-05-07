package id.icapps.savera.devices;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.AbstractTimeSample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import java.util.Collections;
import java.util.List;

/* loaded from: classes3.dex */
public abstract class AbstractTimeSampleProvider<T extends AbstractTimeSample> implements TimeSampleProvider<T> {
    private final GBDevice mDevice;
    private final DaoSession mSession;

    protected abstract Property getDeviceIdentifierSampleProperty();

    public abstract AbstractDao<T, ?> getSampleDao();

    protected abstract Property getTimestampSampleProperty();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractTimeSampleProvider(GBDevice device, DaoSession session) {
        this.mDevice = device;
        this.mSession = session;
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    public DaoSession getSession() {
        return this.mSession;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<T> getAllSamples(long timestampFrom, long timestampTo) {
        QueryBuilder<T> qb = getSampleDao().queryBuilder();
        Property timestampProperty = getTimestampSampleProperty();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), timestampProperty.m412ge(Long.valueOf(timestampFrom))).where(timestampProperty.m416le(Long.valueOf(timestampTo)), new WhereCondition[0]);
        List<T> samples = qb.build().list();
        detachFromSession();
        return samples;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(T activitySample) {
        getSampleDao().insertOrReplace(activitySample);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<T> activitySamples) {
        getSampleDao().insertOrReplaceInTx(activitySamples);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public T getLatestSample() {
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
        return samples.get(0);
    }

    public T getLastSampleBefore(long timestampTo) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceIdSampleProp = getDeviceIdentifierSampleProperty();
        Property timestampSampleProp = getTimestampSampleProperty();
        List<T> samples = getSampleDao().queryBuilder().where(deviceIdSampleProp.m411eq(dbDevice.getId()), timestampSampleProp.m416le(Long.valueOf(timestampTo))).orderDesc(getTimestampSampleProperty()).limit(1).list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }

    public T getNextSampleAfter(long timestampFrom) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceIdSampleProp = getDeviceIdentifierSampleProperty();
        Property timestampSampleProp = getTimestampSampleProperty();
        List<T> samples = getSampleDao().queryBuilder().where(deviceIdSampleProp.m411eq(dbDevice.getId()), timestampSampleProp.m412ge(Long.valueOf(timestampFrom))).orderAsc(getTimestampSampleProperty()).limit(1).list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public T getFirstSample() {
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
        return samples.get(0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void detachFromSession() {
        getSampleDao().detachAll();
    }
}
