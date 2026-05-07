package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes9.dex */
public class ReminderDao extends AbstractDao<Reminder, String> {
    public static final String TABLENAME = "REMINDER";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property DeviceId = new Property(0, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(1, Long.TYPE, "userId", false, "USER_ID");
        public static final Property ReminderId = new Property(2, String.class, "reminderId", true, "REMINDER_ID");
        public static final Property Message = new Property(3, String.class, C2505GB.DISPLAY_MESSAGE_MESSAGE, false, "MESSAGE");
        public static final Property Date = new Property(4, Date.class, "date", false, "DATE");
        public static final Property Repetition = new Property(5, Integer.TYPE, "repetition", false, "REPETITION");
    }

    public ReminderDao(DaoConfig config) {
        super(config);
    }

    public ReminderDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"REMINDER\" (\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"REMINDER_ID\" TEXT PRIMARY KEY NOT NULL ,\"MESSAGE\" TEXT NOT NULL ,\"DATE\" INTEGER NOT NULL ,\"REPETITION\" INTEGER NOT NULL );");
        db.execSQL("CREATE UNIQUE INDEX " + constraint + "IDX_REMINDER_DEVICE_ID_USER_ID_REMINDER_ID ON REMINDER (\"DEVICE_ID\",\"USER_ID\",\"REMINDER_ID\");");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"REMINDER\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, Reminder entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getDeviceId());
        stmt.bindLong(2, entity.getUserId());
        stmt.bindString(3, entity.getReminderId());
        stmt.bindString(4, entity.getMessage());
        stmt.bindLong(5, entity.getDate().getTime());
        stmt.bindLong(6, entity.getRepetition());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(Reminder entity) {
        super.attachEntity((ReminderDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public String readKey(Cursor cursor, int offset) {
        return cursor.getString(offset + 2);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Reminder readEntity(Cursor cursor, int offset) {
        Reminder entity = new Reminder(cursor.getLong(offset + 0), cursor.getLong(offset + 1), cursor.getString(offset + 2), cursor.getString(offset + 3), new Date(cursor.getLong(offset + 4)), cursor.getInt(offset + 5));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, Reminder entity, int offset) {
        entity.setDeviceId(cursor.getLong(offset + 0));
        entity.setUserId(cursor.getLong(offset + 1));
        entity.setReminderId(cursor.getString(offset + 2));
        entity.setMessage(cursor.getString(offset + 3));
        entity.setDate(new Date(cursor.getLong(offset + 4)));
        entity.setRepetition(cursor.getInt(offset + 5));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public String updateKeyAfterInsert(Reminder entity, long rowId) {
        return entity.getReminderId();
    }

    @Override // de.greenrobot.dao.AbstractDao
    public String getKey(Reminder entity) {
        if (entity != null) {
            return entity.getReminderId();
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
            builder.append(" FROM REMINDER T");
            builder.append(" LEFT JOIN USER T0 ON T.\"USER_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN DEVICE T1 ON T.\"DEVICE_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected Reminder loadCurrentDeep(Cursor cursor, boolean lock) {
        Reminder entity = loadCurrent(cursor, 0, lock);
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

    public Reminder loadDeep(Long key) {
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

    public List<Reminder> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<Reminder> list = new ArrayList<>(count);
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

    protected List<Reminder> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<Reminder> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
