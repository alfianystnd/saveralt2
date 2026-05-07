package id.icapps.savera.devices.huami;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.HuamiExtendedActivitySample;
import id.icapps.savera.entities.HuamiExtendedActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.List;

/* loaded from: classes4.dex */
public class HuamiExtendedSampleProvider extends AbstractSampleProvider<HuamiExtendedActivitySample> {
    public static final int TYPE_CHARGING = 118;
    public static final int TYPE_CUSTOM_DEEP_SLEEP = 121;
    public static final int TYPE_CUSTOM_REM_SLEEP = 122;
    public static final int TYPE_CUSTOM_UNSET = -1;
    public static final int TYPE_NOT_WORN = 115;
    public static final int TYPE_OUTDOOR_RUNNING = 64;
    public static final int TYPE_SLEEP = 120;

    public HuamiExtendedSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 256.0f;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<HuamiExtendedActivitySample, ?> getSampleDao() {
        return getSession().getHuamiExtendedActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return HuamiExtendedActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HuamiExtendedActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return HuamiExtendedActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public HuamiExtendedActivitySample createActivitySample() {
        return new HuamiExtendedActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected List<HuamiExtendedActivitySample> getGBActivitySamples(int timestamp_from, int timestamp_to) {
        List<HuamiExtendedActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        postProcess(samples);
        return samples;
    }

    private void postProcess(List<HuamiExtendedActivitySample> samples) {
        if (samples.isEmpty()) {
            return;
        }
        for (HuamiExtendedActivitySample sample : samples) {
            if (sample.getRawKind() == 120) {
                sample.setDeepSleep(Integer.valueOf(sample.getDeepSleep().intValue() & 127));
                sample.setRemSleep(Integer.valueOf(sample.getRemSleep().intValue() & 127));
                if (sample.getRemSleep().intValue() > 55) {
                    sample.setRawKind(TYPE_CUSTOM_REM_SLEEP);
                    sample.setRawIntensity(sample.getRemSleep().intValue());
                } else if (sample.getDeepSleep().intValue() > 42) {
                    sample.setRawKind(TYPE_CUSTOM_DEEP_SLEEP);
                    sample.setRawIntensity(sample.getDeepSleep().intValue());
                } else {
                    sample.setRawIntensity(sample.getSleep().intValue());
                }
            }
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case 64:
                return ActivityKind.RUNNING;
            case 115:
            case TYPE_CHARGING /* 118 */:
                return ActivityKind.NOT_WORN;
            case 120:
                return ActivityKind.LIGHT_SLEEP;
            case TYPE_CUSTOM_DEEP_SLEEP /* 121 */:
                return ActivityKind.DEEP_SLEEP;
            case TYPE_CUSTOM_REM_SLEEP /* 122 */:
                return ActivityKind.REM_SLEEP;
            default:
                return ActivityKind.UNKNOWN;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case RUNNING:
                return 64;
            case NOT_WORN:
                return 115;
            case LIGHT_SLEEP:
            case DEEP_SLEEP:
            case REM_SLEEP:
                return 120;
            default:
                return -1;
        }
    }
}
