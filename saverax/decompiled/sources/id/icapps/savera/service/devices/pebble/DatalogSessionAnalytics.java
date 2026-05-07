package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class DatalogSessionAnalytics extends DatalogSession {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DatalogSessionAnalytics.class);
    private GBDeviceEventBatteryInfo mGBDeviceEventBatteryInfo;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSessionAnalytics(byte id2, UUID uuid, int timestamp, int tag, byte itemType, short itemSize, GBDevice device) {
        super(id2, uuid, timestamp, tag, itemType, itemSize);
        this.mGBDeviceEventBatteryInfo = new GBDeviceEventBatteryInfo();
        this.taginfo = "(analytics - " + tag + ")";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // id.icapps.savera.service.devices.pebble.DatalogSession
    public GBDeviceEvent[] handleMessage(ByteBuffer datalogMessage, int length) {
        LOG.info("DATALOG " + this.taginfo + C2505GB.hexdump(datalogMessage.array(), datalogMessage.position(), length));
        datalogMessage.position(datalogMessage.position() + 3);
        int messageTS = datalogMessage.getInt();
        datalogMessage.position(datalogMessage.position() + 12);
        short reportedMilliVolts = datalogMessage.getShort();
        datalogMessage.position(datalogMessage.position() + 2);
        byte reportedPercentage = datalogMessage.get();
        LOG.info("Battery reading for TS " + messageTS + " is: " + ((int) reportedMilliVolts) + " milliVolts, percentage: " + ((int) reportedPercentage));
        if (messageTS > 0 && reportedMilliVolts < 5000) {
            this.mGBDeviceEventBatteryInfo.state = BatteryState.BATTERY_NORMAL;
            this.mGBDeviceEventBatteryInfo.level = reportedPercentage;
            return new GBDeviceEvent[]{this.mGBDeviceEventBatteryInfo, null};
        }
        return new GBDeviceEvent[]{null};
    }
}
