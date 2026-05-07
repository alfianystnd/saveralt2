package id.icapps.savera.activities.charts;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractFragmentPagerAdapter;
import id.icapps.savera.activities.AbstractGBFragment;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityAmounts;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.apache.commons.lang3.CharUtils;

/* loaded from: classes15.dex */
public class ActivityChartsActivity extends AbstractChartsActivity {
    LimitedQueue<Integer, ActivityAmounts> mActivityAmountCache = new LimitedQueue<>(60);

    @Override // id.icapps.savera.activities.AbstractGBFragmentActivity
    protected AbstractFragmentPagerAdapter createFragmentPagerAdapter(FragmentManager fragmentManager) {
        return new SectionsPagerAdapter(fragmentManager);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartsActivity
    protected int getRecordedDataType() {
        return 65;
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartsActivity
    protected boolean supportsRefresh() {
        DeviceCoordinator coordinator = getDevice().getDeviceCoordinator();
        return coordinator.supportsActivityDataFetching();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartsActivity
    protected boolean allowRefresh() {
        DeviceCoordinator coordinator = getDevice().getDeviceCoordinator();
        return coordinator.allowFetchActivityData(getDevice()) && supportsRefresh();
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartsActivity
    protected List<String> fillChartsTabsList() {
        return fillChartsTabsList(getDevice(), this);
    }

    private static List<String> fillChartsTabsList(GBDevice device, Context context) {
        List<String> tabList;
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
        String myTabs = prefs.getString(DeviceSettingsPreferenceConst.PREFS_DEVICE_CHARTS_TABS, null);
        if (myTabs == null) {
            tabList = new ArrayList<>(Arrays.asList(context.getResources().getStringArray(C1661R.array.pref_charts_tabs_items_default)));
        } else {
            tabList = new ArrayList<>(Arrays.asList(myTabs.split(",")));
        }
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        if (!coordinator.supportsActivityTabs()) {
            tabList.remove("activity");
            tabList.remove("activitylist");
        }
        if (!coordinator.supportsSleepMeasurement()) {
            tabList.remove("sleep");
        }
        if (!coordinator.supportsStressMeasurement()) {
            tabList.remove(SonyWena3Constants.DB_FIELD_STRESS);
        }
        if (!coordinator.supportsPai()) {
            tabList.remove("pai");
        }
        if (!coordinator.supportsSpo2(device)) {
            tabList.remove("spo2");
        }
        if (!coordinator.supportsStepCounter()) {
            tabList.remove("stepsweek");
        }
        if (!coordinator.supportsSpeedzones()) {
            tabList.remove("speedzones");
        }
        if (!coordinator.supportsRealtimeData()) {
            tabList.remove("livestats");
        }
        if (!coordinator.supportsTemperatureMeasurement()) {
            tabList.remove("temperature");
        }
        if (!coordinator.supportsCyclingData()) {
            tabList.remove("cycling");
        }
        if (!coordinator.supportsWeightMeasurement()) {
            tabList.remove("weight");
        }
        if (!coordinator.supportsHrvMeasurement()) {
            tabList.remove("hrvstatus");
        }
        if (!coordinator.supportsHeartRateMeasurement(device)) {
            tabList.remove("heartrate");
        }
        if (!coordinator.supportsBodyEnergy()) {
            tabList.remove("bodyenergy");
        }
        if (!coordinator.supportsVO2Max()) {
            tabList.remove("vo2max");
        }
        return tabList;
    }

    public static int getChartsTabIndex(String tab, GBDevice device, Context context) {
        List<String> enabledTabsList = fillChartsTabsList(device, context);
        return enabledTabsList.indexOf(tab);
    }

    /* loaded from: classes15.dex */
    private class SectionsPagerAdapter extends AbstractFragmentPagerAdapter {
        SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // androidx.fragment.app.FragmentStatePagerAdapter
        public Fragment getItem(int position) {
            char c;
            String str = ActivityChartsActivity.this.enabledTabsList.get(position);
            switch (str.hashCode()) {
                case -1655966961:
                    if (str.equals("activity")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1426050146:
                    if (str.equals("hrvstatus")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -891989580:
                    if (str.equals(SonyWena3Constants.DB_FIELD_STRESS)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case -812619221:
                    if (str.equals("vo2max")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -791592328:
                    if (str.equals("weight")) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 110744:
                    if (str.equals("pai")) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 3537088:
                    if (str.equals("spo2")) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case 109522647:
                    if (str.equals("sleep")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 201370150:
                    if (str.equals("heartrate")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 321701236:
                    if (str.equals("temperature")) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 354953898:
                    if (str.equals("bodyenergy")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 657090144:
                    if (str.equals("speedzones")) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 1027458867:
                    if (str.equals("livestats")) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case 1227428899:
                    if (str.equals("cycling")) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case 1363576731:
                    if (str.equals("stepsweek")) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 1629520941:
                    if (str.equals("activitylist")) {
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
                    return new ActivitySleepChartFragment();
                case 1:
                    return new ActivityListingChartFragment();
                case 2:
                    return SleepCollectionFragment.newInstance(ActivityChartsActivity.this.enabledTabsList.size() == 1);
                case 3:
                    return new HeartRateDailyFragment();
                case 4:
                    return new HRVStatusFragment();
                case 5:
                    return new BodyEnergyFragment();
                case 6:
                    return new VO2MaxFragment();
                case 7:
                    return new StressChartFragment();
                case '\b':
                    return new PaiChartFragment();
                case '\t':
                    return StepsCollectionFragment.newInstance(ActivityChartsActivity.this.enabledTabsList.size() == 1);
                case '\n':
                    return new SpeedZonesFragment();
                case 11:
                    return new LiveActivityFragment();
                case '\f':
                    return new Spo2ChartFragment();
                case '\r':
                    return new TemperatureChartFragment();
                case 14:
                    return new CyclingChartFragment();
                case 15:
                    return new WeightChartFragment();
                default:
                    return new UnknownFragment();
            }
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return ActivityChartsActivity.this.enabledTabsList.toArray().length;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int position) {
            char c;
            String str = ActivityChartsActivity.this.enabledTabsList.get(position);
            switch (str.hashCode()) {
                case -1655966961:
                    if (str.equals("activity")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case -1426050146:
                    if (str.equals("hrvstatus")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -891989580:
                    if (str.equals(SonyWena3Constants.DB_FIELD_STRESS)) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case -812619221:
                    if (str.equals("vo2max")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                case -791592328:
                    if (str.equals("weight")) {
                        c = 15;
                        break;
                    }
                    c = 65535;
                    break;
                case 110744:
                    if (str.equals("pai")) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 3537088:
                    if (str.equals("spo2")) {
                        c = '\f';
                        break;
                    }
                    c = 65535;
                    break;
                case 109522647:
                    if (str.equals("sleep")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 201370150:
                    if (str.equals("heartrate")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 321701236:
                    if (str.equals("temperature")) {
                        c = CharUtils.f879CR;
                        break;
                    }
                    c = 65535;
                    break;
                case 354953898:
                    if (str.equals("bodyenergy")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 657090144:
                    if (str.equals("speedzones")) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case 1027458867:
                    if (str.equals("livestats")) {
                        c = 11;
                        break;
                    }
                    c = 65535;
                    break;
                case 1227428899:
                    if (str.equals("cycling")) {
                        c = 14;
                        break;
                    }
                    c = 65535;
                    break;
                case 1363576731:
                    if (str.equals("stepsweek")) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 1629520941:
                    if (str.equals("activitylist")) {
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
                    return ActivityChartsActivity.this.getString(C1661R.string.activity_sleepchart_activity_and_sleep);
                case 1:
                    return ActivityChartsActivity.this.getString(C1661R.string.charts_activity_list);
                case 2:
                    return ActivityChartsActivity.this.getString(C1661R.string.sleepchart_your_sleep);
                case 3:
                    return ActivityChartsActivity.this.getString(C1661R.string.menuitem_hr);
                case 4:
                    return ActivityChartsActivity.this.getString(C1661R.string.pref_header_hrv_status);
                case 5:
                    return ActivityChartsActivity.this.getString(C1661R.string.body_energy);
                case 6:
                    return ActivityChartsActivity.this.getString(C1661R.string.menuitem_vo2_max);
                case 7:
                    return ActivityChartsActivity.this.getString(C1661R.string.menuitem_stress);
                case '\b':
                    return ActivityChartsActivity.this.getString(ActivityChartsActivity.this.getDevice().getDeviceCoordinator().getPaiName());
                case '\t':
                    return ActivityChartsActivity.this.getString(C1661R.string.steps);
                case '\n':
                    return ActivityChartsActivity.this.getString(C1661R.string.stats_title);
                case 11:
                    return ActivityChartsActivity.this.getString(C1661R.string.liveactivity_live_activity);
                case '\f':
                    return ActivityChartsActivity.this.getString(C1661R.string.pref_header_spo2);
                case '\r':
                    return ActivityChartsActivity.this.getString(C1661R.string.menuitem_temperature);
                case 14:
                    return ActivityChartsActivity.this.getString(C1661R.string.title_cycling);
                case 15:
                    return ActivityChartsActivity.this.getString(C1661R.string.menuitem_weight);
                default:
                    return String.format(Locale.getDefault(), "Unknown %d", Integer.valueOf(position));
            }
        }
    }

    /* loaded from: classes15.dex */
    public static class UnknownFragment extends AbstractGBFragment {
        @Override // androidx.fragment.app.Fragment
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return null;
        }

        @Override // id.icapps.savera.activities.AbstractGBFragment
        protected CharSequence getTitle() {
            return "Unknown";
        }
    }
}
