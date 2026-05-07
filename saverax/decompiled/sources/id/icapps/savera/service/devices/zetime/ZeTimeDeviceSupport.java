package id.icapps.savera.service.devices.zetime;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.devices.zetime.ZeTimeSampleProvider;
import id.icapps.savera.entities.ZeTimeActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.actions.WaitAction;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import kotlin.text.Typography;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ZeTimeDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeTimeDeviceSupport.class);
    private BluetoothGattCharacteristic ackCharacteristic;
    private int availableHeartRateData;
    private int availableSleepData;
    private int availableStepsData;
    private final GBDeviceEventBatteryInfo batteryCmd;
    private final GBDeviceEventCallControl callCmd;
    private boolean callIncoming;
    private final int eightHourOffset;
    private byte[] lastMsg;
    private final int maxMsgLength;
    private byte msgPart;
    public byte[] music;
    private final GBDeviceEventMusicControl musicCmd;
    private byte musicState;
    private BluetoothGattCharacteristic notifyCharacteristic;
    private int progressHeartRate;
    private int progressSleep;
    private int progressSteps;
    private byte[][] remindersOnWatch;
    private BluetoothGattCharacteristic replyCharacteristic;
    private String songtitle;
    private final GBDeviceEventVersionInfo versionCmd;
    private byte volume;
    private BluetoothGattCharacteristic writeCharacteristic;

    public ZeTimeDeviceSupport() {
        super(LOG);
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.musicCmd = new GBDeviceEventMusicControl();
        this.callCmd = new GBDeviceEventCallControl();
        this.eightHourOffset = 28800;
        this.maxMsgLength = 20;
        this.callIncoming = false;
        this.songtitle = null;
        this.musicState = (byte) -1;
        this.music = null;
        this.volume = (byte) 50;
        this.remindersOnWatch = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 3, 10);
        this.notifyCharacteristic = null;
        this.writeCharacteristic = null;
        this.ackCharacteristic = null;
        this.replyCharacteristic = null;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(ZeTimeConstants.UUID_SERVICE_BASE);
        addSupportedService(ZeTimeConstants.UUID_SERVICE_EXTEND);
        addSupportedService(ZeTimeConstants.UUID_SERVICE_HEART_RATE);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        this.msgPart = (byte) 0;
        this.availableStepsData = 0;
        this.availableHeartRateData = 0;
        this.availableSleepData = 0;
        this.progressSteps = 0;
        this.progressSleep = 0;
        this.progressHeartRate = 0;
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.notifyCharacteristic = getCharacteristic(ZeTimeConstants.UUID_NOTIFY_CHARACTERISTIC);
        this.writeCharacteristic = getCharacteristic(ZeTimeConstants.UUID_WRITE_CHARACTERISTIC);
        this.ackCharacteristic = getCharacteristic(ZeTimeConstants.UUID_ACK_CHARACTERISTIC);
        this.replyCharacteristic = getCharacteristic(ZeTimeConstants.UUID_REPLY_CHARACTERISTIC);
        builder.notify(this.ackCharacteristic, true);
        builder.notify(this.notifyCharacteristic, true);
        requestDeviceInfo(builder);
        requestBatteryInfo(builder);
        setUserInfo(builder);
        setUserGoals(builder);
        setLanguage(builder);
        requestActivityInfo(builder);
        synchronizeTime(builder);
        initMusicVolume(builder);
        onReadReminders(builder);
        sendUpcomingCalendarEvents(builder);
        return builder;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            TransactionBuilder builder = performInitialized("sendConfiguration");
            switch (config.hashCode()) {
                case -1982823584:
                    if (config.equals(ZeTimeConstants.PREF_SCREENTIME)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -1948623009:
                    if (config.equals(ZeTimeConstants.PREF_SOCIAL_SIGNALING)) {
                        c = 28;
                        break;
                    }
                    c = 65535;
                    break;
                case -1846932400:
                    if (config.equals(ActivityUser.PREF_USER_DISTANCE_METERS)) {
                        c = CoreConstants.LEFT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -1639437282:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END)) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case -1639431774:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_KEY)) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -1540075208:
                    if (config.equals(ZeTimeConstants.PREF_MISSED_CALL_SIGNALING)) {
                        c = 26;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299811031:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR)) {
                        c = 21;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810817:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO)) {
                        c = 17;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810645:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA)) {
                        c = 22;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810625:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU)) {
                        c = 23;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810607:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH)) {
                        c = 20;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810594:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU)) {
                        c = 18;
                        break;
                    }
                    c = 65535;
                    break;
                case -1299810517:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE)) {
                        c = 19;
                        break;
                    }
                    c = 65535;
                    break;
                case -1295323680:
                    if (config.equals(ZeTimeConstants.PREF_ACTIVITY_TRACKING)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -1253707803:
                    if (config.equals(ZeTimeConstants.PREF_SHOCK_STRENGTH)) {
                        c = '!';
                        break;
                    }
                    c = 65535;
                    break;
                case -1177133493:
                    if (config.equals(ZeTimeConstants.PREF_ANALOG_MODE)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -952807877:
                    if (config.equals(ZeTimeConstants.PREF_LOW_POWER_SIGNALING)) {
                        c = 31;
                        break;
                    }
                    c = 65535;
                    break;
                case -927357762:
                    if (config.equals(ZeTimeConstants.PREF_INACTIVITY_SIGNALING)) {
                        c = 30;
                        break;
                    }
                    c = 65535;
                    break;
                case -907133590:
                    if (config.equals(ZeTimeConstants.PREF_EMAIL_SIGNALING)) {
                        c = 27;
                        break;
                    }
                    c = 65535;
                    break;
                case -722264051:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -524086473:
                    if (config.equals(ActivityUser.PREF_USER_ACTIVETIME_MINUTES)) {
                        c = CoreConstants.RIGHT_PARENTHESIS_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case -414774871:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case -343874463:
                    if (config.equals(ZeTimeConstants.PREF_DATE_FORMAT)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -213619953:
                    if (config.equals(ZeTimeConstants.PREF_SMS_SIGNALING)) {
                        c = 24;
                        break;
                    }
                    c = 65535;
                    break;
                case -101369558:
                    if (config.equals(ZeTimeConstants.PREF_HANDMOVE_DISPLAY)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = CoreConstants.PERCENT_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 371162511:
                    if (config.equals(ZeTimeConstants.PREF_ANTI_LOSS_SIGNALING)) {
                        c = ' ';
                        break;
                    }
                    c = 65535;
                    break;
                case 598378432:
                    if (config.equals(ActivityUser.PREF_USER_SLEEP_DURATION)) {
                        c = Typography.amp;
                        break;
                    }
                    c = 65535;
                    break;
                case 676491080:
                    if (config.equals(ZeTimeConstants.PREF_CALENDAR_SIGNALING)) {
                        c = 29;
                        break;
                    }
                    c = 65535;
                    break;
                case 750839116:
                    if (config.equals(ZeTimeConstants.PREF_CALORIES_TYPE)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 753885858:
                    if (config.equals(ZeTimeConstants.PREF_ZETIME_MAX_HEARTRATE)) {
                        c = '#';
                        break;
                    }
                    c = 65535;
                    break;
                case 766878437:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START)) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case 846416304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1332624644:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 1349258321:
                    if (config.equals(ZeTimeConstants.PREF_ZETIME_HEARTRATE_ALARM)) {
                        c = '\"';
                        break;
                    }
                    c = 65535;
                    break;
                case 1410801908:
                    if (config.equals(ZeTimeConstants.PREF_ZETIME_MIN_HEARTRATE)) {
                        c = '$';
                        break;
                    }
                    c = 65535;
                    break;
                case 1500205108:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_WEARLOCATION)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1575858128:
                    if (config.equals(ActivityUser.PREF_USER_CALORIES_BURNT)) {
                        c = CoreConstants.SINGLE_QUOTE_CHAR;
                        break;
                    }
                    c = 65535;
                    break;
                case 1705232750:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                        c = 16;
                        break;
                    }
                    c = 65535;
                    break;
                case 1892030304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 2132403469:
                    if (config.equals(ZeTimeConstants.PREF_CALL_SIGNALING)) {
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
                    setWrist(builder);
                    break;
                case 1:
                    setLanguage(builder);
                    break;
                case 2:
                    setScreenTime(builder);
                    break;
                case 3:
                    setAnalogMode(builder);
                    break;
                case 4:
                    setActivityTracking(builder);
                    break;
                case 5:
                    setDisplayOnMovement(builder);
                    break;
                case 6:
                case 7:
                case '\b':
                    setDoNotDisturb(builder);
                    break;
                case '\t':
                    setCaloriesType(builder);
                    break;
                case '\n':
                    setTimeFormate(builder);
                    break;
                case 11:
                    setDateFormate(builder);
                    break;
                case '\f':
                case '\r':
                case 14:
                case 15:
                case 16:
                case 17:
                case 18:
                case 19:
                case 20:
                case 21:
                case 22:
                case 23:
                    setInactivityAlert(builder);
                    break;
                case 24:
                case 25:
                case 26:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                case ' ':
                    setSignaling(builder, config);
                    break;
                case '!':
                    setShockStrength(builder);
                case '\"':
                case '#':
                case '$':
                    setHeartRateLimits(builder);
                    break;
                case '%':
                case '&':
                case '\'':
                case '(':
                case ')':
                    setUserGoals(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error sending configuration: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        try {
            TransactionBuilder builder = performInitialized("onFindDevice");
            byte[] testSignaling = {ZeTimeConstants.CMD_PREAMBLE, -6, 113, 1, 0, (byte) (start ? 1 : 0), ZeTimeConstants.CMD_END};
            sendMsgToWatch(builder, testSignaling);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error on function onFindDevice: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        int heartRateMeasurementIntervall = seconds / 60;
        byte[] heartrate = {ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_AUTO_HEARTRATE, 113, 1, 0, (byte) heartRateMeasurementIntervall, ZeTimeConstants.CMD_END};
        try {
            TransactionBuilder builder = performInitialized("enableAutoHeartRate");
            sendMsgToWatch(builder, heartrate);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error enable auto heart rate measurement: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte[] alarmMessage;
        Iterator<? extends Alarm> it;
        TransactionBuilder builder;
        Alarm alarm;
        int i;
        ZeTimeDeviceSupport zeTimeDeviceSupport = this;
        byte[] alarmMessage2 = null;
        try {
            TransactionBuilder builder2 = zeTimeDeviceSupport.performInitialized("setAlarms");
            Prefs prefs = getDevicePrefs();
            Iterator<? extends Alarm> it2 = alarms.iterator();
            while (it2.hasNext()) {
                try {
                    Alarm alarm2 = it2.next();
                    if (zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][0] == 0) {
                        alarmMessage2 = new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REMINDERS, 113, 11, 0, 0, 4, 0, 0, 0, 0, (byte) AlarmUtils.toCalendar(alarm2).get(11), (byte) AlarmUtils.toCalendar(alarm2).get(12), (byte) alarm2.getRepetition(), (byte) (alarm2.getEnabled() ? 1 : 0), (byte) prefs.getInt(ZeTimeConstants.PREF_ALARM_SIGNALING, 11), ZeTimeConstants.CMD_END};
                        System.arraycopy(alarmMessage2, 6, zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()], 0, 10);
                        builder = builder2;
                        it = it2;
                    } else {
                        byte b = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][0];
                        byte b2 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][1];
                        byte b3 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][2];
                        byte b4 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][3];
                        byte b5 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][4];
                        byte b6 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][5];
                        byte b7 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][6];
                        byte b8 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][7];
                        byte b9 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][8];
                        alarmMessage = alarmMessage2;
                        try {
                            byte b10 = zeTimeDeviceSupport.remindersOnWatch[alarm2.getPosition()][9];
                            it = it2;
                            builder = builder2;
                            byte b11 = (byte) AlarmUtils.toCalendar(alarm2).get(11);
                            try {
                                byte b12 = (byte) AlarmUtils.toCalendar(alarm2).get(12);
                                byte repetition = (byte) alarm2.getRepetition();
                                if (alarm2.getEnabled()) {
                                    alarm = alarm2;
                                    i = 1;
                                } else {
                                    alarm = alarm2;
                                    i = 0;
                                }
                                alarmMessage2 = new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REMINDERS, 113, 21, 0, 1, b, b2, b3, b4, b5, b6, b7, b8, b9, b10, 4, 0, 0, 0, 0, b11, b12, repetition, (byte) i, (byte) prefs.getInt(ZeTimeConstants.PREF_ALARM_SIGNALING, 11), ZeTimeConstants.CMD_END};
                                zeTimeDeviceSupport = this;
                                System.arraycopy(alarmMessage2, 16, zeTimeDeviceSupport.remindersOnWatch[alarm.getPosition()], 0, 10);
                            } catch (IOException e) {
                                e = e;
                                C2505GB.toast(getContext(), "Error set alarms: " + e.getLocalizedMessage(), 1, 3);
                                return;
                            }
                        } catch (IOException e2) {
                            e = e2;
                        }
                    }
                    builder2 = builder;
                    zeTimeDeviceSupport.sendMsgToWatch(builder2, alarmMessage2);
                    it2 = it;
                } catch (IOException e3) {
                    e = e3;
                }
            }
            alarmMessage = alarmMessage2;
            builder2.queue(getQueue());
        } catch (IOException e4) {
            e = e4;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        this.songtitle = musicSpec.track;
        if (this.musicState != -1) {
            this.music = new byte[this.songtitle.getBytes(StandardCharsets.UTF_8).length + 7];
            this.music[0] = ZeTimeConstants.CMD_PREAMBLE;
            this.music[1] = -48;
            this.music[2] = Byte.MIN_VALUE;
            this.music[3] = (byte) ((this.songtitle.getBytes(StandardCharsets.UTF_8).length + 1) & 255);
            this.music[4] = (byte) ((this.songtitle.getBytes(StandardCharsets.UTF_8).length + 1) >> 8);
            this.music[5] = this.musicState;
            System.arraycopy(this.songtitle.getBytes(StandardCharsets.UTF_8), 0, this.music, 6, this.songtitle.getBytes(StandardCharsets.UTF_8).length);
            this.music[this.music.length - 1] = ZeTimeConstants.CMD_END;
            try {
                TransactionBuilder builder = performInitialized("setMusicStateInfo");
                replyMsgToWatch(builder, this.music);
                builder.queue(getQueue());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Error setting music state and info: " + e.getLocalizedMessage(), 1, 3);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        CallSpec callSpec2;
        byte[] notification;
        int subject_length;
        byte[] subject;
        int notification_length;
        Calendar time = GregorianCalendar.getInstance();
        int subject_length2 = 0;
        byte[] datetimeBytes = {(byte) ((time.get(1) / 1000) + 48), (byte) (((time.get(1) / 100) % 10) + 48), (byte) (((time.get(1) / 10) % 10) + 48), (byte) ((time.get(1) % 10) + 48), (byte) (((time.get(2) + 1) / 10) + 48), (byte) (((time.get(2) + 1) % 10) + 48), (byte) ((time.get(5) / 10) + 48), (byte) ((time.get(5) % 10) + 48), ZeTimeConstants.CMD_GET_STEP_COUNT, (byte) ((time.get(11) / 10) + 48), (byte) ((time.get(11) % 10) + 48), (byte) ((time.get(12) / 10) + 48), (byte) ((time.get(12) % 10) + 48), (byte) ((time.get(13) / 10) + 48), (byte) ((time.get(13) % 10) + 48)};
        if (this.callIncoming) {
            callSpec2 = callSpec;
        } else {
            callSpec2 = callSpec;
            if (callSpec2.command != 2) {
                return;
            }
        }
        if (callSpec2.command == 2) {
            if (callSpec2.name != null) {
                notification_length = 0 + callSpec2.name.getBytes(StandardCharsets.UTF_8).length;
                subject_length = callSpec2.name.getBytes(StandardCharsets.UTF_8).length;
                subject = new byte[subject_length];
                System.arraycopy(callSpec2.name.getBytes(StandardCharsets.UTF_8), 0, subject, 0, subject_length);
            } else if (callSpec2.number != null) {
                notification_length = 0 + callSpec2.number.getBytes(StandardCharsets.UTF_8).length;
                subject_length = callSpec2.number.getBytes(StandardCharsets.UTF_8).length;
                byte[] subject2 = new byte[subject_length];
                System.arraycopy(callSpec2.number.getBytes(StandardCharsets.UTF_8), 0, subject2, 0, subject_length);
                subject = subject2;
            } else {
                subject_length = 0;
                subject = null;
                notification_length = 0;
            }
            int notification_length2 = notification_length + datetimeBytes.length + 10;
            notification = new byte[notification_length2];
            notification[0] = ZeTimeConstants.CMD_PREAMBLE;
            notification[1] = 118;
            notification[2] = 113;
            notification[3] = (byte) ((notification_length2 - 6) & 255);
            notification[4] = (byte) ((notification_length2 - 6) >> 8);
            notification[5] = 5;
            notification[6] = 1;
            notification[7] = (byte) subject_length;
            notification[8] = 0;
            System.arraycopy(subject, 0, notification, 9, subject_length);
            System.arraycopy(datetimeBytes, 0, notification, subject_length + 9, datetimeBytes.length);
            notification[notification_length2 - 1] = ZeTimeConstants.CMD_END;
            this.callIncoming = true;
            subject_length2 = subject_length;
        } else {
            int notification_length3 = datetimeBytes.length + 10;
            notification = new byte[notification_length3];
            notification[0] = ZeTimeConstants.CMD_PREAMBLE;
            notification[1] = 118;
            notification[2] = 113;
            notification[3] = (byte) ((notification_length3 - 6) & 255);
            notification[4] = (byte) ((notification_length3 - 6) >> 8);
            notification[5] = 6;
            notification[6] = 1;
            notification[7] = 0;
            notification[8] = 0;
            System.arraycopy(datetimeBytes, 0, notification, 9, datetimeBytes.length);
            notification[notification_length3 - 1] = ZeTimeConstants.CMD_END;
            this.callIncoming = false;
        }
        try {
            TransactionBuilder builder = performInitialized("setCallState");
            sendMsgToWatch(builder, notification);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error set call state: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            TransactionBuilder builder = performInitialized("fetchActivityData");
            requestActivityInfo(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error on fetching activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        this.musicState = stateSpec.state;
        if (this.songtitle != null) {
            this.music = new byte[this.songtitle.getBytes(StandardCharsets.UTF_8).length + 7];
            this.music[0] = ZeTimeConstants.CMD_PREAMBLE;
            this.music[1] = -48;
            this.music[2] = Byte.MIN_VALUE;
            this.music[3] = (byte) ((this.songtitle.getBytes(StandardCharsets.UTF_8).length + 1) & 255);
            this.music[4] = (byte) ((this.songtitle.getBytes(StandardCharsets.UTF_8).length + 1) >> 8);
            if (stateSpec.state == 0) {
                this.music[5] = 0;
            } else {
                this.music[5] = 1;
            }
            System.arraycopy(this.songtitle.getBytes(StandardCharsets.UTF_8), 0, this.music, 6, this.songtitle.getBytes(StandardCharsets.UTF_8).length);
            this.music[this.music.length - 1] = ZeTimeConstants.CMD_END;
            try {
                TransactionBuilder builder = performInitialized("setMusicStateInfo");
                replyMsgToWatch(builder, this.music);
                builder.queue(getQueue());
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Error setting music state and info: " + e.getLocalizedMessage(), 1, 3);
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        byte[] calendarEvent = encodeCalendarEvent(calendarEventSpec.title, calendarEventSpec.timestamp, (byte) (calendarEventSpec.type + 1));
        try {
            TransactionBuilder builder = performInitialized("sendCalendarEvent");
            sendMsgToWatch(builder, calendarEvent);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error sending calendar event: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private byte[] encodeCalendarEvent(String title, int timestamp, byte opcode) {
        Calendar time = GregorianCalendar.getInstance();
        byte[] calendarEvent = new byte[title.getBytes(StandardCharsets.UTF_8).length + 16];
        time.setTimeInMillis(timestamp * 1000);
        calendarEvent[0] = ZeTimeConstants.CMD_PREAMBLE;
        calendarEvent[1] = ZeTimeConstants.CMD_PUSH_CALENDAR_DAY;
        calendarEvent[2] = 113;
        calendarEvent[3] = (byte) ((title.getBytes(StandardCharsets.UTF_8).length + 10) & 255);
        calendarEvent[4] = (byte) ((title.getBytes(StandardCharsets.UTF_8).length + 10) >> 8);
        calendarEvent[5] = opcode;
        calendarEvent[6] = (byte) (time.get(1) & 255);
        calendarEvent[7] = (byte) (time.get(1) >> 8);
        calendarEvent[8] = (byte) (time.get(2) + 1);
        calendarEvent[9] = (byte) time.get(5);
        calendarEvent[10] = (byte) (time.get(11) & 255);
        calendarEvent[11] = (byte) (time.get(12) & 255);
        calendarEvent[12] = 0;
        calendarEvent[13] = 0;
        calendarEvent[14] = (byte) title.getBytes(StandardCharsets.UTF_8).length;
        System.arraycopy(title.getBytes(StandardCharsets.UTF_8), 0, calendarEvent, 15, title.getBytes(StandardCharsets.UTF_8).length);
        calendarEvent[calendarEvent.length - 1] = ZeTimeConstants.CMD_END;
        return calendarEvent;
    }

    private void sendUpcomingCalendarEvents(TransactionBuilder builder) {
        boolean syncCalendar = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false);
        if (!syncCalendar) {
            return;
        }
        CalendarManager upcomingEvents = new CalendarManager(getContext(), getDevice().getAddress());
        List<CalendarEvent> calendarEvents = upcomingEvents.getCalendarEventList();
        int eventCount = 0;
        for (CalendarEvent calendarEvent : calendarEvents) {
            if (!calendarEvent.isAllDay()) {
                String body = calendarEvent.getTitle();
                if (body == null) {
                    body = "";
                }
                String description = calendarEvent.getDescription();
                if (description != null) {
                    body = body + " : " + description;
                }
                byte opcode = eventCount == 0 ? (byte) 1 : (byte) 2;
                byte[] message = encodeCalendarEvent(body, calendarEvent.getBeginSeconds(), opcode);
                sendMsgToWatch(builder, message);
                builder.add(new WaitAction(300));
                int eventCount2 = eventCount + 1;
                if (eventCount != 16) {
                    eventCount = eventCount2;
                } else {
                    return;
                }
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("synchronizeTime");
            synchronizeTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error setting the time: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        byte[] weather = new byte[weatherSpec.location.getBytes(StandardCharsets.UTF_8).length + 26];
        weather[0] = ZeTimeConstants.CMD_PREAMBLE;
        weather[1] = 119;
        weather[2] = 113;
        weather[3] = (byte) ((weatherSpec.location.getBytes(StandardCharsets.UTF_8).length + 20) & 255);
        weather[4] = (byte) ((weatherSpec.location.getBytes(StandardCharsets.UTF_8).length + 20) >> 8);
        weather[5] = 0;
        weather[6] = (byte) (weatherSpec.currentTemp - 273);
        weather[7] = (byte) (weatherSpec.todayMinTemp - 273);
        weather[8] = (byte) (weatherSpec.todayMaxTemp - 273);
        boolean newWeather = false;
        if (this.versionCmd.fwVersion.length() >= 24) {
            String release = this.versionCmd.fwVersion.substring(8, 12);
            String buildnumber = this.versionCmd.fwVersion.substring(this.versionCmd.fwVersion.length() - 4);
            if (release.compareTo("R1.7") > 0 || (release.compareTo("R1.7") == 0 && buildnumber.compareTo("B4.1") >= 0)) {
                newWeather = true;
            }
        } else {
            LOG.warn("We do not have a sane fw version string available, firmware too old/new?");
        }
        if (newWeather) {
            weather[9] = Weather.mapToZeTimeCondition(weatherSpec.currentConditionCode);
        } else {
            weather[9] = Weather.mapToZeTimeConditionOld(weatherSpec.currentConditionCode);
        }
        for (int forecast = 0; forecast < 3; forecast++) {
            weather[(forecast * 5) + 10] = 0;
            weather[(forecast * 5) + 11] = -1;
            weather[(forecast * 5) + 12] = (byte) (weatherSpec.forecasts.get(forecast).minTemp - 273);
            weather[(forecast * 5) + 13] = (byte) (weatherSpec.forecasts.get(forecast).maxTemp - 273);
            if (newWeather) {
                weather[(forecast * 5) + 14] = Weather.mapToZeTimeCondition(weatherSpec.forecasts.get(forecast).conditionCode);
            } else {
                weather[(forecast * 5) + 14] = Weather.mapToZeTimeConditionOld(weatherSpec.forecasts.get(forecast).conditionCode);
            }
        }
        System.arraycopy(weatherSpec.location.getBytes(StandardCharsets.UTF_8), 0, weather, 25, weatherSpec.location.getBytes(StandardCharsets.UTF_8).length);
        weather[weather.length - 1] = ZeTimeConstants.CMD_END;
        try {
            TransactionBuilder builder = performInitialized("sendWeahter");
            sendMsgToWatch(builder, weather);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error sending weather: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        int subject_length;
        byte[] subject;
        int notification_length;
        int body_length = notificationSpec.body.getBytes(StandardCharsets.UTF_8).length;
        if (body_length > 255) {
            body_length = 255;
        }
        int notification_length2 = body_length;
        Calendar time = GregorianCalendar.getInstance();
        int body_length2 = body_length;
        byte[] datetimeBytes = {(byte) ((time.get(1) / 1000) + 48), (byte) (((time.get(1) / 100) % 10) + 48), (byte) (((time.get(1) / 10) % 10) + 48), (byte) ((time.get(1) % 10) + 48), (byte) (((time.get(2) + 1) / 10) + 48), (byte) (((time.get(2) + 1) % 10) + 48), (byte) ((time.get(5) / 10) + 48), (byte) ((time.get(5) % 10) + 48), ZeTimeConstants.CMD_GET_STEP_COUNT, (byte) ((time.get(11) / 10) + 48), (byte) ((time.get(11) % 10) + 48), (byte) ((time.get(12) / 10) + 48), (byte) ((time.get(12) % 10) + 48), (byte) ((time.get(13) / 10) + 48), (byte) ((time.get(13) % 10) + 48)};
        if (notificationSpec.sender != null) {
            notification_length = notification_length2 + notificationSpec.sender.getBytes(StandardCharsets.UTF_8).length;
            int subject_length2 = notificationSpec.sender.getBytes(StandardCharsets.UTF_8).length;
            subject = new byte[subject_length2];
            System.arraycopy(notificationSpec.sender.getBytes(StandardCharsets.UTF_8), 0, subject, 0, subject_length2);
            subject_length = subject_length2;
        } else if (notificationSpec.phoneNumber != null) {
            notification_length = notification_length2 + notificationSpec.phoneNumber.getBytes(StandardCharsets.UTF_8).length;
            int subject_length3 = notificationSpec.phoneNumber.getBytes(StandardCharsets.UTF_8).length;
            subject = new byte[subject_length3];
            System.arraycopy(notificationSpec.phoneNumber.getBytes(StandardCharsets.UTF_8), 0, subject, 0, subject_length3);
            subject_length = subject_length3;
        } else if (notificationSpec.subject != null) {
            notification_length = notification_length2 + notificationSpec.subject.getBytes(StandardCharsets.UTF_8).length;
            int subject_length4 = notificationSpec.subject.getBytes(StandardCharsets.UTF_8).length;
            subject = new byte[subject_length4];
            System.arraycopy(notificationSpec.subject.getBytes(StandardCharsets.UTF_8), 0, subject, 0, subject_length4);
            subject_length = subject_length4;
        } else if (notificationSpec.title != null) {
            notification_length = notification_length2 + notificationSpec.title.getBytes(StandardCharsets.UTF_8).length;
            int subject_length5 = notificationSpec.title.getBytes(StandardCharsets.UTF_8).length;
            subject = new byte[subject_length5];
            System.arraycopy(notificationSpec.title.getBytes(StandardCharsets.UTF_8), 0, subject, 0, subject_length5);
            subject_length = subject_length5;
        } else {
            subject_length = 0;
            subject = null;
            notification_length = notification_length2;
        }
        int notification_length3 = notification_length + datetimeBytes.length + 10;
        byte[] notification = new byte[notification_length3];
        notification[0] = ZeTimeConstants.CMD_PREAMBLE;
        notification[1] = 118;
        notification[2] = 113;
        notification[3] = (byte) ((notification_length3 - 6) & 255);
        notification[4] = (byte) ((notification_length3 - 6) >> 8);
        notification[6] = 1;
        notification[7] = (byte) subject_length;
        notification[8] = (byte) body_length2;
        System.arraycopy(subject, 0, notification, 9, subject_length);
        System.arraycopy(notificationSpec.body.getBytes(StandardCharsets.UTF_8), 0, notification, subject_length + 9, body_length2);
        System.arraycopy(datetimeBytes, 0, notification, subject_length + 9 + body_length2, datetimeBytes.length);
        notification[notification_length3 - 1] = ZeTimeConstants.CMD_END;
        switch (notificationSpec.type) {
            case GENERIC_SMS:
                notification[5] = 1;
                break;
            case GENERIC_PHONE:
                notification[5] = 0;
                break;
            case GMAIL:
            case GOOGLE_INBOX:
            case MAILBOX:
            case OUTLOOK:
            case YAHOO_MAIL:
            case GENERIC_EMAIL:
                notification[5] = 3;
                break;
            case WECHAT:
                notification[5] = 7;
                break;
            case VIBER:
                notification[5] = 8;
                break;
            case WHATSAPP:
                notification[5] = 10;
                break;
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                notification[5] = 12;
                break;
            case GOOGLE_HANGOUTS:
                notification[5] = 13;
                break;
            case LINE:
                notification[5] = 20;
                break;
            case SKYPE:
                notification[5] = 21;
                break;
            case CONVERSATIONS:
            case RIOT:
            case SIGNAL:
            case WIRE:
            case TELEGRAM:
            case THREEMA:
            case KONTALK:
            case ANTOX:
            case GOOGLE_MESSENGER:
            case HIPCHAT:
            case KIK:
            case KAKAO_TALK:
            case SLACK:
                notification[5] = 15;
                break;
            case SNAPCHAT:
                notification[5] = 9;
                break;
            case INSTAGRAM:
                notification[5] = 16;
                break;
            case TWITTER:
                notification[5] = 17;
                break;
            case LINKEDIN:
                notification[5] = 18;
                break;
            case GENERIC_CALENDAR:
                notification[5] = 4;
                break;
            default:
                notification[5] = 2;
                break;
        }
        try {
            TransactionBuilder builder = performInitialized("sendNotification");
            sendMsgToWatch(builder, notification);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error sending notification: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        if (ZeTimeConstants.UUID_ACK_CHARACTERISTIC.equals(characteristicUUID)) {
            byte[] data = receiveCompleteMsg(characteristic.getValue());
            if (isMsgFormatOK(data)) {
                switch (data[1]) {
                    case -112:
                        getDisplayOnMovement(data);
                        break;
                    case -105:
                        storeActualReminders(data);
                        break;
                    case -48:
                        handleMusicControl(data);
                        break;
                    case 3:
                        handleDeviceInfo(data);
                        break;
                    case 5:
                        getDateTimeFormat(data);
                        break;
                    case 8:
                        handleBatteryInfo(data);
                        break;
                    case 10:
                        getSignaling(data);
                        break;
                    case 21:
                        getDoNotDisturb(data);
                        break;
                    case 23:
                        getAnalogMode(data);
                        break;
                    case 26:
                        getActivityTracking(data);
                        break;
                    case 37:
                        getScreenTime(data);
                        break;
                    case 49:
                        getWrist(data);
                        break;
                    case PebbleIconID.LOCATION /* 82 */:
                        handleActivityFetching(data);
                        break;
                    case 84:
                        handleStepsData(data);
                        break;
                    case PebbleIconID.RESULT_UNMUTE /* 86 */:
                        handleSleepData(data);
                        break;
                    case 92:
                        getHeartRateMeasurement(data);
                        break;
                    case 93:
                        getHeartRateLimits(data);
                        break;
                    case PebbleIconID.RESULT_UNMUTE_ALT /* 94 */:
                        getInactivityAlert(data);
                        break;
                    case 96:
                        getCaloriesType(data);
                        break;
                    case PebbleIconID.THUMBS_UP /* 97 */:
                        handleHeartRateData(data);
                        break;
                }
            }
            return true;
        }
        if (ZeTimeConstants.UUID_NOTIFY_CHARACTERISTIC.equals(characteristicUUID)) {
            byte[] data2 = receiveCompleteMsg(characteristic.getValue());
            if (isMsgFormatOK(data2)) {
                switch (data2[1]) {
                    case -48:
                        handleMusicControl(data2);
                        break;
                    case -36:
                        handleCallControl(data2);
                        break;
                }
                return true;
            }
            return false;
        }
        LOG.warn("Unhandled characteristic changed: {}", characteristicUUID);
        logMessageContent(characteristic.getValue());
        return false;
    }

    private boolean isMsgFormatOK(byte[] msg) {
        if (msg != null && msg[0] == 111 && (msg[3] != 0 || msg[4] != 0)) {
            int payloadSize = (msg[3] & 255) | ((msg[4] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
            int msgLength = payloadSize + 6;
            if (msgLength == msg.length && msg[msgLength - 1] == -113) {
                return true;
            }
        }
        return false;
    }

    private byte[] receiveCompleteMsg(byte[] msg) {
        if (this.msgPart == 0) {
            int payloadSize = ((msg[4] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[3] & 255);
            if (payloadSize > 14) {
                this.lastMsg = new byte[msg.length];
                System.arraycopy(msg, 0, this.lastMsg, 0, msg.length);
                this.msgPart = (byte) (this.msgPart + 1);
                return null;
            }
            return msg;
        }
        byte[] completeMsg = new byte[this.lastMsg.length + msg.length];
        System.arraycopy(this.lastMsg, 0, completeMsg, 0, this.lastMsg.length);
        System.arraycopy(msg, 0, completeMsg, this.lastMsg.length, msg.length);
        this.msgPart = (byte) 0;
        return completeMsg;
    }

    private void requestBatteryInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Battery Info!");
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 8, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
    }

    private void requestDeviceInfo(TransactionBuilder builder) {
        LOG.debug("Requesting Device Info!");
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 2, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 3, ZeTimeConstants.CMD_REQUEST, 1, 0, 5, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 3, ZeTimeConstants.CMD_REQUEST, 1, 0, 2, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
    }

    private void requestActivityInfo(TransactionBuilder builder) {
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 82, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
    }

    private ZeTimeDeviceSupport requestShockStrength(TransactionBuilder builder) {
        builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 16, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END});
        builder.write(this.ackCharacteristic, new byte[]{3});
        return this;
    }

    private void handleBatteryInfo(byte[] value) {
        this.batteryCmd.level = value[5];
        if (this.batteryCmd.level <= 25) {
            this.batteryCmd.state = BatteryState.BATTERY_LOW;
        } else {
            this.batteryCmd.state = BatteryState.BATTERY_NORMAL;
        }
        evaluateGBDeviceEvent(this.batteryCmd);
    }

    private void handleDeviceInfo(byte[] value) {
        value[value.length - 1] = 0;
        byte[] string = Arrays.copyOfRange(value, 6, value.length - 1);
        if (value[5] == 5) {
            this.versionCmd.fwVersion = new String(string);
        } else {
            this.versionCmd.hwVersion = new String(string);
        }
        evaluateGBDeviceEvent(this.versionCmd);
        TransactionBuilder builder = new TransactionBuilder("setDeviceInitialized");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        try {
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            LOG.error("could not set device to initzialized: ", (Throwable) e);
        }
        LOG.info("Initialization Done");
    }

    private void handleActivityFetching(byte[] msg) {
        this.availableStepsData = (msg[5] & 255) | ((msg[6] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
        this.availableSleepData = (msg[7] & 255) | ((msg[8] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
        this.availableHeartRateData = (msg[9] & 255) | ((msg[10] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
        if (this.availableStepsData > 0) {
            getStepData();
            return;
        }
        if (this.availableHeartRateData > 0) {
            getHeartRateData();
        } else if (this.availableSleepData > 0) {
            getSleepData();
        } else {
            C2505GB.signalActivityDataFinish(getDevice());
        }
    }

    private void getStepData() {
        try {
            TransactionBuilder builder = performInitialized("fetchStepData");
            builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_GET_STEP_COUNT, ZeTimeConstants.CMD_REQUEST, 2, 0, 0, 0, ZeTimeConstants.CMD_END});
            builder.write(this.ackCharacteristic, new byte[]{3});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void deleteStepData() {
        try {
            TransactionBuilder builder = performInitialized("deleteStepData");
            sendMsgToWatch(builder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_DELETE_STEP_COUNT, 113, 1, 0, 0, ZeTimeConstants.CMD_END});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error deleting activity data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void getHeartRateData() {
        try {
            TransactionBuilder builder = performInitialized("fetchHeartRateData");
            builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END});
            builder.write(this.ackCharacteristic, new byte[]{3});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching heart rate data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void deleteHeartRateData() {
        try {
            TransactionBuilder builder = performInitialized("deleteHeartRateData");
            sendMsgToWatch(builder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, 90, 113, 1, 0, 0, ZeTimeConstants.CMD_END});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error deleting heart rate data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void getSleepData() {
        try {
            TransactionBuilder builder = performInitialized("fetchSleepData");
            builder.write(this.writeCharacteristic, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_GET_SLEEP_DATA, ZeTimeConstants.CMD_REQUEST, 2, 0, 0, 0, ZeTimeConstants.CMD_END});
            builder.write(this.ackCharacteristic, new byte[]{3});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error fetching sleep data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void deleteSleepData() {
        try {
            TransactionBuilder builder = performInitialized("deleteSleepData");
            sendMsgToWatch(builder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 113, 1, 0, 0, ZeTimeConstants.CMD_END});
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error deleting sleep data: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void handleStepsData(byte[] msg) {
        ZeTimeActivitySample sample = new ZeTimeActivitySample();
        Calendar now = GregorianCalendar.getInstance();
        int timestamp = ((msg[10] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[9] << 16) & 16711680) | ((msg[8] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[7] & 255);
        sample.setTimestamp((timestamp + 28800) - ((now.get(15) / 1000) + (now.get(16) / 1000)));
        sample.setSteps(((msg[14] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[13] << 16) & 16711680) | ((msg[12] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[11] & 255));
        sample.setCaloriesBurnt(Integer.valueOf((msg[15] & 255) | ((msg[18] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[17] << 16) & 16711680) | ((msg[16] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK)));
        sample.setDistanceMeters(Integer.valueOf(((msg[22] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[21] << 16) & 16711680) | ((msg[20] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[19] & 255)));
        sample.setActiveTimeMinutes(Integer.valueOf(((msg[24] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((-16777216) & (msg[26] << 24)) | ((msg[25] << 16) & 16711680) | (msg[23] & 255)));
        sample.setRawKind(ActivityKind.ACTIVITY.getCode());
        sample.setRawIntensity(sample.getSteps());
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                sample.setUserId(DBHelper.getUser(dbHandler.getDaoSession()).getId().longValue());
                sample.setDeviceId(DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId().longValue());
                ZeTimeSampleProvider provider = new ZeTimeSampleProvider(getDevice(), dbHandler.getDaoSession());
                provider.addGBActivitySample(sample);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving steps data: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
        }
        this.progressSteps = ((msg[6] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[5] & 255);
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, (this.progressSteps * 100) / this.availableStepsData, getContext());
        if (this.progressSteps == this.availableStepsData) {
            Prefs prefs = getDevicePrefs();
            this.progressSteps = 0;
            this.availableStepsData = 0;
            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
            if (getDevice().isBusy()) {
                getDevice().unsetBusyTask();
                getDevice().sendDeviceUpdateIntent(getContext());
            }
            if (!prefs.getBoolean(ZeTimeConstants.PREF_ZETIME_DONT_DEL_ACTDATA, false)) {
                deleteStepData();
            }
            if (this.availableHeartRateData > 0) {
                getHeartRateData();
            } else if (this.availableSleepData > 0) {
                getSleepData();
            } else {
                C2505GB.signalActivityDataFinish(getDevice());
            }
        }
    }

    private void handleSleepData(byte[] msg) {
        ZeTimeActivitySample sample = new ZeTimeActivitySample();
        Calendar now = GregorianCalendar.getInstance();
        int timestamp = ((msg[10] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[9] << 16) & 16711680) | ((msg[8] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[7] & 255);
        sample.setTimestamp((timestamp + 28800) - ((now.get(15) / 1000) + (now.get(16) / 1000)));
        if (msg[11] == 0) {
            sample.setRawKind(ActivityKind.DEEP_SLEEP.getCode());
        } else if (msg[11] == 1) {
            sample.setRawKind(ActivityKind.LIGHT_SLEEP.getCode());
        } else {
            sample.setRawKind(ActivityKind.UNKNOWN.getCode());
        }
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                sample.setUserId(DBHelper.getUser(dbHandler.getDaoSession()).getId().longValue());
                sample.setDeviceId(DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId().longValue());
                ZeTimeSampleProvider provider = new ZeTimeSampleProvider(getDevice(), dbHandler.getDaoSession());
                provider.addGBActivitySample(sample);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving steps data: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
        }
        this.progressSleep = ((msg[6] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[5] & 255);
        C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, (this.progressSleep * 100) / this.availableSleepData, getContext());
        if (this.progressSleep == this.availableSleepData) {
            Prefs prefs = getDevicePrefs();
            this.progressSleep = 0;
            this.availableSleepData = 0;
            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
            if (getDevice().isBusy()) {
                getDevice().unsetBusyTask();
                C2505GB.signalActivityDataFinish(getDevice());
            }
            if (!prefs.getBoolean(ZeTimeConstants.PREF_ZETIME_DONT_DEL_ACTDATA, false)) {
                deleteSleepData();
            }
        }
    }

    private void handleHeartRateData(byte[] msg) {
        DBHandler dbHandler;
        ZeTimeActivitySample sample = new ZeTimeActivitySample();
        Calendar now = GregorianCalendar.getInstance();
        int timestamp = ((msg[10] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[9] << 16) & 16711680) | ((msg[8] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[7] & 255);
        int timestamp2 = (timestamp + 28800) - ((now.get(15) / 1000) + (now.get(16) / 1000));
        sample.setHeartRate(msg[11]);
        sample.setTimestamp(timestamp2);
        try {
            dbHandler = GBApplication.acquireDB();
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving steps data: " + ex.getLocalizedMessage(), 1, 3);
            C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
        }
        try {
            sample.setUserId(DBHelper.getUser(dbHandler.getDaoSession()).getId().longValue());
            sample.setDeviceId(DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId().longValue());
            ZeTimeSampleProvider provider = new ZeTimeSampleProvider(getDevice(), dbHandler.getDaoSession());
            provider.addGBActivitySample(sample);
            if (dbHandler != null) {
                dbHandler.close();
            }
            this.progressHeartRate = (msg[5] & 255) | ((msg[6] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
            C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, (this.progressHeartRate * 100) / this.availableHeartRateData, getContext());
            if ((((msg[4] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[3] & 255)) == 14) {
                int timestamp3 = ((msg[17] << 24) & ViewCompat.MEASURED_STATE_MASK) | ((msg[16] << 16) & 16711680) | ((msg[15] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (msg[14] & 255);
                int timestamp4 = (timestamp3 + 28800) - ((now.get(15) / 1000) + (now.get(16) / 1000));
                sample.setHeartRate(msg[18]);
                sample.setTimestamp(timestamp4);
                try {
                    dbHandler = GBApplication.acquireDB();
                    try {
                        sample.setUserId(DBHelper.getUser(dbHandler.getDaoSession()).getId().longValue());
                        sample.setDeviceId(DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId().longValue());
                        ZeTimeSampleProvider provider2 = new ZeTimeSampleProvider(getDevice(), dbHandler.getDaoSession());
                        provider2.addGBActivitySample(sample);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                    } finally {
                    }
                } catch (Exception ex2) {
                    C2505GB.toast(getContext(), "Error saving steps data: " + ex2.getLocalizedMessage(), 1, 3);
                    C2505GB.updateTransferNotification(null, "Data transfer failed", false, 0, getContext());
                }
                this.progressHeartRate = (msg[12] & 255) | ((msg[13] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK);
                C2505GB.updateTransferNotification(null, getContext().getString(C1661R.string.busy_task_fetch_activity_data), true, (this.progressHeartRate * 100) / this.availableHeartRateData, getContext());
            }
            if (this.progressHeartRate == this.availableHeartRateData) {
                Prefs prefs = getDevicePrefs();
                this.progressHeartRate = 0;
                this.availableHeartRateData = 0;
                C2505GB.updateTransferNotification(null, "", false, 100, getContext());
                if (getDevice().isBusy()) {
                    getDevice().unsetBusyTask();
                    getDevice().sendDeviceUpdateIntent(getContext());
                }
                if (!prefs.getBoolean(ZeTimeConstants.PREF_ZETIME_DONT_DEL_ACTDATA, false)) {
                    deleteHeartRateData();
                }
                if (this.availableSleepData > 0) {
                    getSleepData();
                } else {
                    C2505GB.signalActivityDataFinish(getDevice());
                }
            }
        } finally {
            if (dbHandler == null) {
                throw th;
            }
            try {
                dbHandler.close();
                throw th;
            } catch (Throwable th) {
                th.addSuppressed(th);
            }
        }
    }

    private void sendMsgToWatch(TransactionBuilder builder, byte[] msg) {
        byte[] msgpart;
        if (msg.length > 20) {
            int msgpartlength = 0;
            do {
                if (msg.length - msgpartlength < 20) {
                    msgpart = new byte[msg.length - msgpartlength];
                    System.arraycopy(msg, msgpartlength, msgpart, 0, msg.length - msgpartlength);
                    msgpartlength += msg.length - msgpartlength;
                } else {
                    msgpart = new byte[20];
                    System.arraycopy(msg, msgpartlength, msgpart, 0, 20);
                    msgpartlength += 20;
                }
                builder.write(this.writeCharacteristic, msgpart);
            } while (msgpartlength < msg.length);
        } else {
            builder.write(this.writeCharacteristic, msg);
        }
        builder.write(this.ackCharacteristic, new byte[]{3});
    }

    private void handleMusicControl(byte[] musicControlMsg) {
        if (musicControlMsg[2] == 113) {
            switch (musicControlMsg[5]) {
                case 0:
                    this.musicCmd.event = GBDeviceEventMusicControl.Event.PLAY;
                    break;
                case 1:
                    this.musicCmd.event = GBDeviceEventMusicControl.Event.PAUSE;
                    break;
                case 2:
                    this.musicCmd.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                    break;
                case 3:
                    this.musicCmd.event = GBDeviceEventMusicControl.Event.NEXT;
                    break;
                case 4:
                    if (musicControlMsg[6] > this.volume) {
                        this.musicCmd.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                        if (this.volume < 90) {
                            this.volume = (byte) (this.volume + 10);
                        }
                    } else {
                        this.musicCmd.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                        if (this.volume > 10) {
                            this.volume = (byte) (this.volume - 10);
                        }
                    }
                    try {
                        TransactionBuilder builder = performInitialized("replyMusicVolume");
                        replyMsgToWatch(builder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, -48, Byte.MIN_VALUE, 2, 0, 2, this.volume, ZeTimeConstants.CMD_END});
                        builder.queue(getQueue());
                        break;
                    } catch (IOException e) {
                        C2505GB.toast(getContext(), "Error reply the music volume: " + e.getLocalizedMessage(), 1, 3);
                        break;
                    }
            }
            evaluateGBDeviceEvent(this.musicCmd);
            return;
        }
        if (this.music != null) {
            this.music[2] = Byte.MIN_VALUE;
            try {
                TransactionBuilder builder2 = performInitialized("replyMusicState");
                replyMsgToWatch(builder2, this.music);
                builder2.queue(getQueue());
            } catch (IOException e2) {
                C2505GB.toast(getContext(), "Error reply the music state: " + e2.getLocalizedMessage(), 1, 3);
            }
        }
    }

    private void handleCallControl(byte[] callControlMsg) {
        if (callControlMsg.length == 7 && callControlMsg[2] == 113 && callControlMsg[3] == 1 && callControlMsg[4] == 0 && callControlMsg[5] == 1) {
            this.callCmd.event = GBDeviceEventCallControl.Event.REJECT;
            evaluateGBDeviceEvent(this.callCmd);
        }
    }

    private void replyMsgToWatch(TransactionBuilder builder, byte[] msg) {
        byte[] msgpart;
        if (msg.length > 20) {
            int msgpartlength = 0;
            do {
                if (msg.length - msgpartlength < 20) {
                    msgpart = new byte[msg.length - msgpartlength];
                    System.arraycopy(msg, msgpartlength, msgpart, 0, msg.length - msgpartlength);
                    msgpartlength += msg.length - msgpartlength;
                } else {
                    msgpart = new byte[20];
                    System.arraycopy(msg, msgpartlength, msgpart, 0, 20);
                    msgpartlength += 20;
                }
                builder.write(this.replyCharacteristic, msgpart);
            } while (msgpartlength < msg.length);
            return;
        }
        builder.write(this.replyCharacteristic, msg);
    }

    private void synchronizeTime(TransactionBuilder builder) {
        Calendar now = GregorianCalendar.getInstance();
        byte[] timeSync = {ZeTimeConstants.CMD_PREAMBLE, 4, 113, 12, 0, (byte) (now.get(1) & 255), (byte) (now.get(1) >> 8), (byte) (now.get(2) + 1), (byte) now.get(5), (byte) now.get(11), (byte) now.get(12), (byte) now.get(13), 0, 0, 1, (byte) ((now.get(15) / 3600000) + (now.get(16) / 3600000)), 0, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, timeSync);
    }

    private void setWrist(TransactionBuilder builder) {
        String value = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left");
        byte[] wrist = {ZeTimeConstants.CMD_PREAMBLE, 49, 113, 1, 0, 0, ZeTimeConstants.CMD_END};
        if ("right".equals(value)) {
            wrist[5] = 1;
        }
        LOG.warn("Wrist: " + ((int) wrist[5]));
        sendMsgToWatch(builder, wrist);
    }

    private void setScreenTime(TransactionBuilder builder) {
        int value = getDevicePrefs().getInt(ZeTimeConstants.PREF_SCREENTIME, 30);
        if (value > 65535) {
            C2505GB.toast(getContext(), "Value for screen on time is greater than 18h! ", 1, 3);
            value = 65535;
        } else if (value < 10) {
            C2505GB.toast(getContext(), "Value for screen on time is lesser than 10s! ", 1, 3);
            value = 10;
        }
        byte[] screentime = {ZeTimeConstants.CMD_PREAMBLE, 37, 113, 2, 0, (byte) (value & 255), (byte) (value >> 8), ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, screentime);
    }

    private void setUserInfo(TransactionBuilder builder) {
        byte gender;
        ActivityUser activityUser = new ActivityUser();
        byte gender2 = (byte) activityUser.getGender();
        int age = activityUser.getAge();
        int height = activityUser.getHeightCm();
        int weight = activityUser.getWeightKg() * 10;
        if (gender2 == 1) {
            gender = 0;
        } else if (gender2 == 0) {
            gender = 1;
        } else {
            gender = 2;
        }
        byte[] userinfo = {ZeTimeConstants.CMD_PREAMBLE, 48, 113, 5, 0, gender, (byte) age, (byte) height, (byte) (weight & 255), (byte) (weight >> 8), ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, userinfo);
    }

    private void setUserGoals(TransactionBuilder builder) {
        ActivityUser activityUser = new ActivityUser();
        int steps = activityUser.getStepsGoal() / 100;
        int calories = activityUser.getCaloriesBurntGoal();
        int distance = activityUser.getDistanceGoalMeters() / 1000;
        int sleep = activityUser.getSleepDurationGoal();
        int activeTime = activityUser.getActiveTimeGoalMinutes();
        byte[] goal_steps = {ZeTimeConstants.CMD_PREAMBLE, 80, 113, 4, 0, 0, (byte) (steps & 255), (byte) (steps >> 8), 1, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, goal_steps);
        byte[] goal_calories = new byte[goal_steps.length];
        System.arraycopy(goal_steps, 0, goal_calories, 0, goal_steps.length);
        goal_calories[5] = 1;
        goal_calories[6] = (byte) (calories & 255);
        goal_calories[7] = (byte) (calories >> 8);
        sendMsgToWatch(builder, goal_calories);
        byte[] goal_distance = new byte[goal_steps.length];
        System.arraycopy(goal_steps, 0, goal_distance, 0, goal_steps.length);
        goal_distance[5] = 2;
        goal_distance[6] = (byte) (distance & 255);
        goal_distance[7] = (byte) (distance >> 8);
        sendMsgToWatch(builder, goal_distance);
        byte[] goal_sleep = new byte[goal_steps.length];
        System.arraycopy(goal_steps, 0, goal_sleep, 0, goal_steps.length);
        goal_sleep[5] = 3;
        goal_sleep[6] = (byte) (sleep & 255);
        goal_sleep[7] = (byte) (sleep >> 8);
        sendMsgToWatch(builder, goal_sleep);
        byte[] goal_activeTime = new byte[goal_steps.length];
        System.arraycopy(goal_steps, 0, goal_activeTime, 0, goal_steps.length);
        goal_activeTime[5] = 4;
        goal_activeTime[6] = (byte) (activeTime & 255);
        goal_activeTime[7] = (byte) (activeTime >> 8);
        sendMsgToWatch(builder, goal_activeTime);
    }

    private void setHeartRateLimits(TransactionBuilder transactionBuilder) {
        DevicePrefs devicePrefs = getDevicePrefs();
        boolean z = devicePrefs.getBoolean(ZeTimeConstants.PREF_ZETIME_HEARTRATE_ALARM, false);
        sendMsgToWatch(transactionBuilder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS, 113, 3, 0, (byte) (devicePrefs.getInt(ZeTimeConstants.PREF_ZETIME_MAX_HEARTRATE, 180) & 255), (byte) (devicePrefs.getInt(ZeTimeConstants.PREF_ZETIME_MIN_HEARTRATE, 60) & 255), z ? (byte) 1 : (byte) 0, ZeTimeConstants.CMD_END});
    }

    private void initMusicVolume(TransactionBuilder builder) {
        replyMsgToWatch(builder, new byte[]{ZeTimeConstants.CMD_PREAMBLE, -48, Byte.MIN_VALUE, 2, 0, 2, this.volume, ZeTimeConstants.CMD_END});
    }

    private void setAnalogMode(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        int mode = prefs.getInt(ZeTimeConstants.PREF_ANALOG_MODE, 0);
        byte[] analog = {ZeTimeConstants.CMD_PREAMBLE, 23, 113, 1, 0, (byte) mode, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, analog);
    }

    private void setActivityTracking(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        boolean tracking = prefs.getBoolean(ZeTimeConstants.PREF_ACTIVITY_TRACKING, false);
        byte[] activity = {ZeTimeConstants.CMD_PREAMBLE, 26, 113, 1, 0, 9, ZeTimeConstants.CMD_END};
        if (tracking) {
            activity[5] = 10;
        }
        sendMsgToWatch(builder, activity);
    }

    private void setDisplayOnMovement(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        boolean movement = prefs.getBoolean(ZeTimeConstants.PREF_HANDMOVE_DISPLAY, false);
        byte[] handmove = {ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_SWITCH_SETTINGS, 113, 3, 0, 1, 14, 0, ZeTimeConstants.CMD_END};
        if (movement) {
            handmove[7] = 1;
        }
        sendMsgToWatch(builder, handmove);
    }

    private void setDoNotDisturb(TransactionBuilder builder) {
        byte[] doNotDisturb;
        Prefs prefs = getDevicePrefs();
        String scheduled = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "off");
        String dndScheduled = getContext().getString(C1661R.string.p_scheduled);
        String start = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, "22:00");
        String end = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, "07:00");
        DateFormat df_start = new SimpleDateFormat("HH:mm");
        DateFormat df_end = new SimpleDateFormat("HH:mm");
        Calendar calendar = GregorianCalendar.getInstance();
        Calendar calendar_end = GregorianCalendar.getInstance();
        try {
            calendar.setTime(df_start.parse(start));
            try {
                calendar_end.setTime(df_end.parse(end));
                doNotDisturb = new byte[]{ZeTimeConstants.CMD_PREAMBLE, 21, 113, 5, 0, 0, (byte) calendar.get(11), (byte) calendar.get(12), (byte) calendar_end.get(11), (byte) calendar_end.get(12), ZeTimeConstants.CMD_END};
                if (scheduled.equals(dndScheduled)) {
                    doNotDisturb[5] = 1;
                }
            } catch (Exception e) {
                e = e;
            }
            try {
                sendMsgToWatch(builder, doNotDisturb);
            } catch (Exception e2) {
                e = e2;
                try {
                    LOG.error("Unexpected exception in ZeTimeDeviceSupport.setDoNotDisturb: " + e.getMessage());
                } catch (Exception e3) {
                    e = e3;
                    LOG.error("Unexpected exception in ZeTimeDeviceSupport.setDoNotDisturb: " + e.getMessage());
                }
            }
        } catch (Exception e4) {
            e = e4;
        }
    }

    private void setCaloriesType(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        int type = prefs.getInt(ZeTimeConstants.PREF_CALORIES_TYPE, 0);
        byte[] calories = {ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_CALORIES_TYPE, 113, 1, 0, (byte) type, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, calories);
    }

    private void setTimeFormate(TransactionBuilder builder) {
        String timeFormat = getDevicePrefs().getTimeFormat();
        int type = 1;
        if (DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H.equals(timeFormat)) {
            type = 2;
        }
        byte[] timeformat = {ZeTimeConstants.CMD_PREAMBLE, 5, 113, 8, 0, -1, (byte) type, -1, -1, -1, -1, -1, -1, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, timeformat);
    }

    private void setDateFormate(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        int type = prefs.getInt(ZeTimeConstants.PREF_DATE_FORMAT, 0);
        byte[] dateformat = {ZeTimeConstants.CMD_PREAMBLE, 5, 113, 8, 0, (byte) type, -1, -1, -1, -1, -1, -1, -1, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, dateformat);
    }

    private void setInactivityAlert(TransactionBuilder transactionBuilder) {
        int i;
        DevicePrefs devicePrefs = getDevicePrefs();
        boolean z = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        int i2 = devicePrefs.getInt(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, 60);
        if (i2 <= 255) {
            i = i2;
        } else {
            C2505GB.toast(getContext(), "Value for inactivity threshold is greater than 255min! ", 1, 3);
            i = 255;
        }
        byte[] bArr = {ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_INACTIVITY_ALERT, 113, 8, 0, 0, (byte) i, 0, 0, 0, 0, 100, 0, ZeTimeConstants.CMD_END};
        if (z) {
            String string = devicePrefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, "06:00");
            String string2 = devicePrefs.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, "22:00");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("HH:mm");
            Calendar gregorianCalendar = GregorianCalendar.getInstance();
            Calendar gregorianCalendar2 = GregorianCalendar.getInstance();
            bArr[5] = (byte) (((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU, false) ? 1 : 0) << 6) | 128 | (devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO, false) ? 1 : 0) | ((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU, false) ? 1 : 0) << 1) | ((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE, false) ? 1 : 0) << 2) | ((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH, false) ? 1 : 0) << 3) | ((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR, false) ? 1 : 0) << 4) | ((devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA, false) ? 1 : 0) << 5));
            try {
                gregorianCalendar.setTime(simpleDateFormat.parse(string));
                try {
                    gregorianCalendar2.setTime(simpleDateFormat2.parse(string2));
                    bArr[7] = (byte) gregorianCalendar.get(11);
                    bArr[8] = (byte) gregorianCalendar.get(12);
                    bArr[9] = (byte) gregorianCalendar2.get(11);
                    bArr[10] = (byte) gregorianCalendar2.get(12);
                } catch (Exception e) {
                    LOG.error("Unexpected exception in ZeTimeDeviceSupport.setInactivityAlert: " + e.getMessage());
                }
            } catch (Exception e2) {
                LOG.error("Unexpected exception in ZeTimeDeviceSupport.setInactivityAlert: " + e2.getMessage());
            }
        }
        sendMsgToWatch(transactionBuilder, bArr);
    }

    private void setShockStrength(TransactionBuilder builder) {
        Prefs prefs = getDevicePrefs();
        int shockStrength = prefs.getInt(ZeTimeConstants.PREF_SHOCK_STRENGTH, 255);
        byte[] strength = {ZeTimeConstants.CMD_PREAMBLE, 16, 113, 1, 0, (byte) shockStrength, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, strength);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void setSignaling(TransactionBuilder builder, String signalingType) {
        char c;
        byte typeByte;
        int signalTypeDefault;
        Prefs prefs = getDevicePrefs();
        switch (signalingType.hashCode()) {
            case -1948623009:
                if (signalingType.equals(ZeTimeConstants.PREF_SOCIAL_SIGNALING)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case -1540075208:
                if (signalingType.equals(ZeTimeConstants.PREF_MISSED_CALL_SIGNALING)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -952807877:
                if (signalingType.equals(ZeTimeConstants.PREF_LOW_POWER_SIGNALING)) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -927357762:
                if (signalingType.equals(ZeTimeConstants.PREF_INACTIVITY_SIGNALING)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -907133590:
                if (signalingType.equals(ZeTimeConstants.PREF_EMAIL_SIGNALING)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -213619953:
                if (signalingType.equals(ZeTimeConstants.PREF_SMS_SIGNALING)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 371162511:
                if (signalingType.equals(ZeTimeConstants.PREF_ANTI_LOSS_SIGNALING)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 676491080:
                if (signalingType.equals(ZeTimeConstants.PREF_CALENDAR_SIGNALING)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 2132403469:
                if (signalingType.equals(ZeTimeConstants.PREF_CALL_SIGNALING)) {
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
                typeByte = 4;
                signalTypeDefault = 2;
                break;
            case 1:
                typeByte = 2;
                signalTypeDefault = 13;
                break;
            case 2:
                typeByte = 3;
                signalTypeDefault = 12;
                break;
            case 3:
                typeByte = 6;
                signalTypeDefault = 12;
                break;
            case 4:
                typeByte = 5;
                signalTypeDefault = 12;
                break;
            case 5:
                typeByte = 7;
                signalTypeDefault = 12;
                break;
            case 6:
                typeByte = 8;
                signalTypeDefault = 12;
                break;
            case 7:
                typeByte = 9;
                signalTypeDefault = 4;
                break;
            case '\b':
                typeByte = 0;
                signalTypeDefault = 13;
                break;
            default:
                LOG.error("Unknown signaling type {}", signalingType);
                return;
        }
        int signalType = prefs.getInt(signalingType, signalTypeDefault);
        byte[] signaling = {ZeTimeConstants.CMD_PREAMBLE, 10, 113, 2, 0, typeByte, (byte) signalType, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, signaling);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        try {
            TransactionBuilder builder = performInitialized("readConfiguration");
            if (!getDevice().isBusy()) {
                getDevice().setBusyTask("readConfiguration");
            }
            byte[] configRead1 = {ZeTimeConstants.CMD_PREAMBLE, 5, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END};
            sendMsgToWatch(builder, configRead1);
            byte[] configRead2 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead2, 0, configRead1.length);
            configRead2[1] = 10;
            sendMsgToWatch(builder, configRead2);
            byte[] configRead3 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead3, 0, configRead1.length);
            configRead3[1] = 21;
            sendMsgToWatch(builder, configRead3);
            byte[] configRead4 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead4, 0, configRead1.length);
            configRead4[1] = 23;
            sendMsgToWatch(builder, configRead4);
            byte[] configRead5 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead5, 0, configRead1.length);
            configRead5[1] = 26;
            sendMsgToWatch(builder, configRead5);
            byte[] configRead6 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead6, 0, configRead1.length);
            configRead6[1] = 37;
            sendMsgToWatch(builder, configRead6);
            byte[] configRead7 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead7, 0, configRead1.length);
            configRead7[1] = 49;
            sendMsgToWatch(builder, configRead7);
            byte[] configRead8 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead8, 0, configRead1.length);
            configRead8[1] = ZeTimeConstants.CMD_AUTO_HEARTRATE;
            sendMsgToWatch(builder, configRead8);
            byte[] configRead9 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead9, 0, configRead1.length);
            configRead9[1] = ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS;
            sendMsgToWatch(builder, configRead9);
            byte[] configRead10 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead10, 0, configRead1.length);
            configRead10[1] = ZeTimeConstants.CMD_INACTIVITY_ALERT;
            sendMsgToWatch(builder, configRead10);
            byte[] configRead11 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead11, 0, configRead1.length);
            configRead11[1] = ZeTimeConstants.CMD_CALORIES_TYPE;
            sendMsgToWatch(builder, configRead11);
            byte[] configRead12 = new byte[configRead1.length];
            System.arraycopy(configRead1, 0, configRead12, 0, configRead1.length);
            configRead12[1] = ZeTimeConstants.CMD_SWITCH_SETTINGS;
            sendMsgToWatch(builder, configRead12);
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error reading configuration: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void onReadReminders(TransactionBuilder builder) {
        byte[] reminders = {ZeTimeConstants.CMD_PREAMBLE, ZeTimeConstants.CMD_REMINDERS, ZeTimeConstants.CMD_REQUEST, 1, 0, 0, ZeTimeConstants.CMD_END};
        sendMsgToWatch(builder, reminders);
    }

    private void getDateTimeFormat(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putString(ZeTimeConstants.PREF_DATE_FORMAT, Integer.toString(msg[5]));
        String timeFormat = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H;
        if (msg[6] == 2) {
            timeFormat = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H;
        }
        prefs.putString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, timeFormat);
        prefs.apply();
    }

    private void getSignaling(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putString(ZeTimeConstants.PREF_ANTI_LOSS_SIGNALING, Integer.toString(msg[5]));
        prefs.putString(ZeTimeConstants.PREF_CALL_SIGNALING, Integer.toString(msg[7]));
        prefs.putString(ZeTimeConstants.PREF_MISSED_CALL_SIGNALING, Integer.toString(msg[8]));
        prefs.putString(ZeTimeConstants.PREF_SMS_SIGNALING, Integer.toString(msg[9]));
        prefs.putString(ZeTimeConstants.PREF_SOCIAL_SIGNALING, Integer.toString(msg[10]));
        prefs.putString(ZeTimeConstants.PREF_EMAIL_SIGNALING, Integer.toString(msg[11]));
        prefs.putString(ZeTimeConstants.PREF_CALENDAR_SIGNALING, Integer.toString(msg[12]));
        prefs.putString(ZeTimeConstants.PREF_INACTIVITY_SIGNALING, Integer.toString(msg[13]));
        prefs.putString(ZeTimeConstants.PREF_LOW_POWER_SIGNALING, Integer.toString(msg[14]));
        prefs.apply();
    }

    private void getDoNotDisturb(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        String starttime = String.format("%02d:%02d", Byte.valueOf(msg[6]), Byte.valueOf(msg[7]));
        String endtime = String.format("%02d:%02d", Byte.valueOf(msg[8]), Byte.valueOf(msg[9]));
        if (1 == msg[5]) {
            prefs.putString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "scheduled");
        } else {
            prefs.putString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "off");
        }
        prefs.putString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, starttime);
        prefs.putString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, endtime);
        prefs.apply();
    }

    private void getAnalogMode(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putString(ZeTimeConstants.PREF_ANALOG_MODE, Integer.toString(msg[5]));
        prefs.apply();
    }

    private void getActivityTracking(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putBoolean(ZeTimeConstants.PREF_ACTIVITY_TRACKING, 1 != msg[6]);
        prefs.apply();
    }

    private void getScreenTime(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putString(ZeTimeConstants.PREF_SCREENTIME, Integer.toString(msg[5] | (msg[6] << 8)));
        prefs.apply();
    }

    private void getWrist(byte[] msg) {
        SharedPreferences.Editor prefs = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).edit();
        if (msg[5] == 0) {
            prefs.putString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "left");
        } else if (1 == msg[5]) {
            prefs.putString(DeviceSettingsPreferenceConst.PREF_WEARLOCATION, "right");
        }
        prefs.apply();
    }

    private void getHeartRateMeasurement(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.putString("heartrate_measurement_interval", Integer.toString(msg[5] * Message.MESSAGE_TRAILER));
        prefs.apply();
    }

    private void getHeartRateLimits(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        prefs.apply();
    }

    private void getInactivityAlert(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        String starttime = String.format("%02d:%02d", Byte.valueOf(msg[7]), Byte.valueOf(msg[8]));
        String endtime = String.format("%02d:%02d", Byte.valueOf(msg[9]), Byte.valueOf(msg[10]));
        prefs.putString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, Integer.toString(msg[6]));
        if (msg[5] != 0) {
            prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, true);
            prefs.putString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, starttime);
            prefs.putString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, endtime);
            if ((msg[5] & 1) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_MO, false);
            }
            if ((2 & msg[5]) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TU, false);
            }
            if ((msg[5] & 4) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_WE, false);
            }
            if ((8 & msg[5]) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_TH, false);
            }
            if ((msg[5] & 16) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_FR, false);
            }
            if ((msg[5] & 32) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SA, false);
            }
            if ((msg[5] & 64) != 0) {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU, true);
            } else {
                prefs.putBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_SU, false);
            }
        }
        prefs.apply();
    }

    private void getCaloriesType(byte[] msg) {
        SharedPreferences prefs = getDevicePrefs().getPreferences();
        SharedPreferences.Editor myedit = prefs.edit();
        myedit.putString(ZeTimeConstants.PREF_CALORIES_TYPE, Integer.toString(msg[5]));
        myedit.apply();
    }

    private void getDisplayOnMovement(byte[] msg) {
        SharedPreferences.Editor prefs = getDevicePrefs().getPreferences().edit();
        if ((msg[6] & 64) != 0) {
            prefs.putBoolean(ZeTimeConstants.PREF_HANDMOVE_DISPLAY, true);
        } else {
            prefs.putBoolean(ZeTimeConstants.PREF_HANDMOVE_DISPLAY, false);
        }
        prefs.apply();
        if (getDevice().isBusy()) {
            getDevice().unsetBusyTask();
            getDevice().sendDeviceUpdateIntent(getContext());
        }
    }

    private void storeActualReminders(byte[] msg) {
        if (msg[3] == 11) {
            System.arraycopy(msg, 6, this.remindersOnWatch[msg[5] - 1], 0, 10);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void setLanguage(TransactionBuilder builder) {
        char c;
        String localeString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        byte[] languageMsg = {ZeTimeConstants.CMD_PREAMBLE, 11, 113, 1, 0, 0, ZeTimeConstants.CMD_END};
        if (localeString == null || localeString.equals("auto")) {
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            if (country == null) {
                country = language;
            }
            localeString = language + "_" + country.toUpperCase();
        }
        String substring = localeString.substring(0, 2);
        switch (substring.hashCode()) {
            case 3121:
                if (substring.equals("ar")) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case 3184:
                if (substring.equals("cs")) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 3201:
                if (substring.equals("de")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 3239:
                if (substring.equals("el")) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case 3241:
                if (substring.equals("en")) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 3246:
                if (substring.equals("es")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 3276:
                if (substring.equals("fr")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 3325:
                if (substring.equals("he")) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 3371:
                if (substring.equals("it")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 3383:
                if (substring.equals("ja")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 3428:
                if (substring.equals("ko")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 3518:
                if (substring.equals("nl")) {
                    c = 11;
                    break;
                }
                c = 65535;
                break;
            case 3580:
                if (substring.equals("pl")) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 3588:
                if (substring.equals("pt")) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 3651:
                if (substring.equals("ru")) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 3683:
                if (substring.equals("sv")) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case 3700:
                if (substring.equals("th")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 3886:
                if (substring.equals("zh")) {
                    c = 0;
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
                if (localeString.equals("zh_CN")) {
                    languageMsg[5] = 1;
                    break;
                } else {
                    languageMsg[5] = 2;
                    break;
                }
            case 1:
                languageMsg[5] = 3;
                break;
            case 2:
                languageMsg[5] = 4;
                break;
            case 3:
                languageMsg[5] = 5;
                break;
            case 4:
                languageMsg[5] = 6;
                break;
            case 5:
                languageMsg[5] = 7;
                break;
            case 6:
                languageMsg[5] = 8;
                break;
            case 7:
                languageMsg[5] = 9;
                break;
            case '\b':
                languageMsg[5] = 10;
                break;
            case '\t':
                languageMsg[5] = 11;
                break;
            case '\n':
                languageMsg[5] = 12;
                break;
            case 11:
                languageMsg[5] = 13;
                break;
            case '\f':
                languageMsg[5] = 14;
                break;
            case '\r':
                languageMsg[5] = 15;
                break;
            case 14:
                languageMsg[5] = 16;
                break;
            case 15:
                languageMsg[5] = 17;
                break;
            case 16:
                languageMsg[5] = 18;
                break;
            default:
                languageMsg[5] = 0;
                break;
        }
        sendMsgToWatch(builder, languageMsg);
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
