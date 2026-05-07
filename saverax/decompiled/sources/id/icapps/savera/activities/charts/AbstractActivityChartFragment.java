package id.icapps.savera.activities.charts;

import android.util.TypedValue;
import androidx.core.content.ContextCompat;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.HeartRateUtils;
import id.icapps.savera.activities.charts.ChartsData;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.SampleProvider;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public abstract class AbstractActivityChartFragment<D extends ChartsData> extends AbstractChartFragment<D> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractActivityChartFragment.class);
    public static final float Y_VALUE_DEEP_SLEEP = 0.01f;
    protected int AK_ACTIVITY_COLOR;
    protected int AK_AWAKE_SLEEP_COLOR;
    protected int AK_DEEP_SLEEP_COLOR;
    protected int AK_LIGHT_SLEEP_COLOR;
    protected int AK_NOT_WORN_COLOR;
    protected int AK_REM_SLEEP_COLOR;
    protected int BACKGROUND_COLOR;
    protected int CHART_TEXT_COLOR;
    protected int DESCRIPTION_COLOR;
    protected String HEARTRATE_AVERAGE_LABEL;
    protected int HEARTRATE_COLOR;
    protected int HEARTRATE_FILL_COLOR;
    protected String HEARTRATE_LABEL;
    protected int LEGEND_TEXT_COLOR;
    protected ActivityConfig akActivity;
    protected ActivityConfig akAwakeSleep;
    protected ActivityConfig akDeepSleep;
    protected ActivityConfig akLightSleep;
    protected ActivityConfig akNotWorn;
    protected ActivityConfig akRemSleep;

    protected abstract List<? extends ActivitySample> getSamples(DBHandler dBHandler, GBDevice gBDevice, int i, int i2);

    public AbstractActivityChartFragment() {
        super(new String[0]);
    }

    public boolean supportsHeartrate(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsHeartRateMeasurement(device);
    }

    public boolean supportsRemSleep(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsRemSleep();
    }

    public boolean supportsAwakeSleep(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.supportsAwakeSleep();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static final class ActivityConfig {
        public final Integer color;
        public final String label;
        public final ActivityKind type;

        public ActivityConfig(ActivityKind kind, String label, Integer color) {
            this.type = kind;
            this.label = label;
            this.color = color;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void init() {
        Prefs prefs = GBApplication.getPrefs();
        TypedValue runningColor = new TypedValue();
        this.BACKGROUND_COLOR = GBApplication.getBackgroundColor(getContext());
        int textColor = GBApplication.getTextColor(getContext());
        this.DESCRIPTION_COLOR = textColor;
        this.LEGEND_TEXT_COLOR = textColor;
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(getContext());
        if (prefs.getBoolean("chart_heartrate_color", false)) {
            this.HEARTRATE_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate_alternative);
        } else {
            this.HEARTRATE_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate);
        }
        this.HEARTRATE_FILL_COLOR = ContextCompat.getColor(getContext(), C1661R.color.chart_heartrate_fill);
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_activity, runningColor, true);
        this.AK_ACTIVITY_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_deep_sleep, runningColor, true);
        this.AK_DEEP_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_light_sleep, runningColor, true);
        this.AK_LIGHT_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_rem_sleep, runningColor, true);
        this.AK_REM_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_awake_sleep, runningColor, true);
        this.AK_AWAKE_SLEEP_COLOR = runningColor.data;
        getContext().getTheme().resolveAttribute(C1661R.attr.chart_not_worn, runningColor, true);
        this.AK_NOT_WORN_COLOR = runningColor.data;
        this.HEARTRATE_LABEL = getContext().getString(C1661R.string.charts_legend_heartrate);
        this.HEARTRATE_AVERAGE_LABEL = getContext().getString(C1661R.string.charts_legend_heartrate_average);
        this.akActivity = new ActivityConfig(ActivityKind.ACTIVITY, getString(C1661R.string.abstract_chart_fragment_kind_activity), Integer.valueOf(this.AK_ACTIVITY_COLOR));
        this.akLightSleep = new ActivityConfig(ActivityKind.LIGHT_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_light_sleep), Integer.valueOf(this.AK_LIGHT_SLEEP_COLOR));
        this.akDeepSleep = new ActivityConfig(ActivityKind.DEEP_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_deep_sleep), Integer.valueOf(this.AK_DEEP_SLEEP_COLOR));
        this.akRemSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_rem_sleep), Integer.valueOf(this.AK_REM_SLEEP_COLOR));
        this.akAwakeSleep = new ActivityConfig(ActivityKind.REM_SLEEP, getString(C1661R.string.abstract_chart_fragment_kind_awake_sleep), Integer.valueOf(this.AK_AWAKE_SLEEP_COLOR));
        this.akNotWorn = new ActivityConfig(ActivityKind.NOT_WORN, getString(C1661R.string.abstract_chart_fragment_kind_not_worn), Integer.valueOf(this.AK_NOT_WORN_COLOR));
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected boolean isSingleDay() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Integer getColorFor(ActivityKind activityKind) {
        switch (activityKind) {
            case DEEP_SLEEP:
                return this.akDeepSleep.color;
            case LIGHT_SLEEP:
                return this.akLightSleep.color;
            case REM_SLEEP:
                return this.akRemSleep.color;
            case AWAKE_SLEEP:
                return this.akAwakeSleep.color;
            case ACTIVITY:
                return this.akActivity.color;
            default:
                return this.akActivity.color;
        }
    }

    protected SampleProvider<? extends AbstractActivitySample> getProvider(DBHandler db, GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        return coordinator.getSampleProvider(device, db.getDaoSession());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<? extends ActivitySample> getAllSamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends ActivitySample> provider = getProvider(db, device);
        return provider.getAllActivitySamples(tsFrom, tsTo);
    }

    protected List<? extends AbstractActivitySample> getActivitySamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        SampleProvider<? extends AbstractActivitySample> provider = getProvider(db, device);
        return provider.getActivitySamples(tsFrom, tsTo);
    }

    public DefaultChartsData<LineData> refresh(GBDevice gbDevice, List<? extends ActivitySample> samples) {
        TimestampTranslation tsTranslation;
        String str;
        TimestampTranslation tsTranslation2 = new TimestampTranslation();
        LOG.info("{}: number of samples: {}", getTitle(), Integer.valueOf(samples.size()));
        String str2 = "HH:mm";
        if (samples.isEmpty()) {
            LineData lineData = new LineData();
            ValueFormatter xValueFormatter = new SampleXLabelFormatter(tsTranslation2, "HH:mm");
            return new DefaultChartsData<>(lineData, xValueFormatter);
        }
        ActivityKind last_type = ActivityKind.UNKNOWN;
        float value = 0.0f;
        int numEntries = samples.size();
        List<List<Entry>> entries = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            entries.add(new ArrayList<>());
        }
        boolean hr = supportsHeartrate(gbDevice);
        List<Entry> heartrateEntries = hr ? new ArrayList<>(numEntries) : null;
        int lastHrSampleIndex = -1;
        HeartRateUtils heartRateUtilsInstance = HeartRateUtils.getInstance();
        int i2 = 0;
        while (i2 < numEntries) {
            ActivitySample sample = samples.get(i2);
            ActivityKind type = sample.getKind();
            int ts = tsTranslation2.shorten(sample.getTimestamp());
            float last_value = value;
            int numEntries2 = numEntries;
            if (type != ActivityKind.NOT_WORN) {
                if (ActivityKind.isSleep(type) && sample.getIntensity() < 0.0f) {
                    switch (type) {
                        case DEEP_SLEEP:
                            value = 0.1f;
                            break;
                        case LIGHT_SLEEP:
                            value = 0.15f;
                            break;
                        case REM_SLEEP:
                            value = 0.2f;
                            break;
                        case AWAKE_SLEEP:
                        case SLEEP_ANY:
                            value = 0.25f;
                            break;
                        case ACTIVITY:
                        default:
                            value = 0.01f;
                            break;
                    }
                } else {
                    value = sample.getIntensity();
                }
            } else {
                value = 0.01f;
            }
            boolean interpolate = (last_type == ActivityKind.NOT_WORN || type == ActivityKind.NOT_WORN) ? false : true;
            float interpolation_value = interpolate ? value : last_value;
            int index = getIndexOfActivity(type);
            int last_index = getIndexOfActivity(last_type);
            if (last_type != type) {
                tsTranslation = tsTranslation2;
                str = str2;
                entries.get(index).add(createLineEntry(0.0f, ts));
                entries.get(last_index).add(createLineEntry(interpolation_value, ts));
                entries.get(last_index).add(createLineEntry(0.0f, ts));
            } else {
                tsTranslation = tsTranslation2;
                str = str2;
            }
            entries.get(index).add(createLineEntry(value, ts));
            if (hr && type != ActivityKind.NOT_WORN && heartRateUtilsInstance.isValidHeartRateValue(sample.getHeartRate())) {
                if (lastHrSampleIndex > -1 && ts - lastHrSampleIndex > 18000) {
                    heartrateEntries.add(createLineEntry(0.0f, lastHrSampleIndex + 1));
                    heartrateEntries.add(createLineEntry(0.0f, ts - 1));
                }
                heartrateEntries.add(createLineEntry(sample.getHeartRate(), ts));
                lastHrSampleIndex = ts;
            }
            last_type = type;
            i2++;
            numEntries = numEntries2;
            tsTranslation2 = tsTranslation;
            str2 = str;
        }
        TimestampTranslation tsTranslation3 = tsTranslation2;
        String str3 = str2;
        List<ILineDataSet> lineDataSets = new ArrayList<>();
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.ACTIVITY)), this.akActivity.color, ActivitySummaryEntries.GROUP_ACTIVITY));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.DEEP_SLEEP)), this.akDeepSleep.color, "Deep Sleep"));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.LIGHT_SLEEP)), this.akLightSleep.color, "Light Sleep"));
        lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.NOT_WORN)), this.akNotWorn.color, "Not worn"));
        if (supportsRemSleep(gbDevice)) {
            lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.REM_SLEEP)), this.akRemSleep.color, "REM Sleep"));
        }
        if (supportsAwakeSleep(gbDevice)) {
            lineDataSets.add(createDataSet(entries.get(getIndexOfActivity(ActivityKind.AWAKE_SLEEP)), this.akAwakeSleep.color, "Awake Sleep"));
        }
        if (hr && !heartrateEntries.isEmpty()) {
            LineDataSet heartrateSet = createHeartrateSet(heartrateEntries, "Heart Rate");
            lineDataSets.add(heartrateSet);
        }
        LineData lineData2 = new LineData(lineDataSets);
        ValueFormatter xValueFormatter2 = new SampleXLabelFormatter(tsTranslation3, str3);
        return new DefaultChartsData<>(lineData2, xValueFormatter2);
    }

    protected int getIndexOfActivity(ActivityKind kind) {
        switch (kind) {
            case DEEP_SLEEP:
                return 0;
            case LIGHT_SLEEP:
                return 1;
            case REM_SLEEP:
                return 2;
            case AWAKE_SLEEP:
                return 3;
            case ACTIVITY:
            case SLEEP_ANY:
            default:
                return 5;
            case NOT_WORN:
                return 4;
        }
    }

    protected Entry createLineEntry(float value, int xValue) {
        return new Entry(xValue, value);
    }

    protected LineDataSet createDataSet(List<Entry> values, Integer color, String label) {
        LineDataSet set1 = new LineDataSet(values, label);
        set1.setColor(color.intValue());
        set1.setDrawFilled(true);
        set1.setDrawCircles(false);
        set1.setFillColor(color.intValue());
        set1.setFillAlpha(255);
        set1.setDrawValues(false);
        set1.setValueTextColor(this.CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.LEFT);
        return set1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LineDataSet createHeartrateSet(List<Entry> values, String label) {
        LineDataSet set1 = new LineDataSet(values, label);
        set1.setLineWidth(2.2f);
        set1.setColor(this.HEARTRATE_COLOR);
        set1.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        set1.setCubicIntensity(0.1f);
        set1.setDrawCircles(false);
        set1.setDrawValues(true);
        set1.setValueTextColor(this.CHART_TEXT_COLOR);
        set1.setAxisDependency(YAxis.AxisDependency.RIGHT);
        return set1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<? extends ActivitySample> getSamples(DBHandler db, GBDevice device) {
        int tsStart = getTSStart();
        int tsEnd = getTSEnd();
        List<? extends ActivitySample> samples = getSamples(db, device, tsStart, tsEnd);
        ensureStartAndEndSamples(samples, tsStart, tsEnd);
        return samples;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<? extends ActivitySample> getSamplesofSleep(DBHandler db, GBDevice device) {
        int tsStart = getTSStart();
        Calendar day = GregorianCalendar.getInstance();
        day.setTimeInMillis(tsStart * 1000);
        day.set(11, 12);
        day.set(12, 0);
        day.set(13, 0);
        int tsStart2 = toTimestamp(day.getTime());
        day.setTimeInMillis(getTSEnd() * 1000);
        day.set(11, 12);
        day.set(12, 0);
        day.set(13, 0);
        int tsEnd = toTimestamp(day.getTime());
        List<? extends ActivitySample> samples = getSamples(db, device, tsStart2, tsEnd);
        ensureStartAndEndSamples(samples, tsStart2, tsEnd);
        return samples;
    }

    protected void ensureStartAndEndSamples(List<ActivitySample> samples, int tsStart, int tsEnd) {
        if (samples == null || samples.isEmpty()) {
            return;
        }
        ActivitySample lastSample = samples.get(samples.size() - 1);
        if (lastSample.getTimestamp() < tsEnd) {
            samples.add(createTrailingActivitySample(lastSample, tsEnd));
        }
        ActivitySample firstSample = samples.get(0);
        if (firstSample.getTimestamp() > tsStart) {
            samples.add(createTrailingActivitySample(firstSample, tsStart));
        }
    }

    private ActivitySample createTrailingActivitySample(ActivitySample referenceSample, int timestamp) {
        TrailingActivitySample sample = new TrailingActivitySample();
        if (referenceSample instanceof AbstractActivitySample) {
            AbstractActivitySample reference = (AbstractActivitySample) referenceSample;
            sample.setUserId(reference.getUserId());
            sample.setDeviceId(reference.getDeviceId());
            sample.setProvider(reference.getProvider());
        }
        sample.setTimestamp(timestamp);
        return sample;
    }
}
