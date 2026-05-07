package id.icapps.savera.activities.appmanager;

import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.DeviceType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/* loaded from: classes5.dex */
public class AppManagerFragmentInstalledWatchfaces extends AbstractAppManagerFragment {
    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected List<GBDeviceApp> getSystemAppsInCategory() {
        List<GBDeviceApp> systemWatchfaces = new ArrayList<>();
        if (this.mGBDevice.getType() != DeviceType.PEBBLE) {
            return systemWatchfaces;
        }
        systemWatchfaces.add(new GBDeviceApp(UUID.fromString("8f3c8686-31a1-4f5f-91f5-01600c9bdc59"), "Tic Toc (System)", "Pebble Inc.", "", GBDeviceApp.Type.WATCHFACE_SYSTEM));
        systemWatchfaces.add(new GBDeviceApp(UUID.fromString("3af858c3-16cb-4561-91e7-f1ad2df8725f"), "Kickstart (System)", "Pebble Inc.", "", GBDeviceApp.Type.WATCHFACE_SYSTEM));
        return systemWatchfaces;
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected boolean isCacheManager() {
        return false;
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected String getSortFilename() {
        return this.mGBDevice.getAddress() + ".watchfaces";
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    public void onChangedAppOrder() {
        super.onChangedAppOrder();
        sendOrderToDevice(this.mGBDevice.getAddress() + ".watchapps");
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected boolean filterApp(GBDeviceApp gbDeviceApp) {
        if (gbDeviceApp.getType() == GBDeviceApp.Type.WATCHFACE) {
            return true;
        }
        return false;
    }
}
