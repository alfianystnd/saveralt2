package id.icapps.savera.devices.hplus;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HPlusHealthActivityOverlay;
import id.icapps.savera.entities.HPlusHealthActivityOverlayDao;
import id.icapps.savera.entities.HPlusHealthActivitySample;
import id.icapps.savera.entities.HPlusHealthActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes13.dex */
public class HPlusHealthSampleProvider extends AbstractSampleProvider<HPlusHealthActivitySample> {
    public HPlusHealthSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case 0:
            case 100:
            case 101:
            case 102:
            case 103:
                return ActivityKind.UNKNOWN;
            default:
                return ActivityKind.fromCode(rawType);
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case DEEP_SLEEP:
            case LIGHT_SLEEP:
                return activityKind.getCode();
            default:
                return 102;
        }
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return HPlusHealthActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public HPlusHealthActivitySample createActivitySample() {
        return new HPlusHealthActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 100.0f;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return HPlusHealthActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<HPlusHealthActivitySample, ?> getSampleDao() {
        return getSession().getHPlusHealthActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider, id.icapps.savera.devices.SampleProvider
    public List<HPlusHealthActivitySample> getAllActivitySamples(int timestamp_from, int timestamp_to) {
        List<HPlusHealthActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        QueryBuilder<HPlusHealthActivityOverlay> qb = getSession().getHPlusHealthActivityOverlayDao().queryBuilder();
        qb.where(HPlusHealthActivityOverlayDao.Properties.DeviceId.m411eq(dbDevice.getId()), HPlusHealthActivityOverlayDao.Properties.TimestampFrom.m412ge(Integer.valueOf(timestamp_from - 86400)), HPlusHealthActivityOverlayDao.Properties.TimestampTo.m416le(Integer.valueOf(timestamp_to)), HPlusHealthActivityOverlayDao.Properties.TimestampTo.m412ge(Integer.valueOf(timestamp_from)));
        List<HPlusHealthActivityOverlay> overlayRecords = qb.build().list();
        for (HPlusHealthActivityOverlay overlay : overlayRecords) {
            insertVirtualItem(samples, Math.max(overlay.getTimestampFrom() - 1, timestamp_from), overlay.getDeviceId(), overlay.getUserId());
            insertVirtualItem(samples, Math.max(overlay.getTimestampFrom(), timestamp_from), overlay.getDeviceId(), overlay.getUserId());
            insertVirtualItem(samples, Math.min(overlay.getTimestampTo() - 1, timestamp_to - 1), overlay.getDeviceId(), overlay.getUserId());
            insertVirtualItem(samples, Math.min(overlay.getTimestampTo(), timestamp_to), overlay.getDeviceId(), overlay.getUserId());
        }
        Collections.sort(samples, new Comparator<HPlusHealthActivitySample>() { // from class: id.icapps.savera.devices.hplus.HPlusHealthSampleProvider.1
            @Override // java.util.Comparator
            public int compare(HPlusHealthActivitySample one, HPlusHealthActivitySample other) {
                return one.getTimestamp() - other.getTimestamp();
            }
        });
        Iterator<HPlusHealthActivityOverlay> it = overlayRecords.iterator();
        while (true) {
            int i = 102;
            if (!it.hasNext()) {
                break;
            }
            HPlusHealthActivityOverlay overlay2 = it.next();
            long nonSleepTimeEnd = 0;
            for (HPlusHealthActivitySample sample : samples) {
                if (sample.getRawKind() != ActivityKind.NOT_WORN.getCode() && sample.getTimestamp() >= overlay2.getTimestampFrom() && sample.getTimestamp() < overlay2.getTimestampTo() && (overlay2.getRawKind() == ActivityKind.NOT_WORN.getCode() || overlay2.getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || overlay2.getRawKind() == ActivityKind.DEEP_SLEEP.getCode())) {
                    if (sample.getRawKind() == i && sample.getSteps() > 0) {
                        nonSleepTimeEnd = sample.getTimestamp() + 600;
                    } else if (sample.getRawKind() != 103 || sample.getTimestamp() > nonSleepTimeEnd) {
                        if (overlay2.getRawKind() == ActivityKind.NOT_WORN.getCode()) {
                            sample.setHeartRate(0);
                        }
                        if (sample.getRawKind() != ActivityKind.NOT_WORN.getCode()) {
                            sample.setRawKind(overlay2.getRawKind());
                        }
                        sample.setRawIntensity(10);
                    }
                }
                i = 102;
            }
        }
        Calendar today = GregorianCalendar.getInstance();
        today.set(11, 0);
        today.set(12, 0);
        today.set(13, 0);
        today.set(14, 0);
        int stepsTodayMax = 0;
        int stepsTodayCount = 0;
        HPlusHealthActivitySample lastSample = null;
        for (HPlusHealthActivitySample sample2 : samples) {
            if (sample2.getTimestamp() >= today.getTimeInMillis() / 1000) {
                if (sample2.getRawKind() == 103) {
                    stepsTodayMax = Math.max(stepsTodayMax, sample2.getSteps());
                } else if (sample2.getRawKind() == 102) {
                    stepsTodayCount += sample2.getSteps();
                }
                sample2.setSteps(-1);
                lastSample = sample2;
            } else if (sample2.getRawKind() != 101) {
                sample2.setSteps(-1);
            }
        }
        if (lastSample != null) {
            lastSample.setSteps(Math.max(stepsTodayCount, stepsTodayMax));
        }
        detachFromSession();
        return samples;
    }

    private void insertVirtualItem(List<HPlusHealthActivitySample> samples, int timestamp, long deviceId, long userId) {
        HPlusHealthActivitySample sample = new HPlusHealthActivitySample(timestamp, deviceId, userId, null, ActivityKind.UNKNOWN.getCode(), 1, -1, -1, -1, -1);
        sample.setProvider(this);
        samples.add(sample);
    }
}
