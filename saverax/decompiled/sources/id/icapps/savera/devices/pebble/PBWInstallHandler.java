package id.icapps.savera.devices.pebble;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.util.PebbleUtils;
import java.io.FileNotFoundException;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class PBWInstallHandler implements InstallHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PBWInstallHandler.class);
    private final Context mContext;
    private PBWReader mPBWReader;
    private final Uri mUri;

    public PBWInstallHandler(Uri uri, Context context) {
        this.mContext = context;
        this.mUri = uri;
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        int drawable;
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (device.getType() != DeviceType.PEBBLE || !device.isConnected()) {
            installActivity.setInfoText("Element cannot be installed");
            installActivity.setInstallEnabled(false);
            return;
        }
        String platformName = PebbleUtils.getPlatformName(device.getModel());
        try {
            this.mPBWReader = new PBWReader(this.mUri, this.mContext, platformName);
            if (!this.mPBWReader.isValid()) {
                installActivity.setInfoText("pbw/pbz is broken or incompatible with your Hardware or Firmware.");
                installActivity.setInstallEnabled(false);
                return;
            }
            GenericItem installItem = new GenericItem();
            installItem.setIcon(C1661R.drawable.ic_watchapp);
            if (this.mPBWReader.isFirmware()) {
                installItem.setIcon(C1661R.drawable.ic_firmware);
                String hwRevision = this.mPBWReader.getHWRevision();
                if (hwRevision != null && hwRevision.equals(device.getModel())) {
                    installItem.setName(this.mContext.getString(C1661R.string.pbw_installhandler_pebble_firmware, ""));
                    installItem.setDetails(this.mContext.getString(C1661R.string.pbwinstallhandler_correct_hw_revision));
                    installActivity.setInfoText(this.mContext.getString(C1661R.string.firmware_install_warning, hwRevision));
                    installActivity.setInstallEnabled(true);
                } else {
                    if (hwRevision != null) {
                        installItem.setName(this.mContext.getString(C1661R.string.pbw_installhandler_pebble_firmware, hwRevision));
                        installItem.setDetails(this.mContext.getString(C1661R.string.pbwinstallhandler_incorrect_hw_revision));
                    }
                    installActivity.setInfoText(this.mContext.getString(C1661R.string.pbw_install_handler_hw_revision_mismatch));
                    installActivity.setInstallEnabled(false);
                }
            } else {
                GBDeviceApp app = this.mPBWReader.getGBDeviceApp();
                if (app != null) {
                    installItem.setName(app.getName());
                    installItem.setDetails(this.mContext.getString(C1661R.string.pbwinstallhandler_app_item, app.getCreator(), app.getVersion()));
                    if (this.mPBWReader.isLanguage()) {
                        drawable = C1661R.drawable.ic_languagepack;
                    } else {
                        switch (app.getType()) {
                            case WATCHFACE:
                                drawable = C1661R.drawable.ic_watchface;
                                break;
                            case APP_ACTIVITYTRACKER:
                                drawable = C1661R.drawable.ic_activitytracker;
                                break;
                            default:
                                drawable = C1661R.drawable.ic_watchapp;
                                break;
                        }
                    }
                    installItem.setIcon(drawable);
                    installActivity.setInfoText(this.mContext.getString(C1661R.string.app_install_info, app.getName(), app.getVersion(), app.getCreator()));
                    installActivity.setInstallEnabled(true);
                } else {
                    installActivity.setInfoText(this.mContext.getString(C1661R.string.pbw_install_handler_unable_to_install, this.mUri.getPath()));
                    installActivity.setInstallEnabled(false);
                }
            }
            if (installItem.getName() != null) {
                installActivity.setInstallItem(installItem);
            }
        } catch (FileNotFoundException e) {
            installActivity.setInfoText("file not found");
            installActivity.setInstallEnabled(false);
        } catch (IOException e2) {
            installActivity.setInfoText("error reading file");
            installActivity.setInstallEnabled(false);
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't find top splitter block for handler:B:30:0x0101
        	at jadx.core.utils.BlockUtils.getTopSplitterForHandler(BlockUtils.java:1166)
        	at jadx.core.dex.visitors.regions.RegionMaker.processTryCatchBlocks(RegionMaker.java:1022)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:55)
        */
    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(id.icapps.savera.impl.GBDevice r10) {
        /*
            Method dump skipped, instructions count: 358
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.pebble.PBWInstallHandler.onStartInstall(id.icapps.savera.impl.GBDevice):void");
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return true;
    }
}
