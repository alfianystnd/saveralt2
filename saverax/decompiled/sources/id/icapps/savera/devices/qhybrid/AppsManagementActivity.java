package id.icapps.savera.devices.qhybrid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.util.C2505GB;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;

/* loaded from: classes13.dex */
public class AppsManagementActivity extends AbstractGBActivity {
    String[] appNames;
    ListView appsListView;
    BroadcastReceiver deviceUpdateReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.AppsManagementActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AppsManagementActivity.this.refreshInstalledApps();
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_apps_management);
        initViews();
        refreshInstalledApps();
    }

    private void toast(String data) {
        C2505GB.toast(data, 1, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshInstalledApps() {
        try {
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
            Iterator<GBDevice> it = devices.iterator();
            if (it.hasNext()) {
                GBDevice device = it.next();
                if (device.getType() == DeviceType.FOSSILQHYBRID && device.isConnected()) {
                    if ((device.getModel().startsWith("DN") || device.getModel().startsWith("IV")) && device.getState() == GBDevice.State.INITIALIZED) {
                        String installedAppsJson = device.getDeviceInfo("INSTALLED_APPS").getDetails();
                        if (installedAppsJson == null || installedAppsJson.isEmpty()) {
                            throw new RuntimeException("can't get installed apps");
                        }
                        JSONArray apps = new JSONArray(installedAppsJson);
                        this.appNames = new String[apps.length()];
                        for (int i = 0; i < apps.length(); i++) {
                            this.appNames[i] = apps.getString(i);
                        }
                        this.appsListView.setAdapter((ListAdapter) new AppsListAdapter(this, this.appNames));
                        return;
                    }
                    return;
                }
                return;
            }
            throw new RuntimeException("Device not connected");
        } catch (JSONException e) {
            toast(e.getMessage());
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public class AppsListAdapter extends ArrayAdapter<String> {
        public AppsListAdapter(Context context, String[] objects) {
            super(context, 0, objects);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                LayoutInflater inflater = LayoutInflater.from(getContext());
                convertView = inflater.inflate(C1661R.layout.fossil_hr_row_installed_app, (ViewGroup) null);
            }
            TextView nameView = (TextView) convertView.findViewById(C1661R.id.fossil_hr_row_app_name);
            nameView.setText(getItem(position));
            return nameView;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.deviceUpdateReceiver);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(this.deviceUpdateReceiver, new IntentFilter(GBDevice.ACTION_DEVICE_CHANGED));
    }

    private void initViews() {
        this.appsListView = (ListView) findViewById(C1661R.id.qhybrid_apps_list);
        this.appsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.AppsManagementActivity.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, final int position, long id2) {
                PopupMenu menu = new PopupMenu(AppsManagementActivity.this, view);
                menu.getMenu().add("uninstall").setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.AppsManagementActivity.2.1
                    @Override // android.view.MenuItem.OnMenuItemClickListener
                    public boolean onMenuItemClick(MenuItem item) {
                        Intent intent = new Intent(QHybridSupport.QHYBRID_COMMAND_UNINSTALL_APP);
                        intent.putExtra("EXTRA_APP_NAME", AppsManagementActivity.this.appNames[position]);
                        LocalBroadcastManager.getInstance(AppsManagementActivity.this).sendBroadcast(intent);
                        return true;
                    }
                });
                menu.show();
            }
        });
    }
}
