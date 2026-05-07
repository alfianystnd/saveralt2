package id.icapps.savera.service.devices.waspos;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.text.format.DateFormat;
import androidx.core.app.NotificationCompat;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.devices.waspos.WaspOSConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class WaspOSDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WaspOSDeviceSupport.class);
    private String receivedLine;
    private BluetoothGattCharacteristic rxCharacteristic;
    private BluetoothGattCharacteristic txCharacteristic;

    public WaspOSDeviceSupport() {
        super(LOG);
        this.rxCharacteristic = null;
        this.txCharacteristic = null;
        this.receivedLine = "";
        addSupportedService(WaspOSConstants.UUID_SERVICE_NORDIC_UART);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.rxCharacteristic = getCharacteristic(WaspOSConstants.UUID_CHARACTERISTIC_NORDIC_UART_RX);
        this.txCharacteristic = getCharacteristic(WaspOSConstants.UUID_CHARACTERISTIC_NORDIC_UART_TX);
        builder.setCallback(this);
        builder.notify(this.rxCharacteristic, true);
        uartTx(builder, " \u0003");
        Prefs prefs = GBApplication.getPrefs();
        if (prefs.getBoolean("datetime_synconconnect", true)) {
            setTime(builder);
        }
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        LOG.info("Initialization Done");
        return builder;
    }

    private void uartTx(TransactionBuilder builder, String str) {
        LOG.info("UART TX: " + str);
        byte[] bytes = str.getBytes(StandardCharsets.ISO_8859_1);
        for (int i = 0; i < bytes.length; i += 8) {
            int l = bytes.length - i;
            if (l > 8) {
                l = 8;
            }
            byte[] packet = new byte[l];
            System.arraycopy(bytes, i, packet, 0, l);
            builder.write(this.txCharacteristic, packet);
        }
    }

    private void uartTxJSON(String taskName, JSONObject json) {
        try {
            TransactionBuilder builder = performInitialized(taskName);
            uartTx(builder, "\u0010GB(" + json.toString() + ")\n");
            builder.queue(getQueue());
        } catch (IOException e) {
            C2505GB.toast(getContext(), "Error in " + taskName + ": " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void handleUartRxLine(String line) {
        LOG.info("UART RX LINE: " + line);
        if (">Uncaught ReferenceError: \"gb\" is not defined".equals(line)) {
            C2505GB.toast(getContext(), "Gadgetbridge plugin not installed on Bangle.js", 1, 3);
            return;
        }
        if (line.charAt(0) == '{') {
            try {
                JSONObject json = new JSONObject(line);
                handleUartRxJSON(json);
            } catch (JSONException e) {
                C2505GB.toast(getContext(), "Malformed JSON from Bangle.js: " + e.getLocalizedMessage(), 1, 3);
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private void handleUartRxJSON(JSONObject json) throws JSONException {
        char c;
        String string = json.getString("t");
        boolean z = false;
        switch (string.hashCode()) {
            case -1039689911:
                if (string.equals("notify")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case -892481550:
                if (string.equals("status")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 3045982:
                if (string.equals(NotificationCompat.CATEGORY_CALL)) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case 3237038:
                if (string.equals("info")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 3641990:
                if (string.equals("warn")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 96784904:
                if (string.equals("error")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 104263205:
                if (string.equals("music")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 415892277:
                if (string.equals("findPhone")) {
                    c = 4;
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
                GBDeviceEventBatteryInfo batteryInfo = new GBDeviceEventBatteryInfo();
                if (json.has("bat")) {
                    int b = json.getInt("bat");
                    if (b < 0) {
                        b = 0;
                    }
                    if (b > 100) {
                        b = 100;
                    }
                    batteryInfo.level = b;
                    batteryInfo.state = BatteryState.BATTERY_NORMAL;
                }
                if (json.has("volt")) {
                    batteryInfo.voltage = (float) json.getDouble("volt");
                }
                handleGBDeviceEvent(batteryInfo);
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
                GBDeviceEventNotificationControl deviceEvtNotificationControl = new GBDeviceEventNotificationControl();
                deviceEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.valueOf(json.getString("n").toUpperCase());
                if (json.has(PackageConfigHelper.DB_ID)) {
                    deviceEvtNotificationControl.handle = json.getInt(PackageConfigHelper.DB_ID);
                }
                if (json.has("tel")) {
                    deviceEvtNotificationControl.phoneNumber = json.getString("tel");
                }
                if (json.has(NotificationCompat.CATEGORY_MESSAGE)) {
                    deviceEvtNotificationControl.reply = json.getString(NotificationCompat.CATEGORY_MESSAGE);
                }
                evaluateGBDeviceEvent(deviceEvtNotificationControl);
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        if (WaspOSConstants.UUID_CHARACTERISTIC_NORDIC_UART_RX.equals(characteristic.getUuid())) {
            byte[] chars = characteristic.getValue();
            String packetStr = new String(chars);
            LOG.info("RX: " + packetStr);
            this.receivedLine += packetStr;
            while (this.receivedLine.contains(StringUtils.f882LF)) {
                int p = this.receivedLine.indexOf(StringUtils.f882LF);
                String line = this.receivedLine.substring(0, p - 1);
                this.receivedLine = this.receivedLine.substring(p + 1);
                handleUartRxLine(line);
            }
        }
        return false;
    }

    void setTime(TransactionBuilder builder) {
        CharSequence formattedDate = DateFormat.format("(yyyy, MM, dd, HH, mm, ss)", new Date());
        String cmd = "\u0010watch.rtc.set_localtime(" + ((Object) formattedDate) + ")\n";
        uartTx(builder, cmd + StringUtils.f882LF);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "notify");
            o.put(PackageConfigHelper.DB_ID, notificationSpec.getId());
            o.put("src", notificationSpec.sourceName);
            o.put(ThemesContract.ThemesColumns.TITLE, notificationSpec.title);
            o.put("subject", notificationSpec.subject);
            o.put("body", notificationSpec.body);
            o.put("sender", notificationSpec.sender);
            o.put("tel", notificationSpec.phoneNumber);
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
            setTime(builder);
            builder.queue(getQueue());
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error setting time: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("t", "alarm");
            JSONArray jsonalarms = new JSONArray();
            jSONObject.put(DateTokenConverter.CONVERTER_KEY, jsonalarms);
            Iterator<? extends Alarm> it = alarms.iterator();
            while (it.hasNext()) {
                Alarm alarm = it.next();
                if (alarm.getEnabled()) {
                    JSONObject jsonalarm = new JSONObject();
                    jsonalarms.put(jsonalarm);
                    AlarmUtils.toCalendar(alarm);
                    jsonalarm.put("h", alarm.getHour());
                    jsonalarm.put("m", alarm.getMinute());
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
            String[] cmdString = {"", "undefined", "accept", "incoming", "outgoing", "reject", "start", "end"};
            o.put("cmd", cmdString[callSpec.command]);
            o.put("name", callSpec.name);
            o.put("number", callSpec.number);
            uartTxJSON("onSetCallState", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        try {
            JSONObject o = new JSONObject();
            o.put("t", "musicstate");
            String[] musicStates = {"play", "pause", "stop", ""};
            o.put("state", musicStates[stateSpec.state]);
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
            o.put("artist", musicSpec.artist);
            o.put("album", musicSpec.album);
            o.put("track", musicSpec.track);
            o.put("dur", musicSpec.duration);
            o.put("c", musicSpec.trackCount);
            o.put("n", musicSpec.trackNr);
            uartTxJSON("onSetMusicInfo", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
        }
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
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        try {
            JSONObject o = new JSONObject();
            o.put("t", DeviceService.EXTRA_WEATHER);
            o.put("temp", weatherSpec.currentTemp);
            o.put("hum", weatherSpec.currentHumidity);
            o.put("code", weatherSpec.currentConditionCode);
            o.put("txt", weatherSpec.currentCondition);
            o.put("wind", weatherSpec.windSpeed);
            o.put("loc", weatherSpec.location);
            uartTxJSON("onSendWeather", o);
        } catch (JSONException e) {
            LOG.info("JSONException: " + e.getLocalizedMessage());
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
