package id.icapps.savera.activities.appmanager;

import id.icapps.savera.impl.GBDeviceApp;
import java.util.List;

/* loaded from: classes5.dex */
public class AppManagerFragmentCache extends AbstractAppManagerFragment {
    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    public void refreshList() {
        this.appList.clear();
        List<GBDeviceApp> cachedApps = getCachedApps(null);
        sortAppList(cachedApps);
        this.appList.addAll(cachedApps);
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected boolean isCacheManager() {
        return true;
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected List<GBDeviceApp> getSystemAppsInCategory() {
        return null;
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    public String getSortFilename() {
        return this.mCoordinator.getAppCacheSortFilename();
    }

    @Override // id.icapps.savera.activities.appmanager.AbstractAppManagerFragment
    protected boolean filterApp(GBDeviceApp gbDeviceApp) {
        return true;
    }
}
