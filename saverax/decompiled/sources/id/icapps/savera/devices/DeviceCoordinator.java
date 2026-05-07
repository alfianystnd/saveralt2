package id.icapps.savera.devices;

import android.app.Activity;
import android.bluetooth.le.ScanFilter;
import android.content.Context;
import android.net.Uri;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.capabilities.HeartRateCapability;
import id.icapps.savera.capabilities.password.PasswordCapabilityImpl;
import id.icapps.savera.capabilities.widgets.WidgetManager;
import id.icapps.savera.entities.CyclingSample;
import id.icapps.savera.entities.DaoSession;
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
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.ServiceDeviceSupport;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes3.dex */
public interface DeviceCoordinator {
    public static final int BONDING_STYLE_ASK = 2;
    public static final int BONDING_STYLE_BOND = 1;
    public static final int BONDING_STYLE_LAZY = 4;
    public static final int BONDING_STYLE_NONE = 0;
    public static final int BONDING_STYLE_REQUIRE_KEY = 3;
    public static final String EXTRA_DEVICE_CANDIDATE = "id.icapps.savera.impl.GBDeviceCandidate.EXTRA_DEVICE_CANDIDATE";

    boolean addBatteryPollingSettings();

    boolean allowFetchActivityData(GBDevice gBDevice);

    Collection<? extends ScanFilter> createBLEScanFilters();

    GBDevice createDevice(GBDeviceCandidate gBDeviceCandidate, DeviceType deviceType);

    void deleteDevice(GBDevice gBDevice) throws GBException;

    InstallHandler findInstallHandler(Uri uri, Context context);

    boolean forcedSmartWakeup(GBDevice gBDevice, int i);

    ActivitySummaryParser getActivitySummaryParser(GBDevice gBDevice, Context context);

    int getAlarmSlotCount(GBDevice gBDevice);

    int getAlarmTitleLimit(GBDevice gBDevice);

    File getAppCacheDir() throws IOException;

    String getAppCacheSortFilename();

    String getAppFileExtension();

    Class<? extends Activity> getAppsManagementActivity();

    BatteryConfig[] getBatteryConfig(GBDevice gBDevice);

    int getBatteryCount();

    TimeSampleProvider<? extends BodyEnergySample> getBodyEnergySampleProvider(GBDevice gBDevice, DaoSession daoSession);

    int getBondingStyle();

    Class<? extends Activity> getCalibrationActivity();

    int getCannedRepliesSlotCount(GBDevice gBDevice);

    int[] getColorPresets();

    ConnectionType getConnectionType();

    int getContactsSlotCount(GBDevice gBDevice);

    TimeSampleProvider<CyclingSample> getCyclingSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    int getDefaultIconResource();

    int getDeviceNameResource();

    DeviceSpecificSettings getDeviceSpecificSettings(GBDevice gBDevice);

    DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice gBDevice);

    Class<? extends DeviceSupport> getDeviceSupportClass();

    int getDisabledIconResource();

    TimeSampleProvider<? extends HeartRateSample> getHeartRateManualSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    TimeSampleProvider<? extends HeartRateSample> getHeartRateMaxSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    List<HeartRateCapability.MeasurementInterval> getHeartRateMeasurementIntervals();

    TimeSampleProvider<? extends HeartRateSample> getHeartRateRestingSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    TimeSampleProvider<? extends HrvSummarySample> getHrvSummarySampleProvider(GBDevice gBDevice, DaoSession daoSession);

    TimeSampleProvider<? extends HrvValueSample> getHrvValueSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    EnumSet<ServiceDeviceSupport.Flags> getInitialFlags();

    String getManufacturer();

    int getMaximumReminderMessageLength();

    AbstractNotificationPattern[] getNotificationLedPatterns();

    AbstractNotificationPattern[] getNotificationVibrationPatterns();

    AbstractNotificationPattern[] getNotificationVibrationRepetitionPatterns();

    int getOrderPriority();

    int getPaiName();

    TimeSampleProvider<? extends PaiSample> getPaiSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    Class<? extends Activity> getPairingActivity();

    PasswordCapabilityImpl.Mode getPasswordCapability();

    int getReminderSlotCount(GBDevice gBDevice);

    boolean getRemindersHaveTime();

    boolean getReserveReminderSlotsForCalendar();

    TimeSampleProvider<? extends RespiratoryRateSample> getRespiratoryRateSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    SampleProvider<? extends ActivitySample> getSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    Set<SleepAsAndroidFeature> getSleepAsAndroidFeatures();

    TimeSampleProvider<? extends Spo2Sample> getSpo2SampleProvider(GBDevice gBDevice, DaoSession daoSession);

    int[] getStressRanges();

    TimeSampleProvider<? extends StressSample> getStressSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    int[] getSupportedDeviceSpecificAuthenticationSettings();

    int[] getSupportedDeviceSpecificConnectionSettings();

    @Deprecated
    int[] getSupportedDeviceSpecificSettings(GBDevice gBDevice);

    String[] getSupportedLanguageSettings(GBDevice gBDevice);

    TimeSampleProvider<? extends TemperatureSample> getTemperatureSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    TimeSampleProvider<? extends Vo2MaxSample> getVo2MaxSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    Class<? extends Activity> getWatchfaceDesignerActivity();

    TimeSampleProvider<? extends WeightSample> getWeightSampleProvider(GBDevice gBDevice, DaoSession daoSession);

    WidgetManager getWidgetManager(GBDevice gBDevice);

    int getWorldClocksLabelLength();

    int getWorldClocksSlotCount();

    File getWritableExportDirectory(GBDevice gBDevice) throws IOException;

    boolean isConnectable();

    boolean isExperimental();

    boolean suggestUnbindBeforePair();

    boolean supports(GBDeviceCandidate gBDeviceCandidate);

    boolean supportsActivityDataFetching();

    boolean supportsActivityTabs();

    boolean supportsActivityTracking();

    boolean supportsActivityTracks();

    boolean supportsAlarmDescription(GBDevice gBDevice);

    boolean supportsAlarmSnoozing();

    boolean supportsAlarmTitle(GBDevice gBDevice);

    boolean supportsAppListFetching();

    boolean supportsAppReordering();

    boolean supportsAppsManagement(GBDevice gBDevice);

    boolean supportsAwakeSleep();

    boolean supportsBodyEnergy();

    boolean supportsCachedAppManagement(GBDevice gBDevice);

    boolean supportsCalendarEvents();

    boolean supportsCyclingData();

    boolean supportsDisabledWorldClocks();

    boolean supportsFindDevice();

    boolean supportsFlashing();

    boolean supportsHeartRateMeasurement(GBDevice gBDevice);

    boolean supportsHeartRateRestingMeasurement(GBDevice gBDevice);

    boolean supportsHeartRateStats();

    boolean supportsHrvMeasurement();

    boolean supportsInstalledAppManagement(GBDevice gBDevice);

    boolean supportsLedColor();

    boolean supportsManualHeartRateMeasurement(GBDevice gBDevice);

    boolean supportsMusicInfo();

    boolean supportsNavigation();

    boolean supportsNotificationLedPatterns();

    boolean supportsNotificationVibrationPatterns();

    boolean supportsNotificationVibrationRepetitionPatterns();

    boolean supportsPai();

    boolean supportsPaiTime();

    boolean supportsPowerOff();

    boolean supportsRealtimeData();

    boolean supportsRemSleep();

    boolean supportsRespiratoryRate();

    boolean supportsRgbLedColor();

    boolean supportsScreenshots(GBDevice gBDevice);

    boolean supportsSleepAsAndroid();

    boolean supportsSleepMeasurement();

    boolean supportsSleepRespiratoryRate();

    boolean supportsSmartWakeup(GBDevice gBDevice, int i);

    boolean supportsSmartWakeupInterval(GBDevice gBDevice, int i);

    boolean supportsSpeedzones();

    boolean supportsSpo2(GBDevice gBDevice);

    boolean supportsStepCounter();

    boolean supportsStressMeasurement();

    boolean supportsTemperatureMeasurement();

    boolean supportsUnicodeEmojis();

    boolean supportsVO2Max();

    boolean supportsVO2MaxCycling();

    boolean supportsVO2MaxRunning();

    boolean supportsWatchfaceManagement(GBDevice gBDevice);

    boolean supportsWeather();

    boolean supportsWeightMeasurement();

    boolean supportsWidgets(GBDevice gBDevice);

    boolean validateAuthKey(String str);

    /* loaded from: classes3.dex */
    public enum ConnectionType {
        BLE(false, true),
        BT_CLASSIC(true, false),
        BOTH(true, true);

        boolean usesBluetoothClassic;
        boolean usesBluetoothLE;

        ConnectionType(boolean usesBluetoothClassic, boolean usesBluetoothLE) {
            this.usesBluetoothClassic = usesBluetoothClassic;
            this.usesBluetoothLE = usesBluetoothLE;
        }

        public boolean usesBluetoothLE() {
            return this.usesBluetoothLE;
        }

        public boolean usesBluetoothClassic() {
            return this.usesBluetoothClassic;
        }
    }
}
