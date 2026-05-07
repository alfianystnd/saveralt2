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
public class WatchXPlusHealthActivityOverlayDao extends AbstractDao<WatchXPlusHealthActivityOverlay, Void> {
    public static final String TABLENAME = "WATCH_XPLUS_HEALTH_ACTIVITY_OVERLAY";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property TimestampFrom = new Property(0, Integer.TYPE, "timestampFrom", true, "TIMESTAMP_FROM");
        public static final Property TimestampTo = new Property(1, Integer.TYPE, "timestampTo", true, "TIMESTAMP_TO");
        public static final Property RawKind = new Property(2, Integer.TYPE, "rawKind", true, "RAW_KIND");
        public static final Property DeviceId = new Property(3, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(4, Long.TYPE, "userId", false, "USER_ID");
        public static final Property RawWatchXPlusHealthData = new Property(5, byte[].class, "rawWatchXPlusHealthData", false, "RAW_WATCH_XPLUS_HEALTH_DATA");
    }

    public WatchXPlusHealthActivityOverlayDao(DaoConfig config) {
        super(config);
    }

    public WatchXPlusHealthActivityOverlayDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"WATCH_XPLUS_HEALTH_ACTIVITY_OVERLAY\" (\"TIMESTAMP_FROM\" INTEGER  NOT NULL ,\"TIMESTAMP_TO\" INTEGER  NOT NULL ,\"RAW_KIND\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"RAW_WATCH_XPLUS_HEALTH_DATA\" BLOB,PRIMARY KEY (\"TIMESTAMP_FROM\" ,\"TIMESTAMP_TO\" ,\"RAW_KIND\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"WATCH_XPLUS_HEALTH_ACTIVITY_OVERLAY\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, WatchXPlusHealthActivityOverlay entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestampFrom());
        stmt.bindLong(2, entity.getTimestampTo());
        stmt.bindLong(3, entity.getRawKind());
        stmt.bindLong(4, entity.getDeviceId());
        stmt.bindLong(5, entity.getUserId());
        byte[] rawWatchXPlusHealthData = entity.getRawWatchXPlusHealthData();
        if (rawWatchXPlusHealthData != null) {
            stmt.bindBlob(6, rawWatchXPlusHealthData);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(WatchXPlusHealthActivityOverlay entity) {
        super.attachEntity((WatchXPlusHealthActivityOverlayDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public WatchXPlusHealthActivityOverlay readEntity(Cursor cursor, int offset) {
        WatchXPlusHealthActivityOverlay entity = new WatchXPlusHealthActivityOverlay(cursor.getInt(offset + 0), cursor.getInt(offset + 1), cursor.getInt(offset + 2), cursor.getLong(offset + 3), cursor.getLong(offset + 4), cursor.isNull(offset + 5) ? null : cursor.getBlob(offset + 5));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, WatchXPlusHealthActivityOverlay entity, int offset) {
        entity.setTimestampFrom(cursor.getInt(offset + 0));
        entity.setTimestampTo(cursor.getInt(offset + 1));
        entity.setRawKind(cursor.getInt(offset + 2));
        entity.setDeviceId(cursor.getLong(offset + 3));
        entity.setUserId(cursor.getLong(offset + 4));
        entity.setRawWatchXPlusHealthData(cursor.isNull(offset + 5) ? null : cursor.getBlob(offset + 5));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(WatchXPlusHealthActivityOverlay entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(WatchXPlusHealthActivityOverlay entity) {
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
            builder.append(" FROM WATCH_XPLUS_HEALTH_ACTIVITY_OVERLAY T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected WatchXPlusHealthActivityOverlay loadCurrentDeep(Cursor cursor, boolean lock) {
        WatchXPlusHealthActivityOverlay entity = loadCurrent(cursor, 0, lock);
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

    public WatchXPlusHealthActivityOverlay loadDeep(Long key) {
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

    public List<WatchXPlusHealthActivityOverlay> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<WatchXPlusHealthActivityOverlay> list = new ArrayList<>(count);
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

    protected List<WatchXPlusHealthActivityOverlay> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<WatchXPlusHealthActivityOverlay> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
