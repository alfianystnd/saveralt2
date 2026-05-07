package id.icapps.savera.devices.huami.amazfitbipu;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUFirmwareInfo;
import java.io.IOException;

/* loaded from: classes5.dex */
public class AmazfitBipUFWHelper extends HuamiFWHelper {
    public AmazfitBipUFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBipUFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Bip U firmware");
        }
    }
}
