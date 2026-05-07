package id.icapps.savera.service.devices.huami.amazfitbips;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitbips.AmazfitBipSLiteFWHelper;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class AmazfitBipSLiteSupport extends AmazfitBipSSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AmazfitBipSLiteSupport.class);

    @Override // id.icapps.savera.service.devices.huami.amazfitbips.AmazfitBipSSupport, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitBipSLiteFWHelper(uri, context);
    }
}
