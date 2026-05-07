package id.icapps.savera.service.devices.roidmi;

import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventFmFrequency;
import id.icapps.savera.deviceevents.GBDeviceEventLEDColor;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class Roidmi3Protocol extends RoidmiProtocol {
    private static final int PACKET_MIN_LENGTH = 4;
    private static final byte RESPONSE_COLOR = 2;
    private static final byte RESPONSE_FREQUENCY = 5;
    private static final byte RESPONSE_VOLTAGE = 6;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Roidmi3Protocol.class);
    private static final byte[] COMMAND_GET_COLOR = {2, -127};
    private static final byte[] COMMAND_GET_FREQUENCY = {5, -127};
    private static final byte[] COMMAND_GET_VOLTAGE = {6, -127};
    private static final byte[] COMMAND_SET_COLOR = {2, 1, 0, 0, 0};
    private static final byte[] COMMAND_SET_FREQUENCY = {5, 1, 9, 100};
    private static final byte[] COMMAND_DENOISE_ON = {5, 6, 18};
    private static final byte[] COMMAND_DENOISE_OFF = {5, 6, 0};

    public Roidmi3Protocol(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] res) {
        if (res.length <= 4) {
            LOG.info("Response too small");
            return null;
        }
        if (calcChecksum(res) != res[res.length - 1]) {
            LOG.info("Invalid response checksum");
            return null;
        }
        if (res[0] + 2 != res.length) {
            LOG.info("Packet length doesn't match");
            return null;
        }
        if (res[2] != -127) {
            LOG.warn("Potentially unsupported response: " + C2505GB.hexdump(res, 0, res.length));
        }
        switch (res[1]) {
            case 2:
                LOG.debug("Got color: #" + C2505GB.hexdump(res, 3, 3));
                int color = ((res[3] << 16) & 16711680) | ViewCompat.MEASURED_STATE_MASK | ((res[4] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (res[5] & 255);
                GBDeviceEventLEDColor evColor = new GBDeviceEventLEDColor(color);
                return new GBDeviceEvent[]{evColor};
            case 3:
            case 4:
            default:
                LOG.error("Unrecognized response: " + C2505GB.hexdump(res, 0, res.length));
                return null;
            case 5:
                String frequencyHex = C2505GB.hexdump(res, 3, 2);
                float frequency = Float.parseFloat(frequencyHex) / 10.0f;
                LOG.debug("Got frequency: " + frequency);
                GBDeviceEventFmFrequency evFrequency = new GBDeviceEventFmFrequency(frequency);
                return new GBDeviceEvent[]{evFrequency};
            case 6:
                String voltageHex = C2505GB.hexdump(res, 3, 2);
                float voltage = Float.parseFloat(voltageHex) / 100.0f;
                LOG.debug("Got voltage: " + voltage);
                GBDeviceEventBatteryInfo evBattery = new GBDeviceEventBatteryInfo();
                evBattery.state = BatteryState.NO_BATTERY;
                evBattery.level = -1;
                evBattery.voltage = voltage;
                return new GBDeviceEvent[]{evBattery};
        }
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeLedColor(int color) {
        byte[] cmd = (byte[]) COMMAND_SET_COLOR.clone();
        cmd[2] = (byte) (color >> 16);
        cmd[3] = (byte) (color >> 8);
        cmd[4] = (byte) color;
        return encodeCommand(cmd);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFmFrequency(float frequency) {
        if (frequency < 87.5d || frequency > 108.0d) {
            throw new IllegalArgumentException("Frequency must be >= 87.5 and <= 180.0");
        }
        byte[] cmd = (byte[]) COMMAND_SET_FREQUENCY.clone();
        byte[] freq = frequencyToBytes(frequency);
        cmd[2] = freq[0];
        cmd[3] = freq[1];
        return encodeCommand(cmd);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetLedColor() {
        return encodeCommand(COMMAND_GET_COLOR);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetFmFrequency() {
        return encodeCommand(COMMAND_GET_FREQUENCY);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] packetHeader() {
        return new byte[0];
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] packetTrailer() {
        return new byte[0];
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetVoltage() {
        return encodeCommand(COMMAND_GET_VOLTAGE);
    }

    public byte[] encodeDenoise(boolean enabled) {
        byte[] cmd = enabled ? COMMAND_DENOISE_ON : COMMAND_DENOISE_OFF;
        return encodeCommand(cmd);
    }
}
