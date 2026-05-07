package id.icapps.savera.devices.miscale;

import android.bluetooth.le.ScanFilter;
import android.os.ParcelUuid;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.MiScaleWeightSampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.WeightSample;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.devices.miscale.MiCompositionScaleDeviceSupport;
import java.util.Collection;
import java.util.Collections;
import java.util.regex.Pattern;

/* loaded from: classes8.dex */
public class MiCompositionScaleCoordinator extends AbstractBLEDeviceCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
        Long deviceId = device.getId();
        QueryBuilder<?> qb = session.getMiScaleWeightSampleDao().queryBuilder();
        qb.where(MiScaleWeightSampleDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("MIBCS|MIBFS", 2);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        ParcelUuid bodyCompositionService = new ParcelUuid(GattService.UUID_SERVICE_BODY_COMPOSITION);
        ScanFilter.Builder builder = new ScanFilter.Builder();
        builder.setServiceUuid(bodyCompositionService);
        builder.setManufacturerData(343, new byte[6], new byte[6]);
        return Collections.singletonList(builder.build());
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBatteryCount() {
        return 0;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 0;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Xiaomi";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public TimeSampleProvider<? extends WeightSample> getWeightSampleProvider(GBDevice device, DaoSession session) {
        return new MiScaleSampleProvider(device, session);
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsWeightMeasurement() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTracking() {
        return true;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsActivityTabs() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSleepMeasurement() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsStepCounter() {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supportsSpeedzones() {
        return false;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return MiCompositionScaleDeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_micompositionscale;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_miscale;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_miscale_disabled;
    }
}
