package id.icapps.savera.devices.lenovo.watchxplus;

import android.app.Activity;
import android.bluetooth.le.ScanFilter;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.ParcelUuid;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.lenovo.LenovoWatchCalibrationActivity;
import id.icapps.savera.devices.lenovo.LenovoWatchPairingActivity;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.ServiceDeviceSupport;
import id.icapps.savera.service.devices.lenovo.watchxplus.WatchXPlusDeviceSupport;
import id.icapps.savera.util.Prefs;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class WatchXPlusDeviceCoordinator extends AbstractBLEDeviceCoordinator {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final int FindPhone_OFF = 0;
    private static final int FindPhone_ON = -1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WatchXPlusDeviceSupport.class);
    public static boolean isBPCalibrated = false;
    private static final Prefs prefs = GBApplication.getPrefs();

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        ParcelUuid watchXpService = new ParcelUuid(WatchXPlusConstants.UUID_SERVICE_WATCHXPLUS);
        ScanFilter filter = new ScanFilter.Builder().setServiceUuid(watchXpService).build();
        return Collections.singletonList(filter);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) {
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 0;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        String macAddress = candidate.getMacAddress().toUpperCase();
        String deviceName = candidate.getName().toUpperCase();
        return candidate.supportsService(WatchXPlusConstants.UUID_SERVICE_WATCHXPLUS) || macAddress.startsWith("DC:41:E5") || deviceName.equalsIgnoreCase("WATCH XPLUS") || deviceName.equalsIgnoreCase("WATCH X");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getPairingActivity() {
        return LenovoWatchPairingActivity.class;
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
    public SampleProvider<? extends ActivitySample> getSampleProvider(GBDevice device, DaoSession session) {
        return new WatchXPlusSampleProvider(device, session);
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
        return 3;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsHeartRateMeasurement(GBDevice device) {
        return true;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Lenovo";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAppsManagement(GBDevice device) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsCalendarEvents() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsRealtimeData() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeather() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsFindDevice() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_liftwrist_display_noshed, C1661R.xml.devicesettings_disconnectnotification_noshed, C1661R.xml.devicesettings_donotdisturb_no_auto, C1661R.xml.devicesettings_inactivity, C1661R.xml.devicesettings_find_phone, C1661R.xml.devicesettings_timeformat, C1661R.xml.devicesettings_power_mode, C1661R.xml.devicesettings_watchxplus, C1661R.xml.devicesettings_transliteration};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return WatchXPlusDeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public EnumSet<ServiceDeviceSupport.Flags> getInitialFlags() {
        return EnumSet.of(ServiceDeviceSupport.Flags.THROTTLING, ServiceDeviceSupport.Flags.BUSY_CHECKING);
    }

    public static int getFindPhone(SharedPreferences sharedPrefs) {
        String findPhone = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE, GBApplication.getContext().getString(C1661R.string.p_off));
        if (findPhone == null) {
            throw new AssertionError();
        }
        if (findPhone.equals(GBApplication.getContext().getString(C1661R.string.p_off))) {
            return 0;
        }
        if (findPhone.equals(GBApplication.getContext().getString(C1661R.string.p_on))) {
            return -1;
        }
        String duration = sharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION, "0");
        try {
            if (duration == null) {
                throw new AssertionError();
            }
            int iDuration = Integer.valueOf(duration).intValue();
            return iDuration;
        } catch (Exception e) {
            return 60;
        }
    }

    public static boolean getDNDHours(String deviceAddress, Calendar startOut, Calendar endOut) {
        SharedPreferences prefs2 = GBApplication.getDeviceSpecificSharedPrefs(deviceAddress);
        String doNotDisturb = prefs2.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO, GBApplication.getContext().getString(C1661R.string.p_off));
        if (doNotDisturb == null) {
            throw new AssertionError();
        }
        if (doNotDisturb.equals(GBApplication.getContext().getString(C1661R.string.p_off))) {
            LOG.info(" DND is disabled ");
            return false;
        }
        String start = prefs2.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_START, "01:00");
        String end = prefs2.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_NOAUTO_END, "06:00");
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startOut.setTime(df.parse(start));
            endOut.setTime(df.parse(end));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean getLongSitHours(String deviceAddress, Calendar startOut, Calendar endOut) {
        SharedPreferences prefs2 = GBApplication.getDeviceSpecificSharedPrefs(deviceAddress);
        boolean enabled = prefs2.getBoolean(DeviceSettingsPreferenceConst.PREF_INACTIVITY_ENABLE, false);
        if (!enabled) {
            LOG.info(" Long sit reminder is disabled ");
            return false;
        }
        String start = prefs2.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_START, "06:00");
        String end = prefs2.getString(DeviceSettingsPreferenceConst.PREF_INACTIVITY_END, "23:00");
        DateFormat df = new SimpleDateFormat("HH:mm");
        try {
            startOut.setTime(df.parse(start));
            endOut.setTime(df.parse(end));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getCalibrationActivity() {
        return LenovoWatchCalibrationActivity.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_watchxplus;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_watchxplus;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_watchxplus_disabled;
    }
}
