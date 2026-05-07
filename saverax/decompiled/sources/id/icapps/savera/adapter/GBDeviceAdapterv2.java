package id.icapps.savera.adapter;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Pair;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.MPPointF;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.jaredrummler.android.colorpicker.ColorPickerDialog;
import com.jaredrummler.android.colorpicker.ColorPickerDialogListener;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ActivitySummariesActivity;
import id.icapps.savera.activities.BatteryInfoActivity;
import id.icapps.savera.activities.ConfigureAlarms;
import id.icapps.savera.activities.ConfigureReminders;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.HeartRateDialog;
import id.icapps.savera.activities.OpenFwAppInstallerActivity;
import id.icapps.savera.activities.VibrationActivity;
import id.icapps.savera.activities.charts.AbstractChartsActivity;
import id.icapps.savera.activities.charts.ActivityChartsActivity;
import id.icapps.savera.activities.charts.ActivityListingAdapter;
import id.icapps.savera.activities.devicesettings.DeviceSettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceFolder;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.BatteryState;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.RecordedDataTypes;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.DeviceHelper;
import id.icapps.savera.util.FormatUtils;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.StringUtils;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;

/* loaded from: classes17.dex */
public class GBDeviceAdapterv2 extends ListAdapter<GBDevice, ViewHolder> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDeviceAdapterv2.class);
    private final Context context;
    private HashMap<String, DailyTotals> deviceActivityMap;
    private List<GBDevice> deviceList;
    private List<GBDevice> devicesListWithFolders;
    private String expandedDeviceAddress;
    private String expandedFolderName;
    private final StableIdGenerator idGenerator;
    private ViewGroup parent;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public GBDeviceAdapterv2(android.content.Context r3, java.util.List<id.icapps.savera.impl.GBDevice> r4, java.util.HashMap<java.lang.String, id.icapps.savera.model.DailyTotals> r5) {
        /*
            r2 = this;
            id.icapps.savera.adapter.GBDeviceAdapterv2$GBDeviceDiffUtil r0 = new id.icapps.savera.adapter.GBDeviceAdapterv2$GBDeviceDiffUtil
            r1 = 0
            r0.<init>()
            r2.<init>(r0)
            java.lang.String r0 = ""
            r2.expandedDeviceAddress = r0
            r2.expandedFolderName = r0
            java.util.HashMap r0 = new java.util.HashMap
            r0.<init>()
            r2.deviceActivityMap = r0
            id.icapps.savera.adapter.GBDeviceAdapterv2$StableIdGenerator r0 = new id.icapps.savera.adapter.GBDeviceAdapterv2$StableIdGenerator
            r0.<init>()
            r2.idGenerator = r0
            r2.context = r3
            r2.deviceList = r4
            r2.rebuildFolders()
            r2.deviceActivityMap = r5
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.adapter.GBDeviceAdapterv2.<init>(android.content.Context, java.util.List, java.util.HashMap):void");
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
        View view = LayoutInflater.from(parent.getContext()).inflate(C1661R.layout.device_itemv2, parent, false);
        return new ViewHolder(view);
    }

    private int countDevicesInFolder(String folderName, boolean needsToBeConnected) {
        int count = 0;
        for (GBDevice device : this.deviceList) {
            if (folderName.equals(device.getParentFolder()) && (!needsToBeConnected || device.isConnected())) {
                count++;
            }
        }
        return count;
    }

    private void showDeviceFolder(ViewHolder holder, final GBDeviceFolder folder) {
        holder.container.setVisibility(0);
        holder.deviceNameLabel.setText(folder.getName());
        holder.infoIcons.setVisibility(8);
        holder.deviceInfoBox.setVisibility(8);
        holder.cardViewActivityCardLayout.setVisibility(8);
        if (countDevicesInFolder(folder.getName(), true) == 0) {
            holder.deviceImageView.setImageResource(C1661R.drawable.ic_device_folder_disabled);
        } else {
            holder.deviceImageView.setImageResource(C1661R.drawable.ic_device_folder);
        }
        holder.deviceInfoView.setVisibility(8);
        int countInFolder = countDevicesInFolder(folder.getName(), false);
        int connectedInFolder = countDevicesInFolder(folder.getName(), true);
        holder.deviceStatusLabel.setText(this.context.getString(C1661R.string.controlcenter_connected_fraction, Integer.valueOf(connectedInFolder), Integer.valueOf(countInFolder)));
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (GBDeviceAdapterv2.this.expandedFolderName.equals(folder.getName())) {
                    GBDeviceAdapterv2.this.expandedFolderName = "";
                } else {
                    GBDeviceAdapterv2.this.expandedFolderName = folder.getName();
                }
                GBDeviceAdapterv2.this.rebuildFolders();
                GBDeviceAdapterv2.this.notifyDataSetChanged();
            }
        });
        holder.container.setOnLongClickListener(null);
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
    public void onBindViewHolder(ViewHolder holder, int position) {
        DailyTotals dailyTotals;
        final GBDevice device = this.devicesListWithFolders.get(position);
        setItemMargin(holder, device);
        if (device instanceof GBDeviceFolder) {
            showDeviceFolder(holder, (GBDeviceFolder) device);
            return;
        }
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
        DailyTotals dailyTotals2 = new DailyTotals();
        if (!this.deviceActivityMap.containsKey(device.getAddress())) {
            dailyTotals = dailyTotals2;
        } else {
            DailyTotals dailyTotals3 = this.deviceActivityMap.get(device.getAddress());
            dailyTotals = dailyTotals3;
        }
        final DeviceCoordinator coordinator = device.getDeviceCoordinator();
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (device.isInitialized() || device.isConnected()) {
                    GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_need_longpress);
                    return;
                }
                GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_connecting);
                if (Build.VERSION.SDK_INT >= 30) {
                    GBDeviceAdapterv2.this.createDynamicShortcut(device);
                }
                GBDeviceAdapterv2.this.handleDeviceConnect(device);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                GBDeviceAdapterv2.this.showDeviceSubmenu(v, device);
                return true;
            }
        });
        holder.deviceImageView.setImageResource(device.getEnabledDisabledIconResource());
        holder.deviceNameLabel.setText(getUniqueDeviceName(device));
        if (!device.isBusy()) {
            holder.deviceStatusLabel.setText(device.getStateString(this.context));
            holder.busyIndicator.setVisibility(4);
        } else {
            holder.deviceStatusLabel.setText(device.getBusyTask());
            holder.busyIndicator.setVisibility(0);
        }
        holder.batteryStatusBox0.setVisibility(coordinator.getBatteryCount() > 0 ? 0 : 8);
        holder.batteryStatusBox1.setVisibility(coordinator.getBatteryCount() > 1 ? 0 : 8);
        holder.batteryStatusBox2.setVisibility(coordinator.getBatteryCount() > 2 ? 0 : 8);
        LinearLayout[] batteryStatusBoxes = {holder.batteryStatusBox0, holder.batteryStatusBox1, holder.batteryStatusBox2};
        TextView[] batteryStatusLabels = {holder.batteryStatusLabel0, holder.batteryStatusLabel1, holder.batteryStatusLabel2};
        ImageView[] batteryIcons = {holder.batteryIcon0, holder.batteryIcon1, holder.batteryIcon2};
        for (int batteryIndex = 0; batteryIndex < coordinator.getBatteryCount(); batteryIndex++) {
            int batteryLevel = device.getBatteryLevel(batteryIndex);
            float batteryVoltage = device.getBatteryVoltage(batteryIndex);
            BatteryState batteryState = device.getBatteryState(batteryIndex);
            int batteryIcon = device.getBatteryIcon(batteryIndex);
            device.getBatteryLabel(batteryIndex);
            batteryIcons[batteryIndex].setImageResource(C1661R.drawable.level_list_battery);
            if (batteryIcon != -1) {
                batteryIcons[batteryIndex].setImageResource(batteryIcon);
            }
            if (batteryLevel != -1) {
                batteryStatusLabels[batteryIndex].setText(device.getBatteryLevel(batteryIndex) + ActivitySummaryEntries.UNIT_PERCENTAGE);
                if (BatteryState.BATTERY_CHARGING.equals(batteryState) || BatteryState.BATTERY_CHARGING_FULL.equals(batteryState)) {
                    batteryIcons[batteryIndex].setImageLevel(device.getBatteryLevel(batteryIndex) + 100);
                } else {
                    batteryIcons[batteryIndex].setImageLevel(device.getBatteryLevel(batteryIndex));
                }
            } else if (BatteryState.NO_BATTERY.equals(batteryState) && batteryVoltage != -1.0f) {
                batteryStatusLabels[batteryIndex].setText(String.format(Locale.getDefault(), "%.2f", Float.valueOf(batteryVoltage)));
                batteryIcons[batteryIndex].setImageLevel(200);
            } else {
                batteryStatusLabels[batteryIndex].setText("");
                batteryIcons[batteryIndex].setImageLevel(300);
            }
            final int finalBatteryIndex = batteryIndex;
            batteryStatusBoxes[batteryIndex].setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) BatteryInfoActivity.class);
                    startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                    startIntent.putExtra(GBDevice.BATTERY_INDEX, finalBatteryIndex);
                    GBDeviceAdapterv2.this.context.startActivity(startIntent);
                }
            });
            if (TextUtils.isEmpty(batteryStatusLabels[batteryIndex].getText())) {
                batteryStatusLabels[batteryIndex].setVisibility(8);
            } else {
                batteryStatusLabels[batteryIndex].setVisibility(0);
            }
        }
        holder.heartRateStatusBox.setVisibility((device.isInitialized() && coordinator.supportsRealtimeData() && coordinator.supportsManualHeartRateMeasurement(device)) ? 0 : 8);
        if (this.parent.getContext() instanceof ControlCenterv2) {
            ActivitySample sample = ((ControlCenterv2) this.parent.getContext()).getCurrentHRSample(device);
            if (sample != null) {
                holder.heartRateStatusLabel.setText(String.valueOf(sample.getHeartRate()));
            } else {
                holder.heartRateStatusLabel.setText("");
            }
            if (TextUtils.isEmpty(holder.heartRateStatusLabel.getText())) {
                holder.heartRateStatusLabel.setVisibility(8);
            } else {
                holder.heartRateStatusLabel.setVisibility(0);
            }
        }
        holder.heartRateStatusBox.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBApplication.deviceService(device).onHeartRateTest();
                HeartRateDialog dialog = new HeartRateDialog(device, GBDeviceAdapterv2.this.context);
                dialog.show();
            }
        });
        holder.deviceSpecificSettingsView.setVisibility(coordinator.getSupportedDeviceSpecificSettings(device) != null ? 0 : 8);
        holder.deviceSpecificSettingsView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) DeviceSettingsActivity.class);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                startIntent.putExtra(DeviceSettingsActivity.MENU_ENTRY_POINT, DeviceSettingsActivity.MENU_ENTRY_POINTS.DEVICE_SETTINGS);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        holder.fetchActivityDataBox.setVisibility((device.isInitialized() && coordinator.supportsActivityDataFetching()) ? 0 : 8);
        holder.fetchActivityData.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.busy_task_fetch_activity_data);
                GBApplication.deviceService(device).onFetchRecordedData(RecordedDataTypes.TYPE_SYNC);
            }
        });
        holder.takeScreenshotView.setVisibility((device.isInitialized() && coordinator.supportsScreenshots(device)) ? 0 : 8);
        holder.takeScreenshotView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_requested_screenshot);
                GBApplication.deviceService(device).onScreenshotReq();
            }
        });
        holder.manageAppsView.setVisibility((device.isInitialized() && coordinator.supportsAppsManagement(device)) ? 0 : 8);
        holder.manageAppsView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DeviceCoordinator coordinator2 = device.getDeviceCoordinator();
                Class<? extends Activity> appsManagementActivity = coordinator2.getAppsManagementActivity();
                if (appsManagementActivity != null) {
                    Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, appsManagementActivity);
                    startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                    GBDeviceAdapterv2.this.context.startActivity(startIntent);
                }
            }
        });
        holder.setAlarmsView.setVisibility(coordinator.getAlarmSlotCount(device) > 0 ? 0 : 8);
        holder.setAlarmsView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) ConfigureAlarms.class);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        holder.setRemindersView.setVisibility(coordinator.getReminderSlotCount(device) > 0 ? 0 : 8);
        holder.setRemindersView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) ConfigureReminders.class);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        holder.showActivityGraphs.setVisibility(coordinator.supportsActivityTracking() ? 0 : 8);
        holder.showActivityGraphs.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) ActivityChartsActivity.class);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        holder.showActivityTracks.setVisibility(coordinator.supportsActivityTracks() ? 0 : 8);
        holder.showActivityTracks.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) ActivitySummariesActivity.class);
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        ItemWithDetailsAdapter infoAdapter = new ItemWithDetailsAdapter(this.context, device.getDeviceInfos());
        infoAdapter.setHorizontalAlignment(true);
        holder.deviceInfoList.setAdapter((android.widget.ListAdapter) infoAdapter);
        justifyListViewHeightBasedOnChildren(holder.deviceInfoList);
        holder.deviceInfoList.setFocusable(false);
        holder.infoIcons.setVisibility(0);
        boolean detailsShown = this.expandedDeviceAddress.equals(device.getAddress());
        boolean z = device.hasDeviceInfos() && !device.isBusy();
        holder.deviceInfoBox.setActivated(detailsShown);
        holder.deviceInfoBox.setVisibility(detailsShown ? 0 : 8);
        holder.deviceInfoView.setVisibility(0);
        holder.deviceInfoView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBDeviceAdapterv2.this.showDeviceSubmenu(v, device);
            }
        });
        holder.findDevice.setVisibility((device.isInitialized() && coordinator.supportsFindDevice()) ? 0 : 8);
        holder.findDevice.setOnClickListener(new ViewOnClickListenerC197915(device));
        holder.calibrateDevice.setVisibility((!device.isInitialized() || coordinator.getCalibrationActivity() == null) ? 8 : 0);
        holder.calibrateDevice.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, coordinator.getCalibrationActivity());
                startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(startIntent);
            }
        });
        holder.fmFrequencyBox.setVisibility(8);
        if (device.isInitialized() && device.getExtraInfo(DeviceService.EXTRA_FM_FREQUENCY) != null) {
            holder.fmFrequencyBox.setVisibility(0);
            holder.fmFrequencyLabel.setText(String.format(Locale.getDefault(), "%.1f", Float.valueOf(((Float) device.getExtraInfo(DeviceService.EXTRA_FM_FREQUENCY)).floatValue())));
        }
        final TextView fmFrequencyLabel = holder.fmFrequencyLabel;
        final int FREQ_MIN_INT = (int) Math.floor(87.5d);
        final int FREQ_MAX_INT = Math.round(108.0f);
        final AlertDialog[] alert = new AlertDialog[1];
        holder.fmFrequencyBox.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(GBDeviceAdapterv2.this.context);
                LayoutInflater inflater = LayoutInflater.from(GBDeviceAdapterv2.this.context);
                View frequency_picker_view = inflater.inflate(C1661R.layout.dialog_frequency_picker, (ViewGroup) null);
                builder.setTitle(C1661R.string.preferences_fm_frequency);
                final float[] fm_presets = {GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getFloat("fm_preset0", 99.0f), GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getFloat("fm_preset1", 100.0f), GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getFloat("fm_preset2", 101.0f)};
                final NumberPicker frequency_decimal_picker = (NumberPicker) frequency_picker_view.findViewById(C1661R.id.frequency_dec);
                frequency_decimal_picker.setMinValue(FREQ_MIN_INT);
                frequency_decimal_picker.setMaxValue(FREQ_MAX_INT);
                final NumberPicker frequency_fraction_picker = (NumberPicker) frequency_picker_view.findViewById(C1661R.id.frequency_fraction);
                frequency_fraction_picker.setMinValue(0);
                frequency_fraction_picker.setMaxValue(9);
                NumberPicker.OnValueChangeListener picker_listener = new NumberPicker.OnValueChangeListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.1
                    @Override // android.widget.NumberPicker.OnValueChangeListener
                    public void onValueChange(NumberPicker numberPicker, int oldVal, int newVal) {
                        int decimal_value = numberPicker.getValue();
                        if (decimal_value == FREQ_MIN_INT) {
                            frequency_fraction_picker.setMinValue(5);
                            frequency_fraction_picker.setMaxValue(9);
                        } else if (decimal_value == FREQ_MAX_INT) {
                            frequency_fraction_picker.setMinValue(0);
                            frequency_fraction_picker.setMaxValue(0);
                        } else {
                            frequency_fraction_picker.setMinValue(0);
                            frequency_fraction_picker.setMaxValue(9);
                        }
                    }
                };
                frequency_decimal_picker.setOnValueChangedListener(picker_listener);
                final Button[] button_presets = {(Button) frequency_picker_view.findViewById(C1661R.id.frequency_preset1), (Button) frequency_picker_view.findViewById(C1661R.id.frequency_preset2), (Button) frequency_picker_view.findViewById(C1661R.id.frequency_preset3)};
                int i = 0;
                while (i < button_presets.length) {
                    final int index = i;
                    button_presets[index].setText(String.valueOf(fm_presets[index]));
                    button_presets[index].setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view2) {
                            float frequency = fm_presets[index];
                            device.setExtraInfo(DeviceService.EXTRA_FM_FREQUENCY, Float.valueOf(fm_presets[index]));
                            fmFrequencyLabel.setText(String.format(Locale.getDefault(), "%.1f", Float.valueOf(frequency)));
                            GBApplication.deviceService(device).onSetFmFrequency(frequency);
                            alert[0].dismiss();
                        }
                    });
                    button_presets[index].setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.3
                        @Override // android.view.View.OnLongClickListener
                        public boolean onLongClick(View view2) {
                            float frequency = (float) (frequency_decimal_picker.getValue() + (frequency_fraction_picker.getValue() * 0.1d));
                            fm_presets[index] = frequency;
                            button_presets[index].setText(String.valueOf(frequency));
                            SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).edit();
                            editor.putFloat(String.format("fm_preset%s", Integer.valueOf(index)), frequency);
                            editor.apply();
                            return true;
                        }
                    });
                    i++;
                    inflater = inflater;
                }
                float frequency = ((Float) device.getExtraInfo(DeviceService.EXTRA_FM_FREQUENCY)).floatValue();
                int decimal = (int) frequency;
                int fraction = Math.round((frequency - decimal) * 10.0f);
                frequency_decimal_picker.setValue(decimal);
                picker_listener.onValueChange(frequency_decimal_picker, frequency_decimal_picker.getValue(), decimal);
                frequency_fraction_picker.setValue(fraction);
                builder.setView(frequency_picker_view);
                builder.setPositiveButton((CharSequence) GBDeviceAdapterv2.this.context.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.4
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        float frequency2 = (float) (frequency_decimal_picker.getValue() + (frequency_fraction_picker.getValue() * 0.1d));
                        if (frequency2 < 87.5f || frequency2 > 108.0f) {
                            new MaterialAlertDialogBuilder(GBDeviceAdapterv2.this.context).setTitle(C1661R.string.pref_invalid_frequency_title).setMessage(C1661R.string.pref_invalid_frequency_message).setNeutralButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.4.1
                                @Override // android.content.DialogInterface.OnClickListener
                                public void onClick(DialogInterface dialog2, int which2) {
                                }
                            }).show();
                            return;
                        }
                        device.setExtraInfo(DeviceService.EXTRA_FM_FREQUENCY, Float.valueOf(frequency2));
                        fmFrequencyLabel.setText(String.format(Locale.getDefault(), "%.1f", Float.valueOf(frequency2)));
                        GBApplication.deviceService(device).onSetFmFrequency(frequency2);
                    }
                });
                builder.setNegativeButton((CharSequence) GBDeviceAdapterv2.this.context.getResources().getString(C1661R.string.Cancel), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.17.5
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                alert[0] = builder.create();
                alert[0].show();
            }
        });
        holder.ledColor.setVisibility(8);
        if (device.isInitialized() && device.getExtraInfo(DeviceService.EXTRA_LED_COLOR) != null && coordinator.supportsLedColor()) {
            holder.ledColor.setVisibility(0);
            final GradientDrawable ledColor = (GradientDrawable) holder.ledColor.getDrawable().mutate();
            ledColor.setColor(((Integer) device.getExtraInfo(DeviceService.EXTRA_LED_COLOR)).intValue());
            holder.ledColor.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.18
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ColorPickerDialog.Builder builder = ColorPickerDialog.newBuilder();
                    builder.setDialogTitle(C1661R.string.preferences_led_color);
                    int[] presets = coordinator.getColorPresets();
                    builder.setColor(((Integer) device.getExtraInfo(DeviceService.EXTRA_LED_COLOR)).intValue());
                    builder.setShowAlphaSlider(false);
                    builder.setShowColorShades(false);
                    if (coordinator.supportsRgbLedColor()) {
                        builder.setAllowCustom(true);
                        if (presets.length == 0) {
                            builder.setDialogType(0);
                        }
                    } else {
                        builder.setAllowCustom(false);
                    }
                    if (presets.length > 0) {
                        builder.setAllowPresets(true);
                        builder.setPresets(presets);
                    }
                    ColorPickerDialog dialog = builder.create();
                    dialog.setColorPickerDialogListener(new ColorPickerDialogListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.18.1
                        @Override // com.jaredrummler.android.colorpicker.ColorPickerDialogListener
                        public void onColorSelected(int dialogId, int color) {
                            ledColor.setColor(color);
                            device.setExtraInfo(DeviceService.EXTRA_LED_COLOR, Integer.valueOf(color));
                            GBApplication.deviceService(device).onSetLedColor(color);
                        }

                        @Override // com.jaredrummler.android.colorpicker.ColorPickerDialogListener
                        public void onDialogDismissed(int dialogId) {
                        }
                    });
                    dialog.show(((AppCompatActivity) GBDeviceAdapterv2.this.context).getSupportFragmentManager(), "color-picker-dialog");
                }
            });
        }
        holder.powerOff.setVisibility(8);
        if (device.isInitialized() && coordinator.supportsPowerOff()) {
            holder.powerOff.setVisibility(0);
            holder.powerOff.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.19
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    new MaterialAlertDialogBuilder(GBDeviceAdapterv2.this.context).setTitle(C1661R.string.controlcenter_power_off_confirm_title).setMessage(C1661R.string.controlcenter_power_off_confirm_description).setIcon(C1661R.drawable.ic_power_settings_new).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.19.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int whichButton) {
                            GBApplication.deviceService(device).onPowerOff();
                        }
                    }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                }
            });
        }
        holder.cardViewActivityCardLayout.setVisibility(coordinator.supportsActivityTracking() ? 0 : 8);
        holder.cardViewActivityCardLayout.setMinimumWidth(coordinator.supportsActivityTracking() ? 0 : 8);
        if (coordinator.supportsActivityTracking()) {
            setActivityCard(holder, device, dailyTotals);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.adapter.GBDeviceAdapterv2$15 */
    /* loaded from: classes17.dex */
    public class ViewOnClickListenerC197915 implements View.OnClickListener {
        final /* synthetic */ GBDevice val$device;

        ViewOnClickListenerC197915(GBDevice gBDevice) {
            this.val$device = gBDevice;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            new MaterialAlertDialogBuilder(GBDeviceAdapterv2.this.context).setCancelable(true).setTitle((CharSequence) GBDeviceAdapterv2.this.context.getString(C1661R.string.controlcenter_find_device)).setMessage((CharSequence) GBDeviceAdapterv2.this.context.getString(C1661R.string.find_lost_device_message, this.val$device.getName())).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.15.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    if (ViewOnClickListenerC197915.this.val$device.getType() == DeviceType.VIBRATISSIMO) {
                        Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) VibrationActivity.class);
                        startIntent.putExtra(GBDevice.EXTRA_DEVICE, ViewOnClickListenerC197915.this.val$device);
                        GBDeviceAdapterv2.this.context.startActivity(startIntent);
                    } else {
                        GBApplication.deviceService(ViewOnClickListenerC197915.this.val$device).onFindDevice(true);
                        Snackbar.make(GBDeviceAdapterv2.this.parent, C1661R.string.control_center_find_lost_device, -2).setAction(C1661R.string.find_lost_device_you_found_it, new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.15.2.2
                            @Override // android.view.View.OnClickListener
                            public void onClick(View v2) {
                                GBApplication.deviceService(ViewOnClickListenerC197915.this.val$device).onFindDevice(false);
                            }
                        }).setCallback(new Snackbar.Callback() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.15.2.1
                            /* JADX WARN: Can't rename method to resolve collision */
                            @Override // com.google.android.material.snackbar.Snackbar.Callback, com.google.android.material.snackbar.BaseTransientBottomBar.BaseCallback
                            public void onDismissed(Snackbar snackbar, int event) {
                                GBApplication.deviceService(ViewOnClickListenerC197915.this.val$device).onFindDevice(false);
                                super.onDismissed(snackbar, event);
                            }
                        }).show();
                    }
                }
            }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.15.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                }
            }).show();
        }
    }

    private boolean showInstallerItem(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsAppsManagement(device) || coordinator.supportsFlashing();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeviceSubmenu(View v, final GBDevice device) {
        boolean deviceConnected = device.getState() != GBDevice.State.NOT_CONNECTED;
        PopupMenu menu = new PopupMenu(v.getContext(), v);
        menu.inflate(C1661R.menu.fragment_devices_device_submenu);
        final boolean detailsShown = this.expandedDeviceAddress.equals(device.getAddress());
        boolean showInfoIcon = device.hasDeviceInfos() && !device.isBusy();
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_connect).setVisible(deviceConnected ? false : true);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_disconnect).setVisible(deviceConnected);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_show_details).setEnabled(showInfoIcon);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_installer).setEnabled(deviceConnected);
        menu.getMenu().findItem(C1661R.id.controlcenter_device_submenu_installer).setVisible(showInstallerItem(device));
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.20
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == C1661R.id.controlcenter_device_submenu_connect) {
                    if (device.getState() != GBDevice.State.CONNECTED) {
                        GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_connecting);
                        GBDeviceAdapterv2.this.handleDeviceConnect(device);
                    }
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_disconnect) {
                    if (device.getState() != GBDevice.State.NOT_CONNECTED) {
                        GBDeviceAdapterv2.this.showTransientSnackbar(C1661R.string.controlcenter_snackbar_disconnecting);
                        GBApplication.deviceService(device).disconnect();
                    }
                    GBDeviceAdapterv2.this.removeFromLastDeviceAddressesPref(device);
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_set_alias) {
                    GBDeviceAdapterv2.this.showSetAliasDialog(device);
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_remove) {
                    GBDeviceAdapterv2.this.showRemoveDeviceDialog(device);
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_show_details) {
                    String previouslyExpandedDeviceAddress = GBDeviceAdapterv2.this.expandedDeviceAddress;
                    GBDeviceAdapterv2.this.expandedDeviceAddress = detailsShown ? "" : device.getAddress();
                    if (!previouslyExpandedDeviceAddress.isEmpty()) {
                        int i = 0;
                        while (true) {
                            if (i >= GBDeviceAdapterv2.this.devicesListWithFolders.size()) {
                                break;
                            }
                            GBDevice gbDevice = (GBDevice) GBDeviceAdapterv2.this.devicesListWithFolders.get(i);
                            if (gbDevice.getAddress().equals(previouslyExpandedDeviceAddress)) {
                                GBDeviceAdapterv2.this.notifyItemChanged(GBDeviceAdapterv2.this.devicesListWithFolders.indexOf(gbDevice));
                                break;
                            }
                            i++;
                        }
                    }
                    GBDeviceAdapterv2.this.notifyItemChanged(GBDeviceAdapterv2.this.devicesListWithFolders.indexOf(device));
                    return true;
                }
                if (itemId == C1661R.id.controlcenter_device_submenu_set_parent_folder) {
                    GBDeviceAdapterv2.this.showSetParentFolderDialog(device);
                    return true;
                }
                if (itemId != C1661R.id.controlcenter_device_submenu_installer) {
                    return false;
                }
                Intent openFwIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) OpenFwAppInstallerActivity.class);
                openFwIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                GBDeviceAdapterv2.this.context.startActivity(openFwIntent);
                return false;
            }
        });
        menu.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRemoveDeviceDialog(final GBDevice device) {
        new MaterialAlertDialogBuilder(this.context).setCancelable(true).setTitle((CharSequence) this.context.getString(C1661R.string.controlcenter_delete_device_name, device.getName())).setMessage(C1661R.string.controlcenter_delete_device_dialogmessage).setPositiveButton(C1661R.string.Delete, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.22
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Intent intent;
                try {
                    try {
                        DeviceCoordinator coordinator = device.getDeviceCoordinator();
                        coordinator.deleteDevice(device);
                        DeviceHelper.getInstance().removeBond(device);
                        if (Build.VERSION.SDK_INT >= 30) {
                            GBDeviceAdapterv2.this.removeDynamicShortcut(device);
                        }
                        intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    } catch (Exception ex) {
                        C2505GB.toast(GBDeviceAdapterv2.this.context, GBDeviceAdapterv2.this.context.getString(C1661R.string.error_deleting_device, ex.getMessage()), 1, 3, ex);
                        intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    }
                    Intent refreshIntent = intent;
                    LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent);
                } catch (Throwable th) {
                    Intent refreshIntent2 = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent2);
                    throw th;
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.21
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSetParentFolderDialog(final GBDevice device) {
        final String[] selectedFolder = new String[1];
        LinearLayout linearLayout = new LinearLayout(this.context);
        linearLayout.setOrientation(1);
        final LinearLayout newFolderLayout = new LinearLayout(this.context);
        newFolderLayout.setOrientation(0);
        newFolderLayout.setPadding(this.context.getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin), 0, this.context.getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin), 0);
        TextView newFolderLabel = new TextView(this.context);
        newFolderLabel.setText(C1661R.string.controlcenter_folder_name);
        final EditText newFolderInput = new EditText(this.context);
        newFolderInput.setInputType(1);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
        newFolderInput.setLayoutParams(params);
        newFolderInput.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.23
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                selectedFolder[0] = editable.toString();
            }
        });
        newFolderLayout.addView(newFolderLabel);
        newFolderLayout.addView(newFolderInput);
        Spinner deviceListSpinner = new Spinner(this.context);
        ArrayList<SpinnerWithIconItem> foldersList = new ArrayList<>();
        for (GBDevice oneDevice : this.deviceList) {
            String folder = oneDevice.getParentFolder();
            if (!StringUtils.isNullOrEmpty(folder) && !folderListContainsName(foldersList, folder)) {
                foldersList.add(new SpinnerWithIconItem(folder, 2L, C1661R.drawable.ic_folder));
            }
        }
        foldersList.add(new SpinnerWithIconItem(this.context.getString(C1661R.string.controlcenter_add_new_folder), 0L, C1661R.drawable.ic_create_new_folder));
        if (foldersList.toArray().length > 1) {
            foldersList.add(new SpinnerWithIconItem(this.context.getString(C1661R.string.controlcenter_unset_folder), 1L, C1661R.drawable.ic_folder_delete));
        }
        SpinnerWithIconAdapter deviceListAdapter = new SpinnerWithIconAdapter((Activity) this.context, C1661R.layout.spinner_with_image_layout, C1661R.id.spinner_item_text, foldersList);
        deviceListSpinner.setAdapter((SpinnerAdapter) deviceListAdapter);
        deviceListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.24
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
                SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
                int folderId = selectedItem.getId().intValue();
                switch (folderId) {
                    case 0:
                        newFolderLayout.setVisibility(0);
                        selectedFolder[0] = newFolderInput.getText().toString();
                        return;
                    case 1:
                        newFolderLayout.setVisibility(8);
                        selectedFolder[0] = "";
                        return;
                    default:
                        newFolderLayout.setVisibility(8);
                        selectedFolder[0] = selectedItem.getText();
                        return;
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        linearLayout.addView(deviceListSpinner);
        linearLayout.addView(newFolderLayout);
        new MaterialAlertDialogBuilder(this.context).setCancelable(true).setTitle(C1661R.string.controlcenter_set_folder_title).setView((View) linearLayout).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.26
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Intent intent;
                try {
                    try {
                        DBHandler dbHandler = GBApplication.acquireDB();
                        try {
                            DaoSession session = dbHandler.getDaoSession();
                            Device dbDevice = DBHelper.getDevice(device, session);
                            String parentFolder = selectedFolder[0];
                            dbDevice.setParentFolder(parentFolder);
                            dbDevice.update();
                            device.setParentFolder(parentFolder);
                            GBDeviceAdapterv2.this.expandedFolderName = parentFolder;
                            if (dbHandler != null) {
                                dbHandler.close();
                            }
                            intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                        } catch (Throwable th) {
                            if (dbHandler != null) {
                                try {
                                    dbHandler.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                            }
                            throw th;
                        }
                    } catch (Exception ex) {
                        C2505GB.toast(GBDeviceAdapterv2.this.context, GBDeviceAdapterv2.this.context.getString(C1661R.string.error_setting_parent_folder, ex.getMessage()), 1, 3, ex);
                        intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    }
                    Intent refreshIntent = intent;
                    LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent);
                } catch (Throwable th3) {
                    Intent refreshIntent2 = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent2);
                    throw th3;
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.25
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    private boolean folderListContainsName(ArrayList<SpinnerWithIconItem> list, String name) {
        Iterator<SpinnerWithIconItem> it = list.iterator();
        while (it.hasNext()) {
            SpinnerWithIconItem item = it.next();
            if (item.getText().equals(name)) {
                return true;
            }
        }
        return false;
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

    private void setAppPreferences(GBDevice device) {
        Intent startIntent = new Intent(this.context, (Class<?>) DeviceSettingsActivity.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
        startIntent.putExtra(DeviceSettingsActivity.MENU_ENTRY_POINT, DeviceSettingsActivity.MENU_ENTRY_POINTS.APPLICATION_SETTINGS);
        this.context.startActivity(startIntent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSetAliasDialog(final GBDevice device) {
        final EditText input = new EditText(this.context);
        input.setInputType(1);
        input.setText(device.getAlias());
        FrameLayout container = new FrameLayout(this.context);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
        params.leftMargin = this.context.getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin);
        params.rightMargin = this.context.getResources().getDimensionPixelSize(C1661R.dimen.dialog_margin);
        input.setLayoutParams(params);
        container.addView(input);
        new MaterialAlertDialogBuilder(this.context).setView((View) container).setCancelable(true).setTitle((CharSequence) this.context.getString(C1661R.string.controlcenter_set_alias)).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.28
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Intent intent;
                DBHandler dbHandler;
                try {
                    try {
                        dbHandler = GBApplication.acquireDB();
                    } catch (Exception ex) {
                        C2505GB.toast(GBDeviceAdapterv2.this.context, GBDeviceAdapterv2.this.context.getString(C1661R.string.error_setting_alias) + ex.getMessage(), 1, 3, ex);
                        intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    }
                    try {
                        DaoSession session = dbHandler.getDaoSession();
                        Device dbDevice = DBHelper.getDevice(device, session);
                        String alias = input.getText().toString();
                        dbDevice.setAlias(alias);
                        dbDevice.update();
                        device.setAlias(alias);
                        if (dbHandler != null) {
                            dbHandler.close();
                        }
                        intent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                        Intent refreshIntent = intent;
                        LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent);
                    } catch (Throwable th) {
                        if (dbHandler != null) {
                            try {
                                dbHandler.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    Intent refreshIntent2 = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                    LocalBroadcastManager.getInstance(GBDeviceAdapterv2.this.context).sendBroadcast(refreshIntent2);
                    throw th3;
                }
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.27
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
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
        PieChart SleepTimeChart;
        PieChart TotalDistanceChart;
        PieChart TotalStepsChart;
        ImageView batteryIcon0;
        ImageView batteryIcon1;
        ImageView batteryIcon2;
        LinearLayout batteryStatusBox0;
        LinearLayout batteryStatusBox1;
        LinearLayout batteryStatusBox2;
        TextView batteryStatusLabel0;
        TextView batteryStatusLabel1;
        TextView batteryStatusLabel2;
        ProgressBar busyIndicator;
        ImageView calibrateDevice;
        LinearLayout cardViewActivityCardLayout;
        MaterialCardView container;
        ImageView deviceImageView;
        final RelativeLayout deviceInfoBox;
        ListView deviceInfoList;
        ImageView deviceInfoView;
        TextView deviceNameLabel;
        ImageView deviceSpecificSettingsView;
        TextView deviceStatusLabel;
        ImageView fetchActivityData;
        LinearLayout fetchActivityDataBox;
        ImageView findDevice;
        LinearLayout fmFrequencyBox;
        TextView fmFrequencyLabel;
        ImageView heartRateIcon;
        LinearLayout heartRateStatusBox;
        TextView heartRateStatusLabel;
        FlexboxLayout infoIcons;
        ImageView ledColor;
        ImageView manageAppsView;
        ImageView powerOff;
        View root;
        ImageView setAlarmsView;
        ImageView setRemindersView;
        ImageView showActivityGraphs;
        ImageView showActivityTracks;
        ImageView takeScreenshotView;

        ViewHolder(View view) {
            super(view);
            this.root = view;
            this.container = (MaterialCardView) view.findViewById(C1661R.id.card_view);
            this.deviceImageView = (ImageView) view.findViewById(C1661R.id.device_image);
            this.deviceNameLabel = (TextView) view.findViewById(C1661R.id.device_name);
            this.deviceStatusLabel = (TextView) view.findViewById(C1661R.id.device_status);
            this.batteryStatusBox0 = (LinearLayout) view.findViewById(C1661R.id.device_battery_status_box);
            this.batteryStatusLabel0 = (TextView) view.findViewById(C1661R.id.battery_status);
            this.batteryIcon0 = (ImageView) view.findViewById(C1661R.id.device_battery_status);
            this.batteryStatusBox1 = (LinearLayout) view.findViewById(C1661R.id.device_battery_status_box1);
            this.batteryStatusLabel1 = (TextView) view.findViewById(C1661R.id.battery_status1);
            this.batteryIcon1 = (ImageView) view.findViewById(C1661R.id.device_battery_status1);
            this.batteryStatusBox2 = (LinearLayout) view.findViewById(C1661R.id.device_battery_status_box2);
            this.batteryStatusLabel2 = (TextView) view.findViewById(C1661R.id.battery_status2);
            this.batteryIcon2 = (ImageView) view.findViewById(C1661R.id.device_battery_status2);
            this.deviceSpecificSettingsView = (ImageView) view.findViewById(C1661R.id.device_specific_settings);
            this.fetchActivityDataBox = (LinearLayout) view.findViewById(C1661R.id.device_action_fetch_activity_box);
            this.fetchActivityData = (ImageView) view.findViewById(C1661R.id.device_action_fetch_activity);
            this.busyIndicator = (ProgressBar) view.findViewById(C1661R.id.device_busy_indicator);
            this.takeScreenshotView = (ImageView) view.findViewById(C1661R.id.device_action_take_screenshot);
            this.manageAppsView = (ImageView) view.findViewById(C1661R.id.device_action_manage_apps);
            this.setAlarmsView = (ImageView) view.findViewById(C1661R.id.device_action_set_alarms);
            this.setRemindersView = (ImageView) view.findViewById(C1661R.id.device_action_set_reminders);
            this.showActivityGraphs = (ImageView) view.findViewById(C1661R.id.device_action_show_activity_graphs);
            this.showActivityTracks = (ImageView) view.findViewById(C1661R.id.device_action_show_activity_tracks);
            this.deviceInfoView = (ImageView) view.findViewById(C1661R.id.device_info_image);
            this.calibrateDevice = (ImageView) view.findViewById(C1661R.id.device_action_calibrate);
            this.deviceInfoBox = (RelativeLayout) view.findViewById(C1661R.id.device_item_infos_box);
            this.deviceInfoList = (ListView) view.findViewById(C1661R.id.device_item_infos);
            this.findDevice = (ImageView) view.findViewById(C1661R.id.device_action_find);
            this.fmFrequencyBox = (LinearLayout) view.findViewById(C1661R.id.device_fm_frequency_box);
            this.fmFrequencyLabel = (TextView) view.findViewById(C1661R.id.fm_frequency);
            this.ledColor = (ImageView) view.findViewById(C1661R.id.device_led_color);
            this.powerOff = (ImageView) view.findViewById(C1661R.id.device_action_power_off);
            this.heartRateStatusBox = (LinearLayout) view.findViewById(C1661R.id.device_heart_rate_status_box);
            this.heartRateStatusLabel = (TextView) view.findViewById(C1661R.id.heart_rate_status);
            this.heartRateIcon = (ImageView) view.findViewById(C1661R.id.device_heart_rate_status);
            this.infoIcons = (FlexboxLayout) view.findViewById(C1661R.id.device_info_icons);
            this.cardViewActivityCardLayout = (LinearLayout) view.findViewById(C1661R.id.card_view_activity_card_layout);
            this.TotalStepsChart = (PieChart) view.findViewById(C1661R.id.activity_dashboard_piechart1);
            this.TotalDistanceChart = (PieChart) view.findViewById(C1661R.id.activity_dashboard_piechart2);
            this.SleepTimeChart = (PieChart) view.findViewById(C1661R.id.activity_dashboard_piechart3);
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

    private void setActivityCard(ViewHolder holder, final GBDevice device, DailyTotals dailyTotals) {
        Set<Map.Entry<PieChart, Pair<Boolean, Integer>>> bridge_synchronizedSet;
        boolean showActivityCard = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD, true);
        holder.cardViewActivityCardLayout.setVisibility(showActivityCard ? 0 : 8);
        if (!showActivityCard) {
            return;
        }
        int steps = (int) dailyTotals.getSteps();
        int sleep = (int) dailyTotals.getSleep();
        int distanceCm = (int) dailyTotals.getDistance();
        ActivityUser activityUser = new ActivityUser();
        int stepGoal = activityUser.getStepsGoal();
        int sleepGoal = activityUser.getSleepDurationGoal();
        int sleepGoalMinutes = sleepGoal * 60;
        int distanceGoal = activityUser.getDistanceGoalMeters() * 100;
        int stepLength = activityUser.getStepLengthCm();
        double distanceMeters = 0.01d * (distanceCm > 0 ? distanceCm : steps * stepLength);
        String distanceFormatted = FormatUtils.getFormattedDistanceLabel(distanceMeters);
        setUpChart(holder.TotalStepsChart);
        setChartsData(holder.TotalStepsChart, steps, stepGoal, this.context.getString(C1661R.string.steps), String.valueOf(steps), this.context);
        setUpChart(holder.TotalDistanceChart);
        setChartsData(holder.TotalDistanceChart, steps * stepLength, distanceGoal, this.context.getString(C1661R.string.distance), distanceFormatted, this.context);
        setUpChart(holder.SleepTimeChart);
        setChartsData(holder.SleepTimeChart, sleep, sleepGoalMinutes, this.context.getString(C1661R.string.prefs_activity_in_device_card_sleep_title), String.format("%1s", getHM(sleep)), this.context);
        boolean showActivitySteps = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_STEPS, true);
        boolean showActivitySleep = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_SLEEP, true);
        boolean showActivityDistance = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD_DISTANCE, true);
        Hashtable<PieChart, Pair<Boolean, Integer>> activitiesStatusMiniCharts = new Hashtable<>();
        activitiesStatusMiniCharts.put(holder.TotalStepsChart, new Pair<>(Boolean.valueOf(showActivitySteps && steps > 0), Integer.valueOf(ActivityChartsActivity.getChartsTabIndex("stepsweek", device, this.context))));
        activitiesStatusMiniCharts.put(holder.SleepTimeChart, new Pair<>(Boolean.valueOf(showActivitySleep && sleep > 0), Integer.valueOf(ActivityChartsActivity.getChartsTabIndex("sleep", device, this.context))));
        activitiesStatusMiniCharts.put(holder.TotalDistanceChart, new Pair<>(Boolean.valueOf(showActivityDistance && steps > 0), Integer.valueOf(ActivityChartsActivity.getChartsTabIndex("activity", device, this.context))));
        bridge_synchronizedSet = DesugarCollections.bridge_synchronizedSet(activitiesStatusMiniCharts.entrySet(), activitiesStatusMiniCharts);
        for (Map.Entry<PieChart, Pair<Boolean, Integer>> miniCharts : bridge_synchronizedSet) {
            PieChart miniChart = miniCharts.getKey();
            final Pair<Boolean, Integer> parameters = miniCharts.getValue();
            miniChart.setVisibility(((Boolean) parameters.first).booleanValue() ? 0 : 8);
            miniChart.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAdapterv2.29
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent startIntent = new Intent(GBDeviceAdapterv2.this.context, (Class<?>) ActivityChartsActivity.class);
                    startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
                    startIntent.putExtra(AbstractChartsActivity.EXTRA_FRAGMENT_ID, (Serializable) parameters.second);
                    GBDeviceAdapterv2.this.context.startActivity(startIntent);
                }
            });
        }
    }

    private String getHM(long value) {
        return DateTimeUtils.formatDurationHoursMinutes(value, TimeUnit.MINUTES);
    }

    private void setUpChart(PieChart DashboardChart) {
        DashboardChart.setTouchEnabled(false);
        DashboardChart.setNoDataText("");
        DashboardChart.getLegend().setEnabled(false);
        DashboardChart.setDrawHoleEnabled(true);
        DashboardChart.setHoleColor(-1);
        DashboardChart.getDescription().setText("");
        DashboardChart.setTransparentCircleColor(-1);
        DashboardChart.setTransparentCircleAlpha(PebbleIconID.NOTIFICATION_FACETIME);
        DashboardChart.setHoleRadius(70.0f);
        DashboardChart.setTransparentCircleRadius(75.0f);
        DashboardChart.setDrawCenterText(true);
        DashboardChart.setRotationEnabled(true);
        DashboardChart.setHighlightPerTapEnabled(true);
        DashboardChart.setCenterTextOffset(0.0f, 0.0f);
    }

    private void setChartsData(PieChart pieChart, float value, float target, String label, String stringValue, Context context) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(value, context.getResources().getDrawable(C1661R.drawable.ic_star_gold)));
        if (value < target) {
            entries.add(new PieEntry(target - value));
        }
        pieChart.setCenterText(String.format("%s\n%s", stringValue, label));
        float colorValue = Math.max(0.0f, Math.min(1.0f, value / target));
        int chartColor = interpolateColor(Color.parseColor(ActivityListingAdapter.CHART_COLOR_START), Color.parseColor(ActivityListingAdapter.CHART_COLOR_END), colorValue);
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setDrawIcons(false);
        dataSet.setIconsOffset(new MPPointF(0.0f, -66.0f));
        if (colorValue == 1.0f) {
            dataSet.setDrawIcons(true);
        }
        dataSet.setSliceSpace(0.0f);
        dataSet.setSelectionShift(5.0f);
        dataSet.setColors(chartColor, -3355444);
        PieData data = new PieData(dataSet);
        data.setValueTextSize(0.0f);
        data.setValueTextColor(-1);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    private float interpolate(float a, float b, float proportion) {
        return ((b - a) * proportion) + a;
    }

    private int interpolateColor(int a, int b, float proportion) {
        float[] hsva = new float[3];
        float[] hsvb = new float[3];
        Color.colorToHSV(a, hsva);
        Color.colorToHSV(b, hsvb);
        for (int i = 0; i < 3; i++) {
            hsvb[i] = interpolate(hsva[i], hsvb[i], proportion);
        }
        return Color.HSVToColor(hsvb);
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
