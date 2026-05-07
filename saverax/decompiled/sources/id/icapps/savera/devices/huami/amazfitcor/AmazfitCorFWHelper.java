package id.icapps.savera.devices.huami.amazfitcor;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitcor.AmazfitCorFirmwareInfo;
import java.io.IOException;

/* loaded from: classes12.dex */
public class AmazfitCorFWHelper extends HuamiFWHelper {
    public AmazfitCorFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitCorFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Cor firmware");
        }
    }
}
