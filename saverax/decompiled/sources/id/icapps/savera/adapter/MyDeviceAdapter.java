package id.icapps.savera.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.HomeActivity;
import id.icapps.savera.activities.OpenFwAppInstallerActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceFolder;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.RecordedDataTypes;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.StringUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class MyDeviceAdapter extends ListAdapter<GBDevice, ViewHolder> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MyDeviceAdapter.class);
    private final Context context;
    private HashMap<String, DailyTotals> deviceActivityMap;
    private List<GBDevice> deviceList;
    private List<GBDevice> devicesListWithFolders;
    private String expandedDeviceAddress;
    private String expandedFolderName;
    private final StableIdGenerator idGenerator;
    private boolean isAdmin;
    private ViewGroup parent;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public MyDeviceAdapter(android.content.Context r3, java.util.List<id.icapps.savera.impl.GBDevice> r4, java.util.HashMap<java.lang.String, id.icapps.savera.model.DailyTotals> r5, boolean r6) {
        /*
            r2 = this;
            id.icapps.savera.adapter.MyDeviceAdapter$GBDeviceDiffUtil r0 = new id.icapps.savera.adapter.MyDeviceAdapter$GBDeviceDiffUtil
            r1 = 0
            r0.<init>()
            r2.<init>(r0)
            java.lang.String r0 = ""
            r2.expandedDeviceAddress = r0
            r2.expandedFolderName = r0
            java.util.HashMap r0 = new java.util.HashMap
            r0.<init>()
            r2.deviceActivityMap = r0
            id.icapps.savera.adapter.MyDeviceAdapter$StableIdGenerator r0 = new id.icapps.savera.adapter.MyDeviceAdapter$StableIdGenerator
            r0.<init>()
            r2.idGenerator = r0
            r2.context = r3
            r2.deviceList = r4
            r2.rebuildFolders()
            r2.deviceActivityMap = r5
            r2.isAdmin = r6
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.adapter.MyDeviceAdapter.<init>(android.content.Context, java.util.List, java.util.HashMap, boolean):void");
    }

    public void rebuildFolders() {
        this.devicesListWithFolders = enrichDeviceListWithFolder(this.deviceList);
    }

    public final void refreshSingleDevice(GBDevice device) {
        int i = this.devicesListWithFolders.indexOf(device);
        if (i > 0) {
            notifyItemChanged(i);
        } else {
            rebuildFolders();
            notifyDataSetChanged();
        }
    }

    private List<GBDevice> enrichDeviceListWithFolder(List<GBDevice> deviceList) {
        Map<String, List<GBDevice>> devicesPerFolder = new LinkedHashMap<>();
        List<GBDevice> enrichedList = new ArrayList<>();
        for (GBDevice device : deviceList) {
            String folder = device.getParentFolder();
            if (StringUtils.isNullOrEmpty(folder)) {
                enrichedList.add(device);
            } else {
                if (!devicesPerFolder.containsKey(folder)) {
                    devicesPerFolder.put(folder, new ArrayList<>());
                }
                devicesPerFolder.get(folder).add(device);
            }
        }
        for (Map.Entry<String, List<GBDevice>> folder2 : devicesPerFolder.entrySet()) {
            enrichedList.add(new GBDeviceFolder(folder2.getKey()));
            if (folder2.getKey().equals(this.expandedFolderName)) {
                enrichedList.addAll(folder2.getValue());
            }
        }
        return enrichedList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        this.parent = parent;
        View view = LayoutInflater.from(parent.getContext()).inflate(C1661R.layout.my_device_item, parent, false);
        return new ViewHolder(view);
    }

    private void setItemMargin(ViewHolder holder, GBDevice device) {
        Resources r = this.context.getResources();
        int widthDp = 8;
        if (!StringUtils.isNullOrEmpty(device.getParentFolder())) {
            widthDp = 16;
        }
        float px = TypedValue.applyDimension(1, widthDp, r.getDisplayMetrics());
        CoordinatorLayout.LayoutParams layoutParams = (CoordinatorLayout.LayoutParams) holder.container.getLayoutParams();
        layoutParams.setMarginStart((int) px);
        holder.container.setLayoutParams(layoutParams);
        int alpha = 0;
        if ((device instanceof GBDeviceFolder) && device.getName().equals(this.expandedFolderName)) {
            alpha = 50;
        } else if (!StringUtils.isNullOrEmpty(device.getParentFolder()) && this.expandedFolderName.equals(device.getParentFolder())) {
            alpha = 50;
        }
        holder.root.setBackgroundColor(Color.argb(alpha, 0, 0, 0));
    }

    void handleDeviceConnect(GBDevice device) {
        if (!device.getDeviceCoordinator().isConnectable()) {
            device.setState(GBDevice.State.WAITING_FOR_SCAN);
            device.sendDeviceUpdateIntent(GBApplication.getContext(), GBDevice.DeviceUpdateSubject.CONNECTION_STATE);
        } else {
            GBApplication.deviceService(device).connect();
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final GBDevice device = this.devicesListWithFolders.get(position);
        String parentFolder = device.getParentFolder();
        if (!StringUtils.isNullOrEmpty(parentFolder)) {
            if (parentFolder.equals(this.expandedFolderName)) {
                holder.container.setVisibility(0);
            } else {
                holder.container.setVisibility(8);
            }
        } else {
            holder.container.setVisibility(0);
        }
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (device.isInitialized() || device.isConnected()) {
                    MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_need_longpress);
                    return;
                }
                MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_connecting);
                if (Build.VERSION.SDK_INT >= 30) {
                    MyDeviceAdapter.this.createDynamicShortcut(device);
                }
                MyDeviceAdapter.this.handleDeviceConnect(device);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (device.getState() != GBDevice.State.NOT_CONNECTED) {
                    MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_disconnecting);
                    GBApplication.deviceService(device).disconnect();
                }
                MyDeviceAdapter.this.removeFromLastDeviceAddressesPref(device);
                return true;
            }
        });
        if (device.isInitialized()) {
            holder.deviceImageView.setImageResource(C1661R.drawable.bg_device_connect);
        } else {
            holder.deviceImageView.setImageResource(C1661R.drawable.bg_device_disconnect);
        }
        holder.deviceNameLabel.setText(getUniqueDeviceName(device));
        if (device.isBusy()) {
            holder.deviceStatusLabel.setText(device.getBusyTask());
        } else {
            holder.deviceStatusLabel.setText(device.getStateString(this.context));
        }
        holder.deviceInfoView.setVisibility(0);
        holder.deviceInfoView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MyDeviceAdapter.this.showDeviceSubmenu(v, device);
            }
        });
        boolean detailsShown = this.expandedDeviceAddress.equals(device.getAddress());
        holder.deviceInfoBox.setActivated(detailsShown);
        holder.deviceInfoBox.setVisibility(0);
        ItemWithDetailsAdapter infoAdapter = new ItemWithDetailsAdapter(this.context, device.getDeviceInfos());
        infoAdapter.setHorizontalAlignment(true);
        holder.deviceInfoList.setAdapter((android.widget.ListAdapter) infoAdapter);
        holder.deviceInfoList.setEnabled(false);
        holder.deviceInfoList.setFocusable(false);
        justifyListViewHeightBasedOnChildren(holder.deviceInfoList);
        holder.btnReload.setVisibility(device.isConnected() ? 0 : 8);
        holder.btnReload.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Animation anim = new AlphaAnimation(1.0f, 0.5f);
                anim.setDuration(50L);
                anim.setRepeatMode(2);
                holder.btnReload.startAnimation(anim);
                MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.busy_task_fetch_activity_data);
                GBApplication.deviceService(device).onFetchRecordedData(RecordedDataTypes.TYPE_SYNC);
                String previouslyExpandedDeviceAddress = MyDeviceAdapter.this.expandedDeviceAddress;
                if (!previouslyExpandedDeviceAddress.isEmpty()) {
                    int i = 0;
                    while (true) {
                        if (i >= MyDeviceAdapter.this.devicesListWithFolders.size()) {
                            break;
                        }
                        GBDevice gbDevice = (GBDevice) MyDeviceAdapter.this.devicesListWithFolders.get(i);
                        if (gbDevice.getAddress().equals(previouslyExpandedDeviceAddress)) {
                            MyDeviceAdapter.this.notifyItemChanged(MyDeviceAdapter.this.devicesListWithFolders.indexOf(gbDevice));
                            break;
                        }
                        i++;
                    }
                }
                MyDeviceAdapter.this.notifyItemChanged(MyDeviceAdapter.this.devicesListWithFolders.indexOf(device));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeviceSubmenu(View v, final GBDevice device) {
        boolean deviceConnected = device.getState() != GBDevice.State.NOT_CONNECTED;
        PopupMenu menu = new PopupMenu(v.getContext(), v);
        menu.inflate(C1661R.menu.device_item_submenu);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_connect).setVisible(deviceConnected ? false : true);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_disconnect).setVisible(deviceConnected);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_installer).setEnabled(deviceConnected);
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.5
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == C1661R.id.controlcenter_device_submenu_connect) {
                    if (device.getState() != GBDevice.State.CONNECTED) {
                        MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_connecting);
                        MyDeviceAdapter.this.handleDeviceConnect(device);
                    }
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_disconnect) {
                    if (device.getState() != GBDevice.State.NOT_CONNECTED) {
                        MyDeviceAdapter.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_disconnecting);
                        GBApplication.deviceService(device).disconnect();
                    }
                    MyDeviceAdapter.this.removeFromLastDeviceAddressesPref(device);
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_installer) {
                    Intent openFwIntent = new Intent(MyDeviceAdapter.this.context, (Class<?>) OpenFwAppInstallerActivity.class);
                    openFwIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                    MyDeviceAdapter.this.context.startActivity(openFwIntent);
                    return false;
                }
                if (itemId != C1661R.id.controlcenter_device_submenu_remove) {
                    return false;
                }
                MyDeviceAdapter.this.showRemoveDeviceDialog(device);
                return true;
            }
        });
        menu.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRemoveDeviceDialog(final GBDevice device) {
        new MaterialAlertDialogBuilder(this.context).setCancelable(true).setTitle((CharSequence) this.context.getString(C1661R.string.controlcenter_delete_device_name, device.getName())).setMessage(C1661R.string.controlcenter_delete_device_dialogmessage).setPositiveButton(C1661R.string.Delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Intent homeIntent;
                try {
                    try {
                        DeviceCoordinator coordinator = device.getDeviceCoordinator();
                        coordinator.deleteDevice(device);
                        DeviceHelper.getInstance().removeBond(device);
                        if (Build.VERSION.SDK_INT >= 30) {
                            MyDeviceAdapter.this.removeDynamicShortcut(device);
                        }
                        Intent refreshIntent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                        LocalBroadcastManager.getInstance(MyDeviceAdapter.this.context).sendBroadcast(refreshIntent);
                        homeIntent = new Intent(MyDeviceAdapter.this.context, (Class<?>) HomeActivity.class);
                    } catch (Exception ex) {
                        C2505GB.toast(MyDeviceAdapter.this.context, MyDeviceAdapter.this.context.getString(C1661R.string.error_deleting_device, ex.getMessage()), 1, 3, ex);
                        Intent refreshIntent2 = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                        LocalBroadcastManager.getInstance(MyDeviceAdapter.this.context).sendBroadcast(refreshIntent2);
                        homeIntent = new Intent(MyDeviceAdapter.this.context, (Class<?>) HomeActivity.class);
                    }
                    homeIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                    MyDeviceAdapter.this.context.startActivity(homeIntent);
                } catch (Throwable th) {
                    Intent refreshIntent3 = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    LocalBroadcastManager.getInstance(MyDeviceAdapter.this.context).sendBroadcast(refreshIntent3);
                    Intent homeIntent2 = new Intent(MyDeviceAdapter.this.context, (Class<?>) HomeActivity.class);
                    homeIntent2.putExtra(GBDevice.EXTRA_DEVICE, device);
                    MyDeviceAdapter.this.context.startActivity(homeIntent2);
                    throw th;
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.MyDeviceAdapter.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeFromLastDeviceAddressesPref(GBDevice device) {
        Set<String> lastDeviceAddresses = GBApplication.getPrefs().getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet());
        if (lastDeviceAddresses.contains(device.getAddress())) {
            Set<String> lastDeviceAddresses2 = new HashSet<>(lastDeviceAddresses);
            lastDeviceAddresses2.remove(device.getAddress());
            GBApplication.getPrefs().getPreferences().edit().putStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, lastDeviceAddresses2).apply();
        }
    }

    @Override // androidx.recyclerview.widget.ListAdapter, androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.devicesListWithFolders.size();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int position) {
        return this.idGenerator.getId(this.devicesListWithFolders.get(position));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageButton btnReload;
        MaterialCardView container;
        ImageView deviceImageView;
        RelativeLayout deviceInfoBox;
        ListView deviceInfoList;
        ImageView deviceInfoView;
        TextView deviceNameLabel;
        TextView deviceStatusLabel;
        View root;

        ViewHolder(View view) {
            super(view);
            this.root = view;
            this.container = (MaterialCardView) view.findViewById(C1661R.id.card_view);
            this.deviceImageView = (ImageView) view.findViewById(C1661R.id.device_image);
            this.deviceNameLabel = (TextView) view.findViewById(C1661R.id.device_name);
            this.deviceStatusLabel = (TextView) view.findViewById(C1661R.id.device_status);
            this.deviceInfoView = (ImageView) view.findViewById(C1661R.id.device_info_image);
            this.deviceInfoBox = (RelativeLayout) view.findViewById(C1661R.id.device_item_infos_box);
            this.deviceInfoList = (ListView) view.findViewById(C1661R.id.device_item_infos);
            this.btnReload = (ImageButton) view.findViewById(C1661R.id.btnReload);
        }
    }

    private void justifyListViewHeightBasedOnChildren(ListView listView) {
        ArrayAdapter adapter = (ArrayAdapter) listView.getAdapter();
        if (adapter == null) {
            return;
        }
        int totalHeight = 0;
        for (int i = 0; i < adapter.getCount(); i++) {
            View listItem = adapter.getView(i, null, listView);
            listItem.measure(0, 0);
            totalHeight += listItem.getMeasuredHeight();
        }
        ViewGroup.LayoutParams par = listView.getLayoutParams();
        par.height = (listView.getDividerHeight() * (adapter.getCount() - 1)) + totalHeight;
        listView.setLayoutParams(par);
        listView.requestLayout();
    }

    private String getUniqueDeviceName(GBDevice device) {
        String deviceName = device.getAliasOrName();
        if (!isUniqueDeviceName(device, deviceName)) {
            if (device.getModel() != null) {
                String deviceName2 = deviceName + org.apache.commons.lang3.StringUtils.SPACE + device.getModel();
                if (!isUniqueDeviceName(device, deviceName2)) {
                    return deviceName2 + org.apache.commons.lang3.StringUtils.SPACE + device.getShortAddress();
                }
                return deviceName2;
            }
            return deviceName + org.apache.commons.lang3.StringUtils.SPACE + device.getShortAddress();
        }
        return deviceName;
    }

    private boolean isUniqueDeviceName(GBDevice device, String deviceName) {
        for (int i = 0; i < this.deviceList.size(); i++) {
            GBDevice item = this.deviceList.get(i);
            if (item != device && deviceName.equals(item.getName())) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTransientSnackbar(int resource) {
        Snackbar snackbar = Snackbar.make(this.parent, resource, -1);
        snackbar.show();
    }

    void createDynamicShortcut(GBDevice device) {
        Intent intent = new Intent(this.context, (Class<?>) ControlCenterv2.class).setAction(DeviceService.ACTION_CONNECT).setFlags(32768).putExtra(GBDevice.EXTRA_DEVICE, device.getAddress());
        ShortcutManager shortcutManager = (ShortcutManager) this.context.getApplicationContext().getSystemService("shortcut");
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        shortcutManager.pushDynamicShortcut(new ShortcutInfo.Builder(this.context, device.getAddress()).setLongLived(false).setShortLabel(device.getAliasOrName()).setIntent(intent).setIcon(Icon.createWithResource(this.context, coordinator.getDefaultIconResource())).build());
    }

    void removeDynamicShortcut(GBDevice device) {
        ShortcutManager shortcutManager = (ShortcutManager) this.context.getApplicationContext().getSystemService("shortcut");
        shortcutManager.removeDynamicShortcuts(Collections.singletonList(device.getAddress()));
    }

    /* loaded from: classes17.dex */
    private static class GBDeviceDiffUtil extends DiffUtil.ItemCallback<GBDevice> {
        private GBDeviceDiffUtil() {
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(GBDevice oldItem, GBDevice newItem) {
            return new EqualsBuilder().append(oldItem.getAddress(), newItem.getAddress()).append(oldItem.getName(), newItem.getName()).isEquals();
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(GBDevice oldItem, GBDevice newItem) {
            return EqualsBuilder.reflectionEquals(oldItem, newItem, new String[0]);
        }
    }

    /* loaded from: classes17.dex */
    private static class StableIdGenerator {
        private final Map<String, Long> idMapping;
        private long nextId;

        private StableIdGenerator() {
            this.idMapping = new HashMap();
            this.nextId = 0L;
        }

        public long getId(GBDevice device) {
            String str = String.format("%s_%s", device.getAddress(), device.getName());
            if (!this.idMapping.containsKey(str)) {
                Map<String, Long> map = this.idMapping;
                long j = this.nextId;
                this.nextId = 1 + j;
                map.put(str, Long.valueOf(j));
            }
            return this.idMapping.get(str).longValue();
        }
    }
}
