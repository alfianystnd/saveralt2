package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class AbstractRepeatingFetchOperation extends AbstractFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractRepeatingFetchOperation.class);
    protected final HuamiFetchDataType dataType;

    protected abstract boolean handleActivityData(GregorianCalendar gregorianCalendar, byte[] bArr);

    public AbstractRepeatingFetchOperation(HuamiSupport support, HuamiFetchDataType dataType) {
        super(support);
        this.dataType = dataType;
        setName("fetching " + dataType.name());
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected void startFetching(TransactionBuilder builder) {
        GregorianCalendar sinceWhen = getLastSuccessfulSyncTime();
        LOG.info("start {} since {}", getName(), sinceWhen.getTime());
        startFetching(builder, this.dataType.getCode(), sinceWhen);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean processBufferedData() {
        LOG.info("{} has finished round {}, got {} bytes in buffer", getName(), Integer.valueOf(this.fetchCount), Integer.valueOf(this.buffer.size()));
        if (this.buffer.size() == 0) {
            return true;
        }
        byte[] bytes = this.buffer.toByteArray();
        GregorianCalendar timestamp = (GregorianCalendar) this.startTimestamp.clone();
        boolean handleSuccess = handleActivityData(timestamp, bytes);
        if (!handleSuccess) {
            return false;
        }
        timestamp.add(12, 1);
        saveLastSyncTimestamp(timestamp);
        if (needsAnotherFetch(timestamp)) {
            this.buffer.reset();
            ((HuamiSupport) getSupport()).getFetchOperationQueue().add(0, this);
        }
        return true;
    }

    private boolean needsAnotherFetch(GregorianCalendar lastSyncTimestamp) {
        long lastFetchRange = lastSyncTimestamp.getTimeInMillis() - this.startTimestamp.getTimeInMillis();
        if (lastFetchRange < 1000) {
            LOG.warn("Fetch round {} of {} got {} ms of data, stopping to avoid infinite loop", Integer.valueOf(this.fetchCount), getName(), Long.valueOf(lastFetchRange));
            return false;
        }
        if (this.fetchCount > 5) {
            LOG.warn("Already have {} fetch rounds for {}, not doing another one", Integer.valueOf(this.fetchCount), getName());
            return false;
        }
        if (lastSyncTimestamp.getTimeInMillis() >= System.currentTimeMillis()) {
            LOG.warn("Not doing another fetch since last synced timestamp is in the future: {}", lastSyncTimestamp.getTime());
            return false;
        }
        LOG.info("Doing another fetch since last sync timestamp is still too old: {}", lastSyncTimestamp.getTime());
        return true;
    }

    protected void dumpBytesToExternalStorage(byte[] bytes, GregorianCalendar timestamp) {
        try {
            File externalFilesDir = FileUtils.getExternalFilesDir();
            File targetDir = new File(externalFilesDir, "rawFetchOperations");
            targetDir.mkdirs();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.US);
            String filename = getClass().getSimpleName() + "_" + timestamp.getTime().getTime() + "_" + dateFormat.format(timestamp.getTime()) + ".bin";
            File outputFile = new File(targetDir, filename);
            OutputStream outputStream = new FileOutputStream(outputFile);
            outputStream.write(bytes);
            outputStream.close();
        } catch (Exception e) {
            LOG.error("Failed to dump bytes to storage", (Throwable) e);
        }
    }
}
