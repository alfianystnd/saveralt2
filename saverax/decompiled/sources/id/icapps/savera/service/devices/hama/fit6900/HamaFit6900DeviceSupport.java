package id.icapps.savera.service.devices.hama.fit6900;

import android.bluetooth.BluetoothGattCharacteristic;
import android.content.SharedPreferences;
import android.os.Handler;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.hama.fit6900.HamaFit6900Constants;
import id.icapps.savera.devices.hama.fit6900.Message;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public final class HamaFit6900DeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HamaFit6900DeviceSupport.class);
    private final Handler findPhoneStopNotificationHandler;
    private int notificationCount;
    private BluetoothGattCharacteristic writeCharacteristic;

    public HamaFit6900DeviceSupport() {
        super(LOG);
        this.notificationCount = 0;
        this.findPhoneStopNotificationHandler = new Handler();
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(HamaFit6900Constants.UUID_SERVICE_RXTX);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        this.writeCharacteristic = getCharacteristic(HamaFit6900Constants.UUID_CHARACTERISTIC_TX);
        builder.notify(getCharacteristic(HamaFit6900Constants.UUID_CHARACTERISTIC_RX), true);
        builder.setCallback(this);
        builder.write(this.writeCharacteristic, Message.encodeGetBatteryStatus());
        builder.write(this.writeCharacteristic, Message.encodeGetFirmwareVersion());
        if (GBApplication.getPrefs().getBoolean("datetime_synconconnect", true)) {
            builder.write(this.writeCharacteristic, makeSetDateTimeMessage());
        }
        builder.write(this.writeCharacteristic, makeSetSystemDataMessage());
        builder.write(this.writeCharacteristic, makeSetUnitMessage());
        builder.write(this.writeCharacteristic, makeSetUserInfoMessage());
        builder.write(this.writeCharacteristic, makeSetAutoHeartRate());
        builder.write(this.writeCharacteristic, makeSetDoNotDisturbMessage());
        builder.write(this.writeCharacteristic, makeSetHydrationReminderMessage());
        builder.write(this.writeCharacteristic, makeSetLiftWristMessage());
        builder.write(this.writeCharacteristic, Message.encodeSetAlarms(new ArrayList(DBHelper.getAlarms(this.gbDevice))));
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        return builder;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case -2111645754:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case -2009392839:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH)) {
                    c = 15;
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
            case -971703746:
                if (config.equals(ActivityUser.PREF_USER_HEIGHT_CM)) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case -820369390:
                if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -722264051:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO)) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -414774871:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END)) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case -383251618:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_START)) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case 305136394:
                if (config.equals("fitness_goal")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 441478277:
                if (config.equals(ActivityUser.PREF_USER_GENDER)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 655550706:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT)) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case 846416304:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START)) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case 874557316:
                if (config.equals(ActivityUser.PREF_USER_DATE_OF_BIRTH)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 1007112120:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SWITCH)) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 1332624644:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1979473623:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_END)) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 1981250623:
                if (config.equals(ActivityUser.PREF_USER_WEIGHT_KG)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 2122804297:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_INTERVAL)) {
                    c = 11;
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
            case 1:
                sendMessage("update-language+timeformat", makeSetSystemDataMessage());
                return;
            case 2:
                sendMessage("update-units", makeSetUnitMessage());
                return;
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
                sendMessage("update-user-info", makeSetUserInfoMessage());
                return;
            case '\b':
            case '\t':
            case '\n':
            case 11:
                byte[] msg = makeSetAutoHeartRate();
                if (msg != null) {
                    sendMessage("update-auto-heart-rate", msg);
                    return;
                }
                return;
            case '\f':
            case '\r':
            case 14:
                byte[] msg2 = makeSetDoNotDisturbMessage();
                if (msg2 != null) {
                    sendMessage("update-do-not-disturb", msg2);
                    return;
                }
                return;
            case 15:
            case 16:
                byte[] msg3 = makeSetHydrationReminderMessage();
                if (msg3 != null) {
                    sendMessage("update-hydration-reminder", msg3);
                    return;
                }
                return;
            case 17:
                sendMessage("update-lift-wrist", makeSetLiftWristMessage());
                return;
            default:
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:54:0x00be A[RETURN] */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean onCharacteristicChanged(android.bluetooth.BluetoothGatt r11, android.bluetooth.BluetoothGattCharacteristic r12) {
        /*
            r10 = this;
            boolean r0 = super.onCharacteristicChanged(r11, r12)
            r1 = 1
            if (r0 == 0) goto L8
            return r1
        L8:
            java.util.UUID r0 = r12.getUuid()
            java.util.UUID r2 = id.icapps.savera.devices.hama.fit6900.HamaFit6900Constants.UUID_CHARACTERISTIC_RX
            boolean r0 = r0.equals(r2)
            r2 = 0
            if (r0 != 0) goto L16
            return r2
        L16:
            byte[] r0 = r12.getValue()
            id.icapps.savera.devices.hama.fit6900.Message$CommandMessage r3 = id.icapps.savera.devices.hama.fit6900.Message.decodeCommandMessage(r0)
            if (r3 != 0) goto L21
            return r2
        L21:
            byte[] r4 = r3.cmdArgs
            int r5 = r3.cmd
            switch(r5) {
                case 1: goto L8c;
                case 2: goto L85;
                case 3: goto L28;
                case 4: goto L68;
                case 5: goto L5d;
                case 6: goto L56;
                case 7: goto L28;
                case 8: goto L28;
                case 9: goto L4f;
                case 10: goto L47;
                case 11: goto L28;
                case 12: goto L28;
                case 13: goto L2a;
                default: goto L28;
            }
        L28:
            goto Lbe
        L2a:
            int r5 = r3.key
            switch(r5) {
                case 2: goto L43;
                case 3: goto L2f;
                case 4: goto L3d;
                case 5: goto L3d;
                case 6: goto L37;
                case 7: goto L31;
                default: goto L2f;
            }
        L2f:
            goto Lbe
        L31:
            id.icapps.savera.deviceevents.GBDeviceEventMusicControl$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventMusicControl.Event.NEXT
            r10.handleMusicControl(r2)
            return r1
        L37:
            id.icapps.savera.deviceevents.GBDeviceEventMusicControl$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventMusicControl.Event.PREVIOUS
            r10.handleMusicControl(r2)
            return r1
        L3d:
            id.icapps.savera.deviceevents.GBDeviceEventMusicControl$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventMusicControl.Event.PLAYPAUSE
            r10.handleMusicControl(r2)
            return r1
        L43:
            r10.handleCallReject()
            return r1
        L47:
            int r1 = r3.key
            switch(r1) {
                case 171: goto L4d;
                default: goto L4c;
            }
        L4c:
            goto L4e
        L4d:
        L4e:
            goto Lbe
        L4f:
            int r5 = r3.key
            switch(r5) {
                case 146: goto L55;
                default: goto L54;
            }
        L54:
            goto Lbe
        L55:
            return r1
        L56:
            int r5 = r3.key
            switch(r5) {
                case 96: goto L5c;
                case 100: goto L5c;
                default: goto L5b;
            }
        L5b:
            goto Lbe
        L5c:
            return r1
        L5d:
            int r5 = r3.key
            switch(r5) {
                case 80: goto L67;
                case 81: goto L63;
                default: goto L62;
            }
        L62:
            goto Lbe
        L63:
            r10.handleFindPhone(r1)
            return r1
        L67:
            return r1
        L68:
            int r5 = r3.key
            switch(r5) {
                case 65: goto L81;
                case 70: goto L7b;
                case 71: goto L75;
                case 72: goto L6f;
                case 74: goto L6e;
                default: goto L6d;
            }
        L6d:
            goto Lbe
        L6e:
            return r1
        L6f:
            id.icapps.savera.deviceevents.GBDeviceEventCameraRemote$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventCameraRemote.Event.CLOSE_CAMERA
            r10.handleCameraRemote(r2)
            return r1
        L75:
            id.icapps.savera.deviceevents.GBDeviceEventCameraRemote$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventCameraRemote.Event.TAKE_PICTURE
            r10.handleCameraRemote(r2)
            return r1
        L7b:
            id.icapps.savera.deviceevents.GBDeviceEventCameraRemote$Event r2 = id.icapps.savera.deviceevents.GBDeviceEventCameraRemote.Event.OPEN_CAMERA
            r10.handleCameraRemote(r2)
            return r1
        L81:
            r10.handleBatteryStatus(r4)
            return r1
        L85:
            int r5 = r3.key
            switch(r5) {
                case 1: goto L8b;
                case 32: goto L8b;
                case 33: goto L8b;
                case 35: goto L8b;
                case 39: goto L8b;
                case 40: goto L8b;
                default: goto L8a;
            }
        L8a:
            goto Lbe
        L8b:
            return r1
        L8c:
            int r5 = r3.key
            switch(r5) {
                case 19: goto L92;
                default: goto L91;
            }
        L91:
            goto Lbe
        L92:
            r5 = r4[r2]
            r5 = r5 & 255(0xff, float:3.57E-43)
            java.lang.Integer r5 = java.lang.Integer.valueOf(r5)
            r6 = r4[r1]
            r6 = r6 & 255(0xff, float:3.57E-43)
            java.lang.Integer r6 = java.lang.Integer.valueOf(r6)
            r7 = 2
            r8 = r4[r7]
            r8 = r8 & 255(0xff, float:3.57E-43)
            java.lang.Integer r8 = java.lang.Integer.valueOf(r8)
            r9 = 3
            java.lang.Object[] r9 = new java.lang.Object[r9]
            r9[r2] = r5
            r9[r1] = r6
            r9[r7] = r8
            java.lang.String r2 = "%d.%d.%d"
            java.lang.String r2 = java.lang.String.format(r2, r9)
            r10.handleFirmwareVersion(r2)
            return r1
        Lbe:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.hama.fit6900.HamaFit6900DeviceSupport.onCharacteristicChanged(android.bluetooth.BluetoothGatt, android.bluetooth.BluetoothGattCharacteristic):boolean");
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        if (!getDevicePrefsNotificationEnabled()) {
            return;
        }
        Message.NotificationType type = Message.NotificationType.UNKNOWN;
        switch (notificationSpec.type) {
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                type = Message.NotificationType.FACEBOOK;
                break;
            case GENERIC_SMS:
                type = Message.NotificationType.SMS;
                break;
            case INSTAGRAM:
                type = Message.NotificationType.INSTAGRAM;
                break;
            case LINKEDIN:
                type = Message.NotificationType.LINKEDIN;
                break;
            case TWITTER:
                type = Message.NotificationType.TWITTER;
                break;
            case WHATSAPP:
                type = Message.NotificationType.WHATSAPP;
                break;
        }
        String notificationMsg = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        String uniqueTaskName = "notification" + this.notificationCount;
        this.notificationCount++;
        sendMessage(uniqueTaskName, Message.encodeShowNotification(type, notificationMsg));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        sendMessage("set-datetime", makeSetDateTimeMessage());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        sendMessage("set-alarms", Message.encodeSetAlarms(alarms));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 1:
                sendMessage("notification-call-accept", Message.encodeShowNotification(Message.NotificationType.CALL_ACCEPT, ""));
                return;
            case 2:
                if (getDevicePrefsNotificationEnabled()) {
                    String text = StringUtils.getFirstOf(callSpec.name, callSpec.number);
                    sendMessage("notification-call-incoming", Message.encodeShowNotification(Message.NotificationType.INCOMING_CALL, text));
                    return;
                }
                return;
            case 3:
            case 5:
            default:
                return;
            case 4:
            case 6:
                sendMessage("notification-call-reject", Message.encodeShowNotification(Message.NotificationType.CALL_REJECT, ""));
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (start) {
            sendMessage("find-device", Message.encodeFindDevice());
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    private boolean sendMessage(String taskName, byte[] message) {
        try {
            TransactionBuilder builder = performInitialized(taskName);
            builder.write(this.writeCharacteristic, message);
            builder.queue(getQueue());
            return true;
        } catch (IOException ex) {
            LOG.error(taskName, (Throwable) ex);
            return false;
        }
    }

    private boolean getDevicePrefsNotificationEnabled() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        return prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_ENABLE, false);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private Message.TimeFormat getDevicePrefsTimeFormat() {
        char c;
        String timeFormat = getDevicePrefs().getTimeFormat();
        switch (timeFormat.hashCode()) {
            case 49766:
                if (timeFormat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 92877504:
                if (timeFormat.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H)) {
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
                Message.TimeFormat timeFormat2 = Message.TimeFormat.Format24H;
                return timeFormat2;
            case 1:
                Message.TimeFormat timeFormat3 = Message.TimeFormat.Format12H;
                return timeFormat3;
            default:
                return null;
        }
    }

    private byte[] makeSetDateTimeMessage() {
        return Message.encodeSetDateTime(Calendar.getInstance(), getDevicePrefsTimeFormat());
    }

    private byte[] makeSetSystemDataMessage() {
        String language;
        String country;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        String localeString = prefs.getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, "auto");
        if (localeString.equals("auto")) {
            language = Locale.getDefault().getLanguage();
            country = Locale.getDefault().getCountry();
        } else {
            language = localeString.substring(0, 2);
            country = localeString.substring(3, 5);
        }
        return Message.encodeSetSystemData(language, country, getDevicePrefsTimeFormat());
    }

    private byte[] makeSetUnitMessage() {
        Prefs prefs = GBApplication.getPrefs();
        String unit = prefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, "metric");
        return Message.encodeSetUnit(unit.equals("metric"));
    }

    private byte[] makeSetUserInfoMessage() {
        ActivityUser activityUser = new ActivityUser();
        return Message.encodeSetUserInfo(activityUser.getGender() == 1 ? Message.Gender.MALE : Message.Gender.FEMALE, activityUser.getAge(), activityUser.getHeightCm(), activityUser.getWeightKg(), activityUser.getStepsGoal());
    }

    private byte[] makeSetDoNotDisturbMessage() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        String enabled = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, "off");
        if (!enabled.equals("scheduled")) {
            return Message.encodeSetDoNotDisturb(false, 0, 0, 0, 0);
        }
        String start = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, "22:00");
        String end = prefs.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, "6:00");
        Calendar startCalendar = GregorianCalendar.getInstance();
        Calendar endCalendar = GregorianCalendar.getInstance();
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startCalendar.setTime(df.parse(start));
            endCalendar.setTime(df.parse(end));
            return Message.encodeSetDoNotDisturb(true, startCalendar.get(11), startCalendar.get(12), endCalendar.get(11), endCalendar.get(12));
        } catch (ParseException e) {
            return null;
        }
    }

    private byte[] makeSetAutoHeartRate() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_SWITCH, false);
        if (!enabled) {
            return Message.encodeSetAutoHeartRate(false, 0, 0, 0, 0, 0);
        }
        String start = prefs.getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_START, "22:00");
        String end = prefs.getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_END, "6:00");
        String intervalStr = prefs.getString(DeviceSettingsPreferenceConst.PREF_AUTOHEARTRATE_INTERVAL, "2");
        Calendar startCalendar = GregorianCalendar.getInstance();
        Calendar endCalendar = GregorianCalendar.getInstance();
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startCalendar.setTime(df.parse(start));
            endCalendar.setTime(df.parse(end));
            try {
                int intervalMinutes = Integer.parseInt(intervalStr);
                return Message.encodeSetAutoHeartRate(true, startCalendar.get(11), startCalendar.get(12), endCalendar.get(11), endCalendar.get(12), intervalMinutes);
            } catch (NumberFormatException e) {
                return null;
            }
        } catch (ParseException e2) {
            return null;
        }
    }

    private byte[] makeSetHydrationReminderMessage() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        boolean enabled = prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_HYDRATION_SWITCH, false);
        String intervalStr = prefs.getString(DeviceSettingsPreferenceConst.PREF_HYDRATION_PERIOD, "60");
        try {
            int intervalMinutes = Integer.parseInt(intervalStr);
            if (intervalMinutes == 0) {
                enabled = false;
            }
            return Message.encodeSetHydrationReminder(enabled, 0, 0, 23, 59, intervalMinutes);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private byte[] makeSetLiftWristMessage() {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        String enabled = prefs.getString(DeviceSettingsPreferenceConst.PREF_ACTIVATE_DISPLAY_ON_LIFT, "off");
        boolean isEnabled = !enabled.equals("off");
        return Message.encodeSetLiftWristDisplayOn(isEnabled);
    }

    private void handleFirmwareVersion(String fwVersion) {
        GBDeviceEventVersionInfo event = new GBDeviceEventVersionInfo();
        event.fwVersion = fwVersion;
        event.fwVersion2 = null;
        event.hwVersion = null;
        evaluateGBDeviceEvent(event);
    }

    private void handleCallReject() {
        GBDeviceEventCallControl event = new GBDeviceEventCallControl();
        event.event = GBDeviceEventCallControl.Event.REJECT;
        evaluateGBDeviceEvent(event);
    }

    private void handleCameraRemote(GBDeviceEventCameraRemote.Event eventType) {
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        if (!prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_CAMERA_REMOTE, false)) {
            return;
        }
        GBDeviceEventCameraRemote event = new GBDeviceEventCameraRemote();
        event.event = eventType;
        evaluateGBDeviceEvent(event);
    }

    private void handleMusicControl(GBDeviceEventMusicControl.Event eventType) {
        GBDeviceEventMusicControl event = new GBDeviceEventMusicControl();
        event.event = eventType;
        evaluateGBDeviceEvent(event);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFindPhone(boolean start) {
        int durationSec;
        if (start) {
            SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            String findPhone = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE, getContext().getString(C1661R.string.p_off));
            if (findPhone.equals("off")) {
                return;
            }
            String durationSecStr = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION, "");
            try {
                durationSec = Integer.parseInt(durationSecStr);
            } catch (Exception e) {
                durationSec = 60;
            }
            if (durationSec <= 0) {
                return;
            }
            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
            findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
            evaluateGBDeviceEvent(findPhoneEvent);
            try {
                this.findPhoneStopNotificationHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.hama.fit6900.HamaFit6900DeviceSupport.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HamaFit6900DeviceSupport.this.handleFindPhone(false);
                    }
                }, durationSec * 1000);
                return;
            } catch (Exception e2) {
                handleFindPhone(false);
                return;
            }
        }
        GBDeviceEventFindPhone findPhoneEvent2 = new GBDeviceEventFindPhone();
        findPhoneEvent2.event = GBDeviceEventFindPhone.Event.STOP;
        evaluateGBDeviceEvent(findPhoneEvent2);
    }

    private void handleBatteryStatus(byte[] cmdArgs) {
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
