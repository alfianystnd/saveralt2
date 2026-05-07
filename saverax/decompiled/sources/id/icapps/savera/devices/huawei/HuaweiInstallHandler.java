package id.icapps.savera.devices.huawei;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.huawei.HuaweiAppManager;
import id.icapps.savera.service.devices.huawei.HuaweiFwHelper;
import id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class HuaweiInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiInstallHandler.class);
    private final Context context;
    protected final HuaweiFwHelper helper;
    boolean valid = false;

    public HuaweiInstallHandler(Uri uri, Context context) {
        this.context = context;
        this.helper = new HuaweiFwHelper(uri, context);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        if (!(coordinator instanceof HuaweiCoordinatorSupplier)) {
            LOG.warn("Coordinator is not a HuaweiCoordinatorSupplier: {}", coordinator.getClass());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (this.helper.isWatchface()) {
            HuaweiCoordinatorSupplier huaweiCoordinatorSupplier = (HuaweiCoordinatorSupplier) coordinator;
            HuaweiWatchfaceManager.WatchfaceDescription description = this.helper.getWatchfaceDescription();
            HuaweiWatchfaceManager.Resolution resolution = new HuaweiWatchfaceManager.Resolution();
            String deviceScreen = String.format("%d*%d", Short.valueOf(huaweiCoordinatorSupplier.getHuaweiCoordinator().getHeight()), Short.valueOf(huaweiCoordinatorSupplier.getHuaweiCoordinator().getWidth()));
            this.valid = resolution.isValid(description.screen, deviceScreen);
            installActivity.setInstallEnabled(true);
            GenericItem installItem = new GenericItem();
            if (this.helper.getPreviewBitmap() != null) {
                installItem.setPreview(this.helper.getPreviewBitmap());
            }
            installItem.setName(description.title);
            installActivity.setInstallItem(installItem);
            if (device.isBusy()) {
                LOG.error("Firmware cannot be installed (device busy)");
                installActivity.setInfoText("Firmware cannot be installed (device busy)");
                installActivity.setInfoText(device.getBusyTask());
                installActivity.setInstallEnabled(false);
                return;
            }
            if (!device.isConnected()) {
                LOG.error("Firmware cannot be installed (not connected or wrong device)");
                installActivity.setInfoText("Firmware cannot be installed (not connected or wrong device)");
                installActivity.setInstallEnabled(false);
                return;
            } else if (!this.valid) {
                LOG.error("Watchface cannot be installed");
                installActivity.setInfoText(this.context.getString(C1661R.string.watchface_resolution_doesnt_match, resolution.screenByThemeVersion(description.screen), deviceScreen));
                installActivity.setInstallEnabled(false);
                return;
            } else {
                installItem.setDetails(description.version);
                installItem.setIcon(C1661R.drawable.ic_watchface);
                installActivity.setInfoText(this.context.getString(C1661R.string.watchface_install_info, installItem.getName(), description.version, description.author));
                LOG.debug("Initialized HuaweiInstallHandler");
                return;
            }
        }
        if (this.helper.isAPP()) {
            HuaweiAppManager.AppConfig config = this.helper.getAppConfig();
            this.valid = true;
            installActivity.setInstallEnabled(true);
            GenericItem installItem2 = new GenericItem();
            if (this.helper.getPreviewBitmap() != null) {
                installItem2.setPreview(this.helper.getPreviewBitmap());
            }
            installItem2.setName(config.bundleName);
            installActivity.setInstallItem(installItem2);
            if (device.isBusy()) {
                LOG.error("Firmware cannot be installed (device busy)");
                installActivity.setInfoText("Firmware cannot be installed (device busy)");
                installActivity.setInfoText(device.getBusyTask());
                installActivity.setInstallEnabled(false);
                return;
            }
            if (!device.isConnected()) {
                LOG.error("Firmware cannot be installed (not connected or wrong device)");
                installActivity.setInfoText("Firmware cannot be installed (not connected or wrong device)");
                installActivity.setInstallEnabled(false);
            } else if (!this.valid) {
                LOG.error("App cannot be installed");
                installActivity.setInstallEnabled(false);
            } else {
                installItem2.setDetails(config.version);
                installItem2.setIcon(C1661R.drawable.ic_watchapp);
                installActivity.setInfoText(this.context.getString(C1661R.string.app_install_info, installItem2.getName(), config.version, config.vendor));
                LOG.debug("Initialized HuaweiInstallHandler");
            }
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.helper.isValid();
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
        this.helper.unsetFwBytes();
    }
}
