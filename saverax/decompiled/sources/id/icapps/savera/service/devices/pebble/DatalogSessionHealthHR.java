package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class DatalogSessionHealthHR extends DatalogSessionPebbleHealth {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DatalogSessionHealthHR.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSessionHealthHR(byte id2, UUID uuid, int timestamp, int tag, byte item_type, short item_size, GBDevice device) {
        super(id2, uuid, timestamp, tag, item_type, item_size, device);
        this.taginfo = "(Health - HR " + tag + " )";
    }

    @Override // id.icapps.savera.service.devices.pebble.DatalogSession
    public GBDeviceEvent[] handleMessage(ByteBuffer datalogMessage, int length) {
        LOG.info("DATALOG " + this.taginfo + C2505GB.hexdump(datalogMessage.array(), datalogMessage.position(), length));
        if (isPebbleHealthEnabled()) {
            return new GBDeviceEvent[]{null};
        }
        return null;
    }
}
