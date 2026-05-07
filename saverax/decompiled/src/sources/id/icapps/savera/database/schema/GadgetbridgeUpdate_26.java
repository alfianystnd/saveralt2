package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.AlarmDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_26 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(AlarmDao.TABLENAME, AlarmDao.Properties.Title.columnName, db)) {
            String ADD_COLUMN_TITLE = "ALTER TABLE ALARM ADD COLUMN " + AlarmDao.Properties.Title.columnName + " TEXT";
            db.execSQL(ADD_COLUMN_TITLE);
        }
        if (!DBHelper.existsColumn(AlarmDao.TABLENAME, AlarmDao.Properties.Description.columnName, db)) {
            String ADD_COLUMN_TITLE2 = "ALTER TABLE ALARM ADD COLUMN " + AlarmDao.Properties.Description.columnName + " TEXT";
            db.execSQL(ADD_COLUMN_TITLE2);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
