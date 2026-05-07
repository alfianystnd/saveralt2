package id.icapps.savera.externalevents;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.Prefs;
import java.util.Date;
import java.util.GregorianCalendar;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.Instant;
import p010j$.time.ZoneId;
import p010j$.time.zone.ZoneOffsetTransition;
import p010j$.time.zone.ZoneRules;

/* loaded from: classes14.dex */
public class TimeChangeReceiver extends BroadcastReceiver {
    public static final String ACTION_DST_CHANGED_OR_PERIODIC_SYNC = "id.icapps.savera.DST_CHANGED_OR_PERIODIC_SYNC";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TimeChangeReceiver.class);
    public static final long PERIODIC_SYNC_INTERVAL_MAX_MS = 172800000;
    public static final long PERIODIC_SYNC_INTERVAL_MS = 158003000;

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        char c;
        Prefs prefs = GBApplication.getPrefs();
        String action = intent.getAction();
        if (action == null) {
            LOG.warn("Null action");
            return;
        }
        if (!prefs.getBoolean("datetime_synconconnect", true)) {
            LOG.warn("Ignoring time change for {}, time sync is disabled", action);
            return;
        }
        switch (action.hashCode()) {
            case 502473491:
                if (action.equals("android.intent.action.TIMEZONE_CHANGED")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 505380757:
                if (action.equals("android.intent.action.TIME_SET")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1827805851:
                if (action.equals(ACTION_DST_CHANGED_OR_PERIODIC_SYNC)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
            case 1:
            case 2:
                AndroidUtils.acquirePartialWakeLock(context, "TimeSyncWakeLock", 10100L);
                Date newTime = GregorianCalendar.getInstance().getTime();
                LOG.info("Time/Timezone changed or periodic sync, syncing with device: {} ({}), {}", DateTimeUtils.formatDate(newTime), newTime.toGMTString(), intent.getAction());
                GBApplication.deviceService().onSetTime();
                scheduleNextDstChangeOrPeriodicSync(context);
                return;
            default:
                LOG.warn("Unknown action {}", action);
                return;
        }
    }

    public static void scheduleNextDstChangeOrPeriodicSync(Context context) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZoneRules zoneRules = zoneId.getRules();
        Instant now = Instant.now();
        ZoneOffsetTransition transition = zoneRules.nextTransition(now);
        Intent i = new Intent(ACTION_DST_CHANGED_OR_PERIODIC_SYNC);
        i.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent pi = PendingIntentUtils.getBroadcast(context, 0, i, 0, false);
        AlarmManager am = (AlarmManager) context.getSystemService("alarm");
        boolean exactAlarm = false;
        long delayMillis = PERIODIC_SYNC_INTERVAL_MS;
        if (transition != null) {
            long nextDstMillis = transition.getInstant().toEpochMilli();
            long dstDelayMillis = (nextDstMillis - now.toEpochMilli()) + DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT;
            if (dstDelayMillis < PERIODIC_SYNC_INTERVAL_MAX_MS) {
                exactAlarm = canScheduleExactAlarms(context, am);
                delayMillis = dstDelayMillis;
                LOG.info("Scheduling next DST change: {} (in {} millis) (exact = {})", Long.valueOf(nextDstMillis), Long.valueOf(delayMillis), Boolean.valueOf(exactAlarm));
            }
        } else {
            LOG.warn("No DST transition found for {}", zoneId);
        }
        if (delayMillis == PERIODIC_SYNC_INTERVAL_MS) {
            LOG.info("Scheduling next periodic time sync in {} millis (exact = {})", Long.valueOf(delayMillis), Boolean.valueOf(exactAlarm));
        }
        am.cancel(pi);
        boolean scheduledExact = false;
        if (exactAlarm) {
            try {
                am.setExact(2, SystemClock.elapsedRealtime() + delayMillis, pi);
                scheduledExact = true;
            } catch (Exception e) {
                LOG.error("Failed to schedule exact alarm for next DST change or periodic time sync", (Throwable) e);
            }
        }
        if (!scheduledExact) {
            try {
                if (Build.VERSION.SDK_INT >= 23) {
                    am.setAndAllowWhileIdle(2, SystemClock.elapsedRealtime() + delayMillis, pi);
                } else {
                    am.set(2, SystemClock.elapsedRealtime() + delayMillis, pi);
                }
            } catch (Exception e2) {
                LOG.error("Failed to schedule inexact alarm for next DST change or periodic time sync", (Throwable) e2);
            }
        }
    }

    public static void ifEnabledScheduleNextDstChangeOrPeriodicSync(Context context) {
        if (GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            scheduleNextDstChangeOrPeriodicSync(context);
        }
    }

    private static boolean canScheduleExactAlarms(Context context, AlarmManager am) {
        if (Build.VERSION.SDK_INT >= 31) {
            return am.canScheduleExactAlarms();
        }
        return C2505GB.checkPermission(context, "android.permission.SCHEDULE_EXACT_ALARM");
    }
}
