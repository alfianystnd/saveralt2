package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.entities.HuaweiWorkoutSummarySampleDao;

/* loaded from: classes12.dex */
public class GadgetbridgeUpdate_84 implements DBUpdateScript {
    @Override // id.icapps.savera.database.DBUpdateScript
    public void upgradeSchema(SQLiteDatabase db) {
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.MaxAltitude.columnName, db)) {
            String statement = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.MaxAltitude.columnName + "\" INTEGER";
            db.execSQL(statement);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.MinAltitude.columnName, db)) {
            String statement2 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.MinAltitude.columnName + "\" INTEGER";
            db.execSQL(statement2);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.ElevationGain.columnName, db)) {
            String statement3 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.ElevationGain.columnName + "\" INTEGER";
            db.execSQL(statement3);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.ElevationLoss.columnName, db)) {
            String statement4 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.ElevationLoss.columnName + "\" INTEGER";
            db.execSQL(statement4);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.WorkoutLoad.columnName, db)) {
            String statement5 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.WorkoutLoad.columnName + "\" INTEGER NOT NULL DEFAULT 0;";
            db.execSQL(statement5);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.WorkoutAerobicEffect.columnName, db)) {
            String statement6 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.WorkoutAerobicEffect.columnName + "\" INTEGER NOT NULL DEFAULT 0;";
            db.execSQL(statement6);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.WorkoutAnaerobicEffect.columnName, db)) {
            String statement7 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.WorkoutAnaerobicEffect.columnName + "\" INTEGER NOT NULL DEFAULT -1;";
            db.execSQL(statement7);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.RecoveryTime.columnName, db)) {
            String statement8 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.RecoveryTime.columnName + "\" INTEGER NOT NULL DEFAULT 0;";
            db.execSQL(statement8);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.MinHeartRatePeak.columnName, db)) {
            String statement9 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.MinHeartRatePeak.columnName + "\" INTEGER NOT NULL DEFAULT 0;";
            db.execSQL(statement9);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.MaxHeartRatePeak.columnName, db)) {
            String statement10 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.MaxHeartRatePeak.columnName + "\" INTEGER NOT NULL DEFAULT 0;";
            db.execSQL(statement10);
        }
        if (!DBHelper.existsColumn(HuaweiWorkoutSummarySampleDao.TABLENAME, HuaweiWorkoutSummarySampleDao.Properties.RecoveryHeartRates.columnName, db)) {
            String statement11 = "ALTER TABLE HUAWEI_WORKOUT_SUMMARY_SAMPLE ADD COLUMN \"" + HuaweiWorkoutSummarySampleDao.Properties.RecoveryHeartRates.columnName + "\" BLOB";
            db.execSQL(statement11);
        }
    }

    @Override // id.icapps.savera.database.DBUpdateScript
    public void downgradeSchema(SQLiteDatabase db) {
    }
}
