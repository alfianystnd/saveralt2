package id.icapps.savera.devices.huami.amazfitgtr;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRLiteFirmwareInfo;
import java.io.IOException;

/* loaded from: classes3.dex */
public class AmazfitGTRLiteFWHelper extends HuamiFWHelper {
    public AmazfitGTRLiteFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTRLiteFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit GTR Lite Firmware");
        }
    }
}
