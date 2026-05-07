package id.icapps.savera.service.devices.huami.amazfitbipu;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitbipu.AmazfitBipUFWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import java.io.IOException;

/* loaded from: classes15.dex */
public class AmazfitBipUSupport extends AmazfitBipSSupport {
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected HuamiSupport setLanguage(TransactionBuilder builder) {
        return setLanguageByIdNew(builder);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean supportsSunriseSunsetWindHumidity() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitBipUFWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperation2020(uri, this);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public int getActivitySampleSize() {
        return 8;
    }
}
