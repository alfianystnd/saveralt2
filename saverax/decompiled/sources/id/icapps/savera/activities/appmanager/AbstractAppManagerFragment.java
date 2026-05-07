package id.icapps.savera.activities.appmanager;

import android.R;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ExternalPebbleJSActivity;
import id.icapps.savera.adapter.GBDeviceAppAdapter;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.qhybrid.FossilFileReader;
import id.icapps.savera.devices.qhybrid.FossilHRInstallHandler;
import id.icapps.savera.devices.qhybrid.QHybridConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.pebble.PebbleProtocol;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GridAutoFitLayoutManager;
import id.icapps.savera.util.Version;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public abstract class AbstractAppManagerFragment extends Fragment {
    public static final String ACTION_REFRESH_APPLIST = "id.icapps.savera.appmanager.action.refresh_applist";
    private static final int CHILD_ACTIVITY_WATCHFACE_EDITOR = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractAppManagerFragment.class);
    private ItemTouchHelper appManagementTouchHelper;
    private GBDeviceAppAdapter mGBDeviceAppAdapter;
    private Class<? extends Activity> watchfaceDesignerActivity;
    protected final List<GBDeviceApp> appList = new ArrayList();
    protected GBDevice mGBDevice = null;
    protected DeviceCoordinator mCoordinator = null;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            switch (action.hashCode()) {
                case -1468183821:
                    if (action.equals(QHybridSupport.QHYBRID_ACTION_DOWNLOADED_FILE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -606881742:
                    if (action.equals(AbstractAppManagerFragment.ACTION_REFRESH_APPLIST)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    if (intent.hasExtra("app_count")) {
                        AbstractAppManagerFragment.LOG.info("got app info from device");
                        if (!AbstractAppManagerFragment.this.isCacheManager()) {
                            AbstractAppManagerFragment.LOG.info("will refresh list based on data from device");
                            AbstractAppManagerFragment.this.refreshListFromDevice(intent);
                        }
                    } else if (AbstractAppManagerFragment.this.mCoordinator.supportsAppListFetching()) {
                        AbstractAppManagerFragment.this.refreshList();
                    } else if (AbstractAppManagerFragment.this.isCacheManager()) {
                        AbstractAppManagerFragment.this.refreshList();
                    }
                    AbstractAppManagerFragment.this.mGBDeviceAppAdapter.notifyDataSetChanged();
                    return;
                case 1:
                    if (!intent.getBooleanExtra("EXTRA_SUCCESS", false)) {
                        AbstractAppManagerFragment.LOG.warn("wapp download was not successful");
                        C2505GB.toast(context.getString(C1661R.string.appmanager_download_app_error), 1, 3);
                        return;
                    }
                    if (intent.getBooleanExtra("EXTRA_TOCACHE", false)) {
                        String path = intent.getStringExtra("EXTRA_PATH");
                        String name = intent.getStringExtra("EXTRA_NAME");
                        AbstractAppManagerFragment.LOG.info("Attempting to add downloaded app " + name + " to cache");
                        try {
                            FossilFileReader fileReader = new FossilFileReader(Uri.fromFile(new File(path)), context);
                            if (FossilHRInstallHandler.saveAppInCache(fileReader, fileReader.getBackground(), fileReader.getPreview(), AbstractAppManagerFragment.this.mCoordinator, context)) {
                                AbstractAppManagerFragment.LOG.info("Successfully moved downloaded app " + name + " to cache");
                                C2505GB.toast(String.format(context.getString(C1661R.string.appmanager_downloaded_to_cache), name), 1, 1);
                                if (AbstractAppManagerFragment.this.isCacheManager()) {
                                    AbstractAppManagerFragment.this.refreshList();
                                    AbstractAppManagerFragment.this.mGBDeviceAppAdapter.notifyDataSetChanged();
                                }
                                new File(path).delete();
                                return;
                            }
                            AbstractAppManagerFragment.LOG.warn("Parsing downloaded wapp was not successful");
                            C2505GB.toast(context.getString(C1661R.string.appmanager_download_app_error), 1, 3);
                            return;
                        } catch (IOException e) {
                            AbstractAppManagerFragment.LOG.warn("Could not find downloaded wapp", (Throwable) e);
                            return;
                        }
                    }
                    return;
                default:
                    return;
            }
        }
    };

    protected abstract boolean filterApp(GBDeviceApp gBDeviceApp);

    protected abstract String getSortFilename();

    protected abstract List<GBDeviceApp> getSystemAppsInCategory();

    protected abstract boolean isCacheManager();

    public void startDragging(RecyclerView.ViewHolder viewHolder) {
        this.appManagementTouchHelper.startDrag(viewHolder);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onChangedAppOrder() {
        List<UUID> uuidList = new ArrayList<>();
        for (GBDeviceApp gbDeviceApp : this.mGBDeviceAppAdapter.getAppList()) {
            uuidList.add(gbDeviceApp.getUUID());
        }
        AppManagerActivity.rewriteAppOrderFile(getSortFilename(), uuidList);
    }

    protected void refreshList() {
        this.appList.clear();
        ArrayList<UUID> uuids = AppManagerActivity.getUuidsFromFile(getSortFilename());
        List<GBDeviceApp> systemApps = getSystemAppsInCategory();
        boolean needsRewrite = false;
        for (GBDeviceApp systemApp : systemApps) {
            if (!uuids.contains(systemApp.getUUID())) {
                uuids.add(systemApp.getUUID());
                needsRewrite = true;
            }
        }
        if (needsRewrite) {
            AppManagerActivity.rewriteAppOrderFile(getSortFilename(), uuids);
        }
        this.appList.addAll(getCachedApps(uuids));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshListFromDevice(Intent intent) {
        String appCreator;
        String appCreator2;
        Map<UUID, GBDeviceApp> cachedAppsMap = getCachedAppsMap(null);
        this.appList.clear();
        int appCount = intent.getIntExtra("app_count", 0);
        for (int i = 0; i < appCount; i++) {
            String appName = intent.getStringExtra("app_name" + i);
            String appCreator3 = intent.getStringExtra("app_creator" + i);
            String appVersion = intent.getStringExtra("app_version" + i);
            UUID uuid = UUID.fromString(intent.getStringExtra(DeviceService.EXTRA_APP_UUID + i));
            GBDeviceApp.Type appType = GBDeviceApp.Type.values()[intent.getIntExtra("app_type" + i, 0)];
            Bitmap previewImage = getAppPreviewImage(uuid.toString());
            GBDeviceApp cachedApp = cachedAppsMap.get(uuid);
            if (cachedApp != null) {
                if (StringUtils.isBlank(appName)) {
                    appName = cachedApp.getName();
                }
                if (!StringUtils.isBlank(appCreator3)) {
                    appCreator = appCreator3;
                    appCreator2 = appName;
                } else {
                    appCreator = cachedApp.getCreator();
                    appCreator2 = appName;
                }
            } else if (!StringUtils.isBlank(appName)) {
                appCreator = appCreator3;
                appCreator2 = appName;
            } else {
                appCreator = appCreator3;
                appCreator2 = uuid.toString();
            }
            GBDeviceApp app = new GBDeviceApp(uuid, appCreator2, appCreator, appVersion, appType, previewImage);
            app.setOnDevice(true);
            if (this.mGBDevice.getType() == DeviceType.FOSSILQHYBRID) {
                if (app.getType() == GBDeviceApp.Type.WATCHFACE && !QHybridConstants.HYBRIDHR_WATCHFACE_VERSION.equals(appVersion)) {
                    app.setUpToDate(false);
                }
                try {
                    if (app.getType() == GBDeviceApp.Type.APP_GENERIC && new Version(app.getVersion()).smallerThan(new Version(QHybridConstants.KNOWN_WAPP_VERSIONS.get(app.getName())))) {
                        app.setUpToDate(false);
                    }
                } catch (IllegalArgumentException e) {
                    LOG.warn("App JSON: " + app.getJSON().toString());
                    LOG.warn("Couldn't read app version", (Throwable) e);
                }
            }
            if (filterApp(app)) {
                this.appList.add(app);
            }
        }
        if (this.mGBDevice.getType() == DeviceType.FOSSILQHYBRID) {
            List<GBDeviceApp> systemApps = getSystemAppsInCategory();
            for (GBDeviceApp systemApp : systemApps) {
                this.appList.add(systemApp);
            }
        }
    }

    private Bitmap getAppPreviewImage(String name) {
        try {
            File cacheDir = this.mCoordinator.getAppCacheDir();
            File previewImgFile = new File(cacheDir, name + "_preview.png");
            if (!previewImgFile.exists()) {
                return null;
            }
            Bitmap previewImage = BitmapFactory.decodeFile(previewImgFile.getAbsolutePath());
            return previewImage;
        } catch (IOException e) {
            LOG.warn("Couldn't load watch app preview image", (Throwable) e);
            return null;
        }
    }

    protected Map<UUID, GBDeviceApp> getCachedAppsMap(List<UUID> uuids) {
        List<GBDeviceApp> cachedApps = getCachedApps(uuids);
        Map<UUID, GBDeviceApp> cachedAppsMap = new HashMap<>();
        for (GBDeviceApp cachedApp : cachedApps) {
            cachedAppsMap.put(cachedApp.getUUID(), cachedApp);
        }
        return cachedAppsMap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x023b, code lost:
    
        if (r30.mGBDevice == null) goto L91;
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x0247, code lost:
    
        if (id.icapps.savera.util.PebbleUtils.hasHealth(r30.mGBDevice.getModel()) == false) goto L78;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:0x0253, code lost:
    
        if (r9.equals(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_PEBBLE_HEALTH.toString()) == false) goto L78;
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x0255, code lost:
    
        r0.add(new id.icapps.savera.impl.GBDeviceApp(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_PEBBLE_HEALTH, "Health (System)", "Pebble Inc.", "", id.icapps.savera.impl.GBDeviceApp.Type.APP_SYSTEM));
     */
    /* JADX WARN: Code restructure failed: missing block: B:62:0x0275, code lost:
    
        if (id.icapps.savera.util.PebbleUtils.hasHRM(r30.mGBDevice.getModel()) == false) goto L83;
     */
    /* JADX WARN: Code restructure failed: missing block: B:64:0x0281, code lost:
    
        if (r9.equals(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_WORKOUT.toString()) == false) goto L83;
     */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x0283, code lost:
    
        r0.add(new id.icapps.savera.impl.GBDeviceApp(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_WORKOUT, "Workout (System)", "Pebble Inc.", "", id.icapps.savera.impl.GBDeviceApp.Type.APP_SYSTEM));
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x02a2, code lost:
    
        if (id.icapps.savera.util.PebbleUtils.getFwMajor(r30.mGBDevice.getFirmwareVersion()) < 4) goto L91;
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x02aa, code lost:
    
        if (r9.equals("3af858c3-16cb-4561-91e7-f1ad2df8725f") == false) goto L88;
     */
    /* JADX WARN: Code restructure failed: missing block: B:71:0x02ac, code lost:
    
        r0.add(new id.icapps.savera.impl.GBDeviceApp(java.util.UUID.fromString(r9), "Kickstart (System)", "Pebble Inc.", "", id.icapps.savera.impl.GBDeviceApp.Type.WATCHFACE_SYSTEM));
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x02cc, code lost:
    
        if (r9.equals(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_WEATHER.toString()) == false) goto L91;
     */
    /* JADX WARN: Code restructure failed: missing block: B:74:0x02ce, code lost:
    
        r0.add(new id.icapps.savera.impl.GBDeviceApp(id.icapps.savera.service.devices.pebble.PebbleProtocol.UUID_WEATHER, "Weather (System)", "Pebble Inc.", "", id.icapps.savera.impl.GBDeviceApp.Type.APP_SYSTEM));
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x02e2, code lost:
    
        if (r31 != null) goto L110;
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x02e4, code lost:
    
        r0.add(new id.icapps.savera.impl.GBDeviceApp(java.util.UUID.fromString(r9), r9, "N/A", "", id.icapps.savera.impl.GBDeviceApp.Type.UNKNOWN));
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v3 */
    /* JADX WARN: Type inference failed for: r6v4, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r6v5 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.util.List<id.icapps.savera.impl.GBDeviceApp> getCachedApps(java.util.List<java.util.UUID> r31) {
        /*
            Method dump skipped, instructions count: 820
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment.getCachedApps(java.util.List):java.util.List");
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_REFRESH_APPLIST);
        filter.addAction(QHybridSupport.QHYBRID_ACTION_DOWNLOADED_FILE);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(this.mReceiver, filter);
        if (this.mCoordinator.supportsAppListFetching()) {
            GBApplication.deviceService(this.mGBDevice).onAppInfoReq();
            if (isCacheManager()) {
                refreshList();
            }
        } else {
            refreshList();
        }
        try {
            File appCacheDir = this.mCoordinator.getAppCacheDir();
            File appTempDir = new File(appCacheDir, "temp_sharing");
            if (appTempDir.isDirectory()) {
                for (File child : appTempDir.listFiles()) {
                    child.delete();
                }
                appTempDir.delete();
            }
        } catch (IOException e) {
            LOG.warn("Could not delete temporary app cache directory", (Throwable) e);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mGBDevice = ((AppManagerActivity) getActivity()).getGBDevice();
        this.mCoordinator = this.mGBDevice.getDeviceCoordinator();
        final FloatingActionButton appListFab = (FloatingActionButton) getActivity().findViewById(C1661R.id.fab);
        final FloatingActionButton appListFabNew = (FloatingActionButton) getActivity().findViewById(C1661R.id.fab_new);
        this.watchfaceDesignerActivity = this.mCoordinator.getWatchfaceDesignerActivity();
        View rootView = inflater.inflate(C1661R.layout.activity_appmanager, container, false);
        RecyclerView appListView = (RecyclerView) rootView.findViewById(C1661R.id.appListView);
        appListView.addOnScrollListener(new RecyclerView.OnScrollListener() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment.2
            @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0) {
                    appListFab.hide();
                    appListFabNew.hide();
                } else if (dy < 0) {
                    appListFab.show();
                    if (AbstractAppManagerFragment.this.watchfaceDesignerActivity != null) {
                        appListFabNew.show();
                    }
                }
            }
        });
        appListView.setLayoutManager(new GridAutoFitLayoutManager(getActivity(), 300));
        this.mGBDeviceAppAdapter = new GBDeviceAppAdapter(this.appList, C1661R.layout.item_appmanager_watchapp, this, this.mCoordinator.supportsAppReordering() || isCacheManager());
        appListView.setAdapter(this.mGBDeviceAppAdapter);
        ItemTouchHelper.Callback appItemTouchHelperCallback = new AppItemTouchHelperCallback(this.mGBDeviceAppAdapter);
        this.appManagementTouchHelper = new ItemTouchHelper(appItemTouchHelperCallback);
        this.appManagementTouchHelper.attachToRecyclerView(appListView);
        if (this.watchfaceDesignerActivity != null && appListFabNew != null) {
            appListFabNew.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent startIntent = new Intent(AbstractAppManagerFragment.this.getContext(), (Class<?>) AbstractAppManagerFragment.this.watchfaceDesignerActivity);
                    startIntent.putExtra(GBDevice.EXTRA_DEVICE, AbstractAppManagerFragment.this.mGBDevice);
                    AbstractAppManagerFragment.this.getContext().startActivity(startIntent);
                }
            });
            appListFabNew.show();
        }
        return rootView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        if (requestCode == 0) {
            refreshList();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendOrderToDevice(String concatFilename) {
        ArrayList<UUID> uuids = new ArrayList<>();
        for (GBDeviceApp gbDeviceApp : this.mGBDeviceAppAdapter.getAppList()) {
            uuids.add(gbDeviceApp.getUUID());
        }
        if (concatFilename != null) {
            ArrayList<UUID> concatUuids = AppManagerActivity.getUuidsFromFile(concatFilename);
            uuids.addAll(concatUuids);
        }
        GBApplication.deviceService(this.mGBDevice).onAppReorder((UUID[]) uuids.toArray(new UUID[uuids.size()]));
    }

    public void onItemClick(View view, GBDeviceApp deviceApp) {
        openPopupMenu(view, deviceApp);
    }

    public boolean openPopupMenu(View view, final GBDeviceApp deviceApp) {
        PopupMenu popupMenu = new PopupMenu(getContext(), view);
        popupMenu.getMenuInflater().inflate(C1661R.menu.appmanager_context, popupMenu.getMenu());
        Menu menu = popupMenu.getMenu();
        if (!deviceApp.isOnDevice() || deviceApp.getType() != GBDeviceApp.Type.WATCHFACE) {
            menu.removeItem(C1661R.id.appmanager_watchface_activate);
        }
        if (!deviceApp.isOnDevice() || deviceApp.getType() != GBDeviceApp.Type.APP_GENERIC) {
            menu.removeItem(C1661R.id.appmanager_app_start);
        }
        if (!deviceApp.isInCache()) {
            menu.removeItem(C1661R.id.appmanager_app_edit);
            menu.removeItem(C1661R.id.appmanager_app_reinstall);
            menu.removeItem(C1661R.id.appmanager_app_share);
            menu.removeItem(C1661R.id.appmanager_app_delete_cache);
        }
        if (!PebbleProtocol.UUID_PEBBLE_HEALTH.equals(deviceApp.getUUID())) {
            menu.removeItem(C1661R.id.appmanager_health_activate);
            menu.removeItem(C1661R.id.appmanager_health_deactivate);
        }
        if (!PebbleProtocol.UUID_WORKOUT.equals(deviceApp.getUUID())) {
            menu.removeItem(C1661R.id.appmanager_hrm_activate);
            menu.removeItem(C1661R.id.appmanager_hrm_deactivate);
        }
        if (!PebbleProtocol.UUID_WEATHER.equals(deviceApp.getUUID())) {
            menu.removeItem(C1661R.id.appmanager_weather_activate);
            menu.removeItem(C1661R.id.appmanager_weather_deactivate);
            menu.removeItem(C1661R.id.appmanager_weather_install_provider);
        }
        if (deviceApp.getType() == GBDeviceApp.Type.APP_SYSTEM || deviceApp.getType() == GBDeviceApp.Type.WATCHFACE_SYSTEM) {
            menu.removeItem(C1661R.id.appmanager_app_delete);
        }
        if (!deviceApp.isConfigurable()) {
            menu.removeItem(C1661R.id.appmanager_app_configure);
        }
        if (PebbleProtocol.UUID_WEATHER.equals(deviceApp.getUUID())) {
            PackageManager pm = getActivity().getPackageManager();
            try {
                pm.getPackageInfo("ru.gelin.android.weather.notification", 1);
                menu.removeItem(C1661R.id.appmanager_weather_install_provider);
            } catch (PackageManager.NameNotFoundException e) {
            }
        }
        if (this.mGBDevice.getType() != DeviceType.FOSSILQHYBRID || deviceApp.getType() != GBDeviceApp.Type.WATCHFACE) {
            menu.removeItem(C1661R.id.appmanager_app_edit);
        }
        if (this.mGBDevice.getType() != DeviceType.FOSSILQHYBRID || !deviceApp.isOnDevice() || (deviceApp.getType() != GBDeviceApp.Type.WATCHFACE && deviceApp.getType() != GBDeviceApp.Type.APP_GENERIC)) {
            menu.removeItem(C1661R.id.appmanager_app_download);
        }
        if (this.mGBDevice.getType() == DeviceType.FOSSILQHYBRID && deviceApp.getName().equals("workoutApp")) {
            menu.removeItem(C1661R.id.appmanager_app_delete);
        }
        if (this.mGBDevice.getType() == DeviceType.PEBBLE) {
            switch (deviceApp.getType()) {
                case WATCHFACE:
                case APP_GENERIC:
                case APP_ACTIVITYTRACKER:
                    break;
                default:
                    menu.removeItem(C1661R.id.appmanager_app_openinstore);
                    break;
            }
        } else {
            menu.removeItem(C1661R.id.appmanager_app_openinstore);
        }
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment.4
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                return AbstractAppManagerFragment.this.onContextItemSelected(item, deviceApp);
            }
        });
        popupMenu.show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onContextItemSelected(MenuItem item, GBDeviceApp selectedApp) {
        try {
            File appCacheDir = this.mCoordinator.getAppCacheDir();
            int itemId = item.getItemId();
            if (itemId == C1661R.id.appmanager_app_delete_cache) {
                deleteAppConfirm(selectedApp, true);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_delete) {
                deleteAppConfirm(selectedApp, false);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_start || itemId == C1661R.id.appmanager_watchface_activate) {
                GBApplication.deviceService(this.mGBDevice).onAppStart(selectedApp.getUUID(), true);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_download) {
                GBApplication.deviceService(this.mGBDevice).onAppDownload(selectedApp.getUUID());
                C2505GB.toast(requireContext().getString(C1661R.string.appmanager_download_started), 1, 1);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_reinstall) {
                File cachePath = new File(appCacheDir, selectedApp.getUUID() + this.mCoordinator.getAppFileExtension());
                GBApplication.deviceService(this.mGBDevice).onInstallApp(Uri.fromFile(cachePath));
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_share) {
                File origFilePath = new File(appCacheDir, selectedApp.getUUID() + this.mCoordinator.getAppFileExtension());
                File appTempDir = new File(appCacheDir, "temp_sharing");
                File sharedAppFile = new File(appTempDir, selectedApp.getName() + this.mCoordinator.getAppFileExtension());
                try {
                    appTempDir.mkdirs();
                    FileUtils.copyFile(origFilePath, sharedAppFile);
                    Uri contentUri = FileProvider.getUriForFile(requireContext(), requireContext().getApplicationContext().getPackageName() + ".screenshot_provider", sharedAppFile);
                    Intent shareIntent = new Intent("android.intent.action.SEND");
                    shareIntent.putExtra("android.intent.extra.STREAM", contentUri);
                    shareIntent.setType("*/*");
                    try {
                        startActivity(Intent.createChooser(shareIntent, null));
                    } catch (ActivityNotFoundException e) {
                        LOG.warn("Sharing watchface failed", (Throwable) e);
                    }
                    return true;
                } catch (IOException e2) {
                    return true;
                }
            }
            if (itemId == C1661R.id.appmanager_health_activate) {
                GBApplication.deviceService(this.mGBDevice).onInstallApp(Uri.parse("fake://health"));
                return true;
            }
            if (itemId == C1661R.id.appmanager_hrm_activate) {
                GBApplication.deviceService(this.mGBDevice).onInstallApp(Uri.parse("fake://hrm"));
                return true;
            }
            if (itemId == C1661R.id.appmanager_weather_activate) {
                GBApplication.deviceService(this.mGBDevice).onInstallApp(Uri.parse("fake://weather"));
                return true;
            }
            if (itemId == C1661R.id.appmanager_health_deactivate || itemId == C1661R.id.appmanager_hrm_deactivate || itemId == C1661R.id.appmanager_weather_deactivate) {
                GBApplication.deviceService(this.mGBDevice).onAppDelete(selectedApp.getUUID());
                return true;
            }
            if (itemId == C1661R.id.appmanager_weather_install_provider) {
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://f-droid.org/app/ru.gelin.android.weather.notification")));
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_configure) {
                GBApplication.deviceService(this.mGBDevice).onAppStart(selectedApp.getUUID(), true);
                Intent startIntent = new Intent(getContext().getApplicationContext(), (Class<?>) ExternalPebbleJSActivity.class);
                startIntent.putExtra(DeviceService.EXTRA_APP_UUID, selectedApp.getUUID());
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.mGBDevice);
                startIntent.putExtra(ExternalPebbleJSActivity.SHOW_CONFIG, true);
                startActivity(startIntent);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_openinstore) {
                String url = "https://apps.rebble.io/en_US/search/" + (selectedApp.getType() == GBDeviceApp.Type.WATCHFACE ? "watchfaces" : "watchapps") + "/1/?native=true&?query=" + Uri.encode(selectedApp.getName());
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setData(Uri.parse(url));
                startActivity(intent);
                return true;
            }
            if (itemId == C1661R.id.appmanager_app_edit) {
                Intent editWatchfaceIntent = new Intent(getContext(), this.watchfaceDesignerActivity);
                editWatchfaceIntent.putExtra(GBDevice.EXTRA_DEVICE, this.mGBDevice);
                editWatchfaceIntent.putExtra(GBDevice.EXTRA_UUID, selectedApp.getUUID().toString());
                startActivityForResult(editWatchfaceIntent, 0);
                return true;
            }
            return super.onContextItemSelected(item);
        } catch (IOException e3) {
            LOG.warn("could not get external dir while trying to access app cache.");
            return true;
        }
    }

    private void deleteAppConfirm(final GBDeviceApp selectedApp, final boolean deleteFromCache) {
        new MaterialAlertDialogBuilder(getContext()).setTitle(C1661R.string.Delete).setMessage((CharSequence) requireContext().getString(C1661R.string.contact_delete_confirm_description, selectedApp.getName())).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                AbstractAppManagerFragment.this.m496xe605d7c0(deleteFromCache, selectedApp, dialogInterface, i);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$deleteAppConfirm$0$id-icapps-savera-activities-appmanager-AbstractAppManagerFragment */
    public /* synthetic */ void m496xe605d7c0(boolean deleteFromCache, GBDeviceApp selectedApp, DialogInterface dialog, int whichButton) {
        if (deleteFromCache) {
            deleteAppFromCache(selectedApp);
        }
        deleteAppFromDevice(selectedApp);
    }

    private void deleteAppFromCache(GBDeviceApp selectedApp) {
        try {
            File appCacheDir = this.mCoordinator.getAppCacheDir();
            String baseName = selectedApp.getUUID().toString();
            String[] suffixToDelete = {this.mCoordinator.getAppFileExtension(), ".json", "_config.js", "_preset.json", ".png", "_preview.png", "_bg.png"};
            for (String suffix : suffixToDelete) {
                File fileToDelete = new File(appCacheDir, baseName + suffix);
                if (!fileToDelete.delete()) {
                    LOG.warn("Could not delete file from app cache: {}", fileToDelete);
                } else {
                    LOG.debug("Deleted from app cache: {}", fileToDelete);
                }
            }
            AppManagerActivity.deleteFromAppOrderFile(getSortFilename(), selectedApp.getUUID());
            Intent refreshIntent = new Intent(ACTION_REFRESH_APPLIST);
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(refreshIntent);
        } catch (IOException e) {
            LOG.warn("Could not get external dir while trying to access app cache", (Throwable) e);
        }
    }

    private void deleteAppFromDevice(GBDeviceApp selectedApp) {
        if (this.mCoordinator.supportsAppReordering()) {
            AppManagerActivity.deleteFromAppOrderFile(this.mGBDevice.getAddress() + ".watchapps", selectedApp.getUUID());
            AppManagerActivity.deleteFromAppOrderFile(this.mGBDevice.getAddress() + ".watchfaces", selectedApp.getUUID());
            Intent refreshIntent = new Intent(ACTION_REFRESH_APPLIST);
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(refreshIntent);
        }
        GBApplication.deviceService(this.mGBDevice).onAppDelete(selectedApp.getUUID());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sortAppList(List<GBDeviceApp> appList) {
        ArrayList<UUID> uuids = AppManagerActivity.getUuidsFromFile(getSortFilename());
        final Map<UUID, Integer> uuidPosMap = new HashMap<>();
        for (int i = 0; i < uuids.size(); i++) {
            uuidPosMap.put(uuids.get(i), Integer.valueOf(i));
        }
        Collections.sort(appList, new Comparator() { // from class: id.icapps.savera.activities.appmanager.AbstractAppManagerFragment$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AbstractAppManagerFragment.lambda$sortAppList$1(uuidPosMap, (GBDeviceApp) obj, (GBDeviceApp) obj2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$sortAppList$1(Map uuidPosMap, GBDeviceApp a1, GBDeviceApp a2) {
        Integer pos1 = (Integer) uuidPosMap.get(a1.getUUID());
        Integer pos2 = (Integer) uuidPosMap.get(a2.getUUID());
        return (pos1 == null || pos2 == null) ? (pos1 == null && pos2 == null) ? a1.getName().compareToIgnoreCase(a2.getName()) : pos1 != null ? -1 : 1 : Integer.compare(pos1.intValue(), pos2.intValue());
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    /* loaded from: classes5.dex */
    public class AppItemTouchHelperCallback extends ItemTouchHelper.Callback {
        private final GBDeviceAppAdapter gbDeviceAppAdapter;

        public AppItemTouchHelperCallback(GBDeviceAppAdapter gbDeviceAppAdapter) {
            this.gbDeviceAppAdapter = gbDeviceAppAdapter;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            if (AbstractAppManagerFragment.this.mCoordinator.supportsAppReordering() || AbstractAppManagerFragment.this.isCacheManager()) {
                return makeMovementFlags(3, 0);
            }
            return 0;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public boolean isLongPressDragEnabled() {
            return false;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder source, RecyclerView.ViewHolder target) {
            this.gbDeviceAppAdapter.onItemMove(source.getAdapterPosition(), target.getAdapterPosition());
            return true;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public void clearView(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            super.clearView(recyclerView, viewHolder);
            AbstractAppManagerFragment.this.onChangedAppOrder();
        }
    }
}
