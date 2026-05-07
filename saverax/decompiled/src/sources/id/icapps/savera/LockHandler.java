package id.icapps.savera;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.entities.DaoMaster;
import id.icapps.savera.entities.DaoSession;

/* loaded from: classes3.dex */
public class LockHandler implements DBHandler {
    private DaoMaster daoMaster = null;
    private DaoSession session = null;
    private SQLiteOpenHelper helper = null;

    public void init(DaoMaster daoMaster, DaoMaster.OpenHelper helper) {
        if (isValid()) {
            throw new IllegalStateException("DB must be closed before initializing it again");
        }
        if (daoMaster == null) {
            throw new IllegalArgumentException("daoMaster must not be null");
        }
        if (helper == null) {
            throw new IllegalArgumentException("helper must not be null");
        }
        this.daoMaster = daoMaster;
        this.helper = helper;
        this.session = daoMaster.newSession();
        if (this.session == null) {
            throw new RuntimeException("Unable to create database session");
        }
    }

    @Override // id.icapps.savera.database.DBHandler
    public DaoMaster getDaoMaster() {
        return this.daoMaster;
    }

    private boolean isValid() {
        return this.daoMaster != null;
    }

    private void ensureValid() {
        if (!isValid()) {
            throw new IllegalStateException("LockHandler is not in a valid state");
        }
    }

    @Override // id.icapps.savera.database.DBHandler, java.lang.AutoCloseable
    public void close() {
        ensureValid();
        GBApplication.releaseDB();
    }

    @Override // id.icapps.savera.database.DBHandler
    public synchronized void openDb() {
        if (this.session != null) {
            throw new IllegalStateException("session must be null");
        }
        GBApplication.app().setupDatabase();
    }

    @Override // id.icapps.savera.database.DBHandler
    public synchronized void closeDb() {
        if (this.session == null) {
            throw new IllegalStateException("session must not be null");
        }
        this.session.clear();
        this.session.getDatabase().close();
        this.session = null;
        this.helper = null;
        this.daoMaster = null;
    }

    @Override // id.icapps.savera.database.DBHandler
    public SQLiteOpenHelper getHelper() {
        ensureValid();
        return this.helper;
    }

    @Override // id.icapps.savera.database.DBHandler
    public DaoSession getDaoSession() {
        ensureValid();
        return this.session;
    }

    @Override // id.icapps.savera.database.DBHandler
    public SQLiteDatabase getDatabase() {
        ensureValid();
        return this.daoMaster.getDatabase();
    }
}
