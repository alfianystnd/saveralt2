package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;

/* loaded from: classes9.dex */
public class NotificationFilterDao extends AbstractDao<NotificationFilter, Long> {
    public static final String TABLENAME = "NOTIFICATION_FILTER";

    /* loaded from: classes9.dex */
    public static class Properties {
        public static final Property AppIdentifier = new Property(0, String.class, "appIdentifier", false, "APP_IDENTIFIER");

        /* renamed from: Id */
        public static final Property f596Id = new Property(1, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property NotificationFilterMode = new Property(2, Integer.TYPE, "notificationFilterMode", false, "NOTIFICATION_FILTER_MODE");
        public static final Property NotificationFilterSubMode = new Property(3, Integer.TYPE, "notificationFilterSubMode", false, "NOTIFICATION_FILTER_SUB_MODE");
    }

    public NotificationFilterDao(DaoConfig config) {
        super(config);
    }

    public NotificationFilterDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"NOTIFICATION_FILTER\" (\"APP_IDENTIFIER\" TEXT NOT NULL ,\"_id\" INTEGER PRIMARY KEY AUTOINCREMENT ,\"NOTIFICATION_FILTER_MODE\" INTEGER NOT NULL ,\"NOTIFICATION_FILTER_SUB_MODE\" INTEGER NOT NULL );");
        db.execSQL("CREATE UNIQUE INDEX " + constraint + "IDX_NOTIFICATION_FILTER_APP_IDENTIFIER ON NOTIFICATION_FILTER (\"APP_IDENTIFIER\");");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"NOTIFICATION_FILTER\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, NotificationFilter entity) {
        stmt.clearBindings();
        stmt.bindString(1, entity.getAppIdentifier());
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(2, id2.longValue());
        }
        stmt.bindLong(3, entity.getNotificationFilterMode());
        stmt.bindLong(4, entity.getNotificationFilterSubMode());
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public Long readKey(Cursor cursor, int offset) {
        if (cursor.isNull(offset + 1)) {
            return null;
        }
        return Long.valueOf(cursor.getLong(offset + 1));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // de.greenrobot.dao.AbstractDao
    public NotificationFilter readEntity(Cursor cursor, int offset) {
        NotificationFilter entity = new NotificationFilter(cursor.getString(offset + 0), cursor.isNull(offset + 1) ? null : Long.valueOf(cursor.getLong(offset + 1)), cursor.getInt(offset + 2), cursor.getInt(offset + 3));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, NotificationFilter entity, int offset) {
        entity.setAppIdentifier(cursor.getString(offset + 0));
        entity.setId(cursor.isNull(offset + 1) ? null : Long.valueOf(cursor.getLong(offset + 1)));
        entity.setNotificationFilterMode(cursor.getInt(offset + 2));
        entity.setNotificationFilterSubMode(cursor.getInt(offset + 3));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(NotificationFilter entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(NotificationFilter entity) {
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
}
