package id.icapps.savera.service.devices.hplus;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.hplus.HPlusCoordinator;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HPlusSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HPlusSupport.class);
    private final GBDeviceEventBatteryInfo batteryCmd;
    public BluetoothGattCharacteristic ctrlCharacteristic;
    private DeviceType deviceType;
    public BluetoothGattCharacteristic measureCharacteristic;
    private HPlusHandlerThread syncHelper;

    public HPlusSupport(DeviceType type) {
        super(LOG);
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.ctrlCharacteristic = null;
        this.measureCharacteristic = null;
        this.deviceType = DeviceType.UNKNOWN;
        LOG.info("HPlusSupport Instance Created");
        this.deviceType = type;
        addSupportedService(HPlusConstants.UUID_SERVICE_HP);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LOG.info("Dispose");
        close();
        super.dispose();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.measureCharacteristic = getCharacteristic(HPlusConstants.UUID_CHARACTERISTIC_MEASURE);
        this.ctrlCharacteristic = getCharacteristic(HPlusConstants.UUID_CHARACTERISTIC_CONTROL);
        builder.notify(getCharacteristic(HPlusConstants.UUID_CHARACTERISTIC_MEASURE), true);
        builder.setCallback(this);
        builder.notify(this.measureCharacteristic, true);
        sendUserInfo(builder);
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        if (this.syncHelper == null) {
            this.syncHelper = new HPlusHandlerThread(getDevice(), getContext(), this);
            this.syncHelper.start();
        }
        this.syncHelper.sync();
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        requestDeviceInfo(builder);
        LOG.info("Initialization Done");
        return builder;
    }

    private HPlusSupport sendUserInfo(TransactionBuilder builder) {
        builder.write(this.ctrlCharacteristic, HPlusConstants.CMD_SET_PREF_START);
        builder.write(this.ctrlCharacteristic, HPlusConstants.CMD_SET_PREF_START1);
        syncPreferences(builder);
        builder.write(this.ctrlCharacteristic, new byte[]{79});
        return this;
    }

    private HPlusSupport syncPreferences(TransactionBuilder transaction) {
        if (this.deviceType == DeviceType.HPLUS || this.deviceType == DeviceType.EXRIZUK8) {
            setSIT(transaction);
        }
        setCurrentDate(transaction);
        setCurrentTime(transaction);
        setDayOfWeek(transaction);
        setTimeMode(transaction);
        setGender(transaction);
        setAge(transaction);
        setWeight(transaction);
        setHeight(transaction);
        setGoal(transaction);
        setLanguage(transaction);
        setScreenTime(transaction);
        setUnit(transaction);
        setAllDayHeart(transaction);
        return this;
    }

    private HPlusSupport setLanguage(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getLanguage(getDevice().getAddress());
        transaction.write(this.ctrlCharacteristic, new byte[]{34, value});
        return this;
    }

    public byte getTimeMode() {
        if (DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H.equals(getDevicePrefs().getTimeFormat())) {
            return (byte) 1;
        }
        return (byte) 0;
    }

    private HPlusSupport setTimeMode(TransactionBuilder transaction) {
        transaction.write(this.ctrlCharacteristic, new byte[]{71, getTimeMode()});
        return this;
    }

    private HPlusSupport setUnit(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getUnit(getDevice().getAddress());
        transaction.write(this.ctrlCharacteristic, new byte[]{HPlusConstants.CMD_SET_UNITS, value});
        return this;
    }

    private HPlusSupport setCurrentDate(TransactionBuilder transaction) {
        Calendar c = GregorianCalendar.getInstance();
        int year = c.get(1);
        int month = c.get(2);
        int day = c.get(5);
        transaction.write(this.ctrlCharacteristic, new byte[]{8, (byte) ((year / 256) & 255), (byte) (year % 256), (byte) (month + 1), (byte) day});
        return this;
    }

    private HPlusSupport setCurrentTime(TransactionBuilder transaction) {
        Calendar c = GregorianCalendar.getInstance();
        transaction.write(this.ctrlCharacteristic, new byte[]{9, (byte) c.get(11), (byte) c.get(12), (byte) c.get(13)});
        return this;
    }

    private HPlusSupport setDayOfWeek(TransactionBuilder transaction) {
        Calendar c = GregorianCalendar.getInstance();
        transaction.write(this.ctrlCharacteristic, new byte[]{42, (byte) (c.get(7) - 1)});
        return this;
    }

    private HPlusSupport setSIT(TransactionBuilder transaction) {
        if (this.deviceType == DeviceType.MAKIBESF68) {
            return this;
        }
        int startTime = HPlusCoordinator.getSITStartTime(getDevice().getAddress());
        int endTime = HPlusCoordinator.getSITEndTime(getDevice().getAddress());
        Calendar now = GregorianCalendar.getInstance();
        transaction.write(this.ctrlCharacteristic, new byte[]{81, (byte) ((startTime / 256) & 255), (byte) (startTime % 256), (byte) ((endTime / 256) & 255), (byte) (endTime % 256), 0, 0, (byte) ((now.get(1) / 256) & 255), (byte) (now.get(1) % 256), (byte) (now.get(2) + 1), (byte) now.get(5), (byte) now.get(11), (byte) now.get(12), (byte) now.get(13), 0, 0, 0, 0});
        return this;
    }

    private HPlusSupport setWeight(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getUserWeight();
        transaction.write(this.ctrlCharacteristic, new byte[]{5, value});
        return this;
    }

    private HPlusSupport setHeight(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getUserHeight();
        transaction.write(this.ctrlCharacteristic, new byte[]{4, value});
        return this;
    }

    private HPlusSupport setAge(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getUserAge();
        transaction.write(this.ctrlCharacteristic, new byte[]{44, value});
        return this;
    }

    private HPlusSupport setGender(TransactionBuilder transaction) {
        byte value = HPlusCoordinator.getUserGender();
        transaction.write(this.ctrlCharacteristic, new byte[]{HPlusConstants.CMD_SET_GENDER, value});
        return this;
    }

    private HPlusSupport setGoal(TransactionBuilder transaction) {
        int value = HPlusCoordinator.getGoal();
        transaction.write(this.ctrlCharacteristic, new byte[]{38, (byte) ((value / 256) & 255), (byte) (value % 256)});
        return this;
    }

    public byte getScreenTime() {
        return (byte) (getDevicePrefs().getInt(HPlusConstants.PREF_HPLUS_SCREENTIME, 5) & 255);
    }

    private HPlusSupport setScreenTime(TransactionBuilder transaction) {
        transaction.write(this.ctrlCharacteristic, new byte[]{11, getScreenTime()});
        return this;
    }

    public byte getAllDayHR() {
        boolean value = getDevicePrefs().getBoolean(HPlusConstants.PREF_HPLUS_ALLDAYHR, true);
        if (value) {
            return (byte) 10;
        }
        return (byte) -1;
    }

    private HPlusSupport setAllDayHeart(TransactionBuilder transaction) {
        transaction.write(this.ctrlCharacteristic, new byte[]{HPlusConstants.CMD_SET_ALLDAY_HRM, getAllDayHR()});
        return this;
    }

    private HPlusSupport setAlarm(TransactionBuilder transaction, Calendar t) {
        byte hour = -1;
        byte minute = -1;
        if (t != null) {
            hour = (byte) t.get(11);
            minute = (byte) t.get(12);
        }
        transaction.write(this.ctrlCharacteristic, new byte[]{12, hour, minute});
        return this;
    }

    private HPlusSupport setFindMe(TransactionBuilder transaction, boolean state) {
        byte[] msg = new byte[2];
        msg[0] = 10;
        if (state) {
            msg[1] = 1;
        } else {
            msg[1] = 2;
        }
        transaction.write(this.ctrlCharacteristic, msg);
        return this;
    }

    private HPlusSupport requestDeviceInfo(TransactionBuilder builder) {
        builder.write(this.ctrlCharacteristic, new byte[]{36});
        builder.write(this.ctrlCharacteristic, new byte[]{23});
        return this;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    private void handleDeviceInfo(DeviceInfo info) {
        LOG.warn("Device info: " + info);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        showText(notificationSpec.title, notificationSpec.body);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("time");
            setCurrentDate(builder);
            setCurrentTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            TransactionBuilder builder = performInitialized("alarm");
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                if (alarm.getEnabled() && !alarm.getSmartWakeup()) {
                    Calendar t = AlarmUtils.toCalendar(alarm);
                    setAlarm(builder, t);
                    builder.queue(getQueue());
                    C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_ok), 0, 1);
                    return;
                }
            }
            setAlarm(builder, null);
            builder.queue(getQueue());
            C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_all_alarms_disabled), 0, 1);
        } catch (Exception e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                showIncomingCall(callSpec.name, callSpec.number);
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        LOG.info("Canned Messages: " + cannedMessagesSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        onEnableRealtimeHeartRateMeasurement(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if (this.syncHelper == null) {
            this.syncHelper = new HPlusHandlerThread(this.gbDevice, getContext(), this);
            this.syncHelper.start();
        }
        this.syncHelper.sync();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        try {
            getQueue().clear();
            TransactionBuilder builder = performInitialized("Shutdown");
            builder.write(this.ctrlCharacteristic, new byte[]{91, 90});
            builder.queue(getQueue());
        } catch (Exception e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        getQueue().clear();
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            builder.write(this.ctrlCharacteristic, new byte[]{50, 11});
            builder.queue(getQueue());
        } catch (Exception e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        byte state;
        try {
            TransactionBuilder builder = performInitialized("realTimeHeartMeasurement");
            if (enable) {
                state = 10;
            } else {
                state = -1;
            }
            builder.write(this.ctrlCharacteristic, new byte[]{HPlusConstants.CMD_SET_ALLDAY_HRM, state});
            builder.queue(getQueue());
        } catch (Exception e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        try {
            TransactionBuilder builder = performInitialized("findMe");
            setFindMe(builder, start);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error toggling Find Me: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int intensity) {
        try {
            TransactionBuilder builder = performInitialized("vibration");
            byte[] msg = new byte[15];
            msg[0] = 35;
            for (int i = 0; i < msg.length - 1; i++) {
                msg[i + 1] = (byte) GBApplication.DATABASE_NAME.charAt(i);
            }
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error setting Vibration: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        onEnableRealtimeHeartRateMeasurement(enable);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            TransactionBuilder builder = performInitialized("Sending configuration for option: " + config);
            switch (config.hashCode()) {
                case -820369390:
                    if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    setUnit(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        LOG.info("Test New Function");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        TransactionBuilder builder;
        int windSpeed;
        int altitude;
        int weatherCode;
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        try {
            builder = performInitialized("sendWeather");
            windSpeed = (int) weatherSpec.windSpeed;
            CurrentPosition currentPosition = new CurrentPosition();
            altitude = 0;
            if (currentPosition.getLastKnownLocation() != null) {
                try {
                    altitude = (int) currentPosition.getLastKnownLocation().getAltitude();
                } catch (IOException e) {
                    e = e;
                    C2505GB.toast(getContext(), "Error toggling Send Weather: " + e.getLocalizedMessage(), 1, 3);
                }
            }
            weatherCode = HPlusWeatherCode.mapOpenWeatherConditionToHPlusCondition(weatherSpec.currentConditionCode);
            LOG.info("[WEATHER] currentConditionCode={} altitude={} temp={}", Integer.valueOf(weatherCode), Integer.valueOf(altitude), Integer.valueOf(weatherSpec.currentTemp));
        } catch (IOException e2) {
            e = e2;
        }
        try {
            byte[] weatherInfo = {HPlusConstants.CMD_SET_WEATHER_STATE, (byte) ((weatherCode >> 8) & 255), (byte) (weatherCode & 255), (byte) weatherSpec.windDirection, 0, (byte) ((windSpeed >> 8) & 255), (byte) (windSpeed & 255), (byte) (weatherSpec.currentTemp - 17), (byte) (weatherSpec.todayMaxTemp - 17), (byte) (weatherSpec.todayMinTemp - 17), 0, 0, 0, 0, 0, (byte) (altitude & 255), (byte) ((altitude >> 8) & 255), (byte) ((altitude >> 16) & 255), (byte) ((altitude >> 24) & 255), 0};
            builder.write(this.ctrlCharacteristic, weatherInfo);
            builder.queue(getQueue());
        } catch (IOException e3) {
            e = e3;
            C2505GB.toast(getContext(), "Error toggling Send Weather: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    public void setUnicodeSupport(boolean support) {
        HPlusCoordinator.setUnicodeSupport(this.gbDevice.getAddress(), support);
    }

    private void showIncomingCall(String name, String rawNumber) {
        try {
            TransactionBuilder builder = performInitialized("incomingCall");
            builder.write(this.ctrlCharacteristic, new byte[]{65, 1});
            builder.write(this.ctrlCharacteristic, new byte[]{6, -86});
            builder.write(this.ctrlCharacteristic, new byte[]{6, -86});
            byte space = encodeStringToDevice(StringUtils.SPACE)[0];
            if (name != null) {
                byte[] msg = new byte[13];
                for (int i = 0; i < msg.length; i++) {
                    msg[i] = space;
                }
                byte[] nameBytes = encodeStringToDevice(name);
                for (int i2 = 0; i2 < nameBytes.length && i2 < msg.length - 1; i2++) {
                    msg[i2 + 1] = nameBytes[i2];
                }
                msg[0] = 63;
                builder.write(this.ctrlCharacteristic, msg);
                msg[0] = 62;
                builder.write(this.ctrlCharacteristic, msg);
            }
            if (rawNumber != null) {
                StringBuilder number = new StringBuilder();
                for (char c : rawNumber.toCharArray()) {
                    if (Character.isDigit(c)) {
                        number.append(c);
                    }
                }
                byte[] msg2 = new byte[13];
                for (int i3 = 0; i3 < msg2.length; i3++) {
                    msg2[i3] = space;
                }
                for (int i4 = 0; i4 < number.length() && i4 < msg2.length - 1; i4++) {
                    msg2[i4 + 1] = (byte) number.charAt(i4);
                }
                msg2[0] = 35;
                builder.wait(200);
                builder.write(this.ctrlCharacteristic, msg2);
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error showing incoming call: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void showText(String title, String body) {
        try {
            TransactionBuilder builder = performInitialized("notification");
            String message = "";
            if (title != null && title.length() > 0) {
                message = "" + title + " : ";
            }
            if (body != null) {
                message = message + body;
            }
            byte[] messageBytes = encodeStringToDevice(message);
            int length = messageBytes.length / 17;
            int linesNumbers = HPlusCoordinator.getNotificationLinesNumber(this.gbDevice.getAddress());
            int length2 = length > linesNumbers ? linesNumbers : length;
            LOG.info("msglength:" + messageBytes.length + " length:" + length2 + " linesNumbers:" + linesNumbers);
            if (HPlusCoordinator.getDisplayIncomingMessageIcon(this.gbDevice.getAddress())) {
                builder.write(this.ctrlCharacteristic, new byte[]{7, -86});
            }
            int remaining = Math.min(255, messageBytes.length % 17 > 0 ? length2 + 1 : length2);
            byte[] msgSpace = new byte[20];
            Arrays.fill(msgSpace, encodeStringToDevice(StringUtils.SPACE)[0]);
            msgSpace[0] = 67;
            msgSpace[1] = (byte) remaining;
            int message_index = 0;
            int i = 3;
            byte[] msg = (byte[]) msgSpace.clone();
            for (byte b : messageBytes) {
                int i2 = i + 1;
                msg[i] = b;
                if (i2 != msg.length) {
                    i = i2;
                } else {
                    message_index++;
                    msg[2] = (byte) message_index;
                    builder.write(this.ctrlCharacteristic, msg);
                    msg = (byte[]) msgSpace.clone();
                    if (message_index >= remaining) {
                        break;
                    } else {
                        i = 3;
                    }
                }
            }
            msg[2] = (byte) remaining;
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error showing device Notification: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void close() {
        if (this.syncHelper != null) {
            this.syncHelper.quit();
            this.syncHelper.interrupt();
            this.syncHelper = null;
        }
    }

    private byte[] encodeStringToDevice(String s) {
        byte[] cs;
        List<Byte> outBytes = new ArrayList<>();
        boolean unicode = HPlusCoordinator.getUnicodeSupport(this.gbDevice.getAddress());
        LOG.info("Encode String: Unicode=" + unicode);
        if (unicode) {
            try {
                return s.getBytes("Unicode");
            } catch (UnsupportedEncodingException e) {
                LOG.error("Could not convert String to Bytes: " + e.getMessage());
                return s.getBytes();
            }
        }
        for (int i = 0; i < s.length(); i++) {
            Character c = Character.valueOf(s.charAt(i));
            if (HPlusConstants.transliterateMap.containsKey(c)) {
                cs = HPlusConstants.transliterateMap.get(c);
            } else {
                try {
                    cs = c.toString().getBytes("GB2312");
                } catch (UnsupportedEncodingException e2) {
                    byte[] cs2 = c.toString().getBytes();
                    LOG.error("Could not convert String to Bytes: " + e2.getMessage());
                    cs = cs2;
                }
            }
            for (byte b : cs) {
                outBytes.add(Byte.valueOf(b));
            }
        }
        return ArrayUtils.toPrimitive((Byte[]) outBytes.toArray(new Byte[0]));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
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
            case 24:
            case 46:
                return this.syncHelper.processVersion(data);
            case 26:
                return this.syncHelper.processIncomingSleepData(data);
            case 51:
                boolean result = this.syncHelper.processRealtimeStats(data, HPlusCoordinator.getUserAge());
                if (result) {
                    processExtraInfo(data);
                }
                return result;
            case 54:
                return this.syncHelper.processDaySummary(data);
            case 56:
            case PebbleIconID.NO_EVENTS /* 57 */:
                return this.syncHelper.processIncomingDaySlotData(data, HPlusCoordinator.getUserAge());
            case PebbleIconID.NOTIFICATION_HIPCHAT /* 77 */:
                return true;
            default:
                LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + Arrays.toString(data));
                return true;
        }
    }

    private void processExtraInfo(byte[] data) {
        try {
            HPlusDataRecordRealtime record = new HPlusDataRecordRealtime(data, HPlusCoordinator.getUserAge());
            handleBatteryInfo(record.battery);
            String DEVINFO_STEP = getContext().getString(C1661R.string.chart_steps) + ": ";
            String DEVINFO_DISTANCE = getContext().getString(C1661R.string.distance) + ": ";
            String DEVINFO_CALORY = getContext().getString(C1661R.string.calories) + ": ";
            String DEVINFO_HEART = getContext().getString(C1661R.string.charts_legend_heartrate) + ": ";
            String info = "";
            if (record.steps > 0) {
                info = info + DEVINFO_STEP + String.valueOf(record.steps) + "   ";
            }
            if (record.distance > 0) {
                info = info + DEVINFO_DISTANCE + String.valueOf(record.distance) + "   ";
            }
            if (record.calories > 0) {
                info = info + DEVINFO_CALORY + String.valueOf(record.calories) + "   ";
            }
            if (record.heartRate > 0) {
                info = info + DEVINFO_HEART + String.valueOf(record.heartRate) + "   ";
            }
            if (!info.equals("")) {
                getDevice().addDeviceInfo(new GenericItem("", info));
            }
        } catch (IllegalArgumentException e) {
            LOG.info(e.getMessage());
        }
    }

    private void handleBatteryInfo(byte data) {
        if (this.batteryCmd.level != data) {
            this.batteryCmd.level = data;
            handleGBDeviceEvent(this.batteryCmd);
        }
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
