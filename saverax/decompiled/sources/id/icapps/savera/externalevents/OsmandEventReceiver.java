package id.icapps.savera.externalevents;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.RemoteException;
import android.view.KeyEvent;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.osmand.aidlapi.IOsmAndAidlCallback;
import net.osmand.aidlapi.IOsmAndAidlInterface;
import net.osmand.aidlapi.gpx.AGpxBitmap;
import net.osmand.aidlapi.navigation.ADirectionInfo;
import net.osmand.aidlapi.navigation.ANavigationUpdateParams;
import net.osmand.aidlapi.navigation.ANavigationVoiceRouterMessageParams;
import net.osmand.aidlapi.navigation.OnVoiceNavigationParams;
import net.osmand.aidlapi.search.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class OsmandEventReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) OsmandEventReceiver.class);
    private final Application app;
    private IOsmAndAidlInterface mIOsmAndAidlInterface;
    private NavigationInfoSpec navigationInfoSpec = new NavigationInfoSpec();
    private final IOsmAndAidlCallback.Stub mIOsmAndAidlCallback = new IOsmAndAidlCallback.Stub() { // from class: id.icapps.savera.externalevents.OsmandEventReceiver.1
        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onSearchComplete(List<SearchResult> resultSet) {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onUpdate() {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onAppInitialized() {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onGpxBitmapCreated(AGpxBitmap bitmap) {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void updateNavigationInfo(ADirectionInfo directionInfo) {
            OsmandEventReceiver.this.navigationInfoSpec.nextAction = directionInfo.getTurnType();
            OsmandEventReceiver.this.navigationInfoSpec.distanceToTurn = directionInfo.getDistanceTo() + "m";
            if (OsmandEventReceiver.this.shouldSendNavigation()) {
                GBApplication.deviceService().onSetNavigationInfo(OsmandEventReceiver.this.navigationInfoSpec);
            }
            OsmandEventReceiver.LOG.debug("Distance: {}, turnType: {}", Integer.valueOf(directionInfo.getDistanceTo()), Integer.valueOf(directionInfo.getTurnType()));
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onContextMenuButtonClicked(int buttonId, String pointId, String layerId) {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onVoiceRouterNotify(OnVoiceNavigationParams params) {
            List<String> played = params.getPlayed();
            Iterator<String> it = played.iterator();
            if (it.hasNext()) {
                String instuction = it.next();
                OsmandEventReceiver.this.navigationInfoSpec.instruction = instuction;
                OsmandEventReceiver.LOG.debug("instruction: {}", instuction);
            }
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onKeyEvent(KeyEvent keyEvent) {
        }
    };
    private final ServiceConnection mConnection = new ServiceConnection() { // from class: id.icapps.savera.externalevents.OsmandEventReceiver.2
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            OsmandEventReceiver.this.mIOsmAndAidlInterface = IOsmAndAidlInterface.Stub.asInterface(service);
            OsmandEventReceiver.LOG.info("OsmAnd service connected");
            OsmandEventReceiver.this.registerForNavigationUpdates(true, 6666L);
            OsmandEventReceiver.this.registerForVoiceRouterMessages(true, 6667L);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            OsmandEventReceiver.this.mIOsmAndAidlInterface = null;
            OsmandEventReceiver.LOG.info("OsmAnd service disconnected");
        }
    };

    public OsmandEventReceiver(Application application) {
        this.app = application;
        if (!bindService()) {
            LOG.warn("Could not bind to OsmAnd");
        }
    }

    private boolean bindService() {
        if (this.mIOsmAndAidlInterface != null) {
            return true;
        }
        List<CharSequence> installedOsmandPackages = findInstalledOsmandPackages();
        if (installedOsmandPackages.isEmpty()) {
            LOG.warn("OsmAnd is not installed");
            return false;
        }
        Prefs prefs = GBApplication.getPrefs();
        String packageName = prefs.getString("pref_key_osmand_packagename", "autodetect");
        if (packageName.equals("autodetect")) {
            packageName = installedOsmandPackages.get(0).toString();
        }
        Intent intent = new Intent("net.osmand.aidl.OsmandAidlServiceV2");
        intent.setPackage(packageName);
        boolean res = this.app.bindService(intent, this.mConnection, 1);
        if (res) {
            LOG.info("Bound to OsmAnd service (package " + packageName + ")");
            return true;
        }
        LOG.warn("Could not bind to OsmAnd service (package " + packageName + ")");
        return false;
    }

    public void cleanupResources() {
        if (this.mIOsmAndAidlInterface != null) {
            this.app.unbindService(this.mConnection);
        }
    }

    public long registerForNavigationUpdates(boolean subscribeToUpdates, long callbackId) {
        if (this.mIOsmAndAidlInterface != null) {
            try {
                ANavigationUpdateParams params = new ANavigationUpdateParams();
                params.setCallbackId(callbackId);
                params.setSubscribeToUpdates(subscribeToUpdates);
                return this.mIOsmAndAidlInterface.registerForNavigationUpdates(params, this.mIOsmAndAidlCallback);
            } catch (RemoteException e) {
                LOG.error("could not subscribe to navigation updates", (Throwable) e);
                return -1L;
            }
        }
        return -1L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldSendNavigation() {
        PowerManager powermanager;
        Prefs prefs = GBApplication.getPrefs();
        boolean navigationForward = prefs.getBoolean("navigation_forward", true);
        boolean navigationOsmAnd = prefs.getBoolean("navigation_app_osmand", true);
        if (!navigationForward || !navigationOsmAnd) {
            return false;
        }
        boolean navigationScreenOn = prefs.getBoolean("nagivation_screen_on", true);
        if (navigationScreenOn || (powermanager = (PowerManager) this.app.getSystemService("power")) == null || !powermanager.isScreenOn()) {
            return true;
        }
        LOG.info("Not forwarding navigation instructions, screen seems to be on and settings do not allow this");
        return false;
    }

    public long registerForVoiceRouterMessages(boolean subscribeToUpdates, long callbackId) {
        ANavigationVoiceRouterMessageParams params = new ANavigationVoiceRouterMessageParams();
        params.setCallbackId(callbackId);
        params.setSubscribeToUpdates(subscribeToUpdates);
        if (this.mIOsmAndAidlInterface != null) {
            try {
                return this.mIOsmAndAidlInterface.registerForVoiceRouterMessages(params, this.mIOsmAndAidlCallback);
            } catch (RemoteException e) {
                LOG.error("could not register for voice router messages", (Throwable) e);
                return -1L;
            }
        }
        return -1L;
    }

    public List<CharSequence> findInstalledOsmandPackages() {
        List<CharSequence> installedPackages = new ArrayList<>();
        for (String knownPackage : this.app.getBaseContext().getResources().getStringArray(C1661R.array.osmand_package_names)) {
            if (isPackageInstalled(knownPackage)) {
                installedPackages.add(knownPackage);
            }
        }
        return installedPackages;
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            return this.app.getBaseContext().getPackageManager().getApplicationInfo(packageName, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
