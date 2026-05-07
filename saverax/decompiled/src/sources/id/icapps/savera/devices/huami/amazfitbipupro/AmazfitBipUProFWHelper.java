package id.icapps.savera.devices.huami.amazfitbipupro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbipupro.AmazfitBipUProFirmwareInfo;
import java.io.IOException;

/* loaded from: classes11.dex */
public class AmazfitBipUProFWHelper extends HuamiFWHelper {
    public AmazfitBipUProFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitBipUProFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Bip U Pro firmware");
        }
    }
}
