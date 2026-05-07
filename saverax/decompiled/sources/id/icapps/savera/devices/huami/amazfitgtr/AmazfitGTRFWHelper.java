package id.icapps.savera.devices.huami.amazfitgtr;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRFirmwareInfo;
import java.io.IOException;

/* loaded from: classes3.dex */
public class AmazfitGTRFWHelper extends HuamiFWHelper {
    public AmazfitGTRFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTRFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit GTR firmware");
        }
    }
}
