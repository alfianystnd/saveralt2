package id.icapps.savera.devices.garmin;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.GarminEventSample;
import id.icapps.savera.entities.GarminEventSampleDao;
import id.icapps.savera.impl.GBDevice;
import java.util.Collections;
import java.util.List;

/* loaded from: classes5.dex */
public class GarminEventSampleProvider extends AbstractTimeSampleProvider<GarminEventSample> {
    public GarminEventSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<GarminEventSample, ?> getSampleDao() {
        return getSession().getGarminEventSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return GarminEventSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return GarminEventSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public GarminEventSample createSample() {
        return new GarminEventSample();
    }

    public List<GarminEventSample> getSleepEvents(long timestampFrom, long timestampTo) {
        QueryBuilder<GarminEventSample> qb = getSampleDao().queryBuilder();
        Property timestampProperty = getTimestampSampleProperty();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), timestampProperty.m412ge(Long.valueOf(timestampFrom))).where(timestampProperty.m416le(Long.valueOf(timestampTo)), new WhereCondition[0]).where(GarminEventSampleDao.Properties.Event.m411eq(74), new WhereCondition[0]);
        List<GarminEventSample> samples = qb.build().list();
        detachFromSession();
        return samples;
    }

    public GarminEventSample getNextSleepEventAfter(long timestampFrom) {
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceIdSampleProp = getDeviceIdentifierSampleProperty();
        Property timestampSampleProp = getTimestampSampleProperty();
        List<GarminEventSample> samples = getSampleDao().queryBuilder().where(deviceIdSampleProp.m411eq(dbDevice.getId()), timestampSampleProp.m412ge(Long.valueOf(timestampFrom)), GarminEventSampleDao.Properties.Event.m411eq(74)).orderAsc(getTimestampSampleProperty()).limit(1).list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }
}
