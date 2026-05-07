package id.icapps.savera.service.devices.huami.amazfitgtr;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgtr.AmazfitGTRFWHelper;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperationNew;
import id.icapps.savera.util.Version;
import java.io.IOException;

/* loaded from: classes17.dex */
public class AmazfitGTRSupport extends AmazfitGTSSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTRFWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        Version version = new Version(this.gbDevice.getFirmwareVersion());
        if ((!isCH(version) && version.compareTo(new Version("1.3.7.16")) >= 0) || version.compareTo(new Version("1.7.0.10")) >= 0) {
            return new UpdateFirmwareOperation2020(uri, this);
        }
        return new UpdateFirmwareOperationNew(uri, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public void handleDeviceInfo(DeviceInfo info) {
        super.handleDeviceInfo(info);
        if (this.gbDevice.getFirmwareVersion() != null) {
            Version version = new Version(this.gbDevice.getFirmwareVersion());
            if (version.compareTo(new Version("1.3.5.79")) >= 0 || (!is47mm(version) && version.compareTo(new Version("0.1.1.15")) >= 0)) {
                this.mActivitySampleSize = 8;
            }
        }
    }

    private boolean is47mm(Version version) {
        return version.compareTo(new Version("1.0.0.00")) >= 0 && version.compareTo(new Version("1.6.0.00")) < 0;
    }

    private boolean isCH(Version version) {
        return version.compareTo(new Version("1.6.0.00")) >= 0;
    }
}
