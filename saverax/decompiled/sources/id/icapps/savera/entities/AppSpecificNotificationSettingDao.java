package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class AppSpecificNotificationSettingDao extends AbstractDao<AppSpecificNotificationSetting, Void> {
    public static final String TABLENAME = "APP_SPECIFIC_NOTIFICATION_SETTING";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property PackageId = new Property(0, String.class, "packageId", true, "PACKAGE_ID");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property LedPattern = new Property(2, String.class, "ledPattern", false, "LED_PATTERN");
        public static final Property VibrationPattern = new Property(3, String.class, "vibrationPattern", false, "VIBRATION_PATTERN");
        public static final Property VibrationRepetition = new Property(4, String.class, "vibrationRepetition", false, "VIBRATION_REPETITION");
    }

    public AppSpecificNotificationSettingDao(DaoConfig config) {
        super(config);
    }

    public AppSpecificNotificationSettingDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"APP_SPECIFIC_NOTIFICATION_SETTING\" (\"PACKAGE_ID\" TEXT  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"LED_PATTERN\" TEXT,\"VIBRATION_PATTERN\" TEXT,\"VIBRATION_REPETITION\" TEXT,PRIMARY KEY (\"PACKAGE_ID\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"APP_SPECIFIC_NOTIFICATION_SETTING\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, AppSpecificNotificationSetting entity) {
        stmt.clearBindings();
        stmt.bindString(1, entity.getPackageId());
        stmt.bindLong(2, entity.getDeviceId());
        String ledPattern = entity.getLedPattern();
        if (ledPattern != null) {
            stmt.bindString(3, ledPattern);
        }
        String vibrationPattern = entity.getVibrationPattern();
        if (vibrationPattern != null) {
            stmt.bindString(4, vibrationPattern);
        }
        String vibrationRepetition = entity.getVibrationRepetition();
        if (vibrationRepetition != null) {
            stmt.bindString(5, vibrationRepetition);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(AppSpecificNotificationSetting entity) {
        super.attachEntity((AppSpecificNotificationSettingDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public AppSpecificNotificationSetting readEntity(Cursor cursor, int offset) {
        AppSpecificNotificationSetting entity = new AppSpecificNotificationSetting(cursor.getString(offset + 0), cursor.getLong(offset + 1), cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2), cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3), cursor.isNull(offset + 4) ? null : cursor.getString(offset + 4));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, AppSpecificNotificationSetting entity, int offset) {
        entity.setPackageId(cursor.getString(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setLedPattern(cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2));
        entity.setVibrationPattern(cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3));
        entity.setVibrationRepetition(cursor.isNull(offset + 4) ? null : cursor.getString(offset + 4));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(AppSpecificNotificationSetting entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(AppSpecificNotificationSetting entity) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public boolean isEntityUpdateable() {
        return true;
    }

    protected String getSelectDeep() {
        if (this.selectDeep == null) {
            StringBuilder builder = new StringBuilder("SELECT ");
            SqlUtils.appendColumns(builder, "T", getAllColumns());
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getDeviceDao().getAllColumns());
            builder.append(" FROM APP_SPECIFIC_NOTIFICATION_SETTING T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected AppSpecificNotificationSetting loadCurrentDeep(Cursor cursor, boolean lock) {
        AppSpecificNotificationSetting entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        Device device = (Device) loadCurrentOther(this.daoSession.getDeviceDao(), cursor, offset);
        if (device != null) {
            entity.setDevice(device);
        }
        return entity;
    }

    public AppSpecificNotificationSetting loadDeep(Long key) {
        assertSinglePk();
        if (key == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder(getSelectDeep());
        builder.append("WHERE ");
        SqlUtils.appendColumnsEqValue(builder, "T", getPkColumns());
        String sql = builder.toString();
        String[] keyArray = {key.toString()};
        Cursor cursor = this.f333db.rawQuery(sql, keyArray);
        try {
            boolean available = cursor.moveToFirst();
            if (!available) {
                return null;
            }
            if (!cursor.isLast()) {
                throw new IllegalStateException("Expected unique result, but count was " + cursor.getCount());
            }
            return loadCurrentDeep(cursor, true);
        } finally {
            cursor.close();
        }
    }

    public List<AppSpecificNotificationSetting> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<AppSpecificNotificationSetting> list = new ArrayList<>(count);
        if (cursor.moveToFirst()) {
            if (this.identityScope != null) {
                this.identityScope.lock();
                this.identityScope.reserveRoom(count);
            }
            do {
                try {
                    list.add(loadCurrentDeep(cursor, false));
                } finally {
                    if (this.identityScope != null) {
                        this.identityScope.unlock();
                    }
                }
            } while (cursor.moveToNext());
        }
        return list;
    }

    protected List<AppSpecificNotificationSetting> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<AppSpecificNotificationSetting> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
