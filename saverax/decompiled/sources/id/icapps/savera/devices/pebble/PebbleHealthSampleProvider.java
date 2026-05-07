package id.icapps.savera.devices.pebble;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.PebbleHealthActivityOverlay;
import id.icapps.savera.entities.PebbleHealthActivityOverlayDao;
import id.icapps.savera.entities.PebbleHealthActivitySample;
import id.icapps.savera.entities.PebbleHealthActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.Collections;
import java.util.List;

/* loaded from: classes10.dex */
public class PebbleHealthSampleProvider extends AbstractSampleProvider<PebbleHealthActivitySample> {
    public static final int TYPE_ACTIVITY = -1;
    public static final int TYPE_DEEP_NAP = 4;
    public static final int TYPE_DEEP_SLEEP = 2;
    public static final int TYPE_LIGHT_NAP = 3;
    public static final int TYPE_LIGHT_SLEEP = 1;
    public static final int TYPE_RUN = 6;
    public static final int TYPE_WALK = 5;
    protected final float movementDivisor;

    public PebbleHealthSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
        this.movementDivisor = 8000.0f;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider, id.icapps.savera.devices.SampleProvider
    public List<PebbleHealthActivitySample> getAllActivitySamples(int timestamp_from, int timestamp_to) {
        List<PebbleHealthActivitySample> samples = super.getGBActivitySamples(timestamp_from, timestamp_to);
        Device dbDevice = DBHelper.findDevice(getDevice(), getSession());
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        QueryBuilder<PebbleHealthActivityOverlay> qb = getSession().getPebbleHealthActivityOverlayDao().queryBuilder();
        qb.where(PebbleHealthActivityOverlayDao.Properties.DeviceId.m411eq(dbDevice.getId()), PebbleHealthActivityOverlayDao.Properties.TimestampTo.m412ge(Integer.valueOf(timestamp_from))).where(PebbleHealthActivityOverlayDao.Properties.TimestampFrom.m416le(Integer.valueOf(timestamp_to)), new WhereCondition[0]);
        List<PebbleHealthActivityOverlay> overlayRecords = qb.build().list();
        for (PebbleHealthActivityOverlay overlay : overlayRecords) {
            for (PebbleHealthActivitySample sample : samples) {
                if (overlay.getTimestampFrom() <= sample.getTimestamp() && sample.getTimestamp() < overlay.getTimestampTo()) {
                    sample.setRawKind(overlay.getRawKind());
                }
            }
        }
        detachFromSession();
        return samples;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<PebbleHealthActivitySample, ?> getSampleDao() {
        return getSession().getPebbleHealthActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return PebbleHealthActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return PebbleHealthActivitySampleDao.Properties.DeviceId;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public PebbleHealthActivitySample createActivitySample() {
        return new PebbleHealthActivitySample();
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        switch (rawType) {
            case -1:
            case 5:
            case 6:
                return ActivityKind.ACTIVITY;
            case 0:
            default:
                return ActivityKind.UNKNOWN;
            case 1:
            case 3:
                return ActivityKind.LIGHT_SLEEP;
            case 2:
            case 4:
                return ActivityKind.DEEP_SLEEP;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        switch (activityKind) {
            case DEEP_SLEEP:
                return 2;
            case LIGHT_SLEEP:
                return 1;
            default:
                return -1;
        }
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        return rawIntensity / 8000.0f;
    }
}
