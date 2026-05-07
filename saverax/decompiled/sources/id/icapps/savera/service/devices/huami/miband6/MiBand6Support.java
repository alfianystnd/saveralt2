package id.icapps.savera.service.devices.huami.miband6;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.miband6.MiBand6FWHelper;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.miband5.MiBand5Support;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class MiBand6Support extends MiBand5Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBand6Support.class);

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        CallSpec callSpec = new CallSpec();
        callSpec.command = start ? 2 : 6;
        callSpec.name = GBApplication.DATABASE_NAME;
        onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperation2020(uri, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public MiBand6Support setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, true, C1661R.array.pref_miband6_display_items_default);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public MiBand6Support setShortcuts(TransactionBuilder builder) {
        setDisplayItemsNew(builder, true, true, C1661R.array.pref_miband6_shortcuts_default);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new MiBand6FWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean supportsSunriseSunsetWindHumidity() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.HuamiSupport
    public int getActivitySampleSize() {
        return 8;
    }
}
