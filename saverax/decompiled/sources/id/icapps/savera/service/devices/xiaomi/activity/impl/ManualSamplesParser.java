package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.xiaomi.XiaomiManualSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XiaomiManualSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class ManualSamplesParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ManualSamplesParser.class);

    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    public boolean parse(XiaomiSupport support, XiaomiActivityFileId fileId, byte[] bytes) {
        int value;
        if (fileId.getVersion() != 2) {
            LOG.warn("Unknown manual samples version {}", Integer.valueOf(fileId.getVersion()));
            return false;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        buf.limit(buf.limit() - 4);
        buf.get(new byte[7]);
        byte fileIdPadding = buf.get();
        if (fileIdPadding != 0) {
            LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", Byte.valueOf(fileIdPadding));
        }
        ArrayList<XiaomiManualSample> arrayList = new ArrayList();
        while (buf.position() < buf.limit()) {
            int timestamp = buf.getInt();
            int type = buf.get() & 255;
            switch (type) {
                case 17:
                case 18:
                case 19:
                    int value2 = buf.get();
                    value = value2 & 255;
                    break;
                case 68:
                    value = buf.getInt();
                    break;
                default:
                    LOG.warn("Unknown sample type {}", Integer.valueOf(type));
                    return false;
            }
            if (value != 0) {
                LOG.debug("Got manual sample: ts={} type={} value={}", Integer.valueOf(timestamp), Integer.valueOf(type), Integer.valueOf(value));
                XiaomiManualSample sample = new XiaomiManualSample();
                sample.setTimestamp(timestamp * 1000);
                sample.setType(Integer.valueOf(type));
                sample.setValue(Integer.valueOf(value));
                arrayList.add(sample);
            }
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                GBDevice gbDevice = support.getDevice();
                Device device = DBHelper.getDevice(gbDevice, session);
                User user = DBHelper.getUser(session);
                for (XiaomiManualSample sample2 : arrayList) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                }
                XiaomiManualSampleProvider sampleProvider = new XiaomiManualSampleProvider(gbDevice, session);
                sampleProvider.addSamples(arrayList);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(support.getContext(), "Error saving manual samples", 1, 3);
            LOG.error("Error saving manual samples", (Throwable) e);
            return false;
        }
    }
}
