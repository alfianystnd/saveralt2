package id.icapps.savera.service.devices.huawei;

import cyanogenmod.providers.ThemesContract;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.devices.huawei.HuaweiCoordinator;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.service.devices.huawei.requests.GetWatchfacesList;
import id.icapps.savera.service.devices.huawei.requests.GetWatchfacesNames;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.huawei.requests.SendWatchfaceOperation;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

/* loaded from: classes3.dex */
public class HuaweiWatchfaceManager {
    Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiCoordinator.class);
    private List<Watchface.InstalledWatchfaceInfo> installedWatchfaceInfoList;
    private HuaweiSupportProvider support;
    private HashMap<String, String> watchfacesNames;

    /* loaded from: classes3.dex */
    public static class Resolution {
        Map<String, Object> map = new HashMap();

        public Resolution() {
            this.map.put("HWHD01", "390*390");
            this.map.put("HWHD02", "454*454");
            this.map.put("HWHD03", "240*120");
            this.map.put("HWHD04", "160*80");
            this.map.put("HWHD05", "460*188");
            this.map.put("HWHD06", "456*280");
            this.map.put("HWHD07", "368*194");
            this.map.put("HWHD08", "320*320");
            this.map.put("HWHD09", "466*466");
            this.map.put("HWHD10", "360*320");
            this.map.put("HWHD11", "480*336");
            this.map.put("HWHD12", "240*240");
            this.map.put("HWHD13", "480*408");
        }

        public boolean isValid(String themeVersion, String screenResolution) {
            if (!this.map.containsKey(themeVersion)) {
                return false;
            }
            String screen = this.map.get(themeVersion).toString();
            return screenResolution.equals(screen);
        }

        public String screenByThemeVersion(String themeVersion) {
            if (!this.map.containsKey(themeVersion)) {
                return "0x0";
            }
            String screen = this.map.get(themeVersion).toString();
            return screen;
        }
    }

    /* loaded from: classes3.dex */
    public static class WatchfaceDescription {
        public String author;
        public String designer;
        public String font;
        public String font_cn;
        public String screen;
        public String title;
        public String title_cn;
        public String version;

        public WatchfaceDescription(String xmlStr) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(new InputSource(new StringReader(xmlStr)));
                this.title = doc.getElementsByTagName(ThemesContract.ThemesColumns.TITLE).item(0).getTextContent();
                this.title_cn = doc.getElementsByTagName("title-cn").item(0).getTextContent();
                this.author = doc.getElementsByTagName(ThemesContract.ThemesColumns.AUTHOR).item(0).getTextContent();
                this.designer = doc.getElementsByTagName("designer").item(0).getTextContent();
                this.screen = doc.getElementsByTagName("screen").item(0).getTextContent();
                this.version = doc.getElementsByTagName(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION).item(0).getTextContent();
                this.font = doc.getElementsByTagName("font").item(0).getTextContent();
                this.font_cn = doc.getElementsByTagName("font-cn").item(0).getTextContent();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public HuaweiWatchfaceManager(HuaweiSupportProvider support) {
        this.support = support;
    }

    public void setInstalledWatchfaceInfoList(List<Watchface.InstalledWatchfaceInfo> list) {
        this.installedWatchfaceInfoList = list;
    }

    public List<Watchface.InstalledWatchfaceInfo> getInstalledWatchfaceInfoList() {
        return this.installedWatchfaceInfoList;
    }

    public void setWatchfacesNames(HashMap<String, String> map) {
        this.watchfacesNames = map;
    }

    public String getRandomName() {
        Random random = new Random();
        String res = "";
        for (int i = 0; i < 9; i++) {
            int ran = random.nextInt(9);
            res = res + String.valueOf(ran);
        }
        return res + "_1.0.0";
    }

    public static UUID toWatchfaceUUID(String id2) {
        String padded = String.format("%-32s", id2).replace(' ', 'F');
        return UUID.fromString(padded.substring(0, 8) + "-" + padded.substring(8, 12) + "-" + padded.substring(12, 16) + "-" + padded.substring(16, 20) + "-" + padded.substring(20, 32));
    }

    public static String toWatchfaceId(UUID uuid) {
        return uuid.toString().replaceAll("-", "").replaceAll("f", "").replaceAll("F", "");
    }

    public void handleWatchfaceList() {
        List<GBDeviceApp> gbDeviceApps = new ArrayList<>();
        for (Watchface.InstalledWatchfaceInfo watchfaceInfo : this.installedWatchfaceInfoList) {
            UUID uuid = toWatchfaceUUID(watchfaceInfo.fileName);
            GBDeviceApp gbDeviceApp = new GBDeviceApp(uuid, this.watchfacesNames.get(watchfaceInfo.fileName), "", "", GBDeviceApp.Type.WATCHFACE);
            gbDeviceApps.add(gbDeviceApp);
        }
        this.support.setGbWatchFaces(gbDeviceApps);
    }

    public void updateWatchfaceNames() {
        Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager.1
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiWatchfaceManager.this.handleWatchfaceList();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiWatchfaceManager.this.LOG.error("Watchface update list exception", (Throwable) e);
            }
        };
        try {
            GetWatchfacesNames getWatchfacesNames = new GetWatchfacesNames(this.support, this.installedWatchfaceInfoList);
            getWatchfacesNames.setFinalizeReq(finalizeReq);
            getWatchfacesNames.doPerform();
        } catch (IOException e) {
            this.LOG.error("Could not get watchface names", (Throwable) e);
        }
    }

    public void requestWatchfaceList() {
        Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager.2
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiWatchfaceManager.this.updateWatchfaceNames();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiWatchfaceManager.this.LOG.error("Watchface update list exception", (Throwable) e);
            }
        };
        try {
            GetWatchfacesList getWatchfacesList = new GetWatchfacesList(this.support);
            getWatchfacesList.setFinalizeReq(finalizeReq);
            getWatchfacesList.doPerform();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setWatchface(UUID uuid) {
        Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager.3
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiWatchfaceManager.this.requestWatchfaceList();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiWatchfaceManager.this.LOG.error("Watchface update list exception", (Throwable) e);
            }
        };
        try {
            SendWatchfaceOperation sendWatchfaceOperation = new SendWatchfaceOperation(this.support, getFullFileName(uuid), (byte) 1);
            sendWatchfaceOperation.setFinalizeReq(finalizeReq);
            sendWatchfaceOperation.doPerform();
        } catch (IOException e) {
            this.LOG.error("Could not set watchface ", getFullFileName(uuid), e);
        }
    }

    public void deleteWatchface(UUID uuid) {
        Request.RequestCallback finalizeReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiWatchfaceManager.4
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiWatchfaceManager.this.requestWatchfaceList();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiWatchfaceManager.this.LOG.error("Watchface update list exception", (Throwable) e);
            }
        };
        try {
            SendWatchfaceOperation sendWatchfaceOperation = new SendWatchfaceOperation(this.support, getFullFileName(uuid), (byte) 2);
            sendWatchfaceOperation.setFinalizeReq(finalizeReq);
            sendWatchfaceOperation.doPerform();
        } catch (IOException e) {
            this.LOG.error("Could not delete watchface", getFullFileName(uuid), e);
        }
    }

    private String getFullFileName(UUID uuid) {
        String name = toWatchfaceId(uuid);
        String version = "";
        Iterator<Watchface.InstalledWatchfaceInfo> it = this.installedWatchfaceInfoList.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Watchface.InstalledWatchfaceInfo watchfaceInfo = it.next();
            if (watchfaceInfo.fileName.equals(name)) {
                version = watchfaceInfo.version;
                break;
            }
        }
        String filename = name + "_" + version;
        return filename;
    }
}
