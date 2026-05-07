package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.DeviceDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_27 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(DeviceDao.TABLENAME, DeviceDao.Properties.Alias.columnName, db)) {
            String ADD_COLUMN_ALIAS = "ALTER TABLE DEVICE ADD COLUMN " + DeviceDao.Properties.Alias.columnName + " TEXT";
            db.execSQL(ADD_COLUMN_ALIAS);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
