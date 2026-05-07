package id.icapps.savera.devices.huawei;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractTimeSampleProvider;
import id.icapps.savera.entities.AbstractSpo2Sample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuaweiActivitySample;
import id.icapps.savera.entities.HuaweiActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HuaweiSpo2SampleProvider extends AbstractTimeSampleProvider<HuaweiSpo2Sample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiSpo2SampleProvider.class);
    private final HuaweiSampleProvider huaweiSampleProvider;

    public HuaweiSpo2SampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
        this.huaweiSampleProvider = new HuaweiSampleProvider(getDevice(), getSession());
    }

    private HuaweiSpo2Sample activityToSpo2Sample(HuaweiActivitySample sample) {
        return new HuaweiSpo2Sample(-1, 1000 * sample.getTimestamp(), sample.getUserId(), sample.getDeviceId(), sample.getSpo());
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public List<HuaweiSpo2Sample> getAllSamples(long timestampFrom, long timestampTo) {
        List<HuaweiActivitySample> activitySamples = this.huaweiSampleProvider.getAllActivitySamples((int) (timestampFrom / 1000), (int) (timestampTo / 1000));
        List<HuaweiSpo2Sample> spo2Samples = new ArrayList<>(activitySamples.size());
        for (HuaweiActivitySample sample : activitySamples) {
            if (sample.getSpo() != -1) {
                spo2Samples.add(activityToSpo2Sample(sample));
            }
        }
        return spo2Samples;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public void addSample(HuaweiSpo2Sample activitySample) {
        LOG.error("Huawei Spo2 sample provider addSample called!");
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<HuaweiSpo2Sample> activitySamples) {
        LOG.error("Huawei Spo2 sample provider addSamples called!");
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public HuaweiSpo2Sample getLatestSample() {
        QueryBuilder<HuaweiActivitySample> qb = this.huaweiSampleProvider.getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = this.huaweiSampleProvider.getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).where(HuaweiActivitySampleDao.Properties.Spo.notEq(-1), new WhereCondition[0]).orderDesc(this.huaweiSampleProvider.getTimestampSampleProperty()).limit(1);
        List<HuaweiActivitySample> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        return activityToSpo2Sample(samples.get(0));
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider, id.icapps.savera.devices.TimeSampleProvider
    public HuaweiSpo2Sample getFirstSample() {
        QueryBuilder<HuaweiActivitySample> qb = this.huaweiSampleProvider.getSampleDao().queryBuilder();
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return null;
        }
        Property deviceProperty = this.huaweiSampleProvider.getDeviceIdentifierSampleProperty();
        qb.where(deviceProperty.m411eq(dbDevice.getId()), new WhereCondition[0]).where(HuaweiActivitySampleDao.Properties.Spo.notEq(-1), new WhereCondition[0]).orderAsc(this.huaweiSampleProvider.getTimestampSampleProperty()).limit(1);
        List<HuaweiActivitySample> samples = qb.build().list();
        if (samples.isEmpty()) {
            return null;
        }
        return activityToSpo2Sample(samples.get(0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public void detachFromSession() {
        LOG.warn("Huawei Spo2 sample provider detachFromSession called!");
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    public AbstractDao<HuaweiSpo2Sample, ?> getSampleDao() {
        LOG.error("Huawei Spo2 sample provider getSampleDao called!");
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getTimestampSampleProperty() {
        LOG.warn("Huawei Spo2 sample provider getTimestampSampleProperty called!");
        return this.huaweiSampleProvider.getTimestampSampleProperty();
    }

    @Override // id.icapps.savera.devices.AbstractTimeSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        LOG.warn("Huawei Spo2 sample provider getDeviceIdentifierSampleProperty called!");
        return this.huaweiSampleProvider.getDeviceIdentifierSampleProperty();
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public HuaweiSpo2Sample createSample() {
        return new HuaweiSpo2Sample();
    }

    /* loaded from: classes15.dex */
    public static class HuaweiSpo2Sample extends AbstractSpo2Sample {
        private long deviceId;
        private int spo2;
        private long timestamp;
        private int typeNum;
        private long userId;

        public HuaweiSpo2Sample() {
        }

        public HuaweiSpo2Sample(int typeNum, long timestamp, long userId, long deviceId, int spo2) {
            this.typeNum = typeNum;
            this.timestamp = timestamp;
            this.userId = userId;
            this.deviceId = deviceId;
            this.spo2 = spo2;
        }

        @Override // id.icapps.savera.entities.AbstractSpo2Sample
        public int getTypeNum() {
            return this.typeNum;
        }

        @Override // id.icapps.savera.entities.AbstractTimeSample
        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }

        @Override // id.icapps.savera.entities.AbstractTimeSample
        public long getUserId() {
            return this.userId;
        }

        @Override // id.icapps.savera.entities.AbstractTimeSample
        public void setUserId(long userId) {
            this.userId = userId;
        }

        @Override // id.icapps.savera.entities.AbstractTimeSample
        public long getDeviceId() {
            return this.deviceId;
        }

        @Override // id.icapps.savera.entities.AbstractTimeSample
        public void setDeviceId(long deviceId) {
            this.deviceId = deviceId;
        }

        @Override // id.icapps.savera.model.Spo2Sample
        public int getSpo2() {
            return this.spo2;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }
    }
}
