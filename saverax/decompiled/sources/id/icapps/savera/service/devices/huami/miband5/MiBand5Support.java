package id.icapps.savera.service.devices.huami.miband5;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.miband5.MiBand5FWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.miband4.MiBand4Support;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class MiBand5Support extends MiBand4Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBand5Support.class);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public MiBand5Support setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, true, C1661R.array.pref_miband5_display_items_default);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public MiBand5Support setShortcuts(TransactionBuilder builder) {
        setDisplayItemsNew(builder, true, true, C1661R.array.pref_miband5_shortcuts_default);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new MiBand5FWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean supportsSunriseSunsetWindHumidity() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public int getActivitySampleSize() {
        return 8;
    }

    @Override // id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.HuamiSupport
    public void phase3Initialize(TransactionBuilder builder) {
        super.phase3Initialize(builder);
        LOG.info("phase3Initialize...");
        if (HuamiCoordinator.getOverwriteSettingsOnConnection(getDevice().getAddress())) {
            setWorkoutActivityTypes(builder);
        }
    }
}
