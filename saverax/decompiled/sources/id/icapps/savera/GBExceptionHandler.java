package id.icapps.savera;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import ch.qos.logback.classic.LoggerContext;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import java.lang.Thread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class GBExceptionHandler implements Thread.UncaughtExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBExceptionHandler.class);
    private final Thread.UncaughtExceptionHandler mDelegate;
    private final boolean mNotifyOnCrash;

    public GBExceptionHandler(Thread.UncaughtExceptionHandler delegate, boolean notifyOnCrash) {
        this.mDelegate = delegate;
        this.mNotifyOnCrash = notifyOnCrash;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(Thread thread, Throwable ex) {
        LOG.error("Uncaught exception", ex);
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        loggerContext.stop();
        if (this.mNotifyOnCrash) {
            showNotification(ex);
        }
        if (this.mDelegate != null) {
            this.mDelegate.uncaughtException(thread, ex);
        } else {
            System.exit(1);
        }
    }

    private void showNotification(Throwable e) {
        Context context = GBApplication.getContext();
        Intent shareIntent = new Intent();
        shareIntent.setAction("android.intent.action.SEND");
        shareIntent.putExtra("android.intent.extra.TEXT", Log.getStackTraceString(e));
        shareIntent.setType("text/plain");
        PendingIntent pendingShareIntent = PendingIntentUtils.getActivity(context, 0, Intent.createChooser(shareIntent, context.getString(C1661R.string.app_crash_share_stacktrace)), 134217728, false);
        NotificationCompat.Action shareAction = new NotificationCompat.Action.Builder(android.R.drawable.ic_menu_share, context.getString(C1661R.string.share), pendingShareIntent).build();
        Notification notification = new NotificationCompat.Builder(context, C2505GB.NOTIFICATION_CHANNEL_HIGH_PRIORITY_ID).setSmallIcon(C1661R.drawable.savera_img).setContentTitle(context.getString(C1661R.string.app_crash_notification_title, context.getString(C1661R.string.app_name))).setContentText(e.getLocalizedMessage()).setPriority(0).addAction(shareAction).build();
        C2505GB.notify(42, notification, context);
    }
}
