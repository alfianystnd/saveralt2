package id.icapps.savera.devices.huami.miband2;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.miband.AbstractMiBandFWHelper;
import id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.Version;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MiBand2FWInstallHandler extends AbstractMiBandFWInstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBand2FWInstallHandler.class);

    /* JADX INFO: Access modifiers changed from: package-private */
    public MiBand2FWInstallHandler(Uri uri, Context context) {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler, id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        super.validateInstallation(installActivity, device);
        maybeAddFw53Hint(installActivity, device);
        maybeAddFontHint(installActivity);
    }

    private void maybeAddFontHint(InstallActivity installActivity) {
        HuamiFirmwareType type = getFirmwareType();
        if (type == HuamiFirmwareType.FIRMWARE) {
            String newInfoText = ((Object) installActivity.getInfoText()) + "\n\nNote: you may install Mili_pro.ft or Mili_pro.ft.en to enable text notifications.";
            installActivity.setInfoText(newInfoText);
        }
    }

    private void maybeAddFw53Hint(InstallActivity installActivity, GBDevice device) {
        Version deviceVersion;
        HuamiFirmwareType type = getFirmwareType();
        if (type == HuamiFirmwareType.FIRMWARE && (deviceVersion = getFirmwareVersionOf(device)) != null) {
            Version v53 = MiBandConst.MI2_FW_VERSION_INTERMEDIATE_UPGRADE_53;
            if (deviceVersion.compareTo(v53) < 0) {
                String vInstall = getHelper().format(getHelper().getFirmwareVersion());
                if (vInstall != null) {
                    try {
                        if (new Version(vInstall).compareTo(v53) <= 0) {
                            return;
                        }
                    } catch (IllegalArgumentException e) {
                        String newInfoText = getContext().getString(C1661R.string.mi2_fw_installhandler_fw53_hint, v53.get()) + "\n\n" + ((Object) installActivity.getInfoText()) + "\n\n" + getContext().getString(C1661R.string.error_version_check_extreme_caution, vInstall);
                        installActivity.setInfoText(newInfoText);
                        return;
                    }
                }
                String newInfoText2 = getContext().getString(C1661R.string.mi2_fw_installhandler_fw53_hint, v53.get()) + "\n\n" + ((Object) installActivity.getInfoText());
                installActivity.setInfoText(newInfoText2);
            }
        }
    }

    private Version getFirmwareVersionOf(GBDevice device) {
        String version = device.getFirmwareVersion();
        if (version == null || version.length() == 0) {
            return null;
        }
        if (version.charAt(0) == 'V') {
            version = version.substring(1);
        }
        try {
            return new Version(version);
        } catch (Exception e) {
            LOG.error("Unable to parse version: " + version);
            return null;
        }
    }

    private HuamiFirmwareType getFirmwareType() {
        AbstractMiBandFWHelper helper = getHelper();
        if (helper instanceof MiBand2FWHelper) {
            return ((MiBand2FWHelper) helper).getFirmwareInfo().getFirmwareType();
        }
        return HuamiFirmwareType.INVALID;
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected AbstractMiBandFWHelper createHelper(Uri uri, Context context) throws IOException {
        return new MiBand2FWHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWInstallHandler
    protected boolean isSupportedDeviceType(GBDevice device) {
        return device.getType() == DeviceType.MIBAND2 || device.getType() == DeviceType.MIBAND2_HRX;
    }
}
