package id.icapps.savera.service.devices.nothing;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.nothing.AbstractEarCoordinator;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class NothingProtocol extends GBDeviceProtocol {
    private static final int CONTROL_CRC = 32;
    private static final byte CONTROL_DEVICE_TYPE_TWS_HEADSET = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NothingProtocol.class);
    private static final byte MASK_BATTERY = Byte.MAX_VALUE;
    private static final byte MASK_BATTERY_CHARGING = Byte.MIN_VALUE;
    private static final short MASK_DEVICE_TYPE = 3840;
    private static final short MASK_REQUEST_CMD = Short.MIN_VALUE;
    private static final byte MASK_RSP_CODE = 31;
    private static final short audio_mode = -4081;
    private static final short audio_mode_status = -16354;
    private static final byte battery_case = 4;
    private static final byte battery_earphone_left = 2;
    private static final byte battery_earphone_right = 3;
    private static final short battery_status = -8191;
    private static final short battery_status2 = -16377;
    private static final short find_device = -4094;
    private static final short in_ear_detection = -4092;
    private static final short unk_close_case = -8190;
    private static final short unk_maybe_ack = -4094;
    final UUID UUID_DEVICE_CTRL;
    private HashMap<Byte, GBDeviceEventBatteryInfo> batteries;
    private final boolean incrementCounter;
    private boolean isFirstExchange;
    private int messageCounter;

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        List<GBDeviceEvent> devEvts = new ArrayList<>();
        if (this.isFirstExchange) {
            this.isFirstExchange = false;
            devEvts.add(new GBDeviceEventVersionInfo());
        }
        ByteBuffer incoming = ByteBuffer.wrap(responseData);
        incoming.order(ByteOrder.LITTLE_ENDIAN);
        byte sof = incoming.get();
        if (sof != 85) {
            LOG.error("Error in message, wrong start of frame: " + C2505GB.hexdump(responseData));
            return null;
        }
        short control = incoming.getShort();
        if (!isSupportedDevice(control)) {
            LOG.error("Unsupported device specified in message: " + C2505GB.hexdump(responseData));
            return null;
        }
        if (!isOk(control)) {
            LOG.error("Message is not ok: " + C2505GB.hexdump(responseData));
            return null;
        }
        short command = incoming.getShort();
        short length = incoming.getShort();
        incoming.get();
        byte[] payload = Arrays.copyOfRange(responseData, incoming.position(), incoming.position() + length);
        switch (getRequestCommand(command)) {
            case -16377:
            case -8191:
                devEvts.addAll(handleBatteryInfo(payload));
                break;
            case -16354:
                devEvts.add(handleAudioModeStatus(payload));
                break;
            case -8190:
                LOG.debug("case closed");
                break;
            case -4094:
                LOG.debug("received ack");
                break;
            default:
                LOG.debug("Incoming message - control:" + ((int) control) + " requestCommand: " + (getRequestCommand(command) & 65535) + "length: " + ((int) length) + " dump: " + C2505GB.hexdump(responseData));
                break;
        }
        return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[devEvts.size()]);
    }

    boolean isCrcNeeded(short control) {
        return (control & 32) != 0;
    }

    byte[] encodeMessage(short control, short command, byte[] payload) {
        ByteBuffer msgBuf = ByteBuffer.allocate(payload.length + 8);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put(ZeTimeConstants.CMD_DELETE_SLEEP_DATA);
        msgBuf.putShort((short) (this.incrementCounter ? control | 64 : control));
        msgBuf.putShort(command);
        msgBuf.putShort((short) payload.length);
        msgBuf.put((byte) this.messageCounter);
        if (this.incrementCounter) {
            this.messageCounter++;
            if (((byte) this.messageCounter) == -3) {
                this.messageCounter = 0;
            }
        }
        msgBuf.put(payload);
        if (isCrcNeeded(control)) {
            msgBuf.position(0);
            ByteBuffer crcBuf = ByteBuffer.allocate(msgBuf.capacity() + 2);
            crcBuf.order(ByteOrder.LITTLE_ENDIAN);
            crcBuf.put(msgBuf);
            crcBuf.putShort((short) CheckSums.getCRC16ansi(msgBuf.array()));
            return crcBuf.array();
        }
        return msgBuf.array();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeBatteryStatusReq() {
        return encodeMessage((short) 20768, battery_status2, new byte[0]);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] encodeAudioModeStatusReq() {
        return encodeMessage((short) 288, audio_mode_status, new byte[0]);
    }

    private GBDeviceEvent handleAudioModeStatus(byte[] payload) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        SharedPreferences.Editor editor = prefs.edit();
        if (Arrays.equals(payload, new byte[]{1, 1, 0})) {
            editor.putString(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE, "anc").apply();
            return null;
        }
        if (Arrays.equals(payload, new byte[]{1, 3, 0})) {
            editor.putString(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE, "anc-light").apply();
            return null;
        }
        if (Arrays.equals(payload, new byte[]{1, 5, 0})) {
            editor.putString(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE, "off").apply();
            return null;
        }
        if (Arrays.equals(payload, new byte[]{1, 7, 0})) {
            editor.putString(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE, "transparency").apply();
            return null;
        }
        LOG.warn("Unknown audio mode. Payload: " + C2505GB.hexdump(payload));
        return null;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    byte[] encodeAudioMode(String desired) {
        char c;
        byte[] payload = {1, 5, 0};
        switch (desired.hashCode()) {
            case -1972417704:
                if (desired.equals("transparency")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case -1733981601:
                if (desired.equals("anc-light")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 96726:
                if (desired.equals("anc")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 109935:
                if (desired.equals("off")) {
                    c = 3;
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
                payload[1] = 1;
                break;
            case 1:
                payload[1] = 3;
                break;
            case 2:
                payload[1] = 7;
                break;
        }
        return encodeMessage((short) 288, audio_mode, payload);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFindDevice(boolean z) {
        return encodeMessage((short) 288, (short) -4094, new byte[]{z ? (byte) 1 : (byte) 0});
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String str) {
        char c;
        SharedPreferences deviceSpecificSharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        switch (str.hashCode()) {
            case 1036976457:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_INEAR)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1792780651:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE)) {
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
                return encodeMessage((short) 288, in_ear_detection, new byte[]{1, 1, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_INEAR, true) ? (byte) 1 : (byte) 0});
            case 1:
                return encodeAudioMode(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_NOTHING_EAR1_AUDIOMODE, "off"));
            default:
                LOG.debug("CONFIG: " + str);
                return super.encodeSendConfiguration(str);
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetTime() {
        return encodeAudioModeStatusReq();
    }

    private List<GBDeviceEvent> handleBatteryInfo(byte[] payload) {
        List<GBDeviceEvent> batEvts = new ArrayList<>();
        int numBatteries = payload[0];
        for (int i = 0; i < numBatteries; i++) {
            this.batteries.get(Byte.valueOf(payload[(i * 2) + 1])).level = payload[(i * 2) + 2] & Byte.MAX_VALUE;
            this.batteries.get(Byte.valueOf(payload[(i * 2) + 1])).state = (payload[(i * 2) + 2] & Byte.MIN_VALUE) == -128 ? BatteryState.BATTERY_CHARGING : BatteryState.BATTERY_NORMAL;
            batEvts.add(this.batteries.get(Byte.valueOf(payload[(i * 2) + 1])));
        }
        return batEvts;
    }

    private short getRequestCommand(short command) {
        return (short) (command | Short.MIN_VALUE);
    }

    private boolean isOk(short control) {
        return (control & 31) == 0;
    }

    private boolean isSupportedDevice(short control) {
        return getDeviceType(control) == 1;
    }

    private byte getDeviceType(short control) {
        return (byte) ((control & MASK_DEVICE_TYPE) >> 8);
    }

    private AbstractEarCoordinator getCoordinator() {
        return (AbstractEarCoordinator) getDevice().getDeviceCoordinator();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public NothingProtocol(GBDevice device) {
        super(device);
        this.UUID_DEVICE_CTRL = UUID.fromString("aeac4a03-dff5-498f-843a-34487cf133eb");
        this.isFirstExchange = true;
        this.messageCounter = 0;
        this.batteries = new HashMap<>(3);
        this.batteries.put((byte) 2, new GBDeviceEventBatteryInfo());
        this.batteries.put((byte) 3, new GBDeviceEventBatteryInfo());
        this.batteries.put((byte) 4, new GBDeviceEventBatteryInfo());
        this.batteries.get((byte) 4).batteryIndex = 0;
        this.batteries.get((byte) 2).batteryIndex = 1;
        this.batteries.get((byte) 3).batteryIndex = 2;
        this.incrementCounter = getCoordinator().incrementCounter();
    }
}
