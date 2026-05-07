package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiSpo2SampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiSpo2Sample;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchSpo2NormalOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchSpo2NormalOperation.class);

    public FetchSpo2NormalOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.SPO2_NORMAL);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_spo2_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        char c = 1;
        char c2 = 0;
        if ((bytes.length - 1) % 65 != 0) {
            LOG.error("Unexpected length for spo2 data {}, not divisible by 65", Integer.valueOf(bytes.length));
            return false;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int version = buf.get() & 255;
        if (version != 2) {
            LOG.error("Unknown normal spo2 data version {}", Integer.valueOf(version));
            return false;
        }
        List<HuamiSpo2Sample> samples = new ArrayList<>();
        while (buf.position() < bytes.length) {
            long timestampSeconds = buf.getInt();
            byte spo2raw = buf.get();
            boolean autoMeasurement = spo2raw < 0;
            byte spo2 = (byte) (spo2raw < 0 ? spo2raw + 128 : spo2raw);
            byte[] unknown = new byte[60];
            buf.get(unknown);
            timestamp.setTimeInMillis(1000 * timestampSeconds);
            Logger logger = LOG;
            Date time = timestamp.getTime();
            Byte valueOf = Byte.valueOf(spo2);
            Boolean valueOf2 = Boolean.valueOf(autoMeasurement);
            Object[] objArr = new Object[3];
            objArr[c2] = time;
            objArr[c] = valueOf;
            objArr[2] = valueOf2;
            logger.trace("SPO2 at {}: {} auto={}", objArr);
            HuamiSpo2Sample sample = new HuamiSpo2Sample();
            int version2 = version;
            sample.setTimestamp(timestamp.getTimeInMillis());
            sample.setTypeNum((autoMeasurement ? Spo2Sample.Type.AUTOMATIC : Spo2Sample.Type.MANUAL).getNum());
            sample.setSpo2(spo2);
            samples.add(sample);
            version = version2;
            c = 1;
            c2 = 0;
        }
        return persistSamples(samples);
    }

    protected boolean persistSamples(List<HuamiSpo2Sample> samples) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                HuamiCoordinator coordinator = (HuamiCoordinator) getDevice().getDeviceCoordinator();
                HuamiSpo2SampleProvider sampleProvider = coordinator.getSpo2SampleProvider(getDevice(), session);
                for (HuamiSpo2Sample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                LOG.debug("Will persist {} normal spo2 samples", Integer.valueOf(samples.size()));
                sampleProvider.addSamples(samples);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving normal spo2 samples", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastSpo2normalTimeMillis";
    }
}
