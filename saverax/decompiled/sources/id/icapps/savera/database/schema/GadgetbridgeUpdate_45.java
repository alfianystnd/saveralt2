package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.WorldClockDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_45 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(WorldClockDao.TABLENAME, WorldClockDao.Properties.Code.columnName, db)) {
            String statement = "ALTER TABLE WORLD_CLOCK ADD COLUMN " + WorldClockDao.Properties.Code.columnName + " TEXT";
            db.execSQL(statement);
        }
        if (!DBHelper.existsColumn(WorldClockDao.TABLENAME, WorldClockDao.Properties.Enabled.columnName, db)) {
            String statement2 = "ALTER TABLE WORLD_CLOCK ADD COLUMN " + WorldClockDao.Properties.Enabled.columnName + " BOOLEAN DEFAULT TRUE";
            db.execSQL(statement2);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
