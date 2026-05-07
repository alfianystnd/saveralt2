package id.icapps.savera.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.schema.SchemaMigration;
import id.icapps.savera.entities.DaoMaster;

/* loaded from: classes15.dex */
public class DBOpenHelper extends DaoMaster.OpenHelper {
    private final Context context;
    private final String updaterClassNamePrefix;

    public DBOpenHelper(Context context, String dbName, SQLiteDatabase.CursorFactory factory) {
        super(context, dbName, factory);
        this.updaterClassNamePrefix = dbName + "Update_";
        this.context = context;
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        DaoMaster.createAllTables(db, true);
        new SchemaMigration(this.updaterClassNamePrefix).onUpgrade(db, oldVersion, newVersion);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        DaoMaster.createAllTables(db, true);
        new SchemaMigration(this.updaterClassNamePrefix).onDowngrade(db, oldVersion, newVersion);
    }

    public Context getContext() {
        return this.context;
    }
}
