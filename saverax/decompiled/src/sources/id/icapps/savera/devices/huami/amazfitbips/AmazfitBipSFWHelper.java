package id.icapps.savera.devices.huami.amazfitbips;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSFirmwareInfo;
import java.io.IOException;

/* loaded from: classes3.dex */
public class AmazfitBipSFWHelper extends HuamiFWHelper {
    public AmazfitBipSFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBipSFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Bip S firmware");
        }
    }
}
