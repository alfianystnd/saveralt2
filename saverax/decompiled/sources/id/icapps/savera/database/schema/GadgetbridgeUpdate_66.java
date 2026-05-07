package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.XiaomiSleepTimeSampleDao;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_66 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        List<String> newColumns = Arrays.asList(XiaomiSleepTimeSampleDao.Properties.TotalDuration.columnName, XiaomiSleepTimeSampleDao.Properties.DeepSleepDuration.columnName, XiaomiSleepTimeSampleDao.Properties.LightSleepDuration.columnName, XiaomiSleepTimeSampleDao.Properties.RemSleepDuration.columnName, XiaomiSleepTimeSampleDao.Properties.AwakeDuration.columnName);
        for (String newColumn : newColumns) {
            if (!DBHelper.existsColumn(XiaomiSleepTimeSampleDao.TABLENAME, newColumn, db)) {
                String SQL_ALTER_TABLE = String.format(Locale.ROOT, "ALTER TABLE %s ADD COLUMN %s INTEGER", XiaomiSleepTimeSampleDao.TABLENAME, newColumn);
                db.execSQL(SQL_ALTER_TABLE);
            }
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
