package id.icapps.savera.devices.huami.miband4;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.miband4.MiBand4FirmwareInfo;
import java.io.IOException;

/* loaded from: classes3.dex */
public class MiBand4FWHelper extends HuamiFWHelper {
    public MiBand4FWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new MiBand4FirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Mi Band 4 firmware");
        }
    }
}
