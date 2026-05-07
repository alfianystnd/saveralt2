package id.icapps.savera.devices.huami.amazfitgts2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitgts2.AmazfitGTS2FirmwareInfo;
import java.io.IOException;

/* loaded from: classes17.dex */
public class AmazfitGTS2FWHelper extends HuamiFWHelper {
    public AmazfitGTS2FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitGTS2FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit GTS 2 firmware");
        }
    }
}
