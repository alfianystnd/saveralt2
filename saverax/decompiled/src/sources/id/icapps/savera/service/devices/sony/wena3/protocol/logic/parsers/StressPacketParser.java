package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3StressSampleProvider;
import id.icapps.savera.entities.Wena3StressSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.StressSample;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class StressPacketParser extends OneBytePerSamplePacketParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) StressPacketParser.class);
    private static final int STRESS_PKT_MARKER = 4;

    public StressPacketParser() {
        super(4, OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser
    public Integer takeSampleFromBuffer(ByteBuffer buffer) {
        return Integer.valueOf(buffer.get());
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3StressSampleProvider sampleProvider = new SonyWena3StressSampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                ArrayList arrayList = new ArrayList();
                Date currentSampleDate = this.startDate;
                int i = 0;
                Iterator it = this.accumulator.iterator();
                while (it.hasNext()) {
                    int rawSample = ((Integer) it.next()).intValue();
                    if (rawSample >= -100 && rawSample <= 100) {
                        Wena3StressSample gbSample = new Wena3StressSample();
                        gbSample.setDeviceId(deviceId.longValue());
                        gbSample.setUserId(userId.longValue());
                        gbSample.setTimestamp(currentSampleDate.getTime());
                        gbSample.setStress(rawSample);
                        gbSample.setTypeNum(StressSample.Type.AUTOMATIC.getNum());
                        arrayList.add(gbSample);
                    } else {
                        LOG.debug("Discard stress value as out of range: " + rawSample);
                    }
                    i++;
                    currentSampleDate = timestampOfSampleAtIndex(i);
                }
                sampleProvider.addSamples(arrayList);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error acquiring database for recording stress samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
