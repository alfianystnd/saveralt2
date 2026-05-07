package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.devices.pebble.PebbleHealthSampleProvider;
import id.icapps.savera.entities.PebbleHealthActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class DatalogSessionHealthSteps extends DatalogSessionPebbleHealth {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DatalogSessionHealthSteps.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSessionHealthSteps(byte id2, UUID uuid, int timestamp, int tag, byte item_type, short item_size, GBDevice device) {
        super(id2, uuid, timestamp, tag, item_type, item_size, device);
        this.taginfo = "(Health - steps)";
    }

    @Override // id.icapps.savera.service.devices.pebble.DatalogSession
    public GBDeviceEvent[] handleMessage(ByteBuffer datalogMessage, int length) {
        LOG.info("DATALOG " + this.taginfo + C2505GB.hexdump(datalogMessage.array(), datalogMessage.position(), length));
        GBDeviceEvent[] gBDeviceEventArr = null;
        if (!isPebbleHealthEnabled()) {
            return null;
        }
        int initialPosition = datalogMessage.position();
        if (length % this.itemSize != 0) {
            return null;
        }
        int packetCount = length / this.itemSize;
        int packetIdx = 0;
        while (packetIdx < packetCount) {
            int beginOfPacketPosition = (this.itemSize * packetIdx) + initialPosition;
            datalogMessage.position(beginOfPacketPosition);
            short recordVersion = datalogMessage.getShort();
            if (recordVersion != 5 && recordVersion != 6 && recordVersion != 7 && recordVersion != 12 && recordVersion != 13) {
                return gBDeviceEventArr;
            }
            int timestamp = datalogMessage.getInt();
            datalogMessage.get();
            int i = datalogMessage.get();
            int i2 = datalogMessage.get();
            int beginOfRecordPosition = datalogMessage.position();
            StepsRecord[] stepsRecords = new StepsRecord[i2];
            byte[] tempRecord = new byte[i];
            for (int recordIdx = 0; recordIdx < i2; recordIdx++) {
                datalogMessage.position(beginOfRecordPosition + (recordIdx * i));
                datalogMessage.get(tempRecord);
                stepsRecords[recordIdx] = new StepsRecord(timestamp, recordVersion, tempRecord);
                timestamp += 60;
            }
            store(stepsRecords);
            packetIdx++;
            gBDeviceEventArr = null;
        }
        return new GBDeviceEvent[]{null};
    }

    private void store(StepsRecord[] stepsRecords) {
        StepsRecord[] stepsRecordArr = stepsRecords;
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                PebbleHealthSampleProvider sampleProvider = new PebbleHealthSampleProvider(getDevice(), dbHandler.getDaoSession());
                PebbleHealthActivitySample[] samples = new PebbleHealthActivitySample[stepsRecordArr.length];
                Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId();
                int j = 0;
                while (j < stepsRecordArr.length) {
                    StepsRecord stepsRecord = stepsRecordArr[j];
                    samples[j] = new PebbleHealthActivitySample(stepsRecord.timestamp, deviceId.longValue(), userId.longValue(), stepsRecord.getRawData(), stepsRecord.intensity, stepsRecord.steps, stepsRecord.heart_rate);
                    samples[j].setProvider(sampleProvider);
                    j++;
                    stepsRecordArr = stepsRecords;
                }
                sampleProvider.addGBActivitySamples(samples);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            LOG.debug(ex.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes8.dex */
    public class StepsRecord {
        int heart_rate;
        int intensity;
        byte[] knownVersions = {5, 6, 7, 12, 13};
        int light_intensity;
        int orientation;
        byte[] rawData;
        int steps;
        int timestamp;
        short version;

        StepsRecord(int timestamp, short version, byte[] rawData) {
            this.timestamp = timestamp;
            this.rawData = rawData;
            ByteBuffer record = ByteBuffer.wrap(rawData);
            record.order(ByteOrder.LITTLE_ENDIAN);
            this.version = version;
            this.steps = record.get() & 255;
            this.orientation = record.get() & 255;
            this.intensity = record.getShort() & 65535;
            this.light_intensity = record.get() & 255;
            if (version >= 7) {
                record.getInt();
                record.getShort();
                record.get();
                this.heart_rate = record.get() & 255;
            }
        }

        byte[] getRawData() {
            if (DatalogSessionHealthSteps.this.storePebbleHealthRawRecord()) {
                return this.rawData;
            }
            return null;
        }
    }
}
