package id.icapps.savera.activities;

import android.R;
import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.DatePicker;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.AbstractActivityListingAdapter;
import id.icapps.savera.adapter.ActivitySummariesAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummary;
import id.icapps.savera.util.ActivitySummaryUtils;
import id.icapps.savera.util.C2505GB;
import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class ActivitySummariesActivity extends AbstractListActivity<BaseActivitySummary> {
    static final int ACTIVITY_DETAIL = 11;
    static final int ACTIVITY_FILTER = 1;
    long deviceFilter;
    List<Long> itemsFilter;
    private ActionMode mActionMode;
    private GBDevice mGBDevice;
    String nameContainsFilter;
    private BitSet selectedItems;
    private SwipeRefreshLayout swipeLayout;
    HashMap<String, ActivityKind> activityKindMap = new HashMap<>(0);
    int activityFilter = 0;
    long dateFromFilter = 0;
    long dateToFilter = 0;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.ActivitySummariesActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            String str = (String) Objects.requireNonNull(action);
            switch (str.hashCode()) {
                case -1611344103:
                    if (str.equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    ActivitySummariesActivity.this.mGBDevice = device;
                    if (device.isBusy()) {
                        ActivitySummariesActivity.this.swipeLayout.setRefreshing(true);
                        return;
                    }
                    boolean wasBusy = ActivitySummariesActivity.this.swipeLayout.isRefreshing();
                    ActivitySummariesActivity.this.swipeLayout.setRefreshing(false);
                    if (wasBusy) {
                        ActivitySummariesActivity.this.refresh();
                        return;
                    }
                    return;
                default:
                    return;
            }
        }
    };
    private int subtrackDashboard = 0;

    public static int getBackgroundColor(Context context) {
        TypedValue typedValue = new TypedValue();
        Resources.Theme theme = context.getTheme();
        theme.resolveAttribute(C1661R.attr.sports_activity_summary_background, typedValue, true);
        return typedValue.data;
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(C1661R.menu.activity_list_menu, menu);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        if (itemId == C1661R.id.activity_action_manage_timestamp) {
            resetFetchTimestampToChosenDate();
            return true;
        }
        if (itemId == C1661R.id.activity_action_filter) {
            runFilterActivity();
            return true;
        }
        return false;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        super.onActivityResult(requestCode, resultCode, resultData);
        if (requestCode == 1 && resultData != null) {
            Bundle bundle = resultData.getExtras();
            this.activityFilter = bundle.getInt("activityFilter", 0);
            this.dateFromFilter = bundle.getLong("dateFromFilter", 0L);
            this.dateToFilter = bundle.getLong("dateToFilter", 0L);
            this.deviceFilter = bundle.getLong("deviceFilter", 0L);
            this.nameContainsFilter = bundle.getString("nameContainsFilter");
            this.itemsFilter = (List) bundle.getSerializable("itemsFilter");
            setActivityKindFilter(this.activityFilter);
            setDateFromFilter(this.dateFromFilter);
            setDateToFilter(this.dateToFilter);
            setNameContainsFilter(this.nameContainsFilter);
            setItemsFilter(this.itemsFilter);
            setDeviceFilter(this.deviceFilter);
            refresh();
        }
        if (requestCode == 11) {
            refresh();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractListActivity, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.mGBDevice = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
            this.deviceFilter = getDeviceId(this.mGBDevice);
            IntentFilter filterLocal = new IntentFilter();
            filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
            LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
            super.onCreate(savedInstanceState);
            final ActivitySummariesAdapter activitySummariesAdapter = new ActivitySummariesAdapter(this, this.mGBDevice, this.activityFilter, this.dateFromFilter, this.dateToFilter, this.nameContainsFilter, this.deviceFilter, this.itemsFilter);
            this.selectedItems = activitySummariesAdapter.getSelectedItems();
            activitySummariesAdapter.setOnItemClickListener(new AbstractActivityListingAdapter.OnItemClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.OnItemClickListener
                public final void onClick(int i) {
                    ActivitySummariesActivity.this.m422x9e59eb76(activitySummariesAdapter, i);
                }
            });
            activitySummariesAdapter.setOnItemLongClickListener(new AbstractActivityListingAdapter.OnItemClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity$$ExternalSyntheticLambda1
                @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.OnItemClickListener
                public final void onClick(int i) {
                    ActivitySummariesActivity.this.m423xc7ae40b7(activitySummariesAdapter, i);
                }
            });
            setItemAdapter(activitySummariesAdapter);
            this.swipeLayout = (SwipeRefreshLayout) findViewById(C1661R.id.list_activity_swipe_layout);
            this.swipeLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity$$ExternalSyntheticLambda2
                @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
                public final void onRefresh() {
                    ActivitySummariesActivity.this.fetchTrackData();
                }
            });
            FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab);
            fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ActivitySummariesActivity.this.m424xf10295f8(view);
                }
            });
            this.activityKindMap = fillKindMap();
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-ActivitySummariesActivity */
    public /* synthetic */ void m422x9e59eb76(ActivitySummariesAdapter activitySummariesAdapter, int position) {
        if (!this.selectedItems.isEmpty()) {
            this.selectedItems.set(position, true ^ this.selectedItems.get(position));
            activitySummariesAdapter.notifyItemChanged(position);
            if (!this.selectedItems.isEmpty()) {
                startActionMode();
                return;
            } else {
                stopActionMode();
                return;
            }
        }
        if (position == 0) {
            return;
        }
        ActivitySummary summary = activitySummariesAdapter.getItem(position);
        if (summary != null) {
            try {
                showActivityDetail(position);
            } catch (Exception e) {
                C2505GB.toast(getApplicationContext(), "Unable to display Activity Detail, maybe the activity is not available yet: " + e.getMessage(), 1, 3, e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-ActivitySummariesActivity */
    public /* synthetic */ void m423xc7ae40b7(ActivitySummariesAdapter activitySummariesAdapter, int position) {
        this.selectedItems.set(position, !this.selectedItems.get(position));
        activitySummariesAdapter.notifyItemChanged(position);
        if (!this.selectedItems.isEmpty()) {
            startActionMode();
        } else {
            stopActionMode();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-ActivitySummariesActivity */
    public /* synthetic */ void m424xf10295f8(View v) {
        fetchTrackData();
    }

    private void stopActionMode() {
        if (this.mActionMode != null) {
            this.mActionMode.finish();
            this.mActionMode = null;
        }
    }

    private void startActionMode() {
        final int[] numSelected = {0};
        for (int i = 0; i < this.selectedItems.length(); i++) {
            if (this.selectedItems.get(i)) {
                numSelected[0] = numSelected[0] + 1;
            }
        }
        if (this.mActionMode != null) {
            this.mActionMode.setTitle(getString(C1661R.string.number_selected_items, new Object[]{Integer.valueOf(numSelected[0])}));
        } else {
            this.mActionMode = startActionMode(new ActionMode.Callback() { // from class: id.icapps.savera.activities.ActivitySummariesActivity.2
                @Override // android.view.ActionMode.Callback
                public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                    mode.setTitle(ActivitySummariesActivity.this.getString(C1661R.string.number_selected_items, new Object[]{Integer.valueOf(numSelected[0])}));
                    ActivitySummariesActivity.this.getMenuInflater().inflate(C1661R.menu.activity_list_context_menu, menu);
                    ActivitySummariesActivity.this.findViewById(C1661R.id.fab).setVisibility(4);
                    return true;
                }

                @Override // android.view.ActionMode.Callback
                public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                    return false;
                }

                @Override // android.view.ActionMode.Callback
                public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
                    BaseActivitySummary summary;
                    BaseActivitySummary summary2;
                    File gpxTrack;
                    boolean processed = false;
                    int itemId = menuItem.getItemId();
                    if (itemId == C1661R.id.activity_action_delete) {
                        final List<BaseActivitySummary> toDelete = new ArrayList<>();
                        for (int i2 = 0; i2 < ActivitySummariesActivity.this.selectedItems.length(); i2++) {
                            if (ActivitySummariesActivity.this.selectedItems.get(i2)) {
                                toDelete.add(ActivitySummariesActivity.this.getItemAdapter().getItem(i2));
                            }
                        }
                        new MaterialAlertDialogBuilder(ActivitySummariesActivity.this).setTitle((CharSequence) ActivitySummariesActivity.this.getString(C1661R.string.sports_activity_confirm_delete_title, new Object[]{Integer.valueOf(toDelete.size())})).setMessage((CharSequence) ActivitySummariesActivity.this.getString(C1661R.string.sports_activity_confirm_delete_description, new Object[]{Integer.valueOf(toDelete.size())})).setIcon(C1661R.drawable.ic_delete_forever).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity.2.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog, int whichButton) {
                                ActivitySummariesActivity.this.deleteItems(toDelete);
                            }
                        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                        processed = true;
                    } else if (itemId == C1661R.id.activity_action_export) {
                        List<String> paths = new ArrayList<>();
                        for (int i3 = 0; i3 < ActivitySummariesActivity.this.selectedItems.length(); i3++) {
                            if (ActivitySummariesActivity.this.selectedItems.get(i3) && (summary2 = ActivitySummariesActivity.this.getItemAdapter().getItem(i3)) != null && (gpxTrack = ActivitySummaryUtils.getGpxFile(summary2)) != null) {
                                paths.add(gpxTrack.getPath());
                            }
                        }
                        ActivitySummariesActivity.this.shareMultiple(paths);
                        processed = true;
                    } else {
                        if (itemId == C1661R.id.activity_action_select_all) {
                            for (int i4 = 1; i4 < ActivitySummariesActivity.this.getItemAdapter().getItemCount() - 1; i4++) {
                                if (!ActivitySummariesActivity.this.selectedItems.get(i4)) {
                                    int[] iArr = numSelected;
                                    iArr[0] = iArr[0] + 1;
                                    ActivitySummariesActivity.this.selectedItems.set(i4, true);
                                    ActivitySummariesActivity.this.getItemAdapter().notifyItemChanged(i4);
                                }
                            }
                            actionMode.setTitle(ActivitySummariesActivity.this.getString(C1661R.string.number_selected_items, new Object[]{Integer.valueOf(numSelected[0])}));
                            return true;
                        }
                        if (itemId == C1661R.id.activity_action_addto_filter) {
                            List<Long> toFilter = new ArrayList<>();
                            for (int i5 = 0; i5 < ActivitySummariesActivity.this.selectedItems.length(); i5++) {
                                if (ActivitySummariesActivity.this.selectedItems.get(i5) && (summary = ActivitySummariesActivity.this.getItemAdapter().getItem(i5)) != null && summary.getId() != null) {
                                    Long id2 = summary.getId();
                                    toFilter.add(id2);
                                }
                            }
                            ActivitySummariesActivity.this.itemsFilter = toFilter;
                            ActivitySummariesActivity.this.setItemsFilter(ActivitySummariesActivity.this.itemsFilter);
                            ActivitySummariesActivity.this.refresh();
                            processed = true;
                        }
                    }
                    actionMode.finish();
                    ActivitySummariesActivity.this.mActionMode = null;
                    return processed;
                }

                @Override // android.view.ActionMode.Callback
                public void onDestroyActionMode(ActionMode mode) {
                    ActivitySummariesActivity.this.mActionMode = null;
                    for (int i2 = 0; i2 < ActivitySummariesActivity.this.selectedItems.length(); i2++) {
                        if (ActivitySummariesActivity.this.selectedItems.get(i2)) {
                            ActivitySummariesActivity.this.selectedItems.set(i2, false);
                            ActivitySummariesActivity.this.getItemAdapter().notifyItemChanged(i2);
                        }
                    }
                    ActivitySummariesActivity.this.findViewById(C1661R.id.fab).setVisibility(0);
                }
            });
        }
    }

    private LinkedHashMap<String, ActivityKind> fillKindMap() {
        LinkedHashMap<String, ActivityKind> newMap = new LinkedHashMap<>(0);
        newMap.put(getString(C1661R.string.activity_summaries_all_activities), ActivityKind.UNKNOWN);
        for (BaseActivitySummary item : getItemAdapter().getItems()) {
            String activityName = ActivityKind.fromCode(item.getActivityKind()).getLabel(this);
            if (!newMap.containsKey(activityName) && item.getActivityKind() != 0) {
                newMap.put(activityName, ActivityKind.fromCode(item.getActivityKind()));
            }
        }
        return newMap;
    }

    public void resetFetchTimestampToChosenDate() {
        Calendar currentDate = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.ActivitySummariesActivity.3
            @Override // android.app.DatePickerDialog.OnDateSetListener
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar date = Calendar.getInstance();
                date.set(year, monthOfYear, dayOfMonth);
                long timestamp = date.getTimeInMillis() - 1000;
                SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(ActivitySummariesActivity.this.mGBDevice.getAddress()).edit();
                editor.remove("lastSportsActivityTimeMillis");
                editor.putLong("lastSportsActivityTimeMillis", timestamp);
                editor.apply();
            }
        }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteItems(List<BaseActivitySummary> items) {
        for (BaseActivitySummary item : items) {
            try {
                item.delete();
            } catch (Exception e) {
            }
        }
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fetchTrackData() {
        if (this.mGBDevice.isInitialized() && !this.mGBDevice.isBusy()) {
            this.swipeLayout.setRefreshing(true);
            GBApplication.deviceService(this.mGBDevice).onFetchRecordedData(4);
        } else {
            this.swipeLayout.setRefreshing(false);
            if (!this.mGBDevice.isInitialized()) {
                C2505GB.toast(this, getString(C1661R.string.device_not_connected), 0, 3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareMultiple(List<String> paths) {
        ArrayList<Uri> uris = new ArrayList<>();
        for (String path : paths) {
            File file = new File(path);
            uris.add(FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".screenshot_provider", file));
        }
        if (!uris.isEmpty()) {
            Intent intent = new Intent("android.intent.action.SEND_MULTIPLE");
            intent.setType("application/gpx+xml");
            intent.putParcelableArrayListExtra("android.intent.extra.STREAM", uris);
            startActivity(Intent.createChooser(intent, "SHARE"));
            return;
        }
        C2505GB.toast(this, "No selected activity contains a GPX track to share", 0, 3);
    }

    private void showActivityDetail(int position) {
        Intent ActivitySummaryDetailIntent = new Intent(this, (Class<?>) ActivitySummaryDetail.class);
        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        bundle.putSerializable("activityKindMap", this.activityKindMap);
        bundle.putSerializable("itemsFilter", (Serializable) this.itemsFilter);
        bundle.putInt("activityFilter", this.activityFilter);
        bundle.putLong("dateFromFilter", this.dateFromFilter);
        bundle.putLong("dateToFilter", this.dateToFilter);
        bundle.putLong("deviceFilter", this.deviceFilter);
        bundle.putLong("initial_deviceFilter", getDeviceId(this.mGBDevice));
        bundle.putString("nameContainsFilter", this.nameContainsFilter);
        ActivitySummaryDetailIntent.putExtras(bundle);
        ActivitySummaryDetailIntent.putExtra(GBDevice.EXTRA_DEVICE, this.mGBDevice);
        startActivityForResult(ActivitySummaryDetailIntent, 11);
    }

    private void runFilterActivity() {
        Intent filterIntent = new Intent(this, (Class<?>) ActivitySummariesFilter.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("activityKindMap", this.activityKindMap);
        bundle.putSerializable("itemsFilter", (Serializable) this.itemsFilter);
        bundle.putInt("activityFilter", this.activityFilter);
        bundle.putLong("dateFromFilter", this.dateFromFilter);
        bundle.putLong("dateToFilter", this.dateToFilter);
        bundle.putLong("deviceFilter", this.deviceFilter);
        bundle.putLong("initial_deviceFilter", getDeviceId(this.mGBDevice));
        bundle.putString("nameContainsFilter", this.nameContainsFilter);
        filterIntent.putExtras(bundle);
        startActivityForResult(filterIntent, 1);
    }

    private long getDeviceId(GBDevice device) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                Device dbDevice = DBHelper.findDevice(device, handler.getDaoSession());
                long longValue = dbDevice.getId().longValue();
                if (handler != null) {
                    handler.close();
                }
                return longValue;
            } finally {
            }
        } catch (Exception e) {
            return 0L;
        }
    }
}
