package id.icapps.savera.service.devices.withingssteelhr.communication.notification;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/* loaded from: classes13.dex */
public class NotificationAttribute {
    private byte attributeID;
    private short attributeLength;
    private short attributeMaxLength;
    private String value;

    public void setAttributeMaxLength(short attributeMaxLength) {
        this.attributeMaxLength = attributeMaxLength;
    }

    public byte getAttributeID() {
        return this.attributeID;
    }

    public void setAttributeID(byte attributeID) {
        this.attributeID = attributeID;
    }

    public short getAttributeLength() {
        short length = (short) (this.value != null ? this.value.getBytes(StandardCharsets.UTF_8).length : 0);
        if (this.attributeMaxLength > 0 && length > this.attributeMaxLength) {
            return this.attributeMaxLength;
        }
        return length;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public byte[] serialize() {
        this.attributeLength = getAttributeLength();
        int length = this.attributeLength + 3;
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.put(this.attributeID);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(this.attributeLength);
        if (this.value != null) {
            buffer.order(ByteOrder.BIG_ENDIAN);
            buffer.put(this.value.getBytes(StandardCharsets.UTF_8), 0, this.attributeLength);
        }
        return buffer.array();
    }

    public void deserialize(byte[] rawData) {
        ByteBuffer buffer = ByteBuffer.wrap(rawData);
        this.attributeID = buffer.get();
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        this.attributeLength = buffer.getShort();
        buffer.order(ByteOrder.BIG_ENDIAN);
        if (this.attributeLength > 0) {
            byte[] rawValue = new byte[this.attributeLength];
            buffer.get(rawValue);
            this.value = new String(rawValue, StandardCharsets.UTF_8);
        }
    }
}
