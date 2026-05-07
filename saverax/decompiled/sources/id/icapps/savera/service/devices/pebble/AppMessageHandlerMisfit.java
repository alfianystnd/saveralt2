package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.devices.pebble.PebbleMisfitSampleProvider;
import id.icapps.savera.entities.PebbleMisfitSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.SimpleTimeZone;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes8.dex */
public class AppMessageHandlerMisfit extends AppMessageHandler {
    private static final int KEY_INCOMING_DATA = 7;
    private static final int KEY_INCOMING_DATA_BEGIN = 6;
    private static final int KEY_INCOMING_DATA_END = 8;
    private static final int KEY_SLEEPGOAL = 1;
    private static final int KEY_SLEEP_PROGRESS = 3;
    private static final int KEY_STEP_ROGRESS = 2;
    private static final int KEY_SYNC = 5;
    private static final int KEY_SYNC_RESULT = 9;
    private static final int KEY_VERSION = 4;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppMessageHandlerMisfit.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerMisfit(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public boolean isEnabled() {
        return this.devicePrefs.getBoolean("pebble_sync_misfit", true);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] handleMessage(ArrayList<Pair<Integer, Object>> pairs) {
        Iterator<Pair<Integer, Object>> it;
        GBDevice device;
        Throwable th;
        GBDevice device2 = getDevice();
        Iterator<Pair<Integer, Object>> it2 = pairs.iterator();
        while (it2.hasNext()) {
            Pair<Integer, Object> pair = it2.next();
            switch (((Integer) pair.first).intValue()) {
                case 6:
                    it = it2;
                    device = device2;
                    LOG.info("incoming data start");
                    break;
                case 7:
                    byte[] data = (byte[]) pair.second;
                    ByteBuffer buf = ByteBuffer.wrap(data);
                    buf.order(ByteOrder.LITTLE_ENDIAN);
                    int timestamp = buf.getInt();
                    buf.getInt();
                    int samples = (data.length - 8) / 2;
                    if (samples <= 0) {
                        it = it2;
                        device = device2;
                        break;
                    } else {
                        if (this.mPebbleProtocol.mFwMajor < 3) {
                            timestamp -= SimpleTimeZone.getDefault().getOffset(timestamp * 1000) / 1000;
                        }
                        Date startDate = new Date(timestamp * 1000);
                        Date endDate = new Date(((samples * 60) + timestamp) * 1000);
                        LOG.info("got data from " + startDate + " to " + endDate);
                        int totalSteps = 0;
                        PebbleMisfitSample[] misfitSamples = new PebbleMisfitSample[samples];
                        try {
                            DBHandler db = GBApplication.acquireDB();
                            try {
                                PebbleMisfitSampleProvider sampleProvider = new PebbleMisfitSampleProvider(device2, db.getDaoSession());
                                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                                it = it2;
                                device = device2;
                                try {
                                    Long deviceId = DBHelper.getDevice(getDevice(), db.getDaoSession()).getId();
                                    int i = 0;
                                    while (i < samples) {
                                        short sample = buf.getShort();
                                        misfitSamples[i] = new PebbleMisfitSample(timestamp + (i * 60), deviceId.longValue(), userId.longValue(), sample & 65535);
                                        Long deviceId2 = deviceId;
                                        misfitSamples[i].setProvider(sampleProvider);
                                        int steps = misfitSamples[i].getSteps();
                                        totalSteps += steps;
                                        byte[] data2 = data;
                                        try {
                                            ByteBuffer buf2 = buf;
                                            try {
                                                int timestamp2 = timestamp;
                                                try {
                                                    LOG.info("got steps for sample " + i + " : " + steps + "(" + Integer.toHexString(sample & 65535) + ")");
                                                    i++;
                                                    deviceId = deviceId2;
                                                    data = data2;
                                                    buf = buf2;
                                                    timestamp = timestamp2;
                                                } catch (Throwable th2) {
                                                    th = th2;
                                                    if (db == null) {
                                                        throw th;
                                                    }
                                                    try {
                                                        db.close();
                                                        throw th;
                                                    } catch (Throwable th3) {
                                                        th.addSuppressed(th3);
                                                        throw th;
                                                    }
                                                }
                                            } catch (Throwable th4) {
                                                th = th4;
                                            }
                                        } catch (Throwable th5) {
                                            th = th5;
                                        }
                                    }
                                    LOG.info("total steps for above period: " + totalSteps);
                                    sampleProvider.addGBActivitySamples(misfitSamples);
                                    if (db == null) {
                                        break;
                                    } else {
                                        try {
                                            db.close();
                                            break;
                                        } catch (Exception e) {
                                            e = e;
                                            LOG.error("Error acquiring database", (Throwable) e);
                                            return null;
                                        }
                                    }
                                } catch (Throwable th6) {
                                    th = th6;
                                }
                            } catch (Throwable th7) {
                                th = th7;
                            }
                        } catch (Exception e2) {
                            e = e2;
                        }
                    }
                case 8:
                    C2505GB.signalActivityDataFinish(getDevice());
                    LOG.info("incoming data end");
                    it = it2;
                    device = device2;
                    break;
                default:
                    it = it2;
                    device = device2;
                    LOG.info("unhandled key: " + pair.first);
                    break;
            }
            it2 = it;
            device2 = device;
        }
        GBDeviceEventSendBytes sendBytesAck = new GBDeviceEventSendBytes();
        sendBytesAck.encodedBytes = this.mPebbleProtocol.encodeApplicationMessageAck(this.mUUID, this.mPebbleProtocol.last_id);
        return new GBDeviceEvent[]{sendBytesAck};
    }
}
