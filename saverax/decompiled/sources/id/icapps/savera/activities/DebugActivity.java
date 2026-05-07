package id.icapps.savera.activities;

import android.R;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.bluetooth.BluetoothDevice;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Pair;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NavUtils;
import androidx.core.app.NotificationCompat;
import androidx.core.app.RemoteInput;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import cyanogenmod.externalviews.ExternalViewProviderService;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Widget;
import id.icapps.savera.activities.DebugActivity;
import id.icapps.savera.adapter.SpinnerWithIconAdapter;
import id.icapps.savera.adapter.SpinnerWithIconItem;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.externalevents.opentracks.OpenTracksContentObserver;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.PendingIntentUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.WidgetPreferenceStorage;
import java.io.File;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class DebugActivity extends AbstractGBActivity {
    private static final String ACTION_REPLY = "id.icapps.savera.DebugActivity.action.reply";
    private static final String EXTRA_REPLY = "reply";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DebugActivity.class);
    public static final long SELECT_DEVICE = -1;
    private static final int SELECT_DEVICE_REQUEST_CODE = 1;
    private static Bundle dataLossSave;
    private EditText editContent;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.DebugActivity.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String str = (String) Objects.requireNonNull(intent.getAction());
            switch (str.hashCode()) {
                case 102069393:
                    if (str.equals(DebugActivity.ACTION_REPLY)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1030670441:
                    if (str.equals(DeviceService.ACTION_REALTIME_SAMPLES)) {
                        c = 1;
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
                    Bundle remoteInput = RemoteInput.getResultsFromIntent(intent);
                    CharSequence reply = remoteInput.getCharSequence(DebugActivity.EXTRA_REPLY);
                    DebugActivity.LOG.info("got wearable reply: " + ((Object) reply));
                    C2505GB.toast(context, "got wearable reply: " + ((Object) reply), 0, 1);
                    return;
                case 1:
                    DebugActivity.this.handleRealtimeSample(intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                    return;
                default:
                    DebugActivity.LOG.info("ignoring intent action " + intent.getAction());
                    return;
            }
        }
    };
    private long selectedTestDeviceKey = -1;
    private String selectedTestDeviceMAC;
    private Spinner sendTypeSpinner;

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRealtimeSample(Serializable extra) {
        if (extra instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) extra;
            C2505GB.toast(this, "Heart Rate measured: " + sample.getHeartRate(), 1, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_debug);
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_REPLY);
        filter.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filter);
        ContextCompat.registerReceiver(this, this.mReceiver, filter, 2);
        this.editContent = (EditText) findViewById(C1661R.id.editContent);
        ArrayList<String> spinnerArray = new ArrayList<>();
        for (NotificationType notificationType : NotificationType.sortedValues()) {
            spinnerArray.add(notificationType.name());
        }
        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<>(this, R.layout.simple_spinner_dropdown_item, spinnerArray);
        this.sendTypeSpinner = (Spinner) findViewById(C1661R.id.sendTypeSpinner);
        this.sendTypeSpinner.setAdapter((SpinnerAdapter) spinnerArrayAdapter);
        Button sendButton = (Button) findViewById(C1661R.id.sendButton);
        sendButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NotificationSpec notificationSpec = new NotificationSpec();
                String testString = DebugActivity.this.editContent.getText().toString();
                notificationSpec.phoneNumber = testString;
                notificationSpec.body = testString;
                notificationSpec.sender = testString;
                notificationSpec.subject = testString;
                if (notificationSpec.type != NotificationType.GENERIC_SMS) {
                    notificationSpec.sourceAppId = BuildConfig.APPLICATION_ID;
                }
                notificationSpec.sourceName = DebugActivity.this.getApplicationContext().getApplicationInfo().loadLabel(DebugActivity.this.getApplicationContext().getPackageManager()).toString();
                notificationSpec.type = NotificationType.sortedValues()[DebugActivity.this.sendTypeSpinner.getSelectedItemPosition()];
                notificationSpec.pebbleColor = notificationSpec.type.color;
                notificationSpec.attachedActions = new ArrayList<>();
                if (notificationSpec.type == NotificationType.GENERIC_SMS) {
                    NotificationSpec.Action replyAction = new NotificationSpec.Action();
                    replyAction.title = "Reply";
                    replyAction.type = 2;
                    notificationSpec.attachedActions.add(replyAction);
                } else if (notificationSpec.type == NotificationType.CONVERSATIONS) {
                    NotificationSpec.Action replyAction2 = new NotificationSpec.Action();
                    replyAction2.title = "Reply";
                    replyAction2.type = 1;
                    notificationSpec.attachedActions.add(replyAction2);
                }
                GBApplication.deviceService().onNotification(notificationSpec);
            }
        });
        Button incomingCallButton = (Button) findViewById(C1661R.id.incomingCallButton);
        incomingCallButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CallSpec callSpec = new CallSpec();
                callSpec.command = 2;
                callSpec.number = DebugActivity.this.editContent.getText().toString();
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        });
        Button outgoingCallButton = (Button) findViewById(C1661R.id.outgoingCallButton);
        outgoingCallButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CallSpec callSpec = new CallSpec();
                callSpec.command = 3;
                callSpec.number = DebugActivity.this.editContent.getText().toString();
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        });
        Button startCallButton = (Button) findViewById(C1661R.id.startCallButton);
        startCallButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CallSpec callSpec = new CallSpec();
                callSpec.command = 5;
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        });
        Button endCallButton = (Button) findViewById(C1661R.id.endCallButton);
        endCallButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CallSpec callSpec = new CallSpec();
                callSpec.command = 6;
                GBApplication.deviceService().onSetCallState(callSpec);
            }
        });
        Button rebootButton = (Button) findViewById(C1661R.id.rebootButton);
        rebootButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBApplication.deviceService().onReset(1);
            }
        });
        Button factoryResetButton = (Button) findViewById(C1661R.id.factoryResetButton);
        factoryResetButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                new MaterialAlertDialogBuilder(DebugActivity.this).setCancelable(true).setTitle(C1661R.string.debugactivity_really_factoryreset_title).setMessage(C1661R.string.debugactivity_really_factoryreset).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.8.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        GBApplication.deviceService().onReset(2);
                    }
                }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.8.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                }).show();
            }
        });
        Button heartRateButton = (Button) findViewById(C1661R.id.HeartRateButton);
        heartRateButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                C2505GB.toast("Measuring heart rate, please wait...", 1, 1);
                GBApplication.deviceService().onHeartRateTest();
            }
        });
        Button setFetchTimeButton = (Button) findViewById(C1661R.id.SetFetchTimeButton);
        setFetchTimeButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Calendar currentDate = Calendar.getInstance();
                Context context = DebugActivity.this.getApplicationContext();
                if (context instanceof GBApplication) {
                    GBApplication gbApp = (GBApplication) context;
                    final List<GBDevice> devices = gbApp.getDeviceManager().getSelectedDevices();
                    if (devices.size() == 0) {
                        C2505GB.toast("Device not selected/connected", 1, 1);
                    } else {
                        new DatePickerDialog(DebugActivity.this, new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.DebugActivity.10.1
                            @Override // android.app.DatePickerDialog.OnDateSetListener
                            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                                Calendar date = Calendar.getInstance();
                                date.set(year, monthOfYear, dayOfMonth);
                                long timestamp = date.getTimeInMillis() - 1000;
                                C2505GB.toast("Setting lastSyncTimeMillis: " + timestamp, 1, 1);
                                for (GBDevice device : devices) {
                                    SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()).edit();
                                    editor.remove("lastSyncTimeMillis");
                                    editor.putLong("lastSyncTimeMillis", timestamp);
                                    editor.apply();
                                }
                            }
                        }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
                    }
                }
            }
        });
        Button setWeatherButton = (Button) findViewById(C1661R.id.setWeatherButton);
        setWeatherButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (Weather.getInstance().getWeatherSpec() == null) {
                    WeatherSpec weatherSpec = new WeatherSpec();
                    weatherSpec.forecasts = new ArrayList<>();
                    weatherSpec.location = "Green Hill";
                    weatherSpec.currentConditionCode = 601;
                    weatherSpec.currentCondition = Weather.getConditionString(weatherSpec.currentConditionCode);
                    weatherSpec.currentTemp = 288;
                    weatherSpec.currentHumidity = 30;
                    weatherSpec.windSpeed = 10.0f;
                    weatherSpec.windDirection = 12;
                    weatherSpec.timestamp = (int) (System.currentTimeMillis() / 1000);
                    weatherSpec.todayMinTemp = DfuBaseService.NOTIFICATION_ID;
                    weatherSpec.todayMaxTemp = 298;
                    for (int i = 0; i < 5; i++) {
                        WeatherSpec.Daily gbForecast = new WeatherSpec.Daily();
                        gbForecast.minTemp = i + 10 + 273;
                        gbForecast.maxTemp = i + 25 + 273;
                        gbForecast.conditionCode = ExternalViewProviderService.Provider.DEFAULT_WINDOW_FLAGS;
                        weatherSpec.forecasts.add(gbForecast);
                    }
                    Weather.getInstance().setWeatherSpec(new ArrayList(Collections.singletonList(weatherSpec)));
                }
                ArrayList<WeatherSpec> specs = new ArrayList<>(Weather.getInstance().getWeatherSpecs());
                GBApplication.deviceService().onSendWeather(specs);
            }
        });
        Button showCachedWeatherButton = (Button) findViewById(C1661R.id.showCachedWeatherButton);
        showCachedWeatherButton.setOnClickListener(new ViewOnClickListenerC173612());
        Button setMusicInfoButton = (Button) findViewById(C1661R.id.setMusicInfoButton);
        setMusicInfoButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MusicSpec musicSpec = new MusicSpec();
                String testString = DebugActivity.this.editContent.getText().toString();
                musicSpec.artist = testString + "(artist)";
                musicSpec.album = testString + "(album)";
                musicSpec.track = testString + "(track)";
                musicSpec.duration = 10;
                musicSpec.trackCount = 5;
                musicSpec.trackNr = 2;
                GBApplication.deviceService().onSetMusicInfo(musicSpec);
                MusicStateSpec stateSpec = new MusicStateSpec();
                stateSpec.position = 0;
                stateSpec.state = (byte) 1;
                stateSpec.playRate = 100;
                stateSpec.repeat = (byte) 1;
                stateSpec.shuffle = (byte) 1;
                GBApplication.deviceService().onSetMusicState(stateSpec);
            }
        });
        Button setTimeButton = (Button) findViewById(C1661R.id.setTimeButton);
        setTimeButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBApplication.deviceService().onSetTime();
            }
        });
        Button testNotificationButton = (Button) findViewById(C1661R.id.testNotificationButton);
        testNotificationButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.testNotification();
            }
        });
        Button testPebbleKitNotificationButton = (Button) findViewById(C1661R.id.testPebbleKitNotificationButton);
        testPebbleKitNotificationButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.testPebbleKitNotification();
            }
        });
        Button fetchDebugLogsButton = (Button) findViewById(C1661R.id.fetchDebugLogsButton);
        fetchDebugLogsButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBApplication.deviceService().onFetchRecordedData(16);
            }
        });
        Button testNewFunctionalityButton = (Button) findViewById(C1661R.id.testNewFunctionality);
        testNewFunctionalityButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.testNewFunctionality();
            }
        });
        Button shareLogButton = (Button) findViewById(C1661R.id.shareLog);
        shareLogButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SharedPreferences sharedPrefs = PreferenceManager.getDefaultSharedPreferences(DebugActivity.this);
                Prefs prefs = new Prefs(sharedPrefs);
                boolean logging_enabled = prefs.getBoolean("log_to_file", false);
                if (logging_enabled) {
                    DebugActivity.this.showLogSharingWarning();
                } else {
                    DebugActivity.this.showLogSharingNotEnabledAlert();
                }
            }
        });
        Button showWidgetsButton = (Button) findViewById(C1661R.id.showWidgetsButton);
        showWidgetsButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.showAllRegisteredAppWidgets();
            }
        });
        Button unregisterWidgetsButton = (Button) findViewById(C1661R.id.deleteWidgets);
        unregisterWidgetsButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.unregisterAllRegisteredAppWidgets();
            }
        });
        Button showWidgetsPrefsButton = (Button) findViewById(C1661R.id.showWidgetsPrefs);
        showWidgetsPrefsButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.showAppWidgetsPrefs();
            }
        });
        Button deleteWidgetsPrefsButton = (Button) findViewById(C1661R.id.deleteWidgetsPrefs);
        deleteWidgetsPrefsButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DebugActivity.this.deleteWidgetsPrefs();
            }
        });
        Button removeDevicePreferencesButton = (Button) findViewById(C1661R.id.removeDevicePreferences);
        removeDevicePreferencesButton.setOnClickListener(new ViewOnClickListenerC174924());
        Button runDebugFunction = (Button) findViewById(C1661R.id.runDebugFunction);
        runDebugFunction.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
            }
        });
        Button addDeviceButtonDebug = (Button) findViewById(C1661R.id.addDeviceButtonDebug);
        addDeviceButtonDebug.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.26
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Map<String, Pair<Long, Integer>> allDevices = DebugActivity.getAllSupportedDevices(DebugActivity.this.getApplicationContext());
                LinearLayout linearLayout = new LinearLayout(DebugActivity.this);
                linearLayout.setOrientation(1);
                LinearLayout macLayout = new LinearLayout(DebugActivity.this);
                macLayout.setOrientation(0);
                macLayout.setPadding(20, 0, 20, 0);
                TextView textView = new TextView(DebugActivity.this);
                textView.setText("MAC Address: ");
                EditText editText = new EditText(DebugActivity.this);
                DebugActivity.this.selectedTestDeviceMAC = DebugActivity.this.randomMac();
                editText.setText(DebugActivity.this.selectedTestDeviceMAC);
                editText.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.DebugActivity.26.1
                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    }

                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable editable) {
                        DebugActivity.this.selectedTestDeviceMAC = editable.toString();
                    }
                });
                macLayout.addView(textView);
                macLayout.addView(editText);
                Spinner deviceListSpinner = new Spinner(DebugActivity.this);
                ArrayList<SpinnerWithIconItem> deviceListArray = new ArrayList<>();
                for (Map.Entry<String, Pair<Long, Integer>> item : allDevices.entrySet()) {
                    deviceListArray.add(new SpinnerWithIconItem(item.getKey(), (Long) item.getValue().first, ((Integer) item.getValue().second).intValue()));
                }
                SpinnerWithIconAdapter deviceListAdapter = new SpinnerWithIconAdapter(DebugActivity.this, C1661R.layout.spinner_with_image_layout, C1661R.id.spinner_item_text, deviceListArray);
                deviceListSpinner.setAdapter((SpinnerAdapter) deviceListAdapter);
                DebugActivity.this.addListenerOnSpinnerDeviceSelection(deviceListSpinner);
                linearLayout.addView(deviceListSpinner);
                linearLayout.addView(macLayout);
                new MaterialAlertDialogBuilder(DebugActivity.this).setCancelable(true).setTitle(C1661R.string.add_test_device).setView((View) linearLayout).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.26.3
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        DebugActivity.createTestDevice(DebugActivity.this, DebugActivity.this.selectedTestDeviceKey, DebugActivity.this.selectedTestDeviceMAC, null);
                    }
                }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.26.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                }).show();
            }
        });
        CheckBox activity_list_debug_extra_time_range = (CheckBox) findViewById(C1661R.id.activity_list_debug_extra_time_range);
        activity_list_debug_extra_time_range.setAllCaps(true);
        boolean activity_list_debug_extra_time_range_value = GBApplication.getPrefs().getPreferences().getBoolean("activity_list_debug_extra_time_range", false);
        activity_list_debug_extra_time_range.setChecked(activity_list_debug_extra_time_range_value);
        activity_list_debug_extra_time_range.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.activities.DebugActivity.27
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                GBApplication.getPrefs().getPreferences().getBoolean("activity_list_debug_extra_time_range", false);
                SharedPreferences.Editor editor = GBApplication.getPrefs().getPreferences().edit();
                editor.putBoolean("activity_list_debug_extra_time_range", b).apply();
            }
        });
        Button startFitnessAppTracking = (Button) findViewById(C1661R.id.startFitnessAppTracking);
        startFitnessAppTracking.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.28
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                OpenTracksController.startRecording(DebugActivity.this);
            }
        });
        Button stopFitnessAppTracking = (Button) findViewById(C1661R.id.stopFitnessAppTracking);
        stopFitnessAppTracking.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                OpenTracksController.stopRecording(DebugActivity.this);
            }
        });
        Button stopPhoneGpsLocationListener = (Button) findViewById(C1661R.id.stopPhoneGpsLocationListener);
        stopPhoneGpsLocationListener.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GBLocationService.stop(DebugActivity.this, null);
            }
        });
        Button showCompanionDevices = (Button) findViewById(C1661R.id.showCompanionDevices);
        showCompanionDevices.setVisibility(Build.VERSION.SDK_INT >= 26 ? 0 : 8);
        showCompanionDevices.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.31
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT < 26) {
                    DebugActivity.LOG.warn("Android version < O, companion devices not supported");
                    return;
                }
                CompanionDeviceManager manager = (CompanionDeviceManager) GBApplication.getContext().getSystemService("companiondevice");
                List<String> associations = new ArrayList<>(manager.getAssociations());
                Collections.sort(associations);
                String companionDevicesList = String.format(Locale.ROOT, "%d companion devices", Integer.valueOf(associations.size()));
                if (!associations.isEmpty()) {
                    companionDevicesList = companionDevicesList + "\n\n" + ((Object) StringUtils.join(org.apache.commons.lang3.StringUtils.f882LF, (String[]) associations.toArray(new String[0])));
                }
                new MaterialAlertDialogBuilder(DebugActivity.this).setCancelable(false).setTitle((CharSequence) "Companion Devices").setMessage((CharSequence) companionDevicesList).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.31.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                    }
                }).show();
            }
        });
        Button pairAsCompanion = (Button) findViewById(C1661R.id.pairAsCompanion);
        pairAsCompanion.setVisibility(Build.VERSION.SDK_INT >= 26 ? 0 : 8);
        pairAsCompanion.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DebugActivity.this.m1107lambda$onCreate$0$idicappssaveraactivitiesDebugActivity(view);
            }
        });
        Button showStatusFitnessAppTracking = (Button) findViewById(C1661R.id.showStatusFitnessAppTracking);
        showStatusFitnessAppTracking.setOnClickListener(new ViewOnClickListenerC175832());
        Button cameraOpenButton = (Button) findViewById(C1661R.id.cameraOpen);
        cameraOpenButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.33
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent cameraIntent = new Intent(DebugActivity.this.getApplicationContext(), (Class<?>) CameraActivity.class);
                cameraIntent.setFlags(268435456);
                cameraIntent.putExtra(CameraActivity.intentExtraEvent, GBDeviceEventCameraRemote.eventToInt(GBDeviceEventCameraRemote.Event.OPEN_CAMERA));
                DebugActivity.this.getApplicationContext().startActivity(cameraIntent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.activities.DebugActivity$12 */
    /* loaded from: classes5.dex */
    public class ViewOnClickListenerC173612 implements View.OnClickListener {
        ViewOnClickListenerC173612() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            final List<WeatherSpec> weatherSpecs = Weather.getInstance().getWeatherSpecs();
            if (weatherSpecs == null || weatherSpecs.isEmpty()) {
                DebugActivity.this.displayWeatherInfo(null);
                return;
            }
            if (weatherSpecs.size() == 1) {
                DebugActivity.this.displayWeatherInfo(weatherSpecs.get(0));
                return;
            }
            String[] weatherLocations = new String[weatherSpecs.size()];
            for (int i = 0; i < weatherSpecs.size(); i++) {
                weatherLocations[i] = weatherSpecs.get(i).location;
            }
            new MaterialAlertDialogBuilder(DebugActivity.this).setCancelable(true).setTitle((CharSequence) "Choose Location").setItems((CharSequence[]) weatherLocations, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$12$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    DebugActivity.ViewOnClickListenerC173612.this.m1108lambda$onClick$0$idicappssaveraactivitiesDebugActivity$12(weatherSpecs, dialogInterface, i2);
                }
            }).setNegativeButton((CharSequence) "Cancel", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$12$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    DebugActivity.ViewOnClickListenerC173612.lambda$onClick$1(dialogInterface, i2);
                }
            }).show();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onClick$0$id-icapps-savera-activities-DebugActivity$12, reason: not valid java name */
        public /* synthetic */ void m1108lambda$onClick$0$idicappssaveraactivitiesDebugActivity$12(List weatherSpecs, DialogInterface dialog, int which) {
            DebugActivity.this.displayWeatherInfo((WeatherSpec) weatherSpecs.get(which));
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ void lambda$onClick$1(DialogInterface dialog, int which) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.activities.DebugActivity$24 */
    /* loaded from: classes5.dex */
    public class ViewOnClickListenerC174924 implements View.OnClickListener {
        ViewOnClickListenerC174924() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            new MaterialAlertDialogBuilder(DebugActivity.this).setCancelable(true).setTitle(C1661R.string.debugactivity_confirm_remove_device_preferences_title).setMessage(C1661R.string.debugactivity_confirm_remove_device_preferences).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$24$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    DebugActivity.ViewOnClickListenerC174924.this.m1109lambda$onClick$0$idicappssaveraactivitiesDebugActivity$24(dialogInterface, i);
                }
            }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$24$$ExternalSyntheticLambda1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    DebugActivity.ViewOnClickListenerC174924.lambda$onClick$1(dialogInterface, i);
                }
            }).show();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onClick$0$id-icapps-savera-activities-DebugActivity$24, reason: not valid java name */
        public /* synthetic */ void m1109lambda$onClick$0$idicappssaveraactivitiesDebugActivity$24(DialogInterface dialog, int which) {
            GBApplication gbApp = (GBApplication) DebugActivity.this.getApplicationContext();
            List<GBDevice> devices = gbApp.getDeviceManager().getSelectedDevices();
            for (GBDevice device : devices) {
                GBApplication.deleteDeviceSpecificSharedPrefs(device.getAddress());
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ void lambda$onClick$1(DialogInterface dialog, int which) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-DebugActivity, reason: not valid java name */
    public /* synthetic */ void m1107lambda$onCreate$0$idicappssaveraactivitiesDebugActivity(View v) {
        if (Build.VERSION.SDK_INT >= 26) {
            pairCurrentAsCompanion();
        }
    }

    /* renamed from: id.icapps.savera.activities.DebugActivity$32 */
    /* loaded from: classes5.dex */
    class ViewOnClickListenerC175832 implements View.OnClickListener {
        final Handler handler = new Handler();
        Runnable runnable;

        ViewOnClickListenerC175832() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            MaterialAlertDialogBuilder fitnesStatusBuilder = new MaterialAlertDialogBuilder(DebugActivity.this);
            fitnesStatusBuilder.setCancelable(false).setTitle((CharSequence) "openTracksObserver Status").setMessage((CharSequence) "Starting openTracksObserver watcher, waiting for an update, refreshing every: 2000ms").setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.32.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    ViewOnClickListenerC175832.this.handler.removeCallbacks(ViewOnClickListenerC175832.this.runnable);
                }
            });
            final AlertDialog alert = fitnesStatusBuilder.show();
            this.runnable = new Runnable() { // from class: id.icapps.savera.activities.DebugActivity.32.2
                @Override // java.lang.Runnable
                public void run() {
                    DebugActivity.LOG.debug("openTracksObserver debug watch dialog running");
                    ViewOnClickListenerC175832.this.handler.postDelayed(this, 2000L);
                    OpenTracksContentObserver openTracksObserver = GBApplication.app().getOpenTracksObserver();
                    if (openTracksObserver == null) {
                        DebugActivity.LOG.debug("openTracksObserver is null");
                        alert.cancel();
                        alert.setMessage("openTracksObserver not running");
                        alert.show();
                        return;
                    }
                    DebugActivity.LOG.debug("openTracksObserver is not null, updating debug view");
                    long timeSecs = openTracksObserver.getTimeMillisChange() / 1000;
                    float distanceCM = openTracksObserver.getDistanceMeterChange() * 100.0f;
                    DebugActivity.LOG.debug("Time: " + timeSecs + " distanceCM " + distanceCM);
                    alert.cancel();
                    alert.setMessage("TimeSec: " + timeSecs + " distanceCM " + distanceCM);
                    alert.show();
                }
            };
            this.handler.postDelayed(this.runnable, 2000L);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (Build.VERSION.SDK_INT >= 26 && requestCode == 1 && resultCode == -1) {
            BluetoothDevice deviceToPair = (BluetoothDevice) data.getParcelableExtra("android.companion.extra.DEVICE");
            if (deviceToPair != null) {
                if (deviceToPair.getBondState() != 12) {
                    C2505GB.toast("Creating bond...", 0, 1);
                    deviceToPair.createBond();
                    return;
                } else {
                    C2505GB.toast("Bonding complete", 1, 1);
                    return;
                }
            }
            C2505GB.toast("No device to pair", 1, 3);
        }
    }

    private void pairCurrentAsCompanion() {
        GBApplication gbApp = (GBApplication) getApplicationContext();
        List<GBDevice> devices = gbApp.getDeviceManager().getSelectedDevices();
        if (devices.size() != 1) {
            C2505GB.toast("Please connect to a single device that you want to pair as companion", 1, 2);
            return;
        }
        GBDevice device = devices.get(0);
        CompanionDeviceManager manager = (CompanionDeviceManager) getSystemService("companiondevice");
        if (manager.getAssociations().contains(device.getAddress())) {
            C2505GB.toast(device.getAliasOrName() + " already paired as companion", 1, 1);
            return;
        }
        BluetoothDeviceFilter deviceFilter = new BluetoothDeviceFilter.Builder().setAddress(device.getAddress()).build();
        AssociationRequest pairingRequest = new AssociationRequest.Builder().addDeviceFilter(deviceFilter).setSingleDevice(true).build();
        CompanionDeviceManager.Callback callback = new CompanionDeviceManager.Callback() { // from class: id.icapps.savera.activities.DebugActivity.34
            @Override // android.companion.CompanionDeviceManager.Callback
            public void onFailure(CharSequence error) {
                C2505GB.toast("Companion pairing failed: " + ((Object) error), 1, 3);
            }

            @Override // android.companion.CompanionDeviceManager.Callback
            public void onDeviceFound(IntentSender chooserLauncher) {
                C2505GB.toast("Found device", 0, 1);
                try {
                    ActivityCompat.startIntentSenderForResult(DebugActivity.this, chooserLauncher, 1, null, 0, 0, 0, null);
                } catch (IntentSender.SendIntentException e) {
                    DebugActivity.LOG.error("Failed to send intent", (Throwable) e);
                }
            }
        };
        manager.associate(pairingRequest, callback, (Handler) null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        if (dataLossSave != null) {
            dataLossSave.clear();
            dataLossSave = null;
        }
        dataLossSave = new Bundle();
        dataLossSave.putString("editContent", this.editContent.getText().toString());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (dataLossSave != null) {
            this.editContent.setText(dataLossSave.getString("editContent", ""));
        } else {
            this.editContent.setText("Test");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteWidgetsPrefs() {
        WidgetPreferenceStorage widgetPreferenceStorage = new WidgetPreferenceStorage();
        widgetPreferenceStorage.deleteWidgetsPrefs(this);
        widgetPreferenceStorage.showAppWidgetsPrefs(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAppWidgetsPrefs() {
        WidgetPreferenceStorage widgetPreferenceStorage = new WidgetPreferenceStorage();
        widgetPreferenceStorage.showAppWidgetsPrefs(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAllRegisteredAppWidgets() {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        new AppWidgetHost(this, 1);
        int[] appWidgetIDs = appWidgetManager.getAppWidgetIds(new ComponentName(this, (Class<?>) Widget.class));
        C2505GB.toast("Number of registered app widgets: " + appWidgetIDs.length, 0, 1);
        for (int appWidgetID : appWidgetIDs) {
            C2505GB.toast("Widget: " + appWidgetID, 0, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterAllRegisteredAppWidgets() {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        AppWidgetHost appWidgetHost = new AppWidgetHost(this, 1);
        int[] appWidgetIDs = appWidgetManager.getAppWidgetIds(new ComponentName(this, (Class<?>) Widget.class));
        C2505GB.toast("Number of registered app widgets: " + appWidgetIDs.length, 0, 1);
        for (int appWidgetID : appWidgetIDs) {
            appWidgetHost.deleteAppWidgetId(appWidgetID);
            C2505GB.toast("Removing widget: " + appWidgetID, 0, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLogSharingNotEnabledAlert() {
        new MaterialAlertDialogBuilder(this).setTitle(C1661R.string.note).setPositiveButton(C1661R.string.f362ok, (DialogInterface.OnClickListener) null).setMessage(C1661R.string.share_log_not_enabled_message).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLogSharingWarning() {
        new MaterialAlertDialogBuilder(this).setCancelable(true).setTitle(C1661R.string.warning).setMessage(C1661R.string.share_log_warning).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.36
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                DebugActivity.this.shareLog();
            }
        }).setNegativeButton(C1661R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity.35
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void testNewFunctionality() {
        GBApplication.deviceService().onTestNewFunction();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareLog() {
        String fileName = GBApplication.getLogPath();
        if (fileName != null && fileName.length() > 0) {
            GBApplication.getLogging().setImmediateFlush(true);
            LOG.debug("Flushing logs before sharing");
            GBApplication.getLogging().setImmediateFlush(false);
            File logFile = new File(fileName);
            if (!logFile.exists()) {
                C2505GB.toast("File does not exist", 1, 1);
                return;
            }
            Uri providerUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".screenshot_provider", logFile);
            Intent emailIntent = new Intent("android.intent.action.SEND");
            emailIntent.addFlags(1);
            emailIntent.setType("*/*");
            emailIntent.putExtra("android.intent.extra.SUBJECT", "Gadgetbridge log file");
            emailIntent.putExtra("android.intent.extra.STREAM", providerUri);
            startActivity(Intent.createChooser(emailIntent, "Share File"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void testNotification() {
        Intent notificationIntent = new Intent(getApplicationContext(), (Class<?>) DebugActivity.class);
        notificationIntent.setPackage(BuildConfig.APPLICATION_ID);
        notificationIntent.setFlags(268468224);
        PendingIntent pendingIntent = PendingIntentUtils.getActivity(getApplicationContext(), 0, notificationIntent, 0, false);
        RemoteInput remoteInput = new RemoteInput.Builder(EXTRA_REPLY).build();
        Intent replyIntent = new Intent(ACTION_REPLY);
        replyIntent.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent replyPendingIntent = PendingIntentUtils.getBroadcast(this, 0, replyIntent, 0, true);
        NotificationCompat.Action action = new NotificationCompat.Action.Builder(R.drawable.ic_input_add, "Reply", replyPendingIntent).addRemoteInput(remoteInput).build();
        NotificationCompat.WearableExtender wearableExtender = new NotificationCompat.WearableExtender().addAction(action);
        NotificationCompat.Builder ncomp = new NotificationCompat.Builder(this, C2505GB.NOTIFICATION_CHANNEL_ID).setContentTitle(getString(C1661R.string.test_notification)).setContentText(getString(C1661R.string.this_is_a_test_notification_from_gadgetbridge)).setTicker(getString(C1661R.string.this_is_a_test_notification_from_gadgetbridge)).setSmallIcon(C1661R.drawable.savera_img).setAutoCancel(true).setContentIntent(pendingIntent).extend(wearableExtender);
        C2505GB.notify((int) System.currentTimeMillis(), ncomp.build(), this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void testPebbleKitNotification() {
        Intent pebbleKitIntent = new Intent("com.getpebble.action.SEND_NOTIFICATION");
        pebbleKitIntent.putExtra("messageType", "PEBBLE_ALERT");
        pebbleKitIntent.putExtra("notificationData", "[{\"title\":\"PebbleKitTest\",\"body\":\"sent from Gadgetbridge\"}]");
        getApplicationContext().sendBroadcast(pebbleKitIntent);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        unregisterReceiver(this.mReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addListenerOnSpinnerDeviceSelection(Spinner spinner) {
        spinner.setOnItemSelectedListener(new CustomOnDeviceSelectedListener());
    }

    public static void createTestDevice(Context context, long deviceKey, String deviceMac, String deviceName) {
        if (deviceKey == -1) {
            return;
        }
        DeviceType deviceType = DeviceType.values()[(int) deviceKey];
        if (deviceName == null) {
            int deviceNameResource = deviceType.getDeviceCoordinator().getDeviceNameResource();
            if (deviceNameResource == 0) {
                deviceName = deviceType.name();
            } else {
                deviceName = context.getString(deviceNameResource);
            }
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                GBDevice gbDevice = new GBDevice(deviceMac, deviceName, "", null, deviceType);
                gbDevice.setFirmwareVersion("N/A");
                gbDevice.setFirmwareVersion2("N/A");
                gbDevice.setState(GBDevice.State.INITIALIZED);
                DBHelper.getDevice(gbDevice, daoSession);
                Intent refreshIntent = new Intent(DeviceManager.ACTION_REFRESH_DEVICELIST);
                LocalBroadcastManager.getInstance(context).sendBroadcast(refreshIntent);
                C2505GB.toast(context, "Added test device: " + deviceName, 0, 1);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.log("Error accessing database", 3, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String randomMac() {
        Random random = new Random();
        String[] mac = {String.format("%02x", Integer.valueOf(random.nextInt(255))), String.format("%02x", Integer.valueOf(random.nextInt(255))), String.format("%02x", Integer.valueOf(random.nextInt(255))), String.format("%02x", Integer.valueOf(random.nextInt(255))), String.format("%02x", Integer.valueOf(random.nextInt(255))), String.format("%02x", Integer.valueOf(random.nextInt(255)))};
        return TextUtils.join(":", mac).toUpperCase(Locale.ROOT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayWeatherInfo(WeatherSpec weatherSpec) {
        final String weatherInfo = getWeatherInfo(weatherSpec);
        new MaterialAlertDialogBuilder(this).setCancelable(true).setTitle((CharSequence) "Cached Weather Data").setMessage((CharSequence) weatherInfo).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DebugActivity.lambda$displayWeatherInfo$1(dialogInterface, i);
            }
        }).setNeutralButton(R.string.copy, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.DebugActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                DebugActivity.this.m443xbd55ccfb(weatherInfo, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$displayWeatherInfo$1(DialogInterface dialog, int which) {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$displayWeatherInfo$2$id-icapps-savera-activities-DebugActivity */
    public /* synthetic */ void m443xbd55ccfb(String weatherInfo, DialogInterface dialog, int which) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService("clipboard");
        ClipData clip = ClipData.newPlainText("Weather Info", weatherInfo);
        clipboard.setPrimaryClip(clip);
    }

    private String getWeatherInfo(WeatherSpec weatherSpec) {
        String str;
        String str2;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ROOT);
        StringBuilder builder = new StringBuilder();
        if (weatherSpec != null) {
            builder.append("Location: ").append(weatherSpec.location).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Timestamp: ").append(weatherSpec.timestamp).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Current Temp: ").append(weatherSpec.currentTemp).append(" K\n");
            String str3 = "Max Temp: ";
            builder.append("Max Temp: ").append(weatherSpec.todayMaxTemp).append(" K\n");
            String str4 = "Min Temp: ";
            builder.append("Min Temp: ").append(weatherSpec.todayMinTemp).append(" K\n");
            builder.append("Condition: ").append(weatherSpec.currentCondition).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Condition Code: ").append(weatherSpec.currentConditionCode).append(org.apache.commons.lang3.StringUtils.f882LF);
            String str5 = "Humidity: ";
            builder.append("Humidity: ").append(weatherSpec.currentHumidity).append(org.apache.commons.lang3.StringUtils.f882LF);
            String str6 = "Wind Speed: ";
            builder.append("Wind Speed: ").append(weatherSpec.windSpeed).append(" kmph\n");
            String str7 = " deg\n";
            builder.append("Wind Direction: ").append(weatherSpec.windDirection).append(" deg\n");
            builder.append("UV Index: ").append(weatherSpec.uvIndex).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Precip Probability: ").append(weatherSpec.precipProbability).append(" %\n");
            String str8 = "UV Index: ";
            builder.append("Dew Point: ").append(weatherSpec.dewPoint).append(" K\n");
            builder.append("Pressure: ").append(weatherSpec.pressure).append(" mb\n");
            builder.append("Cloud Cover: ").append(weatherSpec.cloudCover).append(" %\n");
            builder.append("Visibility: ").append(weatherSpec.visibility).append(" m\n");
            String str9 = "Wind Direction: ";
            String str10 = " kmph\n";
            builder.append("Sun Rise: ").append(sdf.format(new Date(weatherSpec.sunRise * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Sun Set: ").append(sdf.format(new Date(weatherSpec.sunSet * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
            String str11 = "Sun Set: ";
            String str12 = "Moon Rise: ";
            builder.append("Moon Rise: ").append(sdf.format(new Date(weatherSpec.moonRise * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Moon Set: ").append(sdf.format(new Date(weatherSpec.moonSet * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Moon Phase: ").append(weatherSpec.moonPhase).append(" deg\n");
            builder.append("Latitude: ").append(weatherSpec.latitude).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Longitude: ").append(weatherSpec.longitude).append(org.apache.commons.lang3.StringUtils.f882LF);
            builder.append("Feels Like Temp: ").append(weatherSpec.feelsLikeTemp).append(" K\n");
            builder.append("Is Current Location: ").append(weatherSpec.isCurrentLocation).append(org.apache.commons.lang3.StringUtils.f882LF);
            String str13 = "Moon Phase: ";
            String str14 = "Air Quality: null\n";
            if (weatherSpec.airQuality != null) {
                str = "Air Quality aqi: ";
                builder.append("Air Quality aqi: ").append(weatherSpec.airQuality.aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality co: ").append(weatherSpec.airQuality.f614co).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality no2: ").append(weatherSpec.airQuality.no2).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality o3: ").append(weatherSpec.airQuality.f615o3).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality pm10: ").append(weatherSpec.airQuality.pm10).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality pm25: ").append(weatherSpec.airQuality.pm25).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality so2: ").append(weatherSpec.airQuality.so2).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality coAqi: ").append(weatherSpec.airQuality.coAqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality no2Aqi: ").append(weatherSpec.airQuality.no2Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality o3Aqi: ").append(weatherSpec.airQuality.o3Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality pm10Aqi: ").append(weatherSpec.airQuality.pm10Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality pm25Aqi: ").append(weatherSpec.airQuality.pm25Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Air Quality so2Aqi: ").append(weatherSpec.airQuality.so2Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
            } else {
                str = "Air Quality aqi: ";
                builder.append("Air Quality: null\n");
            }
            int i = 0;
            Iterator<WeatherSpec.Daily> it = weatherSpec.forecasts.iterator();
            while (it.hasNext()) {
                Iterator<WeatherSpec.Daily> it2 = it;
                WeatherSpec.Daily daily = it.next();
                builder.append("-------------\n");
                int i2 = i + 1;
                builder.append("-->Day ").append(i).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Max Temp: ").append(daily.maxTemp).append(" K\n");
                builder.append(str4).append(daily.minTemp).append(" K\n");
                builder.append("Condition Code: ").append(daily.conditionCode).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append(str5).append(daily.humidity).append(org.apache.commons.lang3.StringUtils.f882LF);
                String str15 = str10;
                builder.append(str6).append(daily.windSpeed).append(str15);
                String str16 = str4;
                String str17 = str9;
                builder.append(str17).append(daily.windDirection).append(" deg\n");
                builder.append(str8).append(daily.uvIndex).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Precip Probability: ").append(daily.precipProbability).append(" %\n");
                String str18 = str5;
                String str19 = str6;
                builder.append("Sun Rise: ").append(sdf.format(new Date(daily.sunRise * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
                String str20 = str11;
                String str21 = str14;
                builder.append(str20).append(sdf.format(new Date(daily.sunSet * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
                String str22 = str12;
                builder.append(str22).append(sdf.format(new Date(daily.moonRise * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Moon Set: ").append(sdf.format(new Date(daily.moonSet * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
                String str23 = str13;
                builder.append(str23).append(daily.moonPhase).append(" deg\n");
                if (daily.airQuality != null) {
                    str2 = str;
                    builder.append(str2).append(daily.airQuality.aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality co: ").append(daily.airQuality.f614co).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality no2: ").append(daily.airQuality.no2).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality o3: ").append(daily.airQuality.f615o3).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality pm10: ").append(daily.airQuality.pm10).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality pm25: ").append(daily.airQuality.pm25).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality so2: ").append(daily.airQuality.so2).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality coAqi: ").append(daily.airQuality.coAqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality no2Aqi: ").append(daily.airQuality.no2Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality o3Aqi: ").append(daily.airQuality.o3Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality pm10Aqi: ").append(daily.airQuality.pm10Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality pm25Aqi: ").append(daily.airQuality.pm25Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    builder.append("Air Quality so2Aqi: ").append(daily.airQuality.so2Aqi).append(org.apache.commons.lang3.StringUtils.f882LF);
                    str14 = str21;
                } else {
                    str2 = str;
                    str14 = str21;
                    builder.append(str14);
                }
                str11 = str20;
                str12 = str22;
                str13 = str23;
                str = str2;
                str4 = str16;
                str10 = str15;
                i = i2;
                it = it2;
                str9 = str17;
                str5 = str18;
                str6 = str19;
            }
            String str24 = str5;
            String str25 = str6;
            String str26 = str10;
            String str27 = str9;
            builder.append("=============\n");
            Iterator<WeatherSpec.Hourly> it3 = weatherSpec.hourly.iterator();
            while (it3.hasNext()) {
                WeatherSpec.Hourly hourly = it3.next();
                builder.append("-------------\n");
                String str28 = str7;
                builder.append("-->Hour: ").append(sdf.format(new Date(hourly.timestamp * 1000))).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append(str3).append(hourly.temp).append(" K\n");
                builder.append("Condition Code: ").append(hourly.conditionCode).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append(str24).append(hourly.humidity).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append(str25).append(hourly.windSpeed).append(str26);
                builder.append(str27).append(hourly.windDirection).append(str28);
                String str29 = str8;
                builder.append(str29).append(hourly.uvIndex).append(org.apache.commons.lang3.StringUtils.f882LF);
                builder.append("Precip Probability: ").append(hourly.precipProbability).append(" %\n");
                sdf = sdf;
                str3 = str3;
                i = i;
                str8 = str29;
                str7 = str28;
            }
            return builder.toString();
        }
        return "Weather cache is empty.";
    }

    public static Map<String, Pair<Long, Integer>> getAllSupportedDevices(Context appContext) {
        LinkedHashMap<String, Pair<Long, Integer>> newMap = new LinkedHashMap<>(1);
        GBApplication app = (GBApplication) appContext;
        for (DeviceType deviceType : DeviceType.values()) {
            DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
            int icon = coordinator.getDefaultIconResource();
            String name = app.getString(coordinator.getDeviceNameResource());
            if (!name.startsWith(coordinator.getManufacturer())) {
                name = name + " (" + coordinator.getManufacturer() + ")";
            }
            long deviceId = deviceType.ordinal();
            newMap.put(name, new Pair<>(Long.valueOf(deviceId), Integer.valueOf(icon)));
        }
        Map<? extends String, ? extends Pair<Long, Integer>> sortedMap = new TreeMap<>(newMap);
        LinkedHashMap<String, Pair<Long, Integer>> newMap2 = new LinkedHashMap<>(1);
        newMap2.put(app.getString(C1661R.string.widget_settings_select_device_title), new Pair<>(-1L, Integer.valueOf(C1661R.drawable.ic_device_unknown)));
        newMap2.put(app.getString(C1661R.string.devicetype_scannable), new Pair<>(Long.valueOf(DeviceType.SCANNABLE.ordinal()), Integer.valueOf(C1661R.drawable.ic_device_scannable)));
        newMap2.put(app.getString(C1661R.string.devicetype_ble_gatt_client), new Pair<>(Long.valueOf(DeviceType.BLE_GATT_CLIENT.ordinal()), Integer.valueOf(C1661R.drawable.ic_device_scannable)));
        newMap2.putAll(sortedMap);
        return newMap2;
    }

    /* loaded from: classes5.dex */
    public class CustomOnDeviceSelectedListener implements AdapterView.OnItemSelectedListener {
        public CustomOnDeviceSelectedListener() {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
            SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
            DebugActivity.this.selectedTestDeviceKey = selectedItem.getId().longValue();
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> arg0) {
        }
    }
}
