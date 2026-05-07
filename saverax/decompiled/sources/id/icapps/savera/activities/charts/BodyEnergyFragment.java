package id.icapps.savera.activities.charts;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.LegendEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.devices.TimeSampleProvider;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.BodyEnergySample;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.lang.Iterable;
import p010j$.util.DesugarTimeZone;
import p010j$.util.function.Consumer$CC;

/* loaded from: classes15.dex */
public class BodyEnergyFragment extends AbstractChartFragment<BodyEnergyData> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) BodyEnergyFragment.class);
    protected int CHART_TEXT_COLOR;
    protected int LEGEND_TEXT_COLOR;
    protected int TEXT_COLOR;
    private LineChart bodyEnergyChart;
    private TextView bodyEnergyGained;
    private ImageView bodyEnergyGauge;
    private TextView bodyEnergyLost;
    private TextView mDateView;

    public BodyEnergyFragment() {
        super(new String[0]);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_body_energy, container, false);
        if (Build.VERSION.SDK_INT >= 23) {
            rootView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: id.icapps.savera.activities.charts.BodyEnergyFragment$$ExternalSyntheticLambda1
                @Override // android.view.View.OnScrollChangeListener
                public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                    BodyEnergyFragment.this.m509x912c6c89(view, i, i2, i3, i4);
                }
            });
        }
        this.mDateView = (TextView) rootView.findViewById(C1661R.id.body_energy_date_view);
        this.bodyEnergyGauge = (ImageView) rootView.findViewById(C1661R.id.body_energy_gauge);
        this.bodyEnergyGained = (TextView) rootView.findViewById(C1661R.id.body_energy_gained);
        this.bodyEnergyLost = (TextView) rootView.findViewById(C1661R.id.body_energy_lost);
        this.bodyEnergyChart = (LineChart) rootView.findViewById(C1661R.id.body_energy_chart);
        setupBodyEnergyLevelChart();
        refresh();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreateView$0$id-icapps-savera-activities-charts-BodyEnergyFragment */
    public /* synthetic */ void m509x912c6c89(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        getChartsHost().enableSwipeRefresh(scrollY == 0);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment, id.icapps.savera.activities.AbstractGBFragment
    public String getTitle() {
        return getString(C1661R.string.body_energy);
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void init() {
        this.TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.LEGEND_TEXT_COLOR = GBApplication.getTextColor(requireContext());
        this.CHART_TEXT_COLOR = GBApplication.getSecondaryTextColor(requireContext());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public BodyEnergyData refreshInBackground(ChartsHost chartsHost, DBHandler db, GBDevice device) {
        String formattedDate = new SimpleDateFormat("E, MMM dd").format(getEndDate());
        this.mDateView.setText(formattedDate);
        List<? extends BodyEnergySample> samples = getBodyEnergySamples(db, device, getTSStart(), getTSEnd());
        return new BodyEnergyData(samples);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void updateChartsnUIThread(BodyEnergyData bodyEnergyData) {
        int newestValue;
        final List<Entry> lineEntries = new ArrayList<>();
        List<ILineDataSet> lineDataSets = new ArrayList<>();
        final AtomicInteger gainedValue = new AtomicInteger(0);
        final AtomicInteger drainedValue = new AtomicInteger(0);
        if (bodyEnergyData.samples.isEmpty()) {
            newestValue = 0;
        } else {
            int newestValue2 = ((BodyEnergySample) bodyEnergyData.samples.get(bodyEnergyData.samples.size() - 1)).getEnergy();
            final long referencedTimestamp = ((BodyEnergySample) bodyEnergyData.samples.get(0)).getTimestamp();
            final AtomicInteger[] lastValue = {new AtomicInteger(0)};
            Iterable.EL.forEach(bodyEnergyData.samples, new Consumer() { // from class: id.icapps.savera.activities.charts.BodyEnergyFragment$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    BodyEnergyFragment.lambda$updateChartsnUIThread$1(lastValue, drainedValue, gainedValue, referencedTimestamp, lineEntries, (BodyEnergySample) obj);
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }
            });
            newestValue = newestValue2;
        }
        LineDataSet lineDataSet = new LineDataSet(lineEntries, getString(C1661R.string.body_energy_legend_level));
        lineDataSet.setColor(getResources().getColor(C1661R.color.body_energy_level_color));
        lineDataSet.setDrawCircles(false);
        lineDataSet.setLineWidth(2.0f);
        lineDataSet.setFillAlpha(255);
        lineDataSet.setDrawCircles(false);
        lineDataSet.setCircleColor(getResources().getColor(C1661R.color.body_energy_level_color));
        lineDataSet.setAxisDependency(YAxis.AxisDependency.LEFT);
        lineDataSet.setDrawValues(false);
        lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineDataSet.setDrawFilled(true);
        lineDataSet.setFillAlpha(60);
        lineDataSet.setFillColor(getResources().getColor(C1661R.color.body_energy_level_color));
        List<LegendEntry> legendEntries = new ArrayList<>(1);
        LegendEntry activityEntry = new LegendEntry();
        activityEntry.label = getString(C1661R.string.body_energy_legend_level);
        activityEntry.formColor = getResources().getColor(C1661R.color.body_energy_level_color);
        legendEntries.add(activityEntry);
        this.bodyEnergyChart.getLegend().setTextColor(this.LEGEND_TEXT_COLOR);
        this.bodyEnergyChart.getLegend().setCustom(legendEntries);
        lineDataSets.add(lineDataSet);
        LineData lineData = new LineData(lineDataSets);
        this.bodyEnergyChart.setData(lineData);
        int width = (int) TypedValue.applyDimension(1, 300.0f, GBApplication.getContext().getResources().getDisplayMetrics());
        this.bodyEnergyGauge.setImageBitmap(drawGauge(width, width / 15, getResources().getColor(C1661R.color.body_energy_level_color), newestValue, 100));
        this.bodyEnergyGained.setText(String.format("+ %s", Integer.valueOf(gainedValue.intValue())));
        this.bodyEnergyLost.setText(String.format("- %s", drainedValue));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$updateChartsnUIThread$1(AtomicInteger[] lastValue, AtomicInteger drainedValue, AtomicInteger gainedValue, long referencedTimestamp, List lineEntries, BodyEnergySample sample) {
        if (sample.getEnergy() < lastValue[0].intValue()) {
            drainedValue.set((drainedValue.get() + lastValue[0].intValue()) - sample.getEnergy());
        } else if (lastValue[0].intValue() > 0 && sample.getEnergy() > lastValue[0].intValue()) {
            gainedValue.set((gainedValue.get() + sample.getEnergy()) - lastValue[0].intValue());
        }
        lastValue[0].set(sample.getEnergy());
        float x = (((float) sample.getTimestamp()) / 1000.0f) - (((float) referencedTimestamp) / 1000.0f);
        lineEntries.add(new Entry(x, sample.getEnergy()));
    }

    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    protected void renderCharts() {
        this.bodyEnergyChart.invalidate();
    }

    public List<? extends BodyEnergySample> getBodyEnergySamples(DBHandler db, GBDevice device, int tsFrom, int tsTo) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(tsTo * 1000);
        day.set(11, 0);
        day.set(12, 0);
        day.set(13, 0);
        int tsFrom2 = (int) (day.getTimeInMillis() / 1000);
        int tsTo2 = (86400 + tsFrom2) - 1;
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        TimeSampleProvider<? extends BodyEnergySample> sampleProvider = coordinator.getBodyEnergySampleProvider(device, db.getDaoSession());
        return sampleProvider.getAllSamples(tsFrom2 * 1000, tsTo2 * 1000);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.charts.AbstractChartFragment
    public void setupLegend(Chart<?> chart) {
    }

    Bitmap drawGauge(int width, int barWidth, int filledColor, int value, int maxValue) {
        int barMargin = (int) Math.ceil(barWidth / 2.0f);
        float filledFactor = value / maxValue;
        Bitmap bitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(barWidth);
        paint.setColor(getResources().getColor(C1661R.color.gauge_line_color));
        canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 120.0f, 300.0f, false, paint);
        paint.setStrokeWidth(barWidth);
        paint.setColor(filledColor);
        canvas.drawArc(barMargin, barMargin, width - barMargin, width - barMargin, 120.0f, filledFactor * 300.0f, false, paint);
        Paint textPaint = new Paint();
        textPaint.setColor(this.TEXT_COLOR);
        float textPixels = TypedValue.applyDimension(2, width * 0.06f, requireContext().getResources().getDisplayMetrics());
        textPaint.setTextSize(textPixels);
        textPaint.setTextAlign(Paint.Align.CENTER);
        int yPos = (int) ((width / 2.0f) - ((textPaint.descent() + textPaint.ascent()) / 2.0f));
        canvas.drawText(String.valueOf(value), width / 2.0f, yPos, textPaint);
        Paint textLowerPaint = new Paint();
        textLowerPaint.setColor(this.TEXT_COLOR);
        textLowerPaint.setTextAlign(Paint.Align.CENTER);
        float textLowerPixels = TypedValue.applyDimension(2, width * 0.025f, requireContext().getResources().getDisplayMetrics());
        textLowerPaint.setTextSize(textLowerPixels);
        int yPosLowerText = (int) ((width / 2.0f) - textPaint.ascent());
        canvas.drawText(String.valueOf(maxValue), width / 2.0f, yPosLowerText, textLowerPaint);
        return bitmap;
    }

    private void setupBodyEnergyLevelChart() {
        this.bodyEnergyChart.getDescription().setEnabled(false);
        this.bodyEnergyChart.setTouchEnabled(false);
        this.bodyEnergyChart.setPinchZoom(false);
        this.bodyEnergyChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxisBottom = this.bodyEnergyChart.getXAxis();
        xAxisBottom.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisBottom.setDrawLabels(true);
        xAxisBottom.setDrawGridLines(false);
        xAxisBottom.setEnabled(true);
        xAxisBottom.setDrawLimitLinesBehindData(true);
        xAxisBottom.setTextColor(this.CHART_TEXT_COLOR);
        xAxisBottom.setAxisMinimum(0.0f);
        xAxisBottom.setAxisMaximum(86400.0f);
        xAxisBottom.setLabelCount(7, true);
        xAxisBottom.setValueFormatter(getBodyEnergyChartXValueFormatter());
        YAxis yAxisLeft = this.bodyEnergyChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setAxisMaximum(100.0f);
        yAxisLeft.setAxisMinimum(0.0f);
        yAxisLeft.setDrawTopYLabelEntry(true);
        yAxisLeft.setEnabled(true);
        yAxisLeft.setTextColor(this.CHART_TEXT_COLOR);
        YAxis yAxisRight = this.bodyEnergyChart.getAxisRight();
        yAxisRight.setEnabled(true);
        yAxisRight.setDrawLabels(false);
        yAxisRight.setDrawGridLines(false);
        yAxisRight.setDrawAxisLine(true);
    }

    ValueFormatter getBodyEnergyChartXValueFormatter() {
        return new ValueFormatter() { // from class: id.icapps.savera.activities.charts.BodyEnergyFragment.1
            @Override // com.github.mikephil.charting.formatter.ValueFormatter
            public String getFormattedValue(float value) {
                long timestamp = 1000.0f * value;
                Date date = new Date();
                date.setTime(timestamp);
                SimpleDateFormat df = new SimpleDateFormat("HH:mm", Locale.getDefault());
                df.setTimeZone(DesugarTimeZone.getTimeZone("UTC"));
                return df.format(date);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes15.dex */
    public static class BodyEnergyData extends ChartsData {
        private final List<? extends BodyEnergySample> samples;

        protected BodyEnergyData(List<? extends BodyEnergySample> samples) {
            this.samples = samples;
        }
    }
}
