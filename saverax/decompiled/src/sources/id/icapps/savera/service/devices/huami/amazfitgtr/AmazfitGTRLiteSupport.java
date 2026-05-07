package id.icapps.savera.service.devices.huami.amazfitgtr;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgtr.AmazfitGTRLiteFWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperationNew;
import id.icapps.savera.util.Version;
import java.io.IOException;

/* loaded from: classes17.dex */
public class AmazfitGTRLiteSupport extends AmazfitGTSSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTRLiteFWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public void phase2Initialize(TransactionBuilder builder) {
        super.phase2Initialize(builder);
        if (HuamiCoordinator.getOverwriteSettingsOnConnection(getDevice().getAddress())) {
            setLanguage(builder);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperationNew(uri, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public void handleDeviceInfo(DeviceInfo info) {
        super.handleDeviceInfo(info);
        if (this.gbDevice.getFirmwareVersion() != null) {
            Version version = new Version(this.gbDevice.getFirmwareVersion());
            if (version.compareTo(new Version("1.0.0.33")) >= 0) {
                this.mActivitySampleSize = 8;
            }
        }
    }
}
