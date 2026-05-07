package id.icapps.savera.service.devices.watch9;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.watch9.Watch9Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import id.icapps.savera.service.devices.watch9.operations.InitOperation;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.BcdUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class Watch9DeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Watch9DeviceSupport.class);
    private byte ACK_CALIBRATION;
    private final GBDeviceEventBatteryInfo batteryInfo;
    private final BroadcastReceiver broadcastReceiver;
    private boolean isCalibrationActive;
    private boolean needsAuth;
    private int sequenceNumber;
    private final GBDeviceEventVersionInfo versionInfo;

    public Watch9DeviceSupport() {
        super(LOG);
        this.sequenceNumber = 0;
        this.isCalibrationActive = false;
        this.ACK_CALIBRATION = (byte) 0;
        this.versionInfo = new GBDeviceEventVersionInfo();
        this.batteryInfo = new GBDeviceEventBatteryInfo();
        this.broadcastReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.watch9.Watch9DeviceSupport.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                String broadcastAction = intent.getAction();
                switch (broadcastAction.hashCode()) {
                    case -596439779:
                        if (broadcastAction.equals(Watch9Constants.ACTION_CALIBRATION)) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case 465843747:
                        if (broadcastAction.equals(Watch9Constants.ACTION_CALIBRATION_SEND)) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1284341370:
                        if (broadcastAction.equals(Watch9Constants.ACTION_CALIBRATION_HOLD)) {
                            c = 2;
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
                        Watch9DeviceSupport.this.enableCalibration(intent.getBooleanExtra("action.watch9.enable", false));
                        return;
                    case 1:
                        int hour = intent.getIntExtra(Watch9Constants.VALUE_CALIBRATION_HOUR, -1);
                        int minute = intent.getIntExtra(Watch9Constants.VALUE_CALIBRATION_MINUTE, -1);
                        int second = intent.getIntExtra(Watch9Constants.VALUE_CALIBRATION_SECOND, -1);
                        if (hour != -1 && minute != -1 && second != -1) {
                            Watch9DeviceSupport.this.sendCalibrationData(hour, minute, second);
                            return;
                        }
                        return;
                    case 2:
                        Watch9DeviceSupport.this.holdCalibration();
                        return;
                    default:
                        return;
                }
            }
        };
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(Watch9Constants.UUID_SERVICE_WATCH9);
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Watch9Constants.ACTION_CALIBRATION);
        intentFilter.addAction(Watch9Constants.ACTION_CALIBRATION_SEND);
        intentFilter.addAction(Watch9Constants.ACTION_CALIBRATION_HOLD);
        broadcastManager.registerReceiver(this.broadcastReceiver, intentFilter);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        try {
            boolean auth = this.needsAuth;
            this.needsAuth = false;
            new InitOperation(auth, this, builder).perform();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return builder;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        this.needsAuth = true;
        return super.connect();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        sendNotification(128, false);
    }

    private void sendNotification(int notificationChannel, boolean isStopNotification) {
        try {
            TransactionBuilder builder = performInitialized("showNotification");
            byte[] command = Watch9Constants.CMD_NOTIFICATION_TASK;
            command[1] = (byte) (isStopNotification ? 4 : 1);
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 4, Conversion.toByteArr32(notificationChannel)));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to send notification", (Throwable) e);
        }
    }

    private Watch9DeviceSupport enableNotificationChannels(TransactionBuilder builder) {
        builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_NOTIFICATION_SETTINGS, (byte) 1, new byte[]{-1, -1, -1, -1}));
        return this;
    }

    public Watch9DeviceSupport authorizationRequest(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_AUTHORIZATION_TASK, (byte) 4, new byte[]{(byte) (!z ? 1 : 0)}));
        return this;
    }

    private Watch9DeviceSupport enableDoNotDisturb(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_DO_NOT_DISTURB_SETTINGS, (byte) 1, new byte[]{z ? (byte) 1 : (byte) 0}));
        return this;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableCalibration(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("enableCalibration");
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_CALIBRATION_INIT_TASK, (byte) 4, new byte[]{(byte) (enable ? 1 : 0)}));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to start/stop calibration mode", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void holdCalibration() {
        try {
            TransactionBuilder builder = performInitialized("holdCalibration");
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_CALIBRATION_KEEP_ALIVE, Byte.MIN_VALUE));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to keep calibration mode alive", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCalibrationData(int hour, int minute, int second) {
        try {
            this.isCalibrationActive = true;
            TransactionBuilder builder = performInitialized("calibrate");
            int handsPosition = ((((hour % 12) * 60) + minute) * 60) + second;
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_CALIBRATION_TASK, (byte) 4, Conversion.toByteArr16(handsPosition)));
            performImmediately(builder);
        } catch (IOException e) {
            this.isCalibrationActive = false;
            LOG.warn("Unable to send calibration data", (Throwable) e);
        }
    }

    private void getTime() {
        try {
            TransactionBuilder builder = performInitialized("getTime");
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_TIME_SETTINGS, (byte) 2));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to get device time", (Throwable) e);
        }
    }

    private void handleTime(byte[] time) {
        GregorianCalendar now = BLETypeConversions.createCalendar();
        GregorianCalendar nowDevice = BLETypeConversions.createCalendar();
        int year = ((nowDevice.get(1) / 100) * 100) + BcdUtil.fromBcd8(time[8]);
        nowDevice.set(year, BcdUtil.fromBcd8(time[9]) - 1, BcdUtil.fromBcd8(time[10]), BcdUtil.fromBcd8(time[11]), BcdUtil.fromBcd8(time[12]), BcdUtil.fromBcd8(time[13]));
        nowDevice.set(7, BcdUtil.fromBcd8(time[16]) + 1);
        long timeDiff = Math.abs(now.getTimeInMillis() - nowDevice.getTimeInMillis()) / 1000;
        if (10 < timeDiff && timeDiff < 120) {
            enableCalibration(true);
            setTime(BLETypeConversions.createCalendar());
            enableCalibration(false);
        }
    }

    private void setTime(Calendar calendar) {
        try {
            TransactionBuilder builder = performInitialized("setTime");
            int timezoneOffsetMinutes = (calendar.get(15) + calendar.get(16)) / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS;
            int timezoneOffsetIndustrialMinutes = Math.round(((Math.abs(timezoneOffsetMinutes) % 60) * 100.0f) / 60.0f);
            byte[] time = {BcdUtil.toBcd8(calendar.get(1) % 100), BcdUtil.toBcd8(calendar.get(2) + 1), BcdUtil.toBcd8(calendar.get(5)), BcdUtil.toBcd8(calendar.get(11)), BcdUtil.toBcd8(calendar.get(12)), BcdUtil.toBcd8(calendar.get(13)), (byte) (timezoneOffsetMinutes / 60), (byte) timezoneOffsetIndustrialMinutes, (byte) (calendar.get(7) - 1)};
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_TIME_SETTINGS, (byte) 1, time));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn("Unable to set time", (Throwable) e);
        }
    }

    public Watch9DeviceSupport getFirmwareVersion(TransactionBuilder builder) {
        builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_FIRMWARE_INFO, (byte) 2));
        return this;
    }

    private Watch9DeviceSupport getBatteryState(TransactionBuilder builder) {
        builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_BATTERY_INFO, (byte) 2));
        return this;
    }

    private Watch9DeviceSupport setFitnessGoal(TransactionBuilder builder) {
        int fitnessGoal = new ActivityUser().getStepsGoal();
        builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_FITNESS_GOAL_SETTINGS, (byte) 1, Conversion.toByteArr16(fitnessGoal)));
        return this;
    }

    public Watch9DeviceSupport initialize(TransactionBuilder builder) {
        getFirmwareVersion(builder).getBatteryState(builder).enableNotificationChannels(builder).enableDoNotDisturb(builder, false).setFitnessGoal(builder);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        builder.setCallback(this);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        getTime();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            TransactionBuilder builder = performInitialized("setAlarms");
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                setAlarm(alarm, alarm.getPosition() + 1, builder);
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to set alarms", (Throwable) e);
        }
    }

    private void deleteAlarm(TransactionBuilder builder, int index) {
        if (index > 0 && index < 4) {
            byte[] alarmValue = {(byte) index, 0, 0, 0, 0, 0};
            builder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_ALARM_SETTINGS, (byte) 1, alarmValue));
        }
    }

    private void setAlarm(Alarm alarm, int i, TransactionBuilder transactionBuilder) {
        byte repetition = (byte) ((alarm.getRepetition(64) ? 1 : 0) | ((byte) ((alarm.getRepetition() << 1) | (alarm.isRepetitive() ? 128 : 0))));
        if (i > 0 && i < 4) {
            transactionBuilder.write(getCharacteristic(Watch9Constants.UUID_CHARACTERISTIC_WRITE), buildCommand(Watch9Constants.CMD_ALARM_SETTINGS, (byte) 1, new byte[]{(byte) i, BcdUtil.toBcd8(AlarmUtils.toCalendar(alarm).get(11)), BcdUtil.toBcd8(AlarmUtils.toCalendar(alarm).get(12)), repetition, alarm.getEnabled() ? (byte) 1 : (byte) 0, 0}));
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                sendNotification(1024, false);
                return;
            case 3:
            case 4:
            default:
                return;
            case 5:
            case 6:
                sendNotification(1024, true);
                return;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            TransactionBuilder builder = performInitialized("sendConfig: " + config);
            switch (config.hashCode()) {
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    setFitnessGoal(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        if (Watch9Constants.UUID_CHARACTERISTIC_WRITE.equals(characteristicUUID)) {
            byte[] value = characteristic.getValue();
            if (ArrayUtils.equals(value, Watch9Constants.RESP_FIRMWARE_INFO, 5)) {
                handleFirmwareInfo(value);
                return true;
            }
            if (ArrayUtils.equals(value, Watch9Constants.RESP_BATTERY_INFO, 5)) {
                handleBatteryState(value);
                return true;
            }
            if (ArrayUtils.equals(value, Watch9Constants.RESP_TIME_SETTINGS, 5)) {
                handleTime(value);
                return true;
            }
            if (ArrayUtils.equals(value, Watch9Constants.RESP_BUTTON_INDICATOR, 5)) {
                LOG.info("Unhandled action: Button pressed");
                return true;
            }
            if (ArrayUtils.equals(value, Watch9Constants.RESP_ALARM_INDICATOR, 5)) {
                LOG.info("Alarm active: id=" + ((int) value[8]));
                return true;
            }
            if (this.isCalibrationActive && value.length == 7 && value[4] == this.ACK_CALIBRATION) {
                setTime(BLETypeConversions.createCalendar());
                this.isCalibrationActive = false;
                return true;
            }
            return true;
        }
        LOG.info("Unhandled characteristic changed: " + characteristicUUID);
        logMessageContent(characteristic.getValue());
        return false;
    }

    private byte[] buildCommand(byte[] command, byte action) {
        return buildCommand(command, action, null);
    }

    private byte[] buildCommand(byte[] command, byte action, byte[] value) {
        if (Arrays.equals(command, Watch9Constants.CMD_CALIBRATION_TASK)) {
            this.ACK_CALIBRATION = (byte) this.sequenceNumber;
        }
        byte[] command2 = BLETypeConversions.join(command, value);
        byte[] result = new byte[command2.length + 7];
        System.arraycopy(Watch9Constants.CMD_HEADER, 0, result, 0, 5);
        System.arraycopy(command2, 0, result, 6, command2.length);
        result[2] = (byte) (command2.length + 1);
        result[3] = 49;
        int i = this.sequenceNumber;
        this.sequenceNumber = i + 1;
        result[4] = (byte) i;
        result[5] = action;
        result[result.length - 1] = calculateChecksum(result);
        return result;
    }

    private byte calculateChecksum(byte[] bytes) {
        byte checksum = 0;
        for (int i = 0; i < bytes.length - 1; i++) {
            checksum = (byte) (((bytes[i] ^ i) & 255) + checksum);
        }
        int i2 = checksum & 255;
        return (byte) i2;
    }

    private void handleFirmwareInfo(byte[] value) {
        this.versionInfo.fwVersion = String.format(Locale.US, "%d.%d.%d", Byte.valueOf(value[8]), Byte.valueOf(value[9]), Byte.valueOf(value[10]));
        handleGBDeviceEvent(this.versionInfo);
    }

    private void handleBatteryState(byte[] value) {
        this.batteryInfo.state = value[9] == 1 ? BatteryState.BATTERY_NORMAL : BatteryState.BATTERY_LOW;
        this.batteryInfo.level = -1;
        handleGBDeviceEvent(this.batteryInfo);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        broadcastManager.unregisterReceiver(this.broadcastReceiver);
        super.dispose();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes7.dex */
    public static class Conversion {
        private Conversion() {
        }

        static byte[] toByteArr16(int value) {
            return new byte[]{(byte) (value >> 8), (byte) value};
        }

        static byte[] toByteArr32(int value) {
            return new byte[]{(byte) (value >> 24), (byte) (value >> 16), (byte) (value >> 8), (byte) value};
        }
    }
}
