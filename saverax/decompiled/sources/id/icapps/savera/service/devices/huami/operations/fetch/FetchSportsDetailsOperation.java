package id.icapps.savera.service.devices.huami.operations.fetch;

import android.text.format.DateUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.export.ActivityTrackExporter;
import id.icapps.savera.export.GPXExporter;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityTrack;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.HuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchSportsDetailsOperation extends AbstractFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchSportsDetailsOperation.class);
    private final AbstractHuamiActivityDetailsParser detailsParser;
    private final String lastSyncTimeKey;
    private final BaseActivitySummary summary;

    /* JADX INFO: Access modifiers changed from: package-private */
    public FetchSportsDetailsOperation(BaseActivitySummary summary, AbstractHuamiActivityDetailsParser detailsParser, HuamiSupport support, String lastSyncTimeKey, int fetchCount) {
        super(support);
        setName("fetching sport details");
        this.summary = summary;
        this.detailsParser = detailsParser;
        this.lastSyncTimeKey = lastSyncTimeKey;
        this.fetchCount = fetchCount;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_sports_details);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected void startFetching(TransactionBuilder builder) {
        LOG.info("start " + getName());
        GregorianCalendar sinceWhen = getLastSuccessfulSyncTime();
        startFetching(builder, HuamiFetchDataType.SPORTS_DETAILS.getCode(), sinceWhen);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean processBufferedData() {
        String trackType;
        LOG.info("{} has finished round {}", getName(), Integer.valueOf(this.fetchCount));
        if (this.buffer.size() == 0) {
            LOG.warn("Buffer is empty");
            return false;
        }
        if (this.detailsParser instanceof HuamiActivityDetailsParser) {
            ((HuamiActivityDetailsParser) this.detailsParser).setSkipCounterByte(false);
        }
        try {
            ActivityTrack track = this.detailsParser.parse(this.buffer.toByteArray());
            ActivityTrackExporter exporter = new GPXExporter();
            switch (ActivityKind.fromCode(this.summary.getActivityKind())) {
                case CYCLING:
                    trackType = getContext().getString(C1661R.string.activity_type_biking);
                    break;
                case RUNNING:
                    trackType = getContext().getString(C1661R.string.activity_type_running);
                    break;
                case WALKING:
                    trackType = getContext().getString(C1661R.string.activity_type_walking);
                    break;
                case HIKING:
                    trackType = getContext().getString(C1661R.string.activity_type_hiking);
                    break;
                case CLIMBING:
                    trackType = getContext().getString(C1661R.string.activity_type_climbing);
                    break;
                case SWIMMING:
                    trackType = getContext().getString(C1661R.string.activity_type_swimming);
                    break;
                default:
                    trackType = "track";
                    break;
            }
            String rawBytesPath = saveRawBytes();
            String fileName = FileUtils.makeValidFileName("saverawatch-" + trackType.toLowerCase() + "-" + DateTimeUtils.formatIso8601(this.summary.getStartTime()) + ".gpx");
            File targetFile = new File(FileUtils.getExternalFilesDir(), fileName);
            boolean exportGpxSuccess = true;
            try {
                exporter.performExport(track, targetFile);
            } catch (ActivityTrackExporter.GPXTrackEmptyException e) {
                exportGpxSuccess = false;
            }
            DBHandler dbHandler = GBApplication.acquireDB();
            if (exportGpxSuccess) {
                try {
                    this.summary.setGpxTrack(targetFile.getAbsolutePath());
                } finally {
                }
            }
            if (rawBytesPath != null) {
                this.summary.setRawDetailsPath(rawBytesPath);
            }
            dbHandler.getDaoSession().getBaseActivitySummaryDao().update(this.summary);
            if (dbHandler != null) {
                dbHandler.close();
            }
            GregorianCalendar endTime = BLETypeConversions.createCalendar();
            endTime.setTime(this.summary.getEndTime());
            saveLastSyncTimestamp(endTime);
            if (needsAnotherFetch(endTime)) {
                FetchSportsSummaryOperation nextOperation = new FetchSportsSummaryOperation((HuamiSupport) getSupport(), this.fetchCount);
                ((HuamiSupport) getSupport()).getFetchOperationQueue().add(0, nextOperation);
            }
            return true;
        } catch (Exception e2) {
            C2505GB.toast(getContext(), "Error saving activity details: " + e2.getMessage(), 1, 3, e2);
            return false;
        }
    }

    private boolean needsAnotherFetch(GregorianCalendar lastSyncTimestamp) {
        if (this.fetchCount > 10) {
            LOG.warn("Already have 5 fetch rounds, not doing another one.");
            return false;
        }
        if (DateUtils.isToday(lastSyncTimestamp.getTimeInMillis())) {
            LOG.info("Hopefully no further fetch needed, last synced timestamp is from today.");
            return false;
        }
        if (lastSyncTimestamp.getTimeInMillis() > System.currentTimeMillis()) {
            LOG.warn("Not doing another fetch since last synced timestamp is in the future: {}", DateTimeUtils.formatDateTime(lastSyncTimestamp.getTime()));
            return false;
        }
        LOG.info("Doing another fetch since last sync timestamp is still too old: {}", DateTimeUtils.formatDateTime(lastSyncTimestamp.getTime()));
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return this.lastSyncTimeKey;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    public GregorianCalendar getLastSuccessfulSyncTime() {
        GregorianCalendar calendar = BLETypeConversions.createCalendar();
        calendar.setTime(this.summary.getStartTime());
        return calendar;
    }

    private String saveRawBytes() {
        String fileName = FileUtils.makeValidFileName(String.format("%s.bin", DateTimeUtils.formatIso8601(this.summary.getStartTime())));
        try {
            File targetFolder = new File(FileUtils.getExternalFilesDir(), "rawDetails");
            targetFolder.mkdirs();
            File targetFile = new File(targetFolder, fileName);
            FileOutputStream outputStream = new FileOutputStream(targetFile);
            outputStream.write(this.buffer.toByteArray());
            outputStream.close();
            return targetFile.getAbsolutePath();
        } catch (IOException e) {
            LOG.error("Failed to save raw bytes", (Throwable) e);
            return null;
        }
    }
}
