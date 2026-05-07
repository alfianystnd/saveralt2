package id.icapps.savera.devices.miband;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import java.io.IOException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class AbstractMiBandFWInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractMiBandFWInstallHandler.class);
    private String errorMessage;
    protected AbstractMiBandFWHelper helper;
    protected final Context mContext;
    protected final Uri mUri;

    protected abstract AbstractMiBandFWHelper createHelper(Uri uri, Context context) throws IOException;

    protected abstract boolean isSupportedDeviceType(GBDevice gBDevice);

    public AbstractMiBandFWInstallHandler(Uri uri, Context context) {
        this.mUri = uri;
        this.mContext = context;
        try {
            this.helper = createHelper(uri, context);
        } catch (IOException e) {
            this.errorMessage = e.getMessage();
            LOG.warn(this.errorMessage, (Throwable) e);
        }
    }

    public Uri getUri() {
        return this.mUri;
    }

    public Context getContext() {
        return this.mContext;
    }

    public AbstractMiBandFWHelper getHelper() {
        return this.helper;
    }

    private GenericItem createInstallItem(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return new GenericItem(this.mContext.getString(C1661R.string.installhandler_firmware_name, this.mContext.getString(coordinator.getDeviceNameResource()), this.helper.getFirmwareKind(), this.helper.getHumanFirmwareVersion()));
    }

    protected String getFwUpgradeNotice() {
        return this.mContext.getString(C1661R.string.fw_upgrade_notice, this.helper.getHumanFirmwareVersion());
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!isSupportedDeviceType(device)) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_supported));
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!device.isInitialized()) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_ready));
            installActivity.setInstallEnabled(false);
            return;
        }
        try {
            this.helper.checkValid();
            DeviceCoordinator coordinator = device.getDeviceCoordinator();
            GenericItem fwItem = createInstallItem(device);
            fwItem.setIcon(coordinator.getDefaultIconResource());
            if (!this.helper.isFirmwareGenerallyCompatibleWith(device)) {
                fwItem.setDetails(this.mContext.getString(C1661R.string.miband_fwinstaller_incompatible_version));
                installActivity.setInfoText(this.mContext.getString(C1661R.string.fwinstaller_firmware_not_compatible_to_device));
                installActivity.setInstallEnabled(false);
                return;
            }
            StringBuilder builder = new StringBuilder();
            if (!this.helper.getFirmwareType().isWatchface() && !this.helper.getFirmwareType().isApp() && this.helper.getFirmwareType() != HuamiFirmwareType.AGPS_UIHH) {
                if (this.helper.isSingleFirmware()) {
                    builder.append(getFwUpgradeNotice());
                } else {
                    builder.append(this.mContext.getString(C1661R.string.fw_multi_upgrade_notice, this.helper.getHumanFirmwareVersion(), this.helper.getHumanFirmwareVersion2()));
                }
                if (this.helper.isFirmwareWhitelisted()) {
                    builder.append(StringUtils.SPACE).append(this.mContext.getString(C1661R.string.miband_firmware_known));
                    fwItem.setDetails(this.mContext.getString(C1661R.string.miband_fwinstaller_compatible_version));
                } else {
                    builder.append("  ").append(this.mContext.getString(C1661R.string.miband_firmware_unknown_warning)).append(" \n\n").append(this.mContext.getString(C1661R.string.miband_firmware_suggest_whitelist, String.valueOf(this.helper.getFirmwareVersion())));
                    fwItem.setDetails(this.mContext.getString(C1661R.string.miband_fwinstaller_untested_version));
                }
            }
            installActivity.setPreview(this.helper.getPreview());
            installActivity.setInfoText(builder.toString());
            installActivity.setInstallItem(fwItem);
            installActivity.setInstallEnabled(true);
        } catch (IllegalArgumentException ex) {
            installActivity.setInfoText(ex.getLocalizedMessage());
            installActivity.setInstallEnabled(false);
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.helper != null;
    }
}
