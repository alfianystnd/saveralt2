package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.preferences.DevicePrefs;
import java.util.UUID;

/* loaded from: classes8.dex */
abstract class DatalogSessionPebbleHealth extends DatalogSession {
    private final DevicePrefs devicePrefs;
    private final GBDevice mDevice;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSessionPebbleHealth(byte id2, UUID uuid, int timestamp, int tag, byte itemType, short itemSize, GBDevice device) {
        super(id2, uuid, timestamp, tag, itemType, itemSize);
        this.mDevice = device;
        this.devicePrefs = GBApplication.getDevicePrefs(this.mDevice);
    }

    public GBDevice getDevice() {
        return this.mDevice;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isPebbleHealthEnabled() {
        return this.devicePrefs.getBoolean("pebble_sync_health", true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean storePebbleHealthRawRecord() {
        return this.devicePrefs.getBoolean("pebble_health_store_raw", true);
    }
}
