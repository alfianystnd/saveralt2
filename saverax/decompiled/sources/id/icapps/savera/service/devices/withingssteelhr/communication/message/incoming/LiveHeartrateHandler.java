package id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming;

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
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.LiveHeartRate;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class LiveHeartrateHandler implements IncomingMessageHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) LiveHeartrateHandler.class);
    private final WithingsSteelHRDeviceSupport support;

    public LiveHeartrateHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler
    public void handleMessage(Message message) {
        List<WithingsStructure> data = message.getDataStructures();
        if (data == null || data.isEmpty()) {
            return;
        }
        WithingsStructure structure = data.get(0);
        int heartRate = 0;
        if (structure instanceof LiveHeartRate) {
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
                Long deviceId = DBHelper.getDevice(this.support.getDevice(), dbHandler.getDaoSession()).getId();
                WithingsSteelHRSampleProvider provider = new WithingsSteelHRSampleProvider(this.support.getDevice(), dbHandler.getDaoSession());
                sample.setDeviceId(deviceId.longValue());
                sample.setUserId(userId.longValue());
                sample = SleepActivitySampleHelper.mergeIfNecessary(provider, sample);
                provider.addGBActivitySample(sample);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            logger.warn("Error saving current heart rate: " + ex.getLocalizedMessage());
        }
        Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, this.support.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
        LocalBroadcastManager.getInstance(this.support.getContext()).sendBroadcast(intent);
    }
}
