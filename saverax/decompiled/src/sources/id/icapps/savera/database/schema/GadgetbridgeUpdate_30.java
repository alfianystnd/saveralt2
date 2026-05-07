package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.BaseActivitySummaryDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_30 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(BaseActivitySummaryDao.TABLENAME, BaseActivitySummaryDao.Properties.RawSummaryData.columnName, db)) {
            String ADD_COLUMN_RAW_SUMMARY_DATA = "ALTER TABLE BASE_ACTIVITY_SUMMARY ADD COLUMN " + BaseActivitySummaryDao.Properties.RawSummaryData.columnName + " BLOB";
            db.execSQL(ADD_COLUMN_RAW_SUMMARY_DATA);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
