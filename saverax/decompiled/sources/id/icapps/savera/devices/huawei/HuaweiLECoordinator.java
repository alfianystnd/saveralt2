package id.icapps.savera.devices.huawei;

import android.app.Activity;
import android.bluetooth.le.ScanFilter;
import android.content.Context;
import android.net.Uri;
import android.os.ParcelUuid;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettings;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.Spo2Sample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huawei.HuaweiLESupport;
import id.icapps.savera.service.devices.huawei.HuaweiWorkoutGbParser;
import java.util.Collection;
import java.util.Collections;

/* loaded from: classes15.dex */
public abstract class HuaweiLECoordinator extends AbstractBLEDeviceCoordinator implements HuaweiCoordinatorSupplier {
    private GBDevice device;
    private final HuaweiCoordinator huaweiCoordinator = new HuaweiCoordinator(this);

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public HuaweiCoordinator getHuaweiCoordinator() {
        return this.huaweiCoordinator;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        ParcelUuid huaweiService = new ParcelUuid(HuaweiConstants.UUID_SERVICE_HUAWEI_SERVICE);
        ScanFilter filter = new ScanFilter.Builder().setServiceUuid(huaweiService).build();
        return Collections.singletonList(filter);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return new HuaweiSettingsCustomizer(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return this.huaweiCoordinator.getSupportedLanguageSettings(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificAuthenticationSettings() {
        return new int[]{C1661R.xml.devicesettings_huawei_account, C1661R.xml.devicesettings_miband6_new_protocol};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 0;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
        this.huaweiCoordinator.deleteDevice(gbDevice, device, session);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Huawei";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeup(GBDevice device, int position) {
        return this.huaweiCoordinator.supportsSmartAlarm(device, position);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeupInterval(GBDevice device, int alarmPosition) {
        return supportsSmartWakeup(device, alarmPosition);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean forcedSmartWakeup(GBDevice device, int alarmPosition) {
        return this.huaweiCoordinator.forcedSmartWakeup(device, alarmPosition);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmTitle(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return this.huaweiCoordinator.supportsWeather();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return this.huaweiCoordinator.getAppManagerActivity();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppListFetching() {
        return this.huaweiCoordinator.getSupportsAppListFetching();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppsManagement(GBDevice device) {
        return this.huaweiCoordinator.getSupportsAppsManagement(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWatchfaceManagement(GBDevice device) {
        return supportsAppsManagement(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsInstalledAppManagement(GBDevice device) {
        return this.huaweiCoordinator.getSupportsInstalledAppManagement(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCachedAppManagement(GBDevice device) {
        return this.huaweiCoordinator.getSupportsCachedAppManagement(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmSlotCount(GBDevice device) {
        return this.huaweiCoordinator.getAlarmSlotCount(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getContactsSlotCount(GBDevice device) {
        return this.huaweiCoordinator.getContactsSlotCount(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCalendarEvents() {
        return this.huaweiCoordinator.supportsCalendarEvents();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityDataFetching() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracking() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracks() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return this.huaweiCoordinator.supportsHeartRate(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpo2(GBDevice device) {
        return this.huaweiCoordinator.supportsSPo2(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return this.huaweiCoordinator.supportsMusic();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        return this.huaweiCoordinator.getInstallHandler(uri, context);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public ActivitySummaryParser getActivitySummaryParser(GBDevice device, Context context) {
        return new HuaweiWorkoutGbParser(device);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<? extends AbstractActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return new HuaweiSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends Spo2Sample> getSpo2SampleProvider(GBDevice device, DaoSession session) {
        return new HuaweiSpo2SampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettings getDeviceSpecificSettings(GBDevice device) {
        return this.huaweiCoordinator.getDeviceSpecificSettings(device);
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public HuaweiCoordinatorSupplier.HuaweiDeviceType getHuaweiType() {
        return HuaweiCoordinatorSupplier.HuaweiDeviceType.BLE;
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public void setDevice(GBDevice device) {
        this.device = device;
    }

    @Override // id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier
    public GBDevice getDevice() {
        return this.device;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return HuaweiLESupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean addBatteryPollingSettings() {
        return true;
    }
}
