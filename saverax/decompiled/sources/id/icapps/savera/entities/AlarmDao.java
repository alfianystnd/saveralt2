package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import cyanogenmod.alarmclock.ClockContract;
import cyanogenmod.providers.ThemesContract;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.externalevents.opentracks.Track;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class AlarmDao extends AbstractDao<Alarm, Void> {
    public static final String TABLENAME = "ALARM";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property DeviceId = new Property(0, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(1, Long.TYPE, "userId", false, "USER_ID");
        public static final Property Position = new Property(2, Integer.TYPE, "position", false, "POSITION");
        public static final Property Enabled = new Property(3, Boolean.TYPE, ClockContract.AlarmsColumns.ENABLED, false, "ENABLED");
        public static final Property SmartWakeup = new Property(4, Boolean.TYPE, "smartWakeup", false, "SMART_WAKEUP");
        public static final Property SmartWakeupInterval = new Property(5, Integer.class, "smartWakeupInterval", false, "SMART_WAKEUP_INTERVAL");
        public static final Property Snooze = new Property(6, Boolean.TYPE, "snooze", false, "SNOOZE");
        public static final Property Repetition = new Property(7, Integer.TYPE, "repetition", false, "REPETITION");
        public static final Property Hour = new Property(8, Integer.TYPE, "hour", false, "HOUR");
        public static final Property Minute = new Property(9, Integer.TYPE, "minute", false, "MINUTE");
        public static final Property Unused = new Property(10, Boolean.TYPE, "unused", false, "UNUSED");
        public static final Property Title = new Property(11, String.class, ThemesContract.ThemesColumns.TITLE, false, "TITLE");
        public static final Property Description = new Property(12, String.class, Track.DESCRIPTION, false, "DESCRIPTION");
    }

    public AlarmDao(DaoConfig config) {
        super(config);
    }

    public AlarmDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"ALARM\" (\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"POSITION\" INTEGER NOT NULL ,\"ENABLED\" INTEGER NOT NULL ,\"SMART_WAKEUP\" INTEGER NOT NULL ,\"SMART_WAKEUP_INTERVAL\" INTEGER,\"SNOOZE\" INTEGER NOT NULL ,\"REPETITION\" INTEGER NOT NULL ,\"HOUR\" INTEGER NOT NULL ,\"MINUTE\" INTEGER NOT NULL ,\"UNUSED\" INTEGER NOT NULL ,\"TITLE\" TEXT,\"DESCRIPTION\" TEXT);");
        db.execSQL("CREATE UNIQUE INDEX " + constraint + "IDX_ALARM_DEVICE_ID_USER_ID_POSITION ON ALARM (\"DEVICE_ID\",\"USER_ID\",\"POSITION\");");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"ALARM\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, Alarm entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getDeviceId());
        stmt.bindLong(2, entity.getUserId());
        stmt.bindLong(3, entity.getPosition());
        stmt.bindLong(4, entity.getEnabled() ? 1L : 0L);
        stmt.bindLong(5, entity.getSmartWakeup() ? 1L : 0L);
        Integer smartWakeupInterval = entity.getSmartWakeupInterval();
        if (smartWakeupInterval != null) {
            stmt.bindLong(6, smartWakeupInterval.intValue());
        }
        stmt.bindLong(7, entity.getSnooze() ? 1L : 0L);
        stmt.bindLong(8, entity.getRepetition());
        stmt.bindLong(9, entity.getHour());
        stmt.bindLong(10, entity.getMinute());
        stmt.bindLong(11, entity.getUnused() ? 1L : 0L);
        String title = entity.getTitle();
        if (title != null) {
            stmt.bindString(12, title);
        }
        String description = entity.getDescription();
        if (description != null) {
            stmt.bindString(13, description);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(Alarm entity) {
        super.attachEntity((AlarmDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Alarm readEntity(Cursor cursor, int offset) {
        Alarm entity = new Alarm(cursor.getLong(offset + 0), cursor.getLong(offset + 1), cursor.getInt(offset + 2), cursor.getShort(offset + 3) != 0, cursor.getShort(offset + 4) != 0, cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)), cursor.getShort(offset + 6) != 0, cursor.getInt(offset + 7), cursor.getInt(offset + 8), cursor.getInt(offset + 9), cursor.getShort(offset + 10) != 0, cursor.isNull(offset + 11) ? null : cursor.getString(offset + 11), cursor.isNull(offset + 12) ? null : cursor.getString(offset + 12));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, Alarm entity, int offset) {
        entity.setDeviceId(cursor.getLong(offset + 0));
        entity.setUserId(cursor.getLong(offset + 1));
        entity.setPosition(cursor.getInt(offset + 2));
        entity.setEnabled(cursor.getShort(offset + 3) != 0);
        entity.setSmartWakeup(cursor.getShort(offset + 4) != 0);
        entity.setSmartWakeupInterval(cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)));
        entity.setSnooze(cursor.getShort(offset + 6) != 0);
        entity.setRepetition(cursor.getInt(offset + 7));
        entity.setHour(cursor.getInt(offset + 8));
        entity.setMinute(cursor.getInt(offset + 9));
        entity.setUnused(cursor.getShort(offset + 10) != 0);
        entity.setTitle(cursor.isNull(offset + 11) ? null : cursor.getString(offset + 11));
        entity.setDescription(cursor.isNull(offset + 12) ? null : cursor.getString(offset + 12));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(Alarm entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(Alarm entity) {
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
            builder.append(" FROM ALARM T");
            builder.append(" LEFT JOIN USER T0 ON T.\"USER_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN DEVICE T1 ON T.\"DEVICE_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected Alarm loadCurrentDeep(Cursor cursor, boolean lock) {
        Alarm entity = loadCurrent(cursor, 0, lock);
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

    public Alarm loadDeep(Long key) {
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

    public List<Alarm> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<Alarm> list = new ArrayList<>(count);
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

    protected List<Alarm> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<Alarm> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
