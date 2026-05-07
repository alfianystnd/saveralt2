package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.BatteryLevelDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_35 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(BatteryLevelDao.TABLENAME, BatteryLevelDao.Properties.BatteryIndex.columnName, db)) {
            db.execSQL("ALTER TABLE battery_level RENAME TO battery_levels_temp;");
            db.execSQL("CREATE TABLE IF NOT EXISTS \"BATTERY_LEVEL\" (\"TIMESTAMP\" INTEGER  NOT NULL ,\"DEVICE_ID\" INTEGER  NOT NULL ,\"LEVEL\" INTEGER NOT NULL ,\"BATTERY_INDEX\" INTEGER  NOT NULL ,PRIMARY KEY (\"TIMESTAMP\" ,\"DEVICE_ID\" ,\"BATTERY_INDEX\" ) ON CONFLICT REPLACE) WITHOUT ROWID;");
            String MIGATE_DATA = "insert into BATTERY_LEVEL (" + BatteryLevelDao.Properties.Timestamp.columnName + "," + BatteryLevelDao.Properties.DeviceId.columnName + "," + BatteryLevelDao.Properties.BatteryIndex.columnName + "," + BatteryLevelDao.Properties.Level.columnName + ")  select Timestamp, Device_ID, 0, Level from battery_levels_temp;";
            db.execSQL(MIGATE_DATA);
            db.execSQL("drop table if exists battery_levels_temp");
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
