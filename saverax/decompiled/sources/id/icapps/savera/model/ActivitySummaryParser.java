package id.icapps.savera.model;

import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import java.util.Date;
import java.util.List;

/* loaded from: classes15.dex */
public interface ActivitySummaryParser {
    BaseActivitySummary parseBinaryData(BaseActivitySummary baseActivitySummary, boolean z);

    /* renamed from: id.icapps.savera.model.ActivitySummaryParser$-CC, reason: invalid class name */
    /* loaded from: classes15.dex */
    public final /* synthetic */ class CC {
        public static BaseActivitySummary findOrCreateBaseActivitySummary(DaoSession session, GBDevice gbDevice, int timestampSeconds) {
            Device device = DBHelper.getDevice(gbDevice, session);
            return findOrCreateBaseActivitySummary(session, device.getId().longValue(), timestampSeconds);
        }

        public static BaseActivitySummary findOrCreateBaseActivitySummary(DaoSession session, long deviceId, int timestampSeconds) {
            User user = DBHelper.getUser(session);
            BaseActivitySummaryDao summaryDao = session.getBaseActivitySummaryDao();
            QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
            qb.where(BaseActivitySummaryDao.Properties.StartTime.m411eq(new Date(timestampSeconds * 1000)), new WhereCondition[0]);
            qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(Long.valueOf(deviceId)), new WhereCondition[0]);
            qb.where(BaseActivitySummaryDao.Properties.UserId.m411eq(user.getId()), new WhereCondition[0]);
            List<BaseActivitySummary> summaries = qb.build().list();
            if (summaries.isEmpty()) {
                BaseActivitySummary summary = new BaseActivitySummary();
                summary.setStartTime(new Date(timestampSeconds * 1000));
                summary.setDeviceId(deviceId);
                summary.setUser(user);
                summary.setEndTime(new Date(timestampSeconds * 1000));
                summary.setActivityKind(ActivityKind.UNKNOWN.getCode());
                return summary;
            }
            return summaries.get(0);
        }
    }
}
