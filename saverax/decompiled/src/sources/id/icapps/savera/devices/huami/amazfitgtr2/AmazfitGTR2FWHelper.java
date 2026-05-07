package id.icapps.savera.devices.huami.amazfitgtr2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgtr2.AmazfitGTR2FirmwareInfo;
import java.io.IOException;

/* loaded from: classes16.dex */
public class AmazfitGTR2FWHelper extends HuamiFWHelper {
    public AmazfitGTR2FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTR2FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit GTR 2 firmware");
        }
    }
}
