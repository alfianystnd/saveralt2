package id.icapps.savera.service.devices.garmin.fit;

import java.nio.ByteBuffer;

/* loaded from: classes7.dex */
public interface FieldInterface {
    Object decode(ByteBuffer byteBuffer);

    void encode(ByteBuffer byteBuffer, Object obj);

    void invalidate(ByteBuffer byteBuffer);
}
