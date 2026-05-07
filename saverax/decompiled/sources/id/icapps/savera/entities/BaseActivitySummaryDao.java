package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.internal.SqlUtils;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.model.ActivitySummaryEntries;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes9.dex */
public class BaseActivitySummaryDao extends AbstractDao<BaseActivitySummary, Long> {
    public static final String TABLENAME = "BASE_ACTIVITY_SUMMARY";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f586Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property Name = new Property(1, String.class, "name", false, "NAME");
        public static final Property StartTime = new Property(2, Date.class, ActivitySummaryEntries.TIME_START, false, "START_TIME");
        public static final Property EndTime = new Property(3, Date.class, ActivitySummaryEntries.TIME_END, false, "END_TIME");
        public static final Property ActivityKind = new Property(4, Integer.TYPE, "activityKind", false, "ACTIVITY_KIND");
        public static final Property BaseLongitude = new Property(5, Integer.class, "baseLongitude", false, "BASE_LONGITUDE");
        public static final Property BaseLatitude = new Property(6, Integer.class, "baseLatitude", false, "BASE_LATITUDE");
        public static final Property BaseAltitude = new Property(7, Integer.class, ActivitySummaryEntries.ALTITUDE_BASE, false, "BASE_ALTITUDE");
        public static final Property GpxTrack = new Property(8, String.class, "gpxTrack", false, "GPX_TRACK");
        public static final Property RawDetailsPath = new Property(9, String.class, "rawDetailsPath", false, "RAW_DETAILS_PATH");
        public static final Property DeviceId = new Property(10, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(11, Long.TYPE, "userId", false, "USER_ID");
        public static final Property SummaryData = new Property(12, String.class, "summaryData", false, "SUMMARY_DATA");
        public static final Property RawSummaryData = new Property(13, byte[].class, "rawSummaryData", false, "RAW_SUMMARY_DATA");
    }

    public BaseActivitySummaryDao(DaoConfig config) {
        super(config);
    }

    public BaseActivitySummaryDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"BASE_ACTIVITY_SUMMARY\" (\"_id\" INTEGER PRIMARY KEY ,\"NAME\" TEXT,\"START_TIME\" INTEGER NOT NULL ,\"END_TIME\" INTEGER NOT NULL ,\"ACTIVITY_KIND\" INTEGER NOT NULL ,\"BASE_LONGITUDE\" INTEGER,\"BASE_LATITUDE\" INTEGER,\"BASE_ALTITUDE\" INTEGER,\"GPX_TRACK\" TEXT,\"RAW_DETAILS_PATH\" TEXT,\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"SUMMARY_DATA\" TEXT,\"RAW_SUMMARY_DATA\" BLOB);");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"BASE_ACTIVITY_SUMMARY\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, BaseActivitySummary entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        String name = entity.getName();
        if (name != null) {
            stmt.bindString(2, name);
        }
        stmt.bindLong(3, entity.getStartTime().getTime());
        stmt.bindLong(4, entity.getEndTime().getTime());
        stmt.bindLong(5, entity.getActivityKind());
        Integer baseLongitude = entity.getBaseLongitude();
        if (baseLongitude != null) {
            stmt.bindLong(6, baseLongitude.intValue());
        }
        Integer baseLatitude = entity.getBaseLatitude();
        if (baseLatitude != null) {
            stmt.bindLong(7, baseLatitude.intValue());
        }
        Integer baseAltitude = entity.getBaseAltitude();
        if (baseAltitude != null) {
            stmt.bindLong(8, baseAltitude.intValue());
        }
        String gpxTrack = entity.getGpxTrack();
        if (gpxTrack != null) {
            stmt.bindString(9, gpxTrack);
        }
        String rawDetailsPath = entity.getRawDetailsPath();
        if (rawDetailsPath != null) {
            stmt.bindString(10, rawDetailsPath);
        }
        stmt.bindLong(11, entity.getDeviceId());
        stmt.bindLong(12, entity.getUserId());
        String summaryData = entity.getSummaryData();
        if (summaryData != null) {
            stmt.bindString(13, summaryData);
        }
        byte[] rawSummaryData = entity.getRawSummaryData();
        if (rawSummaryData != null) {
            stmt.bindBlob(14, rawSummaryData);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(BaseActivitySummary entity) {
        super.attachEntity((BaseActivitySummaryDao) entity);
        entity.__setDaoSession(this.daoSession);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Long readKey(Cursor cursor, int offset) {
        if (cursor.isNull(offset + 0)) {
            return null;
        }
        return Long.valueOf(cursor.getLong(offset + 0));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public BaseActivitySummary readEntity(Cursor cursor, int offset) {
        BaseActivitySummary entity = new BaseActivitySummary(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.isNull(offset + 1) ? null : cursor.getString(offset + 1), new Date(cursor.getLong(offset + 2)), new Date(cursor.getLong(offset + 3)), cursor.getInt(offset + 4), cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)), cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)), cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)), cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8), cursor.isNull(offset + 9) ? null : cursor.getString(offset + 9), cursor.getLong(offset + 10), cursor.getLong(offset + 11), cursor.isNull(offset + 12) ? null : cursor.getString(offset + 12), cursor.isNull(offset + 13) ? null : cursor.getBlob(offset + 13));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, BaseActivitySummary entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setName(cursor.isNull(offset + 1) ? null : cursor.getString(offset + 1));
        entity.setStartTime(new Date(cursor.getLong(offset + 2)));
        entity.setEndTime(new Date(cursor.getLong(offset + 3)));
        entity.setActivityKind(cursor.getInt(offset + 4));
        entity.setBaseLongitude(cursor.isNull(offset + 5) ? null : Integer.valueOf(cursor.getInt(offset + 5)));
        entity.setBaseLatitude(cursor.isNull(offset + 6) ? null : Integer.valueOf(cursor.getInt(offset + 6)));
        entity.setBaseAltitude(cursor.isNull(offset + 7) ? null : Integer.valueOf(cursor.getInt(offset + 7)));
        entity.setGpxTrack(cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8));
        entity.setRawDetailsPath(cursor.isNull(offset + 9) ? null : cursor.getString(offset + 9));
        entity.setDeviceId(cursor.getLong(offset + 10));
        entity.setUserId(cursor.getLong(offset + 11));
        entity.setSummaryData(cursor.isNull(offset + 12) ? null : cursor.getString(offset + 12));
        entity.setRawSummaryData(cursor.isNull(offset + 13) ? null : cursor.getBlob(offset + 13));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(BaseActivitySummary entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(BaseActivitySummary entity) {
        if (entity != null) {
            return entity.getId();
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
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getDeviceDao().getAllColumns());
            builder.append(CoreConstants.COMMA_CHAR);
            SqlUtils.appendColumns(builder, "T1", this.daoSession.getUserDao().getAllColumns());
            builder.append(" FROM BASE_ACTIVITY_SUMMARY T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected BaseActivitySummary loadCurrentDeep(Cursor cursor, boolean lock) {
        BaseActivitySummary entity = loadCurrent(cursor, 0, lock);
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

    public BaseActivitySummary loadDeep(Long key) {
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

    public List<BaseActivitySummary> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<BaseActivitySummary> list = new ArrayList<>(count);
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

    protected List<BaseActivitySummary> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<BaseActivitySummary> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
