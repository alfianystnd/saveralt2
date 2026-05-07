package id.icapps.savera.service.devices.huami.amazfitbipupro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitbipupro.AmazfitBipUProFWHelper;
import id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport;
import java.io.IOException;

/* loaded from: classes6.dex */
public class AmazfitBipUProSupport extends AmazfitBipUSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitbipu.AmazfitBipUSupport, id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitBipUProFWHelper(uri, context);
    }
}
