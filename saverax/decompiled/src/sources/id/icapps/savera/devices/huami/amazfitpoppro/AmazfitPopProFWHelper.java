package id.icapps.savera.devices.huami.amazfitpoppro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitpoppro.AmazfitPopProFirmwareInfo;
import java.io.IOException;

/* loaded from: classes15.dex */
public class AmazfitPopProFWHelper extends HuamiFWHelper {
    public AmazfitPopProFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitPopProFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit Pop Pro firmware");
        }
    }
}
