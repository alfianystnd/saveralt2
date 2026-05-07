package id.icapps.savera.service.devices.liveview;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import java.nio.ByteBuffer;
import java.util.Calendar;

/* loaded from: classes10.dex */
public class LiveviewProtocol extends GBDeviceProtocol {
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeFindDevice(boolean start) {
        return encodeVibrateRequest((short) 100, (short) 200);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LiveviewProtocol(GBDevice device) {
        super(device);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        int length = responseData.length;
        if (length < 4) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(responseData, 0, length);
        byte msgId = buffer.get();
        buffer.get();
        int payloadLen = buffer.getInt();
        GBDeviceEventSendBytes reply = new GBDeviceEventSendBytes();
        if (payloadLen + 6 == length) {
            switch (msgId) {
                case 6:
                    reply.encodedBytes = encodeVibrateRequest((short) 100, (short) 200);
                    break;
                case 7:
                    reply.encodedBytes = constructMessage((byte) 8, new byte[]{0});
                    break;
            }
            GBDeviceEventSendBytes ack = new GBDeviceEventSendBytes();
            ack.encodedBytes = constructMessage((byte) 44, new byte[]{msgId});
            return new GBDeviceEvent[]{ack, reply};
        }
        return super.decodeResponse(responseData);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetTime() {
        int time = (int) (Calendar.getInstance().getTimeInMillis() / 1000);
        int time2 = time + (Calendar.getInstance().get(15) / 1000) + (Calendar.getInstance().get(16) / 1000);
        ByteBuffer buffer = ByteBuffer.allocate(5);
        buffer.order(LiveviewConstants.BYTE_ORDER);
        buffer.putInt(time2);
        buffer.put((byte) 0);
        return constructMessage((byte) 39, buffer.array());
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeNotification(NotificationSpec notificationSpec) {
        String headerText;
        if (notificationSpec.sender != null) {
            headerText = notificationSpec.sender;
        } else {
            headerText = notificationSpec.title;
        }
        String footerText = notificationSpec.sourceName != null ? notificationSpec.sourceName : "";
        String bodyText = notificationSpec.body != null ? notificationSpec.body : "";
        byte[] headerTextArray = headerText.getBytes(LiveviewConstants.ENCODING);
        byte[] footerTextArray = footerText.getBytes(LiveviewConstants.ENCODING);
        byte[] bodyTextArray = bodyText.getBytes(LiveviewConstants.ENCODING);
        int size = headerTextArray.length + 15 + bodyTextArray.length + footerTextArray.length;
        ByteBuffer buffer = ByteBuffer.allocate(size);
        buffer.put((byte) 1);
        buffer.putShort((short) 0);
        buffer.putShort((short) 0);
        buffer.putShort((short) 0);
        buffer.put((byte) 80);
        buffer.put((byte) 0);
        buffer.putShort((short) headerTextArray.length);
        buffer.put(headerTextArray);
        buffer.putShort((short) bodyTextArray.length);
        buffer.put(bodyTextArray);
        buffer.putShort((short) footerTextArray.length);
        buffer.put(footerTextArray);
        return constructMessage((byte) 5, buffer.array());
    }

    public static byte[] constructMessage(byte messageType, byte[] payload) {
        ByteBuffer msgBuffer = ByteBuffer.allocate(payload.length + 6);
        msgBuffer.order(LiveviewConstants.BYTE_ORDER);
        msgBuffer.put(messageType);
        msgBuffer.put((byte) 4);
        msgBuffer.putInt(payload.length);
        msgBuffer.put(payload);
        return msgBuffer.array();
    }

    public byte[] encodeVibrateRequest(short delay, short time) {
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.order(LiveviewConstants.BYTE_ORDER);
        buffer.putShort(delay);
        buffer.putShort(time);
        return constructMessage((byte) 42, buffer.array());
    }

    public byte[] encodeCapabilitiesRequest() {
        byte[] version = LiveviewConstants.CLIENT_SOFTWARE_VERSION.getBytes(LiveviewConstants.ENCODING);
        ByteBuffer buffer = ByteBuffer.allocate(version.length + 1);
        buffer.order(LiveviewConstants.BYTE_ORDER);
        buffer.put((byte) version.length);
        buffer.put(version);
        return constructMessage((byte) 1, buffer.array());
    }
}
