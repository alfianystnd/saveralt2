package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3CaloriesSampleProvider;
import id.icapps.savera.entities.Wena3CaloriesSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class CaloriesPacketParser extends LinearSamplePacketParser<Integer> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CaloriesPacketParser.class);

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ boolean parseHeader(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice) {
        return super.parseHeader(activitySyncDataPacket, gBDevice);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ void parsePacket(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice) {
        super.parsePacket(activitySyncDataPacket, gBDevice);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public /* bridge */ /* synthetic */ void reset() {
        super.reset();
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser
    public /* bridge */ /* synthetic */ Date timestampOfSampleAtIndex(int i) {
        return super.timestampOfSampleAtIndex(i);
    }

    public CaloriesPacketParser() {
        super(6, OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    public Integer takeSampleFromBuffer(ByteBuffer buffer) {
        return Integer.valueOf(buffer.getShort() & 65535);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean canTakeSampleFromBuffer(ByteBuffer buffer) {
        return buffer.remaining() >= 2;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3CaloriesSampleProvider sampleProvider = new SonyWena3CaloriesSampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                int i = 0;
                ArrayList arrayList = new ArrayList();
                Iterator it = this.accumulator.iterator();
                while (it.hasNext()) {
                    int rawSample = ((Integer) it.next()).intValue();
                    Date currentSampleDate = timestampOfSampleAtIndex(i);
                    Wena3CaloriesSample gbSample = new Wena3CaloriesSample();
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setTimestamp(currentSampleDate.getTime());
                    gbSample.setCalories(rawSample);
                    arrayList.add(gbSample);
                    i++;
                }
                sampleProvider.addSamples(arrayList);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording Calories samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
