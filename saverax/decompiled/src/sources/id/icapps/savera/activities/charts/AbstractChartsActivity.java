package id.icapps.savera.activities.charts;

import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractGBFragmentActivity;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.GB;
import j$.util.Objects;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public abstract class AbstractChartsActivity extends AbstractGBFragmentActivity implements ChartsHost {
    public static final String EXTRA_ACTIONBAR_TITLE = "actionbarTitle";
    public static final String EXTRA_FRAGMENT_ID = "fragmentId";
    public static final String EXTRA_SINGLE_FRAGMENT_NAME = "singleFragmentName";
    public static final String EXTRA_TIMESTAMP = "timestamp";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractChartsActivity.class);
    public static final String STATE_END_DATE = "stateEndDate";
    public static final String STATE_START_DATE = "stateStartDate";
    private ActivityResultLauncher<Intent> chartsPreferencesLauncher;
    private ViewGroup dateBar;
    List<String> enabledTabsList;
    private TextView mDateControl;
    private Date mEndDate;
    private GBDevice mGBDevice;
    private Date mStartDate;
    private SwipeRefreshLayout swipeLayout;
    private final ActivityResultCallback<ActivityResult> chartsPreferencesCallback = new ActivityResultCallback() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda9
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            AbstractChartsActivity.this.m584x8a51889b((ActivityResult) obj);
        }
    };
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity.1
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
                    GBDevice dev = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    if (dev != null) {
                        AbstractChartsActivity.this.refreshBusyState(dev);
                        return;
                    }
                    return;
                default:
                    return;
            }
        }
    };

    protected abstract boolean allowRefresh();

    protected abstract List<String> fillChartsTabsList();

    protected abstract int getRecordedDataType();

    protected abstract boolean supportsRefresh();

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m584x8a51889b(ActivityResult result) {
        recreate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshBusyState(GBDevice dev) {
        if (dev.isBusy()) {
            this.swipeLayout.setRefreshing(true);
        } else {
            boolean wasBusy = this.swipeLayout.isRefreshing();
            this.swipeLayout.setRefreshing(false);
            if (wasBusy) {
                LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(REFRESH));
            }
        }
        enableSwipeRefresh(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBFragmentActivity, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        ActionBar actionBar;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_charts);
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            throw new IllegalArgumentException("Must provide a device when invoking this activity");
        }
        this.mGBDevice = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
        this.chartsPreferencesLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this.chartsPreferencesCallback);
        boolean z = false;
        if (savedInstanceState != null) {
            setEndDate(new Date(savedInstanceState.getLong(STATE_END_DATE, System.currentTimeMillis())));
        } else if (extras.containsKey("timestamp")) {
            int endTimestamp = extras.getInt("timestamp", 0);
            setEndDate(new Date(endTimestamp * 1000));
        } else {
            setEndDate(new Date());
        }
        setStartDate(DateTimeUtils.shiftByDays(getEndDate(), -1));
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
        int tabFragmentIdToOpen = extras.getInt(EXTRA_FRAGMENT_ID, -1);
        String singleFragmentName = extras.getString(EXTRA_SINGLE_FRAGMENT_NAME, null);
        int actionbarTitle = extras.getInt(EXTRA_ACTIONBAR_TITLE, 0);
        if (tabFragmentIdToOpen >= 0 && singleFragmentName != null) {
            throw new IllegalArgumentException("Must specify either fragment ID or single fragment name, not both");
        }
        if (singleFragmentName != null) {
            this.enabledTabsList = Collections.singletonList(singleFragmentName);
        } else {
            this.enabledTabsList = fillChartsTabsList();
        }
        this.swipeLayout = (SwipeRefreshLayout) findViewById(R.id.activity_swipe_layout);
        this.swipeLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda1
            @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
            public final void onRefresh() {
                AbstractChartsActivity.this.fetchRecordedData();
            }
        });
        enableSwipeRefresh(true);
        NonSwipeableViewPager viewPager = (NonSwipeableViewPager) findViewById(R.id.charts_pager);
        viewPager.setAdapter(getPagerAdapter());
        if (tabFragmentIdToOpen > -1) {
            viewPager.setCurrentItem(tabFragmentIdToOpen);
        }
        if (singleFragmentName == null && GBApplication.getPrefs().getBoolean("charts_allow_swipe", true)) {
            z = true;
        }
        viewPager.setAllowSwipe(z);
        if (singleFragmentName != null) {
            TabLayout tabLayout = (TabLayout) findViewById(R.id.charts_pagerTabStrip);
            tabLayout.setVisibility(8);
        }
        if (actionbarTitle != 0 && (actionBar = getSupportActionBar()) != null) {
            actionBar.setTitle(actionbarTitle);
        }
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                AbstractChartsActivity.this.enableSwipeRefresh(state == 0);
            }
        });
        this.dateBar = (ViewGroup) findViewById(R.id.charts_date_bar);
        this.mDateControl = (TextView) findViewById(R.id.charts_text_date);
        this.mDateControl.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m585x2438c091(view);
            }
        });
        Button mPrevButton = (Button) findViewById(R.id.charts_previous_day);
        mPrevButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m586x34ee8d52(view);
            }
        });
        Button mNextButton = (Button) findViewById(R.id.charts_next_day);
        mNextButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m587x45a45a13(view);
            }
        });
        Button mPrevWeekButton = (Button) findViewById(R.id.charts_previous_week);
        mPrevWeekButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m588x565a26d4(view);
            }
        });
        Button mNextWeekButton = (Button) findViewById(R.id.charts_next_week);
        mNextWeekButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m589x670ff395(view);
            }
        });
        Button mPrevMonthButton = (Button) findViewById(R.id.charts_previous_month);
        mPrevMonthButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m590x77c5c056(view);
            }
        });
        Button mNextMonthButton = (Button) findViewById(R.id.charts_next_month);
        mNextMonthButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AbstractChartsActivity.this.m591x887b8d17(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m585x2438c091(View v) {
        String detailedDuration = formatDetailedDuration();
        new ShowDurationDialog(detailedDuration, this).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m586x34ee8d52(View v) {
        handleButtonClicked(DATE_PREV_DAY);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$3$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m587x45a45a13(View v) {
        handleButtonClicked(DATE_NEXT_DAY);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$4$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m588x565a26d4(View v) {
        handleButtonClicked(DATE_PREV_WEEK);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$5$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m589x670ff395(View v) {
        handleButtonClicked(DATE_NEXT_WEEK);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$6$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m590x77c5c056(View v) {
        handleButtonClicked(DATE_PREV_MONTH);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$7$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m591x887b8d17(View v) {
        handleButtonClicked(DATE_NEXT_MONTH);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_END_DATE, getEndDate().getTime());
        outState.putLong(STATE_START_DATE, getStartDate().getTime());
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        setEndDate(new Date(savedInstanceState.getLong(STATE_END_DATE, System.currentTimeMillis())));
        setStartDate(new Date(savedInstanceState.getLong(STATE_START_DATE, DateTimeUtils.shiftByDays(getEndDate(), -1).getTime())));
    }

    private String formatDetailedDuration() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String dateStringFrom = dateFormat.format(getStartDate());
        String dateStringTo = dateFormat.format(getEndDate());
        return getString(R.string.sleep_activity_date_range, new Object[]{dateStringFrom, dateStringTo});
    }

    protected void initDates() {
        setEndDate(new Date());
        setStartDate(DateTimeUtils.shiftByDays(getEndDate(), -1));
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public GBDevice getDevice() {
        return this.mGBDevice;
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public void setStartDate(Date startDate) {
        this.mStartDate = startDate;
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public void setEndDate(Date endDate) {
        this.mEndDate = endDate;
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public Date getStartDate() {
        return this.mStartDate;
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public Date getEndDate() {
        return this.mEndDate;
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public void setDateInfo(String dateInfo) {
        this.mDateControl.setText(dateInfo);
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public ViewGroup getDateBar() {
        return this.dateBar;
    }

    private void handleButtonClicked(String action) {
        LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(action));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        super.onDestroy();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.menu_charts, menu);
        if (!this.mGBDevice.isConnected() || !supportsRefresh()) {
            menu.removeItem(R.id.charts_fetch_activity_data);
            return true;
        }
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.charts_fetch_activity_data) {
            fetchRecordedData();
            return true;
        }
        if (itemId == R.id.charts_set_date) {
            final Calendar currentDate = Calendar.getInstance();
            currentDate.setTime(getEndDate());
            new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() { // from class: id.icapps.savera.activities.charts.AbstractChartsActivity$$ExternalSyntheticLambda0
                @Override // android.app.DatePickerDialog.OnDateSetListener
                public final void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
                    AbstractChartsActivity.this.m592x30268cf0(currentDate, datePicker, i, i2, i3);
                }
            }, currentDate.get(1), currentDate.get(2), currentDate.get(5)).show();
        } else if (itemId == R.id.prefs_charts_menu) {
            Intent settingsIntent = new Intent(this, (Class<?>) ChartsPreferencesActivity.class);
            this.chartsPreferencesLauncher.launch(settingsIntent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onOptionsItemSelected$8$id-icapps-savera-activities-charts-AbstractChartsActivity, reason: not valid java name */
    public /* synthetic */ void m592x30268cf0(Calendar currentDate, DatePicker view, int year, int monthOfYear, int dayOfMonth) {
        currentDate.set(year, monthOfYear, dayOfMonth);
        setEndDate(currentDate.getTime());
        setStartDate(DateTimeUtils.shiftByDays(getEndDate(), -1));
        LocalBroadcastManager.getInstance(this).sendBroadcast(new Intent(REFRESH));
    }

    @Override // id.icapps.savera.activities.charts.ChartsHost
    public void enableSwipeRefresh(boolean enable) {
        this.swipeLayout.setEnabled(enable && allowRefresh());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fetchRecordedData() {
        if (getDevice().isInitialized()) {
            GBApplication.deviceService(getDevice()).onFetchRecordedData(getRecordedDataType());
        } else {
            this.swipeLayout.setRefreshing(false);
            GB.toast(this, getString(R.string.device_not_connected), 0, 3);
        }
    }
}
