package id.icapps.savera.devices.divoom;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes4.dex */
public class PixooInstallHandler implements InstallHandler {
    private final Context mContext;
    private final Uri mUri;

    public PixooInstallHandler(Uri uri, Context context) {
        this.mContext = context;
        this.mUri = uri;
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return true;
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        installActivity.setInstallEnabled(true);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
    }
}
