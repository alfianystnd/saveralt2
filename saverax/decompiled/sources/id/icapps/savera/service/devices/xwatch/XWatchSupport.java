package id.icapps.savera.service.devices.xwatch;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.media.AudioManager;
import android.view.KeyEvent;
import com.denzcoskun.imageslider.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.xwatch.XWatchSampleProvider;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XWatchActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.miband.DeviceInfo;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class XWatchSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XWatchSupport.class);
    TransactionBuilder builder;
    private byte dayToFetch;
    long lastButtonTimestamp;
    private byte maxDayToFetch;
    private final GBDeviceEventVersionInfo versionCmd;

    public XWatchSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.builder = null;
        addSupportedService(XWatchService.UUID_SERVICE);
        addSupportedService(XWatchService.UUID_WRITE);
        addSupportedService(XWatchService.UUID_NOTIFY);
    }

    public static byte[] crcChecksum(byte[] data) {
        byte[] return_data = new byte[data.length + 1];
        byte checksum = 0;
        for (int i = 0; i < data.length; i++) {
            return_data[i] = data[i];
            checksum = (byte) (data[i] + checksum);
        }
        int i2 = return_data.length;
        return_data[i2 - 1] = checksum;
        return return_data;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        enableNotifications(builder).setDateTime(builder).setInitialized(builder);
        return builder;
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        for (int i = 0; i < 5; i++) {
            if (connect()) {
                return true;
            }
        }
        return false;
    }

    private XWatchSupport setDateTime(TransactionBuilder builder) {
        LOG.debug("Sending current date to the XWatch");
        BluetoothGattCharacteristic deviceData = getCharacteristic(XWatchService.UUID_WRITE);
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String y = time.substring(2, 4);
        String M = time.substring(4, 6);
        String d = time.substring(6, 8);
        String H = time.substring(8, 10);
        String m = time.substring(10, 12);
        String s = time.substring(12, 14);
        System.out.println(y + ":" + M + ":" + d + ":" + H + ":" + m + ":" + time.substring(12, 14));
        byte[] data = {1, (byte) Integer.parseInt(y, 16), (byte) Integer.parseInt(M, 16), (byte) Integer.parseInt(d, 16), (byte) Integer.parseInt(H, 16), (byte) Integer.parseInt(m, 16), (byte) Integer.parseInt(s, 16), 0, 0, 0, 0, 0, 0, 0, 0};
        builder.write(deviceData, crcChecksum(data));
        return this;
    }

    private XWatchSupport enableNotifications(TransactionBuilder builder) {
        LOG.debug("Enabling action button");
        BluetoothGattCharacteristic deviceInfo = getCharacteristic(XWatchService.UUID_NOTIFY);
        builder.notify(deviceInfo, true);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        try {
            TransactionBuilder builder = performInitialized("xwatch notification");
            BluetoothGattCharacteristic deviceData = getCharacteristic(XWatchService.UUID_WRITE);
            byte[] data = {77, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            builder.write(deviceData, crcChecksum(data));
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to send message notification on XWatch device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("Set date and time");
            setDateTime(builder);
            builder.queue(getQueue());
        } catch (IOException ex) {
            LOG.error("Unable to set time and date on XWatch device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            LOG.debug("Incoming call8");
            try {
                TransactionBuilder builder = performInitialized("callnotification");
                BluetoothGattCharacteristic deviceData = getCharacteristic(XWatchService.UUID_WRITE);
                byte[] data = {77, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
                builder.write(deviceData, crcChecksum(data));
                builder.queue(getQueue());
            } catch (IOException ex) {
                LOG.error("Unable to send call notification on XWatch device", (Throwable) ex);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int intensity) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            if (this.builder == null) {
                this.builder = performInitialized("fetchActivityData");
            }
            requestSummarizedData(this.builder);
            performConnected(this.builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        if (XWatchService.UUID_NOTIFY.equals(characteristicUUID)) {
            byte[] data = characteristic.getValue();
            if (data[0] == 70) {
                handleSummarizedData(characteristic.getValue());
            } else if (data[0] == 67) {
                handleDetailedData(characteristic.getValue());
            } else if (data[0] == 76) {
                handleButtonPressed(characteristic.getValue());
            } else if (data[0] == 1) {
                handleDeviceInfo(data, 0);
            } else {
                LOG.info("Handled characteristic with unknown data: " + characteristicUUID);
                logMessageContent(characteristic.getValue());
            }
        } else {
            LOG.info("Unhandled characteristic changed: " + characteristicUUID);
            logMessageContent(characteristic.getValue());
        }
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        return super.onCharacteristicWrite(gatt, characteristic, status);
    }

    public XWatchActivitySample createActivitySample(Device device, User user, int timestampInSeconds, SampleProvider provider) {
        XWatchActivitySample sample = new XWatchActivitySample();
        sample.setDevice(device);
        sample.setUser(user);
        sample.setTimestamp(timestampInSeconds);
        sample.setProvider(provider);
        return sample;
    }

    private void handleDeviceInfo(byte[] value, int status) {
        if (status == 0) {
            DeviceInfo mDeviceInfo = new DeviceInfo(value);
            LOG.warn("Device info: " + mDeviceInfo);
            this.versionCmd.hwVersion = BuildConfig.VERSION_NAME;
            this.versionCmd.fwVersion = BuildConfig.VERSION_NAME;
            handleGBDeviceEvent(this.versionCmd);
        }
    }

    private void handleSummarizedData(byte[] value) {
        if (value.length != 16) {
            LOG.warn("GOT UNEXPECTED SENSOR DATA WITH LENGTH: " + value.length);
            for (byte b : value) {
                LOG.warn("DATA: " + String.format("0x%4x", Byte.valueOf(b)));
            }
            return;
        }
        int daysIntPart = (value[1] & 255) << 24;
        int daysIntPart2 = (value[2] & 255) << 16;
        int daysIntTotal = daysIntPart + daysIntPart2;
        int daysIntPart3 = (value[3] & 255) << 8;
        int daysIntTotal2 = daysIntTotal + daysIntPart3;
        int daysIntPart4 = value[4] & 255;
        this.dayToFetch = (byte) 0;
        this.maxDayToFetch = (byte) Integer.bitCount(daysIntTotal2 + daysIntPart4);
        try {
            requestDetailedData(this.builder);
            performConnected(this.builder.getTransaction());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void handleDetailedData(byte[] value) {
        if (value.length != 16) {
            LOG.warn("GOT UNEXPECTED SENSOR DATA WITH LENGTH: " + value.length);
            for (byte b : value) {
                LOG.warn("DATA: " + String.format("0x%4x", Byte.valueOf(b)));
            }
            return;
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                XWatchSampleProvider provider = new XWatchSampleProvider(getDevice(), dbHandler.getDaoSession());
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                int timestampInSeconds = getTimestampFromData(value[2], value[3], value[4], value[5]);
                int category = ActivityKind.ACTIVITY.getCode();
                int intensity = ((value[8] & 255) << 8) + (value[7] & 255);
                int steps = (value[9] & 255) + ((value[10] & 255) << 8);
                XWatchActivitySample sample = createActivitySample(device, user, timestampInSeconds, provider);
                sample.setRawIntensity(intensity);
                sample.setSteps(steps);
                sample.setRawKind(category);
                if (LOG.isDebugEnabled()) {
                    LOG.debug("sample: " + sample);
                }
                provider.addGBActivitySample(sample);
                if (value[5] == 95) {
                    this.dayToFetch = (byte) (this.dayToFetch + 1);
                    if (this.dayToFetch <= this.maxDayToFetch) {
                        try {
                            this.builder = performInitialized("fetchActivityData");
                            requestDetailedData(this.builder);
                            this.builder.queue(getQueue());
                        } catch (IOException e) {
                            C2505GB.toast(getContext(), "Error fetching activity data: " + e.getLocalizedMessage(), 1, 3);
                        }
                    }
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), ex.getMessage(), 1, 3, ex);
        }
    }

    private void handleButtonPressed(byte[] value) {
        long currentTimestamp = System.currentTimeMillis();
        AudioManager audioManager = (AudioManager) getContext().getSystemService("audio");
        if (audioManager.isWiredHeadsetOn()) {
            if (currentTimestamp - this.lastButtonTimestamp < 1000) {
                if (audioManager.isMusicActive()) {
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(0, 87));
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(1, 87));
                } else {
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(0, 85));
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(1, 85));
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(0, 87));
                    audioManager.dispatchMediaKeyEvent(new KeyEvent(1, 87));
                }
            } else {
                audioManager.dispatchMediaKeyEvent(new KeyEvent(0, 85));
                audioManager.dispatchMediaKeyEvent(new KeyEvent(1, 85));
            }
        }
        this.lastButtonTimestamp = currentTimestamp;
    }

    private void requestSummarizedData(TransactionBuilder builder) {
        byte[] fetch = {XWatchService.COMMAND_ACTIVITY_TOTALS, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        builder.write(getCharacteristic(XWatchService.UUID_WRITE), crcChecksum(fetch));
    }

    private void requestDetailedData(TransactionBuilder builder) {
        byte[] fetch = {67, this.dayToFetch, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        builder.write(getCharacteristic(XWatchService.UUID_WRITE), crcChecksum(fetch));
    }

    private int getTimestampFromData(byte year, byte month, byte day, byte hoursminutes) {
        int yearInt = Integer.valueOf(String.format("%02x", Byte.valueOf(year)), 16).intValue();
        int monthInt = Integer.valueOf(String.format("%02x", Byte.valueOf(month)), 16).intValue();
        int dayInt = Integer.valueOf(String.format("%02x", Byte.valueOf(day)), 16).intValue();
        int hoursMinutesInt = Integer.valueOf(String.format("%02x", Byte.valueOf(hoursminutes)), 16).intValue();
        int minutes = hoursMinutesInt % 4;
        int hours = (hoursMinutesInt - minutes) / 4;
        GregorianCalendar cal = new GregorianCalendar(yearInt + ActivityUser.defaultUserCaloriesBurntGoal, monthInt - 1, dayInt, hours, minutes * 15);
        int timestamp = (int) (cal.getTimeInMillis() / 1000);
        return timestamp;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
