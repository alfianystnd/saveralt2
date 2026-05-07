package id.icapps.savera.service.devices.huawei;

import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.devices.huawei.requests.GetAppNames;
import id.icapps.savera.service.devices.huawei.requests.SendAppDelete;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiAppManager {
    static Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiAppManager.class);
    private List<App.InstalledAppInfo> installedAppList = null;
    private final HuaweiSupportProvider support;

    /* loaded from: classes3.dex */
    public static class AppConfig {
        public String bundleName;
        public String vendor;
        public String version;

        public AppConfig(String jsonStr) {
            try {
                JSONObject config = new JSONObject(jsonStr);
                this.bundleName = config.getJSONObject("app").getString("bundleName");
                this.vendor = config.getJSONObject("app").getString("vendor");
                this.version = config.getJSONObject("app").getJSONObject(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION).getString("name");
            } catch (Exception e) {
                HuaweiAppManager.LOG.error("Error decode app config", (Throwable) e);
            }
        }
    }

    public HuaweiAppManager(HuaweiSupportProvider support) {
        this.support = support;
    }

    public void setInstalledAppList(List<App.InstalledAppInfo> installedAppList) {
        this.installedAppList = installedAppList;
        handleAppList();
    }

    public void handleAppList() {
        if (this.installedAppList == null) {
            return;
        }
        List<GBDeviceApp> gbDeviceApps = new ArrayList<>();
        for (App.InstalledAppInfo appInfo : this.installedAppList) {
            UUID uuid = UUID.nameUUIDFromBytes(appInfo.packageName.getBytes());
            GBDeviceApp gbDeviceApp = new GBDeviceApp(uuid, appInfo.appName, "", appInfo.version, GBDeviceApp.Type.APP_GENERIC);
            gbDeviceApps.add(gbDeviceApp);
        }
        this.support.setGbWatchApps(gbDeviceApps);
    }

    public void requestAppList() {
        if (!this.support.getHuaweiCoordinator().supportsAppParams()) {
            return;
        }
        try {
            GetAppNames getAppNames = new GetAppNames(this.support);
            getAppNames.doPerform();
        } catch (IOException e) {
            LOG.error("Error request applications list", (Throwable) e);
        }
    }

    public boolean startApp(UUID uuid) {
        if (this.installedAppList == null) {
            return false;
        }
        for (App.InstalledAppInfo appInfo : this.installedAppList) {
            UUID appUuid = UUID.nameUUIDFromBytes(appInfo.packageName.getBytes());
            if (appUuid.equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public boolean deleteApp(UUID uuid) {
        if (this.installedAppList == null) {
            return false;
        }
        for (App.InstalledAppInfo appInfo : this.installedAppList) {
            UUID appUuid = UUID.nameUUIDFromBytes(appInfo.packageName.getBytes());
            if (appUuid.equals(uuid)) {
                try {
                    SendAppDelete sendAppDelete = new SendAppDelete(this.support, appInfo.packageName);
                    sendAppDelete.doPerform();
                    return true;
                } catch (IOException e) {
                    LOG.error("Could not delete app: " + appInfo.packageName, (Throwable) e);
                    return true;
                }
            }
        }
        return false;
    }
}
