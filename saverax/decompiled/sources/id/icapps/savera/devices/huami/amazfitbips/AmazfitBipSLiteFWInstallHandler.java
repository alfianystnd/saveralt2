package id.icapps.savera.devices.huami.amazfitbips;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.miband.AbstractMiBandFWHelper;
import id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import java.io.IOException;

/* loaded from: classes3.dex */
class AmazfitBipSLiteFWInstallHandler extends AbstractMiBandFWInstallHandler {
    /* JADX INFO: Access modifiers changed from: package-private */
    public AmazfitBipSLiteFWInstallHandler(Uri uri, Context context) {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected String getFwUpgradeNotice() {
        return this.mContext.getString(C1661R.string.fw_upgrade_notice_amazfitbip, this.helper.getHumanFirmwareVersion());
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected AbstractMiBandFWHelper createHelper(Uri uri, Context context) throws IOException {
        return new AmazfitBipSLiteFWHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected boolean isSupportedDeviceType(GBDevice device) {
        return device.getType() == DeviceType.AMAZFITBIPS_LITE;
    }
}
