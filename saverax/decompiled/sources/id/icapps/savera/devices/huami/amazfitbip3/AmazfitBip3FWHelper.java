package id.icapps.savera.devices.huami.amazfitbip3;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbip3.AmazfitBip3FirmwareInfo;
import java.io.IOException;

/* loaded from: classes14.dex */
public class AmazfitBip3FWHelper extends HuamiFWHelper {
    public AmazfitBip3FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBip3FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit Bip 3 firmware");
        }
    }
}
