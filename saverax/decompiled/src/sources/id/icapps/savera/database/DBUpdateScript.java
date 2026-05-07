package id.icapps.savera.database;

import android.database.sqlite.SQLiteDatabase;

/* loaded from: classes15.dex */
public interface DBUpdateScript {
    void downgradeSchema(SQLiteDatabase sQLiteDatabase);

    void upgradeSchema(SQLiteDatabase sQLiteDatabase);
}
