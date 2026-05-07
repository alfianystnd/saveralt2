package id.icapps.savera.activities.charts;

import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.ArrayList;

/* loaded from: classes15.dex */
class PreformattedXIndexLabelFormatter extends ValueFormatter {
    private final ArrayList<String> xLabels;

    public PreformattedXIndexLabelFormatter(ArrayList<String> xLabels) {
        this.xLabels = xLabels;
    }

    @Override // com.github.mikephil.charting.formatter.ValueFormatter
    public String getFormattedValue(float value) {
        int index = (int) value;
        if (this.xLabels == null || index >= this.xLabels.size()) {
            return String.valueOf(value);
        }
        return this.xLabels.get(index);
    }
}
