package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.AlarmDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_23 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(AlarmDao.TABLENAME, AlarmDao.Properties.Snooze.columnName, db)) {
            String ADD_COLUMN_SNOOZE = "ALTER TABLE ALARM ADD COLUMN " + AlarmDao.Properties.Snooze.columnName + " INTEGER NOT NULL DEFAULT 1;";
            db.execSQL(ADD_COLUMN_SNOOZE);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
