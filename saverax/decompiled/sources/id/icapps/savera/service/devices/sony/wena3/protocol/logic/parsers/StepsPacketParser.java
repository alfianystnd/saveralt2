package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleCombiner;
import id.icapps.savera.devices.sony.wena3.SonyWena3ActivitySampleProvider;
import id.icapps.savera.devices.sony.wena3.SonyWena3BehaviorSampleProvider;
import id.icapps.savera.devices.sony.wena3.SonyWena3HeartRateSampleProvider;
import id.icapps.savera.entities.Wena3ActivitySample;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class StepsPacketParser extends OneBytePerSamplePacketParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) StepsPacketParser.class);
    private static final int STEPS_PKT_MARKER = 0;

    public StepsPacketParser() {
        super(0, OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3ActivitySampleProvider sampleProvider = new SonyWena3ActivitySampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                List<Wena3ActivitySample> samples = new ArrayList<>();
                Date currentSampleDate = this.startDate;
                int i = 0;
                Iterator it = this.accumulator.iterator();
                while (it.hasNext()) {
                    int rawSample = ((Integer) it.next()).intValue();
                    Wena3ActivitySample gbSample = new Wena3ActivitySample();
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setTimestamp((int) (currentSampleDate.getTime() / 1000));
                    gbSample.setSteps(rawSample);
                    samples.add(gbSample);
                    i++;
                    currentSampleDate = timestampOfSampleAtIndex(i);
                }
                sampleProvider.addGBActivitySamples((Wena3ActivitySample[]) samples.toArray(new Wena3ActivitySample[samples.size()]));
                SonyWena3ActivitySampleCombiner combiner = new SonyWena3ActivitySampleCombiner(sampleProvider);
                SonyWena3BehaviorSampleProvider behaviorSampleProvider = new SonyWena3BehaviorSampleProvider(device, db.getDaoSession());
                combiner.overlayBehaviorStartingAt(this.startDate, behaviorSampleProvider);
                SonyWena3HeartRateSampleProvider heartRateSampleProvider = new SonyWena3HeartRateSampleProvider(device, db.getDaoSession());
                combiner.overlayHeartRateStartingAt(this.startDate, heartRateSampleProvider);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording steps samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
