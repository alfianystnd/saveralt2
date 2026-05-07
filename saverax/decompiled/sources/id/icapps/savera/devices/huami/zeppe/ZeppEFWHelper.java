package id.icapps.savera.devices.huami.zeppe;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.zeppe.ZeppEFirmwareInfo;
import java.io.IOException;

/* loaded from: classes4.dex */
public class ZeppEFWHelper extends HuamiFWHelper {
    public ZeppEFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new ZeppEFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not a Zepp E firmware");
        }
    }
}
