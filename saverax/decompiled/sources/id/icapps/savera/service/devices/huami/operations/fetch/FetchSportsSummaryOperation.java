package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.huami.HuamiActivitySummaryParser;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.AbstractHuamiActivityDetailsParser;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchSportsSummaryOperation extends AbstractFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchSportsSummaryOperation.class);

    public FetchSportsSummaryOperation(HuamiSupport support, int fetchCount) {
        super(support);
        setName("fetching sport summaries");
        this.fetchCount = fetchCount;
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_sports_summaries);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected void startFetching(TransactionBuilder builder) {
        LOG.info("start" + getName());
        GregorianCalendar sinceWhen = getLastSuccessfulSyncTime();
        startFetching(builder, HuamiFetchDataType.SPORTS_SUMMARIES.getCode(), sinceWhen);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean processBufferedData() {
        LOG.info("{} has finished round {}", getName(), Integer.valueOf(this.fetchCount));
        if (this.buffer.size() < 2) {
            LOG.warn("Buffer size {} too small for activity summary", Integer.valueOf(this.buffer.size()));
            return false;
        }
        DeviceCoordinator coordinator = getDevice().getDeviceCoordinator();
        ActivitySummaryParser summaryParser = coordinator.getActivitySummaryParser(getDevice(), getContext());
        BaseActivitySummary summary = new BaseActivitySummary();
        summary.setStartTime(getLastStartTimestamp().getTime());
        summary.setRawSummaryData(this.buffer.toByteArray());
        try {
            BaseActivitySummary summary2 = summaryParser.parseBinaryData(summary, true);
            if (summary2 == null) {
                return false;
            }
            summary2.setSummaryData(null);
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    DaoSession session = dbHandler.getDaoSession();
                    Device device = DBHelper.getDevice(getDevice(), session);
                    User user = DBHelper.getUser(session);
                    summary2.setDevice(device);
                    summary2.setUser(user);
                    summary2.setRawSummaryData(this.buffer.toByteArray());
                    session.getBaseActivitySummaryDao().insertOrReplace(summary2);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    AbstractHuamiActivityDetailsParser detailsParser = ((HuamiActivitySummaryParser) summaryParser).getDetailsParser(summary2);
                    FetchSportsDetailsOperation nextOperation = new FetchSportsDetailsOperation(summary2, detailsParser, (HuamiSupport) getSupport(), getLastSyncTimeKey(), this.fetchCount);
                    ((HuamiSupport) getSupport()).getFetchOperationQueue().add(0, nextOperation);
                    return true;
                } finally {
                }
            } catch (Exception ex) {
                C2505GB.toast(getContext(), "Error saving activity summary", 1, 3, ex);
                return false;
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Failed to parse activity summary", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastSportsActivityTimeMillis";
    }
}
