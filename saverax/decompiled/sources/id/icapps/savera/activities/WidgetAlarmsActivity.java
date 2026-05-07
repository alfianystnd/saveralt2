package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.GregorianCalendar;

/* loaded from: classes5.dex */
public class WidgetAlarmsActivity extends Activity implements View.OnClickListener {
    GBDevice deviceForWidget;
    TextView textView;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context appContext = getApplicationContext();
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            C2505GB.toast(this, "Error no device", 1, 3);
            return;
        }
        this.deviceForWidget = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
        if (appContext instanceof GBApplication) {
            if (this.deviceForWidget == null || !this.deviceForWidget.isInitialized()) {
                C2505GB.toast(this, getString(C1661R.string.not_connected), 1, 1);
                return;
            }
            setContentView(C1661R.layout.widget_alarms_activity_list);
            int userSleepDuration = new ActivityUser().getSleepDurationGoal();
            this.textView = (TextView) findViewById(C1661R.id.alarm5);
            if (userSleepDuration > 0) {
                Resources res = getResources();
                this.textView.setText(res.getQuantityString(C1661R.plurals.widget_alarm_target_hours, userSleepDuration, Integer.valueOf(userSleepDuration)));
            } else {
                this.textView.setVisibility(8);
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == C1661R.id.alarm1) {
            setAlarm(5);
        } else if (viewId == C1661R.id.alarm2) {
            setAlarm(10);
        } else if (viewId == C1661R.id.alarm3) {
            setAlarm(20);
        } else if (viewId == C1661R.id.alarm4) {
            setAlarm(60);
        } else if (viewId == C1661R.id.alarm5) {
            setAlarm(0);
        }
        new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.activities.WidgetAlarmsActivity.1
            @Override // java.lang.Runnable
            public void run() {
                WidgetAlarmsActivity.this.finish();
            }
        }, 150L);
    }

    public void setAlarm(int duration) {
        GregorianCalendar calendar = new GregorianCalendar();
        if (duration > 0) {
            calendar.add(12, duration);
        } else {
            int userSleepDuration = new ActivityUser().getSleepDurationGoal();
            if (userSleepDuration > 0) {
                calendar.add(11, userSleepDuration);
            } else {
                calendar.add(12, 1);
            }
        }
        if (this.deviceForWidget == null || !this.deviceForWidget.isInitialized()) {
            int hours = C1661R.string.appwidget_not_connected;
            C2505GB.toast(this, getString(hours), 1, 2);
            return;
        }
        int hours2 = calendar.get(11);
        int minutes = calendar.get(12);
        C2505GB.toast(this, getString(C1661R.string.appwidget_setting_alarm, new Object[]{Integer.valueOf(hours2), Integer.valueOf(minutes)}), 0, 1);
        Alarm alarm = AlarmUtils.createSingleShot(0, true, true, calendar);
        ArrayList<Alarm> alarms = new ArrayList<>(1);
        alarms.add(alarm);
        GBApplication.deviceService(this.deviceForWidget).onSetAlarms(alarms);
    }
}
