package id.icapps.savera.devices.cmfwatchpro;

import id.icapps.savera.C1661R;
import java.util.regex.Pattern;

/* loaded from: classes15.dex */
public class CmfWatchPro2Coordinator extends CmfWatchProCoordinator {
    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^CMF Watch Pro 2(-[A-Z0-9]{4})$");
    }

    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_nothing_cmf_watch_pro_2;
    }

    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_watchxplus;
    }

    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_watchxplus_disabled;
    }

    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getBondingStyle() {
        return 1;
    }

    @Override // id.icapps.savera.devices.cmfwatchpro.CmfWatchProCoordinator
    public boolean supportsSunriseSunset() {
        return true;
    }
}
