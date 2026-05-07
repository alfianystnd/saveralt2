package id.icapps.savera.service.devices.sonyswr12.entities.activity;

import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayWriter;

/* loaded from: classes17.dex */
public class EventWithValue extends EventBase {
    public final long value;

    public EventWithValue(EventCode eventCode, long value) {
        super(eventCode);
        this.value = value;
    }

    public byte[] toByteArray() {
        ByteArrayWriter byteArrayWriter = getValueWriter();
        byteArrayWriter.appendUint32(this.value);
        return byteArrayWriter.getByteArray();
    }
}
