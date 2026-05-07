package id.icapps.savera.devices.huami.amazfitvergel;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitvergel.AmazfitVergeLFirmwareInfo;
import java.io.IOException;

/* loaded from: classes12.dex */
public class AmazfitVergeLFWHelper extends HuamiFWHelper {
    public AmazfitVergeLFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitVergeLFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Verge Lite firmware");
        }
    }
}
