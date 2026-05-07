package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3Vo2SampleProvider;
import id.icapps.savera.entities.Wena3Vo2Sample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.Vo2MaxSample;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class Vo2MaxPacketParser extends SamplePacketParser<Vo2MaxSample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Vo2MaxPacketParser.class);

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

    public Vo2MaxPacketParser() {
        super(3);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    public Vo2MaxSample takeSampleFromBuffer(ByteBuffer buffer) {
        Date ts = TimeUtil.wenaTimeToDate(buffer.getInt());
        int value = buffer.get() & 255;
        return new Vo2MaxSample(ts, value);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean canTakeSampleFromBuffer(ByteBuffer buffer) {
        return buffer.remaining() >= 5;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    boolean tryExtractingMetadataFromHeaderBuffer(ByteBuffer buffer) {
        return true;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3Vo2SampleProvider sampleProvider = new SonyWena3Vo2SampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                ArrayList arrayList = new ArrayList();
                Date currentSampleDate = null;
                int currentDateDatapoint = 0;
                for (Sample rawSample : this.accumulator) {
                    if (currentSampleDate != null && currentSampleDate == rawSample.timestamp) {
                        currentDateDatapoint++;
                        Wena3Vo2Sample gbSample = new Wena3Vo2Sample();
                        gbSample.setDeviceId(deviceId.longValue());
                        gbSample.setUserId(userId.longValue());
                        gbSample.setTimestamp(currentSampleDate.getTime());
                        gbSample.setDatapoint(currentDateDatapoint);
                        gbSample.setVo2(rawSample.value);
                        arrayList.add(gbSample);
                    }
                    currentDateDatapoint = 0;
                    currentSampleDate = rawSample.timestamp;
                    Wena3Vo2Sample gbSample2 = new Wena3Vo2Sample();
                    gbSample2.setDeviceId(deviceId.longValue());
                    gbSample2.setUserId(userId.longValue());
                    gbSample2.setTimestamp(currentSampleDate.getTime());
                    gbSample2.setDatapoint(currentDateDatapoint);
                    gbSample2.setVo2(rawSample.value);
                    arrayList.add(gbSample2);
                }
                sampleProvider.addSamples(arrayList);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording Vo2 samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
