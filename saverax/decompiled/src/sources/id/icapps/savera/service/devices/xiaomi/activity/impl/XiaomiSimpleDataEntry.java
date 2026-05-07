package id.icapps.savera.service.devices.xiaomi.activity.impl;

import java.nio.ByteBuffer;

/* loaded from: classes13.dex */
public class XiaomiSimpleDataEntry {
    private final Getter getter;
    private final String key;
    private final String unit;

    /* loaded from: classes13.dex */
    public interface Getter {
        Number get(ByteBuffer byteBuffer);
    }

    public XiaomiSimpleDataEntry(String key, String unit, Getter getter) {
        this.key = key;
        this.unit = unit;
        this.getter = getter;
    }

    public String getKey() {
        return this.key;
    }

    public String getUnit() {
        return this.unit;
    }

    public Number get(ByteBuffer buf) {
        return this.getter.get(buf);
    }
}
