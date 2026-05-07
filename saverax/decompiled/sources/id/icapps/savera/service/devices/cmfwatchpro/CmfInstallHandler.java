package id.icapps.savera.service.devices.cmfwatchpro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;

/* loaded from: classes6.dex */
public class CmfInstallHandler implements InstallHandler {
    protected final CmfFwHelper helper;
    protected final Context mContext;
    protected final Uri mUri;

    public CmfInstallHandler(Uri uri, Context context) {
        this.mUri = uri;
        this.mContext = context;
        this.helper = new CmfFwHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.helper.isValid();
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!device.isInitialized()) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_ready));
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!this.helper.isValid()) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_supported));
            installActivity.setInstallEnabled(false);
            return;
        }
        GenericItem installItem = new GenericItem();
        if (this.helper.isWatchface()) {
            installItem.setIcon(C1661R.drawable.ic_watchface);
            installItem.setName(this.mContext.getString(C1661R.string.kind_watchface));
        } else if (this.helper.isFirmware()) {
            installItem.setIcon(C1661R.drawable.ic_firmware);
            installItem.setName(this.mContext.getString(C1661R.string.kind_firmware));
        } else if (this.helper.isAgps()) {
            installItem.setIcon(C1661R.drawable.ic_firmware);
            installItem.setName(this.mContext.getString(C1661R.string.kind_agps_bundle));
        } else {
            installItem.setIcon(C1661R.drawable.ic_device_unknown);
            installItem.setName(this.mContext.getString(C1661R.string.kind_invalid));
        }
        installItem.setDetails(this.helper.getDetails());
        installActivity.setInfoText(this.mContext.getString(C1661R.string.firmware_install_warning, "(unknown)"));
        installActivity.setInstallItem(installItem);
        installActivity.setInstallEnabled(true);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
        this.helper.unsetFwBytes();
    }
}
