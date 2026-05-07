package id.icapps.savera.devices.casio;

import android.bluetooth.le.ScanFilter;
import android.os.ParcelUuid;
import id.icapps.savera.devices.AbstractBLEDeviceCoordinator;
import java.util.Collection;
import java.util.Collections;

/* loaded from: classes14.dex */
public abstract class CasioDeviceCoordinator extends AbstractBLEDeviceCoordinator {
    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Collection<? extends ScanFilter> createBLEScanFilters() {
        ParcelUuid casioService = new ParcelUuid(CasioConstants.WATCH_FEATURES_SERVICE_UUID);
        ScanFilter filter = new ScanFilter.Builder().setServiceUuid(casioService).build();
        return Collections.singletonList(filter);
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Casio";
    }
}
