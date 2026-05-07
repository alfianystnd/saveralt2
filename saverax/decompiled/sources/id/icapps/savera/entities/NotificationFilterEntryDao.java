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
public class NotificationFilterEntryDao extends AbstractDao<NotificationFilterEntry, Long> {
    public static final String TABLENAME = "NOTIFICATION_FILTER_ENTRY";
    private DaoSession daoSession;
    private String selectDeep;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f598Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property NotificationFilterId = new Property(1, Long.TYPE, "notificationFilterId", false, "NOTIFICATION_FILTER_ID");
        public static final Property NotificationFilterContent = new Property(2, String.class, "notificationFilterContent", false, "NOTIFICATION_FILTER_CONTENT");
    }

    public NotificationFilterEntryDao(DaoConfig config) {
        super(config);
    }

    public NotificationFilterEntryDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"NOTIFICATION_FILTER_ENTRY\" (\"_id\" INTEGER PRIMARY KEY AUTOINCREMENT ,\"NOTIFICATION_FILTER_ID\" INTEGER NOT NULL ,\"NOTIFICATION_FILTER_CONTENT\" TEXT NOT NULL );");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"NOTIFICATION_FILTER_ENTRY\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, NotificationFilterEntry entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindLong(2, entity.getNotificationFilterId());
        stmt.bindString(3, entity.getNotificationFilterContent());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(NotificationFilterEntry entity) {
        super.attachEntity((NotificationFilterEntryDao) entity);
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
    public NotificationFilterEntry readEntity(Cursor cursor, int offset) {
        NotificationFilterEntry entity = new NotificationFilterEntry(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getLong(offset + 1), cursor.getString(offset + 2));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, NotificationFilterEntry entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setNotificationFilterId(cursor.getLong(offset + 1));
        entity.setNotificationFilterContent(cursor.getString(offset + 2));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(NotificationFilterEntry entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(NotificationFilterEntry entity) {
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
            SqlUtils.appendColumns(builder, "T0", this.daoSession.getNotificationFilterDao().getAllColumns());
            builder.append(" FROM NOTIFICATION_FILTER_ENTRY T");
            builder.append(" LEFT JOIN NOTIFICATION_FILTER T0 ON T.\"NOTIFICATION_FILTER_ID\"=T0.\"_id\"");
            builder.append(' ');
            this.selectDeep = builder.toString();
        }
        return this.selectDeep;
    }

    protected NotificationFilterEntry loadCurrentDeep(Cursor cursor, boolean lock) {
        NotificationFilterEntry entity = loadCurrent(cursor, 0, lock);
        int offset = getAllColumns().length;
        NotificationFilter notificationFilter = (NotificationFilter) loadCurrentOther(this.daoSession.getNotificationFilterDao(), cursor, offset);
        if (notificationFilter != null) {
            entity.setNotificationFilter(notificationFilter);
        }
        return entity;
    }

    public NotificationFilterEntry loadDeep(Long key) {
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

    public List<NotificationFilterEntry> loadAllDeepFromCursor(Cursor cursor) {
        int count = cursor.getCount();
        List<NotificationFilterEntry> list = new ArrayList<>(count);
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

    protected List<NotificationFilterEntry> loadDeepAllAndCloseCursor(Cursor cursor) {
        try {
            return loadAllDeepFromCursor(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<NotificationFilterEntry> queryDeep(String where, String... selectionArg) {
        Cursor cursor = this.f333db.rawQuery(getSelectDeep() + where, selectionArg);
        return loadDeepAllAndCloseCursor(cursor);
    }
}
