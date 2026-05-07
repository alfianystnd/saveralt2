package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.PeriodicExporter;

/* loaded from: classes14.dex */
public class AutoStartReceiver extends BroadcastReceiver {
    private static final String TAG = AutoStartReceiver.class.getName();

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (GBApplication.getPrefs().getAutoStart()) {
            if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction()) || "android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction())) {
                Log.i(TAG, "Boot or reinstall completed, starting Gadgetbridge");
                if (GBApplication.getPrefs().getBoolean("general_autoconnectonbluetooth", false)) {
                    Log.i(TAG, "Autoconnect is enabled, attempting to connect");
                    GBApplication.deviceService().connect();
                }
                Log.i(TAG, "Going to enable periodic exporter");
                PeriodicExporter.enablePeriodicExport(context);
            }
        }
    }
}
