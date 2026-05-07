package id.icapps.savera.activities;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.LightingColorFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Pair;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.SpinnerWithIconAdapter;
import id.icapps.savera.adapter.SpinnerWithIconItem;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.util.DateTimeUtils;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.List;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class ActivitySummariesFilter extends AbstractGBActivity {
    private static final String DATE_FILTER_FROM = "dateFromFilter";
    private static final String DATE_FILTER_TO = "dateToFilter";
    int BACKGROUND_COLOR;
    LinkedHashMap<String, Pair<Long, Integer>> allDevices;
    long deviceFilter;
    long initial_deviceFilter;
    List<Long> itemsFilter;
    String nameContainsFilter;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummariesFilter.class);
    public static long ALL_DEVICES = 999;
    int activityFilter = 0;
    long dateFromFilter = 0;
    long dateToFilter = 0;
    HashMap<String, ActivityKind> activityKindMap = new HashMap<>(1);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getIntent().getExtras();
        this.activityKindMap = (HashMap) bundle.getSerializable("activityKindMap");
        this.itemsFilter = (List) bundle.getSerializable("itemsFilter");
        this.activityFilter = bundle.getInt("activityFilter", 0);
        this.dateFromFilter = bundle.getLong(DATE_FILTER_FROM, 0L);
        this.dateToFilter = bundle.getLong(DATE_FILTER_TO, 0L);
        this.initial_deviceFilter = bundle.getLong("initial_deviceFilter", 0L);
        this.deviceFilter = bundle.getLong("deviceFilter", 0L);
        this.nameContainsFilter = bundle.getString("nameContainsFilter");
        Context appContext = getApplicationContext();
        if (appContext instanceof GBApplication) {
            setContentView(C1661R.layout.sport_activity_filter);
        }
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(appContext);
        this.allDevices = getAllDevices(appContext);
        final Spinner deviceFilterSpinner = (Spinner) findViewById(C1661R.id.select_device);
        ArrayList<SpinnerWithIconItem> filterDevicesArray = new ArrayList<>();
        for (Map.Entry<String, Pair<Long, Integer>> item : this.allDevices.entrySet()) {
            filterDevicesArray.add(new SpinnerWithIconItem(item.getKey(), (Long) item.getValue().first, ((Integer) item.getValue().second).intValue()));
        }
        final SpinnerWithIconAdapter filterDevicesAdapter = new SpinnerWithIconAdapter(this, C1661R.layout.spinner_with_image_layout, C1661R.id.spinner_item_text, filterDevicesArray);
        deviceFilterSpinner.setAdapter((SpinnerAdapter) filterDevicesAdapter);
        deviceFilterSpinner.setSelection(filterDevicesAdapter.getItemPositionForSelection(getDeviceById(this.deviceFilter)));
        addListenerOnSpinnerDeviceSelection();
        final Spinner filterKindSpinner = (Spinner) findViewById(C1661R.id.select_kind);
        ArrayList<SpinnerWithIconItem> kindArray = new ArrayList<>();
        for (Map.Entry<String, ActivityKind> item2 : this.activityKindMap.entrySet()) {
            if (item2.getValue() != ActivityKind.UNKNOWN) {
                kindArray.add(new SpinnerWithIconItem(item2.getKey(), Long.valueOf(item2.getValue().getCode()), item2.getValue().getIcon()));
            }
        }
        List.EL.sort(kindArray, new Comparator() { // from class: id.icapps.savera.activities.ActivitySummariesFilter$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareToIgnoreCase;
                compareToIgnoreCase = ((SpinnerWithIconItem) obj).getText().compareToIgnoreCase(((SpinnerWithIconItem) obj2).getText());
                return compareToIgnoreCase;
            }
        });
        SpinnerWithIconItem allActivities = new SpinnerWithIconItem(getString(C1661R.string.activity_summaries_all_activities), Long.valueOf(ActivityKind.UNKNOWN.getCode()), ActivityKind.UNKNOWN.getIcon());
        kindArray.add(0, allActivities);
        SpinnerWithIconAdapter adapter = new SpinnerWithIconAdapter(this, C1661R.layout.spinner_with_image_layout, C1661R.id.spinner_item_text, kindArray);
        SpinnerWithIconItem selectedActivity = getKindByValue(this.activityFilter);
        int selectedPosition = adapter.getItemPositionForSelection(selectedActivity);
        filterKindSpinner.setAdapter((SpinnerAdapter) adapter);
        filterKindSpinner.setSelection(selectedPosition);
        addListenerOnSpinnerKindSelection();
        final Spinner quick_filter_period_select = (Spinner) findViewById(C1661R.id.quick_filter_period_select);
        ArrayList<String> activity_filter_quick_filter_period_items = new ArrayList<>(Arrays.asList(getResources().getStringArray(C1661R.array.activity_filter_quick_filter_period_items)));
        ArrayAdapter<String> filterDateAdapter = new ArrayAdapter<>(this, C1661R.layout.simple_spinner_item_themed, activity_filter_quick_filter_period_items);
        quick_filter_period_select.setAdapter((SpinnerAdapter) filterDateAdapter);
        addListenerOnQuickFilterSelection();
        update_filter_fields();
        LinearLayout filterfrom = (LinearLayout) findViewById(C1661R.id.filterfrom);
        LinearLayout filterto = (LinearLayout) findViewById(C1661R.id.filterto);
        final EditText nameContainsFilterdata = (EditText) findViewById(C1661R.id.textViewNameData);
        Button reset_filter_button = (Button) findViewById(C1661R.id.reset_filter_button);
        Button apply_filter_button = (Button) findViewById(C1661R.id.apply_filter_button);
        nameContainsFilterdata.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ActivitySummariesFilter.this.nameContainsFilter = s.toString();
                ActivitySummariesFilter.this.update_filter_fields();
            }
        });
        reset_filter_button.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActivitySummariesFilter.this.activityFilter = 0;
                ActivitySummariesFilter.this.dateFromFilter = 0L;
                ActivitySummariesFilter.this.dateToFilter = 0L;
                ActivitySummariesFilter.this.nameContainsFilter = "";
                filterKindSpinner.setSelection(0);
                ActivitySummariesFilter.this.itemsFilter = null;
                deviceFilterSpinner.setSelection(filterDevicesAdapter.getItemPositionForSelection(ActivitySummariesFilter.this.getDeviceById(ActivitySummariesFilter.this.initial_deviceFilter)));
                quick_filter_period_select.setSelection(0);
                ActivitySummariesFilter.this.update_filter_fields();
            }
        });
        apply_filter_button.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                String text = nameContainsFilterdata.getText().toString();
                if (!text.isEmpty()) {
                    ActivitySummariesFilter.this.nameContainsFilter = text;
                }
                Intent intent = new Intent();
                Bundle bundle2 = new Bundle();
                bundle2.putInt("activityFilter", ActivitySummariesFilter.this.activityFilter);
                bundle2.putSerializable("itemsFilter", (Serializable) ActivitySummariesFilter.this.itemsFilter);
                bundle2.putLong(ActivitySummariesFilter.DATE_FILTER_FROM, ActivitySummariesFilter.this.dateFromFilter);
                bundle2.putLong(ActivitySummariesFilter.DATE_FILTER_TO, ActivitySummariesFilter.this.dateToFilter);
                bundle2.putLong("deviceFilter", ActivitySummariesFilter.this.deviceFilter);
                bundle2.putString("nameContainsFilter", ActivitySummariesFilter.this.nameContainsFilter);
                intent.putExtras(bundle2);
                ActivitySummariesFilter.this.setResult(1, intent);
                ActivitySummariesFilter.this.finish();
            }
        });
        filterfrom.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActivitySummariesFilter.this.getDate(ActivitySummariesFilter.DATE_FILTER_FROM, ActivitySummariesFilter.this.dateFromFilter);
                quick_filter_period_select.setSelection(0);
            }
        });
        filterto.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ActivitySummariesFilter.this.getDate(ActivitySummariesFilter.DATE_FILTER_TO, ActivitySummariesFilter.this.dateToFilter);
                quick_filter_period_select.setSelection(0);
            }
        });
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void addListenerOnSpinnerDeviceSelection() {
        Spinner spinner = (Spinner) findViewById(C1661R.id.select_device);
        spinner.setOnItemSelectedListener(new CustomOnDeviceSelectedListener());
    }

    public void addListenerOnSpinnerKindSelection() {
        Spinner spinner = (Spinner) findViewById(C1661R.id.select_kind);
        spinner.setOnItemSelectedListener(new CustomOnKindSelectedListener());
    }

    public void addListenerOnQuickFilterSelection() {
        Spinner spinner = (Spinner) findViewById(C1661R.id.quick_filter_period_select);
        spinner.setOnItemSelectedListener(new CustomQuickFilterSelectionListener());
    }

    public void update_filter_fields() {
        TextView filterDateFromDataView = (TextView) findViewById(C1661R.id.textViewFromData);
        TextView filterDateToDataView = (TextView) findViewById(C1661R.id.textViewToData);
        Button reset_filter_button = (Button) findViewById(C1661R.id.reset_filter_button);
        TextView textViewItemsData = (TextView) findViewById(C1661R.id.textViewItemsData);
        EditText nameContainsFilterdata = (EditText) findViewById(C1661R.id.textViewNameData);
        if (this.dateFromFilter > 0) {
            filterDateFromDataView.setText(DateTimeUtils.formatDate(new Date(this.dateFromFilter)));
        } else {
            filterDateFromDataView.setText("");
        }
        if (this.dateToFilter > 0) {
            filterDateToDataView.setText(DateTimeUtils.formatDate(new Date(this.dateToFilter)));
        } else {
            filterDateToDataView.setText("");
        }
        if (this.dateToFilter < this.dateFromFilter && this.dateToFilter > 0) {
            filterDateFromDataView.setBackgroundColor(SupportMenu.CATEGORY_MASK);
            filterDateToDataView.setBackgroundColor(SupportMenu.CATEGORY_MASK);
        } else {
            filterDateFromDataView.setBackgroundColor(this.BACKGROUND_COLOR);
            filterDateToDataView.setBackgroundColor(this.BACKGROUND_COLOR);
        }
        if (this.itemsFilter != null) {
            textViewItemsData.setText(String.format("%s", Integer.valueOf(this.itemsFilter.size())));
        } else {
            textViewItemsData.setText("0");
        }
        if (this.nameContainsFilter != null && !this.nameContainsFilter.equals(nameContainsFilterdata.getText().toString())) {
            nameContainsFilterdata.setText(this.nameContainsFilter);
        }
        if (this.dateToFilter != 0 || this.dateFromFilter != 0 || this.activityFilter != 0 || nameContainsFilterdata.length() > 0 || this.itemsFilter != null || this.deviceFilter != this.initial_deviceFilter) {
            reset_filter_button.getBackground().clearColorFilter();
        } else {
            reset_filter_button.getBackground().setColorFilter(new LightingColorFilter(0, 8947848));
        }
    }

    public void getDate(final String filter, long currentDatemillis) {
        Calendar currentDate = Calendar.getInstance();
        if (currentDatemillis > 0) {
            currentDate = GregorianCalendar.getInstance();
            currentDate.setTimeInMillis(currentDatemillis);
        }
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.ActivitySummariesFilter.6
            @Override // android.app.DatePickerDialog.OnDateSetListener
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar date = Calendar.getInstance();
                if (filter.equals(ActivitySummariesFilter.DATE_FILTER_FROM)) {
                    date.set(year, monthOfYear, dayOfMonth, 0, 0);
                    ActivitySummariesFilter.this.dateFromFilter = date.getTimeInMillis();
                } else {
                    date.set(year, monthOfYear, dayOfMonth, 23, 59);
                    ActivitySummariesFilter.this.dateToFilter = date.getTimeInMillis();
                }
                ActivitySummariesFilter.this.update_filter_fields();
            }
        }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0039, code lost:
    
        if (r10.equals("thisweek") != false) goto L24;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void setTimePeriodFilter(java.lang.String r10) {
        /*
            r9 = this;
            java.util.Calendar r0 = java.util.Calendar.getInstance()
            r1 = 11
            r2 = 0
            r0.set(r1, r2)
            r1 = 12
            r0.set(r1, r2)
            r1 = 13
            r0.set(r1, r2)
            int r1 = r10.hashCode()
            r3 = 1
            r4 = 5
            r5 = -1
            switch(r1) {
                case -1458374774: goto L50;
                case -547600734: goto L46;
                case 53869838: goto L3c;
                case 1229549458: goto L33;
                case 1507491892: goto L29;
                case 2026093994: goto L1f;
                default: goto L1e;
            }
        L1e:
            goto L5a
        L1f:
            java.lang.String r1 = "lastmonth"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            r2 = 3
            goto L5b
        L29:
            java.lang.String r1 = "30days"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            r2 = 5
            goto L5b
        L33:
            java.lang.String r1 = "thisweek"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            goto L5b
        L3c:
            java.lang.String r1 = "7days"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            r2 = 4
            goto L5b
        L46:
            java.lang.String r1 = "thismonth"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            r2 = 1
            goto L5b
        L50:
            java.lang.String r1 = "lastweek"
            boolean r1 = r10.equals(r1)
            if (r1 == 0) goto L1e
            r2 = 2
            goto L5b
        L5a:
            r2 = -1
        L5b:
            r1 = 7
            switch(r2) {
                case 0: goto Lc4;
                case 1: goto Lb4;
                case 2: goto L98;
                case 3: goto L83;
                case 4: goto L72;
                case 5: goto L60;
                default: goto L5f;
            }
        L5f:
            return
        L60:
            r1 = -30
            r0.add(r4, r1)
            long r1 = r0.getTimeInMillis()
            java.util.Calendar r3 = java.util.Calendar.getInstance()
            long r3 = r3.getTimeInMillis()
            goto Ld8
        L72:
            r1 = -7
            r0.add(r4, r1)
            long r1 = r0.getTimeInMillis()
            java.util.Calendar r3 = java.util.Calendar.getInstance()
            long r3 = r3.getTimeInMillis()
            goto Ld8
        L83:
            r0.set(r4, r3)
            r0.add(r4, r5)
            long r1 = r0.getTimeInMillis()
            r0.set(r4, r3)
            long r3 = r0.getTimeInMillis()
            r7 = r1
            r1 = r3
            r3 = r7
            goto Ld8
        L98:
            int r2 = r0.get(r1)
            int r3 = r0.getFirstDayOfWeek()
            int r2 = r2 - r3
            int r3 = -r2
            int r3 = r3 - r1
            r0.add(r4, r3)
            long r5 = r0.getTimeInMillis()
            r1 = 6
            r0.add(r4, r1)
            long r3 = r0.getTimeInMillis()
            r1 = r5
            goto Ld8
        Lb4:
            r0.set(r4, r3)
            long r1 = r0.getTimeInMillis()
            java.util.Calendar r3 = java.util.Calendar.getInstance()
            long r3 = r3.getTimeInMillis()
            goto Ld8
        Lc4:
            int r2 = r0.getFirstDayOfWeek()
            r0.set(r1, r2)
            long r1 = r0.getTimeInMillis()
            java.util.Calendar r3 = java.util.Calendar.getInstance()
            long r3 = r3.getTimeInMillis()
        Ld8:
            r9.dateFromFilter = r1
            r9.dateToFilter = r3
            r9.update_filter_fields()
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.activities.ActivitySummariesFilter.setTimePeriodFilter(java.lang.String):void");
    }

    public LinkedHashMap<String, Pair<Long, Integer>> getAllDevices(Context appContext) {
        GBApplication gbApp = (GBApplication) appContext;
        LinkedHashMap<String, Pair<Long, Integer>> newMap = new LinkedHashMap<>(1);
        java.util.List<? extends GBDevice> devices = gbApp.getDeviceManager().getDevices();
        newMap.put(getString(C1661R.string.activity_summaries_all_devices), new Pair<>(Long.valueOf(ALL_DEVICES), Integer.valueOf(C1661R.drawable.ic_device_default_disabled)));
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession daoSession = handler.getDaoSession();
                for (GBDevice device : devices) {
                    DeviceCoordinator coordinator = device.getType().getDeviceCoordinator();
                    Device dbDevice = DBHelper.findDevice(device, daoSession);
                    int icon = device.getEnabledDisabledIconResource();
                    if (dbDevice != null && coordinator != null && coordinator.supportsActivityTracks() && !newMap.containsKey(device.getAliasOrName())) {
                        newMap.put(device.getAliasOrName(), new Pair<>(dbDevice.getId(), Integer.valueOf(icon)));
                    }
                }
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.debug("Error getting list of all devices: " + e);
        }
        return newMap;
    }

    public SpinnerWithIconItem getKindByValue(int value) {
        for (Map.Entry<String, ActivityKind> entry : this.activityKindMap.entrySet()) {
            if (value == entry.getValue().getCode()) {
                return new SpinnerWithIconItem(entry.getKey(), Long.valueOf(entry.getValue().getCode()), entry.getValue().getIcon());
            }
        }
        return null;
    }

    public SpinnerWithIconItem getDeviceById(long id2) {
        for (Map.Entry<String, Pair<Long, Integer>> device : this.allDevices.entrySet()) {
            if (Objects.equals(Long.valueOf(id2), device.getValue().first)) {
                return new SpinnerWithIconItem(device.getKey(), (Long) device.getValue().first, ((Integer) device.getValue().second).intValue());
            }
        }
        return null;
    }

    /* loaded from: classes5.dex */
    public class CustomOnKindSelectedListener implements AdapterView.OnItemSelectedListener {
        public CustomOnKindSelectedListener() {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
            SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
            String activity = selectedItem.getText();
            ActivitySummariesFilter.this.activityFilter = ActivitySummariesFilter.this.activityKindMap.get(activity).getCode();
            ActivitySummariesFilter.this.update_filter_fields();
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> arg0) {
        }
    }

    /* loaded from: classes5.dex */
    public class CustomOnDeviceSelectedListener implements AdapterView.OnItemSelectedListener {
        public CustomOnDeviceSelectedListener() {
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
            SpinnerWithIconItem selectedItem = (SpinnerWithIconItem) parent.getItemAtPosition(pos);
            ActivitySummariesFilter.this.deviceFilter = selectedItem.getId().longValue();
            ActivitySummariesFilter.this.update_filter_fields();
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> arg0) {
        }
    }

    /* loaded from: classes5.dex */
    public class CustomQuickFilterSelectionListener implements AdapterView.OnItemSelectedListener {
        ArrayList<String> activity_filter_quick_filter_period_values;
        String selection;

        public CustomQuickFilterSelectionListener() {
            this.activity_filter_quick_filter_period_values = new ArrayList<>(Arrays.asList(ActivitySummariesFilter.this.getResources().getStringArray(C1661R.array.activity_filter_quick_filter_period_values)));
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
            this.selection = this.activity_filter_quick_filter_period_values.get(pos);
            ActivitySummariesFilter.this.setTimePeriodFilter(this.selection);
        }

        @Override // android.widget.AdapterView.OnItemSelectedListener
        public void onNothingSelected(AdapterView<?> arg0) {
        }
    }
}
