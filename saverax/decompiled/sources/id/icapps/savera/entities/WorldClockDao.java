package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import cyanogenmod.alarmclock.ClockContract;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class WorldClockDao extends AbstractDao<WorldClock, String> {
    public static final String TABLENAME = "WORLD_CLOCK";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property DeviceId = new Property(0, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(1, Long.TYPE, "userId", false, "USER_ID");
        public static final Property WorldClockId = new Property(2, String.class, "worldClockId", true, "WORLD_CLOCK_ID");
        public static final Property Label = new Property(3, String.class, "label", false, "LABEL");
        public static final Property Enabled = new Property(4, Boolean.class, ClockContract.AlarmsColumns.ENABLED, false, "ENABLED");
        public static final Property Code = new Property(5, String.class, "code", false, "CODE");
        public static final Property TimeZoneId = new Property(6, String.class, "timeZoneId", false, "TIME_ZONE_ID");
    }

    public WorldClockDao(DaoConfig config) {
        super(config);
    }

    public WorldClockDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"WORLD_CLOCK\" (\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"WORLD_CLOCK_ID\" TEXT PRIMARY KEY NOT NULL ,\"LABEL\" TEXT NOT NULL ,\"ENABLED\" INTEGER,\"CODE\" TEXT,\"TIME_ZONE_ID\" TEXT NOT NULL );");
        db.execSQL("CREATE UNIQUE INDEX " + constraint + "IDX_WORLD_CLOCK_DEVICE_ID_USER_ID_WORLD_CLOCK_ID ON WORLD_CLOCK (\"DEVICE_ID\",\"USER_ID\",\"WORLD_CLOCK_ID\");");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"WORLD_CLOCK\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, WorldClock entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getDeviceId());
        stmt.bindLong(2, entity.getUserId());
        stmt.bindString(3, entity.getWorldClockId());
        stmt.bindString(4, entity.getLabel());
        Boolean enabled = entity.getEnabled();
        if (enabled != null) {
            stmt.bindLong(5, enabled.booleanValue() ? 1L : 0L);
        }
        String code = entity.getCode();
        if (code != null) {
            stmt.bindString(6, code);
        }
        stmt.bindString(7, entity.getTimeZoneId());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(WorldClock entity) {
        super.attachEntity((WorldClockDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public String readKey(Cursor cursor, int offset) {
        return cursor.getString(offset + 2);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public WorldClock readEntity(Cursor cursor, int offset) {
        Boolean valueOf;
        long j = cursor.getLong(offset + 0);
        long j2 = cursor.getLong(offset + 1);
        String string = cursor.getString(offset + 2);
        String string2 = cursor.getString(offset + 3);
        if (cursor.isNull(offset + 4)) {
            valueOf = null;
        } else {
            valueOf = Boolean.valueOf(cursor.getShort(offset + 4) != 0);
        }
        WorldClock entity = new WorldClock(j, j2, string, string2, valueOf, cursor.isNull(offset + 5) ? null : cursor.getString(offset + 5), cursor.getString(offset + 6));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, WorldClock entity, int offset) {
        Boolean valueOf;
        entity.setDeviceId(cursor.getLong(offset + 0));
        entity.setUserId(cursor.getLong(offset + 1));
        entity.setWorldClockId(cursor.getString(offset + 2));
        entity.setLabel(cursor.getString(offset + 3));
        if (cursor.isNull(offset + 4)) {
            valueOf = null;
        } else {
            valueOf = Boolean.valueOf(cursor.getShort(offset + 4) != 0);
        }
        entity.setEnabled(valueOf);
        entity.setCode(cursor.isNull(offset + 5) ? null : cursor.getString(offset + 5));
        entity.setTimeZoneId(cursor.getString(offset + 6));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public String updateKeyAfterInsert(WorldClock entity, long rowId) {
        return entity.getWorldClockId();
    }

    @Override // de.greenrobot.dao.AbstractDao
    public String getKey(WorldClock entity) {
        if (entity != null) {
            return entity.getWorldClockId();
        }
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
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getUserDao().getAllColumns());
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T1", this.daoSession.getDeviceDao().getAllColumns());
            builder.append(" FROM WORLD_CLOCK T");
            builder.append(" LEFT JOIN USER T0 ON T.\"USER_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN DEVICE T1 ON T.\"DEVICE_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected WorldClock loadCurrentDeep(Cursor cursor, boolean lock) {
        WorldClock entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        User user = (User) loadCurrentOther(this.daoSession.getUserDao(), cursor, offset);
        if (user != null) {
            entity.setUser(user);
        }
        Device device = (Device) loadCurrentOther(this.daoSession.getDeviceDao(), cursor, offset + this.daoSession.getUserDao().getAllColumns().length);
        if (device != null) {
            entity.setDevice(device);
        }
        return entity;
    }

    public WorldClock loadDeep(Long key) {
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

    public List<WorldClock> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<WorldClock> list = new ArrayList<>(count);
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

    protected List<WorldClock> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<WorldClock> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
