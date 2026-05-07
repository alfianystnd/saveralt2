package id.icapps.savera.service.devices.jyou.p007y5;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.jyou.JYouConstants;
import id.icapps.savera.devices.jyou.JYouSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.JYouActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.jyou.JYouSupport;
import id.icapps.savera.service.devices.jyou.RealtimeSamplesSupport;
import java.nio.ByteBuffer;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class Y5Support extends JYouSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Y5Support.class);
    private RealtimeSamplesSupport realtimeSamplesSupport;

    public Y5Support() {
        super(LOG);
        addSupportedService(JYouConstants.UUID_SERVICE_JYOU);
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        switch (data[0]) {
            case -24:
                int heartRate = data[2];
                int bloodPressureHigh = data[3];
                int bloodPressureLow = data[4];
                byte b = data[5];
                byte b2 = data[6];
                LOG.info("RECEIVE_BLOOD_PRESSURE: Heart rate: " + heartRate + " Pressure high: " + bloodPressureHigh + " pressure low: " + bloodPressureLow);
                return true;
            case -20:
                return true;
            case -13:
                return true;
            case -10:
                byte b3 = data[7];
                int fwVerNum = data[4] & 255;
                this.versionCmd.fwVersion = (fwVerNum / 100) + "." + ((fwVerNum % 100) / 10) + "." + ((fwVerNum % 100) % 10);
                handleGBDeviceEvent(this.versionCmd);
                LOG.info("Firmware version is: " + this.versionCmd.fwVersion);
                return true;
            case -9:
                this.batteryCmd.level = data[8];
                handleGBDeviceEvent(this.batteryCmd);
                LOG.info("Battery level is: " + this.batteryCmd.level);
                return true;
            case DfuBaseService.PROGRESS_ABORTED /* -7 */:
                int steps = ByteBuffer.wrap(data, 5, 4).getInt();
                LOG.info("Number of walked steps: " + steps);
                handleRealtimeSteps(steps);
                return true;
            case -4:
                handleHeartrate(data[8]);
                return true;
            case 50:
                LOG.info("onCharacteristicChanged: " + ((int) data[0]));
                return true;
            default:
                LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + String.format("0x%1x ...", Byte.valueOf(data[0])));
                return true;
        }
    }

    private void handleRealtimeSteps(int value) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("realtime steps: " + value);
        }
        getRealtimeSamplesSupport().setSteps(value);
    }

    private void handleHeartrate(int value) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("heart rate: " + value);
        }
        RealtimeSamplesSupport realtimeSamplesSupport = getRealtimeSamplesSupport();
        realtimeSamplesSupport.setHeartrateBpm(value);
        if (!realtimeSamplesSupport.isRunning()) {
            realtimeSamplesSupport.triggerCurrentSample();
        }
    }

    public JYouActivitySample createActivitySample(Device device, User user, int timestampInSeconds, SampleProvider provider) {
        JYouActivitySample sample = new JYouActivitySample();
        sample.setDevice(device);
        sample.setUser(user);
        sample.setTimestamp(timestampInSeconds);
        sample.setProvider(provider);
        return sample;
    }

    private void enableRealtimeSamplesTimer(boolean enable) {
        if (enable) {
            getRealtimeSamplesSupport().start();
        } else if (this.realtimeSamplesSupport != null) {
            this.realtimeSamplesSupport.stop();
        }
    }

    private RealtimeSamplesSupport getRealtimeSamplesSupport() {
        if (this.realtimeSamplesSupport == null) {
            this.realtimeSamplesSupport = new RealtimeSamplesSupport(1000L, 1000L) { // from class: id.icapps.savera.service.devices.jyou.y5.Y5Support.1
                @Override // id.icapps.savera.service.devices.jyou.RealtimeSamplesSupport
                public void doCurrentSample() {
                    try {
                        DBHandler handler = GBApplication.acquireDB();
                        try {
                            DaoSession session = handler.getDaoSession();
                            int ts = (int) (System.currentTimeMillis() / 1000);
                            JYouSampleProvider provider = new JYouSampleProvider(Y5Support.this.gbDevice, session);
                            JYouActivitySample sample = Y5Support.this.createActivitySample(DBHelper.getDevice(Y5Support.this.getDevice(), session), DBHelper.getUser(session), ts, provider);
                            sample.setHeartRate(getHeartrateBpm());
                            sample.setRawIntensity(-1);
                            sample.setRawKind(-1);
                            provider.addGBActivitySample(sample);
                            sample.setSteps(getSteps());
                            if (this.steps > 1) {
                                Y5Support.LOG.debug("Have steps: " + getSteps());
                            }
                            if (Y5Support.LOG.isDebugEnabled()) {
                                Y5Support.LOG.debug("realtime sample: " + sample);
                            }
                            Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, Y5Support.this.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                            LocalBroadcastManager.getInstance(Y5Support.this.getContext()).sendBroadcast(intent);
                            if (handler != null) {
                                handler.close();
                            }
                        } finally {
                        }
                    } catch (Exception e) {
                        Y5Support.LOG.warn("Unable to acquire db for saving realtime samples", (Throwable) e);
                    }
                }
            };
        }
        return this.realtimeSamplesSupport;
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport
    protected void syncSettings(TransactionBuilder builder) {
        syncDateAndTime(builder);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LOG.info("Dispose");
        super.dispose();
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 56, 0, 0));
            performConnected(builder.getTransaction());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("RealTimeHeartMeasurement");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 13, 0, enable ? 1 : 0));
            performConnected(builder.getTransaction());
            enableRealtimeSamplesTimer(enable);
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }
}
