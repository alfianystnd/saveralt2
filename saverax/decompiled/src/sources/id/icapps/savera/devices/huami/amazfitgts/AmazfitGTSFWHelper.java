package id.icapps.savera.devices.huami.amazfitgts;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSFirmwareInfo;
import java.io.IOException;

/* loaded from: classes17.dex */
public class AmazfitGTSFWHelper extends HuamiFWHelper {
    public AmazfitGTSFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTSFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit GTS firmware");
        }
    }
}
