package id.icapps.savera.database;

import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.GBApplication;
import id.icapps.savera.entities.AppSpecificNotificationSetting;
import id.icapps.savera.entities.AppSpecificNotificationSettingDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class AppSpecificNotificationSettingsRepository {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppSpecificNotificationSettingsRepository.class);
    private GBDevice mGbDevice;

    public AppSpecificNotificationSettingsRepository(GBDevice gbDevice) {
        this.mGbDevice = gbDevice;
    }

    public AppSpecificNotificationSetting getSettingsForAppId(String appId) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession session = db.getDaoSession();
                QueryBuilder<AppSpecificNotificationSetting> qb = session.getAppSpecificNotificationSettingDao().queryBuilder();
                AppSpecificNotificationSetting unique = qb.where(qb.and(AppSpecificNotificationSettingDao.Properties.PackageId.m411eq(appId), AppSpecificNotificationSettingDao.Properties.DeviceId.m411eq(DBHelper.findDevice(this.mGbDevice, session).getId()), new WhereCondition[0]), new WhereCondition[0]).build().unique();
                if (db != null) {
                    db.close();
                }
                return unique;
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to get DB handle", (Throwable) e);
            return null;
        }
    }

    private void deleteForAppId(String appId) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession session = db.getDaoSession();
                QueryBuilder<AppSpecificNotificationSetting> qb = session.getAppSpecificNotificationSettingDao().queryBuilder();
                qb.where(qb.and(AppSpecificNotificationSettingDao.Properties.PackageId.m411eq(appId), AppSpecificNotificationSettingDao.Properties.DeviceId.m411eq(DBHelper.findDevice(this.mGbDevice, session).getId()), new WhereCondition[0]), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to get DB handle", (Throwable) e);
        }
    }

    public void setSettingsForAppId(String appId, AppSpecificNotificationSetting settings) {
        if (settings == null) {
            deleteForAppId(appId);
            return;
        }
        settings.setPackageId(appId);
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession session = db.getDaoSession();
                Device dbDevice = DBHelper.findDevice(this.mGbDevice, session);
                settings.setDeviceId(dbDevice.getId().longValue());
                session.getAppSpecificNotificationSettingDao().insertOrReplace(settings);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Failed to get DB handle", (Throwable) e);
        }
    }
}
