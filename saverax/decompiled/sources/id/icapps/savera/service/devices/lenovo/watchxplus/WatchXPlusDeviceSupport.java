package id.icapps.savera.service.devices.lenovo.watchxplus;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Handler;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.view.InputDeviceCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.lenovo.DataType;
import id.icapps.savera.devices.lenovo.LenovoWatchConstants;
import id.icapps.savera.devices.lenovo.watchxplus.WatchXPlusConstants;
import id.icapps.savera.devices.lenovo.watchxplus.WatchXPlusDeviceCoordinator;
import id.icapps.savera.devices.lenovo.watchxplus.WatchXPlusSampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.entities.WatchXPlusActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.lenovo.operations.InitOperation;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.BcdUtil;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.apache.commons.lang3.CharUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class WatchXPlusDeviceSupport extends AbstractBTLEDeviceSupport {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WatchXPlusDeviceSupport.class);
    private byte ACK_CALIBRATION;
    private final GBDeviceEventBatteryInfo batteryInfo;
    private final BroadcastReceiver broadcastReceiver;
    private DataType currentDataType;
    private int dataSlots;
    private final Map<Integer, Integer> dataToFetch;
    private boolean isCalibrationActive;
    private boolean isMissedCall;
    private boolean isRinging;
    private final Handler mFindPhoneHandler;
    private boolean needsAuth;
    private int remainingMissedRepeats;
    private int remainingRepeats;
    private int requestedDataTimestamp;
    private int sequenceNumber;
    private final GBDeviceEventVersionInfo versionInfo;

    public WatchXPlusDeviceSupport() {
        super(LOG);
        this.sequenceNumber = 0;
        this.isCalibrationActive = false;
        this.dataToFetch = new LinkedHashMap();
        this.dataSlots = 0;
        this.ACK_CALIBRATION = (byte) 0;
        this.versionInfo = new GBDeviceEventVersionInfo();
        this.batteryInfo = new GBDeviceEventBatteryInfo();
        this.broadcastReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.1
            static final /* synthetic */ boolean $assertionsDisabled = false;

            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                String broadcastAction = intent.getAction();
                if (broadcastAction != null) {
                    switch (broadcastAction.hashCode()) {
                        case -1341637264:
                            if (broadcastAction.equals(LenovoWatchConstants.ACTION_CALIBRATION_HOLD)) {
                                c = 2;
                                break;
                            }
                            c = 65535;
                            break;
                        case -397398809:
                            if (broadcastAction.equals(LenovoWatchConstants.ACTION_CALIBRATION)) {
                                c = 0;
                                break;
                            }
                            c = 65535;
                            break;
                        case 2134832409:
                            if (broadcastAction.equals(LenovoWatchConstants.ACTION_CALIBRATION_SEND)) {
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
                            WatchXPlusDeviceSupport.this.enableCalibration(intent.getBooleanExtra("action.watch9.enable", false));
                            return;
                        case 1:
                            int hour = intent.getIntExtra(LenovoWatchConstants.VALUE_CALIBRATION_HOUR, -1);
                            int minute = intent.getIntExtra(LenovoWatchConstants.VALUE_CALIBRATION_MINUTE, -1);
                            int second = intent.getIntExtra(LenovoWatchConstants.VALUE_CALIBRATION_SECOND, -1);
                            if (hour != -1 && minute != -1 && second != -1) {
                                WatchXPlusDeviceSupport.this.sendCalibrationData(hour, minute, second);
                                return;
                            }
                            return;
                        case 2:
                            WatchXPlusDeviceSupport.this.holdCalibration();
                            return;
                        default:
                            return;
                    }
                }
                throw new AssertionError();
            }
        };
        this.isRinging = false;
        this.isMissedCall = false;
        this.remainingRepeats = 0;
        this.remainingMissedRepeats = 0;
        this.mFindPhoneHandler = new Handler();
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(WatchXPlusConstants.UUID_SERVICE_WATCHXPLUS);
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(LenovoWatchConstants.ACTION_CALIBRATION);
        intentFilter.addAction(LenovoWatchConstants.ACTION_CALIBRATION_SEND);
        intentFilter.addAction(LenovoWatchConstants.ACTION_CALIBRATION_HOLD);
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
        String senderOrTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        String message = StringUtils.truncate(senderOrTitle, 14) + "\u0000";
        if (notificationSpec.subject != null) {
            message = message + StringUtils.truncate(notificationSpec.subject, 20) + ": ";
        }
        if (notificationSpec.body != null) {
            message = message + StringUtils.truncate(notificationSpec.body, 64);
        }
        sendNotification(0, message);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelNotification() {
        try {
            if (getQueue() == null) {
                LOG.warn("Unable to cancel notification, queue is null");
                return;
            }
            getQueue().clear();
            TransactionBuilder builder = performInitialized("cancelNotification");
            byte[] bArr = {(byte) (1024 >> 24), (byte) (1024 >> 16), (byte) (1024 >> 8), (byte) 1024, (byte) (255 >> 8), (byte) 255};
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_NOTIFICATION_CANCEL, (byte) 1, bArr));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to cancel notification ", (Throwable) e);
        }
    }

    private String transliterate(String inputText) {
        char c;
        String outText = "";
        for (int messageIndex = 0; messageIndex < inputText.length(); messageIndex++) {
            String checkLetter = inputText.substring(messageIndex, messageIndex + 1);
            String returnText = checkLetter;
            switch (checkLetter.hashCode()) {
                case 1056:
                    if (checkLetter.equals("Р")) {
                        c = 16;
                        break;
                    }
                    break;
                case 1057:
                    if (checkLetter.equals("С")) {
                        c = 17;
                        break;
                    }
                    break;
                case 1058:
                    if (checkLetter.equals("Т")) {
                        c = 18;
                        break;
                    }
                    break;
                case 1059:
                    if (checkLetter.equals("У")) {
                        c = 19;
                        break;
                    }
                    break;
                case 1060:
                    if (checkLetter.equals("Ф")) {
                        c = 20;
                        break;
                    }
                    break;
                case 1061:
                    if (checkLetter.equals("Х")) {
                        c = 21;
                        break;
                    }
                    break;
                case 1062:
                    if (checkLetter.equals("Ц")) {
                        c = 22;
                        break;
                    }
                    break;
                case 1063:
                    if (checkLetter.equals("Ч")) {
                        c = 23;
                        break;
                    }
                    break;
                case 1064:
                    if (checkLetter.equals("Ш")) {
                        c = 24;
                        break;
                    }
                    break;
                case 1065:
                    if (checkLetter.equals("Щ")) {
                        c = 25;
                        break;
                    }
                    break;
                case 1066:
                    if (checkLetter.equals("Ъ")) {
                        c = 26;
                        break;
                    }
                    break;
                case 1067:
                    if (checkLetter.equals("Ы")) {
                        c = 30;
                        break;
                    }
                    break;
                case 1068:
                    if (checkLetter.equals("Ь")) {
                        c = 27;
                        break;
                    }
                    break;
                case 1069:
                    if (checkLetter.equals("Э")) {
                        c = 31;
                        break;
                    }
                    break;
                case 1070:
                    if (checkLetter.equals("Ю")) {
                        c = 28;
                        break;
                    }
                    break;
                case 1071:
                    if (checkLetter.equals("Я")) {
                        c = 29;
                        break;
                    }
                    break;
                case 1072:
                    if (checkLetter.equals("а")) {
                        c = 0;
                        break;
                    }
                    break;
                case 1073:
                    if (checkLetter.equals("б")) {
                        c = 1;
                        break;
                    }
                    break;
                case 1074:
                    if (checkLetter.equals("в")) {
                        c = 2;
                        break;
                    }
                    break;
                case 1075:
                    if (checkLetter.equals("г")) {
                        c = 3;
                        break;
                    }
                    break;
                case 1076:
                    if (checkLetter.equals("д")) {
                        c = 4;
                        break;
                    }
                    break;
                case 1077:
                    if (checkLetter.equals("е")) {
                        c = 5;
                        break;
                    }
                    break;
                case 1078:
                    if (checkLetter.equals("ж")) {
                        c = 6;
                        break;
                    }
                    break;
                case 1079:
                    if (checkLetter.equals("з")) {
                        c = 7;
                        break;
                    }
                    break;
                case 1080:
                    if (checkLetter.equals("и")) {
                        c = '\b';
                        break;
                    }
                    break;
                case 1081:
                    if (checkLetter.equals("й")) {
                        c = '\t';
                        break;
                    }
                    break;
                case 1082:
                    if (checkLetter.equals("к")) {
                        c = '\n';
                        break;
                    }
                    break;
                case 1083:
                    if (checkLetter.equals("л")) {
                        c = 11;
                        break;
                    }
                    break;
                case 1084:
                    if (checkLetter.equals("м")) {
                        c = '\f';
                        break;
                    }
                    break;
                case 1085:
                    if (checkLetter.equals("н")) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    break;
                case 1086:
                    if (checkLetter.equals("о")) {
                        c = 14;
                        break;
                    }
                    break;
                case 1087:
                    if (checkLetter.equals("п")) {
                        c = 15;
                        break;
                    }
                    break;
            }
            c = 65535;
            switch (c) {
                case 0:
                    returnText = "А";
                    break;
                case 1:
                    returnText = "Б";
                    break;
                case 2:
                    returnText = "В";
                    break;
                case 3:
                    returnText = "Г";
                    break;
                case 4:
                    returnText = "Д";
                    break;
                case 5:
                    returnText = "Е";
                    break;
                case 6:
                    returnText = "Ж";
                    break;
                case 7:
                    returnText = "З";
                    break;
                case '\b':
                    returnText = "И";
                    break;
                case '\t':
                    returnText = "Й";
                    break;
                case '\n':
                    returnText = "К";
                    break;
                case 11:
                    returnText = "Л";
                    break;
                case '\f':
                    returnText = "М";
                    break;
                case '\r':
                    returnText = "Н";
                    break;
                case 14:
                    returnText = "О";
                    break;
                case 15:
                    returnText = "П";
                    break;
                case 16:
                    returnText = "р";
                    break;
                case 17:
                    returnText = "с";
                    break;
                case 18:
                    returnText = "т";
                    break;
                case 19:
                    returnText = "у";
                    break;
                case 20:
                    returnText = "ф";
                    break;
                case 21:
                    returnText = "х";
                    break;
                case 22:
                    returnText = "ц";
                    break;
                case 23:
                    returnText = "ч";
                    break;
                case 24:
                    returnText = "ш";
                    break;
                case 25:
                    returnText = "щ";
                    break;
                case 26:
                    returnText = "ъ";
                    break;
                case 27:
                    returnText = "ь";
                    break;
                case 28:
                    returnText = "ю";
                    break;
                case 29:
                    returnText = "я";
                    break;
                case 30:
                    returnText = "ы";
                    break;
                case 31:
                    returnText = "э";
                    break;
            }
            outText = outText + returnText;
        }
        return outText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:14:0x003a  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x003c A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void sendNotification(int r12, java.lang.String r13) {
        /*
            r11 = this;
            java.lang.String r0 = "showNotification"
            id.icapps.savera.service.btle.TransactionBuilder r0 = r11.performInitialized(r0)     // Catch: java.io.IOException -> L5e
            byte[] r1 = id.icapps.savera.devices.lenovo.watchxplus.WatchXPlusConstants.CMD_NOTIFICATION_TEXT_TASK     // Catch: java.io.IOException -> L5e
            java.lang.String r2 = r11.transliterate(r13)     // Catch: java.io.IOException -> L5e
            java.nio.charset.Charset r3 = java.nio.charset.StandardCharsets.UTF_8     // Catch: java.io.IOException -> L5e
            byte[] r2 = r2.getBytes(r3)     // Catch: java.io.IOException -> L5e
            int r3 = r2.length     // Catch: java.io.IOException -> L5e
            int r4 = r3 / 9
            int r5 = r3 % 9
            if (r5 == 0) goto L1b
            int r4 = r4 + 1
        L1b:
            r6 = 0
        L1c:
            if (r6 >= r4) goto L56
            int r7 = r6 + 1
            if (r7 != r4) goto L2a
            if (r5 != 0) goto L25
            goto L2a
        L25:
            int r7 = r5 + 2
            byte[] r7 = new byte[r7]     // Catch: java.io.IOException -> L5e
            goto L2e
        L2a:
            r7 = 11
            byte[] r7 = new byte[r7]     // Catch: java.io.IOException -> L5e
        L2e:
            int r8 = r6 * 9
            int r9 = r7.length     // Catch: java.io.IOException -> L5e
            r10 = 2
            int r9 = r9 - r10
            java.lang.System.arraycopy(r2, r8, r7, r10, r9)     // Catch: java.io.IOException -> L5e
            int r8 = r6 + 1
            if (r8 != r4) goto L3c
            r6 = 255(0xff, float:3.57E-43)
        L3c:
            r8 = 0
            byte r9 = (byte) r12     // Catch: java.io.IOException -> L5e
            r7[r8] = r9     // Catch: java.io.IOException -> L5e
            byte r8 = (byte) r6     // Catch: java.io.IOException -> L5e
            r9 = 1
            r7[r9] = r8     // Catch: java.io.IOException -> L5e
            java.util.UUID r8 = id.icapps.savera.devices.lenovo.watchxplus.WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE     // Catch: java.io.IOException -> L5e
            android.bluetooth.BluetoothGattCharacteristic r8 = r11.getCharacteristic(r8)     // Catch: java.io.IOException -> L5e
            r9 = -128(0xffffffffffffff80, float:NaN)
            byte[] r9 = r11.buildCommand(r1, r9, r7)     // Catch: java.io.IOException -> L5e
            r0.write(r8, r9)     // Catch: java.io.IOException -> L5e
            int r6 = r6 + 1
            goto L1c
        L56:
            id.icapps.savera.service.btle.BtLEQueue r6 = r11.getQueue()     // Catch: java.io.IOException -> L5e
            r0.queue(r6)     // Catch: java.io.IOException -> L5e
            goto L66
        L5e:
            r0 = move-exception
            org.slf4j.Logger r1 = id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.LOG
            java.lang.String r2 = " Unable to send notification "
            r1.warn(r2, r0)
        L66:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.sendNotification(int, java.lang.String):void");
    }

    private WatchXPlusDeviceSupport enableNotificationChannels(TransactionBuilder builder) {
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_NOTIFICATION_SETTINGS, (byte) 1, new byte[]{-1, -1, -1, -1}));
        return this;
    }

    public void authorizationRequest(TransactionBuilder transactionBuilder, boolean z) {
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_AUTHORIZATION_TASK, (byte) 4, new byte[]{(byte) (!z ? 1 : 0)}));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableCalibration(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("enableCalibration");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_CALIBRATION_INIT_TASK, (byte) 4, new byte[]{(byte) (enable ? 1 : 0)}));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn(" Unable to start/stop calibration mode ", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void holdCalibration() {
        try {
            TransactionBuilder builder = performInitialized("holdCalibration");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_CALIBRATION_KEEP_ALIVE, Byte.MIN_VALUE));
            performImmediately(builder);
        } catch (IOException e) {
            LOG.warn(" Unable to keep calibration mode alive ", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendCalibrationData(int hour, int minute, int second) {
        try {
            this.isCalibrationActive = true;
            TransactionBuilder builder = performInitialized("calibrate");
            int handsPosition = ((((hour % 12) * 60) + minute) * 60) + second;
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_CALIBRATION_TASK, (byte) 4, Conversion.toByteArr16(handsPosition)));
            performImmediately(builder);
        } catch (IOException e) {
            this.isCalibrationActive = false;
            LOG.warn(" Unable to send calibration data ", (Throwable) e);
        }
    }

    private WatchXPlusDeviceSupport checkInitTime(TransactionBuilder builder) {
        LOG.info(" Check init time ");
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_TIME_SETTINGS, (byte) 2));
        return this;
    }

    private void getTime() {
        try {
            TransactionBuilder builder = performInitialized("getTime");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_TIME_SETTINGS, (byte) 2));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to get device time ", (Throwable) e);
        }
    }

    private void handleTime(byte[] time) {
        GregorianCalendar now = BLETypeConversions.createCalendar();
        GregorianCalendar nowDevice = BLETypeConversions.createCalendar();
        int year = ((nowDevice.get(1) / 100) * 100) + BcdUtil.fromBcd8(time[8]);
        nowDevice.set(year, BcdUtil.fromBcd8(time[9]) - 1, BcdUtil.fromBcd8(time[10]), BcdUtil.fromBcd8(time[11]), BcdUtil.fromBcd8(time[12]), BcdUtil.fromBcd8(time[13]));
        nowDevice.set(7, BcdUtil.fromBcd8(time[16]) + 1);
        long timeDiff = Math.abs(now.getTimeInMillis() - nowDevice.getTimeInMillis()) / 1000;
        LOG.info(" Time diff: " + timeDiff);
        if (10 < timeDiff && timeDiff < 120) {
            LOG.info(" Auto set time ");
            enableCalibration(true);
            setTime(BLETypeConversions.createCalendar());
            enableCalibration(false);
            return;
        }
        if (timeDiff > 120) {
            LOG.info(" Time diff is too big ");
            C2505GB.toast("Manual time calibration needed!", 1, 2);
            sendNotification(0, "Calibrate time");
            boolean forceTime = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_FORCE_TIME, false);
            if (forceTime) {
                LOG.info(" Force set time ");
                enableCalibration(true);
                setTime(BLETypeConversions.createCalendar());
                enableCalibration(false);
                C2505GB.toast("Check analog time!", 1, 2);
                sendNotification(0, "Check analog time");
            }
        }
    }

    private void setTime(Calendar calendar) {
        try {
            TransactionBuilder builder = performInitialized("setTime");
            int timezoneOffsetMinutes = (calendar.get(15) + calendar.get(16)) / OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS;
            int timezoneOffsetIndustrialMinutes = Math.round(((Math.abs(timezoneOffsetMinutes) % 60) * 100.0f) / 60.0f);
            byte[] time = {BcdUtil.toBcd8(calendar.get(1) % 100), BcdUtil.toBcd8(calendar.get(2) + 1), BcdUtil.toBcd8(calendar.get(5)), BcdUtil.toBcd8(calendar.get(11)), BcdUtil.toBcd8(calendar.get(12)), BcdUtil.toBcd8(calendar.get(13)), (byte) (timezoneOffsetMinutes / 60), (byte) timezoneOffsetIndustrialMinutes, (byte) (calendar.get(7) - 1)};
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_TIME_SETTINGS, (byte) 1, time));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to set time ", (Throwable) e);
        }
    }

    private WatchXPlusDeviceSupport getFirmwareVersion(TransactionBuilder builder) {
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_FIRMWARE_INFO, (byte) 2));
        return this;
    }

    private WatchXPlusDeviceSupport getBatteryState(TransactionBuilder builder) {
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_BATTERY_INFO, (byte) 2));
        return this;
    }

    public WatchXPlusDeviceSupport initialize(TransactionBuilder builder) {
        getFirmwareVersion(builder).getBatteryState(builder).enableNotificationChannels(builder).setFitnessGoal(builder).getBloodPressureCalibrationStatus(builder).checkInitTime(builder).syncPreferences(builder);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        builder.setCallback(this);
        return this;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        this.isMissedCall = false;
        cancelNotification();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        LOG.info(" Get time ");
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
            LOG.warn(" Unable to set alarms ", (Throwable) e);
        }
    }

    private void deleteAlarm(TransactionBuilder builder, int index) {
        if (index > 0 && index < 4) {
            byte[] alarmValue = {(byte) index, 0, 0, 0, 0, 0};
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_ALARM_SETTINGS, (byte) 1, alarmValue));
        }
    }

    private void setAlarm(Alarm alarm, int i, TransactionBuilder transactionBuilder) {
        byte repetition = (byte) ((alarm.getRepetition(64) ? 1 : 0) | ((byte) ((alarm.getRepetition() << 1) | (alarm.isRepetitive() ? 128 : 0))));
        if (i > 0 && i < 4) {
            transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_ALARM_SETTINGS, (byte) 1, new byte[]{(byte) i, BcdUtil.toBcd8(AlarmUtils.toCalendar(alarm).get(11)), BcdUtil.toBcd8(AlarmUtils.toCalendar(alarm).get(12)), repetition, alarm.getEnabled() ? (byte) 1 : (byte) 0, 0}));
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(final CallSpec callSpec) {
        final boolean continuousRing = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_CONTINIOUS_RING, false);
        int repeatCount = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getInt(WatchXPlusConstants.PREF_REPEAT_RING, 0);
        boolean enableMissedCall = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_MISSED_CALL_ENABLE, false);
        int repeatCountMissed = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getInt(WatchXPlusConstants.PREF_MISSED_CALL_REPEAT, 0);
        switch (callSpec.command) {
            case 1:
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Call accept ");
                return;
            case 2:
                this.isRinging = true;
                this.remainingRepeats = repeatCount;
                LOG.info(" Incoming call ");
                if (!"Phone".equals(callSpec.name) && !callSpec.name.contains("ropusn") && !callSpec.name.contains("issed")) {
                    this.isMissedCall = true;
                    sendNotification(10, callSpec.name);
                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if ((!WatchXPlusDeviceSupport.this.isRinging || WatchXPlusDeviceSupport.this.remainingRepeats <= 0) && (!WatchXPlusDeviceSupport.this.isRinging || !continuousRing)) {
                                WatchXPlusDeviceSupport.this.remainingRepeats = 0;
                                handler.removeCallbacks(this);
                                WatchXPlusDeviceSupport.this.cancelNotification();
                            } else {
                                WatchXPlusDeviceSupport.this.remainingRepeats--;
                                WatchXPlusDeviceSupport.this.sendNotification(10, callSpec.name);
                                handler.postDelayed(this, DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
                            }
                        }
                    }, DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
                    return;
                }
                return;
            case 3:
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Outgoing call ");
                return;
            case 4:
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Call reject ");
                return;
            case 5:
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Call start ");
                return;
            case 6:
                LOG.info(" End call ");
                this.isRinging = false;
                if (this.isMissedCall) {
                    this.remainingMissedRepeats = repeatCountMissed;
                    if (enableMissedCall) {
                        LOG.info(" Missed call reminder ");
                        sendNotification(10, "Missed call");
                        final Handler handler2 = new Handler();
                        handler2.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.3
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!WatchXPlusDeviceSupport.this.isMissedCall || WatchXPlusDeviceSupport.this.remainingMissedRepeats <= 0) {
                                    WatchXPlusDeviceSupport.this.remainingMissedRepeats = 0;
                                    WatchXPlusDeviceSupport.LOG.info(" Missed call reminder repeats to go: " + WatchXPlusDeviceSupport.this.remainingMissedRepeats);
                                    WatchXPlusDeviceSupport.this.isMissedCall = false;
                                    handler2.removeCallbacks(this);
                                    WatchXPlusDeviceSupport.this.cancelNotification();
                                    return;
                                }
                                WatchXPlusDeviceSupport.this.remainingMissedRepeats--;
                                WatchXPlusDeviceSupport.this.sendNotification(10, "Missed call");
                                WatchXPlusDeviceSupport.LOG.info(" Missed call reminder repeats to go: " + WatchXPlusDeviceSupport.this.remainingMissedRepeats);
                                handler2.postDelayed(this, 60000L);
                            }
                        }, 60000L);
                        return;
                    }
                    this.remainingMissedRepeats = 0;
                    this.isMissedCall = false;
                    cancelNotification();
                    return;
                }
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Outgoing call end ");
                return;
            default:
                this.isRinging = false;
                this.isMissedCall = false;
                cancelNotification();
                LOG.info(" Call default ");
                return;
        }
    }

    private void handleButtonWhenRing() {
        GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
        boolean buttonReject = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_BUTTON_REJECT, false);
        if (buttonReject) {
            LOG.info(" call rejected ");
            this.isRinging = false;
            this.remainingRepeats = 0;
            this.isMissedCall = false;
            callCmd.event = GBDeviceEventCallControl.Event.REJECT;
            evaluateGBDeviceEvent(callCmd);
            cancelNotification();
            return;
        }
        LOG.info(" call ignored ");
        this.isRinging = false;
        this.remainingRepeats = 0;
        this.isMissedCall = false;
        callCmd.event = GBDeviceEventCallControl.Event.IGNORE;
        evaluateGBDeviceEvent(callCmd);
        cancelNotification();
    }

    private WatchXPlusDeviceSupport setFitnessGoal(TransactionBuilder builder) {
        int fitnessGoal = new ActivityUser().getStepsGoal();
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_FITNESS_GOAL_SETTINGS, (byte) 1, Conversion.toByteArr16(fitnessGoal)));
        return this;
    }

    private void setPersonalInformation(TransactionBuilder builder, int height, int weight, int age, int gender) {
        LOG.info(" Setting Personal Information... height:" + height + " weight:" + weight + " age:" + age + " gender:" + gender);
        byte[] command = WatchXPlusConstants.CMD_SET_PERSONAL_INFO;
        byte[] bArr = {(byte) height, (byte) weight, (byte) age, (byte) gender};
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 1, bArr));
    }

    private void handlePersonalInfo(byte[] value) {
        int height = Conversion.fromByteArr16(value[8]);
        int weight = Conversion.fromByteArr16(value[9]);
        int age = Conversion.fromByteArr16(value[10]);
        int gender = Conversion.fromByteArr16(value[11]);
        LOG.info(" Personal info - height:" + height + ", weight:" + weight + ", age:" + age + ", gender:" + gender);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        try {
            TransactionBuilder builder = performInitialized("getBatteryInfo");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_BATTERY_INFO, (byte) 2));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to retrieve battery data ", (Throwable) e);
        }
        try {
            TransactionBuilder builder2 = performInitialized("fetchData");
            builder2.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_DAY_STEPS_INFO, (byte) 2));
            requestDataCount(DataType.HEART_RATE);
            builder2.queue(getQueue());
        } catch (IOException e2) {
            LOG.warn(" Unable to retrieve recorded data ", (Throwable) e2);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        sendBloodPressureCalibration();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        LOG.info(" onSendConfiguration: " + config);
        try {
            TransactionBuilder builder = performInitialized("sendConfig: " + config);
            switch (config.hashCode()) {
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1542634330:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED)) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case -960205039:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_BUTTON_BP_CALIBRATE)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case -945053982:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED)) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case -820369390:
                    if (config.equals(SettingsActivity.PREF_MEASUREMENT_SYSTEM)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -722264051:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO)) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case -398218556:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_ALTITUDE_CALIBRATE)) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case 305136394:
                    if (config.equals("fitness_goal")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 440747165:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_POWER_MODE)) {
                        c = 2;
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
                case 1705232750:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 1892030304:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE)) {
                        c = 5;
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
                    setUnitsSettings();
                    break;
                case 1:
                    setFitnessGoal(builder);
                    break;
                case 2:
                    setPowerMode();
                    break;
                case 3:
                    setLanguageAndTimeFormat(builder);
                    break;
                case 4:
                case 5:
                    setLongSitHours(builder);
                    break;
                case 6:
                    setAltitude(builder);
                    break;
                case 7:
                    sendBloodPressureCalibration();
                    break;
                case '\b':
                    setHeadsUpScreen(builder);
                    getShakeStatus(builder);
                    break;
                case '\t':
                    setDisconnectReminder(builder);
                    break;
                case '\n':
                    setLanguageAndTimeFormat(builder);
                    break;
                case 11:
                    setDNDHours(builder);
                    break;
            }
            builder.queue(getQueue());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        LOG.info(" onReadConfiguration : " + config);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        requestBloodPressureMeasurement();
    }

    private void setLongSitHours(TransactionBuilder builder, boolean enable, int hourStart, int minuteStart, int hourEnd, int minuteEnd, int period) {
        LOG.info(" Setting Long sit reminder... Enabled:" + enable + " Period:" + period);
        LOG.info(" Setting Long sit time... Hs:" + hourStart + " Ms:" + minuteStart + " He:" + hourEnd + " Me:" + minuteEnd);
        byte[] command = WatchXPlusConstants.CMD_INACTIVITY_REMINDER_SET;
        byte[] bArr = {(byte) hourEnd, (byte) minuteEnd, (byte) hourStart, (byte) minuteStart, (byte) hourStart, (byte) minuteStart, (byte) hourEnd, (byte) minuteEnd, (byte) (period >> 8), (byte) period};
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 1, bArr));
        setLongSitSwitch(builder, enable);
    }

    private void setLongSitHours(TransactionBuilder builder) {
        Calendar start = new GregorianCalendar();
        Calendar end = new GregorianCalendar();
        boolean enable = WatchXPlusDeviceCoordinator.getLongSitHours(this.gbDevice.getAddress(), start, end);
        if (enable) {
            String periodString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_THRESHOLD, "60");
            int period = Integer.parseInt(periodString);
            setLongSitHours(builder, enable, start.get(11), start.get(12), end.get(11), end.get(12), period);
        } else {
            LOG.info(" Long sit reminder are disabled ");
            setLongSitSwitch(builder, enable);
        }
    }

    private void setLongSitSwitch(TransactionBuilder transactionBuilder, boolean z) {
        LOG.info(" Setting Long sit reminder switch to: " + z);
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_INACTIVITY_REMINDER_SWITCH, (byte) 1, new byte[]{z ? (byte) 1 : (byte) 0}));
    }

    private void setDNDHours(TransactionBuilder builder, boolean enable, int hourStart, int minuteStart, int hourEnd, int minuteEnd) {
        LOG.info(" Setting DND time... Hs:" + hourStart + " Ms:" + minuteStart + " He:" + hourEnd + " Me:" + minuteEnd);
        byte[] command = WatchXPlusConstants.CMD_SET_DND_HOURS_TIME;
        byte[] bArr = {(byte) hourStart, (byte) minuteStart, (byte) hourEnd, (byte) minuteEnd};
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 1, bArr));
        setDNDHoursSwitch(builder, enable);
    }

    private void setDNDHoursSwitch(TransactionBuilder transactionBuilder, boolean z) {
        LOG.info(" Setting DND switch to: " + z);
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_SET_DND_HOURS_SWITCH, (byte) 1, new byte[]{z ? (byte) 1 : (byte) 0}));
    }

    private void setDNDHours(TransactionBuilder builder) {
        Calendar start = new GregorianCalendar();
        Calendar end = new GregorianCalendar();
        boolean enable = WatchXPlusDeviceCoordinator.getDNDHours(this.gbDevice.getAddress(), start, end);
        if (enable) {
            setDNDHours(builder, enable, start.get(11), start.get(12), end.get(11), end.get(12));
        } else {
            LOG.info(" Quiet hours are disabled ");
            setDNDHoursSwitch(builder, enable);
        }
    }

    private void setPowerMode() {
        byte setWatchPowerMode = 0;
        String powermodeStr = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_POWER_MODE, "0");
        if (powermodeStr.equals("0")) {
            setWatchPowerMode = 0;
        } else if (powermodeStr.equals(MiBandConst.MI_1)) {
            setWatchPowerMode = 1;
        } else if (powermodeStr.equals("2")) {
            setWatchPowerMode = 2;
        }
        byte[] bArr = {setWatchPowerMode};
        LOG.info(" setting power mode to: " + ((int) setWatchPowerMode));
        try {
            TransactionBuilder builder = performInitialized("setWatchPowerMode");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_POWER_MODE, (byte) 4, bArr));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to set power mode ", (Throwable) e);
        }
    }

    private WatchXPlusDeviceSupport getUnitsSettings() {
        LOG.info(" Get units from watch... ");
        try {
            TransactionBuilder builder = performInitialized("getUnits");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_SET_UNITS, (byte) 2));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to get units ", (Throwable) e);
        }
        return this;
    }

    private void setUnitsSettings() {
        int units = 0;
        String unitsPref = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (unitsPref.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            units = 1;
            LOG.info(" Changed units: imperial ");
        } else {
            LOG.info(" Changed units: metric ");
        }
        byte[] bArr = {(byte) units, 0, 0};
        try {
            TransactionBuilder builder = performInitialized("setUnits");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_SET_UNITS, (byte) 1, bArr));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to set units ", (Throwable) e);
        }
    }

    private WatchXPlusDeviceSupport getBloodPressureCalibrationStatus(TransactionBuilder builder) {
        builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_IS_BP_CALIBRATED, (byte) 2));
        return this;
    }

    private void sendBloodPressureCalibration() {
        try {
            String beginCalibration = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_BUTTON_BP_CALIBRATE, "0");
            if (beginCalibration.equals(MiBandConst.MI_1)) {
                LOG.info(" Calibrating BP - cancel " + beginCalibration);
                return;
            }
            String mLowPString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(WatchXPlusConstants.PREF_BP_CAL_LOW, "80");
            int mLowP = Integer.parseInt(mLowPString);
            String mHighPString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(WatchXPlusConstants.PREF_BP_CAL_HIGH, "130");
            int mHighP = Integer.parseInt(mHighPString);
            LOG.warn(" Calibrating BP ... LowP=" + mLowP + " HighP=" + mHighP);
            C2505GB.toast("Calibrating BP...", 1, 1);
            TransactionBuilder builder = performInitialized("bpCalibrate");
            byte[] command = WatchXPlusConstants.CMD_BP_CALIBRATION;
            byte[] bArr = {1, (byte) (mHighP >> 8), (byte) mHighP, (byte) (mLowP >> 8), (byte) mLowP};
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 4, bArr));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to send BP Calibration ", (Throwable) e);
        }
    }

    private void handleBloodPressureCalibrationStatus(byte[] value) {
        WatchXPlusDeviceCoordinator.isBPCalibrated = Conversion.fromByteArr16(value[8]) == 0;
    }

    private void handleBloodPressureCalibrationResult(byte[] value) {
        if (Conversion.fromByteArr16(value[8]) != 0) {
            WatchXPlusDeviceCoordinator.isBPCalibrated = false;
            C2505GB.toast(" Calibrating BP fail ", 1, 3);
        } else {
            WatchXPlusDeviceCoordinator.isBPCalibrated = true;
            int high = Conversion.fromByteArr16(value[9], value[10]);
            int low = Conversion.fromByteArr16(value[11], value[12]);
            C2505GB.toast("OK. Measured Low:" + low + " high:" + high, 1, 1);
        }
    }

    private void requestBloodPressureMeasurement() {
        if (!WatchXPlusDeviceCoordinator.isBPCalibrated) {
            LOG.info(" BP is NOT calibrated ");
            C2505GB.toast("BP is not calibrated", 1, 2);
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("bpMeasure");
            byte[] command = WatchXPlusConstants.CMD_BLOOD_PRESSURE_MEASURE;
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 4, new byte[]{1}));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to request BP Measure ", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        try {
            TransactionBuilder builder = performInitialized("setWeather");
            byte[] command = WatchXPlusConstants.CMD_WEATHER_SET;
            byte[] weatherInfo = new byte[5];
            int currentCondition = weatherSpec.currentConditionCode;
            int currentConditionCode = 0;
            switch (currentCondition) {
                case 200:
                case 201:
                case 202:
                    currentConditionCode = 1024;
                    break;
                case 210:
                case 211:
                case 212:
                case 221:
                case 230:
                case 231:
                case 232:
                    currentConditionCode = InputDeviceCompat.SOURCE_GAMEPAD;
                    break;
                case 300:
                case 301:
                case 302:
                case 310:
                case 500:
                    currentConditionCode = 256;
                    break;
                case 311:
                case 312:
                case 313:
                case 314:
                case 321:
                case 501:
                    currentConditionCode = 1280;
                    break;
                case 502:
                case 503:
                case 504:
                case 511:
                case 520:
                case 521:
                case 522:
                case 531:
                    currentConditionCode = 258;
                    break;
                case 600:
                case 601:
                    currentConditionCode = 513;
                    break;
                case TypedValues.MotionType.TYPE_QUANTIZE_MOTION_PHASE /* 602 */:
                case 621:
                case 622:
                    currentConditionCode = HPlusWeatherCode.EXTRA_HEAVY_FOG;
                    break;
                case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_TYPE /* 611 */:
                case TypedValues.MotionType.TYPE_QUANTIZE_INTERPOLATOR_ID /* 612 */:
                    currentConditionCode = 1026;
                    break;
                case 615:
                case 616:
                    currentConditionCode = 4;
                    break;
                case 620:
                    currentConditionCode = 514;
                    break;
                case TypedValues.TransitionType.TYPE_FROM /* 701 */:
                case 711:
                case 741:
                    currentConditionCode = 5;
                    break;
                case 721:
                    currentConditionCode = 3;
                    break;
                case 731:
                    currentConditionCode = 771;
                    break;
                case 751:
                case 761:
                case 762:
                case 771:
                    currentConditionCode = 769;
                    break;
                case 781:
                case 900:
                    currentConditionCode = 1283;
                    break;
                case ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS /* 800 */:
                    currentConditionCode = 0;
                    break;
                case 801:
                case 802:
                case 803:
                    currentConditionCode = 1;
                    break;
                case 804:
                    currentConditionCode = 2;
                    break;
                case 901:
                case TypedValues.Custom.TYPE_STRING /* 903 */:
                case TypedValues.Custom.TYPE_BOOLEAN /* 904 */:
                case TypedValues.Custom.TYPE_DIMENSION /* 905 */:
                case TypedValues.Custom.TYPE_REFERENCE /* 906 */:
                    currentConditionCode = 1027;
                    break;
                case TypedValues.Custom.TYPE_COLOR /* 902 */:
                case 951:
                case 952:
                case 953:
                case 954:
                case 955:
                case 956:
                case 957:
                case 958:
                case 959:
                case 960:
                case 961:
                case 962:
                    currentConditionCode = 261;
                    break;
            }
            LOG.info(" Weather cond: " + currentCondition + " icon: " + currentConditionCode);
            int currentTemp = Math.abs(weatherSpec.currentTemp) - 273;
            if (currentTemp < 0) {
                currentTemp = (Math.abs(currentTemp) ^ 255) + 1;
            }
            int todayMinTemp = Math.abs(weatherSpec.todayMinTemp) - 273;
            if (todayMinTemp < 0) {
                todayMinTemp = (Math.abs(todayMinTemp) ^ 255) + 1;
            }
            int todayMaxTemp = Math.abs(weatherSpec.todayMaxTemp) - 273;
            if (todayMaxTemp < 0) {
                todayMaxTemp = (Math.abs(todayMaxTemp) ^ 255) + 1;
            }
            LOG.info(" Set weather min: " + todayMinTemp + " max: " + todayMaxTemp + " current: " + currentTemp + " icon: " + currentCondition);
            weatherInfo[0] = (byte) (currentConditionCode >> 8);
            weatherInfo[1] = (byte) currentConditionCode;
            weatherInfo[2] = (byte) todayMinTemp;
            weatherInfo[3] = (byte) todayMaxTemp;
            weatherInfo[4] = (byte) currentTemp;
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, Byte.MIN_VALUE, weatherInfo));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to set weather ", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        byte[] value = characteristic.getValue();
        if (WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE.equals(characteristicUUID)) {
            if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_FIRMWARE_INFO, 5)) {
                handleFirmwareInfo(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_SHAKE_SWITCH, 5)) {
                handleShakeState(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_SET_PERSONAL_INFO, 5)) {
                handlePersonalInfo(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_BUTTON_WHILE_RING, 5)) {
                handleButtonWhenRing();
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DISCONNECT_REMIND, 5)) {
                handleDisconnectReminderState(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_BATTERY_INFO, 5)) {
                handleBatteryState(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_GOAL_AIM_STATUS, 5)) {
                handleSportAimStatus(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_TIME_SETTINGS, 5)) {
                handleTime(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_IS_BP_CALIBRATED, 5)) {
                handleBloodPressureCalibrationStatus(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_BP_CALIBRATION, 5)) {
                handleBloodPressureCalibrationResult(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_BUTTON_INDICATOR, 5)) {
                onReverseFindDevice(true);
                LOG.info(" Unhandled action: Button pressed ");
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_ALARM_INDICATOR, 5)) {
                LOG.info(" Alarm active: id=" + ((int) value[8]));
            } else if (this.isCalibrationActive && value.length == 7 && value[4] == this.ACK_CALIBRATION) {
                setTime(BLETypeConversions.createCalendar());
                this.isCalibrationActive = false;
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DAY_STEPS_INDICATOR, 5)) {
                handleStepsInfo(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DATA_COUNT, 5)) {
                LOG.info(" Received data count: " + value);
                handleDataCount(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DATA_DETAILS, 5)) {
                LOG.info(" Received data details: " + value);
                handleDataDetails(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DATA_CONTENT, 5)) {
                LOG.info(" Received data content: " + value);
                handleDataContentAck(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_BP_MEASURE_STARTED, 5)) {
                handleBpMeasureResult(value);
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_DATA_CONTENT_REMOVE, 5)) {
                handleDataContentRemove(value);
            } else if (value.length == 7 && value[5] == 0) {
                LOG.info(" Received ACK ");
            } else if (ArrayUtils.equals(value, WatchXPlusConstants.RESP_NOTIFICATION_SETTINGS, 5)) {
                LOG.info(" Received notification settings status ");
            } else {
                LOG.info(" Unhandled value change for characteristic: " + characteristicUUID);
                logMessageContent(characteristic.getValue());
            }
            return true;
        }
        if (WatchXPlusConstants.UUID_CHARACTERISTIC_DATABASE_READ.equals(characteristicUUID)) {
            LOG.info(" Value change for characteristic DATABASE: " + characteristicUUID + " value " + Arrays.toString(value));
            handleContentDataChunk(value);
            return true;
        }
        LOG.info(" Unhandled characteristic changed: " + characteristicUUID + " value " + Arrays.toString(value));
        logMessageContent(characteristic.getValue());
        return false;
    }

    private void handleDataContentRemove(byte[] value) {
        int dataType = Conversion.fromByteArr16(value[8], value[9]);
        int timestamp = Conversion.fromByteArr16(value[10], value[11], value[12], value[13]);
        int removed = value[14];
        DataType type = DataType.getType(dataType);
        if (removed == 0) {
            LOG.info(" Removed " + type + " data for timestamp " + timestamp);
        } else {
            LOG.info(" Unsuccessful removal of " + type + " data for timestamp " + timestamp);
        }
    }

    private void requestDataCount(DataType dataType) {
        try {
            TransactionBuilder builder = performInitialized("requestDataCount");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_RETRIEVE_DATA_COUNT, (byte) 2, dataType.getValue()));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to send request to retrieve recorded data ", (Throwable) e);
        }
    }

    private void handleDataCount(byte[] value) {
        int dataType = Conversion.fromByteArr16(value[8], value[9]);
        int dataCount = Conversion.fromByteArr16(value[10], value[11]);
        DataType type = DataType.getType(dataType);
        LOG.info(" Watch contains " + dataCount + org.apache.commons.lang3.StringUtils.SPACE + type + " entries");
        this.dataSlots = dataCount;
        this.dataToFetch.clear();
        if (dataCount != 0) {
            requestDataDetails(this.dataToFetch.size(), type);
        }
    }

    private void requestDataDetails(int i, DataType dataType) {
        LOG.info(" Requesting " + dataType + " details");
        try {
            TransactionBuilder builder = performInitialized("requestDataDetails");
            byte[] index = Conversion.toByteArr16(i);
            byte[] req = BLETypeConversions.join(dataType.getValue(), index);
            this.currentDataType = dataType;
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_RETRIEVE_DATA_DETAILS, (byte) 2, req));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("Unable to request data details ", (Throwable) e);
        }
    }

    private void handleDataDetails(byte[] value) {
        LOG.info(" Got data details ");
        int timestamp = Conversion.fromByteArr16(value[8], value[9], value[10], value[11]);
        int dataLength = Conversion.fromByteArr16(value[12], value[13]);
        int samplingInterval = (int) onSamplingInterval(value[14] >> 4, Conversion.fromByteArr16((byte) (value[14] & 15), value[15]));
        int mtu = Conversion.fromByteArr16(value[16]);
        int parts = dataLength / 16;
        if (dataLength % 16 > 0) {
            parts++;
        }
        LOG.info(" timestamp (UTC): " + timestamp);
        LOG.info(" timestamp (UTC): " + new Date(timestamp * 1000));
        LOG.info(" dataLength (data length): " + dataLength);
        LOG.info(" samplingInterval (per time): " + samplingInterval);
        LOG.info(" mtu (mtu): " + mtu);
        LOG.info(" parts: " + parts);
        this.dataToFetch.put(Integer.valueOf(timestamp), Integer.valueOf(parts));
        if (this.dataToFetch.size() == this.dataSlots) {
            Map.Entry<Integer, Integer> currentValue = this.dataToFetch.entrySet().iterator().next();
            this.requestedDataTimestamp = currentValue.getKey().intValue();
            requestDataContentForTimestamp(this.requestedDataTimestamp, this.currentDataType);
            return;
        }
        requestDataDetails(this.dataToFetch.size(), this.currentDataType);
    }

    private void requestDataContentForTimestamp(int timestamp, DataType dataType) {
        byte[] command = WatchXPlusConstants.CMD_RETRIEVE_DATA_CONTENT;
        try {
            TransactionBuilder builder = performInitialized("requestDataContentForTimestamp");
            byte[] ts = Conversion.toByteArr32(timestamp);
            byte[] req = BLETypeConversions.join(dataType.getValue(), ts);
            byte[] req2 = BLETypeConversions.join(req, Conversion.toByteArr16(0));
            this.requestedDataTimestamp = timestamp;
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 2, req2));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to request data content ", (Throwable) e);
        }
    }

    private void removeDataContentForTimestamp(int timestamp, DataType dataType) {
        byte[] command = WatchXPlusConstants.CMD_REMOVE_DATA_CONTENT;
        try {
            TransactionBuilder builder = performInitialized("removeDataContentForTimestamp");
            byte[] ts = Conversion.toByteArr32(timestamp);
            byte[] req = BLETypeConversions.join(dataType.getValue(), ts);
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(command, (byte) 4, req));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to remove data content ", (Throwable) e);
        }
    }

    private void handleDataContentAck(byte[] value) {
        LOG.info(" Received data content start ");
    }

    /* JADX WARN: Removed duplicated region for block: B:42:0x02bf A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:50:? A[Catch: Exception -> 0x02c9, SYNTHETIC, TRY_LEAVE, TryCatch #4 {Exception -> 0x02c9, blocks: (B:34:0x02b0, B:49:0x02c8, B:48:0x02c5, B:43:0x02bf), top: B:2:0x0036, inners: #0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void handleContentDataChunk(byte[] r36) {
        /*
            Method dump skipped, instructions count: 730
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.handleContentDataChunk(byte[]):void");
    }

    private void handleEndOfDataChunks(int chunkNo, DataType type) {
        if (!this.dataToFetch.isEmpty() && chunkNo == this.dataToFetch.get(Integer.valueOf(this.requestedDataTimestamp)).intValue() - 1) {
            this.dataToFetch.remove(Integer.valueOf(this.requestedDataTimestamp));
            removeDataContentForTimestamp(this.requestedDataTimestamp, this.currentDataType);
            if (!this.dataToFetch.isEmpty()) {
                Map.Entry<Integer, Integer> currentValue = this.dataToFetch.entrySet().iterator().next();
                this.requestedDataTimestamp = currentValue.getKey().intValue();
                requestDataContentForTimestamp(this.requestedDataTimestamp, type);
                return;
            } else {
                this.dataSlots = 0;
                if (type.equals(DataType.HEART_RATE)) {
                    this.currentDataType = DataType.SLEEP;
                    requestDataCount(this.currentDataType);
                    return;
                }
                return;
            }
        }
        if (this.dataToFetch.isEmpty()) {
            this.dataSlots = 0;
            if (type.equals(DataType.HEART_RATE)) {
                this.currentDataType = DataType.SLEEP;
                requestDataCount(this.currentDataType);
            }
        }
    }

    private void handleBpMeasureResult(byte[] value) {
        if (value.length < 11) {
            LOG.info(" BP Measure started. Waiting for result ");
            C2505GB.toast("BP Measure started. Waiting for result...", 1, 1);
            return;
        }
        LOG.info(" Received BP live data ");
        int high = Conversion.fromByteArr16(value[8], value[9]);
        int low = Conversion.fromByteArr16(value[10], value[11]);
        int timestamp = Conversion.fromByteArr16(value[12], value[13], value[14], value[15]);
        C2505GB.toast("Calculated BP data: low: " + low + ", high: " + high, 1, 1);
        LOG.info(" Calculated BP data: timestamp: " + timestamp + ", high: " + high + ", low: " + low);
    }

    private void handleAck() {
        try {
            TransactionBuilder builder = performInitialized("handleAck");
            builder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand());
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(" Unable to response to ACK ", (Throwable) e);
        }
    }

    private byte[] buildCommand() {
        byte[] result = new byte[7];
        System.arraycopy(WatchXPlusConstants.CMD_HEADER, 0, result, 0, 5);
        result[2] = (byte) (result.length - 6);
        result[3] = 49;
        int i = this.sequenceNumber;
        this.sequenceNumber = i + 1;
        result[4] = (byte) i;
        result[5] = 0;
        result[result.length - 1] = calculateChecksum(result);
        return result;
    }

    private void handleSportAimStatus(byte[] value) {
        int stepsAim = Conversion.fromByteArr16(value[8], value[9]);
        LOG.info(" Received goal stepsAim: " + stepsAim);
    }

    private void handleStepsInfo(byte[] value) {
        int steps = Conversion.fromByteArr16(value[8], value[9]);
        LOG.info(" Received steps count: " + steps);
        Calendar date = GregorianCalendar.getInstance();
        int timestamp = (int) (date.getTimeInMillis() / 1000);
        int dayStepCount = getStepsOnDay(timestamp);
        int newSteps = steps - dayStepCount;
        if (newSteps > 0) {
            LOG.info("adding " + newSteps + " steps");
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    WatchXPlusSampleProvider provider = new WatchXPlusSampleProvider(getDevice(), dbHandler.getDaoSession());
                    WatchXPlusActivitySample sample = createSample(dbHandler, timestamp);
                    sample.setTimestamp(timestamp);
                    sample.setRawKind(ActivityKind.ACTIVITY.getCode());
                    sample.setSteps(newSteps);
                    sample.setProvider(provider);
                    provider.addGBActivitySample(sample);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception ex) {
                LOG.warn(ex.getMessage());
            }
        }
    }

    private int getStepsOnDay(int timeStamp) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Calendar dayStart = new GregorianCalendar();
                Calendar dayEnd = new GregorianCalendar();
                getDayStartEnd(timeStamp, dayStart, dayEnd);
                WatchXPlusSampleProvider provider = new WatchXPlusSampleProvider(getDevice(), dbHandler.getDaoSession());
                List<WatchXPlusActivitySample> samples = provider.getAllActivitySamples((int) (dayStart.getTimeInMillis() / 1000), (int) (dayEnd.getTimeInMillis() / 1000));
                int totalSteps = 0;
                for (WatchXPlusActivitySample sample : samples) {
                    totalSteps += sample.getSteps();
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
                return totalSteps;
            } finally {
            }
        } catch (Exception ex) {
            LOG.warn(ex.getMessage());
            return 0;
        }
    }

    private void getDayStartEnd(int timeStamp, Calendar start, Calendar end) {
        int timeStampStart = (timeStamp / 86400) * 86400;
        int timeStampEnd = 86400 + timeStampStart;
        start.setTimeInMillis(timeStampStart * 1000);
        end.setTimeInMillis(timeStampEnd * 1000);
    }

    private WatchXPlusActivitySample createSample(DBHandler dbHandler, int timestamp) {
        Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
        Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
        return new WatchXPlusActivitySample(timestamp, deviceId.longValue(), userId.longValue(), null, ActivityKind.UNKNOWN.getCode(), -1, -1, -1, -1, -1);
    }

    private byte[] buildCommand(byte[] command, byte action) {
        return buildCommand(command, action, null);
    }

    private byte[] buildCommand(byte[] command, byte action, byte[] value) {
        if (Arrays.equals(command, WatchXPlusConstants.CMD_CALIBRATION_TASK)) {
            this.ACK_CALIBRATION = (byte) this.sequenceNumber;
        }
        byte[] command2 = BLETypeConversions.join(command, value);
        byte[] result = new byte[command2.length + 7];
        System.arraycopy(WatchXPlusConstants.CMD_HEADER, 0, result, 0, 5);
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
        this.batteryInfo.state = value[8] == 1 ? BatteryState.BATTERY_NORMAL : BatteryState.BATTERY_LOW;
        this.batteryInfo.level = value[9];
        handleGBDeviceEvent(this.batteryInfo);
    }

    private void handleShakeState(byte[] value) {
        String light = (value[11] & 1) == 1 ? "lightScreen on" : "lightScreen off";
        String refuse = (((value[11] & 2) >> 1) & 1) != 1 ? "refuseCall off" : "refuseCall on";
        LOG.info(" handleShakeState: " + light + org.apache.commons.lang3.StringUtils.SPACE + refuse);
    }

    private void handleDisconnectReminderState(byte[] value) {
        boolean z = true;
        if (1 != value[8]) {
            z = false;
        }
        LOG.info(" disconnectReminder: " + z + " val: " + ((int) value[8]));
    }

    private void syncPreferences(TransactionBuilder transaction) {
        setHeadsUpScreen(transaction);
        setDNDHours(transaction);
        setDisconnectReminder(transaction);
        setLanguageAndTimeFormat(transaction);
        setAltitude(transaction);
        setLongSitHours(transaction);
        ActivityUser activityUser = new ActivityUser();
        setPersonalInformation(transaction, activityUser.getHeightCm(), activityUser.getWeightKg(), activityUser.getAge(), activityUser.getGender());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onReverseFindDevice(boolean start) {
        if (start) {
            SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            int findPhone = WatchXPlusDeviceCoordinator.getFindPhone(sharedPreferences);
            if (findPhone != 0) {
                GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                evaluateGBDeviceEvent(findPhoneEvent);
                if (findPhone > 0) {
                    this.mFindPhoneHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport.4
                        @Override // java.lang.Runnable
                        public void run() {
                            WatchXPlusDeviceSupport.this.onReverseFindDevice(false);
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

    private void setHeadsUpScreen(TransactionBuilder transactionBuilder) {
        boolean enable = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_LIFTWRIST_NOSHED, false);
        boolean shakeReject = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_SHAKE_REJECT, false);
        byte refuseCall = shakeReject ? (byte) 1 : (byte) 0;
        byte lightScreen = 0;
        if (enable) {
            lightScreen = 1;
        }
        byte b = (byte) ((refuseCall << 1) + lightScreen);
        byte[] liftScreen = {0, 0, 0, b};
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_SHAKE_SWITCH, (byte) 1, liftScreen));
    }

    private void setDisconnectReminder(TransactionBuilder transactionBuilder) {
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_DISCONNECT_REMIND, (byte) 1, new byte[]{GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED, false) ? (byte) 1 : (byte) 0}));
    }

    private void getShakeStatus(TransactionBuilder transactionBuilder) {
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_SHAKE_SWITCH, (byte) 2));
    }

    private void setAltitude(TransactionBuilder transactionBuilder) {
        String altitudeString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_ALTITUDE_CALIBRATE, "200");
        int mAltitude = Integer.parseInt(altitudeString);
        if (mAltitude < 0) {
            mAltitude = (Math.abs(mAltitude) ^ 65535) + 1;
        }
        int mAirPressure = Math.abs(0);
        byte[] bArr = {(byte) (mAltitude >> 8), (byte) mAltitude, (byte) (mAirPressure >> 8), (byte) mAirPressure};
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_ALTITUDE, (byte) 1, bArr));
        LOG.info(" setAltitude: " + mAltitude);
    }

    private void setLanguageAndTimeFormat(TransactionBuilder transactionBuilder) {
        byte setLanguage;
        byte setTimeMode;
        String languageString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_LANGUAGE, MiBandConst.MI_1);
        if (languageString == null || languageString.equals(MiBandConst.MI_1)) {
            setLanguage = 1;
        } else {
            setLanguage = 0;
        }
        String timeformatString = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).getString(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT, MiBandConst.MI_1);
        if (timeformatString == null) {
            throw new AssertionError();
        }
        if (timeformatString.equals(getContext().getString(C1661R.string.p_timeformat_24h))) {
            setTimeMode = 0;
        } else {
            setTimeMode = 1;
        }
        byte[] bArr = {setLanguage, setTimeMode};
        transactionBuilder.write(getCharacteristic(WatchXPlusConstants.UUID_CHARACTERISTIC_WRITE), buildCommand(WatchXPlusConstants.CMD_TIME_LANGUAGE, (byte) 1, bArr));
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LocalBroadcastManager broadcastManager = LocalBroadcastManager.getInstance(getContext());
        broadcastManager.unregisterReceiver(this.broadcastReceiver);
        super.dispose();
    }

    private static double onSamplingInterval(int i, int i2) {
        switch (i) {
            case 1:
                return Math.pow(10.0d, -6.0d) * 1.0d * i2;
            case 2:
                return Math.pow(10.0d, -3.0d) * 1.0d * i2;
            case 3:
                return i2;
            case 4:
                return Math.pow(10.0d, -6.0d) * 10.0d * i2;
            case 5:
                return Math.pow(10.0d, -3.0d) * 10.0d * i2;
            case 6:
                return i2 * 10;
            default:
                return i2 * 10;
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

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public static class Conversion {
        private Conversion() {
        }

        static byte[] toByteArr16(int value) {
            return new byte[]{(byte) (value >> 8), (byte) value};
        }

        static int fromByteArr16(byte... value) {
            int intValue = 0;
            for (int i2 = 0; i2 < value.length; i2++) {
                intValue += (value[i2] & 255) << (((value.length - 1) - i2) * 8);
            }
            return intValue;
        }

        static byte[] toByteArr32(int value) {
            return new byte[]{(byte) (value >> 24), (byte) (value >> 16), (byte) (value >> 8), (byte) value};
        }
    }
}
