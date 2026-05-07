package id.icapps.savera.devices.huami.amazfitgts2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.miband.AbstractMiBandFWHelper;
import id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import java.io.IOException;

/* loaded from: classes17.dex */
class AmazfitGTS2MiniFWInstallHandler extends AbstractMiBandFWInstallHandler {
    /* JADX INFO: Access modifiers changed from: package-private */
    public AmazfitGTS2MiniFWInstallHandler(Uri uri, Context context) {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected String getFwUpgradeNotice() {
        return this.mContext.getString(C1661R.string.fw_upgrade_notice_amazfitgtr, this.helper.getHumanFirmwareVersion());
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected AbstractMiBandFWHelper createHelper(Uri uri, Context context) throws IOException {
        return new AmazfitGTS2MiniFWHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected boolean isSupportedDeviceType(GBDevice device) {
        return device.getType() == DeviceType.AMAZFITGTS2_MINI;
    }
}
