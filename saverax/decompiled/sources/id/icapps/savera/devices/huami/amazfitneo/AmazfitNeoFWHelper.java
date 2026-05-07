package id.icapps.savera.devices.huami.amazfitneo;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.service.devices.huami.amazfitneo.AmazfitNeoFirmwareInfo;
import java.io.IOException;

/* loaded from: classes14.dex */
public class AmazfitNeoFWHelper extends HuamiFWHelper {
    public AmazfitNeoFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = new AmazfitNeoFirmwareInfo(wholeFirmwareBytes);
        if (!this.firmwareInfo.isHeaderValid()) {
            throw new IllegalArgumentException("Not an Amazfit Neo firmware");
        }
    }
}
