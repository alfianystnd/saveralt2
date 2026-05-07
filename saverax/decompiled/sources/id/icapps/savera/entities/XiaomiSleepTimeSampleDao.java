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
public class XiaomiSleepTimeSampleDao extends AbstractDao<XiaomiSleepTimeSample, Void> {
    public static final String TABLENAME = "XIAOMI_SLEEP_TIME_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Long.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property WakeupTime = new Property(3, Long.class, "wakeupTime", false, "WAKEUP_TIME");
        public static final Property IsAwake = new Property(4, Boolean.class, "isAwake", false, "IS_AWAKE");
        public static final Property TotalDuration = new Property(5, Integer.class, "totalDuration", false, "TOTAL_DURATION");
        public static final Property DeepSleepDuration = new Property(6, Integer.class, "deepSleepDuration", false, "DEEP_SLEEP_DURATION");
        public static final Property LightSleepDuration = new Property(7, Integer.class, "lightSleepDuration", false, "LIGHT_SLEEP_DURATION");
        public static final Property RemSleepDuration = new Property(8, Integer.class, "remSleepDuration", false, "REM_SLEEP_DURATION");
        public static final Property AwakeDuration = new Property(9, Integer.class, "awakeDuration", false, "AWAKE_DURATION");
    }

    public XiaomiSleepTimeSampleDao(DaoConfig config) {
        super(config);
    }

    public XiaomiSleepTimeSampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"XIAOMI_SLEEP_TIME_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"WAKEUP_TIME\" INTEGER,\"IS_AWAKE\" INTEGER,\"TOTAL_DURATION\" INTEGER,\"DEEP_SLEEP_DURATION\" INTEGER,\"LIGHT_SLEEP_DURATION\" INTEGER,\"REM_SLEEP_DURATION\" INTEGER,\"AWAKE_DURATION\" INTEGER,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"XIAOMI_SLEEP_TIME_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, XiaomiSleepTimeSample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        Long wakeupTime = entity.getWakeupTime();
        if (wakeupTime != null) {
            stmt.bindLong(4, wakeupTime.longValue());
        }
        Boolean isAwake = entity.getIsAwake();
        if (isAwake != null) {
            stmt.bindLong(5, isAwake.booleanValue() ? 1L : 0L);
        }
        Integer totalDuration = entity.getTotalDuration();
        if (totalDuration != null) {
            stmt.bindLong(6, totalDuration.intValue());
        }
        Integer deepSleepDuration = entity.getDeepSleepDuration();
        if (deepSleepDuration != null) {
            stmt.bindLong(7, deepSleepDuration.intValue());
        }
        Integer lightSleepDuration = entity.getLightSleepDuration();
        if (lightSleepDuration != null) {
            stmt.bindLong(8, lightSleepDuration.intValue());
        }
        Integer remSleepDuration = entity.getRemSleepDuration();
        if (remSleepDuration != null) {
            stmt.bindLong(9, remSleepDuration.intValue());
        }
        Integer awakeDuration = entity.getAwakeDuration();
        if (awakeDuration != null) {
            stmt.bindLong(10, awakeDuration.intValue());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(XiaomiSleepTimeSample entity) {
        super.attachEntity((XiaomiSleepTimeSampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public XiaomiSleepTimeSample readEntity(Cursor cursor, int offset) {
        Boolean valueOf;
        long j = cursor.getLong(offset + 0);
        long j2 = cursor.getLong(offset + 1);
        long j3 = cursor.getLong(offset + 2);
        Long valueOf2 = cursor.isNull(offset + 3) ? null : Long.valueOf(cursor.getLong(offset + 3));
        if (cursor.isNull(offset + 4)) {
            valueOf = null;
        } else {
            valueOf = Boolean.valueOf(cursor.getShort(offset + 4) != 0);
        }
        XiaomiSleepTimeSample entity = new XiaomiSleepTimeSample(j, j2, j3, valueOf2, valueOf, cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)), cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, XiaomiSleepTimeSample entity, int offset) {
        Boolean valueOf;
        entity.setTimestamp(cursor.getLong(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setWakeupTime(cursor.isNull(offset + 3) ? null : Long.valueOf(cursor.getLong(offset + 3)));
        if (cursor.isNull(offset + 4)) {
            valueOf = null;
        } else {
            valueOf = Boolean.valueOf(cursor.getShort(offset + 4) != 0);
        }
        entity.setIsAwake(valueOf);
        entity.setTotalDuration(cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)));
        entity.setDeepSleepDuration(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        entity.setLightSleepDuration(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setRemSleepDuration(cursor.isNull(offset + 8) ? null : Integer.valueOf(cursor.getInt(offset + 8)));
        entity.setAwakeDuration(cursor.isNull(offset + 9) ? null : Integer.valueOf(cursor.getInt(offset + 9)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(XiaomiSleepTimeSample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(XiaomiSleepTimeSample entity) {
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
            builder.append(" FROM XIAOMI_SLEEP_TIME_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected XiaomiSleepTimeSample loadCurrentDeep(Cursor cursor, boolean lock) {
        XiaomiSleepTimeSample entity = loadCurrent(cursor, 0, lock);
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

    public XiaomiSleepTimeSample loadDeep(Long key) {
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

    public List<XiaomiSleepTimeSample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<XiaomiSleepTimeSample> list = new ArrayList<>(count);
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

    protected List<XiaomiSleepTimeSample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<XiaomiSleepTimeSample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
