package id.icapps.savera.devices.huami.amazfitcor2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitcor2.AmazfitCor2FirmwareInfo;
import java.io.IOException;

/* loaded from: classes7.dex */
public class AmazfitCor2FWHelper extends HuamiFWHelper {
    public AmazfitCor2FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitCor2FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a an Amazfit Cor 2 firmware");
        }
    }
}
