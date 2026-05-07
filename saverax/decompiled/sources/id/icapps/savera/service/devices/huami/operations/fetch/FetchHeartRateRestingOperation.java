package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiHeartRateRestingSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiHeartRateRestingSample;
import id.icapps.savera.entities.User;
import id.icapps.savera.service.btle.BLETypeConversions;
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
public class FetchHeartRateRestingOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchHeartRateRestingOperation.class);

    public FetchHeartRateRestingOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.RESTING_HEART_RATE);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_hr_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        if (bytes.length % 6 != 0) {
            LOG.warn("Unexpected buffered rest heart rate data size {} is not a multiple of 6", Integer.valueOf(bytes.length));
            return false;
        }
        List<HuamiHeartRateRestingSample> samples = new ArrayList<>();
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        while (buffer.position() < bytes.length) {
            long currentTimestamp = BLETypeConversions.toUnsigned(buffer.getInt()) * 1000;
            timestamp.setTimeInMillis(currentTimestamp);
            byte utcOffsetInQuarterHours = buffer.get();
            int hr = buffer.get() & 255;
            LOG.trace("Resting HR at {} + {}: {}", timestamp.getTime(), Byte.valueOf(utcOffsetInQuarterHours), Integer.valueOf(hr));
            HuamiHeartRateRestingSample sample = new HuamiHeartRateRestingSample();
            sample.setTimestamp(timestamp.getTimeInMillis());
            sample.setHeartRate(hr);
            sample.setUtcOffset(900000 * utcOffsetInQuarterHours);
            samples.add(sample);
        }
        return persistSamples(samples);
    }

    protected boolean persistSamples(List<HuamiHeartRateRestingSample> samples) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                HuamiCoordinator coordinator = (HuamiCoordinator) getDevice().getDeviceCoordinator();
                HuamiHeartRateRestingSampleProvider sampleProvider = coordinator.getHeartRateRestingSampleProvider(getDevice(), session);
                for (HuamiHeartRateRestingSample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                LOG.debug("Will persist {} heart rate resting samples", Integer.valueOf(samples.size()));
                sampleProvider.addSamples(samples);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving heart rate resting samples", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastHeartRateRestingTimeMillis";
    }
}
