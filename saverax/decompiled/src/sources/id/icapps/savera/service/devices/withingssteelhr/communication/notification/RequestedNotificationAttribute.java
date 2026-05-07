package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes13.dex */
public class RequestedNotificationAttribute {
    private byte attributeID;
    private short attributeMaxLength;

    public byte getAttributeID() {
        return this.attributeID;
    }

    public void setAttributeID(byte attributeID) {
        this.attributeID = attributeID;
    }

    public short getAttributeMaxLength() {
        return this.attributeMaxLength;
    }

    public void setAttributeMaxLength(short attributeMaxLength) {
        this.attributeMaxLength = attributeMaxLength;
    }

    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(3);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(this.attributeID);
        buffer.putShort(this.attributeMaxLength);
        return buffer.array();
    }

    public void deserialize(byte[] rawData) {
        ByteBuffer buffer = ByteBuffer.wrap(rawData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        this.attributeID = buffer.get();
        if (buffer.capacity() >= 3) {
            this.attributeMaxLength = buffer.getShort();
        }
    }
}
