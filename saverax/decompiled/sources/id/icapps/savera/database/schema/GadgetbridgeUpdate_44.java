package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.BaseActivitySummaryDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_44 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(BaseActivitySummaryDao.TABLENAME, BaseActivitySummaryDao.Properties.RawDetailsPath.columnName, db)) {
            String statement = "ALTER TABLE BASE_ACTIVITY_SUMMARY ADD COLUMN " + BaseActivitySummaryDao.Properties.RawDetailsPath.columnName + " TEXT";
            db.execSQL(statement);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
