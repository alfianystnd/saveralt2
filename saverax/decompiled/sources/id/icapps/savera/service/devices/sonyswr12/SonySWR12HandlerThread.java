package id.icapps.savera.service.devices.sonyswr12;

import android.content.Context;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sonyswr12.SonySWR12SampleProvider;
import id.icapps.savera.entities.SonySWR12Sample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.ActivityBase;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.ActivitySleep;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.ActivityWithData;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventBase;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventCode;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventWithActivity;
import id.icapps.savera.service.devices.sonyswr12.entities.activity.EventWithValue;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class SonySWR12HandlerThread extends GBDeviceIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SonySWR12HandlerThread.class);

    public SonySWR12HandlerThread(GBDevice gbDevice, Context context) {
        super(gbDevice, context);
    }

    public void process(EventBase event) {
        if (event instanceof EventWithValue) {
            if (event.getCode() == EventCode.HEART_RATE) {
                processRealTimeHeartRate((EventWithValue) event);
            }
        } else if (event instanceof EventWithActivity) {
            processWithActivity((EventWithActivity) event);
        }
    }

    private void processRealTimeHeartRate(EventWithValue event) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
            Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
            SonySWR12SampleProvider provider = new SonySWR12SampleProvider(getDevice(), dbHandler.getDaoSession());
            int timestamp = getTimestamp();
            SonySWR12Sample sample = new SonySWR12Sample(timestamp, deviceId.longValue(), userId.longValue(), (int) event.value, -1, 0, 1);
            provider.addGBActivitySample(sample);
            GBApplication.releaseDB();
            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", timestamp);
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
        } catch (Exception e) {
            LOG.error(e.getMessage(), (Throwable) e);
        }
    }

    private int getTimestamp() {
        return (int) (System.currentTimeMillis() / 1000);
    }

    private void processWithActivity(EventWithActivity event) {
        List<ActivityBase> payloadList = event.activityList;
        for (ActivityBase activity : payloadList) {
            switch (activity.getType()) {
                case WALK:
                case RUN:
                    addActivity((ActivityWithData) activity);
                    break;
                case SLEEP:
                    addSleep((ActivitySleep) activity);
                    break;
            }
        }
    }

    private void addActivity(ActivityWithData activity) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
            Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
            SonySWR12SampleProvider provider = new SonySWR12SampleProvider(getDevice(), dbHandler.getDaoSession());
            SonySWR12Sample sample = new SonySWR12Sample(activity.getTimeStampSec(), deviceId.longValue(), userId.longValue(), -1, activity.data, 0, 1);
            provider.addGBActivitySample(sample);
            GBApplication.releaseDB();
        } catch (Exception e) {
            LOG.error(e.getMessage(), (Throwable) e);
        }
    }

    private void addSleep(ActivitySleep activity) {
        int kind;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
            Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
            SonySWR12SampleProvider provider = new SonySWR12SampleProvider(getDevice(), dbHandler.getDaoSession());
            switch (activity.sleepLevel) {
                case LIGHT:
                    kind = 1;
                    break;
                case DEEP:
                    kind = 2;
                    break;
                default:
                    kind = 0;
                    break;
            }
            if (kind == 1 || kind == 2) {
                SonySWR12Sample sample = new SonySWR12Sample(activity.getTimeStampSec(), deviceId.longValue(), userId.longValue(), -1, 0, 3, 1);
                provider.addGBActivitySample(sample);
                SonySWR12Sample sample2 = new SonySWR12Sample(activity.getTimeStampSec() + 2, deviceId.longValue(), userId.longValue(), -1, 0, kind, 1);
                provider.addGBActivitySample(sample2);
                SonySWR12Sample sample3 = new SonySWR12Sample((activity.getTimeStampSec() + (activity.durationMin * 60)) - 2, deviceId.longValue(), userId.longValue(), -1, 0, kind, 1);
                provider.addGBActivitySample(sample3);
                SonySWR12Sample sample4 = new SonySWR12Sample((activity.durationMin * 60) + activity.getTimeStampSec(), deviceId.longValue(), userId.longValue(), -1, 0, 3, 1);
                provider.addGBActivitySample(sample4);
            }
            GBApplication.releaseDB();
        } catch (Exception e) {
            LOG.error(e.getMessage(), (Throwable) e);
        }
    }
}
