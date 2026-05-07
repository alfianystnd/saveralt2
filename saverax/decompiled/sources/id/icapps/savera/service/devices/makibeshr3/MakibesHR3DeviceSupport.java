package id.icapps.savera.service.devices.makibeshr3;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.CountDownTimer;
import android.os.Handler;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Coordinator;
import id.icapps.savera.devices.makibeshr3.MakibesHR3SampleProvider;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.MakibesHR3ActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class MakibesHR3DeviceSupport extends AbstractBTLEDeviceSupport implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MakibesHR3DeviceSupport.class);
    private BluetoothGattCharacteristic mControlCharacteristic;
    private final CountDownTimer mFetchCountDown;
    private final Handler mFindPhoneHandler;
    private BluetoothGattCharacteristic mReportCharacteristic;

    public MakibesHR3DeviceSupport() {
        super(LOG);
        this.mFetchCountDown = new CountDownTimer(2000L, 2000L) { // from class: id.icapps.savera.service.devices.makibeshr3.MakibesHR3DeviceSupport.1
            @Override // android.os.CountDownTimer
            public void onTick(long millisUntilFinished) {
            }

            @Override // android.os.CountDownTimer
            public void onFinish() {
                MakibesHR3DeviceSupport.LOG.debug("download finished");
                C2505GB.updateTransferNotification(null, "", false, 100, MakibesHR3DeviceSupport.this.getContext());
            }
        };
        this.mFindPhoneHandler = new Handler();
        this.mControlCharacteristic = null;
        this.mReportCharacteristic = null;
        addSupportedService(MakibesHR3Constants.UUID_SERVICE);
    }

    private void fetch(boolean start) {
        if (start) {
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 0, getContext());
        }
        this.mFetchCountDown.cancel();
        this.mFetchCountDown.start();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    private void getDayStartEnd(int timeStamp, Calendar start, Calendar end) {
        int timeStampStart = (timeStamp / 86400) * 86400;
        int timeStampEnd = 86400 + timeStampStart;
        start.setTimeInMillis(timeStampStart * 1000);
        end.setTimeInMillis(timeStampEnd * 1000);
    }

    private int getStepsOnDay(int timeStamp) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Calendar dayStart = new GregorianCalendar();
                Calendar dayEnd = new GregorianCalendar();
                getDayStartEnd(timeStamp, dayStart, dayEnd);
                MakibesHR3SampleProvider provider = new MakibesHR3SampleProvider(getDevice(), dbHandler.getDaoSession());
                List<MakibesHR3ActivitySample> samples = provider.getAllActivitySamples((int) (dayStart.getTimeInMillis() / 1000), (int) (dayEnd.getTimeInMillis() / 1000));
                int totalSteps = 0;
                for (MakibesHR3ActivitySample sample : samples) {
                    totalSteps += sample.getSteps();
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
                return totalSteps;
            } finally {
            }
        } catch (Exception ex) {
            LOG.error(ex.getMessage());
            return 0;
        }
    }

    public MakibesHR3ActivitySample createActivitySample(Device device, User user, int timestampInSeconds, SampleProvider provider) {
        MakibesHR3ActivitySample sample = new MakibesHR3ActivitySample();
        sample.setDevice(device);
        sample.setUser(user);
        sample.setTimestamp(timestampInSeconds);
        sample.setProvider(provider);
        return sample;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        byte sender;
        TransactionBuilder transactionBuilder = createTransactionBuilder("onnotificaiton");
        switch (notificationSpec.type) {
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                sender = 16;
                break;
            case LINE:
                sender = 14;
                break;
            case TELEGRAM:
                sender = 3;
                break;
            case TWITTER:
                sender = 15;
                break;
            case WECHAT:
                sender = 9;
                break;
            case WHATSAPP:
                sender = 10;
                break;
            case KAKAO_TALK:
                sender = 20;
                break;
            default:
                sender = 3;
                break;
        }
        String message = notificationSpec.title != null ? "" + notificationSpec.title + ": " : "";
        sendNotification(transactionBuilder, sender, message + notificationSpec.body);
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LoggerFactory.getLogger(getClass()).error("notification failed");
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        TransactionBuilder transactionBuilder = createTransactionBuilder("settime");
        setDateTime(transactionBuilder);
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LoggerFactory.getLogger(getClass()).error("factory reset failed");
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:5:0x001a. Please report as an issue. */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        TransactionBuilder transactionBuilder = createTransactionBuilder("setalarms");
        for (int i = 0; i < alarms.size(); i++) {
            Alarm alarm = alarms.get(i);
            byte repetition = 0;
            switch (alarm.getRepetition()) {
                case 0:
                    repetition = Byte.MIN_VALUE;
                    break;
                case 1:
                    repetition = (byte) (0 | 1);
                case 2:
                    repetition = (byte) (repetition | 2);
                case 4:
                    repetition = (byte) (repetition | 4);
                case 8:
                    repetition = (byte) (repetition | 8);
                case 16:
                    repetition = (byte) (repetition | 16);
                case 32:
                    repetition = (byte) (repetition | 32);
                case 64:
                    repetition = (byte) (repetition | 64);
                    break;
                default:
                    LOG.warn("invalid alarm repetition " + alarm.getRepetition());
                    break;
            }
            setAlarmReminder(transactionBuilder, i, alarm.getEnabled(), alarm.getHour(), alarm.getMinute(), repetition);
        }
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LoggerFactory.getLogger(getClass()).error("setalarms failed");
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        TransactionBuilder transactionBuilder = createTransactionBuilder("callstate");
        LOG.debug("callSpec " + callSpec.command);
        if (callSpec.command == 2) {
            sendNotification(transactionBuilder, (byte) 1, callSpec.name);
        } else {
            sendNotification(transactionBuilder, (byte) 2, "");
        }
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LoggerFactory.getLogger(getClass()).error("call state failed");
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if ((flags & 2) != 0) {
            TransactionBuilder transactionBuilder = createTransactionBuilder("reset");
            factoryReset(transactionBuilder);
            try {
                performConnected(transactionBuilder.getTransaction());
                return;
            } catch (Exception e) {
                LoggerFactory.getLogger(getClass()).error("factory reset failed");
                return;
            }
        }
        if ((flags & 1) != 0) {
            TransactionBuilder transactionBuilder2 = createTransactionBuilder("reboot");
            reboot(transactionBuilder2);
            try {
                performConnected(transactionBuilder2.getTransaction());
            } catch (Exception e2) {
                LoggerFactory.getLogger(getClass()).error("factory reset failed");
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        TransactionBuilder transactionBuilder = createTransactionBuilder("finddevice");
        setEnableRealTimeHeartRate(transactionBuilder, enable);
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LOG.debug("ERROR");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onReverseFindDevice(boolean start) {
        if (start) {
            SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            int findPhone = MakibesHR3Coordinator.getFindPhone(sharedPreferences);
            if (findPhone != 0) {
                GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                evaluateGBDeviceEvent(findPhoneEvent);
                if (findPhone > 0) {
                    this.mFindPhoneHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.makibeshr3.MakibesHR3DeviceSupport.2
                        @Override // java.lang.Runnable
                        public void run() {
                            MakibesHR3DeviceSupport.this.onReverseFindDevice(false);
                        }
                    }, findPhone * 1000);
                    return;
                }
                return;
            }
            return;
        }
        GBDeviceEventFindPhone findPhoneEvent2 = new GBDeviceEventFindPhone();
        findPhoneEvent2.event = GBDeviceEventFindPhone.Event.STOP;
        evaluateGBDeviceEvent(findPhoneEvent2);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (!start) {
            return;
        }
        TransactionBuilder transactionBuilder = createTransactionBuilder("finddevice");
        findDevice(transactionBuilder);
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception e) {
            LOG.debug("ERROR");
        }
    }

    private void syncPreferences(TransactionBuilder transaction) {
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        setTimeMode(transaction, sharedPreferences);
        setDateTime(transaction);
        setQuiteHours(transaction, sharedPreferences);
        setHeadsUpScreen(transaction, sharedPreferences);
        setLostReminder(transaction, sharedPreferences);
        ActivityUser activityUser = new ActivityUser();
        setPersonalInformation(transaction, (byte) Math.round(activityUser.getHeightCm() * 0.43d), activityUser.getAge(), activityUser.getHeightCm(), activityUser.getWeightKg(), activityUser.getStepsGoal() / 1000);
        fetch(true);
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        LOG.debug(key + " changed");
        if (!isConnected()) {
            LOG.debug("ignoring change, we're disconnected");
            return;
        }
        TransactionBuilder transactionBuilder = createTransactionBuilder("onSharedPreferenceChanged");
        if (key.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
            setTimeMode(transactionBuilder, sharedPreferences);
        } else if (key.equals(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT)) {
            setHeadsUpScreen(transactionBuilder, sharedPreferences);
        } else if (key.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECT_NOTIFICATION)) {
            setLostReminder(transactionBuilder, sharedPreferences);
        } else if (key.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO) || key.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START) || key.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END)) {
            setQuiteHours(transactionBuilder, sharedPreferences);
        } else if (!key.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE) && !key.equals(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION)) {
            return;
        }
        try {
            performConnected(transactionBuilder.getTransaction());
        } catch (Exception ex) {
            LOG.warn(ex.getMessage());
        }
    }

    private void fakeBattery() {
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.level = 100;
        batteryInfo.state = BatteryState.UNKNOWN;
        handleGBDeviceEvent(batteryInfo);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        fakeBattery();
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 0, getContext());
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.mControlCharacteristic = getCharacteristic(MakibesHR3Constants.UUID_CHARACTERISTIC_CONTROL);
        this.mReportCharacteristic = getCharacteristic(MakibesHR3Constants.UUID_CHARACTERISTIC_REPORT);
        builder.notify(this.mReportCharacteristic, true);
        builder.setCallback(this);
        builder.write(this.mControlCharacteristic, new byte[]{1, 0});
        syncPreferences(builder);
        requestFitness(builder);
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        SharedPreferences preferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        preferences.registerOnSharedPreferenceChangeListener(this);
        return builder;
    }

    private void addGBActivitySamples(MakibesHR3ActivitySample[] samples) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                MakibesHR3SampleProvider provider = new MakibesHR3SampleProvider(getDevice(), dbHandler.getDaoSession());
                for (MakibesHR3ActivitySample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                    sample.setProvider(provider);
                    sample.setRawIntensity(-1);
                    provider.addGBActivitySample(sample);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving samples: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
            LOG.error(ex.getMessage());
        }
    }

    private void addGBActivitySample(MakibesHR3ActivitySample sample) {
        addGBActivitySamples(new MakibesHR3ActivitySample[]{sample});
    }

    private void broadcastSample(MakibesHR3ActivitySample sample) {
        Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample).putExtra("timestamp", sample.getTimestamp());
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
    }

    private void onReceiveFitness(int steps) {
        LOG.info("steps: " + steps);
        onReceiveStepsSample(steps);
    }

    private void onReceiveHeartRate(int heartRate) {
        LOG.info("heart rate: " + heartRate);
        MakibesHR3ActivitySample sample = new MakibesHR3ActivitySample();
        if (heartRate > 0) {
            sample.setHeartRate(heartRate);
            sample.setTimestamp((int) (System.currentTimeMillis() / 1000));
            sample.setRawKind(ActivityKind.ACTIVITY.getCode());
        } else if (heartRate == -1) {
            sample.setRawKind(ActivityKind.NOT_WORN.getCode());
        } else if (heartRate == 0) {
            sample.setRawKind(ActivityKind.NOT_MEASURED.getCode());
        } else {
            LOG.warn("invalid heart rate reading: " + heartRate);
            return;
        }
        addGBActivitySample(sample);
        broadcastSample(sample);
    }

    private void onReceiveHeartRateSample(int year, int month, int day, int hour, int minute, int heartRate) {
        LOG.debug("received heart rate sample " + year + "-" + month + "-" + day + StringUtils.SPACE + hour + ":" + minute + StringUtils.SPACE + heartRate);
        MakibesHR3ActivitySample sample = new MakibesHR3ActivitySample();
        Calendar calendar = new GregorianCalendar(year, month - 1, day, hour, minute);
        int timeStamp = (int) (calendar.getTimeInMillis() / 1000);
        sample.setHeartRate(heartRate);
        sample.setTimestamp(timeStamp);
        sample.setRawKind(ActivityKind.ACTIVITY.getCode());
        addGBActivitySample(sample);
    }

    private void onReceiveStepsSample(int timeStamp, int steps) {
        MakibesHR3ActivitySample sample = new MakibesHR3ActivitySample();
        int dayStepCount = getStepsOnDay(timeStamp);
        int newSteps = steps - dayStepCount;
        if (newSteps > 0) {
            LOG.debug("adding {} steps", Integer.valueOf(newSteps));
            sample.setSteps(steps - dayStepCount);
            sample.setTimestamp(timeStamp);
            sample.setRawKind(ActivityKind.ACTIVITY.getCode());
            addGBActivitySample(sample);
        }
    }

    private void onReceiveStepsSample(int year, int month, int day, int hour, int minute, int steps) {
        LOG.debug("received steps sample {}-{}-{} {}:{} {}", Integer.valueOf(year), Integer.valueOf(month), Integer.valueOf(day), Integer.valueOf(hour), Integer.valueOf(minute), Integer.valueOf(steps));
        Calendar calendar = new GregorianCalendar(year, month - 1, day, hour + 1, minute);
        int timeStamp = (int) (calendar.getTimeInMillis() / 1000);
        onReceiveStepsSample(timeStamp, steps);
    }

    private void onReceiveStepsSample(int steps) {
        onReceiveStepsSample((int) (Calendar.getInstance().getTimeInMillis() / 1000), steps);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        byte[] data = characteristic.getValue();
        if (data.length < 6) {
            return true;
        }
        fetch(false);
        UUID characteristicUuid = characteristic.getUuid();
        if (characteristicUuid.equals(this.mReportCharacteristic.getUuid())) {
            byte[] value = characteristic.getValue();
            byte[] arguments = new byte[value.length - 6];
            if (arguments.length >= 0) {
                System.arraycopy(value, 6, arguments, 0, arguments.length);
            }
            byte[] report = {value[4], value[5]};
            switch (report[0]) {
                case -124:
                    if (value.length == 7) {
                        onReceiveHeartRate(arguments[0]);
                        break;
                    }
                    break;
                case -111:
                    if (arguments.length == 2) {
                        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                        batteryInfo.level = (short) (arguments[1] & 255);
                        batteryInfo.state = arguments[0] == 1 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
                        handleGBDeviceEvent(batteryInfo);
                        break;
                    }
                    break;
                case -110:
                    if (arguments.length == 11) {
                        getDevice().setFirmwareVersion((arguments[0] & 255) + "." + (arguments[1] & 255));
                        break;
                    }
                    break;
                case HuaweiConstants.CryptoTags.initVector /* 125 */:
                    onReverseFindDevice(arguments[0] == 1);
                    break;
                default:
                    if (Arrays.equals(report, MakibesHR3Constants.RPRT_FITNESS)) {
                        int steps = ((arguments[1] & 255) * 256) + (arguments[2] & 255);
                        onReceiveFitness(steps);
                        break;
                    } else if (Arrays.equals(report, MakibesHR3Constants.RPRT_HEART_RATE_SAMPLE)) {
                        onReceiveHeartRateSample((arguments[0] & 255) + ActivityUser.defaultUserCaloriesBurntGoal, arguments[1] & 255, arguments[2] & 255, arguments[3] & 255, arguments[4] & 255, arguments[5] & 255);
                        break;
                    } else if (Arrays.equals(report, MakibesHR3Constants.RPRT_STEPS_SAMPLE)) {
                        onReceiveStepsSample((arguments[0] & 255) + ActivityUser.defaultUserCaloriesBurntGoal, arguments[1] & 255, arguments[2] & 255, arguments[3] & 255, 0, ((arguments[5] & 255) * 256) + (arguments[6] & 255));
                        break;
                    }
                    break;
            }
        }
        return false;
    }

    private byte[] craftData(byte[] command, byte[] data) {
        byte[] result = new byte[MakibesHR3Constants.DATA_TEMPLATE.length + data.length];
        System.arraycopy(MakibesHR3Constants.DATA_TEMPLATE, 0, result, 0, MakibesHR3Constants.DATA_TEMPLATE.length);
        result[2] = (byte) (data.length + 3);
        System.arraycopy(command, 0, result, 4, command.length);
        System.arraycopy(data, 0, result, 6, data.length);
        return result;
    }

    private byte[] craftData(byte command, byte[] data) {
        return craftData(new byte[]{command}, data);
    }

    private byte[] craftData(byte command) {
        return craftData(command, new byte[0]);
    }

    private void writeSafe(BluetoothGattCharacteristic characteristic, TransactionBuilder builder, byte[] data) {
        int segmentLength;
        int extraBytes = 0;
        if (data.length > 20) {
            extraBytes = ((data.length - 20) / 20) + 1;
        }
        int totalDataLength = data.length + extraBytes;
        int segmentCount = ((totalDataLength - 1) / 20) + 1;
        byte[] indexedData = new byte[totalDataLength];
        int it = 0;
        int segmentIndex = 0;
        int i = 0;
        while (i < data.length) {
            if (i != 0 && it % 20 == 0) {
                indexedData[it] = (byte) segmentIndex;
                it++;
                segmentIndex++;
            }
            indexedData[it] = data[i];
            i++;
            it++;
        }
        for (int i2 = 0; i2 < segmentCount; i2++) {
            int segmentStart = i2 * 20;
            if (i2 == segmentCount - 1) {
                segmentLength = indexedData.length - segmentStart;
            } else {
                segmentLength = 20;
            }
            byte[] segment = new byte[segmentLength];
            System.arraycopy(indexedData, segmentStart, segment, 0, segmentLength);
            builder.write(characteristic, segment);
        }
    }

    private MakibesHR3DeviceSupport factoryReset(TransactionBuilder transaction) {
        transaction.write(this.mControlCharacteristic, craftData((byte) 35));
        return reboot(transaction);
    }

    private MakibesHR3DeviceSupport requestFitness(TransactionBuilder transaction, int yearStepsAfter, int monthStepsAfter, int dayStepsAfter, int hourStepsAfter, int minuteStepsAfter, int yearHeartRateAfter, int monthHeartRateAfter, int dayHeartRateAfter, int hourHeartRateAfter, int minuteHeartRateAfter) {
        byte[] data = craftData((byte) 81, new byte[]{0, (byte) (yearStepsAfter - 2000), (byte) monthStepsAfter, (byte) dayStepsAfter, (byte) hourStepsAfter, (byte) minuteStepsAfter, (byte) (yearHeartRateAfter - 2000), (byte) monthHeartRateAfter, (byte) dayHeartRateAfter, (byte) hourHeartRateAfter, (byte) minuteHeartRateAfter});
        transaction.write(this.mControlCharacteristic, data);
        fetch(true);
        return this;
    }

    private MakibesHR3DeviceSupport requestFitness(TransactionBuilder transaction) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                MakibesHR3SampleProvider provider = new MakibesHR3SampleProvider(getDevice(), dbHandler.getDaoSession());
                MakibesHR3ActivitySample latestSample = provider.getLatestActivitySample();
                if (latestSample == null) {
                    requestFitness(transaction, ActivityUser.defaultUserCaloriesBurntGoal, 0, 0, 0, 0, ActivityUser.defaultUserCaloriesBurntGoal, 0, 0, 0, 0);
                } else {
                    Calendar calendar = new GregorianCalendar();
                    calendar.setTime(new Date(latestSample.getTimestamp() * 1000));
                    int year = calendar.get(1);
                    int month = 1 + calendar.get(2);
                    int day = calendar.get(5);
                    int hour = calendar.get(11);
                    int minute = calendar.get(12);
                    requestFitness(transaction, year, month, day, hour, minute, year, month, day, hour, minute);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            LOG.error(ex.getMessage());
        }
        return this;
    }

    private MakibesHR3DeviceSupport findDevice(TransactionBuilder transaction) {
        transaction.write(this.mControlCharacteristic, craftData((byte) 113));
        return this;
    }

    private MakibesHR3DeviceSupport sendNotification(TransactionBuilder transaction, byte source, String message) {
        byte[] data = new byte[message.length() + 2];
        data[0] = source;
        data[1] = 2;
        for (int i = 0; i < message.length(); i++) {
            data[i + 2] = (byte) message.charAt(i);
        }
        writeSafe(this.mControlCharacteristic, transaction, craftData(MakibesHR3Constants.CMD_SEND_NOTIFICATION, data));
        return this;
    }

    private MakibesHR3DeviceSupport setAlarmReminder(TransactionBuilder transactionBuilder, int i, boolean z, int i2, int i3, byte b) {
        transactionBuilder.write(this.mControlCharacteristic, craftData((byte) 115, new byte[]{(byte) i, z ? (byte) 1 : (byte) 0, (byte) i2, (byte) i3, b}));
        return this;
    }

    private MakibesHR3DeviceSupport setPersonalInformation(TransactionBuilder transactionBuilder, int stepLength, int age, int height, int weight, int stepGoal) {
        byte[] data = craftData(MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, new byte[]{(byte) stepLength, (byte) age, (byte) height, (byte) weight, 1, (byte) stepGoal, 90, -126, Message.MESSAGE_TRAILER, 90, 40, -76, ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS, 100});
        transactionBuilder.write(this.mControlCharacteristic, data);
        return this;
    }

    private MakibesHR3DeviceSupport setHeadsUpScreen(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(this.mControlCharacteristic, craftData((byte) 119, new byte[]{z ? (byte) 1 : (byte) 0}));
        return this;
    }

    private MakibesHR3DeviceSupport setQuiteHours(TransactionBuilder transactionBuilder, boolean z, int i, int i2, int i3, int i4) {
        transactionBuilder.write(this.mControlCharacteristic, craftData((byte) 118, new byte[]{z ? (byte) 1 : (byte) 0, (byte) i, (byte) i2, (byte) i3, (byte) i4}));
        return this;
    }

    private MakibesHR3DeviceSupport setQuiteHours(TransactionBuilder transactionBuilder, SharedPreferences sharedPreferences) {
        Calendar start = new GregorianCalendar();
        Calendar end = new GregorianCalendar();
        boolean enable = MakibesHR3Coordinator.getQuiteHours(sharedPreferences, start, end);
        return setQuiteHours(transactionBuilder, enable, start.get(11), start.get(12), end.get(11), end.get(12));
    }

    private MakibesHR3DeviceSupport setHeadsUpScreen(TransactionBuilder transactionBuilder, SharedPreferences sharedPreferences) {
        return setHeadsUpScreen(transactionBuilder, MakibesHR3Coordinator.shouldEnableHeadsUpScreen(sharedPreferences));
    }

    private MakibesHR3DeviceSupport setLostReminder(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(this.mControlCharacteristic, craftData(MakibesHR3Constants.CMD_SET_LOST_REMINDER, new byte[]{z ? (byte) 1 : (byte) 0}));
        return this;
    }

    private MakibesHR3DeviceSupport setLostReminder(TransactionBuilder transactionBuilder, SharedPreferences sharedPreferences) {
        return setLostReminder(transactionBuilder, MakibesHR3Coordinator.shouldEnableLostReminder(sharedPreferences));
    }

    private MakibesHR3DeviceSupport setTimeMode(TransactionBuilder transactionBuilder, byte timeMode) {
        byte[] data = craftData(MakibesHR3Constants.CMD_SET_TIMEMODE, new byte[]{timeMode});
        transactionBuilder.write(this.mControlCharacteristic, data);
        return this;
    }

    public byte getTimeMode(SharedPreferences sharedPrefs) {
        String timeMode = new DevicePrefs(sharedPrefs, this.gbDevice).getTimeFormat();
        if (timeMode.equals(getContext().getString(C1661R.string.p_timeformat_24h))) {
            return (byte) 0;
        }
        return (byte) 1;
    }

    private MakibesHR3DeviceSupport setTimeMode(TransactionBuilder transactionBuilder, SharedPreferences sharedPreferences) {
        return setTimeMode(transactionBuilder, getTimeMode(sharedPreferences));
    }

    private MakibesHR3DeviceSupport setEnableRealTimeHeartRate(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(this.mControlCharacteristic, craftData((byte) -124, new byte[]{z ? (byte) 1 : (byte) 0}));
        return this;
    }

    private MakibesHR3DeviceSupport setDateTime(TransactionBuilder transaction, int year, int month, int day, int hour, int minute, int second) {
        byte[] data = craftData(MakibesHR3Constants.CMD_SET_DATE_TIME, new byte[]{0, (byte) ((65280 & year) >> 8), (byte) (year & 255), (byte) month, (byte) day, (byte) hour, (byte) minute, (byte) second});
        transaction.write(this.mControlCharacteristic, data);
        return this;
    }

    private MakibesHR3DeviceSupport setDateTime(TransactionBuilder transaction) {
        Calendar calendar = Calendar.getInstance();
        return setDateTime(transaction, calendar.get(1), calendar.get(2) + 1, calendar.get(5), calendar.get(11), calendar.get(12), calendar.get(13));
    }

    private MakibesHR3DeviceSupport reboot(TransactionBuilder transaction) {
        transaction.write(this.mControlCharacteristic, craftData((byte) -1));
        return this;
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
