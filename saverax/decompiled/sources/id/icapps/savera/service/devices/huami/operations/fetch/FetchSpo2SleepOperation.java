package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchSpo2SleepOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchSpo2SleepOperation.class);

    public FetchSpo2SleepOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.SPO2_SLEEP);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_spo2_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        char c = 0;
        if ((bytes.length - 1) % 30 != 0) {
            LOG.error("Unexpected length for sleep spo2 data {}, not divisible by 30", Integer.valueOf(bytes.length));
            return false;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int version = buf.get() & 255;
        if (version == 2) {
            while (buf.position() < bytes.length) {
                long timestampSeconds = buf.getInt();
                int spo2 = buf.get() & 255;
                int duration = buf.get() & 255;
                byte[] spo2High = new byte[6];
                byte[] spo2Low = new byte[6];
                byte[] signalQuality = new byte[8];
                byte[] extend = new byte[4];
                buf.get(spo2High);
                buf.get(spo2Low);
                buf.get(signalQuality);
                buf.get(extend);
                timestamp.setTimeInMillis(timestampSeconds * 1000);
                Logger logger = LOG;
                Date time = timestamp.getTime();
                Integer valueOf = Integer.valueOf(spo2);
                Integer valueOf2 = Integer.valueOf(duration);
                Object[] objArr = new Object[7];
                objArr[c] = time;
                objArr[1] = valueOf;
                objArr[2] = valueOf2;
                objArr[3] = spo2High;
                objArr[4] = spo2Low;
                objArr[5] = signalQuality;
                objArr[6] = extend;
                logger.debug("SPO2 (sleep) at {}: {} duration={} high={} low={} signalQuality={}, extend={}", objArr);
                c = 0;
            }
            return true;
        }
        LOG.error("Unknown sleep spo2 data version {}", Integer.valueOf(version));
        return false;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastSpo2sleepTimeMillis";
    }
}
