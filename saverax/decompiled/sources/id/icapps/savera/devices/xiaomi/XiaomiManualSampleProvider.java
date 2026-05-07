package id.icapps.savera.devices.xiaomi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.XiaomiManualSample;
import id.icapps.savera.entities.XiaomiManualSampleDao;
import id.icapps.savera.impl.GBDevice;
import java.util.List;

/* loaded from: classes11.dex */
public class XiaomiManualSampleProvider extends AbstractTimeSampleProvider<XiaomiManualSample> {
    public static final int TYPE_HR = 17;
    public static final int TYPE_SPO2 = 18;
    public static final int TYPE_STRESS = 19;
    public static final int TYPE_TEMPERATURE = 68;

    public XiaomiManualSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<XiaomiManualSample, ?> getSampleDao() {
        return getSession().getXiaomiManualSampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        return XiaomiManualSampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return XiaomiManualSampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public XiaomiManualSample createSample() {
        return new XiaomiManualSample();
    }

    public XiaomiManualSample getLatestSample(int type) {
        QueryBuilder<XiaomiManualSample> qb = getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).where(XiaomiManualSampleDao.Properties.Type.m411eq(Integer.valueOf(type)), new WhereCondition[0]).orderDesc(getTimestampSampleProperty()).limit(1);
        List<XiaomiManualSample> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }

    public XiaomiManualSample getFirstSample(int type) {
        QueryBuilder<XiaomiManualSample> qb = getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).where(XiaomiManualSampleDao.Properties.Type.m411eq(Integer.valueOf(type)), new WhereCondition[0]).orderAsc(getTimestampSampleProperty()).limit(1);
        List<XiaomiManualSample> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        return samples.get(0);
    }
}
