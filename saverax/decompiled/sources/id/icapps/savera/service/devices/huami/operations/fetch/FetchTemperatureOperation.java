package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchTemperatureOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchTemperatureOperation.class);

    public FetchTemperatureOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.TEMPERATURE);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_temperature);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        if (bytes.length % 8 != 0) {
            LOG.info("Unexpected buffered temperature data size {} is not a multiple of 8", Integer.valueOf(bytes.length));
            return false;
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        while (buffer.position() < bytes.length) {
            int temperature = buffer.getShort();
            byte[] unknown = new byte[6];
            buffer.get(unknown);
            LOG.warn("Temperature: {}, unknown={}", Integer.valueOf(temperature), C2505GB.hexdump(unknown));
        }
        return false;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastTemperatureTimeMillis";
    }
}
