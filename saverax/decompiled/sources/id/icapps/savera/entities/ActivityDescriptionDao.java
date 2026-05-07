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
public class ActivityDescriptionDao extends AbstractDao<ActivityDescription, Long> {
    public static final String TABLENAME = "ACTIVITY_DESCRIPTION";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f584Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property TimestampFrom = new Property(1, Integer.TYPE, "timestampFrom", false, "TIMESTAMP_FROM");
        public static final Property TimestampTo = new Property(2, Integer.TYPE, "timestampTo", false, "TIMESTAMP_TO");
        public static final Property Details = new Property(3, String.class, "details", false, "DETAILS");
        public static final Property UserId = new Property(4, Long.TYPE, "userId", false, "USER_ID");
    }

    public ActivityDescriptionDao(DaoConfig config) {
        super(config);
    }

    public ActivityDescriptionDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"ACTIVITY_DESCRIPTION\" (\"_id\" INTEGER PRIMARY KEY ,\"TIMESTAMP_FROM\" INTEGER NOT NULL ,\"TIMESTAMP_TO\" INTEGER NOT NULL ,\"DETAILS\" TEXT,\"USER_ID\" INTEGER NOT NULL );");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"ACTIVITY_DESCRIPTION\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, ActivityDescription entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindLong(2, entity.getTimestampFrom());
        stmt.bindLong(3, entity.getTimestampTo());
        String details = entity.getDetails();
        if (details != null) {
            stmt.bindString(4, details);
        }
        stmt.bindLong(5, entity.getUserId());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(ActivityDescription entity) {
        super.attachEntity((ActivityDescriptionDao) entity);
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
    public ActivityDescription readEntity(Cursor cursor, int offset) {
        ActivityDescription entity = new ActivityDescription(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getInt(offset + 1), cursor.getInt(offset + 2), cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3), cursor.getLong(offset + 4));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, ActivityDescription entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setTimestampFrom(cursor.getInt(offset + 1));
        entity.setTimestampTo(cursor.getInt(offset + 2));
        entity.setDetails(cursor.isNull(offset + 3) ? null : cursor.getString(offset + 3));
        entity.setUserId(cursor.getLong(offset + 4));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(ActivityDescription entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(ActivityDescription entity) {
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
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getUserDao().getAllColumns());
            builder.append(" FROM ACTIVITY_DESCRIPTION T");
            builder.append(" LEFT JOIN USER T0 ON T.\"USER_ID\"=T0.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected ActivityDescription loadCurrentDeep(Cursor cursor, boolean lock) {
        ActivityDescription entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        User user = (User) loadCurrentOther(this.daoSession.getUserDao(), cursor, offset);
        if (user != null) {
            entity.setUser(user);
        }
        return entity;
    }

    public ActivityDescription loadDeep(Long key) {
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

    public List<ActivityDescription> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<ActivityDescription> list = new ArrayList<>(count);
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

    protected List<ActivityDescription> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<ActivityDescription> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
