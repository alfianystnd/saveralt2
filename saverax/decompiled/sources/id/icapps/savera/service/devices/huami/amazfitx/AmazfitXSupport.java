package id.icapps.savera.service.devices.huami.amazfitx;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitband5.AmazfitBand5FWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.miband5.MiBand5Support;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class AmazfitXSupport extends MiBand5Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AmazfitXSupport.class);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitXSupport setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, true, C1661R.array.pref_amazfitband5_display_items_default);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitXSupport setShortcuts(TransactionBuilder builder) {
        setDisplayItemsNew(builder, true, true, C1661R.array.pref_amazfitband5_shortcuts_default);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitBand5FWHelper(uri, context);
    }
}
