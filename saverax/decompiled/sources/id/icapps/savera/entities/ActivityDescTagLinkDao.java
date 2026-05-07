package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;

/* loaded from: classes9.dex */
public class ActivityDescTagLinkDao extends AbstractDao<ActivityDescTagLink, Long> {
    public static final String TABLENAME = "ACTIVITY_DESC_TAG_LINK";

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f582Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property ActivityDescriptionId = new Property(1, Long.TYPE, "activityDescriptionId", false, "ACTIVITY_DESCRIPTION_ID");
        public static final Property TagId = new Property(2, Long.TYPE, "tagId", false, "TAG_ID");
    }

    public ActivityDescTagLinkDao(DaoConfig config) {
        super(config);
    }

    public ActivityDescTagLinkDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"ACTIVITY_DESC_TAG_LINK\" (\"_id\" INTEGER PRIMARY KEY ,\"ACTIVITY_DESCRIPTION_ID\" INTEGER NOT NULL ,\"TAG_ID\" INTEGER NOT NULL );");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"ACTIVITY_DESC_TAG_LINK\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, ActivityDescTagLink entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindLong(2, entity.getActivityDescriptionId());
        stmt.bindLong(3, entity.getTagId());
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
    public ActivityDescTagLink readEntity(Cursor cursor, int offset) {
        ActivityDescTagLink entity = new ActivityDescTagLink(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getLong(offset + 1), cursor.getLong(offset + 2));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, ActivityDescTagLink entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setActivityDescriptionId(cursor.getLong(offset + 1));
        entity.setTagId(cursor.getLong(offset + 2));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(ActivityDescTagLink entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(ActivityDescTagLink entity) {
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
