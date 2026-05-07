package id.icapps.savera.service.devices.huami.operations.fetch;

import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiExtendedActivitySample;
import id.icapps.savera.entities.MiBandActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchActivityOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchActivityOperation.class);
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ROOT);
    private final int sampleSize;

    public FetchActivityOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.ACTIVITY);
        this.sampleSize = support.getActivitySampleSize();
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_activity_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        MiBandActivitySample sample;
        if (bytes.length % this.sampleSize != 0) {
            C2505GB.toast(getContext(), "Unexpected " + getName() + " array size: " + bytes.length, 1, 3);
            return false;
        }
        List<MiBandActivitySample> samples = new ArrayList<>(1440);
        int i = 0;
        while (i < bytes.length) {
            switch (this.sampleSize) {
                case 4:
                    sample = createSample(bytes, i);
                    break;
                case 8:
                    sample = createExtendedSample(bytes, i);
                    break;
                default:
                    throw new IllegalStateException("Unsupported sample size " + this.sampleSize);
            }
            samples.add(sample);
            i += this.sampleSize;
        }
        if (samples.isEmpty()) {
            LOG.info("No samples to save");
            return true;
        }
        LOG.info("Saving {} samples", Integer.valueOf(samples.size()));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                DeviceCoordinator coordinator = getDevice().getDeviceCoordinator();
                SampleProvider sampleProvider = coordinator.getSampleProvider(getDevice(), session);
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                for (MiBandActivitySample sample2 : samples) {
                    sample2.setDevice(device);
                    sample2.setUser(user);
                    sample2.setTimestamp((int) (timestamp.getTimeInMillis() / 1000));
                    sample2.setProvider(sampleProvider);
                    timestamp.add(12, 1);
                }
                sampleProvider.addGBActivitySamples((AbstractActivitySample[]) samples.toArray(new MiBandActivitySample[0]));
                timestamp.add(12, -1);
                LOG.info("Huami activity data: last sample timestamp: {}", DateTimeUtils.formatDateTime(timestamp.getTime()));
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(getContext(), "Error saving activity samples", 1, 3);
            LOG.error("Error saving activity samples", (Throwable) ex);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected boolean validChecksum(int crc32) {
        LOG.warn("Checksum not implemented for activity data, assuming it's valid");
        return true;
    }

    private MiBandActivitySample createSample(byte[] value, int i) {
        MiBandActivitySample sample = new MiBandActivitySample();
        sample.setRawKind(value[i] & 255);
        sample.setRawIntensity(value[i + 1] & 255);
        sample.setSteps(value[i + 2] & 255);
        sample.setHeartRate(value[i + 3] & 255);
        return sample;
    }

    private MiBandActivitySample createExtendedSample(byte[] value, int i) {
        HuamiExtendedActivitySample huamiExtendedActivitySample = new HuamiExtendedActivitySample();
        huamiExtendedActivitySample.setRawKind(value[i] & 255);
        huamiExtendedActivitySample.setRawIntensity(value[i + 1] & 255);
        huamiExtendedActivitySample.setSteps(value[i + 2] & 255);
        huamiExtendedActivitySample.setHeartRate(value[i + 3] & 255);
        huamiExtendedActivitySample.setUnknown1(Integer.valueOf(value[i + 4] & 255));
        huamiExtendedActivitySample.setSleep(Integer.valueOf(value[i + 5] & 255));
        huamiExtendedActivitySample.setDeepSleep(Integer.valueOf(value[i + 6] & 255));
        huamiExtendedActivitySample.setRemSleep(Integer.valueOf(value[i + 7] & 255));
        return huamiExtendedActivitySample;
    }

    public static String sampleToString(MiBandActivitySample sample) {
        StringBuilder builder = new StringBuilder(SyslogConstants.LOG_LOCAL4);
        builder.append(sample.getClass().getSimpleName());
        builder.append("{");
        builder.append(sdf.format(new Date(sample.getTimestamp() * 1000)));
        builder.append(",rawKind=").append(sample.getRawKind());
        builder.append(",rawIntensity=").append(sample.getRawIntensity());
        builder.append(",steps=").append(sample.getSteps());
        builder.append(",heartRate=").append(sample.getHeartRate());
        if (sample instanceof HuamiExtendedActivitySample) {
            HuamiExtendedActivitySample huamiExtendedSample = (HuamiExtendedActivitySample) sample;
            builder.append(",unknown1=").append(huamiExtendedSample.getUnknown1());
            builder.append(",sleep=").append(huamiExtendedSample.getSleep());
            builder.append(",deepSleep=").append(huamiExtendedSample.getDeepSleep());
            builder.append(",remSleep=").append(huamiExtendedSample.getRemSleep());
        }
        builder.append("}");
        return builder.toString();
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastSyncTimeMillis";
    }
}
