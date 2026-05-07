package id.icapps.savera;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.RemoteViews;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.WidgetAlarmsActivity;
import id.icapps.savera.activities.charts.ActivityChartsActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.WidgetPreferenceStorage;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class Widget extends AppWidgetProvider {
    public static final String APPWIDGET_DELETED = "android.appwidget.action.APPWIDGET_DELETED";
    public static final String WIDGET_CLICK = "id.icapps.savera.WidgetClick";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Widget.class);
    static BroadcastReceiver broadcastReceiver = null;

    private DailyTotals getSteps(GBDevice gbDevice) {
        Context context = GBApplication.getContext();
        Calendar day = GregorianCalendar.getInstance();
        if (!(context instanceof GBApplication)) {
            return new DailyTotals();
        }
        return DailyTotals.getDailyTotalsForDevice(gbDevice, day);
    }

    private String getHM(long value) {
        return DateTimeUtils.formatDurationHoursMinutes(value, TimeUnit.MINUTES);
    }

    private void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        char c;
        GBDevice deviceForWidget = new WidgetPreferenceStorage().getDeviceForWidget(appWidgetId);
        if (deviceForWidget == null) {
            LOG.debug("Widget: no device, bailing out");
            return;
        }
        RemoteViews views = new RemoteViews(context.getPackageName(), C1661R.layout.widget);
        Intent intent = new Intent(context, (Class<?>) Widget.class);
        intent.setPackage(BuildConfig.APPLICATION_ID);
        intent.setAction(WIDGET_CLICK);
        intent.putExtra("appWidgetId", appWidgetId);
        PendingIntent refreshDataIntent = PendingIntentUtils.getBroadcast(context, appWidgetId, intent, 134217728, false);
        views.setOnClickPendingIntent(C1661R.id.todaywidget_header_container, refreshDataIntent);
        Intent startMainIntent = new Intent(context, (Class<?>) ControlCenterv2.class);
        startMainIntent.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent startMainPIntent = PendingIntentUtils.getActivity(context, 0, startMainIntent, 0, false);
        views.setOnClickPendingIntent(C1661R.id.todaywidget_header_icon, startMainPIntent);
        Intent startAlarmListIntent = new Intent(context, (Class<?>) WidgetAlarmsActivity.class);
        startAlarmListIntent.setPackage(BuildConfig.APPLICATION_ID);
        startAlarmListIntent.putExtra(GBDevice.EXTRA_DEVICE, deviceForWidget);
        PendingIntent startAlarmListPIntent = PendingIntentUtils.getActivity(context, appWidgetId, startAlarmListIntent, 134217728, false);
        views.setOnClickPendingIntent(C1661R.id.todaywidget_header_alarm_icon, startAlarmListPIntent);
        Intent startChartsIntent = new Intent(context, (Class<?>) ActivityChartsActivity.class);
        startChartsIntent.setPackage(BuildConfig.APPLICATION_ID);
        startChartsIntent.putExtra(GBDevice.EXTRA_DEVICE, deviceForWidget);
        PendingIntent startChartsPIntent = PendingIntentUtils.getActivity(context, appWidgetId, startChartsIntent, 268435456, false);
        views.setOnClickPendingIntent(C1661R.id.todaywidget_bottom_layout, startChartsPIntent);
        DailyTotals dailyTotals = getSteps(deviceForWidget);
        int steps = (int) dailyTotals.getSteps();
        int sleep = (int) dailyTotals.getSleep();
        int distanceCm = (int) dailyTotals.getDistance();
        ActivityUser activityUser = new ActivityUser();
        int stepGoal = activityUser.getStepsGoal();
        int sleepGoal = activityUser.getSleepDurationGoal();
        int sleepGoalMinutes = sleepGoal * 60;
        int distanceGoal = activityUser.getDistanceGoalMeters() * 100;
        int stepLength = activityUser.getStepLengthCm();
        double distanceMeters = (distanceCm > 0 ? distanceCm : steps * stepLength) * 0.01d;
        String distanceFormatted = FormatUtils.getFormattedDistanceLabel(distanceMeters);
        if (sleep < 1) {
            views.setViewVisibility(C1661R.id.todaywidget_sleep_layout, 8);
            c = 0;
        } else {
            c = 0;
            views.setViewVisibility(C1661R.id.todaywidget_sleep_layout, 0);
        }
        int i = C1661R.id.todaywidget_steps;
        Object[] objArr = new Object[1];
        objArr[c] = Integer.valueOf(steps);
        views.setTextViewText(i, String.format("%1s", objArr));
        views.setTextViewText(C1661R.id.todaywidget_sleep, String.format("%1s", getHM(sleep)));
        views.setTextViewText(C1661R.id.todaywidget_distance, distanceFormatted);
        views.setProgressBar(C1661R.id.todaywidget_steps_progress, stepGoal, steps, false);
        views.setProgressBar(C1661R.id.todaywidget_sleep_progress, sleepGoalMinutes, sleep, false);
        views.setProgressBar(C1661R.id.todaywidget_distance_progress, distanceGoal, steps * stepLength, false);
        views.setViewVisibility(C1661R.id.todaywidget_battery_icon, 8);
        if (deviceForWidget != null) {
            String status = String.format("%1s", deviceForWidget.getStateString(context));
            if (deviceForWidget.isConnected() && deviceForWidget.getBatteryLevel() > 1) {
                views.setViewVisibility(C1661R.id.todaywidget_battery_icon, 0);
                status = String.format("%1s%%", Integer.valueOf(deviceForWidget.getBatteryLevel()));
            }
            String deviceName = deviceForWidget.getAlias() != null ? deviceForWidget.getAlias() : deviceForWidget.getName();
            views.setTextViewText(C1661R.id.todaywidget_device_status, status);
            views.setTextViewText(C1661R.id.todaywidget_device_name, deviceName);
        }
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    public void refreshData(int appWidgetId) {
        Context context = GBApplication.getContext();
        GBDevice deviceForWidget = new WidgetPreferenceStorage().getDeviceForWidget(appWidgetId);
        if (deviceForWidget == null || !deviceForWidget.isInitialized()) {
            C2505GB.toast(context, context.getString(C1661R.string.device_not_connected), 0, 3);
            GBApplication.deviceService(deviceForWidget).connect();
            C2505GB.toast(context, context.getString(C1661R.string.connecting), 0, 1);
        } else {
            C2505GB.toast(context, context.getString(C1661R.string.busy_task_fetch_activity_data), 0, 1);
            GBApplication.deviceService(deviceForWidget).onFetchRecordedData(1);
        }
    }

    public void updateWidget() {
        Context context = GBApplication.getContext();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        ComponentName thisAppWidget = new ComponentName(context.getPackageName(), Widget.class.getName());
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(thisAppWidget);
        onUpdate(context, appWidgetManager, appWidgetIds);
    }

    public void removeWidget(Context context, int appWidgetId) {
        WidgetPreferenceStorage widgetPreferenceStorage = new WidgetPreferenceStorage();
        widgetPreferenceStorage.removeWidgetById(context, appWidgetId);
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onEnabled(Context context) {
        if (broadcastReceiver == null) {
            LOG.debug("gbwidget BROADCAST receiver initialized.");
            broadcastReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.Widget.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context2, Intent intent) {
                    Widget.LOG.debug("gbwidget BROADCAST, action" + intent.getAction());
                    Widget.this.updateWidget();
                }
            };
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(GBApplication.ACTION_NEW_DATA);
            intentFilter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
            LocalBroadcastManager.getInstance(context).registerReceiver(broadcastReceiver, intentFilter);
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onDisabled(Context context) {
        if (broadcastReceiver != null) {
            AndroidUtils.safeUnregisterBroadcastReceiver(context, broadcastReceiver);
            broadcastReceiver = null;
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        LOG.debug("gbwidget LOCAL onReceive, action: " + intent.getAction() + intent);
        Bundle extras = intent.getExtras();
        int appWidgetId = 0;
        if (extras != null) {
            appWidgetId = extras.getInt("appWidgetId", 0);
        }
        if (WIDGET_CLICK.equals(intent.getAction())) {
            if (broadcastReceiver == null) {
                onEnabled(context);
            }
            refreshData(appWidgetId);
        } else if (APPWIDGET_DELETED.equals(intent.getAction())) {
            onDisabled(context);
            removeWidget(context, appWidgetId);
        }
    }
}
