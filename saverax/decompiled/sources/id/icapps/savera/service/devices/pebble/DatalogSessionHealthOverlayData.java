package id.icapps.savera.service.devices.pebble;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.PebbleHealthActivityOverlay;
import id.icapps.savera.entities.PebbleHealthActivityOverlayDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class DatalogSessionHealthOverlayData extends DatalogSessionPebbleHealth {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DatalogSessionHealthOverlayData.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    public DatalogSessionHealthOverlayData(byte id2, UUID uuid, int timestamp, int tag, byte item_type, short item_size, GBDevice device) {
        super(id2, uuid, timestamp, tag, item_type, item_size, device);
        this.taginfo = "(Health - overlay data " + tag + " )";
    }

    @Override // id.icapps.savera.service.devices.pebble.DatalogSession
    public GBDeviceEvent[] handleMessage(ByteBuffer datalogMessage, int length) {
        LOG.info("DATALOG " + this.taginfo + C2505GB.hexdump(datalogMessage.array(), datalogMessage.position(), length));
        if (!isPebbleHealthEnabled()) {
            return null;
        }
        int initialPosition = datalogMessage.position();
        if (length % this.itemSize != 0) {
            return null;
        }
        int recordCount = length / this.itemSize;
        OverlayRecord[] overlayRecords = new OverlayRecord[recordCount];
        byte[] tempRecord = new byte[this.itemSize];
        for (int recordIdx = 0; recordIdx < recordCount; recordIdx++) {
            int beginOfRecordPosition = (this.itemSize * recordIdx) + initialPosition;
            datalogMessage.position(beginOfRecordPosition);
            datalogMessage.get(tempRecord);
            overlayRecords[recordIdx] = new OverlayRecord(tempRecord);
        }
        store(overlayRecords);
        return new GBDeviceEvent[]{null};
    }

    private void store(OverlayRecord[] overlayRecords) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                Long userId = DBHelper.getUser(session).getId();
                Long deviceId = DBHelper.getDevice(getDevice(), session).getId();
                PebbleHealthActivityOverlayDao overlayDao = session.getPebbleHealthActivityOverlayDao();
                ArrayList arrayList = new ArrayList();
                int length = overlayRecords.length;
                int i = 0;
                while (i < length) {
                    OverlayRecord overlayRecord = overlayRecords[i];
                    arrayList.add(new PebbleHealthActivityOverlay(overlayRecord.timestampStart, overlayRecord.durationSeconds + overlayRecord.timestampStart, overlayRecord.type, deviceId.longValue(), userId.longValue(), overlayRecord.getRawData()));
                    i++;
                    session = session;
                }
                overlayDao.insertOrReplaceInTx(arrayList);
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
    public class OverlayRecord {
        int durationSeconds;
        byte[] knownVersions = {1, 3};
        int offsetUTC;
        byte[] rawData;
        int timestampStart;
        int type;
        short version;

        OverlayRecord(byte[] rawData) {
            this.rawData = rawData;
            ByteBuffer record = ByteBuffer.wrap(rawData);
            record.order(ByteOrder.LITTLE_ENDIAN);
            this.version = record.getShort();
            record.getShort();
            this.type = record.getShort();
            this.offsetUTC = record.getInt();
            this.timestampStart = record.getInt();
            this.durationSeconds = record.getInt();
        }

        byte[] getRawData() {
            if (DatalogSessionHealthOverlayData.this.storePebbleHealthRawRecord()) {
                return this.rawData;
            }
            return null;
        }
    }
}
