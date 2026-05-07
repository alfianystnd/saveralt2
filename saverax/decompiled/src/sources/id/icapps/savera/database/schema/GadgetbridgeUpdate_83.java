package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.HuaweiWorkoutPaceSampleDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_83 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(HuaweiWorkoutPaceSampleDao.TABLENAME, HuaweiWorkoutPaceSampleDao.Properties.PaceIndex.columnName, db) && !DBHelper.existsColumn(HuaweiWorkoutPaceSampleDao.TABLENAME, HuaweiWorkoutPaceSampleDao.Properties.PointIndex.columnName, db)) {
            db.execSQL("ALTER TABLE HUAWEI_WORKOUT_PACE_SAMPLE RENAME TO HUAWEI_WORKOUT_PACE_SAMPLE_temp;");
            String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS \"HUAWEI_WORKOUT_PACE_SAMPLE\" (\"" + HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.PaceIndex.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.Distance.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.Type.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.Pace.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.PointIndex.columnName + "\" INTEGER  NOT NULL ,\"" + HuaweiWorkoutPaceSampleDao.Properties.Correction.columnName + "\" INTEGER ,PRIMARY KEY (\"" + HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.columnName + "\" ,\"" + HuaweiWorkoutPaceSampleDao.Properties.PaceIndex.columnName + "\" ,\"" + HuaweiWorkoutPaceSampleDao.Properties.Distance.columnName + "\", \"" + HuaweiWorkoutPaceSampleDao.Properties.Type.columnName + "\") ON CONFLICT REPLACE) WITHOUT ROWID;";
            db.execSQL(CREATE_TABLE);
            String MIGATE_DATA = "INSERT INTO HUAWEI_WORKOUT_PACE_SAMPLE (" + HuaweiWorkoutPaceSampleDao.Properties.WorkoutId.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.PaceIndex.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.Distance.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.Type.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.Pace.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.PointIndex.columnName + "," + HuaweiWorkoutPaceSampleDao.Properties.Correction.columnName + ")  SELECT WORKOUT_ID, -1, DISTANCE, TYPE, PACE, 0, CORRECTION  FROM " + HuaweiWorkoutPaceSampleDao.TABLENAME + "_temp;";
            db.execSQL(MIGATE_DATA);
            db.execSQL("drop table if exists HUAWEI_WORKOUT_PACE_SAMPLE_temp;");
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
