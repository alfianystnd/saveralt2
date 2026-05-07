package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.withingssteelhr.WithingsSteelHRSampleProvider;
import id.icapps.savera.entities.WithingsSteelHRActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.activity.SleepActivitySampleHelper;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.HeartRate;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.LiveHeartRate;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class HeartRateHandler extends AbstractResponseHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) HeartRateHandler.class);

    public HeartRateHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        if (response.getDataStructures().size() > 0) {
            handleHeartRateData(response.getDataStructures().get(0));
        }
    }

    private void handleHeartRateData(WithingsStructure structure) {
        int heartRate = 0;
        if (structure instanceof HeartRate) {
            heartRate = ((HeartRate) structure).getHeartrate();
        } else if (structure instanceof LiveHeartRate) {
            heartRate = ((LiveHeartRate) structure).getHeartrate();
        }
        if (heartRate > 0) {
            saveHeartRateData(heartRate);
        }
    }

    private void saveHeartRateData(int heartRate) {
        WithingsSteelHRActivitySample sample = new WithingsSteelHRActivitySample();
        sample.setTimestamp((int) (GregorianCalendar.getInstance().getTimeInMillis() / 1000));
        sample.setHeartRate(heartRate);
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(this.device, dbHandler.getDaoSession()).getId();
                WithingsSteelHRSampleProvider provider = new WithingsSteelHRSampleProvider(this.device, dbHandler.getDaoSession());
                sample.setDeviceId(deviceId.longValue());
                sample.setUserId(userId.longValue());
                WithingsSteelHRActivitySample sample2 = SleepActivitySampleHelper.mergeIfNecessary(provider, sample);
                provider.addGBActivitySample(sample2);
                Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, this.support.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample2);
                LocalBroadcastManager.getInstance(this.support.getContext()).sendBroadcast(intent);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            logger.warn("Error saving current heart rate: " + ex.getLocalizedMessage());
        }
    }
}
