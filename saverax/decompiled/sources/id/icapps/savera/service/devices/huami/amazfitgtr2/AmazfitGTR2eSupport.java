package id.icapps.savera.service.devices.huami.amazfitgtr2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgtr2.AmazfitGTR2eFWHelper;
import java.io.IOException;

/* loaded from: classes4.dex */
public class AmazfitGTR2eSupport extends AmazfitGTR2Support {
    @Override // id.icapps.savera.service.devices.huami.amazfitgtr2.AmazfitGTR2Support, id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTR2eFWHelper(uri, context);
    }
}
