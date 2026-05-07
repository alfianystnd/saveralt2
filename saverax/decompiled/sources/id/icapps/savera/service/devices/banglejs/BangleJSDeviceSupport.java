package id.icapps.savera.service.devices.banglejs;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Base64;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.text.HtmlCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import com.android.volley.AuthFailureError;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import cyanogenmod.providers.DataUsageContract;
import cyanogenmod.providers.ThemesContract;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.BackupRestoreProgressActivity;
import id.icapps.savera.activities.WakeActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.capabilities.loyaltycards.BarcodeFormat;
import id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.deviceevents.GBDeviceEventScreenshot;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.banglejs.BangleJSConstants;
import id.icapps.savera.devices.banglejs.BangleJSSampleProvider;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.entities.BangleJSActivitySample;
import id.icapps.savera.entities.CalendarSyncState;
import id.icapps.savera.entities.CalendarSyncStateDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.externalevents.CalendarReceiver;
import id.icapps.savera.externalevents.gps.GBLocationProviderType;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.externalevents.opentracks.Track;
import id.icapps.savera.externalevents.sleepasandroid.SleepAsAndroidAction;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.SleepAsAndroidSender;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.BtLEQueue;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.EmojiConverter;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.Prefs;
import io.wax911.emojify.EmojiManager;
import io.wax911.emojify.parser.EmojiParserKt;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SimpleTimeZone;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import kotlinx.coroutines.debug.internal.DebugCoroutineInfoImplKt;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/* loaded from: classes9.dex */
public class BangleJSDeviceSupport extends AbstractBTLEDeviceSupport {
    public static final String BANGLEJS_COMMAND_RX = "banglejs_command_rx";
    public static final String BANGLEJS_COMMAND_TX = "banglejs_command_tx";
    private static final String BANGLE_ACTION_UART_TX = "com.banglejs.uart.tx";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BangleJSDeviceSupport.class);
    public static final int MAX_RECEIVE_HISTORY_CHARS = 100000;
    static String lastStateString;
    private boolean allowHighMTU;
    int bangleCommandSeq;
    private BroadcastReceiver globalUartReceiver;
    private boolean gpsUpdateSetup;
    private int lastBatteryPercent;
    private final LimitedQueue<Integer, Long> mNotificationReplyAction;
    private int mtuSize;
    private boolean realtimeHRM;
    private int realtimeHRMInterval;
    private boolean realtimeStep;
    private String receiveHistory;
    private String receivedLine;
    private RequestQueue requestQueue;
    private BluetoothGattCharacteristic rxCharacteristic;
    private SleepAsAndroidSender sleepAsAndroidSender;
    private BluetoothGattCharacteristic txCharacteristic;

    /* loaded from: classes9.dex */
    public enum BangleJSBitmapStyle {
        MONOCHROME,
        MONOCHROME_TRANSPARENT,
        RGB_3BPP,
        RGB_3BPP_TRANSPARENT
    }

    public BangleJSDeviceSupport() {
        super(LOG);
        this.rxCharacteristic = null;
        this.txCharacteristic = null;
        this.allowHighMTU = false;
        this.mtuSize = 20;
        this.bangleCommandSeq = 0;
        this.receivedLine = "";
        this.receiveHistory = "";
        this.realtimeHRM = false;
        this.realtimeStep = false;
        this.realtimeHRMInterval = 10;
        this.lastBatteryPercent = -1;
        this.mNotificationReplyAction = new LimitedQueue<>(16);
        this.gpsUpdateSetup = false;
        this.globalUartReceiver = null;
        this.requestQueue = null;
        addSupportedService(BangleJSConstants.UUID_SERVICE_NORDIC_UART);
        registerLocalIntents();
        registerGlobalIntents();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        stopGlobalUartReceiver();
        stopLocationUpdate();
        stopRequestQueue();
    }

    private void stopGlobalUartReceiver() {
        if (this.globalUartReceiver != null) {
            GBApplication.getContext().unregisterReceiver(this.globalUartReceiver);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopLocationUpdate() {
        if (!this.gpsUpdateSetup) {
            return;
        }
        LOG.info("Stop location updates");
        GBLocationService.stop(getContext(), getDevice());
        this.gpsUpdateSetup = false;
    }

    private void stopRequestQueue() {
        if (this.requestQueue != null) {
            this.requestQueue.stop();
        }
    }

    private RequestQueue getRequestQueue() {
        if (this.requestQueue == null) {
            this.requestQueue = Volley.newRequestQueue(getContext());
        }
        return this.requestQueue;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addReceiveHistory(String s) {
        this.receiveHistory += s;
        if (this.receiveHistory.length() > 100000) {
            this.receiveHistory = this.receiveHistory.substring(this.receiveHistory.length() - 100000);
        }
    }

    private void registerLocalIntents() {
        IntentFilter commandFilter = new IntentFilter();
        commandFilter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        commandFilter.addAction(BANGLEJS_COMMAND_TX);
        BroadcastReceiver commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                String action = intent.getAction();
                switch (action.hashCode()) {
                    case -1611344103:
                        if (action.equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1290321565:
                        if (action.equals(BangleJSDeviceSupport.BANGLEJS_COMMAND_TX)) {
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
                        String data = String.valueOf(intent.getExtras().get("DATA"));
                        BtLEQueue queue = BangleJSDeviceSupport.this.getQueue();
                        if (queue == null) {
                            BangleJSDeviceSupport.LOG.warn("BANGLEJS_COMMAND_TX received, but getQueue()==null (state=" + BangleJSDeviceSupport.this.gbDevice.getStateString(context) + ")");
                            return;
                        }
                        try {
                            TransactionBuilder builder = BangleJSDeviceSupport.this.performInitialized("TX");
                            BangleJSDeviceSupport.this.uartTx(builder, data);
                            builder.queue(queue);
                            return;
                        } catch (IOException e) {
                            C2505GB.toast(BangleJSDeviceSupport.this.getContext(), "Error in TX: " + e.getLocalizedMessage(), 1, 3);
                            return;
                        }
                    case 1:
                        String stateString = BangleJSDeviceSupport.this.gbDevice != null ? BangleJSDeviceSupport.this.gbDevice.getStateString(context) : "";
                        if (!stateString.equals(BangleJSDeviceSupport.lastStateString)) {
                            BangleJSDeviceSupport.lastStateString = stateString;
                            BangleJSDeviceSupport.LOG.info("ACTION_DEVICE_CHANGED " + stateString);
                            BangleJSDeviceSupport.this.addReceiveHistory("\n================================================\nACTION_DEVICE_CHANGED " + stateString + StringUtils.SPACE + new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.US).format(Calendar.getInstance().getTime()) + "\n================================================\n");
                        }
                        if (BangleJSDeviceSupport.this.gbDevice != null) {
                            if (BangleJSDeviceSupport.this.gbDevice.getState() == GBDevice.State.NOT_CONNECTED || BangleJSDeviceSupport.this.gbDevice.getState() == GBDevice.State.WAITING_FOR_RECONNECT) {
                                BangleJSDeviceSupport.this.stopLocationUpdate();
                                return;
                            }
                            return;
                        }
                        return;
                    default:
                        return;
                }
            }
        };
        LocalBroadcastManager.getInstance(GBApplication.getContext()).registerReceiver(commandReceiver, commandFilter);
    }

    private void registerGlobalIntents() {
        IntentFilter commandFilter = new IntentFilter();
        commandFilter.addAction(BANGLE_ACTION_UART_TX);
        this.globalUartReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                String action = intent.getAction();
                switch (action.hashCode()) {
                    case -1659106243:
                        if (action.equals(BangleJSDeviceSupport.BANGLE_ACTION_UART_TX)) {
                            c = 0;
                            break;
                        }
                    default:
                        c = 65535;
                        break;
                }
                switch (c) {
                    case 0:
                        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(BangleJSDeviceSupport.this.gbDevice.getAddress()));
                        if (devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DEVICE_INTENTS, false)) {
                            String data = intent.getStringExtra("line");
                            if (data == null) {
                                C2505GB.toast(BangleJSDeviceSupport.this.getContext(), "UART TX Intent, but no 'line' supplied", 1, 3);
                                return;
                            }
                            if (!data.endsWith(StringUtils.f882LF)) {
                                data = data + StringUtils.f882LF;
                            }
                            try {
                                TransactionBuilder builder = BangleJSDeviceSupport.this.performInitialized("TX");
                                BangleJSDeviceSupport.this.uartTx(builder, data);
                                builder.queue(BangleJSDeviceSupport.this.getQueue());
                                return;
                            } catch (IOException e) {
                                C2505GB.toast(BangleJSDeviceSupport.this.getContext(), "Error in TX: " + e.getLocalizedMessage(), 1, 3);
                                return;
                            }
                        }
                        return;
                    default:
                        return;
                }
            }
        };
        ContextCompat.registerReceiver(GBApplication.getContext(), this.globalUartReceiver, commandFilter, 2);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        if (this.sleepAsAndroidSender == null) {
            this.sleepAsAndroidSender = new SleepAsAndroidSender(this.gbDevice);
        }
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.rxCharacteristic = getCharacteristic(BangleJSConstants.UUID_CHARACTERISTIC_NORDIC_UART_RX);
        this.txCharacteristic = getCharacteristic(BangleJSConstants.UUID_CHARACTERISTIC_NORDIC_UART_TX);
        if (this.rxCharacteristic == null || this.txCharacteristic == null) {
            LOG.warn("RX/TX characteristics are null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
        }
        builder.setCallback(this);
        builder.notify(this.rxCharacteristic, true);
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        this.allowHighMTU = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_ALLOW_HIGH_MTU, true);
        if (this.allowHighMTU) {
            builder.requestMtu(131);
        }
        Prefs prefs = GBApplication.getPrefs();
        if (prefs.getBoolean("datetime_synconconnect", true)) {
            transmitTime(builder);
        }
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        if (getDevice().getFirmwareVersion() == null) {
            getDevice().setFirmwareVersion("N/A");
            getDevice().setFirmwareVersion2("N/A");
        }
        this.lastBatteryPercent = -1;
        LOG.info("Initialization Done");
        requestBangleGPSPowerStatus();
        return builder;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uartTx(TransactionBuilder builder, String str) {
        byte[] bytes = str.getBytes(StandardCharsets.ISO_8859_1);
        LOG.info("UART TX: " + str);
        addReceiveHistory("\n================================================\nSENDING " + str + "\n================================================\n");
        int i = 0;
        while (i < bytes.length) {
            int l = bytes.length - i;
            if (l > this.mtuSize) {
                l = this.mtuSize;
            }
            byte[] packet = new byte[l];
            System.arraycopy(bytes, i, packet, 0, l);
            builder.write(this.txCharacteristic, packet);
            i += this.mtuSize;
        }
    }

    private String jsonToStringInternal(Object v) {
        if (v instanceof String) {
            String s = (String) v;
            StringBuilder json = new StringBuilder("\"");
            boolean hasUnicode = false;
            int i = 0;
            while (true) {
                if (i >= s.length()) {
                    break;
                }
                int ch2 = s.charAt(i);
                int nextCh = i + 1 < s.length() ? s.charAt(i + 1) : 0;
                if (ch2 > 255) {
                    hasUnicode = true;
                }
                if (ch2 < 8) {
                    if (nextCh < 48 || nextCh > 55) {
                        json.append("\\").append(ch2);
                    } else {
                        json.append("\\x0").append(ch2);
                    }
                } else if (ch2 == 8) {
                    json.append("\\b");
                } else if (ch2 == 9) {
                    json.append("\\t");
                } else if (ch2 == 10) {
                    json.append("\\n");
                } else if (ch2 == 11) {
                    json.append("\\v");
                } else if (ch2 == 12) {
                    json.append("\\f");
                } else if (ch2 == 16) {
                    json.append("\\20");
                } else if (ch2 == 34) {
                    json.append("\\\"");
                } else if (ch2 == 92) {
                    json.append("\\\\");
                } else if (ch2 < 32 || ch2 == 127 || ch2 == 173 || (ch2 >= 194 && ch2 <= 244)) {
                    json.append("\\x").append(Integer.toHexString((ch2 & 255) | 256).substring(1));
                } else if (ch2 > 255) {
                    json.append("\\u").append(Integer.toHexString((65535 & ch2) | 65536).substring(1));
                } else {
                    json.append(s.charAt(i));
                }
                i++;
            }
            if (!hasUnicode && json.length() > ((s.length() * 4) / 3) + 5) {
                byte[] bytes = s.getBytes(StandardCharsets.ISO_8859_1);
                return "atob(\"" + Base64.encodeToString(bytes, 0).replaceAll(StringUtils.f882LF, "") + "\")";
            }
            return json.append("\"").toString();
        }
        if (v instanceof JSONArray) {
            JSONArray a = (JSONArray) v;
            StringBuilder json2 = new StringBuilder("[");
            for (int i2 = 0; i2 < a.length(); i2++) {
                if (i2 > 0) {
                    json2.append(",");
                }
                Object o = null;
                try {
                    o = a.get(i2);
                } catch (JSONException e) {
                    LOG.warn("jsonToString array error: " + e.getLocalizedMessage());
                }
                json2.append(jsonToStringInternal(o));
            }
            return json2.append("]").toString();
        }
        if (v instanceof JSONObject) {
            JSONObject obj = (JSONObject) v;
            StringBuilder json3 = new StringBuilder("{");
            Iterator<String> iter = obj.keys();
            while (iter.hasNext()) {
                String key = iter.next();
                Object o2 = null;
                try {
                    o2 = obj.get(key);
                } catch (JSONException e2) {
                    LOG.warn("jsonToString object error: " + e2.getLocalizedMessage());
                }
                json3.append("\"").append(key).append("\":").append(jsonToStringInternal(o2));
                if (iter.hasNext()) {
                    json3.append(",");
                }
            }
            return json3.append("}").toString();
        }
        if (v == null) {
            return BuildConfig.GIT_HASH_SHORT;
        }
        return v.toString();
    }

    public String jsonToString(JSONObject jsonObj) {
        return jsonToStringInternal(jsonObj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uartTxJSON(String taskName, JSONObject json) {
        try {
            TransactionBuilder builder = performInitialized(taskName);
            uartTx(builder, "\u0010GB(" + jsonToString(json) + ")\n");
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error in " + taskName + ": " + e.getLocalizedMessage(), 1, 3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uartTxJSONError(String taskName, String message, String id2) {
        JSONObject o = new JSONObject();
        try {
            o.put("t", taskName);
            if (id2 != null) {
                o.put(PackageConfigHelper.DB_ID, id2);
            }
            o.put(NotificationCompat.CATEGORY_ERROR, message);
        } catch (JSONException e) {
            C2505GB.toast(getContext(), "uartTxJSONError: " + e.getLocalizedMessage(), 1, 3);
        }
        uartTxJSON(taskName, o);
    }

    private void handleUartRxLine(String line) {
        LOG.info("UART RX LINE: " + line);
        if (line.length() == 0) {
            return;
        }
        if (">Uncaught ReferenceError: \"GB\" is not defined".equals(line)) {
            C2505GB.toast(getContext(), "'Android Integration' plugin not installed on Bangle.js", 1, 3);
            return;
        }
        if (line.charAt(0) == '{') {
            try {
                JSONObject json = new JSONObject(line);
                if (json.has("t")) {
                    handleUartRxJSON(json);
                    LOG.info("UART RX JSON parsed successfully");
                } else {
                    LOG.warn("UART RX JSON parsed but doesn't contain 't' - ignoring");
                }
                return;
            } catch (JSONException e) {
                LOG.error("UART RX JSON parse failure: " + e.getLocalizedMessage());
                C2505GB.toast(getContext(), "Malformed JSON from Bangle.js: " + e.getLocalizedMessage(), 1, 3);
                return;
            }
        }
        if (!line.startsWith("data:image/bmp;base64,")) {
            LOG.info("UART RX line started with " + ((int) line.charAt(0)) + " - ignoring");
            return;
        }
        LOG.debug("Got screenshot bmp");
        byte[] screenshotBytes = Base64.decode(line.substring(21), 0);
        GBDeviceEventScreenshot gbDeviceEventScreenshot = new GBDeviceEventScreenshot(screenshotBytes);
        evaluateGBDeviceEvent(gbDeviceEventScreenshot);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void handleUartRxJSON(JSONObject json) throws JSONException {
        char c;
        String packetType = json.getString("t");
        boolean z = false;
        switch (packetType.hashCode()) {
            case -2047617744:
                if (packetType.equals("gps_power")) {
                    c = 17;
                    break;
                }
                c = 65535;
                break;
            case -1659233944:
                if (packetType.equals("actfetch")) {
                    c = '\t';
                    break;
                }
                c = 65535;
                break;
            case -1422970949:
                if (packetType.equals("actTrk")) {
                    c = '\f';
                    break;
                }
                c = 65535;
                break;
            case -1183762788:
                if (packetType.equals("intent")) {
                    c = 15;
                    break;
                }
                c = 65535;
                break;
            case -1039689911:
                if (packetType.equals("notify")) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case -892481550:
                if (packetType.equals("status")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 96402:
                if (packetType.equals("act")) {
                    c = '\n';
                    break;
                }
                c = 65535;
                break;
            case 116643:
                if (packetType.equals("ver")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 3045982:
                if (packetType.equals(NotificationCompat.CATEGORY_CALL)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 3143036:
                if (packetType.equals(Action.FILE_ATTRIBUTE)) {
                    c = 16;
                    break;
                }
                c = 65535;
                break;
            case 3213448:
                if (packetType.equals("http")) {
                    c = CharUtils.f879CR;
                    break;
                }
                c = 65535;
                break;
            case 3237038:
                if (packetType.equals("info")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 3641990:
                if (packetType.equals("warn")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 92629224:
                if (packetType.equals("accel")) {
                    c = 18;
                    break;
                }
                c = 65535;
                break;
            case 96784904:
                if (packetType.equals("error")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 104263205:
                if (packetType.equals("music")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 236164264:
                if (packetType.equals("force_calendar_sync")) {
                    c = 14;
                    break;
                }
                c = 65535;
                break;
            case 415892277:
                if (packetType.equals("findPhone")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1938366678:
                if (packetType.equals("actTrksList")) {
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
                C2505GB.toast(getContext(), "Bangle.js: " + json.getString(NotificationCompat.CATEGORY_MESSAGE), 1, 1);
                return;
            case 1:
                C2505GB.toast(getContext(), "Bangle.js: " + json.getString(NotificationCompat.CATEGORY_MESSAGE), 1, 2);
                return;
            case 2:
                C2505GB.toast(getContext(), "Bangle.js: " + json.getString(NotificationCompat.CATEGORY_MESSAGE), 1, 3);
                return;
            case 3:
                GBDeviceEventVersionInfo gbDeviceEventVersionInfo = new GBDeviceEventVersionInfo();
                if (json.has("fw")) {
                    gbDeviceEventVersionInfo.fwVersion = json.getString("fw");
                }
                if (json.has("hw")) {
                    gbDeviceEventVersionInfo.hwVersion = json.getString("hw");
                }
                evaluateGBDeviceEvent(gbDeviceEventVersionInfo);
                return;
            case 4:
                if (json.has("n") && json.getBoolean("n")) {
                    z = true;
                }
                boolean start = z;
                GBDeviceEventFindPhone deviceEventFindPhone = new GBDeviceEventFindPhone();
                deviceEventFindPhone.event = start ? GBDeviceEventFindPhone.Event.START : GBDeviceEventFindPhone.Event.STOP;
                evaluateGBDeviceEvent(deviceEventFindPhone);
                return;
            case 5:
                GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.valueOf(json.getString("n").toUpperCase());
                evaluateGBDeviceEvent(deviceEventMusicControl);
                return;
            case 6:
                GBDeviceEventCallControl deviceEventCallControl = new GBDeviceEventCallControl();
                deviceEventCallControl.event = GBDeviceEventCallControl.Event.valueOf(json.getString("n").toUpperCase());
                evaluateGBDeviceEvent(deviceEventCallControl);
                return;
            case 7:
                handleBatteryStatus(json);
                return;
            case '\b':
                handleNotificationControl(json);
                return;
            case '\t':
                handleActivityFetch(json);
                return;
            case '\n':
                handleActivity(json);
                return;
            case 11:
                JSONObject requestTrackObj = BangleJSActivityTrack.handleActTrksList(json, getDevice(), getContext());
                if (requestTrackObj != null) {
                    uartTxJSON("requestActivityTrackLog", requestTrackObj);
                    return;
                }
                return;
            case '\f':
                JSONObject requestTrackObj2 = BangleJSActivityTrack.handleActTrk(json, getDevice(), getContext());
                if (requestTrackObj2 != null) {
                    uartTxJSON("requestActivityTrackLog", requestTrackObj2);
                    return;
                }
                return;
            case '\r':
                handleHttp(json);
                return;
            case 14:
                handleCalendarSync(json);
                return;
            case 15:
                handleIntent(json);
                return;
            case 16:
                handleFile(json);
                return;
            case 17:
                boolean status = json.getBoolean("status");
                LOG.info("Got gps power status: " + status);
                if (status) {
                    setupGPSUpdateTimer();
                    return;
                } else {
                    stopLocationUpdate();
                    return;
                }
            case 18:
                handleAcceleration(json);
                return;
            default:
                LOG.info("UART RX JSON packet type '" + packetType + "' not understood.");
                return;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSleepAsAndroidAction(String action, Bundle extras) {
        char c;
        try {
            this.sleepAsAndroidSender.validateAction(action);
            switch (action.hashCode()) {
                case -2054624687:
                    if (action.equals(SleepAsAndroidAction.SET_SUSPENDED)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -1934775263:
                    if (action.equals(SleepAsAndroidAction.START_TRACKING)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -1854596123:
                    if (action.equals(SleepAsAndroidAction.CHECK_CONNECTED)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -923916864:
                    if (action.equals(SleepAsAndroidAction.SHOW_NOTIFICATION)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -52158809:
                    if (action.equals(SleepAsAndroidAction.STOP_TRACKING)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 463493168:
                    if (action.equals(SleepAsAndroidAction.SET_BATCH_SIZE)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 865944712:
                    if (action.equals(SleepAsAndroidAction.UPDATE_ALARM)) {
                        c = 6;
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
                    this.sleepAsAndroidSender.confirmConnected();
                    return;
                case 1:
                    enableAccelSender(true);
                    this.sleepAsAndroidSender.startTracking();
                    return;
                case 2:
                    enableAccelSender(false);
                    this.sleepAsAndroidSender.stopTracking();
                    return;
                case 3:
                    boolean suspended = extras.getBoolean(DebugCoroutineInfoImplKt.SUSPENDED, false);
                    enableAccelSender(false);
                    this.sleepAsAndroidSender.pauseTracking(suspended);
                    return;
                case 4:
                    long batchSize = extras.getLong("SIZE", 12L);
                    this.sleepAsAndroidSender.setBatchSize(batchSize);
                    return;
                case 5:
                    NotificationSpec notificationSpec = new NotificationSpec();
                    notificationSpec.title = extras.getString("TITLE");
                    notificationSpec.body = extras.getString("BODY");
                    onNotification(notificationSpec);
                    return;
                case 6:
                    long alarmTimestamp = extras.getLong("TIMESTAMP");
                    setSleepAsAndroidAlarm(alarmTimestamp);
                    return;
                default:
                    LOG.warn("Received unsupported " + action);
                    return;
            }
        } catch (UnsupportedOperationException e) {
        }
    }

    private void enableAccelSender(boolean enable) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "accelsender");
            o.put(DataUsageContract.ENABLE, enable);
            o.put("interval", 1000);
            uartTxJSON("enableAccelSender", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    private void setSleepAsAndroidAlarm(long alarmTimestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(new Timestamp(alarmTimestamp).getTime());
        Alarm currentAlarm = DBHelper.getAlarms(this.gbDevice).get(SleepAsAndroidSender.getAlarmSlot());
        currentAlarm.setRepetition(0);
        currentAlarm.setHour(calendar.get(11));
        currentAlarm.setMinute(calendar.get(12));
        currentAlarm.setEnabled(true);
        currentAlarm.setUnused(false);
        DBHelper.store(currentAlarm);
        onSetAlarms(new ArrayList<>(DBHelper.getAlarms(this.gbDevice)));
    }

    private void handleAcceleration(JSONObject json) throws JSONException {
        if (json.has("accel")) {
            JSONObject accel = json.getJSONObject("accel");
            this.sleepAsAndroidSender.onAccelChanged((float) (accel.getDouble("x") * 9.80665d), (float) (accel.getDouble("y") * 9.80665d), (float) (accel.getDouble("z") * 9.80665d));
        }
    }

    private void handleBatteryStatus(JSONObject json) throws JSONException {
        GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
        batteryInfo.state = BatteryState.UNKNOWN;
        if (json.has("chg")) {
            batteryInfo.state = json.getInt("chg") == 1 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
        }
        if (json.has("bat")) {
            int b = json.getInt("bat");
            if (b < 0) {
                b = 0;
            }
            if (b > 100) {
                b = 100;
            }
            if (this.lastBatteryPercent < 0) {
                this.lastBatteryPercent = b;
            }
            if (batteryInfo.state == BatteryState.BATTERY_NORMAL && b > this.lastBatteryPercent) {
                b = this.lastBatteryPercent;
            }
            if (batteryInfo.state == BatteryState.BATTERY_CHARGING && b < this.lastBatteryPercent) {
                b = this.lastBatteryPercent;
            }
            this.lastBatteryPercent = b;
            batteryInfo.level = b;
        }
        if (json.has("volt")) {
            batteryInfo.voltage = (float) json.getDouble("volt");
        }
        handleGBDeviceEvent(batteryInfo);
    }

    private void handleNotificationControl(JSONObject json) throws JSONException {
        Long foundHandle;
        String response = json.getString("n").toUpperCase();
        LOG.debug("Notification response: " + response);
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        if (devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTIFICATION_WAKE_ON_OPEN, false) && response.equals("OPEN")) {
            WakeActivity.start(getContext());
        }
        GBDeviceEventNotificationControl deviceEvtNotificationControl = new GBDeviceEventNotificationControl();
        deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.valueOf(response);
        if (json.has(PackageConfigHelper.DB_ID)) {
            deviceEvtNotificationControl.handle = json.getInt(PackageConfigHelper.DB_ID);
        }
        if (json.has("tel")) {
            deviceEvtNotificationControl.phoneNumber = json.getString("tel");
        }
        if (json.has(NotificationCompat.CATEGORY_MESSAGE)) {
            deviceEvtNotificationControl.reply = json.getString(NotificationCompat.CATEGORY_MESSAGE);
        }
        if (deviceEvtNotificationControl.event == GBDeviceEventNotificationControl.Event.REPLY && (foundHandle = this.mNotificationReplyAction.lookup(Integer.valueOf((int) deviceEvtNotificationControl.handle))) != null) {
            deviceEvtNotificationControl.handle = foundHandle.longValue();
        }
        evaluateGBDeviceEvent(deviceEvtNotificationControl);
    }

    private void handleActivityFetch(JSONObject json) throws JSONException {
        String state = json.getString("state");
        if ("start".equals(state)) {
            C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, getContext());
            getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_activity_data));
        } else if ("end".equals(state)) {
            saveLastSyncTimestamp(System.currentTimeMillis() - 60000);
            getDevice().unsetBusyTask();
            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
        } else {
            LOG.warn("Unknown actfetch state {}", state);
        }
        GBDeviceEventUpdatePreferences event = new GBDeviceEventUpdatePreferences().withPreference(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_STATUS, state);
        evaluateGBDeviceEvent(event);
        getDevice().sendDeviceUpdateIntent(getContext());
    }

    private void handleActivity(JSONObject json) {
        BangleJSActivitySample sample = new BangleJSActivitySample();
        int timestamp = (int) (json.optLong("ts", System.currentTimeMillis()) / 1000);
        int hrm = json.optInt("hrm", 0);
        int steps = json.optInt("stp", 0);
        int intensity = json.optInt("mov", -1);
        boolean realtime = json.optInt("rt", 0) == 1;
        if (hrm > 0) {
            this.sleepAsAndroidSender.onHrChanged(hrm, 0L);
        }
        sample.setTimestamp(timestamp);
        sample.setRawKind(0);
        sample.setHeartRate(hrm);
        sample.setSteps(steps);
        sample.setRawIntensity(intensity);
        if (!realtime) {
            try {
                DBHandler dbHandler = GBApplication.acquireDB();
                try {
                    Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                    Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
                    BangleJSSampleProvider provider = new BangleJSSampleProvider(getDevice(), dbHandler.getDaoSession());
                    sample.setDeviceId(deviceId.longValue());
                    sample.setUserId(userId.longValue());
                    provider.upsertSample(sample);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                } finally {
                }
            } catch (Exception ex) {
                LOG.warn("Error saving activity: " + ex.getLocalizedMessage());
            }
        }
        if (realtime) {
            if (this.realtimeHRM || this.realtimeStep) {
                Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
            }
        }
    }

    private void handleHttp(JSONObject json) throws JSONException {
        String _id = null;
        try {
            _id = json.getString(PackageConfigHelper.DB_ID);
        } catch (JSONException e) {
        }
        String id2 = _id;
        uartTxJSONError("http", "Internet access not enabled, check Gadgetbridge Device Settings", id2);
    }

    /* renamed from: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport$3 */
    /* loaded from: classes9.dex */
    class C22723 implements Response.Listener<String> {
        final /* synthetic */ String val$id;
        final /* synthetic */ String val$xmlPath;
        final /* synthetic */ String val$xmlReturn;

        C22723(String str, String str2, String str3) {
            this.val$xmlPath = str;
            this.val$xmlReturn = str2;
            this.val$id = str3;
        }

        @Override // com.android.volley.Response.Listener
        public void onResponse(String response) {
            JSONObject o = new JSONObject();
            if (this.val$xmlPath.length() != 0) {
                try {
                    InputSource inputXML = new InputSource(new StringReader(response));
                    XPath xPath = XPathFactory.newInstance().newXPath();
                    if (this.val$xmlReturn.equals("array")) {
                        NodeList result = (NodeList) xPath.evaluate(this.val$xmlPath, inputXML, XPathConstants.NODESET);
                        response = null;
                        JSONArray arr = new JSONArray();
                        if (result != null) {
                            for (int i = 0; i < result.getLength(); i++) {
                                arr.put(result.item(i).getTextContent());
                            }
                        }
                        o.put("resp", arr);
                    } else {
                        response = xPath.evaluate(this.val$xmlPath, inputXML);
                    }
                } catch (Exception error) {
                    BangleJSDeviceSupport.this.uartTxJSONError("http", error.toString(), this.val$id);
                    return;
                }
            }
            try {
                o.put("t", "http");
                if (this.val$id != null) {
                    o.put(PackageConfigHelper.DB_ID, this.val$id);
                }
                if (response != null) {
                    o.put("resp", response);
                }
            } catch (JSONException e) {
                C2505GB.toast(BangleJSDeviceSupport.this.getContext(), "HTTP: " + e.getLocalizedMessage(), 1, 3);
            }
            BangleJSDeviceSupport.this.uartTxJSON("http", o);
        }
    }

    /* renamed from: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport$4 */
    /* loaded from: classes9.dex */
    class C22734 implements Response.ErrorListener {
        final /* synthetic */ String val$id;

        C22734(String str) {
            this.val$id = str;
        }

        @Override // com.android.volley.Response.ErrorListener
        public void onErrorResponse(VolleyError error) {
            BangleJSDeviceSupport.this.uartTxJSONError("http", error.toString(), this.val$id);
        }
    }

    /* renamed from: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport$5 */
    /* loaded from: classes9.dex */
    class C22745 extends StringRequest {
        final /* synthetic */ byte[] val$body;
        final /* synthetic */ Map val$headers;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C22745(int method, String url, Response.Listener listener, Response.ErrorListener errorListener, byte[] bArr, Map map) {
            super(method, url, listener, errorListener);
            this.val$body = bArr;
            this.val$headers = map;
        }

        @Override // com.android.volley.Request
        public byte[] getBody() throws AuthFailureError {
            return this.val$body == null ? super.getBody() : this.val$body;
        }

        @Override // com.android.volley.Request
        public Map<String, String> getHeaders() throws AuthFailureError {
            Map<String, String> h = new HashMap<>(super.getHeaders());
            if (this.val$headers != null) {
                for (String key : this.val$headers.keySet()) {
                    String value = (String) this.val$headers.get(key);
                    h.put(key, value);
                }
            }
            return h;
        }
    }

    private void handleCalendarSync(JSONObject json) throws JSONException {
        DaoSession session;
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false)) {
            LOG.debug("Ignoring calendar sync request, sync is disabled");
            return;
        }
        JSONArray ids = json.getJSONArray("ids");
        ArrayList<Long> idsList = new ArrayList<>(ids.length());
        ArrayList<Long> idsDeletedList = new ArrayList<>(ids.length());
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session2 = dbHandler.getDaoSession();
                Long deviceId = DBHelper.getDevice(this.gbDevice, session2).getId();
                List<CalendarSyncState> states = session2.getCalendarSyncStateDao().queryBuilder().where(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).build().list();
                LOG.info("force_calendar_sync on banglejs: " + ids.length() + " events on the device, " + states.size() + " on our db");
                for (int i = 0; i < ids.length(); i++) {
                    Long id2 = Long.valueOf(ids.getLong(i));
                    QueryBuilder<CalendarSyncState> qb = session2.getCalendarSyncStateDao().queryBuilder();
                    CalendarSyncState calendarSyncState = qb.where(qb.and(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), CalendarSyncStateDao.Properties.CalendarEntryId.m411eq(id2), new WhereCondition[0]), new WhereCondition[0]).build().unique();
                    if (calendarSyncState == null) {
                        idsDeletedList.add(id2);
                        onDeleteCalendarEvent((byte) 0, id2.longValue());
                        LOG.info("event id=" + id2 + " is on device id=" + deviceId + ", removing it there");
                    } else {
                        idsList.add(id2);
                    }
                }
                if (idsDeletedList.size() > 0) {
                    deleteCalendarEvents(idsDeletedList);
                }
                for (CalendarSyncState calendarSyncState2 : states) {
                    long id3 = calendarSyncState2.getCalendarEntryId();
                    if (idsList.contains(Long.valueOf(id3))) {
                        session = session2;
                    } else {
                        QueryBuilder<CalendarSyncState> qb2 = session2.getCalendarSyncStateDao().queryBuilder();
                        session = session2;
                        qb2.where(qb2.and(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), CalendarSyncStateDao.Properties.CalendarEntryId.m411eq(Long.valueOf(id3)), new WhereCondition[0]), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                        LOG.info("event id=" + id3 + " is not on device id=" + deviceId + ", removing from our db");
                    }
                    session2 = session;
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e1) {
            C2505GB.toast("Database Error while forcefully syncing Calendar", 0, 3, e1);
        }
        CalendarReceiver.forceSync();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x0173, code lost:
    
        if (r1.equals("broadcastreceiver") != false) goto L71;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void handleIntent(org.json.JSONObject r10) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 526
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport.handleIntent(org.json.JSONObject):void");
    }

    private Intent addIntentFlag(Intent intent, String flag) {
        try {
            Field flagField = Intent.class.getDeclaredField(flag);
            intent.addFlags(flagField.getInt(null));
        } catch (Exception e) {
            LOG.info("Flag '" + flag + "' isn't implemented or doesn't exist and was therefore not set.");
            C2505GB.toast(getContext(), "Flag '" + flag + "' isn't implemented or it doesn't exist and was therefore not set.", 1, 1);
        }
        return intent;
    }

    private void handleFile(JSONObject json) throws JSONException {
        try {
            File dir = new File(FileUtils.getExternalFilesDir() + "/" + FileUtils.makeValidFileName(getDevice().getName()));
            if (!dir.isDirectory() && !dir.mkdir()) {
                throw new IOException("Cannot create device specific directory for " + getDevice().getName());
            }
            String filename = json.getString("n");
            String filenameThatCantEscapeDir = filename.replaceAll("/", "");
            LOG.debug("Compare filename and filenameThatCantEscapeDir:\n" + filename + StringUtils.f882LF + filenameThatCantEscapeDir);
            File outputFile = new File(dir, filenameThatCantEscapeDir);
            String mode = "append";
            if (json.getString("m").equals("w")) {
                mode = "write";
            }
            try {
                FileUtils.copyStringToFile(json.getString("c"), outputFile, mode);
                LOG.info("Writing to " + outputFile);
            } catch (IOException e) {
                LOG.warn("Could not write to " + outputFile + "with error: " + e);
            }
        } catch (IOException e2) {
            LOG.error("Could not get directory to write to with error: " + e2);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        switch (config.hashCode()) {
            case -27078905:
                if (config.equals(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_START)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                fetchActivityData(0L);
                return;
            default:
                LOG.warn("Unknown config changed: {}", config);
                return;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        if (BangleJSConstants.UUID_CHARACTERISTIC_NORDIC_UART_RX.equals(characteristic.getUuid())) {
            byte[] chars = characteristic.getValue();
            if (this.allowHighMTU && chars.length > this.mtuSize) {
                this.mtuSize = chars.length;
            }
            int i = 0;
            while (i < chars.length) {
                boolean ignoreChar = false;
                if (chars[i] == 19) {
                    getQueue().setPaused(true);
                    LOG.info("RX: XOFF");
                    ignoreChar = true;
                }
                if (chars[i] == 17) {
                    getQueue().setPaused(false);
                    LOG.info("RX: XON");
                    ignoreChar = true;
                }
                if (ignoreChar) {
                    byte[] c = new byte[chars.length - 1];
                    System.arraycopy(chars, 0, c, 0, i);
                    System.arraycopy(chars, i + 1, c, i, (chars.length - i) - 1);
                    chars = c;
                    i--;
                }
                i++;
            }
            String packetStr = new String(chars, StandardCharsets.ISO_8859_1);
            LOG.debug("RX: " + packetStr);
            addReceiveHistory(packetStr);
            this.receivedLine += packetStr;
            while (this.receivedLine.contains(StringUtils.f882LF)) {
                int p = this.receivedLine.indexOf(StringUtils.f882LF);
                String line = this.receivedLine.substring(0, p > 0 ? p - 1 : 0);
                this.receivedLine = this.receivedLine.substring(p + 1);
                handleUartRxLine(line);
            }
            Intent intent = new Intent(BANGLEJS_COMMAND_RX);
            intent.putExtra("DATA", packetStr);
            int i2 = this.bangleCommandSeq;
            this.bangleCommandSeq = i2 + 1;
            intent.putExtra("SEQ", i2);
            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);
        }
        return false;
    }

    void transmitTime(TransactionBuilder builder) {
        long ts = System.currentTimeMillis();
        float tz = SimpleTimeZone.getDefault().getOffset(ts) / 3600000.0f;
        String cmd = "\u0010setTime(" + (ts / 1000) + ");";
        uartTx(builder, ((cmd + "E.setTimeZone(" + tz + ");") + "(s=>s&&(s.timezone=" + tz + ",require('Storage').write('setting.json',s)))(require('Storage').readJSON('setting.json',1))") + StringUtils.f882LF);
    }

    void requestBangleGPSPowerStatus() {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "is_gps_active");
            LOG.debug("Requesting gps power status: " + o.toString());
            uartTxJSON("is_gps_active", o);
        } catch (JSONException e) {
            C2505GB.toast(getContext(), "uartTxJSONError: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    void setupGPSUpdateTimer() {
        if (this.gpsUpdateSetup) {
            LOG.debug("GPS position timer is already setup");
            return;
        }
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()));
        if (devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DEVICE_GPS_UPDATE, false)) {
            int intervalLength = devicePrefs.getInt(DeviceSettingsPreferenceConst.PREF_DEVICE_GPS_UPDATE_INTERVAL, 1000);
            LOG.info("Setup location listener with an update interval of " + intervalLength + " ms");
            boolean onlyUseNetworkGPS = devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_DEVICE_GPS_USE_NETWORK_ONLY, false);
            LOG.info("Using combined GPS and NETWORK based location: " + onlyUseNetworkGPS);
            if (!onlyUseNetworkGPS) {
                try {
                    GBLocationService.start(getContext(), getDevice(), GBLocationProviderType.GPS, intervalLength);
                } catch (IllegalArgumentException e) {
                    LOG.warn("GPS provider could not be started", (Throwable) e);
                }
            }
            try {
                GBLocationService.start(getContext(), getDevice(), GBLocationProviderType.NETWORK, intervalLength);
            } catch (IllegalArgumentException e2) {
                LOG.warn("NETWORK provider could not be started", (Throwable) e2);
            }
        } else {
            C2505GB.toast("Phone gps data update is deactivated in the settings", 0, 1);
        }
        this.gpsUpdateSetup = true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        if (!GBApplication.getPrefs().getBoolean("use_updated_location_if_available", false)) {
            return;
        }
        LOG.debug("new location: " + location.toString());
        JSONObject o = new JSONObject();
        try {
            o.put("t", C2505GB.NOTIFICATION_CHANNEL_ID_GPS);
            o.put("lat", location.getLatitude());
            o.put("lon", location.getLongitude());
            o.put("alt", location.getAltitude());
            o.put("speed", location.getSpeed() * 3.6d);
            if (location.hasBearing()) {
                o.put("course", location.getBearing());
            }
            o.put("time", location.getTime());
            if (location.getExtras() != null) {
                LOG.debug("Found number of satellites: " + location.getExtras().getInt("satellites", -1));
                o.put("satellites", location.getExtras().getInt("satellites"));
            } else {
                o.put("satellites", 0);
            }
            o.put("hdop", location.getAccuracy());
            o.put("externalSource", true);
            o.put("gpsSource", location.getProvider());
            LOG.debug("Sending gps value: " + o.toString());
            uartTxJSON(C2505GB.NOTIFICATION_CHANNEL_ID_GPS, o);
        } catch (JSONException e) {
            C2505GB.toast(getContext(), "uartTxJSONError: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    private String renderUnicodeWordPartAsImage(String word) {
        EmojiManager emojiManager = EmojiConverter.getEmojiManager(getContext());
        boolean hasEmoji = !EmojiParserKt.extractEmojis(emojiManager, word).isEmpty();
        BangleJSBitmapStyle style = hasEmoji ? BangleJSBitmapStyle.RGB_3BPP_TRANSPARENT : BangleJSBitmapStyle.MONOCHROME_TRANSPARENT;
        return "\u0000" + bitmapToEspruinoString(textToBitmap(word), style);
    }

    private String renderUnicodeWordAsImage(String word) {
        boolean hasCJK = false;
        for (int i = 0; i < word.length(); i++) {
            char ch2 = word.charAt(i);
            hasCJK |= ch2 >= 19968 && ch2 <= 40959;
        }
        if (hasCJK) {
            StringBuilder result = new StringBuilder();
            for (int i2 = 0; i2 < word.length(); i2 += 2) {
                int len = 2;
                if (i2 + 2 > word.length()) {
                    len = word.length() - i2;
                }
                result.append(renderUnicodeWordPartAsImage(word.substring(i2, i2 + len)));
            }
            return result.toString();
        }
        return renderUnicodeWordPartAsImage(word);
    }

    public boolean isCharCodeEmoji(char ch2) {
        if (ch2 >= 8592 && ch2 <= 8703) {
            return true;
        }
        if (ch2 >= 9728 && ch2 <= 9983) {
            return true;
        }
        if (ch2 >= 9984 && ch2 <= 10175) {
            return true;
        }
        if (ch2 >= 12288 && ch2 <= 12351) {
            return true;
        }
        if (ch2 < 55296 || ch2 > 57343) {
            return ch2 >= 65024 && ch2 <= 65039;
        }
        return true;
    }

    public String renderUnicodeAsImage(String txt) {
        int i;
        if (txt == null) {
            return null;
        }
        String txt2 = txt.replaceAll("…", "...");
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        if (!devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_BANGLEJS_TEXT_BITMAP, false)) {
            return EmojiConverter.convertUnicodeEmojiToAscii(txt2, GBApplication.getContext());
        }
        String word = "";
        StringBuilder result = new StringBuilder();
        boolean needsTranslate = false;
        boolean wordIsAllEmoji = true;
        while (i < txt2.length()) {
            char ch2 = txt2.charAt(i);
            if (ch2 == 8211 || ch2 == 8208 || ch2 == 8212) {
                ch2 = CoreConstants.DASH_CHAR;
            } else if (ch2 == 8218 || ch2 == 65292 || ch2 == 12289) {
                ch2 = CoreConstants.COMMA_CHAR;
            } else if (ch2 == 12290) {
                ch2 = '.';
            } else if (ch2 == 12304) {
                ch2 = '[';
            } else if (ch2 == 12305) {
                ch2 = ']';
            } else if (ch2 == 8216 || ch2 == 8217 || ch2 == 8219 || ch2 == 8242 || ch2 == 884) {
                ch2 = CoreConstants.SINGLE_QUOTE_CHAR;
            } else if (ch2 != 8220 && ch2 != 8221 && ch2 != 8222 && ch2 != 8223 && ch2 != 8243) {
                i = ch2 == 65279 ? i + 1 : 0;
            } else {
                ch2 = '\"';
            }
            boolean isCharEmoji = isCharCodeEmoji(ch2);
            if (isCharEmoji) {
                if (!wordIsAllEmoji) {
                    if (needsTranslate) {
                        LOG.info("renderUnicodeAsImage converting " + word);
                        result.append(renderUnicodeWordAsImage(word));
                    } else {
                        result.append(word);
                    }
                    word = "";
                    wordIsAllEmoji = true;
                }
                needsTranslate = true;
            } else {
                if (!word.isEmpty() && wordIsAllEmoji) {
                    result.append(renderUnicodeWordAsImage(word));
                    word = "";
                    needsTranslate = false;
                }
                wordIsAllEmoji = ch2 >= 65024;
            }
            if (" -_/:.,?!'\"&*()[]".indexOf(ch2) >= 0) {
                if (needsTranslate) {
                    LOG.info("renderUnicodeAsImage converting " + word);
                    result.append(renderUnicodeWordAsImage(word)).append(ch2);
                } else {
                    result.append(word).append(ch2);
                }
                word = "";
                needsTranslate = false;
                wordIsAllEmoji = true;
            } else {
                if (ch2 > 255) {
                    needsTranslate = true;
                }
                word = word + ch2;
            }
        }
        if (needsTranslate) {
            LOG.info("renderUnicodeAsImage converting " + word);
            result.append(renderUnicodeWordAsImage(word));
        } else {
            result.append(word);
        }
        return result.toString();
    }

    public String cropToLength(String txt, int len) {
        return txt == null ? "" : txt.length() <= len ? txt : txt.substring(0, len - 3) + "...";
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring");
            return;
        }
        boolean canReply = false;
        if (notificationSpec.attachedActions != null) {
            for (int i = 0; i < notificationSpec.attachedActions.size(); i++) {
                NotificationSpec.Action action = notificationSpec.attachedActions.get(i);
                if (action.type == 1) {
                    this.mNotificationReplyAction.add(Integer.valueOf(notificationSpec.getId()), Long.valueOf(action.handle));
                    canReply = true;
                }
            }
        }
        String src = notificationSpec.sourceName;
        if (notificationSpec.type == NotificationType.GENERIC_SMS) {
            src = "SMS Message";
        }
        try {
            JSONObject o = new JSONObject();
            o.put("t", "notify");
            o.put(PackageConfigHelper.DB_ID, notificationSpec.getId());
            o.put("src", src);
            o.put(ThemesContract.ThemesColumns.TITLE, renderUnicodeAsImage(cropToLength(notificationSpec.title, 80)));
            o.put("subject", renderUnicodeAsImage(cropToLength(notificationSpec.subject, 80)));
            o.put("body", renderUnicodeAsImage(cropToLength(notificationSpec.body, 400)));
            o.put("sender", renderUnicodeAsImage(cropToLength(notificationSpec.sender, 40)));
            o.put("tel", notificationSpec.phoneNumber);
            if (canReply) {
                o.put("reply", true);
            }
            uartTxJSON("onNotification", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "notify-");
            o.put(PackageConfigHelper.DB_ID, id2);
            uartTxJSON("onDeleteNotification", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("setTime");
            transmitTime(builder);
            forceCalendarSync();
            builder.queue(getQueue());
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error setting time: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("t", "canned_responses_sync");
            JSONArray jSONArray = new JSONArray();
            jSONObject.put(DateTokenConverter.CONVERTER_KEY, jSONArray);
            for (String message : cannedMessagesSpec.cannedMessages) {
                JSONObject jsonMessage = new JSONObject();
                jSONArray.put(jsonMessage);
                String unicodeRenderedAsImage = renderUnicodeAsImage(message);
                if (!unicodeRenderedAsImage.equals(message)) {
                    jsonMessage.put("disp", unicodeRenderedAsImage);
                }
                jsonMessage.put("text", message);
            }
            uartTxJSON("onSetCannedMessages", jSONObject);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends id.icapps.savera.model.Alarm> alarms) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("t", "alarm");
            JSONArray jsonalarms = new JSONArray();
            jSONObject.put(DateTokenConverter.CONVERTER_KEY, jsonalarms);
            Iterator<? extends id.icapps.savera.model.Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                id.icapps.savera.model.Alarm alarm = it.next();
                if (!alarm.getUnused()) {
                    JSONObject jsonalarm = new JSONObject();
                    jsonalarms.put(jsonalarm);
                    jsonalarm.put("h", alarm.getHour());
                    jsonalarm.put("m", alarm.getMinute());
                    jsonalarm.put("rep", alarm.getRepetition());
                    jsonalarm.put("on", alarm.getEnabled());
                }
            }
            uartTxJSON("onSetAlarms", jSONObject);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", NotificationCompat.CATEGORY_CALL);
            String cmdName = "";
            try {
                Field[] fields = callSpec.getClass().getDeclaredFields();
                for (Field field : fields) {
                    if (field.getName().startsWith("CALL_") && field.getInt(callSpec) == callSpec.command) {
                        cmdName = field.getName().substring(5).toLowerCase();
                    }
                }
            } catch (IllegalAccessException e) {
            }
            o.put("cmd", cmdName);
            o.put("name", renderUnicodeAsImage(callSpec.name));
            o.put("number", callSpec.number);
            uartTxJSON("onSetCallState", o);
        } catch (JSONException e2) {
            LOG.info("JSONException: " + e2.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "musicstate");
            int musicState = stateSpec.state;
            String[] musicStates = {"play", "pause", "stop", ""};
            if (musicState < 0) {
                musicState = 3;
            }
            if (musicState >= musicStates.length) {
                musicState = musicStates.length - 1;
            }
            o.put("state", musicStates[musicState]);
            o.put("position", stateSpec.position);
            o.put("shuffle", (int) stateSpec.shuffle);
            o.put("repeat", (int) stateSpec.repeat);
            uartTxJSON("onSetMusicState", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "musicinfo");
            o.put("artist", renderUnicodeAsImage(musicSpec.artist));
            o.put("album", renderUnicodeAsImage(musicSpec.album));
            o.put("track", renderUnicodeAsImage(musicSpec.track));
            o.put("dur", musicSpec.duration);
            o.put("c", musicSpec.trackCount);
            o.put("n", musicSpec.trackNr);
            uartTxJSON("onSetMusicInfo", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    private void transmitActivityStatus() {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "act");
            o.put("hrm", this.realtimeHRM);
            o.put("stp", this.realtimeStep);
            o.put("int", this.realtimeHRMInterval);
            uartTxJSON("onEnableRealtimeSteps", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        if (enable == this.realtimeHRM) {
            return;
        }
        this.realtimeStep = enable;
        transmitActivityStatus();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if ((dataTypes & 1) != 0) {
            fetchActivityData(getLastSuccessfulSyncTime());
            return;
        }
        if ((dataTypes & 4) != 0) {
            JSONObject requestTracksListObj = BangleJSActivityTrack.compileTracksListRequest(getDevice(), getContext());
            uartTxJSON("requestActivityTracksList", requestTracksListObj);
            return;
        }
        if ((dataTypes & 16) != 0) {
            try {
                File dir = FileUtils.getExternalFilesDir();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
                String filename = "banglejs_debug_" + dateFormat.format(new Date()) + ".log";
                File outputFile = new File(dir, filename);
                LOG.warn("Writing log to " + outputFile.toString());
                try {
                    BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile));
                    writer.write(this.receiveHistory);
                    writer.close();
                    this.receiveHistory = "";
                    C2505GB.toast(getContext(), "Log written to " + filename, 1, 1);
                } catch (IOException e) {
                    LOG.warn("Could not write to file", (Throwable) e);
                }
            } catch (IOException e2) {
            }
        }
    }

    protected void fetchActivityData(long timestampMillis) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "actfetch");
            o.put("ts", timestampMillis);
            uartTxJSON("fetch activity data", o);
        } catch (JSONException e) {
            LOG.warn("Failed to fetch activity data", (Throwable) e);
        }
    }

    protected String getLastSyncTimeKey() {
        return "lastSyncTimeMillis";
    }

    protected void saveLastSyncTimestamp(long timestamp) {
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).edit();
        editor.putLong(getLastSyncTimeKey(), timestamp);
        editor.apply();
    }

    protected long getLastSuccessfulSyncTime() {
        long timeStampMillis = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).getLong(getLastSyncTimeKey(), 0L);
        if (timeStampMillis != 0) {
            return timeStampMillis;
        }
        GregorianCalendar calendar = BLETypeConversions.createCalendar();
        calendar.add(5, -1);
        return calendar.getTimeInMillis();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        if (enable == this.realtimeHRM) {
            return;
        }
        this.realtimeHRM = enable;
        transmitActivityStatus();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "find");
            o.put("n", start);
            uartTxJSON("onFindDevice", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int integer) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "vibrate");
            o.put("n", integer);
            uartTxJSON("onSetConstantVibration", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        try {
            TransactionBuilder builder = performInitialized("screenshot");
            uartTx(builder, "\u0010g.dump()\n");
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Failed to get screenshot: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        this.realtimeHRMInterval = seconds;
        transmitActivityStatus();
    }

    private List<LoyaltyCard> filterSupportedCards(List<LoyaltyCard> cards) {
        List<LoyaltyCard> ret = new ArrayList<>();
        for (LoyaltyCard card : cards) {
            if (card.getBarcodeFormat() == BarcodeFormat.CODE_39 || card.getBarcodeFormat() == BarcodeFormat.CODABAR || card.getBarcodeFormat() == BarcodeFormat.EAN_8 || card.getBarcodeFormat() == BarcodeFormat.EAN_13 || card.getBarcodeFormat() == BarcodeFormat.UPC_A || card.getBarcodeFormat() == BarcodeFormat.UPC_E || card.getBarcodeFormat() == BarcodeFormat.QR_CODE) {
                ret.add(card);
            }
        }
        return ret;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetLoyaltyCards(ArrayList<LoyaltyCard> cards) {
        List<LoyaltyCard> supportedCards = filterSupportedCards(cards);
        try {
            JSONObject jSONObject = new JSONObject();
            JSONArray a = new JSONArray();
            for (LoyaltyCard card : supportedCards) {
                JSONObject o = new JSONObject();
                o.put(PackageConfigHelper.DB_ID, card.getId());
                o.put("name", renderUnicodeAsImage(cropToLength(card.getName(), 40)));
                if (card.getBarcodeId() != null) {
                    o.put("value", card.getBarcodeId());
                } else {
                    o.put("value", card.getCardId());
                }
                if (card.getBarcodeFormat() != null) {
                    o.put("type", card.getBarcodeFormat().toString());
                }
                if (card.getExpiry() != null) {
                    o.put("expiration", card.getExpiry().getTime() / 1000);
                }
                o.put(TypedValues.Custom.S_COLOR, card.getColor());
                if ((card.getBalance() != null && card.getBalance().signum() != 0) || card.getBalanceType() != null) {
                    String balanceType = card.getBalanceType() != null ? card.getBalanceType().toString() : "P";
                    o.put(CatimaContentProvider.LoyaltyCardDbIds.BALANCE, renderUnicodeAsImage(cropToLength(card.getBalance() + StringUtils.SPACE + balanceType, 20)));
                }
                String balanceType2 = card.getNote();
                if (balanceType2 != null) {
                    o.put(CatimaContentProvider.LoyaltyCardDbIds.NOTE, renderUnicodeAsImage(cropToLength(card.getNote(), 200)));
                }
                a.put(o);
            }
            jSONObject.put("t", CatimaContentProvider.LoyaltyCardDbIds.TABLE);
            jSONObject.put(DateTokenConverter.CONVERTER_KEY, a);
            uartTxJSON("onSetLoyaltyCards", jSONObject);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false)) {
            LOG.debug("Ignoring add calendar event {}, sync is disabled", Long.valueOf(calendarEventSpec.f609id));
            return;
        }
        String description = calendarEventSpec.description;
        if (description != null) {
            if (description.startsWith("<html")) {
                description = HtmlCompat.fromHtml(description, 0).toString();
            }
            description = (StringUtils.f882LF + description + StringUtils.f882LF).replaceAll("\n-[:~-]*\n", "").replaceAll("__________+", "").replaceAll("\n\\s*\n", StringUtils.f882LF).trim();
        }
        try {
            JSONObject o = new JSONObject();
            o.put("t", "calendar");
            o.put(PackageConfigHelper.DB_ID, calendarEventSpec.f609id);
            o.put("type", (int) calendarEventSpec.type);
            o.put("timestamp", calendarEventSpec.timestamp);
            o.put("durationInSeconds", calendarEventSpec.durationInSeconds);
            o.put(ThemesContract.ThemesColumns.TITLE, renderUnicodeAsImage(cropToLength(calendarEventSpec.title, 40)));
            o.put(Track.DESCRIPTION, renderUnicodeAsImage(cropToLength(description, 200)));
            o.put("location", renderUnicodeAsImage(cropToLength(calendarEventSpec.location, 40)));
            o.put("calName", cropToLength(calendarEventSpec.calName, 20));
            o.put(TypedValues.Custom.S_COLOR, calendarEventSpec.color);
            o.put("allDay", calendarEventSpec.allDay);
            uartTxJSON("onAddCalendarEvent", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false)) {
            LOG.debug("Ignoring delete calendar event {}, sync is disabled", Long.valueOf(id2));
            return;
        }
        try {
            JSONObject o = new JSONObject();
            o.put("t", "calendar-");
            o.put(PackageConfigHelper.DB_ID, id2);
            uartTxJSON("onDeleteCalendarEvent", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    public void deleteCalendarEvents(ArrayList<Long> ids) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SYNC_CALENDAR, false)) {
            LOG.debug("Ignoring delete calendar events {}, sync is disabled", ids);
            return;
        }
        if (!ids.isEmpty()) {
            try {
                JSONObject o = new JSONObject();
                o.put("t", "calendar-");
                if (ids.size() == 1) {
                    o.put(PackageConfigHelper.DB_ID, ids.get(0));
                } else {
                    JSONArray a = new JSONArray();
                    Iterator<Long> it = ids.iterator();
                    while (it.hasNext()) {
                        long id2 = it.next().longValue();
                        a.put(id2);
                    }
                    o.put(PackageConfigHelper.DB_ID, a);
                }
                uartTxJSON("onDeleteCalendarEvent", o);
            } catch (JSONException e) {
                LOG.info("JSONException: " + e.getLocalizedMessage());
            }
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        try {
            JSONObject o = new JSONObject();
            o.put("t", DeviceService.EXTRA_WEATHER);
            o.put("temp", weatherSpec.currentTemp);
            o.put("hi", weatherSpec.todayMaxTemp);
            o.put("lo", weatherSpec.todayMinTemp);
            o.put("hum", weatherSpec.currentHumidity);
            o.put("rain", weatherSpec.precipProbability);
            o.put("uv", Math.round(weatherSpec.uvIndex * 10.0f) / 10);
            o.put("code", weatherSpec.currentConditionCode);
            o.put("txt", weatherSpec.currentCondition);
            o.put("wind", Math.round(weatherSpec.windSpeed * 100.0f) / 100.0d);
            o.put("wdir", weatherSpec.windDirection);
            o.put("loc", weatherSpec.location);
            uartTxJSON("onSendWeather", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    public Bitmap textToBitmap(String text) {
        Paint paint = new Paint(0);
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()));
        paint.setTextSize(devicePrefs.getInt(DeviceSettingsPreferenceConst.PREF_BANGLEJS_TEXT_BITMAP_SIZE, 18));
        paint.setColor(-1);
        paint.setTextAlign(Paint.Align.LEFT);
        float baseline = -paint.ascent();
        int width = (int) (paint.measureText(text) + 0.5f);
        int height = (int) (paint.descent() + baseline + 0.5f);
        if (width < 1) {
            width = 1;
        }
        if (height < 1) {
            height = 1;
        }
        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawText(text, 0.0f, baseline, paint);
        return image;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }

    /* loaded from: classes9.dex */
    public static class BitWriter {
        int bitIdx;
        final byte[] bits;
        int currentByte;

        /* renamed from: n */
        int f649n;

        public BitWriter(byte[] array, int offset) {
            this.bits = array;
            this.f649n = offset;
        }

        public void push(boolean z) {
            this.currentByte = (this.currentByte << 1) | (z ? 1 : 0);
            this.bitIdx++;
            if (this.bitIdx == 8) {
                byte[] bArr = this.bits;
                int i = this.f649n;
                this.f649n = i + 1;
                bArr[i] = (byte) this.currentByte;
                this.bitIdx = 0;
                this.currentByte = 0;
            }
        }

        public void finish() {
            if (this.bitIdx > 0) {
                byte[] bArr = this.bits;
                int i = this.f649n;
                this.f649n = i + 1;
                bArr[i] = (byte) this.currentByte;
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x00b4  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x00d8  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x0105  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x010f  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00e7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static byte[] bitmapToEspruinoArray(android.graphics.Bitmap r33, id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport.BangleJSBitmapStyle r34) {
        /*
            Method dump skipped, instructions count: 458
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport.bitmapToEspruinoArray(android.graphics.Bitmap, id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport$BangleJSBitmapStyle):byte[]");
    }

    public static String bitmapToEspruinoString(Bitmap bitmap, BangleJSBitmapStyle style) {
        return new String(bitmapToEspruinoArray(bitmap, style), StandardCharsets.ISO_8859_1);
    }

    public static String bitmapToEspruinoBase64(Bitmap bitmap, BangleJSBitmapStyle style) {
        return Base64.encodeToString(bitmapToEspruinoArray(bitmap, style), 0).replaceAll(StringUtils.f882LF, "");
    }

    public static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
            Bitmap bmp = bitmapDrawable.getBitmap();
            if (bmp != null && bmp.getWidth() <= 32 && bmp.getHeight() <= 32) {
                return bmp;
            }
        }
        int w = 32;
        int h = 32;
        if (drawable.getIntrinsicWidth() > 0 && drawable.getIntrinsicHeight() > 0) {
            w = drawable.getIntrinsicWidth();
            h = drawable.getIntrinsicHeight();
            if (w > 32) {
                int h2 = (h * 32) / w;
                w = 32;
                h = h2;
            }
            if (h > 32) {
                w = (w * 32) / h;
                h = 32;
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private void forceCalendarSync() {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "force_calendar_sync_start");
            uartTxJSON("forceCalendarSync", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "nav");
            if (navigationInfoSpec.instruction != null) {
                o.put("instr", navigationInfoSpec.instruction);
            }
            o.put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, navigationInfoSpec.distanceToTurn);
            String[] navActions = {"", "continue", "left", "left_slight", "left_sharp", "right", "right_slight", "right_sharp", "keep_left", "keep_right", "uturn_left", "uturn_right", "offroute", "roundabout_right", "roundabout_left", "roundabout_straight", "roundabout_uturn", "finish"};
            if (navigationInfoSpec.nextAction > 0 && navigationInfoSpec.nextAction < navActions.length) {
                o.put(BackupRestoreProgressActivity.EXTRA_ACTION, navActions[navigationInfoSpec.nextAction]);
            }
            if (navigationInfoSpec.ETA != null) {
                o.put("eta", navigationInfoSpec.ETA);
            }
            try {
                uartTxJSON("onSetNavigationInfo", o);
            } catch (JSONException e) {
                e = e;
                LOG.info("JSONException: " + e.getLocalizedMessage());
            }
        } catch (JSONException e2) {
            e = e2;
        }
    }
}
