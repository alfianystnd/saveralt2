package id.icapps.savera.service.devices.roidmi;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventFmFrequency;
import id.icapps.savera.deviceevents.GBDeviceEventLEDColor;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.roidmi.RoidmiConst;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.C2505GB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class Roidmi1Protocol extends RoidmiProtocol {
    private static final byte COMMAND_GET_COLOR = -127;
    private static final byte COMMAND_GET_FREQUENCY = Byte.MIN_VALUE;
    private static final byte COMMAND_SET_COLOR = 17;
    private static final byte COMMAND_SET_FREQUENCY = 16;
    private static final int LED_COLOR_BLUE = 3;
    private static final int LED_COLOR_GREEN = 2;
    private static final int LED_COLOR_OFF = 8;
    private static final int LED_COLOR_PINK = 6;
    private static final int LED_COLOR_RED = 1;
    private static final int LED_COLOR_SKY_BLUE = 5;
    private static final int LED_COLOR_WHITE = 7;
    private static final int LED_COLOR_YELLOW = 4;
    private static final int PACKET_MIN_LENGTH = 6;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Roidmi1Protocol.class);
    private static final byte[] PACKET_HEADER = {-86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA};
    private static final byte[] PACKET_TRAILER = {-61, Message.MESSAGE_TRAILER};
    private static final byte[] COMMAND_PERIODIC = {-86, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 2, 1, MakibesHR3Constants.CMD_85, -120, -61, Message.MESSAGE_TRAILER};

    public Roidmi1Protocol(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        if (responseData.length <= 6) {
            LOG.info("Response too small");
            return null;
        }
        for (int i = 0; i < packetHeader().length; i++) {
            if (responseData[i] != packetHeader()[i]) {
                LOG.info("Invalid response header");
                return null;
            }
        }
        for (int i2 = 0; i2 < packetTrailer().length; i2++) {
            if (responseData[(responseData.length - packetTrailer().length) + i2] != packetTrailer()[i2]) {
                LOG.info("Invalid response trailer");
                return null;
            }
        }
        int i3 = calcChecksum(responseData);
        if (i3 != responseData[(responseData.length - packetTrailer().length) - 1]) {
            LOG.info("Invalid response checksum");
            return null;
        }
        switch (responseData[3]) {
            case Byte.MIN_VALUE:
                String frequencyHex = C2505GB.hexdump(responseData, 4, 2);
                float frequency = Float.parseFloat(frequencyHex) / 10.0f;
                LOG.debug("Got frequency: " + frequency);
                GBDeviceEventFmFrequency evFrequency = new GBDeviceEventFmFrequency(frequency);
                return new GBDeviceEvent[]{evFrequency};
            case -127:
                int color = responseData[5];
                LOG.debug("Got color: " + color);
                GBDeviceEventLEDColor evColor = new GBDeviceEventLEDColor(RoidmiConst.COLOR_PRESETS[color - 1]);
                return new GBDeviceEvent[]{evColor};
            default:
                LOG.error("Unrecognized response type 0x" + C2505GB.hexdump(responseData, packetHeader().length, 1));
                return null;
        }
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeLedColor(int color) {
        int[] presets = RoidmiConst.COLOR_PRESETS;
        int color_id = -1;
        int i = 0;
        while (true) {
            if (i >= presets.length) {
                break;
            }
            if (presets[i] != color) {
                i++;
            } else {
                color_id = (i + 1) & 255;
                break;
            }
        }
        if (color_id < 0 || color_id > 8) {
            throw new IllegalArgumentException("color must belong to RoidmiConst.COLOR_PRESETS");
        }
        return encodeCommand(17, 0, (byte) color_id);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol, id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFmFrequency(float frequency) {
        if (frequency < 87.5d || frequency > 108.0d) {
            throw new IllegalArgumentException("Frequency must be >= 87.5 and <= 180.0");
        }
        byte[] freq = frequencyToBytes(frequency);
        return encodeCommand(16, freq[0], freq[1]);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetLedColor() {
        return encodeCommand(COMMAND_GET_COLOR, 0, 0);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetFmFrequency() {
        return encodeCommand(Byte.MIN_VALUE, 0, 0);
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] encodeGetVoltage() {
        return null;
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] packetHeader() {
        return PACKET_HEADER;
    }

    @Override // id.icapps.savera.service.devices.roidmi.RoidmiProtocol
    public byte[] packetTrailer() {
        return PACKET_TRAILER;
    }
}
