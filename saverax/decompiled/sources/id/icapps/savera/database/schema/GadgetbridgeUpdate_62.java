package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.DeviceDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_62 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(DeviceDao.TABLENAME, DeviceDao.Properties.TypeName.columnName, db)) {
            String ADD_COLUMN_CPONTAINED_FOLDER = "ALTER TABLE DEVICE ADD COLUMN " + DeviceDao.Properties.TypeName.columnName + " TEXT NOT NULL DEFAULT \"\"";
            db.execSQL(ADD_COLUMN_CPONTAINED_FOLDER);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
