package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.activities.appmanager.AbstractAppManagerFragment;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class FossilHRInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FossilHRInstallHandler.class);
    private FossilFileReader fossilFile;
    private final Context mContext;
    private final Uri mUri;

    /* JADX INFO: Access modifiers changed from: package-private */
    public FossilHRInstallHandler(Uri uri, Context context) {
        this.mUri = uri;
        this.mContext = context;
        try {
            this.fossilFile = new FossilFileReader(uri, this.mContext);
        } catch (IOException e) {
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (device.getType() != DeviceType.FOSSILQHYBRID || !device.isConnected() || !this.fossilFile.isValid()) {
            installActivity.setInfoText("Element cannot be installed 1, type: " + device.getType() + " device: " + device + " is connected" + device.isConnected() + " is valid file:" + this.fossilFile.isValid());
            installActivity.setInstallEnabled(false);
            return;
        }
        GenericItem installItem = new GenericItem();
        installItem.setName(this.fossilFile.getName());
        installItem.setDetails(this.fossilFile.getVersion());
        Bitmap preview = this.fossilFile.getPreview();
        if (preview != null) {
            preview = Bitmap.createScaledBitmap(preview, preview.getWidth() * 3, preview.getHeight() * 3, false);
        }
        installItem.setPreview(preview);
        if (this.fossilFile.isFirmware()) {
            installItem.setIcon(C1661R.drawable.ic_firmware);
            installActivity.setInfoText(this.mContext.getString(C1661R.string.firmware_install_warning, "(unknown)"));
        } else if (this.fossilFile.isApp()) {
            installItem.setIcon(C1661R.drawable.ic_watchapp);
            installActivity.setInfoText(this.mContext.getString(C1661R.string.app_install_info, installItem.getName(), this.fossilFile.getVersion(), "(unknown)"));
        } else if (this.fossilFile.isWatchface()) {
            installItem.setIcon(C1661R.drawable.ic_watchface);
            installActivity.setInfoText(this.mContext.getString(C1661R.string.watchface_install_info, installItem.getName(), this.fossilFile.getVersion(), "(unknown)"));
        } else {
            installActivity.setInfoText("Element cannot be installed 2");
            installActivity.setInstallEnabled(false);
            return;
        }
        installActivity.setInstallEnabled(true);
        installActivity.setInstallItem(installItem);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
        DeviceCoordinator mCoordinator = device.getDeviceCoordinator();
        LocalBroadcastManager manager = LocalBroadcastManager.getInstance(this.mContext);
        manager.sendBroadcast(new Intent(C2505GB.ACTION_SET_PROGRESS_BAR).putExtra(C2505GB.PROGRESS_BAR_INDETERMINATE, true));
        if (this.fossilFile.isFirmware()) {
            return;
        }
        saveAppInCache(this.fossilFile, this.fossilFile.getBackground(), this.fossilFile.getPreview(), mCoordinator, this.mContext);
        manager.sendBroadcast(new Intent(AbstractAppManagerFragment.ACTION_REFRESH_APPLIST));
    }

    public static boolean saveAppInCache(FossilFileReader fossilFile, Bitmap backgroundImg, Bitmap previewImg, DeviceCoordinator mCoordinator, Context mContext) {
        try {
            GBDeviceApp app = fossilFile.getGBDeviceApp();
            File destDir = mCoordinator.getAppCacheDir();
            destDir.mkdirs();
            FileUtils.copyURItoFile(mContext, fossilFile.getUri(), new File(destDir, app.getUUID().toString() + mCoordinator.getAppFileExtension()));
            File outputFile = new File(destDir, app.getUUID().toString() + ".json");
            try {
                Writer writer = new BufferedWriter(new FileWriter(outputFile));
                try {
                    LOG.info(app.getJSON().toString());
                    JSONObject appJSON = app.getJSON();
                    JSONObject appKeysJSON = fossilFile.getAppKeysJSON();
                    if (appKeysJSON != null) {
                        appJSON.put("appKeys", appKeysJSON);
                    }
                    writer.write(appJSON.toString());
                    writer.close();
                    if (backgroundImg != null) {
                        File outputFile2 = new File(destDir, app.getUUID().toString() + "_bg.png");
                        try {
                            FileOutputStream fos = new FileOutputStream(outputFile2);
                            backgroundImg.compress(Bitmap.CompressFormat.PNG, 9, fos);
                            fos.close();
                        } catch (IOException e) {
                            LOG.error("Failed to write to output file: " + e.getMessage(), (Throwable) e);
                            return false;
                        }
                    }
                    if (previewImg != null) {
                        File outputFile3 = new File(destDir, app.getUUID().toString() + "_preview.png");
                        try {
                            FileOutputStream fos2 = new FileOutputStream(outputFile3);
                            previewImg.compress(Bitmap.CompressFormat.PNG, 9, fos2);
                            fos2.close();
                            return true;
                        } catch (IOException e2) {
                            LOG.error("Failed to write to output file: " + e2.getMessage(), (Throwable) e2);
                            return false;
                        }
                    }
                    return true;
                } catch (IOException e3) {
                    LOG.error("Failed to write to output file: " + e3.getMessage(), (Throwable) e3);
                    return false;
                } catch (JSONException e4) {
                    LOG.error("Failed to load or write appKeys JSON: " + e4.getMessage(), (Throwable) e4);
                    return false;
                }
            } catch (IOException e5) {
                LOG.error("Failed to open output file: " + e5.getMessage(), (Throwable) e5);
                return false;
            }
        } catch (IOException e6) {
            LOG.error("Saving app in cache failed: " + e6.getMessage(), (Throwable) e6);
            return false;
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.fossilFile.isValid();
    }
}
