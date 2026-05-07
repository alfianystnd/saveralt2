package id.icapps.savera.service.devices.tlw64;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.text.format.DateFormat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.tlw64.TLW64Constants;
import id.icapps.savera.devices.tlw64.TLW64SampleProvider;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.entities.TLW64ActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class TLW64Support extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TLW64Support.class);
    private final GBDeviceEventBatteryInfo batteryCmd;
    private byte crc;
    public BluetoothGattCharacteristic ctrlCharacteristic;
    private int firstTimestamp;
    public BluetoothGattCharacteristic notifyCharacteristic;
    private List<TLW64ActivitySample> samples;
    private final GBDeviceEventVersionInfo versionCmd;

    public TLW64Support() {
        super(LOG);
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.ctrlCharacteristic = null;
        this.notifyCharacteristic = null;
        this.samples = new ArrayList();
        this.crc = (byte) 0;
        this.firstTimestamp = 0;
        addSupportedService(TLW64Constants.UUID_SERVICE_NO1);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.ctrlCharacteristic = getCharacteristic(TLW64Constants.UUID_CHARACTERISTIC_CONTROL);
        this.notifyCharacteristic = getCharacteristic(TLW64Constants.UUID_CHARACTERISTIC_NOTIFY);
        builder.setCallback(this);
        builder.notify(this.notifyCharacteristic, true);
        setTime(builder);
        setDisplaySettings(builder);
        sendSettings(builder);
        builder.write(this.ctrlCharacteristic, new byte[]{-94});
        builder.write(this.ctrlCharacteristic, new byte[]{-95});
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        LOG.info("Initialization Done");
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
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
            case -96:
                LOG.info("Display settings updated");
                return true;
            case -95:
                this.versionCmd.fwVersion = new String(Arrays.copyOfRange(data, 1, data.length));
                handleGBDeviceEvent(this.versionCmd);
                LOG.info("Firmware version is: " + this.versionCmd.fwVersion);
                return true;
            case -94:
                this.batteryCmd.level = data[1];
                handleGBDeviceEvent(this.batteryCmd);
                LOG.info("Battery level is: " + ((int) data[1]));
                return true;
            case -93:
                LOG.info("Time is set to: " + ((data[1] * 256) + (data[2] & 255)) + "-" + ((int) data[3]) + "-" + ((int) data[4]) + StringUtils.SPACE + ((int) data[5]) + ":" + ((int) data[6]) + ":" + ((int) data[7]));
                return true;
            case -87:
                LOG.info("User data updated");
                return true;
            case -85:
                LOG.info("Alarm updated");
                return true;
            case -83:
                LOG.info("Factory reset requested");
                return true;
            case -78:
            case -77:
                handleActivityData(data);
                return true;
            case -63:
                LOG.info("Notification is displayed");
                return true;
            case -61:
                LOG.info("Icon is displayed");
                return true;
            case -45:
                LOG.info("Device settings updated");
                return true;
            default:
                LOG.warn("Unhandled characteristic change: " + characteristicUUID + " code: " + Arrays.toString(data));
                return true;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        switch (notificationSpec.type) {
            case GENERIC_SMS:
                showNotification(3, notificationSpec.sender);
                setVibration(1, 1);
                return;
            case WECHAT:
                showIcon(2);
                setVibration(1, 1);
                return;
            default:
                showIcon(4);
                setVibration(1, 1);
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("setTime");
            setTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error setting time: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:9:0x0041. Please report as an issue. */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        int i = 1;
        try {
            TransactionBuilder builder = performInitialized("Set alarm");
            boolean anyAlarmEnabled = false;
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                anyAlarmEnabled |= alarm.getEnabled();
                Calendar calendar = AlarmUtils.toCalendar(alarm);
                if (alarm.getPosition() >= 3) {
                    if (alarm.getEnabled()) {
                        C2505GB.toast(getContext(), "Only 3 alarms are supported.", i, 2);
                        return;
                    }
                    return;
                }
                byte repetition = 0;
                switch (alarm.getRepetition()) {
                    case 1:
                        repetition = (byte) (0 | 2);
                    case 2:
                        repetition = (byte) (repetition | 4);
                    case 4:
                        repetition = (byte) (repetition | 8);
                    case 8:
                        repetition = (byte) (repetition | 16);
                    case 16:
                        repetition = (byte) (repetition | 32);
                    case 32:
                        repetition = (byte) (repetition | 64);
                    case 64:
                        repetition = (byte) (repetition | 1);
                        break;
                    default:
                        LOG.warn("invalid alarm repetition " + alarm.getRepetition());
                        break;
                }
                byte[] alarmMessage = {-85, repetition, (byte) calendar.get(11), (byte) calendar.get(12), (byte) (alarm.getEnabled() ? 2 : 0), (byte) (alarm.getEnabled() ? 10 : 0), (byte) (alarm.getEnabled() ? 2 : 0), 0, (byte) (alarm.getPosition() + 1)};
                builder.write(this.ctrlCharacteristic, alarmMessage);
                i = 1;
            }
            builder.queue(getQueue());
            if (anyAlarmEnabled) {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_ok), 0, 1);
            } else {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_all_alarms_disabled), 0, 1);
            }
        } catch (IOException ex) {
            C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_failed), 1, 3, ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            showNotification(2, callSpec.name);
            setVibration(1, 30);
        } else {
            stopNotification();
            setVibration(0, 0);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        sendFetchCommand((byte) -78);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if (flags == 2) {
            try {
                TransactionBuilder builder = performInitialized("factoryReset");
                byte[] msg = {-83};
                builder.write(this.ctrlCharacteristic, msg);
                builder.queue(getQueue());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Error during factory reset: " + e.getLocalizedMessage(), 1, 3);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (start) {
            setVibration(1, 3);
        }
    }

    private void setVibration(int duration, int count) {
        try {
            TransactionBuilder builder = performInitialized("vibrate");
            byte[] msg = {-85, 0, 0, 0, (byte) duration, (byte) count, 7, 1};
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to set vibration", (Throwable) e);
        }
    }

    private void setTime(TransactionBuilder transaction) {
        Calendar c = GregorianCalendar.getInstance();
        byte[] datetimeBytes = {-93, (byte) (c.get(1) / 256), (byte) (c.get(1) % 256), (byte) (c.get(2) + 1), (byte) c.get(5), (byte) c.get(11), (byte) c.get(12), (byte) c.get(13)};
        transaction.write(this.ctrlCharacteristic, datetimeBytes);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void setDisplaySettings(TransactionBuilder transaction) {
        char c;
        byte[] displayBytes = {-96, 0, 0};
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(getContext().getString(C1661R.string.p_unit_metric))) {
            displayBytes[1] = 1;
        } else {
            displayBytes[1] = 2;
        }
        String timeformat = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, "auto");
        switch (timeformat.hashCode()) {
            case 49766:
                if (timeformat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 3005871:
                if (timeformat.equals("auto")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 92877504:
                if (timeformat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                displayBytes[2] = 1;
                break;
            case 1:
                displayBytes[2] = 2;
                break;
            default:
                if (DateFormat.is24HourFormat(getContext())) {
                    displayBytes[2] = 1;
                    break;
                } else {
                    displayBytes[2] = 2;
                    break;
                }
        }
        transaction.write(this.ctrlCharacteristic, displayBytes);
    }

    private void sendSettings(TransactionBuilder builder) {
        ActivityUser activityUser = new ActivityUser();
        byte[] userBytes = {-87, 0, 0, 0, (byte) activityUser.getWeightKg(), 5, 0, 0, (byte) (activityUser.getStepsGoal() / 256), (byte) (activityUser.getStepsGoal() % 256), 0, -1, 0, (byte) activityUser.getAge(), 0, 0, 2};
        if (GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, false)) {
            userBytes[10] = 1;
        }
        if (activityUser.getGender() == 0) {
            userBytes[14] = 2;
            if (activityUser.getHeightCm() != 0) {
                userBytes[2] = (byte) Math.ceil(activityUser.getHeightCm() * 0.413d);
            } else {
                userBytes[2] = XWatchService.COMMAND_ACTIVITY_TOTALS;
            }
        } else {
            userBytes[14] = 1;
            if (activityUser.getHeightCm() != 0) {
                userBytes[2] = (byte) Math.ceil(activityUser.getHeightCm() * 0.415d);
            } else {
                userBytes[2] = HPlusConstants.CMD_SET_BLOOD;
            }
        }
        builder.write(this.ctrlCharacteristic, userBytes);
        byte[] deviceBytes = {-45, 0, Message.MESSAGE_TRAILER, 2, 3, 1, 0};
        if (GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE_NOSHED, false)) {
            deviceBytes[1] = 1;
        }
        builder.write(this.ctrlCharacteristic, deviceBytes);
    }

    private void showIcon(int iconId) {
        try {
            TransactionBuilder builder = performInitialized("showIcon");
            byte[] msg = {-61, (byte) iconId};
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error showing icon: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void showNotification(int type, String text) {
        try {
            TransactionBuilder builder = performInitialized("showNotification");
            byte[] bytes = text.getBytes("EUC-JP");
            int length = NumberUtils.min(bytes.length, 18);
            byte[] msg = new byte[length + 2];
            msg[0] = -63;
            msg[1] = 1;
            System.arraycopy(bytes, 0, msg, 2, length);
            builder.write(this.ctrlCharacteristic, msg);
            builder.write(this.ctrlCharacteristic, new byte[]{-63, (byte) type});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error showing notificaton: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void stopNotification() {
        try {
            TransactionBuilder builder = performInitialized("clearNotification");
            byte[] msg = {-63, 4};
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to stop notification", (Throwable) e);
        }
    }

    private void sendFetchCommand(byte type) {
        this.samples.clear();
        this.crc = (byte) 0;
        this.firstTimestamp = 0;
        try {
            TransactionBuilder builder = performInitialized("fetchActivityData");
            builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.busy_task_fetch_activity_data), getContext()));
            byte[] msg = {type, -6};
            builder.write(this.ctrlCharacteristic, msg);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void handleActivityData(byte[] data) {
        DBHandler dbHandler;
        Throwable th;
        if (data[1] == -3) {
            LOG.info("CRC received: {}, calculated: {}", Integer.valueOf(data[2] & 255), Integer.valueOf(this.crc & 255));
            if (data[2] != this.crc) {
                C2505GB.toast(getContext(), "Incorrect CRC. Try fetching data again.", 1, 3);
                C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
                if (getDevice().isBusy()) {
                    getDevice().unsetBusyTask();
                    getDevice().sendDeviceUpdateIntent(getContext());
                    return;
                }
                return;
            }
            if (!this.samples.isEmpty()) {
                try {
                    DBHandler dbHandler2 = GBApplication.acquireDB();
                    try {
                        Long userId = DBHelper.getUser(dbHandler2.getDaoSession()).getId();
                        Long deviceId = DBHelper.getDevice(getDevice(), dbHandler2.getDaoSession()).getId();
                        TLW64SampleProvider provider = new TLW64SampleProvider(getDevice(), dbHandler2.getDaoSession());
                        int i = 0;
                        while (i < this.samples.size()) {
                            dbHandler = dbHandler2;
                            try {
                                this.samples.get(i).setDeviceId(deviceId.longValue());
                                this.samples.get(i).setUserId(userId.longValue());
                                if (data[0] == -78) {
                                    this.samples.get(i).setRawKind(ActivityKind.ACTIVITY.getCode());
                                    this.samples.get(i).setRawIntensity(this.samples.get(i).getSteps());
                                } else if (data[0] == -77) {
                                    if (this.samples.get(i).getRawIntensity() < 7) {
                                        this.samples.get(i).setRawKind(ActivityKind.DEEP_SLEEP.getCode());
                                    } else {
                                        this.samples.get(i).setRawKind(ActivityKind.LIGHT_SLEEP.getCode());
                                    }
                                }
                                provider.addGBActivitySample(this.samples.get(i));
                                i++;
                                dbHandler2 = dbHandler;
                            } catch (Throwable th2) {
                                th = th2;
                                if (dbHandler == null) {
                                    throw th;
                                }
                                try {
                                    dbHandler.close();
                                    throw th;
                                } catch (Throwable th3) {
                                    th.addSuppressed(th3);
                                    throw th;
                                }
                            }
                        }
                        DBHandler dbHandler3 = dbHandler2;
                        LOG.info("Activity data saved");
                        if (data[0] == -78) {
                            sendFetchCommand((byte) -77);
                        } else {
                            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
                            if (getDevice().isBusy()) {
                                getDevice().unsetBusyTask();
                                getDevice().sendDeviceUpdateIntent(getContext());
                                C2505GB.signalActivityDataFinish(getDevice());
                            }
                        }
                        if (dbHandler3 != null) {
                            dbHandler3.close();
                        }
                    } catch (Throwable th4) {
                        dbHandler = dbHandler2;
                        th = th4;
                    }
                } catch (Exception ex) {
                    C2505GB.toast(getContext(), "Error saving activity data: " + ex.getLocalizedMessage(), 1, 3);
                    C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
                }
            }
        } else {
            TLW64ActivitySample sample = new TLW64ActivitySample();
            Calendar timestamp = GregorianCalendar.getInstance();
            timestamp.set(1, (data[1] * 256) + (data[2] & 255));
            timestamp.set(2, (data[3] - 1) & 255);
            timestamp.set(5, data[4] & 255);
            timestamp.set(11, data[5] & 255);
            timestamp.set(13, 0);
            int startProgress = 0;
            if (data[0] == -78) {
                timestamp.set(12, 0);
                sample.setSteps((data[6] * 256) + (data[7] & 255));
                this.crc = (byte) (this.crc ^ (data[6] ^ data[7]));
            } else if (data[0] == -77) {
                timestamp.set(12, data[6] & 255);
                sample.setRawIntensity((data[7] * 256) + (data[8] & 255));
                this.crc = (byte) (this.crc ^ (data[8] ^ data[7]));
                startProgress = 33;
            }
            sample.setTimestamp((int) (timestamp.getTimeInMillis() / 1000));
            this.samples.add(sample);
            if (this.firstTimestamp == 0) {
                this.firstTimestamp = sample.getTimestamp();
            }
            int progress = (((sample.getTimestamp() - this.firstTimestamp) * 33) / (((int) (Calendar.getInstance().getTimeInMillis() / 1000)) - this.firstTimestamp)) + startProgress;
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, progress, getContext());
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
