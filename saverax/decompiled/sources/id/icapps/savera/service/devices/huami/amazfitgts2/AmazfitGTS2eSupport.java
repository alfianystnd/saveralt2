package id.icapps.savera.service.devices.huami.amazfitgts2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgts2.AmazfitGTS2eFWHelper;
import java.io.IOException;

/* loaded from: classes3.dex */
public class AmazfitGTS2eSupport extends AmazfitGTS2Support {
    @Override // id.icapps.savera.service.devices.huami.amazfitgts2.AmazfitGTS2Support, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTS2eFWHelper(uri, context);
    }
}
