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
public class GarminHrvSummarySampleDao extends AbstractDao<GarminHrvSummarySample, Void> {
    public static final String TABLENAME = "GARMIN_HRV_SUMMARY_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Long.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property WeeklyAverage = new Property(3, Integer.class, "weeklyAverage", false, "WEEKLY_AVERAGE");
        public static final Property LastNightAverage = new Property(4, Integer.class, "lastNightAverage", false, "LAST_NIGHT_AVERAGE");
        public static final Property LastNight5MinHigh = new Property(5, Integer.class, "lastNight5MinHigh", false, "LAST_NIGHT5_MIN_HIGH");
        public static final Property BaselineLowUpper = new Property(6, Integer.class, "baselineLowUpper", false, "BASELINE_LOW_UPPER");
        public static final Property BaselineBalancedLower = new Property(7, Integer.class, "baselineBalancedLower", false, "BASELINE_BALANCED_LOWER");
        public static final Property BaselineBalancedUpper = new Property(8, Integer.class, "baselineBalancedUpper", false, "BASELINE_BALANCED_UPPER");
        public static final Property StatusNum = new Property(9, Integer.class, "statusNum", false, "STATUS_NUM");
    }

    public GarminHrvSummarySampleDao(DaoConfig config) {
        super(config);
    }

    public GarminHrvSummarySampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"GARMIN_HRV_SUMMARY_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"WEEKLY_AVERAGE\" INTEGER,\"LAST_NIGHT_AVERAGE\" INTEGER,\"LAST_NIGHT5_MIN_HIGH\" INTEGER,\"BASELINE_LOW_UPPER\" INTEGER,\"BASELINE_BALANCED_LOWER\" INTEGER,\"BASELINE_BALANCED_UPPER\" INTEGER,\"STATUS_NUM\" INTEGER,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"GARMIN_HRV_SUMMARY_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, GarminHrvSummarySample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        Integer weeklyAverage = entity.getWeeklyAverage();
        if (weeklyAverage != null) {
            stmt.bindLong(4, weeklyAverage.intValue());
        }
        Integer lastNightAverage = entity.getLastNightAverage();
        if (lastNightAverage != null) {
            stmt.bindLong(5, lastNightAverage.intValue());
        }
        Integer lastNight5MinHigh = entity.getLastNight5MinHigh();
        if (lastNight5MinHigh != null) {
            stmt.bindLong(6, lastNight5MinHigh.intValue());
        }
        Integer baselineLowUpper = entity.getBaselineLowUpper();
        if (baselineLowUpper != null) {
            stmt.bindLong(7, baselineLowUpper.intValue());
        }
        Integer baselineBalancedLower = entity.getBaselineBalancedLower();
        if (baselineBalancedLower != null) {
            stmt.bindLong(8, baselineBalancedLower.intValue());
        }
        Integer baselineBalancedUpper = entity.getBaselineBalancedUpper();
        if (baselineBalancedUpper != null) {
            stmt.bindLong(9, baselineBalancedUpper.intValue());
        }
        Integer statusNum = entity.getStatusNum();
        if (statusNum != null) {
            stmt.bindLong(10, statusNum.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(GarminHrvSummarySample entity) {
        super.attachEntity((GarminHrvSummarySampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public GarminHrvSummarySample readEntity(Cursor cursor, int offset) {
        GarminHrvSummarySample entity = new GarminHrvSummarySample(cursor.getLong(offset + 0), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.isNull(offset + 3) ? null : Integer.valueOf(cursor.getInt(offset + 3)), cursor.isNull(offset + 4) ? null : Integer.valueOf(cursor.getInt(offset + 4)), cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)), cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, GarminHrvSummarySample entity, int offset) {
        entity.setTimestamp(cursor.getLong(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setWeeklyAverage(cursor.isNull(offset + 3) ? null : Integer.valueOf(cursor.getInt(offset + 3)));
        entity.setLastNightAverage(cursor.isNull(offset + 4) ? null : Integer.valueOf(cursor.getInt(offset + 4)));
        entity.setLastNight5MinHigh(cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)));
        entity.setBaselineLowUpper(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        entity.setBaselineBalancedLower(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setBaselineBalancedUpper(cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)));
        entity.setStatusNum(cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(GarminHrvSummarySample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(GarminHrvSummarySample entity) {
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
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T1", this.daoSession.getUserDao().getAllColumns());
            builder.append(" FROM GARMIN_HRV_SUMMARY_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected GarminHrvSummarySample loadCurrentDeep(Cursor cursor, boolean lock) {
        GarminHrvSummarySample entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        Device device = (Device) loadCurrentOther(this.daoSession.getDeviceDao(), cursor, offset);
        if (device != null) {
            entity.setDevice(device);
        }
        User user = (User) loadCurrentOther(this.daoSession.getUserDao(), cursor, offset + this.daoSession.getDeviceDao().getAllColumns().length);
        if (user != null) {
            entity.setUser(user);
        }
        return entity;
    }

    public GarminHrvSummarySample loadDeep(Long key) {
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

    public List<GarminHrvSummarySample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<GarminHrvSummarySample> list = new ArrayList<>(count);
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

    protected List<GarminHrvSummarySample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<GarminHrvSummarySample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
