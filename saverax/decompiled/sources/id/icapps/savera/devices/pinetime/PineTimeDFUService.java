package id.icapps.savera.devices.pinetime;

import android.app.Activity;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.activities.FwAppInstallerActivity;
import no.nordicsemi.android.dfu.DfuBaseService;

/* loaded from: classes17.dex */
public class PineTimeDFUService extends DfuBaseService {
    @Override // no.nordicsemi.android.dfu.DfuBaseService
    protected Class<? extends Activity> getNotificationTarget() {
        return FwAppInstallerActivity.class;
    }

    @Override // no.nordicsemi.android.dfu.DfuBaseService
    protected boolean isDebug() {
        return BuildConfig.DEBUG;
    }
}
