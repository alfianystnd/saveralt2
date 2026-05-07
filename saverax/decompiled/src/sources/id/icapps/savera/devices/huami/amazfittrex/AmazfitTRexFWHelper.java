package id.icapps.savera.devices.huami.amazfittrex;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfittrex.AmazfitTRexFirmwareInfo;
import java.io.IOException;

/* loaded from: classes9.dex */
public class AmazfitTRexFWHelper extends HuamiFWHelper {
    public AmazfitTRexFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitTRexFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit T-Rex firmware");
        }
    }
}
