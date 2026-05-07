package id.icapps.savera.service.devices.huami.amazfitpoppro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitpoppro.AmazfitPopProFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbipupro.AmazfitBipUProSupport;
import java.io.IOException;

/* loaded from: classes9.dex */
public class AmazfitPopProSupport extends AmazfitBipUProSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitbipupro.AmazfitBipUProSupport, id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport, id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitPopProFWHelper(uri, context);
    }
}
