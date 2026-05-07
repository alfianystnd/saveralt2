package id.icapps.savera.service.devices.huami.zeppe;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.zeppe.ZeppEFWHelper;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import java.io.IOException;

/* loaded from: classes6.dex */
public class ZeppESupport extends AmazfitGTRSupport {
    @Override // id.icapps.savera.service.devices.huami.amazfitgtr.AmazfitGTRSupport, id.icapps.savera.service.devices.huami.amazfitgts.AmazfitGTSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new ZeppEFWHelper(uri, context);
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
}
