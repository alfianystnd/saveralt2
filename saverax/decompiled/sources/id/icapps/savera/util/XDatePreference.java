package id.icapps.savera.util;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.preference.DialogPreference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes3.dex */
public class XDatePreference extends DialogPreference {
    private int day;
    private long maxDate;
    private long minDate;
    private int month;
    private int year;

    public XDatePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override // androidx.preference.Preference
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getString(index);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.preference.Preference
    public void onSetInitialValue(Object defaultValue) {
        String dateStr;
        String persistedString = getPersistedString((String) defaultValue);
        if (StringUtils.isNullOrEmpty(persistedString)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            dateStr = getPersistedString(sdf.format(new Date()));
        } else {
            dateStr = persistedString;
        }
        String[] pieces = dateStr.split("-");
        this.year = Integer.parseInt(pieces[0]);
        this.month = Integer.parseInt(pieces[1]);
        this.day = Integer.parseInt(pieces[2]);
        updateSummary();
    }

    public void setMinDate(long minDate) {
        this.minDate = minDate;
    }

    public void setMaxDate(long maxDate) {
        this.maxDate = maxDate;
    }

    public int getYear() {
        return this.year;
    }

    public int getMonth() {
        return this.month;
    }

    public int getDay() {
        return this.day;
    }

    public long getMinDate() {
        return this.minDate;
    }

    public long getMaxDate() {
        return this.maxDate;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getPrefValue() {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", Integer.valueOf(this.year), Integer.valueOf(this.month), Integer.valueOf(this.day));
    }

    public void setValue(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
        persistStringValue(getPrefValue());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void updateSummary() {
        setSummary(String.format(Locale.ROOT, "%04d-%02d-%02d", Integer.valueOf(this.year), Integer.valueOf(this.month), Integer.valueOf(this.day)));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void persistStringValue(String value) {
        persistString(value);
    }
}
