package id.icapps.savera.activities.charts;

import com.github.mikephil.charting.data.ChartData;
import com.github.mikephil.charting.formatter.ValueFormatter;

/* loaded from: classes15.dex */
public class DefaultChartsData<T extends ChartData<?>> extends ChartsData {
    private final T data;
    private final ValueFormatter xValueFormatter;

    public DefaultChartsData(T data, ValueFormatter xValueFormatter) {
        this.xValueFormatter = xValueFormatter;
        this.data = data;
    }

    public ValueFormatter getXValueFormatter() {
        return this.xValueFormatter;
    }

    public T getData() {
        return this.data;
    }
}
