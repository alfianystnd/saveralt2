package id.icapps.savera.devices.huami.miband3;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.miband3.MiBand3FirmwareInfo;
import java.io.IOException;

/* loaded from: classes4.dex */
public class MiBand3FWHelper extends HuamiFWHelper {
    public MiBand3FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new MiBand3FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Mi Band 3 firmware");
        }
    }
}
