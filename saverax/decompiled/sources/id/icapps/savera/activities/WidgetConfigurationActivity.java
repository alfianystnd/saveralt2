package id.icapps.savera.activities;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Pair;
import android.widget.ListView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.WidgetPreferenceStorage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class WidgetConfigurationActivity extends Activity implements GBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WidgetConfigurationActivity.class);
    LinkedHashMap<String, Pair<String, Integer>> allDevices;
    int mAppWidgetId;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        AbstractGBActivity.init(this, 1);
        super.onCreate(savedInstanceState);
        setResult(0);
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            this.mAppWidgetId = extras.getInt("appWidgetId", 0);
        }
        Intent resultValue = new Intent();
        resultValue.putExtra("appWidgetId", this.mAppWidgetId);
        setResult(0, resultValue);
        if (this.mAppWidgetId == 0) {
            finish();
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(C1661R.string.widget_settings_select_device_title);
        this.allDevices = getAllDevices(getApplicationContext());
        List<String> list = new ArrayList<>();
        for (Map.Entry<String, Pair<String, Integer>> item : this.allDevices.entrySet()) {
            list.add(item.getKey());
        }
        String[] allDevicesString = (String[]) list.toArray(new String[0]);
        builder.setSingleChoiceItems((CharSequence[]) allDevicesString, 0, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WidgetConfigurationActivity.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ListView lw = ((AlertDialog) dialog).getListView();
                int selectedItemPosition = lw.getCheckedItemPosition();
                if (selectedItemPosition > -1) {
                    Map.Entry<String, Pair<String, Integer>> selectedItem = (Map.Entry) WidgetConfigurationActivity.this.allDevices.entrySet().toArray()[selectedItemPosition];
                    WidgetPreferenceStorage widgetPreferenceStorage = new WidgetPreferenceStorage();
                    widgetPreferenceStorage.saveWidgetPrefs(WidgetConfigurationActivity.this.getApplicationContext(), String.valueOf(WidgetConfigurationActivity.this.mAppWidgetId), (String) selectedItem.getValue().first);
                }
                Intent resultValue2 = new Intent();
                resultValue2.putExtra("appWidgetId", WidgetConfigurationActivity.this.mAppWidgetId);
                WidgetConfigurationActivity.this.setResult(-1, resultValue2);
                WidgetConfigurationActivity.this.finish();
            }
        });
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public LinkedHashMap getAllDevices(Context appContext) {
        GBApplication gbApp = (GBApplication) appContext;
        LinkedHashMap<String, Pair<String, Integer>> newMap = new LinkedHashMap<>(1);
        List<? extends GBDevice> devices = gbApp.getDeviceManager().getDevices();
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession daoSession = handler.getDaoSession();
                for (GBDevice device : devices) {
                    DeviceCoordinator coordinator = device.getDeviceCoordinator();
                    Device dbDevice = DBHelper.findDevice(device, daoSession);
                    int icon = device.getEnabledDisabledIconResource();
                    if (dbDevice != null && coordinator != null && (coordinator.supportsActivityDataFetching() || coordinator.supportsActivityTracking())) {
                        if (!newMap.containsKey(device.getAliasOrName())) {
                            newMap.put(device.getAliasOrName(), new Pair<>(device.getAddress(), Integer.valueOf(icon)));
                        }
                    }
                }
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error getting list of all devices: " + e);
        }
        return newMap;
    }

    @Override // id.icapps.savera.activities.GBActivity
    public void setLanguage(Locale language, boolean invalidateLanguage) {
        AndroidUtils.setLanguage(this, language);
    }
}
