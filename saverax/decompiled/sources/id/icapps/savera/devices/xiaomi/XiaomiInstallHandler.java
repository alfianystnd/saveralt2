package id.icapps.savera.devices.xiaomi;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;

/* loaded from: classes11.dex */
public class XiaomiInstallHandler implements InstallHandler {
    protected final XiaomiFWHelper helper;
    protected final Context mContext;
    protected final Uri mUri;

    public XiaomiInstallHandler(Uri uri, Context context) {
        this.mUri = uri;
        this.mContext = context;
        this.helper = new XiaomiFWHelper(uri, context);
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
            Bitmap preview = this.helper.getWatchfacePreview();
            if (preview != null) {
                installItem.setPreview(preview);
            }
        } else if (this.helper.isFirmware()) {
            installItem.setIcon(C1661R.drawable.ic_firmware);
            installItem.setName(this.mContext.getString(C1661R.string.kind_firmware));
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
