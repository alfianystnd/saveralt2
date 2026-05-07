package id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.sony.wena3.SonyWena3EnergySampleProvider;
import id.icapps.savera.entities.Wena3EnergySample;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class EnergyPacketParser extends OneBytePerSamplePacketParser {
    private static final int ENERGY_PKT_MARKER = 5;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) EnergyPacketParser.class);

    public EnergyPacketParser() {
        super(5, OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.LinearSamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.SamplePacketParser, id.icapps.savera.service.devices.sony.wena3.protocol.logic.ActivityPacketParser
    public void finishReceiving(GBDevice device) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                SonyWena3EnergySampleProvider sampleProvider = new SonyWena3EnergySampleProvider(device, db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(device, db.getDaoSession()).getId();
                ArrayList arrayList = new ArrayList();
                int i = 0;
                Iterator it = this.accumulator.iterator();
                while (it.hasNext()) {
                    int rawSample = ((Integer) it.next()).intValue();
                    Date currentSampleDate = timestampOfSampleAtIndex(i);
                    Wena3EnergySample gbSample = new Wena3EnergySample();
                    gbSample.setDeviceId(deviceId.longValue());
                    gbSample.setUserId(userId.longValue());
                    gbSample.setTimestamp(currentSampleDate.getTime());
                    gbSample.setEnergy(rawSample);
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
            LOG.error("Error acquiring database for recording Energy samples", (Throwable) e);
        }
        super.finishReceiving(device);
    }
}
