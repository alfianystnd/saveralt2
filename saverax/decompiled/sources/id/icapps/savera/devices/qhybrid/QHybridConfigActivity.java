package id.icapps.savera.devices.qhybrid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.util.C2505GB;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Marker;

/* loaded from: classes13.dex */
public class QHybridConfigActivity extends AbstractGBActivity {
    PackageAdapter adapter;
    GBDevice device;
    PackageConfigHelper helper;
    ArrayList<NotificationConfiguration> list;
    SharedPreferences prefs;
    TextView timeOffsetView;
    TextView timezoneOffsetView;
    final int REQUEST_CODE_ADD_APP = 0;
    private boolean hasControl = false;
    BroadcastReceiver fileReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.9
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            boolean error = intent.getBooleanExtra("EXTRA_ERROR", false);
            if (error) {
                C2505GB.toast(QHybridConfigActivity.this.getString(C1661R.string.qhybrid_buttons_overwrite_error), 0, 3);
            } else {
                C2505GB.toast(QHybridConfigActivity.this.getString(C1661R.string.qhybrid_buttons_overwrite_success), 0, 1);
            }
        }
    };
    BroadcastReceiver buttonReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.10
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            C2505GB.toast("Button " + intent.getIntExtra("BUTTON", -1) + " pressed", 0, 1);
        }
    };
    BroadcastReceiver settingsReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.11
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            C2505GB.toast("Setting updated", 0, 1);
            QHybridConfigActivity.this.updateSettings();
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        super.onCreate(savedInstanceState);
        if (this.device == null) {
            C2505GB.toast(this, "Device is null", 1, 3);
            finish();
            return;
        }
        setContentView(C1661R.layout.activity_qhybrid_settings);
        findViewById(C1661R.id.buttonOverwriteButtons).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LocalBroadcastManager.getInstance(QHybridConfigActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_OVERWRITE_BUTTONS));
            }
        });
        this.prefs = GBApplication.getDeviceSpecificSharedPrefs(this.device.getAddress());
        this.timeOffsetView = (TextView) findViewById(C1661R.id.qhybridTimeOffset);
        this.timeOffsetView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int timeOffset = QHybridConfigActivity.this.prefs.getInt("QHYBRID_TIME_OFFSET", 0);
                LinearLayout layout2 = new LinearLayout(QHybridConfigActivity.this);
                layout2.setOrientation(0);
                final NumberPicker hourPicker = new NumberPicker(QHybridConfigActivity.this);
                hourPicker.setMinValue(0);
                hourPicker.setMaxValue(23);
                hourPicker.setValue(timeOffset / 60);
                final NumberPicker minPicker = new NumberPicker(QHybridConfigActivity.this);
                minPicker.setMinValue(0);
                minPicker.setMaxValue(59);
                minPicker.setValue(timeOffset % 60);
                layout2.addView(hourPicker);
                TextView tw = new TextView(QHybridConfigActivity.this);
                tw.setText(":");
                layout2.addView(tw);
                layout2.addView(minPicker);
                layout2.setGravity(17);
                new MaterialAlertDialogBuilder(QHybridConfigActivity.this).setTitle((CharSequence) QHybridConfigActivity.this.getString(C1661R.string.qhybrid_offset_time_by)).setView((View) layout2).setPositiveButton((CharSequence) "ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.2.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        QHybridConfigActivity.this.prefs.edit().putInt("QHYBRID_TIME_OFFSET", (hourPicker.getValue() * 60) + minPicker.getValue()).apply();
                        QHybridConfigActivity.this.updateTimeOffset();
                        LocalBroadcastManager.getInstance(QHybridConfigActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE));
                        C2505GB.toast(QHybridConfigActivity.this.getString(C1661R.string.qhybrid_changes_delay_prompt), 0, 1);
                    }
                }).setNegativeButton((CharSequence) "cancel", (DialogInterface.OnClickListener) null).show();
            }
        });
        updateTimeOffset();
        this.timezoneOffsetView = (TextView) findViewById(C1661R.id.timezoneOffset);
        this.timezoneOffsetView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int timeOffset = QHybridConfigActivity.this.prefs.getInt("QHYBRID_TIMEZONE_OFFSET", 0);
                LinearLayout layout2 = new LinearLayout(QHybridConfigActivity.this);
                layout2.setOrientation(0);
                final NumberPicker hourPicker = new NumberPicker(QHybridConfigActivity.this);
                hourPicker.setMinValue(0);
                hourPicker.setMaxValue(23);
                hourPicker.setValue(timeOffset / 60);
                final NumberPicker minPicker = new NumberPicker(QHybridConfigActivity.this);
                minPicker.setMinValue(0);
                minPicker.setMaxValue(59);
                minPicker.setValue(timeOffset % 60);
                layout2.addView(hourPicker);
                TextView tw = new TextView(QHybridConfigActivity.this);
                tw.setText(":");
                layout2.addView(tw);
                layout2.addView(minPicker);
                layout2.setGravity(17);
                new MaterialAlertDialogBuilder(QHybridConfigActivity.this).setTitle((CharSequence) QHybridConfigActivity.this.getString(C1661R.string.qhybrid_offset_timezone)).setView((View) layout2).setPositiveButton((CharSequence) "ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.3.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        QHybridConfigActivity.this.prefs.edit().putInt("QHYBRID_TIMEZONE_OFFSET", (hourPicker.getValue() * 60) + minPicker.getValue()).apply();
                        QHybridConfigActivity.this.updateTimezoneOffset();
                        LocalBroadcastManager.getInstance(QHybridConfigActivity.this).sendBroadcast(new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_TIMEZONE));
                        C2505GB.toast(QHybridConfigActivity.this.getString(C1661R.string.qhybrid_changes_delay_prompt), 0, 1);
                    }
                }).setNegativeButton((CharSequence) "cancel", (DialogInterface.OnClickListener) null).show();
            }
        });
        updateTimezoneOffset();
        setTitle(C1661R.string.preferences_qhybrid_settings);
        ListView appList = (ListView) findViewById(C1661R.id.qhybrid_appList);
        try {
            this.helper = new PackageConfigHelper(getApplicationContext());
            this.list = this.helper.getNotificationConfigurations();
        } catch (Exception e) {
            C2505GB.toast("error getting configurations", 0, 3, e);
            this.list = new ArrayList<>();
        }
        this.list.add(null);
        PackageAdapter packageAdapter = new PackageAdapter(this, C1661R.layout.qhybrid_package_settings_item, this.list);
        this.adapter = packageAdapter;
        appList.setAdapter((ListAdapter) packageAdapter);
        appList.setOnItemLongClickListener(new C21124());
        appList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Intent notificationIntent = new Intent(QHybridSupport.QHYBRID_COMMAND_NOTIFICATION);
                notificationIntent.putExtra("CONFIG", (NotificationConfiguration) adapterView.getItemAtPosition(i));
                LocalBroadcastManager.getInstance(QHybridConfigActivity.this).sendBroadcast(notificationIntent);
            }
        });
        SeekBar vibeBar = (SeekBar) findViewById(C1661R.id.vibrationStrengthBar);
        vibeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.6
            int start;

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                this.start = seekBar.getProgress();
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                int progress = seekBar.getProgress();
                if (progress == this.start) {
                    return;
                }
                String[] values = {"25", "50", "100"};
                QHybridConfigActivity.this.device.addDeviceInfo(new GenericItem(QHybridSupport.ITEM_VIBRATION_STRENGTH, values[progress]));
                Intent intent = new Intent(QHybridSupport.QHYBRID_COMMAND_UPDATE_SETTINGS);
                intent.putExtra("EXTRA_SETTING", QHybridSupport.ITEM_VIBRATION_STRENGTH);
                LocalBroadcastManager.getInstance(QHybridConfigActivity.this).sendBroadcast(intent);
            }
        });
        if (this.device.getType() == DeviceType.FOSSILQHYBRID && this.device.isInitialized() && this.device.getFirmwareVersion().charAt(2) == '0') {
            updateSettings();
        } else {
            setSettingsError(getString(C1661R.string.watch_not_connected));
        }
    }

    /* renamed from: id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 */
    /* loaded from: classes13.dex */
    class C21124 implements AdapterView.OnItemLongClickListener {
        C21124() {
        }

        @Override // android.widget.AdapterView.OnItemLongClickListener
        public boolean onItemLongClick(final AdapterView<?> adapterView, View view, final int i, long l) {
            PopupMenu menu = new PopupMenu(QHybridConfigActivity.this, view);
            menu.getMenu().add(0, 0, 0, "edit");
            menu.getMenu().add(0, 1, 1, "delete");
            menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.4.1
                /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                /* JADX WARN: Code restructure failed: missing block: B:4:0x0073, code lost:
                
                    return true;
                 */
                @Override // android.widget.PopupMenu.OnMenuItemClickListener
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public boolean onMenuItemClick(android.view.MenuItem r6) {
                    /*
                        r5 = this;
                        int r0 = r6.getItemId()
                        r1 = 1
                        switch(r0) {
                            case 0: goto L3f;
                            case 1: goto L9;
                            default: goto L8;
                        }
                    L8:
                        goto L73
                    L9:
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.this     // Catch: java.lang.Exception -> L2f
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.this     // Catch: java.lang.Exception -> L2f
                        id.icapps.savera.devices.qhybrid.PackageConfigHelper r0 = r0.helper     // Catch: java.lang.Exception -> L2f
                        android.widget.AdapterView r2 = r2     // Catch: java.lang.Exception -> L2f
                        int r3 = r3     // Catch: java.lang.Exception -> L2f
                        java.lang.Object r2 = r2.getItemAtPosition(r3)     // Catch: java.lang.Exception -> L2f
                        id.icapps.savera.devices.qhybrid.NotificationConfiguration r2 = (id.icapps.savera.devices.qhybrid.NotificationConfiguration) r2     // Catch: java.lang.Exception -> L2f
                        r0.deleteNotificationConfiguration(r2)     // Catch: java.lang.Exception -> L2f
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.this     // Catch: java.lang.Exception -> L2f
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.this     // Catch: java.lang.Exception -> L2f
                        androidx.localbroadcastmanager.content.LocalBroadcastManager r0 = androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(r0)     // Catch: java.lang.Exception -> L2f
                        android.content.Intent r2 = new android.content.Intent     // Catch: java.lang.Exception -> L2f
                        java.lang.String r3 = "id.icapps.savera.Q_NOTIFICATION_CONFIG_CHANGED"
                        r2.<init>(r3)     // Catch: java.lang.Exception -> L2f
                        r0.sendBroadcast(r2)     // Catch: java.lang.Exception -> L2f
                        goto L37
                    L2f:
                        r0 = move-exception
                        r2 = 0
                        r3 = 3
                        java.lang.String r4 = "error deleting setting"
                        id.icapps.savera.util.C2505GB.toast(r4, r2, r3, r0)
                    L37:
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.this
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity r0 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.this
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity.access$300(r0)
                        goto L73
                    L3f:
                        id.icapps.savera.devices.qhybrid.TimePicker r0 = new id.icapps.savera.devices.qhybrid.TimePicker
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 r2 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.this
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity r2 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.this
                        android.widget.AdapterView r3 = r2
                        int r4 = r3
                        java.lang.Object r3 = r3.getItemAtPosition(r4)
                        id.icapps.savera.devices.qhybrid.NotificationConfiguration r3 = (id.icapps.savera.devices.qhybrid.NotificationConfiguration) r3
                        r0.<init>(r2, r3)
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$1 r2 = new id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$1
                        r2.<init>()
                        r0.finishListener = r2
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$2 r2 = new id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$2
                        r2.<init>()
                        r0.handsListener = r2
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$3 r2 = new id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4$1$3
                        r2.<init>()
                        r0.vibrationListener = r2
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity$4 r2 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.this
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity r2 = id.icapps.savera.devices.qhybrid.QHybridConfigActivity.this
                        id.icapps.savera.devices.qhybrid.NotificationConfiguration r3 = r0.getSettings()
                        id.icapps.savera.devices.qhybrid.QHybridConfigActivity.access$200(r2, r1, r3)
                    L73:
                        return r1
                    */
                    throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.C21124.AnonymousClass1.onMenuItemClick(android.view.MenuItem):boolean");
                }
            });
            menu.show();
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTimeOffset() {
        int timeOffset = this.prefs.getInt("QHYBRID_TIME_OFFSET", 0);
        DecimalFormat format = new DecimalFormat("00");
        this.timeOffsetView.setText(format.format(timeOffset / 60) + ":" + format.format(timeOffset % 60));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTimezoneOffset() {
        int timeOffset = this.prefs.getInt("QHYBRID_TIMEZONE_OFFSET", 0);
        DecimalFormat format = new DecimalFormat("00");
        this.timezoneOffsetView.setText(format.format(timeOffset / 60) + ":" + format.format(timeOffset % 60));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSettingsEnabled(boolean enables) {
        findViewById(C1661R.id.settingsLayout).setAlpha(enables ? 1.0f : 0.2f);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.devices.qhybrid.QHybridConfigActivity$7 */
    /* loaded from: classes13.dex */
    public class RunnableC21157 implements Runnable {
        RunnableC21157() {
        }

        /* JADX WARN: Removed duplicated region for block: B:18:0x013f A[Catch: JSONException -> 0x01de, LOOP:0: B:16:0x013c->B:18:0x013f, LOOP_END, TryCatch #2 {JSONException -> 0x01de, blocks: (B:46:0x00fc, B:49:0x0103, B:15:0x0115, B:16:0x013c, B:18:0x013f, B:21:0x014c, B:23:0x0152, B:25:0x0166, B:28:0x0177, B:29:0x01b2, B:33:0x0196, B:14:0x010a), top: B:45:0x00fc }] */
        /* JADX WARN: Removed duplicated region for block: B:23:0x0152 A[Catch: JSONException -> 0x01de, TRY_LEAVE, TryCatch #2 {JSONException -> 0x01de, blocks: (B:46:0x00fc, B:49:0x0103, B:15:0x0115, B:16:0x013c, B:18:0x013f, B:21:0x014c, B:23:0x0152, B:25:0x0166, B:28:0x0177, B:29:0x01b2, B:33:0x0196, B:14:0x010a), top: B:45:0x00fc }] */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public void run() {
            /*
                Method dump skipped, instructions count: 487
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.RunnableC21157.run():void");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSettings() {
        runOnUiThread(new RunnableC21157());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setControl(boolean control, NotificationConfiguration config) {
        if (this.hasControl == control) {
            return;
        }
        Intent intent = new Intent(control ? QHybridSupport.QHYBRID_COMMAND_CONTROL : QHybridSupport.QHYBRID_COMMAND_UNCONTROL);
        intent.putExtra("CONFIG", config);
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
    public void refreshList() {
        this.list.clear();
        try {
            this.list.addAll(this.helper.getNotificationConfigurations());
        } catch (Exception e) {
            C2505GB.toast("error getting configurations", 0, 3, e);
        }
        this.list.add(null);
        this.adapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        refreshList();
        ContextCompat.registerReceiver(this, this.buttonReceiver, new IntentFilter(QHybridSupport.QHYBRID_EVENT_BUTTON_PRESS), 4);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.settingsReceiver, new IntentFilter(QHybridSupport.QHYBRID_EVENT_SETTINGS_UPDATED));
        LocalBroadcastManager.getInstance(this).registerReceiver(this.fileReceiver, new IntentFilter(QHybridSupport.QHYBRID_EVENT_FILE_UPLOADED));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        unregisterReceiver(this.buttonReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.settingsReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.fileReceiver);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setSettingsError(final String error) {
        runOnUiThread(new Runnable() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.8
            @Override // java.lang.Runnable
            public void run() {
                QHybridConfigActivity.this.setSettingsEnabled(false);
                ((TextView) QHybridConfigActivity.this.findViewById(C1661R.id.settingsErrorText)).setVisibility(0);
                ((TextView) QHybridConfigActivity.this.findViewById(C1661R.id.settingsErrorText)).setText(error);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public class PackageAdapter extends ArrayAdapter<NotificationConfiguration> {
        PackageManager manager;

        PackageAdapter(Context context, int resource, List<NotificationConfiguration> objects) {
            super(context, resource, objects);
            this.manager = context.getPackageManager();
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            View view2;
            Bitmap bitmap;
            if (view instanceof RelativeLayout) {
                view2 = view;
            } else {
                view2 = ((LayoutInflater) QHybridConfigActivity.this.getSystemService("layout_inflater")).inflate(C1661R.layout.qhybrid_package_settings_item, (ViewGroup) null);
            }
            NotificationConfiguration settings = getItem(position);
            if (settings != null) {
                try {
                    ((ImageView) view2.findViewById(C1661R.id.packageIcon)).setImageDrawable(this.manager.getApplicationIcon(settings.getPackageName()));
                } catch (PackageManager.NameNotFoundException e) {
                    C2505GB.log("error", 3, e);
                }
                ((TextView) view2.findViewById(C1661R.id.packageName)).setText(settings.getAppName());
                Bitmap bitmap2 = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(bitmap2);
                Paint black = new Paint();
                black.setColor(ViewCompat.MEASURED_STATE_MASK);
                black.setStyle(Paint.Style.STROKE);
                black.setStrokeWidth(5.0f);
                c.drawCircle(50.0f, 50.0f, 47.0f, black);
                if (settings.getHour() == -1) {
                    bitmap = bitmap2;
                } else {
                    bitmap = bitmap2;
                    c.drawLine(50, 50, (float) (50 + (Math.sin(Math.toRadians(settings.getHour())) * 25.0d)), (float) (50 - (Math.cos(Math.toRadians(settings.getHour())) * 25.0d)), black);
                }
                if (settings.getMin() != -1) {
                    c.drawLine(50, 50, (float) (50 + (Math.sin(Math.toRadians(settings.getMin())) * 33.0d)), (float) (50 - (Math.cos(Math.toRadians(settings.getMin())) * 33.0d)), black);
                }
                ((ImageView) view2.findViewById(C1661R.id.packageClock)).setImageBitmap(bitmap);
                return view2;
            }
            Button addButton = new Button(QHybridConfigActivity.this);
            addButton.setText(Marker.ANY_NON_NULL_MARKER);
            addButton.setLayoutParams(new RelativeLayout.LayoutParams(-1, -2));
            addButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.QHybridConfigActivity.PackageAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    QHybridConfigActivity.this.startActivityForResult(new Intent(QHybridConfigActivity.this, (Class<?>) QHybridAppChoserActivity.class), 0);
                }
            });
            return addButton;
        }
    }
}
