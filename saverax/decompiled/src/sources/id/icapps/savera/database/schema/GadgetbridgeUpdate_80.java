package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.GarminActivitySampleDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_80 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(GarminActivitySampleDao.TABLENAME, GarminActivitySampleDao.Properties.DistanceCm.columnName, db)) {
            String statement = "ALTER TABLE GARMIN_ACTIVITY_SAMPLE ADD COLUMN \"" + GarminActivitySampleDao.Properties.DistanceCm.columnName + "\" INTEGER NOT NULL DEFAULT -1";
            db.execSQL(statement);
        }
        if (!DBHelper.existsColumn(GarminActivitySampleDao.TABLENAME, GarminActivitySampleDao.Properties.ActiveCalories.columnName, db)) {
            String statement2 = "ALTER TABLE GARMIN_ACTIVITY_SAMPLE ADD COLUMN \"" + GarminActivitySampleDao.Properties.ActiveCalories.columnName + "\" INTEGER NOT NULL DEFAULT -1";
            db.execSQL(statement2);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
