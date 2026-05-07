package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.pebble.GBDeviceEventDataLogging;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
class DatalogSession {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DatalogSession.class);

    /* renamed from: id, reason: collision with root package name */
    final byte f208id;
    final short itemSize;
    final byte itemType;
    final int tag;
    String taginfo = "(unknown)";
    final int timestamp;
    final UUID uuid;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSession(byte id2, UUID uuid, int timestamp, int tag, byte itemType, short itemSize) {
        this.f208id = id2;
        this.tag = tag;
        this.uuid = uuid;
        this.timestamp = timestamp;
        this.itemType = itemType;
        this.itemSize = itemSize;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public GBDeviceEvent[] handleMessage(ByteBuffer buf, int length) {
        return new GBDeviceEvent[]{null};
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getTaginfo() {
        return this.taginfo;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public GBDeviceEvent[] handleMessageForPebbleKit(ByteBuffer buf, int length) {
        if (length % this.itemSize != 0) {
            LOG.warn("invalid length");
            return null;
        }
        int packetCount = length / this.itemSize;
        if (packetCount <= 0) {
            LOG.warn("invalid number of datalog elements");
            return null;
        }
        GBDeviceEventDataLogging dataLogging = new GBDeviceEventDataLogging();
        dataLogging.command = 1;
        dataLogging.appUUID = this.uuid;
        dataLogging.timestamp = this.timestamp & 4294967295L;
        dataLogging.tag = this.tag;
        dataLogging.pebbleDataType = this.itemType;
        dataLogging.data = new Object[packetCount];
        for (int i = 0; i < packetCount; i++) {
            switch (this.itemType) {
                case 0:
                    byte[] itemData = new byte[this.itemSize];
                    buf.get(itemData);
                    dataLogging.data[i] = itemData;
                    break;
                case 2:
                    dataLogging.data[i] = Long.valueOf(buf.getInt() & 4294967295L);
                    break;
                case 3:
                    dataLogging.data[i] = Integer.valueOf(buf.getInt());
                    break;
            }
        }
        return new GBDeviceEvent[]{dataLogging, null};
    }
}
