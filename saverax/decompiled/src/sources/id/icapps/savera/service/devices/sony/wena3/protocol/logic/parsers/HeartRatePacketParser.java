package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleCombiner;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleProvider;
import id.icapps.savera.devices.sony.wena3.SonyWena3HeartRateSampleProvider;
import id.icapps.savera.entities.Wena3HeartRateSample;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class HeartRatePacketParser extends OneBytePerSamplePacketParser {
    private static final int HEART_PKT_MARKER = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HeartRatePacketParser.class);

    public HeartRatePacketParser() {
        super(1, OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3HeartRateSampleProvider sampleProvider = new SonyWena3HeartRateSampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                ArrayList arrayList = new ArrayList();
                Date currentSampleDate = this.startDate;
                int i = 0;
                Iterator it = this.accumulator.iterator();
                while (it.hasNext()) {
                    int rawSample = ((Integer) it.next()).intValue();
                    Wena3HeartRateSample gbSample = new Wena3HeartRateSample();
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setTimestamp(currentSampleDate.getTime());
                    gbSample.setHeartRate(rawSample);
                    arrayList.add(gbSample);
                    i++;
                    currentSampleDate = timestampOfSampleAtIndex(i);
                }
                sampleProvider.addSamples(arrayList);
                if (!this.accumulator.isEmpty()) {
                    SonyWena3ActivitySampleProvider activitySampleProvider = new SonyWena3ActivitySampleProvider(device, db.getDaoSession());
                    SonyWena3ActivitySampleCombiner combiner = new SonyWena3ActivitySampleCombiner(activitySampleProvider);
                    combiner.overlayHeartRateStartingAt(this.startDate, sampleProvider);
                }
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording heart rate samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
