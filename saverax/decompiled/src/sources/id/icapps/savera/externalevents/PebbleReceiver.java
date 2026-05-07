package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.util.Prefs;
import org.apache.commons.lang3.BooleanUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class PebbleReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Prefs prefs = GBApplication.getPrefs();
        if ("never".equals(prefs.getString("notification_mode_pebblemsg", "when_screen_off"))) {
            return;
        }
        if ("when_screen_off".equals(prefs.getString("notification_mode_pebblemsg", "when_screen_off"))) {
            PowerManager powermanager = (PowerManager) context.getSystemService("power");
            if (powermanager.isScreenOn()) {
                return;
            }
        }
        String messageType = intent.getStringExtra("messageType");
        if (!messageType.equals("PEBBLE_ALERT")) {
            LOG.info("non PEBBLE_ALERT message type not supported");
            return;
        }
        if (!intent.hasExtra("notificationData")) {
            LOG.info("missing notificationData extra");
            return;
        }
        NotificationSpec notificationSpec = new NotificationSpec();
        String notificationData = intent.getStringExtra("notificationData");
        try {
            JSONArray notificationJSON = new JSONArray(notificationData);
            notificationSpec.title = notificationJSON.getJSONObject(0).getString(ThemesContract.ThemesColumns.TITLE);
            notificationSpec.body = notificationJSON.getJSONObject(0).getString("body");
            if (notificationSpec.title != null) {
                notificationSpec.type = NotificationType.UNKNOWN;
                String sender = intent.getStringExtra("sender");
                if (GBApplication.getPrefs().getString("notification_list_is_blacklist", BooleanUtils.TRUE).equals(BooleanUtils.TRUE)) {
                    if (GBApplication.appIsPebbleBlacklisted(sender)) {
                        LOG.info("Ignoring Pebble message, application " + sender + " is blacklisted");
                        return;
                    }
                } else if (!GBApplication.appIsPebbleBlacklisted(sender)) {
                    LOG.info("Ignoring Pebble message, application " + sender + " is not whitelisted");
                    return;
                }
                if ("Conversations".equals(sender)) {
                    notificationSpec.type = NotificationType.CONVERSATIONS;
                } else if ("OsmAnd".equals(sender)) {
                    notificationSpec.type = NotificationType.GENERIC_NAVIGATION;
                }
                GBApplication.deviceService().onNotification(notificationSpec);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
