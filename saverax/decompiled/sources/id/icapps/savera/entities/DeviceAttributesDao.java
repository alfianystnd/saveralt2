package id.icapps.savera.entities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.internal.DaoConfig;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import java.util.Date;
import java.util.List;

/* loaded from: classes9.dex */
public class DeviceAttributesDao extends AbstractDao<DeviceAttributes, Long> {
    public static final String TABLENAME = "DEVICE_ATTRIBUTES";
    private Query<DeviceAttributes> device_DeviceAttributesListQuery;

    /* loaded from: classes9.dex */
    public static class Properties {

        /* renamed from: Id */
        public static final Property f591Id = new Property(0, Long.class, PackageConfigHelper.DB_ID, true, "_id");
        public static final Property FirmwareVersion1 = new Property(1, String.class, "firmwareVersion1", false, "FIRMWARE_VERSION1");
        public static final Property FirmwareVersion2 = new Property(2, String.class, "firmwareVersion2", false, "FIRMWARE_VERSION2");
        public static final Property ValidFromUTC = new Property(3, Date.class, "validFromUTC", false, "VALID_FROM_UTC");
        public static final Property ValidToUTC = new Property(4, Date.class, "validToUTC", false, "VALID_TO_UTC");
        public static final Property DeviceId = new Property(5, Long.TYPE, "deviceId", false, "DEVICE_ID");
        public static final Property VolatileIdentifier = new Property(6, String.class, "volatileIdentifier", false, "VOLATILE_IDENTIFIER");
    }

    public DeviceAttributesDao(DaoConfig config) {
        super(config);
    }

    public DeviceAttributesDao(DaoConfig config, DaoSession daoSession) {
        super(config, daoSession);
    }

    public static void createTable(SQLiteDatabase db, boolean ifNotExists) {
        String constraint = ifNotExists ? "IF NOT EXISTS " : "";
        db.execSQL("CREATE TABLE " + constraint + "\"DEVICE_ATTRIBUTES\" (\"_id\" INTEGER PRIMARY KEY ,\"FIRMWARE_VERSION1\" TEXT NOT NULL ,\"FIRMWARE_VERSION2\" TEXT,\"VALID_FROM_UTC\" INTEGER,\"VALID_TO_UTC\" INTEGER,\"DEVICE_ID\" INTEGER NOT NULL ,\"VOLATILE_IDENTIFIER\" TEXT);");
    }

    public static void dropTable(SQLiteDatabase db, boolean ifExists) {
        String sql = "DROP TABLE " + (ifExists ? "IF EXISTS " : "") + "\"DEVICE_ATTRIBUTES\"";
        db.execSQL(sql);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public void bindValues(SQLiteStatement stmt, DeviceAttributes entity) {
        stmt.clearBindings();
        Long id2 = entity.getId();
        if (id2 != null) {
            stmt.bindLong(1, id2.longValue());
        }
        stmt.bindString(2, entity.getFirmwareVersion1());
        String firmwareVersion2 = entity.getFirmwareVersion2();
        if (firmwareVersion2 != null) {
            stmt.bindString(3, firmwareVersion2);
        }
        Date validFromUTC = entity.getValidFromUTC();
        if (validFromUTC != null) {
            stmt.bindLong(4, validFromUTC.getTime());
        }
        Date validToUTC = entity.getValidToUTC();
        if (validToUTC != null) {
            stmt.bindLong(5, validToUTC.getTime());
        }
        stmt.bindLong(6, entity.getDeviceId());
        String volatileIdentifier = entity.getVolatileIdentifier();
        if (volatileIdentifier != null) {
            stmt.bindString(7, volatileIdentifier);
        }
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
    public DeviceAttributes readEntity(Cursor cursor, int offset) {
        DeviceAttributes entity = new DeviceAttributes(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)), cursor.getString(offset + 1), cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2), cursor.isNull(offset + 3) ? null : new Date(cursor.getLong(offset + 3)), cursor.isNull(offset + 4) ? null : new Date(cursor.getLong(offset + 4)), cursor.getLong(offset + 5), cursor.isNull(offset + 6) ? null : cursor.getString(offset + 6));
        return entity;
    }

    @Override // de.greenrobot.dao.AbstractDao
    public void readEntity(Cursor cursor, DeviceAttributes entity, int offset) {
        entity.setId(cursor.isNull(offset + 0) ? null : Long.valueOf(cursor.getLong(offset + 0)));
        entity.setFirmwareVersion1(cursor.getString(offset + 1));
        entity.setFirmwareVersion2(cursor.isNull(offset + 2) ? null : cursor.getString(offset + 2));
        entity.setValidFromUTC(cursor.isNull(offset + 3) ? null : new Date(cursor.getLong(offset + 3)));
        entity.setValidToUTC(cursor.isNull(offset + 4) ? null : new Date(cursor.getLong(offset + 4)));
        entity.setDeviceId(cursor.getLong(offset + 5));
        entity.setVolatileIdentifier(cursor.isNull(offset + 6) ? null : cursor.getString(offset + 6));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // de.greenrobot.dao.AbstractDao
    public Long updateKeyAfterInsert(DeviceAttributes entity, long rowId) {
        entity.setId(Long.valueOf(rowId));
        return Long.valueOf(rowId);
    }

    @Override // de.greenrobot.dao.AbstractDao
    public Long getKey(DeviceAttributes entity) {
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

    public List<DeviceAttributes> _queryDevice_DeviceAttributesList(long deviceId) {
        synchronized (this) {
            if (this.device_DeviceAttributesListQuery == null) {
                QueryBuilder<DeviceAttributes> queryBuilder = queryBuilder();
                queryBuilder.where(Properties.DeviceId.m411eq(null), new WhereCondition[0]);
                queryBuilder.orderRaw("T.'VALID_FROM_UTC' DESC");
                this.device_DeviceAttributesListQuery = queryBuilder.build();
            }
        }
        Query<DeviceAttributes> query = this.device_DeviceAttributesListQuery.forCurrentThread();
        query.setParameter(0, (Object) Long.valueOf(deviceId));
        return query.list();
    }
}
