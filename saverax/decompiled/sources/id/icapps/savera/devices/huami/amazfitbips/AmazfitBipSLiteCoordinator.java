package id.icapps.savera.devices.huami.amazfitbips;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSLiteSupport;
import java.util.regex.Pattern;

/* loaded from: classes3.dex */
public class AmazfitBipSLiteCoordinator extends AmazfitBipSCoordinator {
    @Override // id.icapps.savera.devices.huami.amazfitbips.AmazfitBipSCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("Bip S Lite", 2);
    }

    @Override // id.icapps.savera.devices.huami.amazfitbips.AmazfitBipSCoordinator, id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        AmazfitBipSLiteFWInstallHandler handler = new AmazfitBipSLiteFWInstallHandler(uri, context);
        if (handler.isValid()) {
            return handler;
        }
        return null;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbips.AmazfitBipSCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_amazfit_bips_lite;
    }

    @Override // id.icapps.savera.devices.huami.amazfitbips.AmazfitBipSCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return AmazfitBipSLiteSupport.class;
    }
}
