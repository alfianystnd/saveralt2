package id.icapps.savera.service.devices.sonyswr12.entities.activity;

import id.icapps.savera.service.devices.sonyswr12.util.ByteArrayReader;
import id.icapps.savera.service.devices.sonyswr12.util.IntFormat;

/* loaded from: classes17.dex */
public class EventFactory {
    public static EventBase readEventFromByteArray(byte[] array) {
        try {
            ByteArrayReader byteArrayReader = new ByteArrayReader(array);
            EventCode eventCode = EventCode.fromInt(byteArrayReader.readUint8());
            switch (eventCode) {
                case HEART_RATE:
                    long value = byteArrayReader.readInt(IntFormat.UINT32);
                    return new EventWithValue(eventCode, value);
                case ACTIVITY_DATA:
                    return EventWithActivity.fromByteArray(byteArrayReader);
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}
