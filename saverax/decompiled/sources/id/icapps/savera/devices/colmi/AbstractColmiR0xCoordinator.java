package id.icapps.savera.devices.colmi;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsScreen;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiActivitySampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiHrvSummarySampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiHrvValueSampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiSpo2SampleProvider;
import id.icapps.savera.devices.colmi.samples.ColmiStressSampleProvider;
import id.icapps.savera.entities.ColmiActivitySampleDao;
import id.icapps.savera.entities.ColmiHeartRateSampleDao;
import id.icapps.savera.entities.ColmiHrvSummarySampleDao;
import id.icapps.savera.entities.ColmiHrvValueSampleDao;
import id.icapps.savera.entities.ColmiSleepSessionSampleDao;
import id.icapps.savera.entities.ColmiSleepStageSampleDao;
import id.icapps.savera.entities.ColmiSpo2SampleDao;
import id.icapps.savera.entities.ColmiStressSampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.HrvSummarySample;
import id.icapps.savera.model.HrvValueSample;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.colmi.ColmiR0xDeviceSupport;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public abstract class AbstractColmiR0xCoordinator extends AbstractBLEDeviceCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractColmiR0xCoordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, final DaoSession session) throws GBException {
        Long deviceId = device.getId();
        Map<AbstractDao<?, ?>, Property> daoMap = new HashMap<AbstractDao<?, ?>, Property>() { // from class: id.icapps.savera.devices.colmi.AbstractColmiR0xCoordinator.1
            {
                put(session.getColmiActivitySampleDao(), ColmiActivitySampleDao.Properties.DeviceId);
                put(session.getColmiHeartRateSampleDao(), ColmiHeartRateSampleDao.Properties.DeviceId);
                put(session.getColmiSpo2SampleDao(), ColmiSpo2SampleDao.Properties.DeviceId);
                put(session.getColmiStressSampleDao(), ColmiStressSampleDao.Properties.DeviceId);
                put(session.getColmiSleepSessionSampleDao(), ColmiSleepSessionSampleDao.Properties.DeviceId);
                put(session.getColmiSleepStageSampleDao(), ColmiSleepStageSampleDao.Properties.DeviceId);
                put(session.getColmiHrvSummarySampleDao(), ColmiHrvSummarySampleDao.Properties.DeviceId);
                put(session.getColmiHrvValueSampleDao(), ColmiHrvValueSampleDao.Properties.DeviceId);
            }
        };
        for (Map.Entry<AbstractDao<?, ?>, Property> e : daoMap.entrySet()) {
            e.getKey().queryBuilder().where(e.getValue().m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        }
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Colmi";
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return ColmiR0xDeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_smartring;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_smartring_disabled;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 0;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPowerOff() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFindDevice() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracking() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityDataFetching() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStressMeasurement() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpo2(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateStats() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsManualHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRemSleep() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAwakeSleep() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHrvMeasurement() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<? extends ActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return new ColmiActivitySampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends Spo2Sample> getSpo2SampleProvider(GBDevice device, DaoSession session) {
        return new ColmiSpo2SampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends StressSample> getStressSampleProvider(GBDevice device, DaoSession session) {
        return new ColmiStressSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HrvSummarySample> getHrvSummarySampleProvider(GBDevice device, DaoSession session) {
        return new ColmiHrvSummarySampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HrvValueSample> getHrvValueSampleProvider(GBDevice device, DaoSession session) {
        return new ColmiHrvValueSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public List<HeartRateCapability.MeasurementInterval> getHeartRateMeasurementIntervals() {
        return Arrays.asList(HeartRateCapability.MeasurementInterval.OFF, HeartRateCapability.MeasurementInterval.MINUTES_5, HeartRateCapability.MeasurementInterval.MINUTES_10, HeartRateCapability.MeasurementInterval.MINUTES_15, HeartRateCapability.MeasurementInterval.MINUTES_30, HeartRateCapability.MeasurementInterval.MINUTES_45, HeartRateCapability.MeasurementInterval.HOUR_1);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getStressRanges() {
        return new int[]{1, 30, 60, 80};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        DeviceSpecificSettings deviceSpecificSettings = new DeviceSpecificSettings();
        List<Integer> health = deviceSpecificSettings.addRootScreen(DeviceSpecificSettingsScreen.HEALTH);
        health.add(Integer.valueOf(C1661R.xml.devicesettings_colmi_r0x));
        return deviceSpecificSettings;
    }
}
