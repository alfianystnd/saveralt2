package id.icapps.savera.service.devices.huami.amazfittrex;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfittrex.AmazfitTRexFWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport;
import java.io.IOException;

/* loaded from: classes11.dex */
public class AmazfitTRexSupport extends AmazfitGTSSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitTRexFWHelper(uri, context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitTRexSupport setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, true, C1661R.array.pref_trex_display_items_default);
        return this;
    }
}
