package id.icapps.savera.activities.charts;

import com.github.mikephil.charting.formatter.ValueFormatter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/* loaded from: classes15.dex */
public class SampleXLabelFormatter extends ValueFormatter {
    private final SimpleDateFormat annotationDateFormat;
    private final Calendar cal = GregorianCalendar.getInstance();
    private final TimestampTranslation tsTranslation;

    public SampleXLabelFormatter(TimestampTranslation tsTranslation, String simpleDateFormatPattern) {
        this.tsTranslation = tsTranslation;
        this.annotationDateFormat = new SimpleDateFormat(simpleDateFormatPattern);
    }

    @Override // com.github.mikephil.charting.formatter.ValueFormatter
    public String getFormattedValue(float value) {
        this.cal.clear();
        int ts = (int) value;
        this.cal.setTimeInMillis(this.tsTranslation.toOriginalValue(ts) * 1000);
        Date date = this.cal.getTime();
        return this.annotationDateFormat.format(date);
    }

    public TimestampTranslation getTsTranslation() {
        return this.tsTranslation;
    }
}
