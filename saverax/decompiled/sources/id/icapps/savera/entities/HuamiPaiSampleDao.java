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
public class HuamiPaiSampleDao extends AbstractDao<HuamiPaiSample, Void> {
    public static final String TABLENAME = "HUAMI_PAI_SAMPLE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property Timestamp = new Property(0, Long.TYPE, "timestamp", true, "TIMESTAMP");
        public static final Property DeviceId = new Property(1, Long.TYPE, "deviceId", true, "DEVICE_ID");
        public static final Property UserId = new Property(2, Long.TYPE, "userId", false, "USER_ID");
        public static final Property UtcOffset = new Property(3, Integer.TYPE, "utcOffset", false, "UTC_OFFSET");
        public static final Property PaiLow = new Property(4, Float.TYPE, "paiLow", false, "PAI_LOW");
        public static final Property PaiModerate = new Property(5, Float.TYPE, "paiModerate", false, "PAI_MODERATE");
        public static final Property PaiHigh = new Property(6, Float.TYPE, "paiHigh", false, "PAI_HIGH");
        public static final Property TimeLow = new Property(7, Integer.TYPE, "timeLow", false, "TIME_LOW");
        public static final Property TimeModerate = new Property(8, Integer.TYPE, "timeModerate", false, "TIME_MODERATE");
        public static final Property TimeHigh = new Property(9, Integer.TYPE, "timeHigh", false, "TIME_HIGH");
        public static final Property PaiToday = new Property(10, Float.TYPE, "paiToday", false, "PAI_TODAY");
        public static final Property PaiTotal = new Property(11, Float.TYPE, "paiTotal", false, "PAI_TOTAL");
    }

    public HuamiPaiSampleDao(DaoConfig config) {
        super(config);
    }

    public HuamiPaiSampleDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"HUAMI_PAI_SAMPLE\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"UTC_OFFSET\" INTEGER NOT NULL ,\"PAI_LOW\" REAL NOT NULL ,\"PAI_MODERATE\" REAL NOT NULL ,\"PAI_HIGH\" REAL NOT NULL ,\"TIME_LOW\" INTEGER NOT NULL ,\"TIME_MODERATE\" INTEGER NOT NULL ,\"TIME_HIGH\" INTEGER NOT NULL ,\"PAI_TODAY\" REAL NOT NULL ,\"PAI_TOTAL\" REAL NOT NULL ,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"HUAMI_PAI_SAMPLE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, HuamiPaiSample entity) {
        stmt.clearBindings();
        stmt.bindLong(1, entity.getTimestamp());
        stmt.bindLong(2, entity.getDeviceId());
        stmt.bindLong(3, entity.getUserId());
        stmt.bindLong(4, entity.getUtcOffset());
        stmt.bindDouble(5, entity.getPaiLow());
        stmt.bindDouble(6, entity.getPaiModerate());
        stmt.bindDouble(7, entity.getPaiHigh());
        stmt.bindLong(8, entity.getTimeLow());
        stmt.bindLong(9, entity.getTimeModerate());
        stmt.bindLong(10, entity.getTimeHigh());
        stmt.bindDouble(11, entity.getPaiToday());
        stmt.bindDouble(12, entity.getPaiTotal());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(HuamiPaiSample entity) {
        super.attachEntity((HuamiPaiSampleDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void readKey(Cursor cursor, int offset) {
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public HuamiPaiSample readEntity(Cursor cursor, int offset) {
        HuamiPaiSample entity = new HuamiPaiSample(cursor.getLong(offset + 0), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.getInt(offset + 3), cursor.getFloat(offset + 4), cursor.getFloat(offset + 5), cursor.getFloat(offset + 6), cursor.getInt(offset + 7), cursor.getInt(offset + 8), cursor.getInt(offset + 9), cursor.getFloat(offset + 10), cursor.getFloat(offset + 11));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, HuamiPaiSample entity, int offset) {
        entity.setTimestamp(cursor.getLong(offset + 0));
        entity.setDeviceId(cursor.getLong(offset + 1));
        entity.setUserId(cursor.getLong(offset + 2));
        entity.setUtcOffset(cursor.getInt(offset + 3));
        entity.setPaiLow(cursor.getFloat(offset + 4));
        entity.setPaiModerate(cursor.getFloat(offset + 5));
        entity.setPaiHigh(cursor.getFloat(offset + 6));
        entity.setTimeLow(cursor.getInt(offset + 7));
        entity.setTimeModerate(cursor.getInt(offset + 8));
        entity.setTimeHigh(cursor.getInt(offset + 9));
        entity.setPaiToday(cursor.getFloat(offset + 10));
        entity.setPaiTotal(cursor.getFloat(offset + 11));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Void updateKeyAfterInsert(HuamiPaiSample entity, long rowId) {
        return null;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Void getKey(HuamiPaiSample entity) {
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
            builder.append(" FROM HUAMI_PAI_SAMPLE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected HuamiPaiSample loadCurrentDeep(Cursor cursor, boolean lock) {
        HuamiPaiSample entity = loadCurrent(cursor, 0, lock);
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

    public HuamiPaiSample loadDeep(Long key) {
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

    public List<HuamiPaiSample> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<HuamiPaiSample> list = new ArrayList<>(count);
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

    protected List<HuamiPaiSample> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<HuamiPaiSample> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
