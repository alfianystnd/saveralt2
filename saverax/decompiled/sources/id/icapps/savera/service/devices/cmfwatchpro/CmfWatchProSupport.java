package id.icapps.savera.service.devices.cmfwatchpro;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.banglejs.BangleJSActivityPoint$$ExternalSyntheticBackport0;
import id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.cmfwatchpro.CmfCharacteristic;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.MediaManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.GregorianCalendarRetargetClass;

/* loaded from: classes6.dex */
public class CmfWatchProSupport extends AbstractBTLEDeviceSupport implements CmfCharacteristic.Handler {

    /* renamed from: A5 */
    public static final byte f655A5 = -91;
    private final CmfActivitySync activitySync;
    private final byte[] authAppSecret;
    private final byte[] authRandom1;
    private CmfCharacteristic characteristicCommandRead;
    private CmfCharacteristic characteristicCommandWrite;
    private CmfCharacteristic characteristicDataRead;
    private CmfCharacteristic characteristicDataWrite;
    private CmfDataUploader dataUploader;
    protected MediaManager mediaManager;
    private final CmfPreferences preferences;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfWatchProSupport.class);
    public static final UUID UUID_SERVICE_CMF_CMD = UUID.fromString("0000fff0-0000-1000-8000-00805f9b34fb");
    public static final UUID UUID_CHARACTERISTIC_CMF_COMMAND_READ = UUID.fromString("0000fff1-0000-1000-8000-00805f9b34fb");
    public static final UUID UUID_CHARACTERISTIC_CMF_COMMAND_WRITE = UUID.fromString("0000fff2-0000-1000-8000-00805f9b34fb");
    public static final UUID UUID_SERVICE_CMF_DATA = UUID.fromString("02f00000-0000-0000-0000-00000000ffe0");
    public static final UUID UUID_CHARACTERISTIC_CMF_DATA_WRITE = UUID.fromString("02f00000-0000-0000-0000-00000000ffe1");
    public static final UUID UUID_CHARACTERISTIC_CMF_DATA_READ = UUID.fromString("02f00000-0000-0000-0000-00000000ffe2");
    public static final UUID UUID_SERVICE_CMF_SHELL = UUID.fromString("77d4e67c-2fe2-2334-0d35-9ccd078f529c");
    public static final UUID UUID_CHARACTERISTIC_CMF_SHELL_WRITE = UUID.fromString("77d4ff01-2fe2-2334-0d35-9ccd078f529c");
    public static final UUID UUID_CHARACTERISTIC_CMF_SHELL_READ = UUID.fromString("77d4ff02-2fe2-2334-0d35-9ccd078f529c");

    public CmfWatchProSupport() {
        super(LOG);
        this.authRandom1 = new byte[16];
        this.authAppSecret = new byte[16];
        this.activitySync = new CmfActivitySync(this);
        this.preferences = new CmfPreferences(this);
        this.mediaManager = null;
        addSupportedService(UUID_SERVICE_CMF_CMD);
        addSupportedService(UUID_SERVICE_CMF_DATA);
        addSupportedService(UUID_SERVICE_CMF_SHELL);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        BluetoothGattCharacteristic btCharacteristicCommandRead = getCharacteristic(UUID_CHARACTERISTIC_CMF_COMMAND_READ);
        if (btCharacteristicCommandRead == null) {
            LOG.warn("Characteristic command read is null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
            return builder;
        }
        BluetoothGattCharacteristic btCharacteristicCommandWrite = getCharacteristic(UUID_CHARACTERISTIC_CMF_COMMAND_WRITE);
        if (btCharacteristicCommandWrite == null) {
            LOG.warn("Characteristic command write is null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
            return builder;
        }
        BluetoothGattCharacteristic btCharacteristicDataWrite = getCharacteristic(UUID_CHARACTERISTIC_CMF_DATA_WRITE);
        if (btCharacteristicDataWrite == null) {
            LOG.warn("Characteristic data write is null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
            return builder;
        }
        BluetoothGattCharacteristic btCharacteristicDataRead = getCharacteristic(UUID_CHARACTERISTIC_CMF_DATA_READ);
        if (btCharacteristicDataRead == null) {
            LOG.warn("Characteristic data read is null, will attempt to reconnect");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
            return builder;
        }
        BluetoothGattCharacteristic btCharacteristicShellWrite = getCharacteristic(UUID_CHARACTERISTIC_CMF_SHELL_WRITE);
        if (btCharacteristicShellWrite == null) {
            LOG.warn("Characteristic shell write is null");
        }
        BluetoothGattCharacteristic btCharacteristicShellRead = getCharacteristic(UUID_CHARACTERISTIC_CMF_SHELL_READ);
        if (btCharacteristicShellRead == null) {
            LOG.warn("Characteristic shell read is null");
        }
        this.dataUploader = new CmfDataUploader(this);
        this.characteristicCommandRead = new CmfCharacteristic(btCharacteristicCommandRead, this);
        this.characteristicCommandWrite = new CmfCharacteristic(btCharacteristicCommandWrite, null);
        this.characteristicDataRead = new CmfCharacteristic(btCharacteristicDataRead, this.dataUploader);
        this.characteristicDataWrite = new CmfCharacteristic(btCharacteristicDataWrite, null);
        builder.notify(btCharacteristicCommandRead, true);
        builder.notify(btCharacteristicDataRead, true);
        if (btCharacteristicShellRead != null) {
            builder.notify(btCharacteristicShellRead, true);
        }
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
        byte[] secretKey = getSecretKey(getDevice());
        if (secretKey != null) {
            this.characteristicCommandRead.setSessionKey(secretKey);
            this.characteristicCommandWrite.setSessionKey(secretKey);
            this.characteristicDataRead.setSessionKey(secretKey);
            this.characteristicDataWrite.setSessionKey(secretKey);
            sendCommand(builder, CmfCommand.AUTH_PHONE_NAME, ArrayUtils.addAll(new byte[]{f655A5}, Build.MODEL.getBytes(StandardCharsets.UTF_8)));
        } else if (btCharacteristicShellWrite == null) {
            C2505GB.toast(getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.NOT_CONNECTED, getContext()));
        } else {
            builder.write(getCharacteristic(UUID_CHARACTERISTIC_CMF_SHELL_WRITE), "AT GETSECRET".getBytes());
        }
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice device, BluetoothAdapter adapter, Context context) {
        super.setContext(device, adapter, context);
        this.mediaManager = new MediaManager(context);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        byte[] value = characteristic.getValue();
        if (characteristicUUID.equals(this.characteristicCommandRead.getCharacteristicUUID())) {
            this.characteristicCommandRead.onCharacteristicChanged(value);
            return true;
        }
        if (characteristicUUID.equals(this.characteristicDataRead.getCharacteristicUUID())) {
            this.characteristicDataRead.onCharacteristicChanged(value);
            return true;
        }
        if (characteristicUUID.equals(UUID_CHARACTERISTIC_CMF_SHELL_READ)) {
            handleShellCommand(value);
            return true;
        }
        LOG.warn("Unhandled characteristic changed: {} {}", characteristicUUID, C2505GB.hexdump(value));
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        super.onMtuChanged(gatt, mtu, status);
        this.characteristicCommandRead.setMtu(mtu);
        this.characteristicCommandWrite.setMtu(mtu);
        this.characteristicDataRead.setMtu(mtu);
        this.characteristicDataWrite.setMtu(mtu);
    }

    @Override // id.icapps.savera.service.devices.cmfwatchpro.CmfCharacteristic.Handler
    public void onCommand(CmfCommand cmd, byte[] payload) {
        if (this.activitySync.onCommand(cmd, payload) || this.preferences.onCommand(cmd, payload)) {
            return;
        }
        switch (cmd) {
            case AUTH_PAIR_REPLY:
                byte[] authRandom2 = ArrayUtils.subarray(payload, 0, 16);
                byte[] signedAuthRandom2 = ArrayUtils.subarray(payload, 16, 48);
                LOG.debug("authRandom2: {}", C2505GB.hexdump(authRandom2));
                LOG.debug("signedAuthRandom2: {}", C2505GB.hexdump(signedAuthRandom2));
                try {
                    MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
                    sha256.update(authRandom2);
                    sha256.update(this.authAppSecret);
                    byte[] random2verify = sha256.digest();
                    if (!Arrays.equals(signedAuthRandom2, random2verify)) {
                        LOG.error("random2 signature mismatch");
                        authNegotiationFailed();
                        return;
                    }
                    sha256.reset();
                    sha256.update(this.authRandom1);
                    sha256.update(authRandom2);
                    sha256.update(this.authAppSecret);
                    byte[] k1full = sha256.digest();
                    byte[] secretKey = ArrayUtils.subarray(k1full, 0, 16);
                    LOG.debug("Negotiated K1: {}", k1full);
                    evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, C2505GB.hexdump(secretKey)));
                    this.characteristicCommandRead.setSessionKey(secretKey);
                    this.characteristicCommandWrite.setSessionKey(secretKey);
                    this.characteristicDataRead.setSessionKey(secretKey);
                    this.characteristicDataWrite.setSessionKey(secretKey);
                    sendCommand("auth step 2", CmfCommand.AUTH_PHONE_NAME, ArrayUtils.addAll(new byte[]{f655A5}, Build.MODEL.getBytes(StandardCharsets.UTF_8)));
                    return;
                } catch (Exception e) {
                    LOG.error("Failed to negotiate K1", (Throwable) e);
                    authNegotiationFailed();
                    return;
                }
            case AUTH_FAILED:
                LOG.error("Authentication failed, disconnecting");
                C2505GB.toast(getContext(), C1661R.string.authentication_failed_check_key, 1, 2);
                GBDevice device = getDevice();
                if (device != null) {
                    GBApplication.deviceService(device).disconnect();
                    return;
                }
                return;
            case AUTH_WATCH_MAC:
                LOG.debug("Got auth watch mac, requesting nonce");
                sendCommand("auth request nonce", CmfCommand.AUTH_NONCE_REQUEST, f655A5);
                return;
            case AUTH_NONCE_REPLY:
                LOG.debug("Got auth nonce");
                try {
                    MessageDigest sha2562 = MessageDigest.getInstance("SHA-256");
                    sha2562.update(payload);
                    sha2562.update(getSecretKey(getDevice()));
                    byte[] digest = sha2562.digest();
                    byte[] sessionKey = ArrayUtils.subarray(digest, 0, 16);
                    LOG.debug("New session key: {}", C2505GB.hexdump(sessionKey));
                    this.characteristicCommandRead.setSessionKey(sessionKey);
                    this.characteristicCommandWrite.setSessionKey(sessionKey);
                    this.characteristicDataRead.setSessionKey(sessionKey);
                    this.characteristicDataWrite.setSessionKey(sessionKey);
                    sendCommand("auth confirm", CmfCommand.AUTHENTICATED_CONFIRM_REQUEST, f655A5);
                    return;
                } catch (Exception e2) {
                    LOG.error("Failed to compute session key from auth nonce", (Throwable) e2);
                    return;
                }
            case AUTHENTICATED_CONFIRM_REPLY:
                LOG.debug("Authentication confirmed, starting phase 2 initialization");
                TransactionBuilder phase2builder = createTransactionBuilder("phase 2 initialize");
                setTime(phase2builder);
                sendCommand(phase2builder, CmfCommand.FIRMWARE_VERSION_GET, new byte[0]);
                sendCommand(phase2builder, CmfCommand.SERIAL_NUMBER_GET, new byte[0]);
                Location location = new CurrentPosition().getLastKnownLocation();
                if (location.getLatitude() != 0.0d && location.getLongitude() != 0.0d) {
                    sendGpsCoords(phase2builder, location);
                }
                phase2builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
                phase2builder.queue(getQueue());
                return;
            case BATTERY:
                int battery = payload[0] & 255;
                boolean charging = payload[1] == 1;
                LOG.debug("Got battery: level={} charging={}", Integer.valueOf(battery), Boolean.valueOf(charging));
                GBDeviceEventBatteryInfo eventBatteryInfo = new GBDeviceEventBatteryInfo();
                eventBatteryInfo.level = battery;
                eventBatteryInfo.state = charging ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
                evaluateGBDeviceEvent(eventBatteryInfo);
                return;
            case FIRMWARE_VERSION_RET:
                String[] fwParts = new String[payload.length];
                for (int i = 0; i < payload.length; i++) {
                    fwParts[i] = String.valueOf((int) payload[i]);
                }
                String fw = CmfWatchProSupport$$ExternalSyntheticBackport0.m606m(".", fwParts);
                LOG.debug("Got firmware version: {}", fw);
                GBDeviceEventVersionInfo gbDeviceEventVersionInfo = new GBDeviceEventVersionInfo();
                gbDeviceEventVersionInfo.fwVersion = fw;
                gbDeviceEventVersionInfo.fwVersion2 = "N/A";
                evaluateGBDeviceEvent(gbDeviceEventVersionInfo);
                return;
            case SERIAL_NUMBER_RET:
                if (payload.length != (payload[0] & 255) + 1) {
                    LOG.warn("Unexpected serial number payload length: {}, expected {}", Integer.valueOf(payload.length), Integer.valueOf(payload[0] & 255));
                    return;
                }
                String serialNumber = new String(ArrayUtils.subarray(payload, 1, payload.length));
                LOG.debug("Got serial number: {}", serialNumber);
                GBDeviceEvent gbDeviceEventUpdateDeviceInfo = new GBDeviceEventUpdateDeviceInfo("SERIAL: ", serialNumber);
                evaluateGBDeviceEvent(gbDeviceEventUpdateDeviceInfo);
                return;
            case FIND_PHONE:
                GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                if (payload[0] == 1) {
                    findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
                } else {
                    findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
                }
                evaluateGBDeviceEvent(findPhoneEvent);
                return;
            case MUSIC_INFO_ACK:
                LOG.debug("Got music info ack");
                return;
            case MUSIC_BUTTON:
                GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
                switch (BLETypeConversions.toUint16(payload)) {
                    case 1:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                        break;
                    case 2:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                        break;
                    case 3:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                        break;
                    case 257:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                        break;
                    case 258:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                        break;
                    case 259:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                        break;
                    default:
                        LOG.warn("Unexpected media button key {}", C2505GB.hexdump(payload));
                        return;
                }
                LOG.debug("Got media button {}", deviceEventMusicControl.event);
                evaluateGBDeviceEvent(deviceEventMusicControl);
                return;
            default:
                LOG.warn("Unhandled command: {}", cmd);
                return;
        }
    }

    public void sendCommand(String taskName, CmfCommand cmd, byte... payload) {
        TransactionBuilder builder = createTransactionBuilder(taskName);
        sendCommand(builder, cmd, payload);
        builder.queue(getQueue());
    }

    public void sendCommand(TransactionBuilder builder, CmfCommand cmd, byte... payload) {
        this.characteristicCommandWrite.sendCommand(builder, cmd, payload);
    }

    public void sendData(String taskName, CmfCommand cmd, byte... payload) {
        TransactionBuilder builder = createTransactionBuilder(taskName);
        this.characteristicDataWrite.sendCommand(builder, cmd, payload);
        builder.queue(getQueue());
    }

    private void handleShellCommand(byte[] bytes) {
        String shellCommand = BangleJSActivityPoint$$ExternalSyntheticBackport0.m565m(new String(bytes));
        if (!shellCommand.startsWith("GETSECRET:")) {
            LOG.error("Got unknown shell command: {}", C2505GB.hexdump(bytes));
            return;
        }
        if (!shellCommand.endsWith(",OK")) {
            LOG.error("Failed to get secret: {}", C2505GB.hexdump(bytes));
            authNegotiationFailed();
            return;
        }
        try {
            new Random().nextBytes(this.authRandom1);
            byte[] secretBytes = C2505GB.hexStringToByteArray(shellCommand.substring(10, 42));
            System.arraycopy(secretBytes, 0, this.authAppSecret, 0, this.authAppSecret.length);
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            sha256.update(this.authRandom1);
            sha256.update(this.authAppSecret);
            byte[] signedRandom1 = sha256.digest();
            LOG.debug("authRandom1: {}", C2505GB.hexdump(this.authRandom1));
            LOG.debug("authAppSecret: {}", C2505GB.hexdump(this.authAppSecret));
            LOG.debug("signedRandom1: {}", C2505GB.hexdump(signedRandom1));
            sendCommand("auth send signed random1", CmfCommand.AUTH_PAIR_REQUEST, ArrayUtils.addAll(this.authRandom1, signedRandom1));
        } catch (Exception e) {
            LOG.error("Failed to generate signed random1", (Throwable) e);
            authNegotiationFailed();
        }
    }

    private void authNegotiationFailed() {
        C2505GB.toast(getContext(), C1661R.string.authentication_failed_negotiation, 1, 2);
        GBDevice device = getDevice();
        if (device != null) {
            GBApplication.deviceService(device).disconnect();
        }
    }

    private static byte[] getSecretKey(GBDevice device) {
        byte[] srcBytes;
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress());
        String authKey = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, "").trim();
        if (StringUtils.isBlank(authKey)) {
            return null;
        }
        byte[] authKeyBytes = new byte[16];
        if (authKey.length() == 34 && authKey.startsWith("0x")) {
            srcBytes = C2505GB.hexStringToByteArray(authKey.trim().substring(2));
        } else {
            srcBytes = C2505GB.hexStringToByteArray(authKey.trim());
        }
        System.arraycopy(srcBytes, 0, authKeyBytes, 0, Math.min(srcBytes.length, 16));
        return authKeyBytes;
    }

    protected CmfWatchProCoordinator getCoordinator() {
        return (CmfWatchProCoordinator) this.gbDevice.getDeviceCoordinator();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        TransactionBuilder builder = createTransactionBuilder("set gps location");
        sendGpsCoords(builder, location);
        builder.queue(getQueue());
    }

    private void sendGpsCoords(TransactionBuilder builder, Location location) {
        ByteBuffer buf = ByteBuffer.allocate(16).order(ByteOrder.BIG_ENDIAN);
        buf.putInt((int) (location.getTime() / 1000));
        buf.putInt((int) (location.getLatitude() * 1.0E7d));
        buf.putInt((int) (location.getLongitude() * 1.0E7d));
        sendCommand(builder, CmfCommand.GPS_COORDS, buf.array());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring");
            return;
        }
        String senderOrTitle = id.icapps.savera.util.StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        String body = id.icapps.savera.util.StringUtils.getFirstOf(notificationSpec.body, "");
        byte[] senderOrTitleBytes = id.icapps.savera.util.StringUtils.truncateToBytes(senderOrTitle, 20);
        byte[] bodyBytes = id.icapps.savera.util.StringUtils.truncateToBytes(body, 128);
        ByteBuffer buf = ByteBuffer.allocate(senderOrTitleBytes.length + 7 + bodyBytes.length).order(ByteOrder.BIG_ENDIAN);
        buf.put(CmfNotificationIcon.forNotification(notificationSpec).getCode());
        buf.put((byte) 0);
        buf.putInt((int) (notificationSpec.when / 1000));
        buf.put((byte) senderOrTitleBytes.length);
        buf.put(senderOrTitleBytes);
        buf.put(bodyBytes);
        sendCommand("send notification", CmfCommand.APP_NOTIFICATION, buf.array());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetContacts(ArrayList<? extends Contact> contacts) {
        ByteBuffer buf = ByteBuffer.allocate(contacts.size() * 57).order(ByteOrder.BIG_ENDIAN);
        Iterator<? extends Contact> it = contacts.iterator();
        while (it.hasNext()) {
            Contact contact = it.next();
            byte[] nameBytes = id.icapps.savera.util.StringUtils.truncateToBytes(contact.getName(), 32);
            buf.put(nameBytes);
            buf.put(new byte[32 - nameBytes.length]);
            byte[] numberBytes = id.icapps.savera.util.StringUtils.truncateToBytes(contact.getNumber(), 25);
            buf.put(numberBytes);
            buf.put(new byte[25 - numberBytes.length]);
        }
        sendCommand("set contacts", CmfCommand.CONTACTS_SET, ArrayUtils.subarray(buf.array(), 0, buf.position()));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        TransactionBuilder builder = createTransactionBuilder("set time");
        setTime(builder);
        builder.queue(getQueue());
    }

    private void setTime(TransactionBuilder builder) {
        Calendar cal = Calendar.getInstance();
        ByteBuffer buf = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN);
        buf.putInt((int) (cal.getTimeInMillis() / 1000));
        buf.putInt(TimeZone.getDefault().getOffset(cal.getTimeInMillis()));
        sendCommand(builder, CmfCommand.TIME, buf.array());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> arrayList) {
        ByteBuffer order = ByteBuffer.allocate(arrayList.size() * 40).order(ByteOrder.BIG_ENDIAN);
        int i = 0;
        Iterator<? extends Alarm> it = arrayList.iterator();
        while (it.hasNext()) {
            Alarm next = it.next();
            if (!next.getUnused()) {
                order.putInt((next.getHour() * 3600) + (next.getMinute() * 60));
                int i2 = i + 1;
                order.put((byte) i);
                order.put(next.getEnabled() ? (byte) 1 : (byte) 0);
                order.put((byte) next.getRepetition());
                order.put((byte) -1);
                order.put(new byte[24]);
                byte[] truncateToBytes = id.icapps.savera.util.StringUtils.truncateToBytes(next.getTitle(), 8);
                order.put(new byte[8 - truncateToBytes.length]);
                order.put(truncateToBytes);
                i = i2;
            }
        }
        sendCommand("set alarms", CmfCommand.ALARMS_SET, ArrayUtils.subarray(order.array(), 0, order.position()));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        super.onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        super.onSetCannedMessages(cannedMessagesSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (this.mediaManager.onSetMusicState(stateSpec)) {
            sendMusicStateToDevice();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float ignoredVolume) {
        sendMusicStateToDevice();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (this.mediaManager.onSetMusicInfo(musicSpec)) {
            sendMusicStateToDevice();
        }
    }

    private void sendMusicStateToDevice() {
        byte stateByte;
        byte[] track;
        byte[] track2;
        MusicSpec musicSpec = this.mediaManager.getBufferMusicSpec();
        MusicStateSpec musicStateSpec = this.mediaManager.getBufferMusicStateSpec();
        if (musicSpec == null || musicStateSpec == null) {
            stateByte = 0;
        } else if (musicStateSpec.state == 0) {
            stateByte = 2;
        } else {
            stateByte = 1;
        }
        if (musicSpec != null) {
            track2 = id.icapps.savera.util.StringUtils.truncateToBytes(musicSpec.track, 63);
            track = id.icapps.savera.util.StringUtils.truncateToBytes(musicSpec.artist, 63);
        } else {
            byte[] track3 = new byte[0];
            track = new byte[0];
            track2 = track3;
        }
        AudioManager audioManager = (AudioManager) getContext().getSystemService("audio");
        int volumeLevel = audioManager.getStreamVolume(3);
        int volumeMax = audioManager.getStreamMaxVolume(3);
        ByteBuffer buf = ByteBuffer.allocate(131);
        buf.put(stateByte);
        buf.put((byte) volumeLevel);
        buf.put((byte) volumeMax);
        buf.put(track2);
        buf.put(new byte[64 - track2.length]);
        buf.put(track);
        buf.put(new byte[64 - track.length]);
        sendCommand("set music info", CmfCommand.MUSIC_INFO_SET, buf.array());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        this.dataUploader.onInstallApp(uri);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        super.onAppInfoReq();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        super.onAppStart(uuid, start);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        sendCommand("fetch recorded data step 1", CmfCommand.ACTIVITY_FETCH_1, f655A5);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        if ((flags & 2) != 0) {
            sendCommand("factory reset", CmfCommand.FACTORY_RESET, f655A5);
        } else {
            LOG.warn("Unknown reset flags: {}", String.format("0x%x", Integer.valueOf(flags)));
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetHeartRateMeasurementInterval(int seconds) {
        this.preferences.onSetHeartRateMeasurementInterval(seconds);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        this.preferences.onSendConfiguration(config);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (!start) {
            return;
        }
        sendCommand("find device", CmfCommand.FIND_WATCH, new byte[0]);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        boolean supportsSunriseSunset = getCoordinator().supportsSunriseSunset();
        int payloadLength = (supportsSunriseSunset ? 32 : 30) + PebbleIconID.NOTIFICATION_AMAZON + (supportsSunriseSunset ? 56 : 0);
        ByteBuffer buf = ByteBuffer.allocate(payloadLength).order(ByteOrder.BIG_ENDIAN);
        buf.put(Weather.mapToCmfCondition(weatherSpec.currentConditionCode));
        buf.put((byte) ((weatherSpec.currentTemp - 273) + 100));
        buf.put((byte) ((weatherSpec.todayMaxTemp - 273) + 100));
        buf.put((byte) ((weatherSpec.todayMinTemp - 273) + 100));
        buf.put((byte) weatherSpec.currentHumidity);
        buf.putShort((short) (weatherSpec.airQuality != null ? weatherSpec.airQuality.aqi : 0));
        buf.put((byte) weatherSpec.uvIndex);
        buf.put((byte) weatherSpec.windSpeed);
        int maxForecastsAvailable = weatherSpec.forecasts.size();
        for (int i = 0; i < 6; i++) {
            if (i < maxForecastsAvailable) {
                WeatherSpec.Daily forecastDay = weatherSpec.forecasts.get(i);
                buf.put(Weather.mapToCmfCondition(forecastDay.conditionCode));
                buf.put((byte) ((forecastDay.maxTemp - 273) + 100));
                buf.put((byte) ((forecastDay.maxTemp - 273) + 100));
                buf.put((byte) ((forecastDay.minTemp - 273) + 100));
                buf.put((byte) forecastDay.humidity);
                buf.putShort((short) (forecastDay.airQuality != null ? forecastDay.airQuality.aqi : 0));
                buf.put((byte) forecastDay.uvIndex);
                buf.put((byte) forecastDay.windSpeed);
            } else {
                buf.put((byte) 0);
                buf.put((byte) 1);
                buf.put((byte) 1);
                buf.put((byte) 1);
                buf.put((byte) 0);
                buf.putShort((short) 0);
                buf.put((byte) 0);
                buf.put((byte) 0);
            }
        }
        int maxHourlyForecastsAvailable = weatherSpec.hourly.size();
        for (int i2 = 0; i2 < 24; i2++) {
            if (i2 < maxHourlyForecastsAvailable) {
                WeatherSpec.Hourly forecastHr = weatherSpec.hourly.get(i2);
                buf.put((byte) ((forecastHr.temp - 273) + 100));
                buf.put((byte) forecastHr.conditionCode);
            } else {
                buf.put((byte) ((weatherSpec.currentTemp - 273) + 100));
                buf.put(Weather.mapToCmfCondition(weatherSpec.currentConditionCode));
            }
        }
        byte[] locationNameBytes = id.icapps.savera.util.StringUtils.truncateToBytes(weatherSpec.location, 30);
        buf.put(locationNameBytes);
        if (supportsSunriseSunset) {
            buf.put(new byte[32 - locationNameBytes.length]);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            Location location = weatherSpec.getLocation() != null ? weatherSpec.getLocation() : new CurrentPosition().getLastKnownLocation();
            GregorianCalendar sunriseDate = new GregorianCalendar();
            if (weatherSpec.sunRise != 0 && weatherSpec.sunSet != 0) {
                buf.putInt(weatherSpec.sunRise);
                buf.putInt(weatherSpec.sunSet);
            } else {
                putSunriseSunset(buf, location, sunriseDate);
            }
            for (int i3 = 0; i3 < 6; i3++) {
                sunriseDate.add(5, 1);
                if (i3 < weatherSpec.forecasts.size() && weatherSpec.forecasts.get(i3).sunRise != 0 && weatherSpec.forecasts.get(i3).sunSet != 0) {
                    buf.putInt(weatherSpec.forecasts.get(i3).sunRise);
                    buf.putInt(weatherSpec.forecasts.get(i3).sunSet);
                } else {
                    putSunriseSunset(buf, location, sunriseDate);
                }
            }
        }
        sendCommand("send weather", CmfCommand.WEATHER_SET_1, buf.array());
    }

    private void putSunriseSunset(ByteBuffer buf, Location location, GregorianCalendar date) {
        SunriseTransitSet sunriseTransitSet = SPA.calculateSunriseTransitSet(GregorianCalendarRetargetClass.toZonedDateTime(date), location.getLatitude(), location.getLongitude(), DeltaT.estimate(GregorianCalendarRetargetClass.toZonedDateTime(date).toLocalDate()));
        if (sunriseTransitSet.getSunrise() != null && sunriseTransitSet.getSunset() != null) {
            buf.putInt((int) sunriseTransitSet.getSunrise().toInstant().getEpochSecond());
            buf.putInt((int) sunriseTransitSet.getSunset().toInstant().getEpochSecond());
        } else {
            buf.putInt(0);
            buf.putInt(0);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
    }
}
