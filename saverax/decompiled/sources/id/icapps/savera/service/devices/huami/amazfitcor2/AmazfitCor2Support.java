package id.icapps.savera.service.devices.huami.amazfitcor2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitcor2.AmazfitCor2FWHelper;
import id.icapps.savera.service.devices.huami.amazfitcor.AmazfitCorSupport;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class AmazfitCor2Support extends AmazfitCorSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AmazfitCor2Support.class);

    @Override // id.icapps.savera.service.devices.huami.amazfitcor.AmazfitCorSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitCor2FWHelper(uri, context);
    }
}
