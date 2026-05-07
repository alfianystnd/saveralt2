package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.model.ActivitySummaryEntries;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class FitProActivitySampleDao extends AbstractDao<FitProActivitySample, Void> {
    public static final String TABLENAME = "FIT_PRO_ACTIVITY_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Integer.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property Steps = new Property(3, Integer.TYPE, "steps", false, "STEPS");
        public static final Property RawKind = new Property(4, Integer.TYPE, "rawKind", false, "RAW_KIND");
        public static final Property HeartRate = new Property(5, Integer.TYPE, SonyWena3Constants.DB_FIELD_HEART_RATE, false, "HEART_RATE");
        public static final Property CaloriesBurnt = new Property(6, Integer.class, ActivitySummaryEntries.CALORIES_BURNT, false, "CALORIES_BURNT");
        public static final Property DistanceMeters = new Property(7, Integer.class, ActivitySummaryEntries.DISTANCE_METERS, false, "DISTANCE_METERS");
        public static final Property Spo2Percent = new Property(8, Integer.class, "spo2Percent", false, "SPO2_PERCENT");
        public static final Property PressureLowMmHg = new Property(9, Integer.class, "pressureLowMmHg", false, "PRESSURE_LOW_MM_HG");
        public static final Property PressureHighMmHg = new Property(10, Integer.class, "pressureHighMmHg", false, "PRESSURE_HIGH_MM_HG");
        public static final Property ActiveTimeMinutes = new Property(11, Integer.class, "activeTimeMinutes", false, "ACTIVE_TIME_MINUTES");
    }

    public FitProActivitySampleDao(DaoConfig config) {
        super(config);
    }

    public FitProActivitySampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"FIT_PRO_ACTIVITY_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"STEPS\" INTEGER NOT NULL ,\"RAW_KIND\" INTEGER NOT NULL ,\"HEART_RATE\" INTEGER NOT NULL ,\"CALORIES_BURNT\" INTEGER,\"DISTANCE_METERS\" INTEGER,\"SPO2_PERCENT\" INTEGER,\"PRESSURE_LOW_MM_HG\" INTEGER,\"PRESSURE_HIGH_MM_HG\" INTEGER,\"ACTIVE_TIME_MINUTES\" INTEGER,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"FIT_PRO_ACTIVITY_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, FitProActivitySample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        stmt.bindLong(4, entity.getSteps());
        stmt.bindLong(5, entity.getRawKind());
        stmt.bindLong(6, entity.getHeartRate());
        Integer caloriesBurnt = entity.getCaloriesBurnt();
        if (caloriesBurnt != null) {
            stmt.bindLong(7, caloriesBurnt.intValue());
        }
        Integer distanceMeters = entity.getDistanceMeters();
        if (distanceMeters != null) {
            stmt.bindLong(8, distanceMeters.intValue());
        }
        Integer spo2Percent = entity.getSpo2Percent();
        if (spo2Percent != null) {
            stmt.bindLong(9, spo2Percent.intValue());
        }
        Integer pressureLowMmHg = entity.getPressureLowMmHg();
        if (pressureLowMmHg != null) {
            stmt.bindLong(10, pressureLowMmHg.intValue());
        }
        Integer pressureHighMmHg = entity.getPressureHighMmHg();
        if (pressureHighMmHg != null) {
            stmt.bindLong(11, pressureHighMmHg.intValue());
        }
        Integer activeTimeMinutes = entity.getActiveTimeMinutes();
        if (activeTimeMinutes != null) {
            stmt.bindLong(12, activeTimeMinutes.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(FitProActivitySample entity) {
        super.attachEntity((FitProActivitySampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public FitProActivitySample readEntity(Cursor cursor, int offset) {
        FitProActivitySample entity = new FitProActivitySample(cursor.getInt(offset + 0), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.getInt(offset + 3), cursor.getInt(offset + 4), cursor.getInt(offset + 5), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)), cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)), cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)), cursor.isNull(offset + 11) ? null : Integer.valueOf(cursor.getInt(offset + 11)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, FitProActivitySample entity, int offset) {
        entity.setTimestamp(cursor.getInt(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setSteps(cursor.getInt(offset + 3));
        entity.setRawKind(cursor.getInt(offset + 4));
        entity.setHeartRate(cursor.getInt(offset + 5));
        entity.setCaloriesBurnt(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        entity.setDistanceMeters(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setSpo2Percent(cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)));
        entity.setPressureLowMmHg(cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
        entity.setPressureHighMmHg(cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)));
        entity.setActiveTimeMinutes(cursor.isNull(offset + 11) ? null : Integer.valueOf(cursor.getInt(offset + 11)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(FitProActivitySample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(FitProActivitySample entity) {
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
            builder.append(" FROM FIT_PRO_ACTIVITY_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected FitProActivitySample loadCurrentDeep(Cursor cursor, boolean lock) {
        FitProActivitySample entity = loadCurrent(cursor, 0, lock);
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

    public FitProActivitySample loadDeep(Long key) {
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

    public List<FitProActivitySample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<FitProActivitySample> list = new ArrayList<>(count);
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

    protected List<FitProActivitySample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<FitProActivitySample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
