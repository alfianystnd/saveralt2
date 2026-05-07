package id.icapps.savera.devices;

import android.app.Activity;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.ScanFilter;
import android.content.Context;
import android.net.Uri;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.capabilities.widgets.WidgetManager;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.AlarmDao;
import id.icapps.savera.entities.BatteryLevelDao;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.DeviceAttributesDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.AbstractNotificationPattern;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.model.BodyEnergySample;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.model.HrvSummarySample;
import id.icapps.savera.model.HrvValueSample;
import id.icapps.savera.model.PaiSample;
import id.icapps.savera.model.RespiratoryRateSample;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.model.TemperatureSample;
import id.icapps.savera.model.Vo2MaxSample;
import id.icapps.savera.model.WeightSample;
import id.icapps.savera.service.ServiceDeviceSupport;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public abstract class AbstractDeviceCoordinator implements DeviceCoordinator {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractDeviceCoordinator.class);
    private Pattern supportedDeviceName = null;

    protected abstract void deleteDevice(GBDevice gBDevice, Device device, DaoSession daoSession) throws GBException;

    protected Pattern getSupportedDeviceName() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        if (this.supportedDeviceName == null) {
            this.supportedDeviceName = getSupportedDeviceName();
        }
        if (this.supportedDeviceName == null) {
            LOG.error("{} should either override getSupportedDeviceName or supports(GBDeviceCandidate)", getClass());
            return false;
        }
        return this.supportedDeviceName.matcher(candidate.getName()).matches();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public DeviceCoordinator.ConnectionType getConnectionType() {
        return DeviceCoordinator.ConnectionType.BOTH;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean isConnectable() {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        return Collections.emptyList();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public GBDevice createDevice(GBDeviceCandidate candidate, DeviceType deviceType) {
        GBDevice gbDevice = new GBDevice(candidate.getDevice().getAddress(), candidate.getName(), null, null, deviceType);
        for (BatteryConfig batteryConfig : getBatteryConfig(gbDevice)) {
            gbDevice.setBatteryIcon(batteryConfig.getBatteryIcon(), batteryConfig.getBatteryIndex());
            gbDevice.setBatteryLabel(batteryConfig.getBatteryLabel(), batteryConfig.getBatteryIndex());
        }
        return gbDevice;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public final void deleteDevice(GBDevice gbDevice) throws GBException {
        LOG.info("will try to delete device: {}", gbDevice.getName());
        if (gbDevice.isConnected() || gbDevice.isConnecting()) {
            GBApplication.deviceService(gbDevice).disconnect();
        }
        Prefs prefs = GBApplication.getPrefs();
        Set<String> lastDeviceAddresses = prefs.getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet());
        if (lastDeviceAddresses.contains(gbDevice.getAddress())) {
            LOG.debug("#1605 removing last device (one of last devices)");
            Set<String> lastDeviceAddresses2 = new HashSet<>(lastDeviceAddresses);
            lastDeviceAddresses2.remove(gbDevice.getAddress());
            prefs.getPreferences().edit().putStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, lastDeviceAddresses2).apply();
        }
        GBApplication.deleteDeviceSpecificSharedPrefs(gbDevice.getAddress());
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                Device device = DBHelper.findDevice(gbDevice, session);
                if (device != null) {
                    deleteDevice(gbDevice, device, session);
                    QueryBuilder<?> qb = session.getDeviceAttributesDao().queryBuilder();
                    qb.where(DeviceAttributesDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                    QueryBuilder<?> batteryLevelQueryBuilder = session.getBatteryLevelDao().queryBuilder();
                    batteryLevelQueryBuilder.where(BatteryLevelDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                    QueryBuilder<?> alarmDeviceQueryBuilder = session.getAlarmDao().queryBuilder();
                    alarmDeviceQueryBuilder.where(AlarmDao.Properties.DeviceId.m411eq(device.getId()), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                    session.getDeviceDao().delete(device);
                } else {
                    LOG.info("device to delete not found in db: {}", gbDevice);
                }
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            throw new GBException("Error deleting device: " + e.getMessage(), e);
        }
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean allowFetchActivityData(GBDevice device) {
        return device.isInitialized() && !device.isBusy() && supportsActivityDataFetching();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<? extends ActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends StressSample> getStressSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends BodyEnergySample> getBodyEnergySampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HrvSummarySample> getHrvSummarySampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HrvValueSample> getHrvValueSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Vo2MaxSampleProvider<? extends Vo2MaxSample> getVo2MaxSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int[] getStressRanges() {
        return new int[]{0, 40, 60, 80};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends TemperatureSample> getTemperatureSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends Spo2Sample> getSpo2SampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<CyclingSample> getCyclingSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HeartRateSample> getHeartRateMaxSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HeartRateSample> getHeartRateRestingSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HeartRateSample> getHeartRateManualSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends PaiSample> getPaiSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends RespiratoryRateSample> getRespiratoryRateSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends WeightSample> getWeightSampleProvider(GBDevice device, DaoSession session) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public ActivitySummaryParser getActivitySummaryParser(GBDevice device, Context context) {
        return null;
    }

    public boolean isHealthWearable(BluetoothDevice device) {
        try {
            BluetoothClass bluetoothClass = device.getBluetoothClass();
            if (bluetoothClass != null) {
                return (bluetoothClass.getMajorDeviceClass() == 1792 || bluetoothClass.getMajorDeviceClass() == 7936) && (bluetoothClass.getDeviceClass() & 2332) != 0;
            }
            LOG.warn("unable to determine bluetooth device class of {}", device);
            return false;
        } catch (SecurityException se) {
            LOG.warn("missing bluetooth permission: ", (Throwable) se);
            return false;
        }
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public File getAppCacheDir() throws IOException {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public File getWritableExportDirectory(GBDevice device) throws IOException {
        File dir = new File(FileUtils.getExternalFilesDir() + File.separator + device.getAddress());
        if (!dir.isDirectory() && !dir.mkdir()) {
            throw new IOException("Cannot create device specific directory for " + device.getName());
        }
        return dir;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getAppCacheSortFilename() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getAppFileExtension() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppListFetching() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFlashing() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsScreenshots(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmSlotCount(GBDevice device) {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeup(GBDevice device, int alarmPosition) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeupInterval(GBDevice device, int alarmPosition) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean forcedSmartWakeup(GBDevice device, int alarmPosition) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppReordering() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppsManagement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCachedAppManagement(GBDevice device) {
        try {
            if (supportsAppsManagement(device)) {
                if (getAppCacheDir() != null) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            LOG.error("Failed to get app cache dir", (Throwable) e);
            return true;
        }
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsInstalledAppManagement(GBDevice device) {
        return supportsAppsManagement(device);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWatchfaceManagement(GBDevice device) {
        return supportsAppsManagement(device);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getWatchfaceDesignerActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 2;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean suggestUnbindBeforePair() {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCalendarEvents() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityDataFetching() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracking() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracks() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStressMeasurement() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsBodyEnergy() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHrvMeasurement() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsVO2Max() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsVO2MaxCycling() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsVO2MaxRunning() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTabs() {
        return supportsActivityTracking();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepMeasurement() {
        return supportsActivityTracking();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStepCounter() {
        return supportsActivityTracking();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpeedzones() {
        return supportsActivityTracking();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsTemperatureMeasurement() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpo2(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateStats() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPai() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getPaiName() {
        return C1661R.string.menuitem_pai;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPaiTime() {
        return supportsPai();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRespiratoryRate() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepRespiratoryRate() {
        return supportsRespiratoryRate();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeightMeasurement() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmSnoozing() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmTitle(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmTitleLimit(GBDevice device) {
        return -1;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmDescription(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsLedColor() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getMaximumReminderMessageLength() {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getReminderSlotCount(GBDevice device) {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean getRemindersHaveTime() {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean getReserveReminderSlotsForCalendar() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getCannedRepliesSlotCount(GBDevice device) {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getWorldClocksSlotCount() {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getWorldClocksLabelLength() {
        return 10;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsDisabledWorldClocks() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getContactsSlotCount(GBDevice device) {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRgbLedColor() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int[] getColorPresets() {
        return new int[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateRestingMeasurement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsManualHeartRateMeasurement(GBDevice device) {
        return supportsHeartRateMeasurement(device);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCyclingData() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRemSleep() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAwakeSleep() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFindDevice() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsUnicodeEmojis() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepAsAndroid() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Set<SleepAsAndroidFeature> getSleepAsAndroidFeatures() {
        return Collections.emptySet();
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificConnectionSettings() {
        int[] settings = new int[0];
        DeviceCoordinator.ConnectionType connectionType = getConnectionType();
        if (connectionType.usesBluetoothLE()) {
            settings = ArrayUtils.insert(0, settings, C1661R.xml.devicesettings_reconnect_ble);
        }
        if (connectionType.usesBluetoothClassic()) {
            return ArrayUtils.insert(0, settings, C1661R.xml.devicesettings_reconnect_bl_classic);
        }
        return settings;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        int[] settings = getSupportedDeviceSpecificSettings(device);
        if (settings == null || settings.length == 0) {
            return null;
        }
        return new DeviceSpecificSettings(settings);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificAuthenticationSettings() {
        return new int[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getPairingActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getCalibrationActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 1;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public BatteryConfig[] getBatteryConfig(GBDevice device) {
        BatteryConfig[] batteryConfigs = new BatteryConfig[getBatteryCount()];
        for (int i = 0; i < getBatteryCount(); i++) {
            batteryConfigs[i] = new BatteryConfig(i);
        }
        return batteryConfigs;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean addBatteryPollingSettings() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsPowerOff() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public PasswordCapabilityImpl.Mode getPasswordCapability() {
        return PasswordCapabilityImpl.Mode.NONE;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public List<HeartRateCapability.MeasurementInterval> getHeartRateMeasurementIntervals() {
        return Arrays.asList(HeartRateCapability.MeasurementInterval.OFF, HeartRateCapability.MeasurementInterval.MINUTES_1, HeartRateCapability.MeasurementInterval.MINUTES_5, HeartRateCapability.MeasurementInterval.MINUTES_10, HeartRateCapability.MeasurementInterval.MINUTES_30, HeartRateCapability.MeasurementInterval.HOUR_1);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWidgets(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public WidgetManager getWidgetManager(GBDevice device) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNavigation() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getOrderPriority() {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public EnumSet<ServiceDeviceSupport.Flags> getInitialFlags() {
        return EnumSet.of(ServiceDeviceSupport.Flags.BUSY_CHECKING);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_default;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_default_disabled;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationVibrationPatterns() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationVibrationRepetitionPatterns() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationLedPatterns() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationVibrationPatterns() {
        return new AbstractNotificationPattern[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationVibrationRepetitionPatterns() {
        return new AbstractNotificationPattern[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationLedPatterns() {
        return new AbstractNotificationPattern[0];
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public boolean validateAuthKey(String authKey) {
        return authKey.getBytes().length >= 34 && authKey.startsWith("0x");
    }
}
