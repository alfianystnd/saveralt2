package id.icapps.savera.externalevents.sleepasandroid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import id.icapps.savera.GBApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class SleepAsAndroidReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SleepAsAndroidReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (GBApplication.getPrefs().getBoolean("pref_key_sleepasandroid_enable", false)) {
            GBApplication.deviceService().onSleepAsAndroidAction(action, intent.getExtras());
        }
    }
}
