package id.icapps.savera.devices.huami.amazfittrexpro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfittrexpro.AmazfitTRexProFirmwareInfo;
import java.io.IOException;

/* loaded from: classes11.dex */
public class AmazfitTRexProFWHelper extends HuamiFWHelper {
    public AmazfitTRexProFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitTRexProFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit T-Rex Pro firmware");
        }
    }
}
