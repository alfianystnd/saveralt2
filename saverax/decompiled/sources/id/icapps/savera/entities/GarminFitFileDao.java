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
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes9.dex */
public class GarminFitFileDao extends AbstractDao<GarminFitFile, Long> {
    public static final String TABLENAME = "GARMIN_FIT_FILE";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f594Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property DownloadTimestamp = new Property(1, Long.TYPE, "downloadTimestamp", false, "DOWNLOAD_TIMESTAMP");
        public static final Property DeviceId = new Property(2, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property UserId = new Property(3, Long.TYPE, "userId", false, "USER_ID");
        public static final Property FileNumber = new Property(4, Integer.TYPE, "fileNumber", false, "FILE_NUMBER");
        public static final Property FileDataType = new Property(5, Integer.TYPE, "fileDataType", false, "FILE_DATA_TYPE");
        public static final Property FileSubType = new Property(6, Integer.TYPE, "fileSubType", false, "FILE_SUB_TYPE");
        public static final Property FileTimestamp = new Property(7, Long.TYPE, "fileTimestamp", false, "FILE_TIMESTAMP");
        public static final Property SpecificFlags = new Property(8, Integer.TYPE, "specificFlags", false, "SPECIFIC_FLAGS");
        public static final Property FileSize = new Property(9, Integer.TYPE, "fileSize", false, "FILE_SIZE");
        public static final Property FileData = new Property(10, byte[].class, "fileData", false, "FILE_DATA");
    }

    public GarminFitFileDao(DaoConfig config) {
        super(config);
    }

    public GarminFitFileDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"GARMIN_FIT_FILE\" (\"_id\" INTEGER PRIMARY KEY AUTOINCREMENT ,\"DOWNLOAD_TIMESTAMP\" INTEGER NOT NULL ,\"DEVICE_ID\" INTEGER NOT NULL ,\"USER_ID\" INTEGER NOT NULL ,\"FILE_NUMBER\" INTEGER NOT NULL ,\"FILE_DATA_TYPE\" INTEGER NOT NULL ,\"FILE_SUB_TYPE\" INTEGER NOT NULL ,\"FILE_TIMESTAMP\" INTEGER NOT NULL ,\"SPECIFIC_FLAGS\" INTEGER NOT NULL ,\"FILE_SIZE\" INTEGER NOT NULL ,\"FILE_DATA\" BLOB);");
        db.execSQL("CREATE UNIQUE INDEX " + constraint + "IDX_GARMIN_FIT_FILE_DEVICE_ID_USER_ID_FILE_NUMBER ON GARMIN_FIT_FILE (\"DEVICE_ID\",\"USER_ID\",\"FILE_NUMBER\");");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"GARMIN_FIT_FILE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, GarminFitFile entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindLong(2, entity.getDownloadTimestamp());
        stmt.bindLong(3, entity.getDeviceId());
        stmt.bindLong(4, entity.getUserId());
        stmt.bindLong(5, entity.getFileNumber());
        stmt.bindLong(6, entity.getFileDataType());
        stmt.bindLong(7, entity.getFileSubType());
        stmt.bindLong(8, entity.getFileTimestamp());
        stmt.bindLong(9, entity.getSpecificFlags());
        stmt.bindLong(10, entity.getFileSize());
        byte[] fileData = entity.getFileData();
        if (fileData != null) {
            stmt.bindBlob(11, fileData);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(GarminFitFile entity) {
        super.attachEntity((GarminFitFileDao) entity);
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
    public GarminFitFile readEntity(Cursor cursor, int offset) {
        GarminFitFile entity = new GarminFitFile(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getLong(offset + 1), cursor.getLong(offset + 2), cursor.getLong(offset + 3), cursor.getInt(offset + 4), cursor.getInt(offset + 5), cursor.getInt(offset + 6), cursor.getLong(offset + 7), cursor.getInt(offset + 8), cursor.getInt(offset + 9), cursor.isNull(offset + 10) ? null : cursor.getBlob(offset + 10));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, GarminFitFile entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setDownloadTimestamp(cursor.getLong(offset + 1));
        entity.setDeviceId(cursor.getLong(offset + 2));
        entity.setUserId(cursor.getLong(offset + 3));
        entity.setFileNumber(cursor.getInt(offset + 4));
        entity.setFileDataType(cursor.getInt(offset + 5));
        entity.setFileSubType(cursor.getInt(offset + 6));
        entity.setFileTimestamp(cursor.getLong(offset + 7));
        entity.setSpecificFlags(cursor.getInt(offset + 8));
        entity.setFileSize(cursor.getInt(offset + 9));
        entity.setFileData(cursor.isNull(offset + 10) ? null : cursor.getBlob(offset + 10));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(GarminFitFile entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(GarminFitFile entity) {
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
            builder.append(" FROM GARMIN_FIT_FILE T");
            builder.append(" LEFT JOIN DEVICE T0 ON T.\"DEVICE_ID\"=T0.\"_id\"");
            builder.append(" LEFT JOIN USER T1 ON T.\"USER_ID\"=T1.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected GarminFitFile loadCurrentDeep(Cursor cursor, boolean lock) {
        GarminFitFile entity = loadCurrent(cursor, 0, lock);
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

    public GarminFitFile loadDeep(Long key) {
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

    public List<GarminFitFile> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<GarminFitFile> list = new ArrayList<>(count);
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

    protected List<GarminFitFile> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<GarminFitFile> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
