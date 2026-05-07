package id.icapps.savera.devices.huami.amazfitpop;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.amazfitpop.AmazfitPopSupport;
import java.util.regex.Pattern;

/* loaded from: classes16.dex */
public class AmazfitPopCoordinator extends AmazfitBipUCoordinator {
    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Amazfit Pop", 2);
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        AmazfitPopFWInstallHandler handler = new AmazfitPopFWInstallHandler(uri, context);
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_pop;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.huami.HuamiCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_amazfit_bip_disabled;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return AmazfitPopSupport.class;
    }
}
