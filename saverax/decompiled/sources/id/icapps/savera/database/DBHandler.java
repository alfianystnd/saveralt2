package id.icapps.savera.database;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import id.icapps.savera.entities.DaoMaster;
import id.icapps.savera.entities.DaoSession;

/* loaded from: classes15.dex */
public interface DBHandler extends AutoCloseable {
    @Override // java.lang.AutoCloseable
    void close() throws Exception;

    void closeDb();

    DaoMaster getDaoMaster();

    DaoSession getDaoSession();

    SQLiteDatabase getDatabase();

    SQLiteOpenHelper getHelper();

    void openDb();
}
