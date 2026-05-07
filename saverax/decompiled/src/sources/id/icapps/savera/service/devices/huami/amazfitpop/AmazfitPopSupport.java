package id.icapps.savera.service.devices.huami.amazfitpop;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitpop.AmazfitPopFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport;
import java.io.IOException;

/* loaded from: classes4.dex */
public class AmazfitPopSupport extends AmazfitBipUSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport, id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitPopFWHelper(uri, context);
    }
}
