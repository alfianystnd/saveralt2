package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.BaseActivitySummaryDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_29 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(BaseActivitySummaryDao.TABLENAME, BaseActivitySummaryDao.Properties.SummaryData.columnName, db)) {
            String ADD_COLUMN_SUMMARY_DATA = "ALTER TABLE BASE_ACTIVITY_SUMMARY ADD COLUMN " + BaseActivitySummaryDao.Properties.SummaryData.columnName + " TEXT";
            db.execSQL(ADD_COLUMN_SUMMARY_DATA);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
