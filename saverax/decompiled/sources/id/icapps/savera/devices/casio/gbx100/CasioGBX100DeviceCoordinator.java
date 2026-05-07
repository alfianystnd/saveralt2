package id.icapps.savera.devices.casio.gbx100;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.devices.casio.Casio2C2DDeviceCoordinator;
import id.icapps.savera.entities.CasioGBX100ActivitySampleDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.casio.gbx100.CasioGBX100DeviceSupport;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class CasioGBX100DeviceCoordinator extends Casio2C2DDeviceCoordinator {
    public static final String CASIO_IDENTIFIER = "CASIO";
    public static final String GBX_100_SUB_MODEL = "GBX-100";
    public static final String GBD_200_SUB_MODEL = "GBD-200";
    public static final String GBD_100_SUB_MODEL = "GBD-100";
    public static final String GBD_H1000_SUB_MODEL = "GBD-H1000";
    public static final String[] VARIANTS = {GBX_100_SUB_MODEL, GBD_200_SUB_MODEL, GBD_100_SUB_MODEL, GBD_H1000_SUB_MODEL};
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) CasioGBX100DeviceCoordinator.class);

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        String pattern = "CASIO.*(";
        for (int i = 0; i < VARIANTS.length; i++) {
            pattern = pattern + VARIANTS[i];
            if (i < VARIANTS.length - 1) {
                pattern = pattern + "|";
            }
        }
        return Pattern.compile(pattern + ")");
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 4;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsAlarmSnoozing() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getPairingActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        return null;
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
        return new CasioGBX100SampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getAlarmSlotCount(GBDevice device) {
        return 4;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
        Long deviceId = device.getId();
        QueryBuilder<?> qb = session.getCasioGBX100ActivitySampleDao().queryBuilder();
        qb.where(CasioGBX100ActivitySampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int[] getSupportedDeviceSpecificSettings(GBDevice device) {
        return new int[]{C1661R.xml.devicesettings_find_phone, C1661R.xml.devicesettings_wearlocation, C1661R.xml.devicesettings_timeformat, C1661R.xml.devicesettings_autolight, C1661R.xml.devicesettings_key_vibration, C1661R.xml.devicesettings_operating_sounds, C1661R.xml.devicesettings_fake_ring_duration, C1661R.xml.devicesettings_autoremove_message, C1661R.xml.devicesettings_transliteration, C1661R.xml.devicesettings_preview_message_in_title, C1661R.xml.devicesettings_casio_alert};
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return CasioGBX100DeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_casiogbx100;
    }
}
