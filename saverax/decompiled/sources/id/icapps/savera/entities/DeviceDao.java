package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;

/* loaded from: classes9.dex */
public class DeviceDao extends AbstractDao<Device, Long> {
    public static final String TABLENAME = "DEVICE";
    private DaoSession daoSession;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f592Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property Name = new Property(1, String.class, "name", false, "NAME");
        public static final Property Manufacturer = new Property(2, String.class, "manufacturer", false, "MANUFACTURER");
        public static final Property Identifier = new Property(3, String.class, "identifier", false, "IDENTIFIER");
        public static final Property Type = new Property(4, Integer.TYPE, "type", false, "TYPE");
        public static final Property TypeName = new Property(5, String.class, "typeName", false, "TYPE_NAME");
        public static final Property Model = new Property(6, String.class, "model", false, "MODEL");
        public static final Property Alias = new Property(7, String.class, "alias", false, "ALIAS");
        public static final Property ParentFolder = new Property(8, String.class, "parentFolder", false, "PARENT_FOLDER");
    }

    public DeviceDao(DaoConfig config) {
        super(config);
    }

    public DeviceDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
        this.daoSession = daoSession;
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"DEVICE\" (\"_id\" INTEGER PRIMARY KEY ,\"NAME\" TEXT NOT NULL ,\"MANUFACTURER\" TEXT NOT NULL ,\"IDENTIFIER\" TEXT NOT NULL UNIQUE ,\"TYPE\" INTEGER NOT NULL ,\"TYPE_NAME\" TEXT NOT NULL ,\"MODEL\" TEXT,\"ALIAS\" TEXT,\"PARENT_FOLDER\" TEXT);");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"DEVICE\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, Device entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindString(2, entity.getName());
        stmt.bindString(3, entity.getManufacturer());
        stmt.bindString(4, entity.getIdentifier());
        stmt.bindLong(5, entity.getType());
        stmt.bindString(6, entity.getTypeName());
        String model = entity.getModel();
        if (model != null) {
            stmt.bindString(7, model);
        }
        String alias = entity.getAlias();
        if (alias != null) {
            stmt.bindString(8, alias);
        }
        String parentFolder = entity.getParentFolder();
        if (parentFolder != null) {
            stmt.bindString(9, parentFolder);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void attachEntity(Device entity) {
        super.attachEntity((DeviceDao) entity);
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
    public Device readEntity(Cursor cursor, int offset) {
        Device entity = new Device(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getString(offset + 1), cursor.getString(offset + 2), cursor.getString(offset + 3), cursor.getInt(offset + 4), cursor.getString(offset + 5), cursor.isNull(offset + 6) ? null : cursor.getString(offset + 6), cursor.isNull(offset + 7) ? null : cursor.getString(offset + 7), cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, Device entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setName(cursor.getString(offset + 1));
        entity.setManufacturer(cursor.getString(offset + 2));
        entity.setIdentifier(cursor.getString(offset + 3));
        entity.setType(cursor.getInt(offset + 4));
        entity.setTypeName(cursor.getString(offset + 5));
        entity.setModel(cursor.isNull(offset + 6) ? null : cursor.getString(offset + 6));
        entity.setAlias(cursor.isNull(offset + 7) ? null : cursor.getString(offset + 7));
        entity.setParentFolder(cursor.isNull(offset + 8) ? null : cursor.getString(offset + 8));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(Device entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(Device entity) {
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
