package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiSleepRespiratoryRateSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiSleepRespiratoryRateSample;
import id.icapps.savera.entities.User;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchSleepRespiratoryRateOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchSleepRespiratoryRateOperation.class);

    public FetchSleepRespiratoryRateOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.SLEEP_RESPIRATORY_RATE);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_sleep_respiratory_rate_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        byte[] bArr = bytes;
        if (bArr.length % 8 != 0) {
            LOG.error("Unexpected length for sleep respiratory rate data {}, not divisible by 8", Integer.valueOf(bArr.length));
            return false;
        }
        List<HuamiSleepRespiratoryRateSample> samples = new ArrayList<>();
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        while (buf.position() < bArr.length) {
            long timestampSeconds = buf.getInt();
            byte utcOffsetInQuarterHours = buf.get();
            int respiratoryRate = buf.get() & 255;
            byte unknown1 = buf.get();
            byte unknown2 = buf.get();
            timestamp.setTimeInMillis(1000 * timestampSeconds);
            LOG.trace("Sleep Respiratory Rate at {} + {}: respiratoryRate={} unknown1={} unknown2={}", timestamp.getTime(), Integer.valueOf(respiratoryRate), Byte.valueOf(utcOffsetInQuarterHours), Byte.valueOf(unknown1), Byte.valueOf(unknown2));
            HuamiSleepRespiratoryRateSample sample = new HuamiSleepRespiratoryRateSample();
            sample.setTimestamp(timestamp.getTimeInMillis());
            sample.setUtcOffset(900000 * utcOffsetInQuarterHours);
            sample.setRate(respiratoryRate);
            samples.add(sample);
            bArr = bytes;
        }
        return persistSamples(samples);
    }

    protected boolean persistSamples(List<HuamiSleepRespiratoryRateSample> samples) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                HuamiCoordinator coordinator = (HuamiCoordinator) getDevice().getDeviceCoordinator();
                HuamiSleepRespiratoryRateSampleProvider sampleProvider = coordinator.getRespiratoryRateSampleProvider(getDevice(), session);
                for (HuamiSleepRespiratoryRateSample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                LOG.debug("Will persist {} sleep respiratory rate samples", Integer.valueOf(samples.size()));
                sampleProvider.addSamples(samples);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving sleep respiratory rate samples", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastSleepRespiratoryRateTimeMillis";
    }
}
