package id.icapps.savera.devices.huami.amazfittrexpro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.miband.AbstractMiBandFWHelper;
import id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import java.io.IOException;

/* loaded from: classes11.dex */
class AmazfitTRexProFWInstallHandler extends AbstractMiBandFWInstallHandler {
    /* JADX INFO: Access modifiers changed from: package-private */
    public AmazfitTRexProFWInstallHandler(Uri uri, Context context) {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected String getFwUpgradeNotice() {
        return this.mContext.getString(C1661R.string.fw_upgrade_notice_amazfit_trex, this.helper.getHumanFirmwareVersion());
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected AbstractMiBandFWHelper createHelper(Uri uri, Context context) throws IOException {
        return new AmazfitTRexProFWHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected boolean isSupportedDeviceType(GBDevice device) {
        return device.getType() == DeviceType.AMAZFITTREXPRO;
    }
}
