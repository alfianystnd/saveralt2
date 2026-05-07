package id.icapps.savera;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;
import id.icapps.savera.activities.ConfigureAlarms;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.WidgetPreferenceStorage;
import java.util.ArrayList;
import java.util.GregorianCalendar;

/* loaded from: classes3.dex */
public class SleepAlarmWidget extends AppWidgetProvider {
    public static final String ACTION_CLICK = "id.icapps.savera.SLEEP_ALARM_WIDGET_CLICK";

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), C1661R.layout.sleep_alarm_widget);
        Intent intent = new Intent(context, (Class<?>) SleepAlarmWidget.class);
        intent.setPackage(BuildConfig.APPLICATION_ID);
        intent.setAction(ACTION_CLICK);
        intent.putExtra("appWidgetId", appWidgetId);
        PendingIntent clickPI = PendingIntentUtils.getBroadcast(context, appWidgetId, intent, 134217728, false);
        views.setOnClickPendingIntent(C1661R.id.sleepalarmwidget_text, clickPI);
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onEnabled(Context context) {
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onDisabled(Context context) {
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        Bundle extras = intent.getExtras();
        int appWidgetId = -1;
        if (extras != null) {
            appWidgetId = extras.getInt("appWidgetId", 0);
        }
        if (ACTION_CLICK.equals(intent.getAction())) {
            int userSleepDuration = new ActivityUser().getSleepDurationGoal();
            GregorianCalendar calendar = new GregorianCalendar();
            if (userSleepDuration > 0) {
                calendar.add(11, userSleepDuration);
            } else {
                calendar.add(12, 1);
            }
            GBDevice deviceForWidget = new WidgetPreferenceStorage().getDeviceForWidget(appWidgetId);
            if (deviceForWidget == null || !deviceForWidget.isInitialized()) {
                int hours = C1661R.string.appwidget_not_connected;
                C2505GB.toast(context, context.getString(hours), 0, 2);
                return;
            }
            int hours2 = calendar.get(11);
            int minutes = calendar.get(12);
            C2505GB.toast(context, context.getString(C1661R.string.appwidget_setting_alarm, Integer.valueOf(hours2), Integer.valueOf(minutes)), 0, 1);
            Alarm alarm = AlarmUtils.createSingleShot(0, true, false, calendar);
            ArrayList<Alarm> alarms = new ArrayList<>(1);
            alarms.add(alarm);
            GBApplication.deviceService(deviceForWidget).onSetAlarms(alarms);
        }
    }

    private void setAlarmViaAlarmManager(Context packageContext, long triggerTime) {
        AlarmManager am = (AlarmManager) packageContext.getSystemService("alarm");
        Intent intent = new Intent(packageContext, (Class<?>) ConfigureAlarms.class);
        intent.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent pi = PendingIntentUtils.getBroadcast(packageContext, 0, intent, 268435456, false);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(triggerTime, pi), pi);
    }
}
