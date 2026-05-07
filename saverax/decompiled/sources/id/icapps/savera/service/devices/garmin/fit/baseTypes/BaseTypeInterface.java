package id.icapps.savera.service.devices.garmin.fit.baseTypes;

import java.nio.ByteBuffer;

/* loaded from: classes8.dex */
public interface BaseTypeInterface {
    Object decode(ByteBuffer byteBuffer, double d, int i);

    void encode(ByteBuffer byteBuffer, Object obj, double d, int i);

    int getByteSize();

    void invalidate(ByteBuffer byteBuffer);
}
