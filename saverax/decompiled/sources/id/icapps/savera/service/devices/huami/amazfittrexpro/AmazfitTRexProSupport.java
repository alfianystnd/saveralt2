package id.icapps.savera.service.devices.huami.amazfittrexpro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfittrexpro.AmazfitTRexProFWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport;
import java.io.IOException;

/* loaded from: classes12.dex */
public class AmazfitTRexProSupport extends AmazfitGTSSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitTRexProFWHelper(uri, context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitTRexProSupport setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, true, C1661R.array.pref_trex_pro_display_items_default);
        return this;
    }
}
