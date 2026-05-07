package id.icapps.savera.service.devices.huami.zeppos;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.huami.zeppos.ZeppOsFwHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.FileUtils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.Set;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class ZeppOsFwInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsFwInstallHandler.class);
    private final Context mContext;
    private final ZeppOsFwHelper mHelper;
    private final Uri mUri;

    public ZeppOsFwInstallHandler(Uri uri, Context context, String deviceName, Set<Integer> deviceSources) {
        this.mUri = uri;
        this.mContext = context;
        this.mHelper = new ZeppOsFwHelper(uri, context, deviceName, deviceSources);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.mHelper.isValid();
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
        if (!this.mHelper.isValid()) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_supported));
            installActivity.setInstallEnabled(false);
            return;
        }
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        GenericItem fwItem = new GenericItem(this.mContext.getString(C1661R.string.installhandler_firmware_name, device.getAliasOrName(), this.mHelper.getFirmwareType(), this.mHelper.getFirmwareVersion()));
        fwItem.setIcon(coordinator.getDefaultIconResource());
        StringBuilder sb = new StringBuilder();
        if (!this.mHelper.getFirmwareType().isWatchface() && !this.mHelper.getFirmwareType().isApp() && this.mHelper.getFirmwareType() != HuamiFirmwareType.AGPS_UIHH) {
            sb.append(this.mContext.getString(C1661R.string.fw_upgrade_notice, this.mContext.getString(C1661R.string.fw_upgrade_notice_zepp_os, this.mHelper.getFirmwareVersion(), device.getAliasOrName())));
            sb.append("  ").append(this.mContext.getString(C1661R.string.miband_firmware_unknown_warning)).append(" \n\n").append(this.mContext.getString(C1661R.string.miband_firmware_suggest_whitelist, String.valueOf(this.mHelper.getFirmwareVersion())));
            fwItem.setDetails(this.mContext.getString(C1661R.string.miband_fwinstaller_untested_version));
        }
        installActivity.setPreview(this.mHelper.getPreview());
        installActivity.setInfoText(sb.toString());
        installActivity.setInstallItem(fwItem);
        installActivity.setInstallEnabled(true);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
        boolean shouldCache = this.mHelper.getFirmwareType().isApp() || this.mHelper.getFirmwareType().isWatchface();
        if (shouldCache) {
            saveToCache(device);
        }
    }

    private void saveToCache(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        try {
            File appCacheDir = coordinator.getAppCacheDir();
            GBDeviceApp app = this.mHelper.getAppInfo();
            if (app == null) {
                LOG.warn("Unable to cache app, appInfo is null");
                return;
            }
            File appOutputFile = new File(appCacheDir, app.getUUID().toString() + coordinator.getAppFileExtension());
            try {
                appCacheDir.mkdirs();
                FileUtils.copyURItoFile(this.mContext, this.mUri, appOutputFile);
                File metadataOutputFile = new File(appCacheDir, app.getUUID().toString() + ".json");
                try {
                    Writer writer = new BufferedWriter(new FileWriter(metadataOutputFile));
                    try {
                        JSONObject appJSON = app.getJSON();
                        writer.write(appJSON.toString());
                        writer.close();
                        if (app.getPreviewImage() != null) {
                            File previewOutputFile = new File(appCacheDir, app.getUUID().toString() + "_preview.png");
                            try {
                                FileOutputStream fos = new FileOutputStream(previewOutputFile);
                                try {
                                    app.getPreviewImage().compress(Bitmap.CompressFormat.PNG, 9, fos);
                                    fos.close();
                                } finally {
                                }
                            } catch (IOException e) {
                                LOG.error("Failed to write app preview", (Throwable) e);
                            }
                        }
                    } finally {
                    }
                } catch (IOException e2) {
                    LOG.error("Failed to write app metadata", (Throwable) e2);
                }
            } catch (IOException e3) {
                LOG.error("Failed to save app to cache", (Throwable) e3);
            }
        } catch (IOException e4) {
            LOG.error("Failed to get app cache dir", (Throwable) e4);
        }
    }
}
