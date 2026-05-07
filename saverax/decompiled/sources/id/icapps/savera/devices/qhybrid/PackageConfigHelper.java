package id.icapps.savera.devices.qhybrid;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.service.devices.qhybrid.requests.misfit.PlayNotificationRequest;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import org.slf4j.Marker;

/* loaded from: classes13.dex */
public class PackageConfigHelper {
    public static final String DB_APPNAME = "appName";
    public static final String DB_HOUR = "hourDegrees";
    public static final String DB_ID = "id";
    public static final String DB_MINUTE = "minDegress";
    public static final String DB_NAME = "qhybridNotifications.db";
    public static final String DB_PACKAGE = "package";
    public static final String DB_RESPECT_SILENT = "respectSilent";
    public static final String DB_TABLE = "notifications";
    public static final String DB_VIBRATION = "vibrationTtype";

    public PackageConfigHelper(Context context) {
        try {
            initDB();
        } catch (Exception e) {
            C2505GB.log("error getting database", 3, e);
        }
    }

    public void saveNotificationConfiguration(NotificationConfiguration settings) throws Exception {
        ContentValues values = new ContentValues(6);
        values.put("package", settings.getPackageName());
        values.put(DB_APPNAME, settings.getAppName());
        values.put(DB_HOUR, Short.valueOf(settings.getHour()));
        values.put(DB_MINUTE, Short.valueOf(settings.getMin()));
        values.put(DB_VIBRATION, Byte.valueOf(settings.getVibration().getValue()));
        values.put(DB_RESPECT_SILENT, Boolean.valueOf(settings.getRespectSilentMode()));
        DBHandler db = GBApplication.acquireDB();
        try {
            SQLiteDatabase database = db.getDatabase();
            if (settings.getId() == -1) {
                settings.setId(database.insert(DB_TABLE, null, values));
            } else {
                database.update(DB_TABLE, values, "id=?", new String[]{String.valueOf(settings.getId())});
            }
            if (db != null) {
                db.close();
            }
        } catch (Throwable th) {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public ArrayList<NotificationConfiguration> getNotificationConfigurations() throws Exception {
        Throwable th;
        DBHandler db = GBApplication.acquireDB();
        try {
            SQLiteDatabase database = db.getDatabase();
            Cursor cursor = database.query(DB_TABLE, new String[]{Marker.ANY_MARKER}, null, null, null, null, null);
            try {
                int size = cursor.getCount();
                ArrayList<NotificationConfiguration> list = new ArrayList<>(size);
                if (size > 0) {
                    int appNamePos = cursor.getColumnIndex(DB_APPNAME);
                    int packageNamePos = cursor.getColumnIndex("package");
                    int hourPos = cursor.getColumnIndex(DB_HOUR);
                    int minPos = cursor.getColumnIndex(DB_MINUTE);
                    int silentPos = cursor.getColumnIndex(DB_RESPECT_SILENT);
                    int vibrationPos = cursor.getColumnIndex(DB_VIBRATION);
                    int idPos = cursor.getColumnIndex(DB_ID);
                    cursor.moveToFirst();
                    while (true) {
                        short s = (short) cursor.getInt(minPos);
                        short s2 = (short) cursor.getInt(hourPos);
                        String string = cursor.getString(packageNamePos);
                        String string2 = cursor.getString(appNamePos);
                        int i = cursor.getInt(silentPos);
                        int size2 = size;
                        boolean z = true;
                        if (i != 1) {
                            z = false;
                        }
                        int appNamePos2 = appNamePos;
                        int packageNamePos2 = packageNamePos;
                        SQLiteDatabase database2 = database;
                        try {
                            list.add(new NotificationConfiguration(s, s2, string, string2, z, PlayNotificationRequest.VibrationType.fromValue((byte) cursor.getInt(vibrationPos)), cursor.getInt(idPos)));
                            Log.d("Settings", "setting #" + cursor.getPosition() + ": " + cursor.getInt(silentPos));
                            if (!cursor.moveToNext()) {
                                break;
                            }
                            size = size2;
                            appNamePos = appNamePos2;
                            packageNamePos = packageNamePos2;
                            database = database2;
                        } catch (Throwable th2) {
                            th = th2;
                            if (cursor == null) {
                                throw th;
                            }
                            try {
                                cursor.close();
                                throw th;
                            } catch (Throwable th3) {
                                th.addSuppressed(th3);
                                throw th;
                            }
                        }
                    }
                }
                if (cursor != null) {
                    cursor.close();
                }
                if (db != null) {
                    db.close();
                }
                return list;
            } catch (Throwable th4) {
                th = th4;
            }
        } finally {
        }
    }

    public NotificationConfiguration getNotificationConfiguration(String appName) throws Exception {
        if (appName == null) {
            return null;
        }
        DBHandler db = GBApplication.acquireDB();
        try {
            SQLiteDatabase database = db.getDatabase();
            Cursor c = database.query(DB_TABLE, new String[]{Marker.ANY_MARKER}, "appName=?", new String[]{appName}, null, null, null);
            try {
                if (c.getCount() != 0) {
                    c.moveToFirst();
                    short s = (short) c.getInt(c.getColumnIndex(DB_MINUTE));
                    short s2 = (short) c.getInt(c.getColumnIndex(DB_HOUR));
                    String string = c.getString(c.getColumnIndex("package"));
                    String string2 = c.getString(c.getColumnIndex(DB_APPNAME));
                    boolean z = true;
                    if (c.getInt(c.getColumnIndex(DB_RESPECT_SILENT)) != 1) {
                        z = false;
                    }
                    NotificationConfiguration settings = new NotificationConfiguration(s, s2, string, string2, z, PlayNotificationRequest.VibrationType.fromValue((byte) c.getInt(c.getColumnIndex(DB_VIBRATION))), c.getInt(c.getColumnIndex(DB_ID)));
                    if (c != null) {
                        c.close();
                    }
                    if (db != null) {
                        db.close();
                    }
                    return settings;
                }
                if (c != null) {
                    c.close();
                }
                if (db != null) {
                    db.close();
                }
                return null;
            } finally {
            }
        } catch (Throwable th) {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void initDB() throws Exception {
        DBHandler db = GBApplication.acquireDB();
        try {
            SQLiteDatabase database = db.getDatabase();
            database.execSQL("CREATE TABLE IF NOT EXISTS notifications(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, package TEXT, vibrationTtype INTEGER, minDegress INTEGER DEFAULT -1, appName TEXT,respectSilent INTEGER,hourDegrees INTEGER DEFAULT -1);");
            if (db != null) {
                db.close();
            }
        } catch (Throwable th) {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void deleteNotificationConfiguration(NotificationConfiguration packageSettings) throws Exception {
        Log.d("DB", "deleting id " + packageSettings.getId());
        if (packageSettings.getId() == -1) {
            return;
        }
        DBHandler db = GBApplication.acquireDB();
        try {
            SQLiteDatabase database = db.getDatabase();
            database.delete(DB_TABLE, "id=?", new String[]{String.valueOf(packageSettings.getId())});
            if (db != null) {
                db.close();
            }
        } catch (Throwable th) {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
