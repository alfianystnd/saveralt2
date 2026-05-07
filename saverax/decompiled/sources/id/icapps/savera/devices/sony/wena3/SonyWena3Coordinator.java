package id.icapps.savera.devices.sony.wena3;

import android.app.Activity;
import android.bluetooth.le.ScanFilter;
import android.content.Context;
import android.net.Uri;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.Wena3ActivitySampleDao;
import id.icapps.savera.entities.Wena3BehaviorSampleDao;
import id.icapps.savera.entities.Wena3CaloriesSampleDao;
import id.icapps.savera.entities.Wena3EnergySampleDao;
import id.icapps.savera.entities.Wena3HeartRateSampleDao;
import id.icapps.savera.entities.Wena3StressSampleDao;
import id.icapps.savera.entities.Wena3Vo2SampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.AbstractNotificationPattern;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.HeartRateSample;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.sony.wena3.SonyWena3DeviceSupport;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.LedColor;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.VibrationCount;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.VibrationKind;
import java.util.ArrayList;
import java.util.Collection;
import java.util.regex.Pattern;

/* loaded from: classes6.dex */
public class SonyWena3Coordinator extends AbstractBLEDeviceCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getPairingActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Sony";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppsManagement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return SonyWena3DeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_sony_wena3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public DeviceSpecificSettingsCustomizer getDeviceSpecificSettingsCustomizer(GBDevice device) {
        return new SonyWena3SettingsCustomizer();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        ScanFilter.Builder builder = new ScanFilter.Builder();
        builder.setDeviceName(SonyWena3Constants.BT_DEVICE_NAME);
        ArrayList<ScanFilter> result = new ArrayList<>();
        result.add(builder.build());
        return result;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) {
        Long deviceId = device.getId();
        QueryBuilder<?> qb = session.getWena3HeartRateSampleDao().queryBuilder();
        qb.where(Wena3HeartRateSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb2 = session.getWena3BehaviorSampleDao().queryBuilder();
        qb2.where(Wena3BehaviorSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb3 = session.getWena3CaloriesSampleDao().queryBuilder();
        qb3.where(Wena3CaloriesSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb4 = session.getWena3EnergySampleDao().queryBuilder();
        qb4.where(Wena3EnergySampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb5 = session.getWena3ActivitySampleDao().queryBuilder();
        qb5.where(Wena3ActivitySampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb6 = session.getWena3Vo2SampleDao().queryBuilder();
        qb6.where(Wena3Vo2SampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
        QueryBuilder<?> qb7 = session.getWena3StressSampleDao().queryBuilder();
        qb7.where(Wena3StressSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile(SonyWena3Constants.BT_DEVICE_NAME);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 1;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCalendarEvents() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return false;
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
    public boolean supportsAppReordering() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStressMeasurement() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends StressSample> getStressSampleProvider(GBDevice device, DaoSession session) {
        return new SonyWena3StressSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpo2(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateStats() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<? extends ActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return new SonyWena3ActivitySampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends HeartRateSample> getHeartRateRestingSampleProvider(GBDevice device, DaoSession session) {
        return new SonyWena3HeartRateSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsScreenshots(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmSlotCount(GBDevice device) {
        return 9;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSmartWakeup(GBDevice device, int position) {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsMusicInfo() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFindDevice() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean isExperimental() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public String[] getSupportedLanguageSettings(GBDevice device) {
        return new String[]{"auto", "en_US", "ja_JP"};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_notifications_enable, C1661R.xml.devicesettings_sync_calendar, C1661R.xml.devicesettings_wearlocation, C1661R.xml.devicesettings_donotdisturb_no_auto, C1661R.xml.devicesettings_wena3_auto_power_off, C1661R.xml.devicesettings_goal_notification, C1661R.xml.devicesettings_wena3};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationVibrationPatterns() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationVibrationRepetitionPatterns() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsNotificationLedPatterns() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationVibrationPatterns() {
        return new AbstractNotificationPattern[]{VibrationKind.NONE, VibrationKind.BASIC, VibrationKind.CONTINUOUS, VibrationKind.RAPID, VibrationKind.TRIPLE, VibrationKind.STEP_UP, VibrationKind.STEP_DOWN, VibrationKind.WARNING, VibrationKind.SIREN, VibrationKind.SHORT};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationVibrationRepetitionPatterns() {
        return new AbstractNotificationPattern[]{VibrationCount.ONCE, VibrationCount.TWICE, VibrationCount.THREE, VibrationCount.FOUR, VibrationCount.INDEFINITE};
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public AbstractNotificationPattern[] getNotificationLedPatterns() {
        return new AbstractNotificationPattern[]{LedColor.NONE, LedColor.RED, LedColor.YELLOW, LedColor.GREEN, LedColor.CYAN, LedColor.BLUE, LedColor.PURPLE, LedColor.WHITE};
    }
}
