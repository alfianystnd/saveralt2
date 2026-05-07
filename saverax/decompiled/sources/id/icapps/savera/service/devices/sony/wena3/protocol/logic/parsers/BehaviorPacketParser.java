package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleCombiner;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleProvider;
import id.icapps.savera.devices.sony.wena3.SonyWena3BehaviorSampleProvider;
import id.icapps.savera.entities.Wena3BehaviorSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.BehaviorSample;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class BehaviorPacketParser extends SamplePacketParser<BehaviorSample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BehaviorPacketParser.class);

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

    public BehaviorPacketParser() {
        super(2);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean tryExtractingMetadataFromHeaderBuffer(ByteBuffer buffer) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    public BehaviorSample takeSampleFromBuffer(ByteBuffer buffer) {
        int id2 = buffer.get() & 255;
        if (id2 < BehaviorSample.Type.LUT.length) {
            BehaviorSample.Type type = BehaviorSample.Type.LUT[id2];
            buffer.position(buffer.position() + 4);
            Date start = TimeUtil.wenaTimeToDate(buffer.getInt());
            Date end = TimeUtil.wenaTimeToDate(buffer.getInt());
            return new BehaviorSample(start, end, type);
        }
        return null;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean canTakeSampleFromBuffer(ByteBuffer buffer) {
        return buffer.remaining() >= 13;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3BehaviorSampleProvider sampleProvider = new SonyWena3BehaviorSampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                ArrayList arrayList = new ArrayList();
                for (Sample rawSample : this.accumulator) {
                    Wena3BehaviorSample gbSample = new Wena3BehaviorSample();
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setTimestamp(rawSample.start.getTime());
                    gbSample.setTimestampFrom(rawSample.start.getTime());
                    gbSample.setTimestampTo(rawSample.end.getTime());
                    gbSample.setRawKind(rawSample.type.ordinal());
                    arrayList.add(gbSample);
                }
                sampleProvider.addSamples(arrayList);
                if (!this.accumulator.isEmpty()) {
                    SonyWena3ActivitySampleProvider activitySampleProvider = new SonyWena3ActivitySampleProvider(device, db.getDaoSession());
                    SonyWena3ActivitySampleCombiner combiner = new SonyWena3ActivitySampleCombiner(activitySampleProvider);
                    combiner.overlayBehaviorStartingAt(((BehaviorSample) this.accumulator.get(0)).start, sampleProvider);
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording Behavior samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
