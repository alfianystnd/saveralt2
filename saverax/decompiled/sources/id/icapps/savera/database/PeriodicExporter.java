package id.icapps.savera.database;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.Prefs;
import java.io.OutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class PeriodicExporter extends BroadcastReceiver {
    public static final String ACTION_DATABASE_EXPORT_FAIL = "id.icapps.savera.action.DATABASE_EXPORT_FAIL";
    public static final String ACTION_DATABASE_EXPORT_SUCCESS = "id.icapps.savera.action.DATABASE_EXPORT_SUCCESS";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PeriodicExporter.class);

    public static void enablePeriodicExport(Context context) {
        Prefs prefs = GBApplication.getPrefs();
        GBApplication gbApp = GBApplication.app();
        long autoExportScheduled = gbApp.getAutoExportScheduledTimestamp();
        boolean z = false;
        boolean autoExportEnabled = prefs.getBoolean(GBPrefs.AUTO_EXPORT_ENABLED, false);
        Integer autoExportInterval = Integer.valueOf(prefs.getInt(GBPrefs.AUTO_EXPORT_INTERVAL, 0));
        if (autoExportEnabled && autoExportScheduled == 0) {
            z = true;
        }
        scheduleAlarm(context, autoExportInterval, z);
    }

    public static void scheduleAlarm(Context context, Integer autoExportInterval, boolean autoExportEnabled) {
        Intent i = new Intent(context, (Class<?>) PeriodicExporter.class);
        i.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent pi = PendingIntentUtils.getBroadcast(context, 0, i, 0, false);
        AlarmManager am = (AlarmManager) context.getSystemService("alarm");
        am.cancel(pi);
        if (!autoExportEnabled) {
            LOG.info("Not scheduling periodic export, either already scheduled or not enabled");
            return;
        }
        int exportPeriod = autoExportInterval.intValue() * 60 * 60 * 1000;
        if (exportPeriod == 0) {
            LOG.info("Not scheduling periodic export, interval set to 0");
            return;
        }
        LOG.info("Scheduling periodic export");
        GBApplication gbApp = GBApplication.app();
        gbApp.setAutoExportScheduledTimestamp(System.currentTimeMillis() + exportPeriod);
        am.setInexactRepeating(3, exportPeriod + SystemClock.elapsedRealtime(), exportPeriod, pi);
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        LOG.info("Received command to export DB");
        createRefreshTask("Export database", context).execute(new Object[0]);
    }

    protected RefreshTask createRefreshTask(String task, Context context) {
        return new RefreshTask(task, context);
    }

    /* loaded from: classes15.dex */
    public class RefreshTask extends DBAccess {
        Context localContext;

        public RefreshTask(String task, Context context) {
            super(task, context);
            this.localContext = context;
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler handler) {
            PeriodicExporter.LOG.info("Exporting DB in a background thread");
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    DBHelper helper = new DBHelper(this.localContext);
                    String dst = GBApplication.getPrefs().getString(GBPrefs.AUTO_EXPORT_LOCATION, null);
                    if (dst == null) {
                        PeriodicExporter.LOG.warn("Unable to export DB, export location not set");
                        broadcastSuccess(false);
                        if (dbHandler != null) {
                            dbHandler.close();
                            return;
                        }
                        return;
                    }
                    Uri dstUri = Uri.parse(dst);
                    OutputStream out = this.localContext.getContentResolver().openOutputStream(dstUri);
                    try {
                        helper.exportDB(dbHandler, out);
                        GBApplication gbApp = GBApplication.app();
                        gbApp.setLastAutoExportTimestamp(System.currentTimeMillis());
                        if (out != null) {
                            out.close();
                        }
                        broadcastSuccess(true);
                        PeriodicExporter.LOG.info("DB export completed");
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } finally {
                    }
                } finally {
                }
            } catch (Exception ex) {
                C2505GB.updateExportFailedNotification(this.localContext.getString(C1661R.string.notif_export_failed_title), this.localContext);
                PeriodicExporter.LOG.info("Exception while exporting DB: ", (Throwable) ex);
                broadcastSuccess(false);
            }
        }

        private void broadcastSuccess(boolean success) {
            if (GBApplication.getPrefs().getBoolean("intent_api_broadcast_export", false)) {
                PeriodicExporter.LOG.info("Broadcasting database export success={}", Boolean.valueOf(success));
                String action = success ? PeriodicExporter.ACTION_DATABASE_EXPORT_SUCCESS : PeriodicExporter.ACTION_DATABASE_EXPORT_FAIL;
                Intent exportedNotifyIntent = new Intent(action);
                this.localContext.sendBroadcast(exportedNotifyIntent);
            }
        }

        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        protected void onPostExecute(Object o) {
        }
    }
}
