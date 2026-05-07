package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.devices.qhybrid.TimePicker;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.util.C2505GB;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;

/* loaded from: classes13.dex */
public class QHybridAppChoserActivity extends AbstractGBActivity {
    boolean hasControl = false;
    private PackageConfigHelper helper;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_app_choser);
        this.helper = new PackageConfigHelper(getApplicationContext());
        final ListView appList = (ListView) findViewById(C1661R.id.qhybrid_appChooserList);
        final PackageManager manager = getPackageManager();
        final List<PackageInfo> packages = manager.getInstalledPackages(0);
        new Thread(new Runnable() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.1
            @Override // java.lang.Runnable
            public void run() {
                final IdentityHashMap<PackageInfo, String> nameMap = new IdentityHashMap<>(packages.size());
                for (PackageInfo info : packages) {
                    CharSequence label = manager.getApplicationLabel(info.applicationInfo);
                    if (label == null) {
                        label = info.packageName;
                    }
                    nameMap.put(info, label.toString());
                }
                Collections.sort(packages, new Comparator<PackageInfo>() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.1.1
                    @Override // java.util.Comparator
                    public int compare(PackageInfo packageInfo, PackageInfo t1) {
                        return ((String) nameMap.get(packageInfo)).compareToIgnoreCase((String) nameMap.get(t1));
                    }
                });
                QHybridAppChoserActivity.this.runOnUiThread(new Runnable() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.1.2
                    @Override // java.lang.Runnable
                    public void run() {
                        appList.setAdapter((ListAdapter) new ConfigArrayAdapter(QHybridAppChoserActivity.this, C1661R.layout.qhybrid_app_view, packages, manager));
                        QHybridAppChoserActivity.this.findViewById(C1661R.id.qhybrid_packageChooserLoading).setVisibility(8);
                    }
                });
            }
        }).start();
        appList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                QHybridAppChoserActivity.this.showPackageDialog((PackageInfo) packages.get(i));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setControl(boolean control) {
        if (this.hasControl == control) {
            return;
        }
        Intent intent = new Intent(control ? QHybridSupport.QHYBRID_COMMAND_CONTROL : QHybridSupport.QHYBRID_COMMAND_UNCONTROL);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        this.hasControl = control;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHands(NotificationConfiguration config) {
        sendControl(config, QHybridSupport.QHYBRID_COMMAND_SET);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void vibrate(NotificationConfiguration config) {
        sendControl(config, QHybridSupport.QHYBRID_COMMAND_VIBRATE);
    }

    private void sendControl(NotificationConfiguration config, String request) {
        Intent intent = new Intent(request);
        intent.putExtra("CONFIG", config);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPackageDialog(PackageInfo info) {
        TimePicker picker = new TimePicker(this, info);
        picker.finishListener = new TimePicker.OnFinishListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.3
            @Override // id.icapps.savera.devices.qhybrid.TimePicker.OnFinishListener
            public void onFinish(boolean success, NotificationConfiguration config) {
                QHybridAppChoserActivity.this.setControl(false);
                if (success) {
                    try {
                        QHybridAppChoserActivity.this.helper.saveNotificationConfiguration(config);
                        LocalBroadcastManager.getInstance(QHybridAppChoserActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_NOTIFICATION_CONFIG_CHANGED));
                    } catch (Exception e) {
                        C2505GB.toast("error saving configuration", 0, 3, e);
                    }
                    QHybridAppChoserActivity.this.finish();
                }
            }
        };
        picker.handsListener = new TimePicker.OnHandsSetListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.4
            @Override // id.icapps.savera.devices.qhybrid.TimePicker.OnHandsSetListener
            public void onHandsSet(NotificationConfiguration config) {
                QHybridAppChoserActivity.this.setHands(config);
            }
        };
        picker.vibrationListener = new TimePicker.OnVibrationSetListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridAppChoserActivity.5
            @Override // id.icapps.savera.devices.qhybrid.TimePicker.OnVibrationSetListener
            public void onVibrationSet(NotificationConfiguration config) {
                QHybridAppChoserActivity.this.vibrate(config);
            }
        };
        setControl(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        setControl(false);
        finish();
    }

    /* loaded from: classes13.dex */
    class ConfigArrayAdapter extends ArrayAdapter<PackageInfo> {
        PackageManager manager;

        public ConfigArrayAdapter(Context context, int resource, List<PackageInfo> objects, PackageManager manager) {
            super(context, resource, objects);
            this.manager = manager;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            if (view == null) {
                view = ((LayoutInflater) QHybridAppChoserActivity.this.getSystemService("layout_inflater")).inflate(C1661R.layout.qhybrid_app_view, (ViewGroup) null);
            }
            ApplicationInfo info = getItem(position).applicationInfo;
            ((ImageView) view.findViewById(C1661R.id.qhybrid_appChooserItemIcon)).setImageDrawable(this.manager.getApplicationIcon(info));
            ((TextView) view.findViewById(C1661R.id.qhybrid_appChooserItemText)).setText(this.manager.getApplicationLabel(info));
            return view;
        }
    }
}
