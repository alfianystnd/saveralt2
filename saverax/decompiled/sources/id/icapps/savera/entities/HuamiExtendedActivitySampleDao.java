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
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class HuamiExtendedActivitySampleDao extends AbstractDao<HuamiExtendedActivitySample, Void> {
    public static final String TABLENAME = "HUAMI_EXTENDED_ACTIVITY_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Integer.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property RawIntensity = new Property(3, Integer.TYPE, "rawIntensity", false, "RAW_INTENSITY");
        public static final Property Steps = new Property(4, Integer.TYPE, "steps", false, "STEPS");
        public static final Property RawKind = new Property(5, Integer.TYPE, "rawKind", false, "RAW_KIND");
        public static final Property HeartRate = new Property(6, Integer.TYPE, SonyWena3Constants.DB_FIELD_HEART_RATE, false, "HEART_RATE");
        public static final Property Unknown1 = new Property(7, Integer.class, "unknown1", false, "UNKNOWN1");
        public static final Property Sleep = new Property(8, Integer.class, "sleep", false, "SLEEP");
        public static final Property DeepSleep = new Property(9, Integer.class, "deepSleep", false, "DEEP_SLEEP");
        public static final Property RemSleep = new Property(10, Integer.class, "remSleep", false, "REM_SLEEP");
    }

    public HuamiExtendedActivitySampleDao(DaoConfig config) {
        super(config);
    }

    public HuamiExtendedActivitySampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"HUAMI_EXTENDED_ACTIVITY_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"RAW_INTENSITY\" INTEGER NOT NULL ,\"STEPS\" INTEGER NOT NULL ,\"RAW_KIND\" INTEGER NOT NULL ,\"HEART_RATE\" INTEGER NOT NULL ,\"UNKNOWN1\" INTEGER,\"SLEEP\" INTEGER,\"DEEP_SLEEP\" INTEGER,\"REM_SLEEP\" INTEGER,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"HUAMI_EXTENDED_ACTIVITY_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, HuamiExtendedActivitySample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        stmt.bindLong(4, entity.getRawIntensity());
        stmt.bindLong(5, entity.getSteps());
        stmt.bindLong(6, entity.getRawKind());
        stmt.bindLong(7, entity.getHeartRate());
        Integer unknown1 = entity.getUnknown1();
        if (unknown1 != null) {
            stmt.bindLong(8, unknown1.intValue());
        }
        Integer sleep = entity.getSleep();
        if (sleep != null) {
            stmt.bindLong(9, sleep.intValue());
        }
        Integer deepSleep = entity.getDeepSleep();
        if (deepSleep != null) {
            stmt.bindLong(10, deepSleep.intValue());
        }
        Integer remSleep = entity.getRemSleep();
        if (remSleep != null) {
            stmt.bindLong(11, remSleep.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(HuamiExtendedActivitySample entity) {
        super.attachEntity((HuamiExtendedActivitySampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public HuamiExtendedActivitySample readEntity(Cursor cursor, int offset) {
        HuamiExtendedActivitySample entity = new HuamiExtendedActivitySample(cursor.getInt(offset + 0), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.getInt(offset + 3), cursor.getInt(offset + 4), cursor.getInt(offset + 5), cursor.getInt(offset + 6), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)), cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)), cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, HuamiExtendedActivitySample entity, int offset) {
        entity.setTimestamp(cursor.getInt(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setRawIntensity(cursor.getInt(offset + 3));
        entity.setSteps(cursor.getInt(offset + 4));
        entity.setRawKind(cursor.getInt(offset + 5));
        entity.setHeartRate(cursor.getInt(offset + 6));
        entity.setUnknown1(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setSleep(cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)));
        entity.setDeepSleep(cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
        entity.setRemSleep(cursor.isNull(offset + 10) ? null : Integer.valueOf(cursor.getInt(offset + 10)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(HuamiExtendedActivitySample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(HuamiExtendedActivitySample entity) {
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
            builder.append(" FROM HUAMI_EXTENDED_ACTIVITY_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected HuamiExtendedActivitySample loadCurrentDeep(Cursor cursor, boolean lock) {
        HuamiExtendedActivitySample entity = loadCurrent(cursor, 0, lock);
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

    public HuamiExtendedActivitySample loadDeep(Long key) {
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

    public List<HuamiExtendedActivitySample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<HuamiExtendedActivitySample> list = new ArrayList<>(count);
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

    protected List<HuamiExtendedActivitySample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<HuamiExtendedActivitySample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
