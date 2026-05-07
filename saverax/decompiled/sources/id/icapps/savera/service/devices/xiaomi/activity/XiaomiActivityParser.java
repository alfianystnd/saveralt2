package id.icapps.savera.service.devices.xiaomi.activity;

import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.impl.DailyDetailsParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.DailySummaryParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.ManualSamplesParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.SleepDetailsParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.SleepStagesParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.WorkoutGpsParser;
import id.icapps.savera.service.devices.xiaomi.activity.impl.WorkoutSummaryParser;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public abstract class XiaomiActivityParser {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiActivityParser.class);

    public abstract boolean parse(XiaomiSupport xiaomiSupport, XiaomiActivityFileId xiaomiActivityFileId, byte[] bArr);

    /* JADX INFO: Access modifiers changed from: protected */
    public BaseActivitySummary findOrCreateBaseActivitySummary(DaoSession session, Device device, User user, XiaomiActivityFileId fileId) {
        BaseActivitySummaryDao summaryDao = session.getBaseActivitySummaryDao();
        QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
        qb.where(BaseActivitySummaryDao.Properties.StartTime.m411eq(fileId.getTimestamp()), new WhereCondition[0]);
        qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]);
        qb.where(BaseActivitySummaryDao.Properties.UserId.m411eq(user.getId()), new WhereCondition[0]);
        List<BaseActivitySummary> summaries = qb.build().list();
        if (summaries.isEmpty()) {
            BaseActivitySummary summary = new BaseActivitySummary();
            summary.setStartTime(fileId.getTimestamp());
            summary.setDevice(device);
            summary.setUser(user);
            summary.setEndTime(fileId.getTimestamp());
            summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
            return summary;
        }
        if (summaries.size() > 1) {
            LOG.warn("Found multiple summaries for {}", fileId);
        }
        return summaries.get(0);
    }

    public static XiaomiActivityParser create(XiaomiActivityFileId fileId) {
        switch (fileId.getType()) {
            case ACTIVITY:
                return createForActivity(fileId);
            case SPORTS:
                return createForSports(fileId);
            default:
                LOG.warn("Unknown file type for {}", fileId);
                return null;
        }
    }

    private static XiaomiActivityParser createForActivity(XiaomiActivityFileId fileId) {
        if (fileId.getType() != XiaomiActivityFileId.Type.ACTIVITY) {
            throw new AssertionError();
        }
        switch (fileId.getSubtype()) {
            case ACTIVITY_DAILY:
                if (fileId.getDetailType() == XiaomiActivityFileId.DetailType.DETAILS) {
                    return new DailyDetailsParser();
                }
                if (fileId.getDetailType() == XiaomiActivityFileId.DetailType.SUMMARY) {
                    return new DailySummaryParser();
                }
                return null;
            case ACTIVITY_SLEEP_STAGES:
                if (fileId.getDetailType() == XiaomiActivityFileId.DetailType.DETAILS) {
                    return new SleepStagesParser();
                }
                return null;
            case ACTIVITY_MANUAL_SAMPLES:
                if (fileId.getDetailType() == XiaomiActivityFileId.DetailType.DETAILS) {
                    return new ManualSamplesParser();
                }
                return null;
            case ACTIVITY_SLEEP:
                return new SleepDetailsParser();
            default:
                return null;
        }
    }

    private static XiaomiActivityParser createForSports(XiaomiActivityFileId fileId) {
        if (fileId.getType() != XiaomiActivityFileId.Type.SPORTS) {
            throw new AssertionError();
        }
        switch (fileId.getDetailType()) {
            case SUMMARY:
                return new WorkoutSummaryParser();
            case GPS_TRACK:
                return new WorkoutGpsParser();
            default:
                return null;
        }
    }
}
