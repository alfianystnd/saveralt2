package id.icapps.savera.activities.charts;

import com.github.mikephil.charting.formatter.ValueFormatter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/* loaded from: classes15.dex */
public class TimestampValueFormatter extends ValueFormatter {
    private final Calendar cal;
    private DateFormat dateFormat;

    public TimestampValueFormatter() {
        this(new SimpleDateFormat("HH:mm"));
    }

    public TimestampValueFormatter(DateFormat dateFormat) {
        this.dateFormat = dateFormat;
        this.cal = GregorianCalendar.getInstance();
        this.cal.clear();
    }

    @Override // com.github.mikephil.charting.formatter.ValueFormatter
    public String getFormattedValue(float value) {
        this.cal.setTimeInMillis(((int) value) * 1000);
        Date date = this.cal.getTime();
        String dateString = this.dateFormat.format(date);
        return dateString;
    }
}
