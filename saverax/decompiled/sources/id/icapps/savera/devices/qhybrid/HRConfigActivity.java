package id.icapps.savera.devices.qhybrid;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomBackgroundWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomTextWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidget;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.Widget;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Version;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes13.dex */
public class HRConfigActivity extends AbstractGBActivity {
    private static final int REQUEST_CODE_IMAGE_EDIT = 2;
    private static final int REQUEST_CODE_IMAGE_PICK = 1;
    private static final int REQUEST_CODE_WIDGET_EDIT = 0;
    private SharedPreferences sharedPreferences;
    private WidgetListAdapter widgetListAdapter;
    private ArrayList<CustomWidget> customWidgets = new ArrayList<>();
    SparseArray<String> widgetButtonsMapping = new SparseArray<>(4);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_hr_settings);
        this.sharedPreferences = GBApplication.getPrefs().getPreferences();
        initMappings();
        loadWidgetConfigs();
        ListView widgetListView = (ListView) findViewById(C1661R.id.qhybrid_widget_list);
        this.widgetListAdapter = new WidgetListAdapter(this.customWidgets);
        widgetListView.setAdapter((ListAdapter) this.widgetListAdapter);
        widgetListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id2) {
                Widget widget = HRConfigActivity.this.widgetListAdapter.getItem(position);
                Intent startIntent = new Intent(HRConfigActivity.this, (Class<?>) WidgetSettingsActivity.class);
                startIntent.putExtra("EXTRA_WIDGET", widget);
                startIntent.putExtra("EXTRA_WIDGET_IDNEX", position);
                startIntent.putExtra("EXTRA_WIDGET_INITIAL_NAME", ((CustomWidget) widget).getName());
                HRConfigActivity.this.startActivityForResult(startIntent, 0);
            }
        });
        loadCustomWidgetList();
        findViewById(C1661R.id.qhybrid_widget_add).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent startIntent = new Intent(HRConfigActivity.this, (Class<?>) WidgetSettingsActivity.class);
                HRConfigActivity.this.startActivityForResult(startIntent, 0);
            }
        });
        findViewById(C1661R.id.qhybrid_set_background).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                new MaterialAlertDialogBuilder(HRConfigActivity.this).setTitle((CharSequence) "whoop whoop").setMessage((CharSequence) "background has to be pushed every time a custom widget changes, causing traffic and battery drain. Consider that when using custom widgets.").setPositiveButton((CharSequence) "ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.3.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Intent pickIntent = new Intent("android.intent.action.PICK");
                        pickIntent.setType("image/*");
                        HRConfigActivity.this.startActivityForResult(pickIntent, 1);
                    }
                }).setNegativeButton((CharSequence) "nah", (DialogInterface.OnClickListener) null).show();
            }
        });
        findViewById(C1661R.id.qhybrid_unset_background).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent intent = new Intent(QHybridSupport.QHYBRID_COMMAND_SET_BACKGROUND_IMAGE);
                intent.putIntegerArrayListExtra("EXTRA_PIXELS", null);
                LocalBroadcastManager.getInstance(HRConfigActivity.this).sendBroadcast(intent);
            }
        });
        for (int i = 0; i < this.widgetButtonsMapping.size(); i++) {
            final int widgetButtonId = this.widgetButtonsMapping.keyAt(i);
            findViewById(widgetButtonId).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Widget.WidgetType[] types = Widget.WidgetType.values();
                    ArrayList<String> names = new ArrayList<>(types.length);
                    for (Widget.WidgetType type : types) {
                        names.add(HRConfigActivity.this.getResources().getString(type.getStringResource()));
                    }
                    Iterator it = HRConfigActivity.this.customWidgets.iterator();
                    while (it.hasNext()) {
                        CustomWidget customWidget = (CustomWidget) it.next();
                        names.add(customWidget.getName());
                    }
                    final String[] nameStrings = (String[]) names.toArray(new String[0]);
                    new MaterialAlertDialogBuilder(HRConfigActivity.this).setItems((CharSequence[]) nameStrings, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HRConfigActivity.5.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            HRConfigActivity.this.saveWidgetSetting(widgetButtonId, which, nameStrings);
                        }
                    }).show();
                }
            });
        }
        List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
        for (GBDevice device : devices) {
            if (device.getType() == DeviceType.FOSSILQHYBRID) {
                String fwVersion_str = device.getFirmwareVersion2();
                Version fwVersion = new Version(fwVersion_str);
                if (fwVersion.compareTo(new Version("2.20")) >= 0) {
                    findViewById(C1661R.id.qhybrid_widget_add).setEnabled(false);
                    for (int i2 = 0; i2 < this.widgetButtonsMapping.size(); i2++) {
                        findViewById(this.widgetButtonsMapping.keyAt(i2)).setEnabled(false);
                    }
                    int i3 = C1661R.id.qhybrid_set_background;
                    findViewById(i3).setEnabled(false);
                    findViewById(C1661R.id.qhybrid_unset_background).setEnabled(false);
                    C2505GB.toast(getString(C1661R.string.fossil_hr_warning_firmware_too_new), 1, 1);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data == null) {
            return;
        }
        if (requestCode != 0) {
            if (requestCode == 1) {
                if (resultCode == -1) {
                    Uri imageUri = data.getData();
                    Intent activityIntent = new Intent();
                    activityIntent.setClass(this, ImageEditActivity.class);
                    activityIntent.setData(imageUri);
                    startActivityForResult(activityIntent, 2);
                    return;
                }
                return;
            }
            if (requestCode == 2 && resultCode == 0) {
                data.setAction(QHybridSupport.QHYBRID_COMMAND_SET_BACKGROUND_IMAGE);
                LocalBroadcastManager.getInstance(this).sendBroadcast(data);
                return;
            }
            return;
        }
        if (resultCode != 0) {
            if (resultCode == 1) {
                CustomWidget widget = (CustomWidget) data.getExtras().get("EXTRA_WIDGET");
                int updateIndex = data.getIntExtra("EXTRA_WIDGET_IDNEX", -1);
                String initialName = data.getStringExtra("EXTRA_WIDGET_INITIAL_NAME");
                String newName = widget.getName();
                String widgetJSON = this.sharedPreferences.getString("FOSSIL_HR_WIDGETS", "{}");
                this.sharedPreferences.edit().putString("FOSSIL_HR_WIDGETS", widgetJSON.replace("custom_" + initialName, "custom_" + newName)).apply();
                this.customWidgets.set(updateIndex, widget);
                loadWidgetConfigs();
                refreshWidgetList();
                saveCustomWidgetList();
                LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_WIDGETS));
                return;
            }
            if (resultCode == 2) {
                int updateIndex2 = data.getIntExtra("EXTRA_WIDGET_IDNEX", -1);
                this.customWidgets.remove(updateIndex2);
                refreshWidgetList();
                saveCustomWidgetList();
                LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_WIDGETS));
                return;
            }
            return;
        }
        this.customWidgets.add((CustomWidget) data.getExtras().get("EXTRA_WIDGET"));
        refreshWidgetList();
        saveCustomWidgetList();
        LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_WIDGETS));
    }

    private void saveCustomWidgetList() {
        try {
            JSONArray widgetArray = new JSONArray();
            Iterator<CustomWidget> it = this.customWidgets.iterator();
            while (it.hasNext()) {
                CustomWidget widget = it.next();
                JSONArray elementArray = new JSONArray();
                Iterator<CustomWidgetElement> it2 = widget.getElements().iterator();
                while (it2.hasNext()) {
                    CustomWidgetElement element = it2.next();
                    JSONObject elementObject = new JSONObject();
                    elementObject.put("type", element.getWidgetElementType().getJsonIdentifier()).put(PackageConfigHelper.DB_ID, element.getId()).put("value", element.getValue()).put("x", element.getX()).put("y", element.getY());
                    elementArray.put(elementObject);
                }
                JSONObject widgetObject = new JSONObject();
                widgetObject.put("name", widget.getName()).put("elements", elementArray);
                widgetArray.put(widgetObject);
            }
            this.sharedPreferences.edit().putString("QHYBRID_CUSTOM_WIDGETS", widgetArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void loadCustomWidgetList() {
        String customWidgetJson = this.sharedPreferences.getString("QHYBRID_CUSTOM_WIDGETS", "[]");
        try {
            JSONArray customWidgets = new JSONArray(customWidgetJson);
            this.customWidgets.clear();
            for (int i = 0; i < customWidgets.length(); i++) {
                JSONObject customWidgetObject = customWidgets.getJSONObject(i);
                CustomWidget widget = new CustomWidget(customWidgetObject.getString("name"), 0, 0, "default");
                JSONArray elements = customWidgetObject.getJSONArray("elements");
                for (int i2 = 0; i2 < elements.length(); i2++) {
                    JSONObject element = elements.getJSONObject(i2);
                    if (element.getString("type").equals("text")) {
                        widget.addElement(new CustomTextWidgetElement(element.getString(PackageConfigHelper.DB_ID), element.getString("value"), element.getInt("x"), element.getInt("y")));
                    } else if (element.getString("type").equals("background")) {
                        widget.addElement(new CustomBackgroundWidgetElement(element.getString(PackageConfigHelper.DB_ID), element.getString("value")));
                    }
                }
                this.customWidgets.add(widget);
            }
            refreshWidgetList();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void refreshWidgetList() {
        this.widgetListAdapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveWidgetSetting(int buttonId, int option, String[] names) {
        String identifier;
        String jsonKey = this.widgetButtonsMapping.get(buttonId);
        Widget.WidgetType[] types = Widget.WidgetType.values();
        if (option < types.length) {
            Widget.WidgetType type = types[option];
            identifier = type.getIdentifier();
        } else {
            identifier = "custom_" + names[option];
        }
        try {
            JSONObject keyConfig = new JSONObject(this.sharedPreferences.getString("FOSSIL_HR_WIDGETS", "{}"));
            if (identifier != null) {
                keyConfig.put(jsonKey, identifier);
            } else {
                keyConfig.remove(jsonKey);
            }
            this.sharedPreferences.edit().putString("FOSSIL_HR_WIDGETS", keyConfig.toString()).apply();
            LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_WIDGETS));
            loadWidgetConfigs();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void loadWidgetConfigs() {
        for (int i = 0; i < this.widgetButtonsMapping.size(); i++) {
            try {
                ((TextView) findViewById(this.widgetButtonsMapping.keyAt(i))).setText(this.widgetButtonsMapping.valueAt(i) + " widget");
            } catch (JSONException e) {
                e.printStackTrace();
                return;
            }
        }
        JSONObject keyConfig = new JSONObject(this.sharedPreferences.getString("FOSSIL_HR_WIDGETS", "{}"));
        Iterator<String> keyIterator = keyConfig.keys();
        while (keyIterator.hasNext()) {
            String position = keyIterator.next();
            int widgetButtonIndex = 0;
            while (true) {
                if (widgetButtonIndex >= this.widgetButtonsMapping.size()) {
                    break;
                }
                if (position.equals(this.widgetButtonsMapping.valueAt(widgetButtonIndex))) {
                    int buttonId = this.widgetButtonsMapping.keyAt(widgetButtonIndex);
                    String function = keyConfig.getString(position);
                    Widget.WidgetType[] types = Widget.WidgetType.values();
                    if (function.startsWith("custom_")) {
                        ((TextView) findViewById(buttonId)).setText(position + " widget: " + function.substring(7));
                        break;
                    }
                    int widgetIdIndex = 0;
                    while (true) {
                        if (widgetIdIndex >= types.length) {
                            break;
                        }
                        String widgetIdMappingValue = types[widgetIdIndex].getIdentifier();
                        if (widgetIdMappingValue == null || !widgetIdMappingValue.equals(function)) {
                            widgetIdIndex++;
                        } else {
                            ((TextView) findViewById(buttonId)).setText(position + " widget: " + ((Object) getResources().getText(types[widgetIdIndex].getStringResource())));
                            break;
                        }
                    }
                }
                widgetButtonIndex++;
            }
        }
    }

    private void initMappings() {
        this.widgetButtonsMapping.put(C1661R.id.qhybrid_button_widget_top, "top");
        this.widgetButtonsMapping.put(C1661R.id.qhybrid_button_widget_right, "right");
        this.widgetButtonsMapping.put(C1661R.id.qhybrid_button_widget_bottom, "bottom");
        this.widgetButtonsMapping.put(C1661R.id.qhybrid_button_widget_left, "left");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public class WidgetListAdapter extends ArrayAdapter<CustomWidget> {
        public WidgetListAdapter(List<CustomWidget> objects) {
            super(HRConfigActivity.this, 0, objects);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = new TextView(getContext());
            }
            TextView view = (TextView) convertView;
            view.setText(getItem(position).getName());
            view.setTextSize(25.0f);
            return view;
        }
    }
}
