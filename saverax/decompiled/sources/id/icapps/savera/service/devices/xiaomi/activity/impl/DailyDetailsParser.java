package id.icapps.savera.service.devices.xiaomi.activity.impl;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XiaomiActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class DailyDetailsParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DailyDetailsParser.class);

    @Override // id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser
    public boolean parse(XiaomiSupport support, XiaomiActivityFileId fileId, byte[] bytes) {
        int headerSize;
        int stress;
        int version = fileId.getVersion();
        switch (version) {
            case 1:
            case 2:
                headerSize = 4;
                break;
            case 3:
                headerSize = 5;
                break;
            case 4:
                headerSize = 6;
                break;
            default:
                LOG.warn("Unable to parse daily details version {}", Integer.valueOf(fileId.getVersion()));
                return false;
        }
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        buf.limit(buf.limit() - 4);
        buf.get(new byte[7]);
        byte fileIdPadding = buf.get();
        if (fileIdPadding != 0) {
            LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", Byte.valueOf(fileIdPadding));
        }
        byte[] header = new byte[headerSize];
        buf.get(header);
        LOG.debug("Daily Details Header: {}", C2505GB.hexdump(header));
        XiaomiComplexActivityParser complexParser = new XiaomiComplexActivityParser(header, buf);
        Calendar timestamp = Calendar.getInstance();
        timestamp.setTime(fileId.getTimestamp());
        List<XiaomiActivitySample> samples = new ArrayList<>();
        while (buf.position() < buf.limit()) {
            complexParser.reset();
            XiaomiActivitySample sample = new XiaomiActivitySample();
            sample.setTimestamp((int) (timestamp.getTimeInMillis() / 1000));
            int includeExtraEntry = 0;
            if (complexParser.nextGroup(16)) {
                if (complexParser.hasSecond()) {
                    includeExtraEntry = complexParser.get(1, 1);
                }
                if (complexParser.hasThird()) {
                    sample.setSteps(complexParser.get(2, 14));
                }
            }
            if (complexParser.nextGroup(8) && complexParser.hasSecond()) {
                complexParser.get(2, 6);
            }
            complexParser.nextGroup(8);
            complexParser.nextGroup(16);
            if (complexParser.nextGroup(8) && complexParser.hasFirst()) {
                sample.setHeartRate(complexParser.get(0, 8));
            }
            if (complexParser.nextGroup(8)) {
                complexParser.hasFirst();
            }
            complexParser.nextGroup(16);
            if (version >= 3) {
                if (complexParser.nextGroup(8) && complexParser.hasFirst()) {
                    sample.setSpo2(Integer.valueOf(complexParser.get(0, 8)));
                }
                if (complexParser.nextGroup(8) && complexParser.hasFirst() && (stress = complexParser.get(0, 8)) != 255) {
                    sample.setStress(Integer.valueOf(stress));
                }
            }
            if (includeExtraEntry == 1) {
                complexParser.nextGroup(8);
            }
            if (version >= 4) {
                complexParser.nextGroup(16);
                complexParser.nextGroup(16);
            }
            samples.add(sample);
            timestamp.add(12, 1);
        }
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                GBDevice gbDevice = support.getDevice();
                DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
                SampleProvider<? extends ActivitySample> sampleProvider = coordinator.getSampleProvider(gbDevice, session);
                Device device = DBHelper.getDevice(gbDevice, session);
                User user = DBHelper.getUser(session);
                for (XiaomiActivitySample sample2 : samples) {
                    sample2.setDevice(device);
                    User user2 = user;
                    sample2.setUser(user2);
                    sample2.setProvider(sampleProvider);
                    user = user2;
                }
                sampleProvider.addGBActivitySamples((XiaomiActivitySample[]) samples.toArray(new XiaomiActivitySample[0]));
                if (handler != null) {
                    handler.close();
                    return true;
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(support.getContext(), "Error saving activity samples", 1, 3);
            LOG.error("Error saving activity samples", (Throwable) e);
            return false;
        }
    }
}
