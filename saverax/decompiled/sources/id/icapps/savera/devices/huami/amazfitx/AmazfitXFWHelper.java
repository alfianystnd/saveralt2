package id.icapps.savera.devices.huami.amazfitx;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitx.AmazfitXFirmwareInfo;
import java.io.IOException;

/* loaded from: classes12.dex */
public class AmazfitXFWHelper extends HuamiFWHelper {
    public AmazfitXFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitXFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit X firmware");
        }
    }
}
