package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchDebugLogsOperation extends AbstractFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchDebugLogsOperation.class);
    private FileOutputStream logOutputStream;

    public FetchDebugLogsOperation(HuamiSupport support) {
        super(support);
        setName("fetch debug logs");
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_debug_logs);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected void startFetching(TransactionBuilder builder) {
        try {
            File dir = FileUtils.getExternalFilesDir();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
            String filename = "huamidebug_" + dateFormat.format(new Date()) + ".log";
            File outputFile = new File(dir, filename);
            try {
                this.logOutputStream = new FileOutputStream(outputFile);
                GregorianCalendar sinceWhen = getLastSuccessfulSyncTime();
                startFetching(builder, HuamiFetchDataType.DEBUG_LOGS.getCode(), sinceWhen);
            } catch (IOException e) {
                LOG.warn("could not create file " + outputFile, (Throwable) e);
            }
        } catch (IOException e2) {
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastDebugTimeMillis";
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean processBufferedData() {
        LOG.info("{} data has finished", getName());
        try {
            this.logOutputStream.close();
            this.logOutputStream = null;
            return true;
        } catch (IOException e) {
            LOG.error("could not close output stream", (Throwable) e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean validChecksum(int crc32) {
        LOG.warn("Checksum not implemented for debug logs, assuming it's valid");
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected void bufferActivityData(byte[] value) {
        try {
            this.logOutputStream.write(value, 1, value.length - 1);
        } catch (IOException e) {
            LOG.error("could not write to output stream", (Throwable) e);
        }
    }
}
