package id.icapps.savera.service.devices.fitpro;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.support.v4.media.session.PlaybackStateCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.fitpro.FitProConstants;
import id.icapps.savera.devices.fitpro.FitProSampleProvider;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.FitProActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfo;
import id.icapps.savera.service.btle.profiles.battery.BatteryInfoProfile;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class FitProDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FitProDeviceSupport.class);
    private static final boolean debugEnabled = false;
    public final GBDeviceEventBatteryInfo batteryCmd;
    public final BatteryInfoProfile<FitProDeviceSupport> batteryInfoProfile;
    public final DeviceInfoProfile<FitProDeviceSupport> deviceInfoProfile;
    private int mtuSize;
    public BluetoothGattCharacteristic readCharacteristic;
    public final GBDeviceEventVersionInfo versionCmd;
    public BluetoothGattCharacteristic writeCharacteristic;

    public FitProDeviceSupport() {
        super(LOG);
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.mtuSize = 20;
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_BATTERY_SERVICE);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.fitpro.FitProDeviceSupport.1
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public void notify(Intent intent) {
                String action = intent.getAction();
                if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(action)) {
                    FitProDeviceSupport.this.handleDeviceInfo((DeviceInfo) intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO));
                } else if (BatteryInfoProfile.ACTION_BATTERY_INFO.equals(action)) {
                    FitProDeviceSupport.this.handleBatteryInfo((BatteryInfo) intent.getParcelableExtra(BatteryInfoProfile.EXTRA_BATTERY_INFO));
                }
            }
        };
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
        this.batteryInfoProfile = new BatteryInfoProfile<>(this);
        this.batteryInfoProfile.addListener(mListener);
        addSupportedProfile(this.batteryInfoProfile);
        addSupportedService(FitProConstants.UUID_CHARACTERISTIC_RX);
        addSupportedService(FitProConstants.UUID_CHARACTERISTIC_UART);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.readCharacteristic = getCharacteristic(FitProConstants.UUID_CHARACTERISTIC_RX);
        this.writeCharacteristic = getCharacteristic(FitProConstants.UUID_CHARACTERISTIC_TX);
        builder.notify(getCharacteristic(FitProConstants.UUID_CHARACTERISTIC_RX), true);
        builder.notify(getCharacteristic(GattService.UUID_SERVICE_BATTERY_SERVICE), true);
        builder.setCallback(this);
        this.deviceInfoProfile.requestDeviceInfo(builder);
        this.batteryInfoProfile.requestBatteryInfo(builder);
        this.batteryInfoProfile.enableNotify(builder, true);
        this.deviceInfoProfile.enableNotify(builder, true);
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 10, (byte) 2));
        setTime(builder);
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 26, (byte) 10));
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 26, (byte) 12));
        builder.wait(200);
        setLanguage(builder);
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) -1, (byte) 1));
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 26, (byte) 1));
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 26, (byte) 15));
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 26, (byte) 16));
        builder.wait(200);
        builder.write(this.writeCharacteristic, craftData((byte) 32, (byte) 2));
        builder.wait(200);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        return builder;
    }

    public void handleDeviceInfo(DeviceInfo info) {
        LOG.debug("fitpro device info: " + info);
        this.versionCmd.hwVersion = "FitPro";
        this.versionCmd.fwVersion = info.getFirmwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    public void handleDeviceInfo(byte[] bArr) {
        LOG.debug("FitPro device info2");
        debugPrintArray(bArr, "Device info:");
        if (bArr.length < 20) {
            return;
        }
        int i = bArr[14];
        byte[] name = new byte[i];
        System.arraycopy(bArr, 14 + 1, name, 0, i);
        new String(name, StandardCharsets.UTF_8);
        int start = 14 + i + 1;
        int i2 = bArr[start];
        byte[] hwname = new byte[i2];
        System.arraycopy(bArr, start + 1, hwname, 0, i2);
        String sHWName = new String(hwname, StandardCharsets.UTF_8);
        LOG.debug("Device info: " + this.versionCmd);
        this.versionCmd.hwVersion = sHWName;
        handleGBDeviceEvent(this.versionCmd);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        debugPrintArray(data, "FitPro received value");
        if (data[0] != -51) {
            indicateFinishedFetchingOperation();
            return false;
        }
        if (data != null && data.length > 5) {
            byte command = data[3];
            byte param = data[5];
            switch (command) {
                case 21:
                    switch (param) {
                        case 2:
                            indicateStartingFetchingOperation();
                            handleStepData(data);
                            indicateFinishedFetchingOperation();
                            break;
                        case 3:
                            indicateStartingFetchingOperation();
                            handleSleepData(data);
                            indicateFinishedFetchingOperation();
                            break;
                        case 7:
                        case 8:
                        case 16:
                            sendAck(data[3], data[1], data[2], data[5]);
                            break;
                        case 12:
                            indicateStartingFetchingOperation();
                            handleDayTotalsData(data);
                            indicateFinishedFetchingOperation();
                            break;
                        case 14:
                            handleHR(data);
                            break;
                    }
                case 26:
                    switch (param) {
                        case 16:
                            handleHardwareDetails(data);
                            break;
                    }
                    sendAck(data[3], data[1], data[2], data[5]);
                    break;
                case 28:
                    switch (param) {
                        case 1:
                            handleFindPhone();
                            break;
                        case 2:
                        case 3:
                        case 4:
                            handleCamera(param);
                            break;
                        case 10:
                        case 11:
                        case 12:
                            handleMediaButton(param);
                            break;
                    }
                case 32:
                    switch (param) {
                        case 2:
                            handleDeviceInfo(data);
                            break;
                    }
                    sendAck(data[3], data[1], data[2], data[5]);
                    break;
            }
            LOG.info("Characteristic changed UUID: " + characteristicUUID);
            LOG.info("Characteristic changed service: " + characteristic.getService().getCharacteristics());
            debugPrintArray(data, "value bytes");
        }
        return false;
    }

    public void indicateFinishedFetchingOperation() {
        C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        C2505GB.signalActivityDataFinish(getDevice());
        unsetBusy();
    }

    public void indicateStartingFetchingOperation() {
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, 10, getContext());
    }

    protected void unsetBusy() {
        if (getDevice().isBusy()) {
            getDevice().unsetBusyTask();
            getDevice().sendDeviceUpdateIntent(getContext());
        }
    }

    public void handleHardwareDetails(byte[] bArr) {
        LOG.debug("FitPro hardware details");
        debugPrintArray(bArr, "Device info:");
        if (bArr.length < 20) {
            return;
        }
        int i = bArr[8];
        byte[] led = new byte[i];
        System.arraycopy(bArr, 8 + 1, led, 0, i);
        String sLED = new String(led, StandardCharsets.UTF_8);
        int start = 8 + i + 1;
        int i2 = bArr[start];
        byte[] gsensor = new byte[i2];
        System.arraycopy(bArr, start + 1, gsensor, 0, i2);
        String sGsensor = new String(gsensor, StandardCharsets.UTF_8);
        this.gbDevice.setFirmwareVersion2(sGsensor + StringUtils.SPACE + sLED);
        TransactionBuilder builder = new TransactionBuilder("notification");
        builder.write(this.writeCharacteristic, craftData((byte) 32, (byte) 2));
        builder.queue(getQueue());
    }

    public void handleHR(byte[] value) {
        LOG.debug("FitPro handle heart rate measurement");
        debugPrintArray(value, "value");
        if (value.length < 17) {
            LOG.debug("FitPro heartrate measurement payload too short");
            return;
        }
        int heartRate = value[19];
        int pressureLow = value[18];
        int pressureHigh = value[17];
        int spo2 = value[13];
        int seconds = ByteBuffer.wrap(value, 12, 4).getInt();
        sendAck(value[3], value[1], value[2], value[5]);
        if (heartRate <= 0) {
            return;
        }
        handleHR(seconds, heartRate, pressureLow, pressureHigh, spo2);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        LOG.debug("FitPro send call notification");
        TransactionBuilder builder = new TransactionBuilder("CALL");
        if (callSpec.command == 2) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try {
                outputStream.write(1);
                outputStream.write(0);
                outputStream.write(0);
                if (callSpec.name != null) {
                    outputStream.write(callSpec.name.getBytes(StandardCharsets.UTF_8));
                    outputStream.write(32);
                }
                if (callSpec.number != null) {
                    outputStream.write(callSpec.number.getBytes(StandardCharsets.UTF_8));
                    outputStream.write(32);
                }
            } catch (IOException e) {
                LOG.error("error sending call notification: " + e);
            }
            debugPrintArray(craftData((byte) 18, (byte) 17, outputStream.toByteArray()), "crafted call notify");
            writeChunkedData(builder, craftData((byte) 18, (byte) 17, outputStream.toByteArray()));
        } else {
            builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 17, (byte) 0));
        }
        builder.queue(getQueue());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        LOG.debug("FitPro on send config: " + config);
        try {
            TransactionBuilder builder = performInitialized("sendConfiguration");
            switch (config.hashCode()) {
                case -1848658368:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_END)) {
                        c = 19;
                        break;
                    }
                    c = 65535;
                    break;
                case -1639437282:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1121936374:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case -971703746:
                    if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -820369390:
                    if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case -722264051:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO)) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case -414774871:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case -383486509:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SLEEP)) {
                        c = 24;
                        break;
                    }
                    c = 65535;
                    break;
                case -383251618:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_START)) {
                        c = 26;
                        break;
                    }
                    c = 65535;
                    break;
                case -130955311:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 181500834:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 441478277:
                    if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 655550706:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 766878437:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 785763159:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE)) {
                        c = 22;
                        break;
                    }
                    c = 65535;
                    break;
                case 846416304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START)) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 874557316:
                    if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case 1007112120:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SWITCH)) {
                        c = 23;
                        break;
                    }
                    c = 65535;
                    break;
                case 1442678736:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_VIBRATION_ENABLE)) {
                        c = 21;
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case 1568877703:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_START)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case 1892030304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 1979473623:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_END)) {
                        c = 27;
                        break;
                    }
                    c = 65535;
                    break;
                case 1981250623:
                    if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 2079953130:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD_EXTENDED)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 2122804297:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_INTERVAL)) {
                        c = 25;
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
                    setLanguage(builder);
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                    setLongSitReminder(builder);
                    break;
                case 5:
                case 6:
                case 7:
                    setDisplayOnLift(builder);
                    break;
                case '\b':
                case '\t':
                case '\n':
                case 11:
                case '\f':
                    setUserData(builder);
                    break;
                case '\r':
                    setStepsGoal(builder);
                    break;
                case 14:
                case 15:
                case 16:
                    setDoNotDisturb(builder);
                    break;
                case 17:
                case 18:
                case 19:
                    setSleepTime(builder);
                    break;
                case 20:
                    setWearLocation(builder);
                    break;
                case 21:
                    setVibrations(builder);
                    break;
                case 22:
                    setNotifications(builder);
                    break;
                case 23:
                case 24:
                case 25:
                case 26:
                case 27:
                    setAutoHeartRate(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error sending configuration: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    public void sendAck(byte command_group, byte length_high, byte length_low, byte command) {
        LOG.debug(" ACKing data: " + ArrayUtils.arrayToString(new byte[]{command_group}) + StringUtils.SPACE + ArrayUtils.arrayToString(new byte[]{command}));
        TransactionBuilder builder = new TransactionBuilder("notification");
        short size = (short) (ByteBuffer.wrap(new byte[]{length_high, length_low}).getShort() + 3);
        byte[] sizeArray = ByteBuffer.allocate(2).putShort(size).array();
        builder.write(this.writeCharacteristic, new byte[]{-36, 0, 5, command_group, 1, sizeArray[0], sizeArray[1], 1});
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        LOG.debug("Hello FitPro Test function");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        LOG.debug("FitPro send weather");
        short todayMax = (short) (weatherSpec.todayMaxTemp - 273);
        short todayMin = (short) (weatherSpec.todayMinTemp - 273);
        byte weatherUnit = 0;
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            todayMax = (short) ((todayMax * 1.8f) + 32.0f);
            todayMin = (short) ((todayMin * 1.8f) + 32.0f);
            weatherUnit = 1;
        }
        byte currentConditionCode = Weather.mapToFitProCondition(weatherSpec.currentConditionCode);
        TransactionBuilder builder = new TransactionBuilder(DeviceService.EXTRA_WEATHER);
        writeChunkedData(builder, craftData((byte) 18, (byte) 32, new byte[]{(byte) todayMin, (byte) todayMax, currentConditionCode, weatherUnit}));
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        byte icon;
        LOG.debug("FitPro notification: " + notificationSpec.type);
        TransactionBuilder builder = new TransactionBuilder("notification");
        switch (notificationSpec.type) {
            case GENERIC_SMS:
                icon = 1;
                break;
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                icon = 4;
                break;
            case LINE:
                icon = 7;
                break;
            case WHATSAPP:
                icon = 8;
                break;
            case TWITTER:
                icon = 5;
                break;
            case SIGNAL:
            case VIBER:
            case CONVERSATIONS:
                icon = 2;
                break;
            case WECHAT:
            case GMAIL:
                icon = 3;
                break;
            case INSTAGRAM:
                icon = 16;
                break;
            default:
                icon = 1;
                break;
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            outputStream.write(icon);
            outputStream.write(0);
            outputStream.write(0);
            if (notificationSpec.sender != null) {
                outputStream.write(notificationSpec.sender.getBytes(StandardCharsets.UTF_8));
                outputStream.write(32);
            } else if (notificationSpec.phoneNumber != null) {
                outputStream.write(notificationSpec.phoneNumber.getBytes(StandardCharsets.UTF_8));
                outputStream.write(32);
            }
            if (notificationSpec.subject != null) {
                outputStream.write(notificationSpec.subject.getBytes(StandardCharsets.UTF_8));
                outputStream.write(32);
            }
            if (notificationSpec.body != null) {
                outputStream.write(notificationSpec.body.getBytes(StandardCharsets.UTF_8));
                outputStream.write(32);
            }
        } catch (IOException e) {
            LOG.error("FitPro error sending notification: " + e);
        }
        String output = outputStream.toString();
        if (outputStream.toString().length() > 250) {
            output = outputStream.toString().substring(0, 250);
        }
        writeChunkedData(builder, craftData((byte) 18, (byte) 18, output.getBytes(StandardCharsets.UTF_8)));
        builder.queue(getQueue());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:8:0x007d, code lost:
    
        if (r4.equals("zh") != false) goto L50;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public id.icapps.savera.service.devices.fitpro.FitProDeviceSupport setLanguage(id.icapps.savera.service.btle.TransactionBuilder r7) {
        /*
            Method dump skipped, instructions count: 372
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.fitpro.FitProDeviceSupport.setLanguage(id.icapps.savera.service.btle.TransactionBuilder):id.icapps.savera.service.devices.fitpro.FitProDeviceSupport");
    }

    public FitProDeviceSupport setUserData(TransactionBuilder builder) {
        LOG.debug("FitPro set user data");
        ActivityUser activityUser = new ActivityUser();
        int age = activityUser.getAge();
        int gender = activityUser.getGender();
        byte genderUnit = 0;
        if (gender == 1) {
            genderUnit = 1;
        }
        int heightCm = activityUser.getHeightCm();
        int weightKg = activityUser.getWeightKg();
        byte distanceUnit = 1;
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            distanceUnit = 2;
        }
        int userData = (genderUnit << 31) | (age << 24) | (heightCm << 15) | (weightKg << 5) | distanceUnit;
        byte[] data = craftData((byte) 18, (byte) 4, ByteBuffer.allocate(4).putInt(userData).array());
        builder.write(this.writeCharacteristic, data);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        indicateFinishedFetchingOperation();
        TransactionBuilder builder = new TransactionBuilder("fetch data1");
        builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.busy_task_fetch_activity_data), getContext()));
        builder.write(this.writeCharacteristic, craftData((byte) 21, (byte) 6, (byte) 1));
        builder.queue(getQueue());
    }

    public void handleDayTotalsData(byte[] value) {
        LOG.debug("FitPro handle day data length: " + value.length);
        debugPrintArray(value, "value");
        if (value.length < 10) {
            LOG.debug("FitPro payload too short");
            return;
        }
        debugPrintArray(value, "processing");
        int steps = ByteBuffer.wrap(value, 10, 4).getInt();
        int distance = ByteBuffer.wrap(value, 14, 4).getInt();
        byte[] caloriesBytes = new byte[3];
        System.arraycopy(value, 18, caloriesBytes, 0, 2);
        int calories = ByteBuffer.wrap(caloriesBytes, 0, 3).getShort();
        LOG.debug("processing day data summary, steps: " + steps + " distance: " + distance + " calories: " + calories);
        sendAck(value[3], value[1], value[2], value[5]);
    }

    public void handleBatteryInfo(BatteryInfo info) {
        LOG.debug("FitPro battery info: " + info);
        this.batteryCmd.level = (short) info.getPercentCharged();
        handleGBDeviceEvent(this.batteryCmd);
    }

    public void handleCamera(byte command) {
        C2505GB.toast(getContext(), "Camera buttons are detected but not further handled.", 0, 1);
    }

    public void handleFindPhone() {
        LOG.info("FitPro find phone");
        GBDeviceEventFindPhone deviceEventFindPhone = new GBDeviceEventFindPhone();
        deviceEventFindPhone.event = GBDeviceEventFindPhone.Event.START;
        evaluateGBDeviceEvent(deviceEventFindPhone);
    }

    public void handleMediaButton(byte command) {
        GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
        if (command == 11) {
            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
            evaluateGBDeviceEvent(deviceEventMusicControl);
        } else if (command == 12) {
            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
            evaluateGBDeviceEvent(deviceEventMusicControl);
        } else if (command == 10) {
            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
            evaluateGBDeviceEvent(deviceEventMusicControl);
        }
    }

    public FitProDeviceSupport setVibrations(TransactionBuilder builder) {
        LOG.debug("FitPro set enable vibrations");
        boolean vibrations = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_VIBRATION_ENABLE, false);
        byte[] enable = FitProConstants.VALUE_SET_DEVICE_VIBRATIONS_ENABLE;
        if (!vibrations) {
            enable = FitProConstants.VALUE_SET_DEVICE_VIBRATIONS_DISABLE;
        }
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 8, enable));
        return this;
    }

    public static void debugPrintArray(byte[] bytes, String label) {
    }

    public FitProDeviceSupport setNotifications(TransactionBuilder builder) {
        LOG.debug("FitPro set enable notifications");
        boolean notifications = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
        byte[] enable = FitProConstants.VALUE_SET_NOTIFICATIONS_ENABLE_ON;
        if (!notifications) {
            enable = FitProConstants.VALUE_SET_NOTIFICATIONS_ENABLE_OFF;
        }
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 7, enable));
        return this;
    }

    public static byte[] craftData(byte command_group, byte command) {
        return craftData(command_group, command, new byte[0]);
    }

    public static byte[] craftData(byte command_group, byte command, byte value) {
        return craftData(command_group, command, new byte[]{value});
    }

    public static byte[] craftData(byte command_group, byte command, byte[] data) {
        byte[] result = new byte[FitProConstants.DATA_TEMPLATE.length + data.length];
        System.arraycopy(FitProConstants.DATA_TEMPLATE, 0, result, 0, FitProConstants.DATA_TEMPLATE.length);
        result[1] = (byte) ((((FitProConstants.DATA_TEMPLATE.length + data.length) - 3) >> 8) & 255);
        result[2] = (byte) (((FitProConstants.DATA_TEMPLATE.length + data.length) - 3) & 255);
        result[3] = command_group;
        result[5] = command;
        result[6] = (byte) ((data.length >> 8) & 255);
        result[7] = (byte) (data.length & 255);
        System.arraycopy(data, 0, result, 8, data.length);
        debugPrintArray(result, "crafted packet");
        return result;
    }

    public void writeChunkedData(TransactionBuilder builder, byte[] data) {
        int start = 0;
        while (start < data.length) {
            int end = this.mtuSize + start;
            if (end > data.length) {
                end = data.length;
            }
            builder.write(this.writeCharacteristic, Arrays.copyOfRange(data, start, end));
            start += this.mtuSize;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        LOG.debug("FitPro set date and time");
        TransactionBuilder builder = new TransactionBuilder("Set date and time");
        setTime(builder);
        builder.queue(getQueue());
    }

    public FitProDeviceSupport setTime(TransactionBuilder builder) {
        LOG.debug("FitPro set time");
        Calendar calendar = Calendar.getInstance();
        int datetime = calendar.get(13) | ((calendar.get(1) - 2000) << 26) | ((calendar.get(2) + 1) << 22) | (calendar.get(5) << 17) | (calendar.get(11) << 12) | (calendar.get(12) << 6);
        byte[] time = craftData((byte) 18, (byte) 1, ByteBuffer.allocate(4).putInt(datetime).array());
        builder.write(this.writeCharacteristic, time);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        ArrayList<? extends Alarm> alarms2;
        boolean anyAlarmEnabled;
        LOG.debug("FitPro set alarms");
        int i = 1;
        if (alarms.toArray().length == 1 && alarms.get(0).getRepetition() == 0) {
            Alarm oneshot = alarms.get(0);
            alarms2 = (ArrayList) AlarmUtils.mergeOneshotToDeviceAlarms(this.gbDevice, (id.icapps.savera.entities.Alarm) oneshot, 7);
        } else {
            alarms2 = alarms;
        }
        try {
            TransactionBuilder builder = performInitialized("Set alarm");
            boolean anyAlarmEnabled2 = false;
            byte[] all_alarms = new byte[0];
            Iterator<? extends Alarm> it = alarms2.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                Calendar calendar = AlarmUtils.toCalendar(alarm);
                boolean anyAlarmEnabled3 = anyAlarmEnabled2 | alarm.getEnabled();
                LOG.debug("alarms: " + alarm.getPosition());
                if (alarm.getPosition() >= 8) {
                    if (alarm.getEnabled()) {
                        C2505GB.toast(getContext(), "Only 8 alarms are supported.", i, 2);
                        return;
                    }
                    return;
                }
                if (!alarm.getEnabled()) {
                    anyAlarmEnabled = anyAlarmEnabled3;
                } else {
                    anyAlarmEnabled = anyAlarmEnabled3;
                    long datetime = ((calendar.get(2) + i) << 30) | ((calendar.get(i) - 2000) << 34) | (calendar.get(5) << 25) | (calendar.get(11) << 20) | (calendar.get(12) << 14) | PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH | alarm.getRepetition();
                    byte[] single_alarm = {(byte) (datetime >> 32), (byte) (datetime >> 24), (byte) (datetime >> 16), (byte) (datetime >> 8), (byte) datetime};
                    all_alarms = org.apache.commons.lang3.ArrayUtils.addAll(all_alarms, single_alarm);
                }
                anyAlarmEnabled2 = anyAlarmEnabled;
                i = 1;
            }
            writeChunkedData(builder, craftData((byte) 18, (byte) 2, all_alarms));
            builder.queue(getQueue());
            if (anyAlarmEnabled2) {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_ok), 0, 1);
            } else {
                C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_all_alarms_disabled), 0, 1);
            }
        } catch (IOException ex) {
            C2505GB.toast(getContext(), getContext().getString(C1661R.string.user_feedback_miband_set_alarms_failed), 1, 3, ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        LOG.debug("FitPro reset flags: " + flags);
        byte[] command = craftData((byte) 29, (byte) 1);
        switch (flags) {
            case 1:
                command = craftData((byte) 29, (byte) 1);
                break;
            case 2:
                command = craftData((byte) 20, (byte) 0);
                break;
        }
        getQueue().clear();
        TransactionBuilder builder = new TransactionBuilder("resetting");
        builder.write(this.writeCharacteristic, command);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        TransactionBuilder builder = new TransactionBuilder("notification");
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 24, (byte) 1));
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean z) {
        getQueue().clear();
        LOG.debug("FitPro find device");
        TransactionBuilder transactionBuilder = new TransactionBuilder("searching");
        transactionBuilder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 11, z ? (byte) 1 : (byte) 0));
        transactionBuilder.queue(getQueue());
    }

    public FitProDeviceSupport setAutoHeartRate(TransactionBuilder transactionBuilder) {
        LOG.debug("FitPro set automatic heartrate measurements");
        boolean z = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SWITCH, false);
        LOG.info("Setting autoheartrate to " + z);
        boolean z2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SLEEP, false);
        String string = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_START, "06:00");
        String string2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_END, "23:00");
        int parseInt = Integer.parseInt(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_INTERVAL, "2"));
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        Calendar gregorianCalendar2 = GregorianCalendar.getInstance();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
        try {
            gregorianCalendar.setTime(simpleDateFormat.parse(string));
            gregorianCalendar2.setTime(simpleDateFormat.parse(string2));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        int i = (gregorianCalendar.get(11) * 60) + gregorianCalendar.get(12);
        int i2 = (gregorianCalendar2.get(11) * 60) + gregorianCalendar2.get(12);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(z ? 1 : 0);
        byteArrayOutputStream.write(z2 ? 1 : 0);
        byteArrayOutputStream.write(parseInt >> 8);
        byteArrayOutputStream.write(parseInt);
        byteArrayOutputStream.write(i >> 8);
        byteArrayOutputStream.write(i);
        byteArrayOutputStream.write(i2 >> 8);
        byteArrayOutputStream.write(i2);
        transactionBuilder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 22, byteArrayOutputStream.toByteArray()));
        return this;
    }

    public FitProDeviceSupport setLongSitReminder(TransactionBuilder builder) {
        LOG.debug("FitPro set inactivity warning");
        boolean prefLongsitSwitch = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        LOG.info("Setting long sit warning to " + prefLongsitSwitch);
        if (!prefLongsitSwitch) {
            builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 5, FitProConstants.VALUE_SET_LONG_SIT_REMINDER_OFF));
            LOG.info("Setting long sit warning to OFF");
        } else {
            String inactivity = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD_EXTENDED, "4");
            String start = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, "08:00");
            String end = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, "16:00");
            Calendar startCalendar = GregorianCalendar.getInstance();
            Calendar endCalendar = GregorianCalendar.getInstance();
            DateFormat df = new SimpleDateFormat("HH:mm");
            try {
                startCalendar.setTime(df.parse(start));
                endCalendar.setTime(df.parse(end));
            } catch (ParseException e) {
                LOG.debug("settings error: " + e);
            }
            int inactivityInt = Integer.parseInt(inactivity);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try {
                outputStream.write(FitProConstants.VALUE_SET_LONG_SIT_REMINDER_ON);
                outputStream.write(inactivityInt);
                outputStream.write(startCalendar.get(11));
                outputStream.write(endCalendar.get(11));
                outputStream.write(127);
            } catch (IOException e2) {
                LOG.error("settings error: " + e2);
            }
            builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 5, outputStream.toByteArray()));
            LOG.info("Setting long sit warning to scheduled");
        }
        return this;
    }

    public FitProDeviceSupport setDoNotDisturb(TransactionBuilder transactionBuilder) {
        LOG.debug("FitPro set DND");
        String string = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "off");
        LOG.info("Setting DND to " + string);
        boolean equals = string.equals("scheduled");
        String string2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, "22:00");
        String string3 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, "06:00");
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        Calendar gregorianCalendar2 = GregorianCalendar.getInstance();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
        try {
            gregorianCalendar.setTime(simpleDateFormat.parse(string2));
            gregorianCalendar2.setTime(simpleDateFormat.parse(string3));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        int i = (gregorianCalendar.get(11) * 60) + gregorianCalendar.get(12);
        int i2 = (gregorianCalendar2.get(11) * 60) + gregorianCalendar2.get(12);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(equals ? 1 : 0);
        byteArrayOutputStream.write(i >> 8);
        byteArrayOutputStream.write(i);
        byteArrayOutputStream.write(i2 >> 8);
        byteArrayOutputStream.write(i2);
        debugPrintArray(craftData((byte) 18, (byte) 20, byteArrayOutputStream.toByteArray()), "enable DND");
        debugPrintArray(byteArrayOutputStream.toByteArray(), "payload");
        LOG.info("Setting DND to scheduled: " + string2 + StringUtils.SPACE + string3);
        transactionBuilder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 20, byteArrayOutputStream.toByteArray()));
        LOG.info("Setting DND scheduled");
        return this;
    }

    public FitProDeviceSupport setSleepTime(TransactionBuilder transactionBuilder) {
        LOG.debug("FitPro set sleep times");
        String string = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME, "off");
        LOG.info("Setting sleep times to " + string);
        boolean equals = string.equals("scheduled");
        String string2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_START, "22:00");
        String string3 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_SLEEP_TIME_END, "06:00");
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        Calendar gregorianCalendar2 = GregorianCalendar.getInstance();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
        try {
            gregorianCalendar.setTime(simpleDateFormat.parse(string2));
            gregorianCalendar2.setTime(simpleDateFormat.parse(string3));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        int i = (gregorianCalendar.get(11) * 60) + gregorianCalendar.get(12);
        int i2 = (gregorianCalendar2.get(11) * 60) + gregorianCalendar2.get(12);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(equals ? 1 : 0);
        byteArrayOutputStream.write(i >> 8);
        byteArrayOutputStream.write(i);
        byteArrayOutputStream.write(i2 >> 8);
        byteArrayOutputStream.write(i2);
        debugPrintArray(craftData((byte) 18, (byte) 15, byteArrayOutputStream.toByteArray()), "enable sleep time");
        debugPrintArray(byteArrayOutputStream.toByteArray(), "payload");
        LOG.info("Setting sleep times scheduled: " + string2 + StringUtils.SPACE + string3);
        transactionBuilder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 15, byteArrayOutputStream.toByteArray()));
        LOG.info("Setting sleep times scheduled");
        return this;
    }

    public FitProDeviceSupport setWearLocation(TransactionBuilder builder) {
        LOG.debug("FitPro set wearing location");
        byte location = 0;
        String setLocation = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left");
        if ("right".equals(setLocation)) {
            location = 1;
        }
        builder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 6, location));
        return this;
    }

    public FitProDeviceSupport setDisplayOnLift(TransactionBuilder transactionBuilder) {
        LOG.debug("FitPro set display on lift");
        String string = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT, "off");
        boolean equals = string.equals("scheduled");
        LOG.info("Setting activate display on lift wrist to:" + string + ": " + (equals ? 1 : 0));
        String string2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_START, "08:00");
        String string3 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_DISPLAY_ON_LIFT_END, "16:00");
        Calendar gregorianCalendar = GregorianCalendar.getInstance();
        Calendar gregorianCalendar2 = GregorianCalendar.getInstance();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
        try {
            gregorianCalendar.setTime(simpleDateFormat.parse(string2));
            gregorianCalendar2.setTime(simpleDateFormat.parse(string3));
        } catch (ParseException e) {
            LOG.error("settings error: " + e);
        }
        int i = (gregorianCalendar.get(11) * 60) + gregorianCalendar.get(12);
        int i2 = (gregorianCalendar2.get(11) * 60) + gregorianCalendar2.get(12);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byteArrayOutputStream.write(equals ? 1 : 0);
        byteArrayOutputStream.write(i >> 8);
        byteArrayOutputStream.write(i);
        byteArrayOutputStream.write(i2 >> 8);
        byteArrayOutputStream.write(i2);
        debugPrintArray(craftData((byte) 18, (byte) 9, byteArrayOutputStream.toByteArray()), "enable lift display");
        debugPrintArray(byteArrayOutputStream.toByteArray(), "payload");
        LOG.info("Setting activate display on lift wrist scheduled: " + string2 + StringUtils.SPACE + string3);
        transactionBuilder.write(this.writeCharacteristic, craftData((byte) 18, (byte) 9, byteArrayOutputStream.toByteArray()));
        LOG.info("Setting activate display on lift wrist scheduled");
        return this;
    }

    public FitProDeviceSupport setStepsGoal(TransactionBuilder builder) {
        LOG.debug("FitPro set step goal");
        ActivityUser activityUser = new ActivityUser();
        int stepGoal = activityUser.getStepsGoal();
        byte[] data = craftData((byte) 18, (byte) 3, ByteBuffer.allocate(4).putInt(stepGoal).array());
        builder.write(this.writeCharacteristic, data);
        return this;
    }

    public void handleSleepData(byte[] value) {
        debugPrintArray(value, "sleep data value");
        byte[] dateArray = new byte[2];
        int i = 0;
        System.arraycopy(value, 8, dateArray, 0, 2);
        Calendar date = decodeDateTime(dateArray);
        List<FitProActivitySample> samples = new ArrayList<>();
        int i2 = 12;
        while (i2 < value.length - 3) {
            byte[] packet = new byte[4];
            System.arraycopy(value, i2, packet, i, 4);
            int data = ByteBuffer.wrap(packet).getInt();
            int activity_kind = data & 255;
            int encodedTime = data >> 16;
            int seconds = getSleepSecondsOfDay(encodedTime);
            Calendar now = (Calendar) date.clone();
            now.add(13, seconds);
            int timestamp = (int) (now.getTimeInMillis() / 1000);
            debugPrintArray(packet, "processing sleep packet");
            LOG.debug("FitPro new sleep: " + activity_kind + " seconds: " + seconds + " ts: " + timestamp + " date: " + DateTimeUtils.formatDateTime(new Date(timestamp * 1000)));
            FitProActivitySample sample = new FitProActivitySample();
            sample.setTimestamp(timestamp);
            sample.setHeartRate(-1);
            sample.setActiveTimeMinutes(15);
            sample.setRawKind(rawSleepKindToUniqueKind(activity_kind));
            samples.add(sample);
            i2 += 4;
            dateArray = dateArray;
            date = date;
            i = 0;
        }
        if (addGBActivitySamples(samples)) {
            sendAck(value[3], value[1], value[2], value[5]);
        }
    }

    public int rawSleepKindToUniqueKind(int kind) {
        return kind + 10;
    }

    public int rawActivityKindToUniqueKind(int kind) {
        return kind;
    }

    public void handleStepData(byte[] value) {
        debugPrintArray(value, "step data value");
        byte[] dateArray = new byte[2];
        int i = 8;
        int i2 = 0;
        System.arraycopy(value, 8, dateArray, 0, 2);
        Calendar date = decodeDateTime(dateArray);
        List<FitProActivitySample> samples = new ArrayList<>();
        int i3 = 12;
        while (i3 < value.length - 7) {
            byte[] packet = new byte[i];
            System.arraycopy(value, i3, packet, i2, i);
            long data = ByteBuffer.wrap(packet).getLong();
            int steps = (int) Math.abs(data >> 52);
            int calories = (int) (524287 & data);
            int activity_kind = (int) ((data >> 19) & 1);
            int duration = (int) ((data >> 48) & 15);
            byte[] dateArray2 = dateArray;
            int distance = (int) ((data >> 32) & 65535);
            int encodedTime = (int) ((data >> 21) & 2047);
            int seconds = getSecondsOfDay(encodedTime);
            Calendar now = (Calendar) date.clone();
            Calendar date2 = date;
            now.add(13, seconds);
            int timestamp = (int) (now.getTimeInMillis() / 1000);
            debugPrintArray(packet, "processing steps packet");
            LOG.debug("FitPro adding new steps: " + steps);
            FitProActivitySample sample = new FitProActivitySample();
            sample.setTimestamp(timestamp);
            sample.setHeartRate(-1);
            sample.setSteps(steps);
            sample.setDistanceMeters(Integer.valueOf(distance));
            sample.setCaloriesBurnt(Integer.valueOf(calories));
            sample.setActiveTimeMinutes(Integer.valueOf(duration));
            sample.setRawKind(rawActivityKindToUniqueKind(activity_kind));
            samples.add(sample);
            i3 += 8;
            date = date2;
            dateArray = dateArray2;
            i = 8;
            i2 = 0;
        }
        if (addGBActivitySamples(samples)) {
            sendAck(value[3], value[1], value[2], value[5]);
        }
    }

    public void addGBActivitySample(FitProActivitySample sample) {
        List<FitProActivitySample> samples = new ArrayList<>();
        samples.add(sample);
        addGBActivitySamples(samples);
    }

    private boolean addGBActivitySamples(List<FitProActivitySample> samples) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                User user = DBHelper.getUser(dbHandler.getDaoSession());
                Device device = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession());
                FitProSampleProvider provider = new FitProSampleProvider(getDevice(), dbHandler.getDaoSession());
                for (FitProActivitySample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                    return true;
                }
                return true;
            } finally {
            }
        } catch (Exception ex) {
            LOG.error("Error saving samples: " + ex);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
            return false;
        }
    }

    public void broadcastSample(FitProActivitySample sample) {
        Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
    }

    public void handleHR(int seconds, int heartRate, int pressureLow, int pressureHigh, int spo2) {
        LOG.debug("FitPro handle heart rate measurement");
        Calendar date = Calendar.getInstance();
        date.set(11, 0);
        date.set(12, 0);
        date.set(13, 0);
        date.add(13, seconds);
        LOG.debug("date: " + date);
        FitProActivitySample sample = new FitProActivitySample();
        sample.setHeartRate(heartRate);
        sample.setPressureLowMmHg(Integer.valueOf(pressureLow));
        sample.setPressureHighMmHg(Integer.valueOf(pressureHigh));
        sample.setSpo2Percent(Integer.valueOf(spo2));
        sample.setTimestamp((int) (date.getTimeInMillis() / 1000));
        sample.setRawKind(ActivityKind.ACTIVITY.getCode());
        addGBActivitySample(sample);
        broadcastSample(sample);
        C2505GB.signalActivityDataFinish(getDevice());
    }

    public void handleDayTotalsData(int steps, int distance, int calories) {
        LOG.debug("FitPro handle day total steps");
        LOG.debug("Steps: " + steps);
        LOG.debug("Distance: " + distance);
        LOG.debug("Calories: " + calories);
        Calendar dateStart = Calendar.getInstance();
        dateStart.set(11, 0);
        dateStart.set(12, 0);
        dateStart.set(13, 0);
        Calendar dateEnd = Calendar.getInstance();
        dateEnd.set(11, 23);
        dateEnd.set(12, 59);
        dateEnd.set(13, 59);
        int dayStepCount = getStepsOnDay(dateStart, dateEnd);
        int newSteps = steps - dayStepCount;
        LOG.debug("FitPro dayStepCount " + dayStepCount);
        LOG.debug("FitPro new steps " + newSteps);
    }

    private int getStepsOnDay(Calendar dayStart, Calendar dayEnd) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                FitProSampleProvider provider = new FitProSampleProvider(getDevice(), dbHandler.getDaoSession());
                List<FitProActivitySample> samples = provider.getActivitySamples((int) (dayStart.getTimeInMillis() / 1000), (int) (dayEnd.getTimeInMillis() / 1000));
                int totalSteps = 0;
                for (FitProActivitySample sample : samples) {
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

    public int getSecondsOfDay(int encodedTime) {
        int hours = (int) Math.floor((encodedTime * 15) / 60);
        int minutes = (encodedTime * 15) % 60;
        int seconds = (hours * 3600) + (minutes * 60);
        return seconds;
    }

    public int getSleepSecondsOfDay(int encodedTime) {
        int hours = (int) Math.floor(encodedTime / 60);
        int minutes = encodedTime % 60;
        int seconds = (hours * 3600) + (minutes * 60);
        return seconds;
    }

    public Calendar decodeDateTime(byte[] dateArray) {
        debugPrintArray(dateArray, "array to decode to date time");
        short dateShort = ByteBuffer.wrap(dateArray).getShort();
        int day = dateShort & 31;
        int month = (dateShort >> 5) & 15;
        int year = (dateShort >> 9) + ActivityUser.defaultUserCaloriesBurntGoal;
        Calendar date = GregorianCalendar.getInstance();
        date.set(year, month - 1, day, 0, 0, 0);
        return date;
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
