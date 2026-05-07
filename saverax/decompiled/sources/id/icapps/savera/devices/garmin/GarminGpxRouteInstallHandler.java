package id.icapps.savera.devices.garmin;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.devices.vivomovehr.GarminCapability;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.garmin.fit.GpxRouteFileConverter;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class GarminGpxRouteInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminGpxRouteInstallHandler.class);
    private GpxRouteFileConverter gpxRouteFileConverter;
    protected final Context mContext;
    public byte[] rawBytes;

    public GarminGpxRouteInstallHandler(Uri uri, Context context) {
        this.mContext = context;
        try {
            UriHelper uriHelper = UriHelper.get(uri, context);
            try {
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                try {
                    this.rawBytes = FileUtils.readAll(in, 1048576L);
                    GpxRouteFileConverter gpxRouteFileConverter1 = new GpxRouteFileConverter(this.rawBytes);
                    if (gpxRouteFileConverter1.isValid()) {
                        this.gpxRouteFileConverter = gpxRouteFileConverter1;
                    }
                    in.close();
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Failed to read file", (Throwable) e);
            }
        } catch (IOException e2) {
            LOG.error("Failed to get uri", (Throwable) e2);
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.gpxRouteFileConverter != null;
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        if (!(coordinator instanceof GarminCoordinator)) {
            LOG.warn("Coordinator is not a GarminCoordinator: {}", coordinator.getClass());
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_supported));
            installActivity.setInstallEnabled(false);
            return;
        }
        GarminCoordinator garminCoordinator = (GarminCoordinator) coordinator;
        if (!garminCoordinator.supports(device, GarminCapability.COURSE_DOWNLOAD)) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_supported));
            installActivity.setInstallEnabled(false);
            return;
        }
        if (!device.isInitialized()) {
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwapp_install_device_not_ready));
            installActivity.setInstallEnabled(false);
            return;
        }
        GenericItem fwItem = createInstallItem(device);
        fwItem.setIcon(coordinator.getDefaultIconResource());
        if (this.gpxRouteFileConverter == null) {
            fwItem.setDetails(this.mContext.getString(C1661R.string.miband_fwinstaller_incompatible_version));
            installActivity.setInfoText(this.mContext.getString(C1661R.string.fwinstaller_firmware_not_compatible_to_device));
            installActivity.setInstallEnabled(false);
        } else {
            StringBuilder builder = new StringBuilder();
            String gpxRoute = this.mContext.getString(C1661R.string.kind_gpx_route);
            builder.append(this.mContext.getString(C1661R.string.fw_upgrade_notice, gpxRoute));
            installActivity.setInfoText(builder.toString());
            installActivity.setInstallItem(fwItem);
            installActivity.setInstallEnabled(true);
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
    }

    public GpxRouteFileConverter getGpxRouteFileConverter() {
        return this.gpxRouteFileConverter;
    }

    private GenericItem createInstallItem(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        String firmwareName = this.mContext.getString(C1661R.string.installhandler_firmware_name, this.mContext.getString(coordinator.getDeviceNameResource()), this.mContext.getString(C1661R.string.kind_gpx_route), this.gpxRouteFileConverter.getName());
        return new GenericItem(firmwareName);
    }
}
