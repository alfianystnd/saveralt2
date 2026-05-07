package id.icapps.savera.devices.huami.miband6;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.miband6.MiBand6FirmwareInfo;
import java.io.IOException;

/* loaded from: classes16.dex */
public class MiBand6FWHelper extends HuamiFWHelper {
    public MiBand6FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new MiBand6FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Mi Band 6 firmware");
        }
    }
}
