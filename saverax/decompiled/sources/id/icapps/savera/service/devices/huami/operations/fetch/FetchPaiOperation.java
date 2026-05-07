package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiPaiSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiPaiSample;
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
public class FetchPaiOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchPaiOperation.class);

    public FetchPaiOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.PAI);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_pai_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        List<HuamiPaiSample> samples = new ArrayList<>();
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        while (buf.position() < bytes.length) {
            int type = buf.get() & 255;
            if (type != 5) {
                LOG.error("Unsupported PAI type {}", Integer.valueOf(type));
                return false;
            }
            long timestampSeconds = buf.getInt();
            timestamp.setTimeInMillis(1000 * timestampSeconds);
            byte utcOffsetInQuarterHours = buf.get();
            byte[] unknown1 = new byte[31];
            buf.get(unknown1);
            float paiLow = buf.getFloat();
            float paiModerate = buf.getFloat();
            float paiHigh = buf.getFloat();
            short timeLow = buf.getShort();
            short timeModerate = buf.getShort();
            short timeHigh = buf.getShort();
            float paiToday = buf.getFloat();
            float paiTotal = buf.getFloat();
            byte[] unknown2 = new byte[39];
            buf.get(unknown2);
            ByteBuffer buf2 = buf;
            LOG.trace("PAI at {} + {}: paiLow={} paiModerate={} paiHigh={} timeLow={} timeMid={} timeHigh={} paiToday={} paiTotal={} unknown1={} unknown2={}", timestamp.getTime(), Byte.valueOf(utcOffsetInQuarterHours), Float.valueOf(paiLow), Float.valueOf(paiModerate), Float.valueOf(paiHigh), Short.valueOf(timeLow), Short.valueOf(timeModerate), Short.valueOf(timeHigh), Float.valueOf(paiToday), Float.valueOf(paiTotal), C2505GB.hexdump(unknown1), C2505GB.hexdump(unknown2));
            HuamiPaiSample sample = new HuamiPaiSample();
            sample.setTimestamp(timestamp.getTimeInMillis());
            sample.setUtcOffset(900000 * utcOffsetInQuarterHours);
            sample.setPaiLow(paiLow);
            sample.setPaiModerate(paiModerate);
            sample.setPaiHigh(paiHigh);
            sample.setTimeLow(timeLow);
            sample.setTimeModerate(timeModerate);
            sample.setTimeHigh(timeHigh);
            sample.setPaiToday(paiToday);
            sample.setPaiTotal(paiTotal);
            samples.add(sample);
            buf = buf2;
        }
        return persistSamples(samples);
    }

    protected boolean persistSamples(List<HuamiPaiSample> samples) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                HuamiCoordinator coordinator = (HuamiCoordinator) getDevice().getDeviceCoordinator();
                HuamiPaiSampleProvider sampleProvider = coordinator.getPaiSampleProvider(getDevice(), session);
                for (HuamiPaiSample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                LOG.debug("Will persist {} pai samples", Integer.valueOf(samples.size()));
                sampleProvider.addSamples(samples);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving pai samples", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastPaiTimeMillis";
    }
}
