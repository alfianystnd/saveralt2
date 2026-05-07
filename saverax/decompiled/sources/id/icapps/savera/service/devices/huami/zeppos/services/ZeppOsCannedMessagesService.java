package id.icapps.savera.service.devices.huami.zeppos.services;

import android.os.Build;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventNotificationControl;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsCannedMessagesService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_DELETE = 7;
    public static final byte CMD_DELETE_ACK = 8;
    public static final byte CMD_REPLY_SMS = 11;
    public static final byte CMD_REPLY_SMS_ACK = 12;
    public static final byte CMD_REPLY_SMS_ALLOW = 14;
    public static final byte CMD_REPLY_SMS_CHECK = 13;
    public static final byte CMD_REQUEST = 3;
    public static final byte CMD_RESPONSE = 4;
    public static final byte CMD_SET = 5;
    public static final byte CMD_SET_ACK = 6;
    public static final short ENDPOINT = 19;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsCannedMessagesService.class);

    public ZeppOsCannedMessagesService(ZeppOsSupport support) {
        super(support, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 19;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        boolean canSendSms = false;
        switch (payload[0]) {
            case 4:
                decodeAndUpdateCannedMessagesResponse(payload);
                return;
            case 6:
                LOG.info("Canned Message set ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 8:
                LOG.info("Canned Message delete ACK, status = {}", Byte.valueOf(payload[1]));
                return;
            case 11:
                handleCannedSmsReply(payload);
                return;
            case 13:
                LOG.info("Canned Message reply SMS check");
                if (Build.VERSION.SDK_INT >= 23) {
                    if (getContext().checkSelfPermission("android.permission.SEND_SMS") == 0) {
                        canSendSms = true;
                    }
                } else {
                    canSendSms = true;
                }
                sendCannedSmsReplyAllow(canSendSms);
                return;
            default:
                LOG.warn("Unexpected canned messages payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    public void setCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        if (cannedMessagesSpec.type != 0) {
            LOG.warn("Got unsupported canned messages type: {}", Integer.valueOf(cannedMessagesSpec.type));
            return;
        }
        TransactionBuilder builder = new TransactionBuilder("set canned messages");
        for (int i = 0; i < 16; i++) {
            LOG.debug("Deleting canned message {}", Integer.valueOf(i));
            ByteBuffer buf = ByteBuffer.allocate(5);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            buf.put((byte) 7);
            buf.putInt(i);
            write(builder, buf.array());
        }
        int i2 = 0;
        String[] strArr = cannedMessagesSpec.cannedMessages;
        int length = strArr.length;
        int i3 = 0;
        while (i3 < length) {
            String cannedMessage = StringUtils.truncate(strArr[i3], 140);
            LOG.debug("Setting canned message {} = '{}'", Integer.valueOf(i2), cannedMessage);
            int length2 = cannedMessage.getBytes(StandardCharsets.UTF_8).length + 7;
            ByteBuffer buf2 = ByteBuffer.allocate(length2);
            buf2.order(ByteOrder.LITTLE_ENDIAN);
            buf2.put((byte) 5);
            buf2.putInt(i2);
            buf2.put((byte) cannedMessage.getBytes(StandardCharsets.UTF_8).length);
            buf2.put((byte) 0);
            buf2.put(cannedMessage.getBytes(StandardCharsets.UTF_8));
            write(builder, buf2.array());
            i3++;
            i2++;
        }
        builder.queue(getSupport().getQueue());
    }

    public void requestCannedMessages(TransactionBuilder builder) {
        LOG.info("Requesting canned messages");
        write(builder, new byte[]{3});
    }

    private void sendCannedSmsReplyAllow(boolean allowed) {
        LOG.info("Sending SMS reply allowed = {}", Boolean.valueOf(allowed));
        write("allow sms reply", new byte[]{14, bool(allowed)});
    }

    private void handleCannedSmsReply(byte[] payload) {
        LOG.info("Canned Message SMS reply");
        String phoneNumber = StringUtils.untilNullTerminator(payload, 1);
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            LOG.warn("No phone number for SMS reply");
            ackCannedSmsReply(false);
            return;
        }
        int messageLength = payload[phoneNumber.length() + 6] & 255;
        if (phoneNumber.length() + 8 + messageLength != payload.length) {
            LOG.warn("Unexpected message or payload lengths ({} / {})", Integer.valueOf(messageLength), Integer.valueOf(payload.length));
            ackCannedSmsReply(false);
            return;
        }
        String message = new String(payload, phoneNumber.length() + 8, messageLength);
        if (StringUtils.isNullOrEmpty(message)) {
            LOG.warn("No message for SMS reply");
            ackCannedSmsReply(false);
            return;
        }
        LOG.debug("Sending SMS message '{}' to number '{}' and rejecting call", message, phoneNumber);
        GBDeviceEventNotificationControl devEvtNotificationControl = new GBDeviceEventNotificationControl();
        devEvtNotificationControl.handle = -1L;
        devEvtNotificationControl.phoneNumber = phoneNumber;
        devEvtNotificationControl.reply = message;
        devEvtNotificationControl.event = GBDeviceEventNotificationControl.Event.REPLY;
        evaluateGBDeviceEvent(devEvtNotificationControl);
        GBDeviceEvent rejectCallCmd = new GBDeviceEventCallControl(GBDeviceEventCallControl.Event.REJECT);
        evaluateGBDeviceEvent(rejectCallCmd);
        ackCannedSmsReply(true);
    }

    private void ackCannedSmsReply(boolean success) {
        LOG.info("Acknowledging SMS reply, success = {}", Boolean.valueOf(success));
        write("ack sms reply", new byte[]{12, bool(success)});
    }

    private void decodeAndUpdateCannedMessagesResponse(byte[] payload) {
        int numberMessages = payload[1] & 255;
        LOG.info("Got {} canned messages", Integer.valueOf(numberMessages));
        GBDeviceEventUpdatePreferences gbDeviceEventUpdatePreferences = new GBDeviceEventUpdatePreferences();
        Map<Integer, String> cannedMessages = new HashMap<>();
        int pos = 3;
        for (int i = 0; i < numberMessages; i++) {
            if (pos + 4 >= payload.length) {
                LOG.warn("Unexpected end of payload while parsing message {} at pos {}", Integer.valueOf(i), Integer.valueOf(pos));
                return;
            }
            int messageId = BLETypeConversions.toUint32(ArrayUtils.subarray(payload, pos, pos + 4));
            int messageLength = payload[pos + 4] & 255;
            if (pos + 6 + messageLength > payload.length) {
                LOG.warn("Unexpected end of payload for message of length {} while parsing message {} at pos {}", Integer.valueOf(messageLength), Integer.valueOf(i), Integer.valueOf(pos));
                return;
            }
            String messageText = new String(ArrayUtils.subarray(payload, pos + 6, pos + 6 + messageLength));
            LOG.debug("Canned message {}: {}", String.format("0x%x", Integer.valueOf(messageId)), messageText);
            int cannedMessagePrefId = i + 1;
            if (cannedMessagePrefId > 16) {
                LOG.warn("Canned message ID {} is out of range", Integer.valueOf(cannedMessagePrefId));
            } else {
                cannedMessages.put(Integer.valueOf(cannedMessagePrefId), messageText);
            }
            pos += messageLength + 6;
        }
        for (int i2 = 1; i2 <= 16; i2++) {
            String message = cannedMessages.get(Integer.valueOf(i2));
            if (StringUtils.isEmpty(message)) {
                message = null;
            }
            gbDeviceEventUpdatePreferences.withPreference("canned_reply_" + i2, message);
        }
        evaluateGBDeviceEvent(gbDeviceEventUpdatePreferences);
    }
}
