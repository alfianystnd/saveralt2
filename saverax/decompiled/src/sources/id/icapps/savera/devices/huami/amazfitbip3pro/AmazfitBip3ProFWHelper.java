package id.icapps.savera.devices.huami.amazfitbip3pro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbip3pro.AmazfitBip3ProFirmwareInfo;
import java.io.IOException;

/* loaded from: classes5.dex */
public class AmazfitBip3ProFWHelper extends HuamiFWHelper {
    public AmazfitBip3ProFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBip3ProFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit Bip 3 Pro firmware");
        }
    }
}
