package id.icapps.savera.service.devices.withingssteelhr.communication.message;

import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class MessageBuilder {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) MessageBuilder.class);
    private Message message;
    private MessageFactory messageFactory;
    private ByteArrayOutputStream pendingMessage;
    private WithingsSteelHRDeviceSupport support;

    public MessageBuilder(WithingsSteelHRDeviceSupport support, MessageFactory messageFactory) {
        this.support = support;
        this.messageFactory = messageFactory;
    }

    public synchronized boolean buildMessage(byte[] rawData) {
        if (this.pendingMessage == null && rawData[0] == 1) {
            this.pendingMessage = new ByteArrayOutputStream();
        } else if (this.pendingMessage == null) {
            return false;
        }
        try {
            this.pendingMessage.write(rawData);
            if (!isMessageComplete(this.pendingMessage.toByteArray())) {
                return false;
            }
            Message message = this.messageFactory.createMessageFromRawData(this.pendingMessage.toByteArray());
            this.pendingMessage = null;
            if (message == null) {
                logger.info("Cannot handle null message");
                return false;
            }
            this.message = message;
            return true;
        } catch (IOException e) {
            logger.error("Could not write data to stream: " + StringUtils.bytesToHex(rawData));
            return false;
        }
    }

    public Message getMessage() {
        return this.message;
    }

    private boolean isMessageComplete(byte[] messageData) {
        if (messageData.length < 5) {
            return false;
        }
        short totalDataLength = (short) BLETypeConversions.toInt16(messageData[4], messageData[3]);
        byte[] rawStructureData = Arrays.copyOfRange(messageData, 5, messageData.length);
        return rawStructureData.length == totalDataLength;
    }
}
