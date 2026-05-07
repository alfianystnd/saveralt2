package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.xiaomi.XiaomiSleepStageSampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiSleepTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XiaomiSleepStageSample;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class SleepStagesParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SleepStagesParser.class);

    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    public boolean parse(XiaomiSupport support, XiaomiActivityFileId fileId, byte[] bytes) {
        Exception exc;
        if (fileId.getVersion() != 2) {
            LOG.warn("Unknown sleep stages version {}", Integer.valueOf(fileId.getVersion()));
            return false;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        buf.get(new byte[7]);
        byte fileIdPadding = buf.get();
        if (fileIdPadding != 0) {
            LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", Byte.valueOf(fileIdPadding));
        }
        byte[] unk1 = new byte[7];
        buf.get(unk1);
        short sleepDuration = buf.getShort();
        int bedTime = buf.getInt();
        int wakeupTime = buf.getInt();
        byte[] unk2 = new byte[3];
        buf.get(unk2);
        short deepSleepDuration = buf.getShort();
        short lightSleepDuration = buf.getShort();
        short REMDuration = buf.getShort();
        short wakeDuration = buf.getShort();
        LOG.debug("Sleep stages sample: bedTime: {}, wakeupTime: {}, sleepDuration: {}", Integer.valueOf(bedTime), Integer.valueOf(wakeupTime), Short.valueOf(sleepDuration));
        if (bedTime != 0 && wakeupTime != 0) {
            if (sleepDuration != 0) {
                XiaomiSleepTimeSample sample = new XiaomiSleepTimeSample();
                sample.setTimestamp(bedTime * 1000);
                sample.setWakeupTime(Long.valueOf(wakeupTime * 1000));
                sample.setIsAwake(false);
                sample.setTotalDuration(Integer.valueOf(sleepDuration));
                sample.setDeepSleepDuration(Integer.valueOf(deepSleepDuration));
                sample.setLightSleepDuration(Integer.valueOf(lightSleepDuration));
                sample.setRemSleepDuration(Integer.valueOf(REMDuration));
                sample.setAwakeDuration(Integer.valueOf(wakeDuration));
                ArrayList<XiaomiSleepStageSample> arrayList = new ArrayList();
                buf.get();
                while (buf.position() < buf.limit()) {
                    int time = buf.getInt();
                    int sleepPhase = buf.get() & 255;
                    XiaomiSleepStageSample stageSample = new XiaomiSleepStageSample();
                    stageSample.setTimestamp(time * 1000);
                    stageSample.setStage(Integer.valueOf(sleepPhase));
                    arrayList.add(stageSample);
                    buf = buf;
                    fileIdPadding = fileIdPadding;
                }
                try {
                    DBHandler handler = GBApplication.acquireDB();
                    try {
                        try {
                            DaoSession session = handler.getDaoSession();
                            GBDevice gbDevice = support.getDevice();
                            sample.setDevice(DBHelper.getDevice(gbDevice, session));
                            sample.setUser(DBHelper.getUser(session));
                            XiaomiSleepTimeSampleProvider sampleProvider = new XiaomiSleepTimeSampleProvider(gbDevice, session);
                            try {
                                try {
                                    List<XiaomiSleepTimeSample> existingSamples = sampleProvider.getAllSamples(sample.getTimestamp(), sample.getTimestamp());
                                    if (!existingSamples.isEmpty()) {
                                        XiaomiSleepTimeSample existingSample = existingSamples.get(0);
                                        if (existingSample.getWakeupTime().longValue() > sample.getWakeupTime().longValue()) {
                                            LOG.warn("Ignoring sleep sample - existing sample is more recent ({})", existingSample.getWakeupTime());
                                            if (handler != null) {
                                                handler.close();
                                                return true;
                                            }
                                            return true;
                                        }
                                    }
                                    sampleProvider.addSample((XiaomiSleepTimeSampleProvider) sample);
                                    if (handler != null) {
                                        handler.close();
                                    }
                                    try {
                                        DBHandler handler2 = GBApplication.acquireDB();
                                        try {
                                            DaoSession session2 = handler2.getDaoSession();
                                            GBDevice gbDevice2 = support.getDevice();
                                            Device device = DBHelper.getDevice(gbDevice2, session2);
                                            User user = DBHelper.getUser(session2);
                                            XiaomiSleepStageSampleProvider sampleProvider2 = new XiaomiSleepStageSampleProvider(gbDevice2, session2);
                                            for (XiaomiSleepStageSample stageSample2 : arrayList) {
                                                stageSample2.setDevice(device);
                                                stageSample2.setUser(user);
                                            }
                                            sampleProvider2.addSamples(arrayList);
                                            if (handler2 != null) {
                                                handler2.close();
                                                return true;
                                            }
                                            return true;
                                        } finally {
                                        }
                                    } catch (Exception e) {
                                        C2505GB.toast(support.getContext(), "Error saving sleep stage samples", 1, 3);
                                        LOG.error("Error saving sleep stage samples", (Throwable) e);
                                        return false;
                                    }
                                } catch (Throwable e2) {
                                    exc = e2;
                                    if (handler == null) {
                                        throw exc;
                                    }
                                    try {
                                        handler.close();
                                        throw exc;
                                    } catch (Throwable th) {
                                        exc.addSuppressed(th);
                                        throw exc;
                                    }
                                }
                            } catch (Throwable th2) {
                                exc = th2;
                            }
                        } catch (Exception e3) {
                            e = e3;
                            C2505GB.toast(support.getContext(), "Error saving sleep sample", 1, 3);
                            LOG.error("Error saving sleep sample", (Throwable) e);
                            return false;
                        }
                    } catch (Throwable th3) {
                        exc = th3;
                    }
                } catch (Exception e4) {
                    e = e4;
                }
            }
        }
        LOG.warn("Ignoring sleep stages sample with no data");
        return true;
    }
}
