package id.icapps.savera.activities.charts;

import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.StackedValueFormatter;
import id.icapps.savera.util.DateTimeUtils;

/* loaded from: classes15.dex */
public class BarChartStackedTimeValueFormatter extends StackedValueFormatter {
    private int ignoreLast;
    private int index;
    private BarEntry lastEntry;
    private int lastNonZeroIndex;
    private float[] processedValues;

    public BarChartStackedTimeValueFormatter(boolean drawWholeStack, String suffix, int decimals, int ignoreLast) {
        super(drawWholeStack, suffix, decimals);
        this.index = 0;
        this.ignoreLast = ignoreLast;
    }

    private int getLastNonZeroIndex(float[] array) {
        int last = 0;
        int i = 0;
        int length = array.length;
        for (int i2 = 0; i2 < length; i2++) {
            float v = array[i2];
            last = v == 0.0f ? last : i;
            i++;
        }
        return last;
    }

    @Override // com.github.mikephil.charting.formatter.StackedValueFormatter, com.github.mikephil.charting.formatter.ValueFormatter
    public String getBarStackedLabel(float value, BarEntry entry) {
        if (this.lastEntry != entry) {
            this.processedValues = entry.getYVals();
            this.lastEntry = entry;
            this.lastNonZeroIndex = getLastNonZeroIndex(this.processedValues);
            this.index = 0;
        }
        if (this.index == this.lastNonZeroIndex) {
            return getFormattedValue(this.processedValues);
        }
        this.index++;
        return "";
    }

    String getFormattedValue(float[] values) {
        float sum = 0.0f;
        for (int i = 0; i < values.length - this.ignoreLast; i++) {
            sum += values[i];
        }
        int i2 = (int) sum;
        return DateTimeUtils.minutesToHHMM(i2);
    }
}
