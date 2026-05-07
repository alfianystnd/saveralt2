package id.icapps.savera.devices.huami.amazfitpoppro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProCoordinator;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.amazfitpoppro.AmazfitPopProSupport;
import java.util.regex.Pattern;

/* loaded from: classes15.dex */
public class AmazfitPopProCoordinator extends AmazfitBipUProCoordinator {
    @Override // id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Amazfit Pop Pro", 2);
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        AmazfitPopProFWInstallHandler handler = new AmazfitPopProFWInstallHandler(uri, context);
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_pop_pro;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return AmazfitPopProSupport.class;
    }
}
