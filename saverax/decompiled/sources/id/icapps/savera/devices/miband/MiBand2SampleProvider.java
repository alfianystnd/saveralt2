package id.icapps.savera.devices.miband;

import de.greenrobot.dao.query.QueryBuilder;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.MiBandActivitySample;
import id.icapps.savera.entities.MiBandActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.List;

/* loaded from: classes9.dex */
public class MiBand2SampleProvider extends AbstractMiBandSampleProvider {
    public MiBand2SampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public List<MiBandActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        List<MiBandActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        postprocess(samples);
        return samples;
    }

    private void postprocess(List<MiBandActivitySample> samples) {
        if (samples.isEmpty()) {
            return;
        }
        int lastValidKind = determinePreviousValidActivityType(samples.get(0));
        for (MiBandActivitySample sample : samples) {
            int rawKind = sample.getRawKind();
            if (rawKind != -1) {
                rawKind &= 15;
                sample.setRawKind(rawKind);
            }
            switch (rawKind) {
                case 0:
                case 10:
                    if (lastValidKind != -1) {
                        sample.setRawKind(lastValidKind);
                        break;
                    } else {
                        break;
                    }
                default:
                    lastValidKind = rawKind;
                    break;
            }
        }
    }

    private int determinePreviousValidActivityType(MiBandActivitySample sample) {
        QueryBuilder<MiBandActivitySample> qb = getSampleDao().queryBuilder();
        qb.where(MiBandActivitySampleDao.Properties.DeviceId.m411eq(Long.valueOf(sample.getDeviceId())), MiBandActivitySampleDao.Properties.UserId.m411eq(Long.valueOf(sample.getUserId())), MiBandActivitySampleDao.Properties.Timestamp.m417lt(Integer.valueOf(sample.getTimestamp())), MiBandActivitySampleDao.Properties.RawKind.notIn(0, 10, -1, 16, 80, 96, 112));
        qb.orderDesc(MiBandActivitySampleDao.Properties.Timestamp);
        qb.limit(1);
        List<MiBandActivitySample> result = qb.build().list();
        if (result.isEmpty()) {
            return -1;
        }
        return result.get(0).getRawKind() & 15;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return HuamiConst.toActivityKind(rawType);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        return HuamiConst.toRawActivityType(activityKind);
    }
}
