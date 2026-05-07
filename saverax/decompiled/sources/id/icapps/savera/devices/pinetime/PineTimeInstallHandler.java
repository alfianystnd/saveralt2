package id.icapps.savera.devices.pinetime;

import android.content.Context;
import android.net.Uri;
import com.google.gson.Gson;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.util.GBZipFile;
import id.icapps.savera.util.UriHelper;
import id.icapps.savera.util.ZipFileException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class PineTimeInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PineTimeInstallHandler.class);
    private static final Pattern binNameVersionPattern = Pattern.compile(".*-((?:\\d+\\.){2}\\d+).bin$");
    private final Context context;
    private InfiniTimeDFUPackage dfuPackageManifest;

    public PineTimeInstallHandler(Uri uri, Context context) {
        this.context = context;
        try {
            UriHelper uriHelper = UriHelper.get(uri, this.context);
            GBZipFile dfuPackage = new GBZipFile(uriHelper.openInputStream());
            String manifest = new String(dfuPackage.getFileFromZip("manifest.json"));
            if (!manifest.trim().isEmpty()) {
                this.dfuPackageManifest = (InfiniTimeDFUPackage) new Gson().fromJson(manifest.trim(), InfiniTimeDFUPackage.class);
            }
        } catch (ZipFileException e) {
            LOG.error("Unable to read manifest file.", (Throwable) e);
        } catch (FileNotFoundException e2) {
            LOG.error("The DFU file was not found.", (Throwable) e2);
        } catch (IOException e3) {
            LOG.error("General IO error occurred.", (Throwable) e3);
        } catch (Exception e4) {
            LOG.error("Unknown error occurred.", (Throwable) e4);
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        installActivity.setInstallEnabled(true);
        if (device.isBusy()) {
            LOG.error("Firmware cannot be installed (device busy)");
            installActivity.setInfoText("Firmware cannot be installed (device busy)");
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (device.getType() != DeviceType.PINETIME_JF || !device.isConnected()) {
            LOG.error("Firmware cannot be installed (not connected or wrong device)");
            installActivity.setInfoText("Firmware cannot be installed (not connected or wrong device)");
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!isValid()) {
            LOG.error("Firmware cannot be installed (not valid)");
            installActivity.setInfoText("Firmware cannot be installed (not valid)");
            installActivity.setInstallEnabled(false);
        }
        GenericItem installItem = new GenericItem();
        installItem.setIcon(C1661R.drawable.ic_firmware);
        installItem.setName("PineTime firmware");
        installItem.setDetails(getVersion());
        installActivity.setInfoText(this.context.getString(C1661R.string.firmware_install_warning, "(unknown)"));
        installActivity.setInstallItem(installItem);
        LOG.debug("Initialized PineTimeInstallHandler");
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return (this.dfuPackageManifest == null || this.dfuPackageManifest.manifest == null || this.dfuPackageManifest.manifest.application == null || this.dfuPackageManifest.manifest.application.bin_file == null) ? false : true;
    }

    private String getVersion() {
        String binFileName = this.dfuPackageManifest.manifest.application.bin_file;
        Matcher regexMatcher = binNameVersionPattern.matcher(binFileName);
        if (regexMatcher.matches()) {
            return regexMatcher.group(1);
        }
        return "(Unknown version)";
    }
}
