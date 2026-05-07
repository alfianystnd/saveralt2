package id.icapps.savera.devices.huami.amazfitband5;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitband5.AmazfitBand5FirmwareInfo;
import java.io.IOException;

/* loaded from: classes12.dex */
public class AmazfitBand5FWHelper extends HuamiFWHelper {
    public AmazfitBand5FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBand5FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Amazfit Band 5 firmware");
        }
    }
}
