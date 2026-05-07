package id.icapps.savera.service.devices.huami.amazfitgtr2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitgtr2.AmazfitGTR2FWHelper;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import java.io.IOException;

/* loaded from: classes4.dex */
public class AmazfitGTR2Support extends AmazfitGTRSupport {
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean supportsSunriseSunsetWindHumidity() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTR2FWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        onSetCallStateNew(callSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperation2020(uri, this);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public int getActivitySampleSize() {
        return 8;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitGTR2Support setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, false, C1661R.array.pref_gtsgtr2_display_items_default);
        return this;
    }
}
