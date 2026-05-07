package id.icapps.savera.devices.huami.miband5;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.miband5.MiBand5FirmwareInfo;
import java.io.IOException;

/* loaded from: classes17.dex */
public class MiBand5FWHelper extends HuamiFWHelper {
    public MiBand5FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new MiBand5FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Mi Band 5 firmware");
        }
    }
}
