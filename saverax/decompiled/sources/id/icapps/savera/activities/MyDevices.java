package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.activities.MyDevices;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.adapter.MyDeviceAdapter;
import id.icapps.savera.database.DBAccess;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DailyTotals;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.util.C2505GB;
import java.io.Serializable;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.function.Predicate;
import p010j$.util.Collection;
import p010j$.util.Objects;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes5.dex */
public class MyDevices extends Fragment {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private Button btnAdd;
    private ImageButton btnScan;
    List<GBDevice> deviceList;
    private RecyclerView deviceListView;
    private DeviceManager deviceManager;
    private LinearLayout deviceNotConnect;
    private LocalStorage localStorage;
    private MyDeviceAdapter myDeviceAdapter;
    private TextView textSearch;
    private HashMap<String, DailyTotals> deviceActivityHashMap = new HashMap<>();
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.MyDevices.1
        static final /* synthetic */ boolean $assertionsDisabled = false;

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
            String str = (String) Objects.requireNonNull(action);
            switch (str.hashCode()) {
                case -109055442:
                    if (str.equals(GBApplication.ACTION_NEW_DATA)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 186726357:
                    if (str.equals(DeviceManager.ACTION_DEVICES_CHANGED)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1030670441:
                    if (str.equals(DeviceService.ACTION_REALTIME_SAMPLES)) {
                        c = 2;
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
                case 1:
                    if (action.equals(GBApplication.ACTION_NEW_DATA)) {
                        MyDevices.this.createRefreshTask("get activity data", MyDevices.this.requireContext(), device).execute(new Object[0]);
                    }
                    if (device != null) {
                        MyDevices.this.refreshSingleDevice(device);
                        if (MyDevices.this.getActivity() == null) {
                            throw new AssertionError();
                        }
                        ((HomeActivity) MyDevices.this.getActivity()).changeViewPagerPostition(0);
                        return;
                    }
                    MyDevices.this.refreshPairedDevices();
                    return;
                case 2:
                    MyDevices.this.handleRealtimeSample(device, intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                    return;
                default:
                    return;
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRealtimeSample(GBDevice device, Serializable extra) {
        if (extra instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) extra;
            if (HeartRateUtils.getInstance().isValidHeartRateValue(sample.getHeartRate())) {
                if (device != null) {
                    refreshSingleDevice(device);
                } else {
                    refreshPairedDevices();
                }
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(C1661R.layout.my_devices, container, false);
        this.localStorage = new LocalStorage(view.getContext());
        if (getActivity() == null) {
            throw new AssertionError();
        }
        this.deviceManager = ((GBApplication) getActivity().getApplication()).getDeviceManager();
        this.deviceListView = (RecyclerView) view.findViewById(C1661R.id.deviceListView);
        this.deviceListView.setHasFixedSize(true);
        this.deviceListView.setLayoutManager(new LinearLayoutManager(view.getContext()));
        this.deviceList = this.deviceManager.getDevices();
        this.myDeviceAdapter = new MyDeviceAdapter(view.getContext(), this.deviceList, this.deviceActivityHashMap, this.localStorage.getAdmin());
        this.myDeviceAdapter.setHasStableIds(true);
        this.deviceListView.setAdapter(this.myDeviceAdapter);
        this.deviceListView.post(new Runnable() { // from class: id.icapps.savera.activities.MyDevices.2
            @Override // java.lang.Runnable
            public void run() {
                if (MyDevices.this.getContext() != null) {
                    MyDevices.this.createRefreshTask("get activity data", MyDevices.this.getContext(), null).execute(new Object[0]);
                }
            }
        });
        this.deviceNotConnect = (LinearLayout) view.findViewById(C1661R.id.deviceNotConnect);
        this.btnAdd = (Button) view.findViewById(C1661R.id.btnAdd);
        this.btnAdd.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDevices.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MyDevices.this.launchDiscoveryActivity();
            }
        });
        this.btnScan = (ImageButton) view.findViewById(C1661R.id.btnScan);
        this.btnScan.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDevices.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Animation anim = new AlphaAnimation(1.0f, 0.5f);
                anim.setDuration(50L);
                anim.setRepeatMode(2);
                MyDevices.this.btnScan.startAnimation(anim);
                MyDevices.this.launchDiscoveryActivity();
            }
        });
        ImageButton btnBack = (ImageButton) view.findViewById(C1661R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.MyDevices.5
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (MyDevices.this.getActivity() == null) {
                    throw new AssertionError();
                }
                ((HomeActivity) MyDevices.this.getActivity()).changeViewPagerPostition(0);
            }
        });
        this.textSearch = (TextView) view.findViewById(C1661R.id.textSearch);
        this.textSearch.addTextChangedListener(new C18086(view));
        registerForContextMenu(this.deviceListView);
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_NEW_DATA);
        filterLocal.addAction(DeviceManager.ACTION_DEVICES_CHANGED);
        filterLocal.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(this.mReceiver, filterLocal);
        refreshPairedDevices();
        if (C2505GB.isBluetoothEnabled() && this.deviceList.isEmpty() && Build.VERSION.SDK_INT < 23) {
            startActivity(new Intent(getActivity(), (Class<?>) ScanBluetooth.class));
        }
        return view;
    }

    /* renamed from: id.icapps.savera.activities.MyDevices$6 */
    /* loaded from: classes5.dex */
    class C18086 implements TextWatcher {
        final /* synthetic */ View val$view;

        C18086(View view) {
            this.val$view = view;
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(final Editable s) {
            MyDevices.this.myDeviceAdapter = new MyDeviceAdapter(this.val$view.getContext(), (List) Collection.EL.stream(MyDevices.this.deviceList).filter(new Predicate() { // from class: id.icapps.savera.activities.MyDevices$6$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate and(Predicate predicate) {
                    return Predicate$CC.$default$and(this, predicate);
                }

                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate negate() {
                    return Predicate$CC.$default$negate(this);
                }

                @Override // java.util.function.Predicate
                /* renamed from: or */
                public /* synthetic */ Predicate mo298or(Predicate predicate) {
                    return Predicate$CC.$default$or(this, predicate);
                }

                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return MyDevices.C18086.lambda$afterTextChanged$0(s, (GBDevice) obj);
                }
            }).collect(Collectors.toList()), MyDevices.this.deviceActivityHashMap, MyDevices.this.localStorage.getAdmin());
            MyDevices.this.myDeviceAdapter.setHasStableIds(true);
            MyDevices.this.deviceListView.setAdapter(MyDevices.this.myDeviceAdapter);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$afterTextChanged$0(Editable s, GBDevice x) {
            return x.getAliasOrName().toLowerCase().contains(s.toString().toLowerCase().trim()) || x.getAddress().toLowerCase().replace(":", "").contains(s.toString().toLowerCase().trim());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchDiscoveryActivity() {
        startActivity(new Intent(getActivity(), (Class<?>) ScanBluetooth.class));
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        if (this.deviceListView != null) {
            unregisterForContextMenu(this.deviceListView);
        }
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public DailyTotals getSteps(GBDevice device, DBHandler db) {
        Calendar day = GregorianCalendar.getInstance();
        return DailyTotals.getDailyTotalsForDevice(device, day, db);
    }

    public void refreshPairedDevices() {
        if (this.myDeviceAdapter != null) {
            this.myDeviceAdapter.rebuildFolders();
            this.myDeviceAdapter.notifyDataSetChanged();
            infoNotConnect();
        }
    }

    public void refreshSingleDevice(GBDevice device) {
        if (this.myDeviceAdapter != null) {
            this.myDeviceAdapter.refreshSingleDevice(device);
            infoNotConnect();
        }
    }

    public void infoNotConnect() {
        if (this.deviceList.isEmpty()) {
            this.deviceNotConnect.setVisibility(0);
            this.btnAdd.setVisibility(8);
            this.textSearch.setVisibility(8);
            return;
        }
        this.deviceNotConnect.setVisibility(8);
        this.btnAdd.setVisibility(8);
        this.textSearch.setVisibility(8);
        if (this.localStorage.getAdmin()) {
            this.btnAdd.setVisibility(0);
            this.textSearch.setVisibility(0);
        }
    }

    public RefreshTask createRefreshTask(String task, Context context, GBDevice device) {
        return new RefreshTask(task, context, device);
    }

    /* loaded from: classes5.dex */
    public class RefreshTask extends DBAccess {
        private final GBDevice device;

        public RefreshTask(String task, Context context, GBDevice device) {
            super(task, context);
            this.device = device;
        }

        @Override // id.icapps.savera.database.DBAccess
        protected void doInBackground(DBHandler db) {
            if (this.device != null) {
                updateDevice(db, this.device);
                return;
            }
            for (GBDevice gbDevice : MyDevices.this.deviceList) {
                updateDevice(db, gbDevice);
            }
        }

        private void updateDevice(DBHandler db, GBDevice gbDevice) {
            DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
            boolean showActivityCard = GBApplication.getDevicePrefs(gbDevice).getBoolean(DeviceSettingsPreferenceConst.PREFS_ACTIVITY_IN_DEVICE_CARD, true);
            if (coordinator.supportsActivityTracking() && showActivityCard) {
                DailyTotals stepsAndSleepData = MyDevices.this.getSteps(gbDevice, db);
                MyDevices.this.deviceActivityHashMap.put(gbDevice.getAddress(), stepsAndSleepData);
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.database.DBAccess, android.os.AsyncTask
        public void onPostExecute(Object o) {
            if (this.device != null) {
                MyDevices.this.refreshSingleDevice(this.device);
            } else {
                MyDevices.this.refreshPairedDevices();
            }
        }
    }
}
