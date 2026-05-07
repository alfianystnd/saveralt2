package id.icapps.savera.database.schema;

import android.database.sqlite.SQLiteDatabase;
import id.icapps.savera.database.DBUpdateScript;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class SchemaMigration {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SchemaMigration.class);
    private final String classNamePrefix;

    public SchemaMigration(String updaterClassNamePrefix) {
        this.classNamePrefix = updaterClassNamePrefix;
    }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        LOG.info("ActivityDatabase: schema upgrade requested from " + oldVersion + " to " + newVersion);
        for (int i = oldVersion + 1; i <= newVersion; i++) {
            try {
                DBUpdateScript updater = getUpdateScript(db, i);
                if (updater != null) {
                    LOG.info("upgrading activity database to version " + i);
                    updater.upgradeSchema(db);
                }
            } catch (RuntimeException ex) {
                C2505GB.toast("Error upgrading database.", 0, 3, ex);
                throw ex;
            }
        }
        LOG.info("activity database is now at version " + newVersion);
    }

    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        LOG.info("ActivityDatabase: schema downgrade requested from " + oldVersion + " to " + newVersion);
        for (int i = oldVersion; i >= newVersion; i--) {
            try {
                DBUpdateScript updater = getUpdateScript(db, i);
                if (updater != null) {
                    LOG.info("downgrading activity database to version " + (i - 1));
                    updater.downgradeSchema(db);
                }
            } catch (RuntimeException ex) {
                C2505GB.toast("Error downgrading database.", 0, 3, ex);
                throw ex;
            }
        }
        LOG.info("activity database is now at version " + newVersion);
    }

    private DBUpdateScript getUpdateScript(SQLiteDatabase db, int version) {
        try {
            Class<?> updateClass = getClass().getClassLoader().loadClass(getClass().getPackage().getName() + "." + this.classNamePrefix + version);
            return (DBUpdateScript) updateClass.newInstance();
        } catch (ClassNotFoundException e) {
            return null;
        } catch (IllegalAccessException e2) {
            e = e2;
            throw new RuntimeException("Error instantiating DBUpdate class for version " + version, e);
        } catch (InstantiationException e3) {
            e = e3;
            throw new RuntimeException("Error instantiating DBUpdate class for version " + version, e);
        }
    }
}
