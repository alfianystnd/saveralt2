package id.icapps.savera.devices.huami.amazfitgtr2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgtr2.AmazfitGTR2eFirmwareInfo;
import java.io.IOException;

/* loaded from: classes16.dex */
public class AmazfitGTR2eFWHelper extends HuamiFWHelper {
    public AmazfitGTR2eFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTR2eFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit GTR 2e firmware");
        }
    }
}
