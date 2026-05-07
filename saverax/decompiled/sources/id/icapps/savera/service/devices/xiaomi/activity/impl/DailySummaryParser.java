package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.xiaomi.XiaomiDailySummarySampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.XiaomiDailySummarySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class DailySummaryParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DailySummaryParser.class);

    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    public boolean parse(XiaomiSupport support, XiaomiActivityFileId fileId, byte[] bytes) {
        DBHandler handler;
        Throwable th;
        int version = fileId.getVersion();
        switch (version) {
            case 5:
                ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
                buf.get(new byte[7]);
                byte fileIdPadding = buf.get();
                if (fileIdPadding != 0) {
                    LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", Byte.valueOf(fileIdPadding));
                }
                byte[] header = new byte[4];
                buf.get(header);
                LOG.debug("Header: {}", C2505GB.hexdump(header));
                XiaomiDailySummarySample sample = new XiaomiDailySummarySample();
                sample.setTimestamp(fileId.getTimestamp().getTime());
                sample.setTimezone(Integer.valueOf(fileId.getTimezone()));
                sample.setSteps(Integer.valueOf(buf.getInt()));
                int i = buf.get() & 255;
                int i2 = buf.get() & 255;
                int i3 = buf.get() & 255;
                sample.setHrResting(Integer.valueOf(buf.get() & 255));
                sample.setHrMax(Integer.valueOf(buf.get() & 255));
                sample.setHrMaxTs(Integer.valueOf(buf.getInt()));
                sample.setHrMin(Integer.valueOf(buf.get() & 255));
                sample.setHrMinTs(Integer.valueOf(buf.getInt()));
                sample.setHrAvg(Integer.valueOf(buf.get() & 255));
                sample.setStressAvg(Integer.valueOf(buf.get() & 255));
                sample.setStressMax(Integer.valueOf(buf.get() & 255));
                sample.setStressMin(Integer.valueOf(buf.get() & 255));
                byte[] standingArr = new byte[3];
                buf.get(standingArr);
                int standing = 16777215 & (standingArr[0] | (standingArr[1] << 8) | (standingArr[2] << 16));
                sample.setStanding(Integer.valueOf(standing));
                sample.setCalories(Integer.valueOf(buf.getShort()));
                int i4 = buf.get() & 255;
                int i5 = buf.get() & 255;
                int i6 = buf.get() & 255;
                sample.setSpo2Max(Integer.valueOf(buf.get() & 255));
                sample.setSpo2MaxTs(Integer.valueOf(buf.getInt()));
                sample.setSpo2Min(Integer.valueOf(buf.get() & 255));
                sample.setSpo2MinTs(Integer.valueOf(buf.getInt()));
                sample.setSpo2Avg(Integer.valueOf(buf.get() & 255));
                sample.setTrainingLoadDay(Integer.valueOf(buf.getShort()));
                sample.setTrainingLoadWeek(Integer.valueOf(buf.getShort()));
                sample.setTrainingLoadLevel(Integer.valueOf(buf.get() & 255));
                sample.setVitalityIncreaseLight(Integer.valueOf(buf.get() & 255));
                sample.setVitalityIncreaseModerate(Integer.valueOf(buf.get() & 255));
                sample.setVitalityIncreaseHigh(Integer.valueOf(buf.get() & 255));
                sample.setVitalityCurrent(Integer.valueOf(buf.getShort()));
                LOG.debug("Persisting 1 daily summary sample");
                try {
                    handler = GBApplication.acquireDB();
                } catch (Exception e) {
                    e = e;
                }
                try {
                    try {
                        DaoSession session = handler.getDaoSession();
                        GBDevice device = support.getDevice();
                        try {
                            sample.setDevice(DBHelper.getDevice(device, session));
                            sample.setUser(DBHelper.getUser(session));
                            XiaomiDailySummarySampleProvider sampleProvider = new XiaomiDailySummarySampleProvider(device, session);
                            sampleProvider.addSample((XiaomiDailySummarySampleProvider) sample);
                            if (handler != null) {
                                handler.close();
                                return true;
                            }
                            return true;
                        } catch (Throwable th2) {
                            th = th2;
                            if (handler == null) {
                                throw th;
                            }
                            try {
                                handler.close();
                                throw th;
                            } catch (Throwable th3) {
                                th.addSuppressed(th3);
                                throw th;
                            }
                        }
                    } catch (Throwable th4) {
                        th = th4;
                    }
                } catch (Exception e2) {
                    e = e2;
                    C2505GB.toast(support.getContext(), "Error saving daily summary", 1, 3);
                    LOG.error("Error saving daily summary", (Throwable) e);
                    return false;
                }
            default:
                LOG.warn("Unable to parse daily summary version {}", Integer.valueOf(fileId.getVersion()));
                return false;
        }
    }
}
