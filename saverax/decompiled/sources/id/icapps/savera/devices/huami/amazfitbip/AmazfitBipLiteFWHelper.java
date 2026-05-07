package id.icapps.savera.devices.huami.amazfitbip;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipLiteFirmwareInfo;
import java.io.IOException;

/* loaded from: classes6.dex */
public class AmazfitBipLiteFWHelper extends HuamiFWHelper {
    public AmazfitBipLiteFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBipLiteFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Bip Lite firmware");
        }
    }
}
