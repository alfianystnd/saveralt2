package id.icapps.savera.util;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import androidx.preference.DialogPreference;
import com.google.android.material.timepicker.TimeModel;
import java.util.Locale;

/* loaded from: classes3.dex */
public class XTimePreference extends DialogPreference {
    protected Format format;
    protected int hour;
    protected int minute;

    /* loaded from: classes3.dex */
    public enum Format {
        AUTO,
        FORMAT_24H,
        FORMAT_12H
    }

    public XTimePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.hour = 0;
        this.minute = 0;
        this.format = Format.AUTO;
    }

    @Override // androidx.preference.Preference
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getString(index);
    }

    @Override // androidx.preference.Preference
    protected void onSetInitialValue(boolean restoreValue, Object defaultValue) {
        String time;
        if (restoreValue) {
            if (defaultValue == null) {
                time = getPersistedString("00:00");
            } else {
                String time2 = defaultValue.toString();
                time = getPersistedString(time2);
            }
        } else if (defaultValue != null) {
            time = defaultValue.toString();
        } else {
            time = "00:00";
        }
        String[] pieces = time.split(":");
        this.hour = Integer.parseInt(pieces[0]);
        this.minute = Integer.parseInt(pieces[1]);
        updateSummary();
    }

    public String getPrefValue() {
        return String.format(Locale.ROOT, "%02d:%02d", Integer.valueOf(this.hour), Integer.valueOf(this.minute));
    }

    public void setValue(int hour, int minute) {
        this.hour = hour;
        this.minute = minute;
        persistStringValue(getPrefValue());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void updateSummary() {
        if (is24HourFormat()) {
            setSummary(getTime24h());
        } else {
            setSummary(getTime12h());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getTime24h() {
        return String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.hour)) + ":" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.minute));
    }

    private String getTime12h() {
        String suffix = this.hour < 12 ? " AM" : " PM";
        int h = this.hour > 12 ? this.hour - 12 : this.hour;
        return h + ":" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.minute)) + suffix;
    }

    public void setFormat(Format format) {
        this.format = format;
    }

    public Format getFormat() {
        return this.format;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void persistStringValue(String value) {
        persistString(value);
    }

    public boolean is24HourFormat() {
        switch (this.format.ordinal()) {
            case 1:
                return true;
            case 2:
                return false;
            default:
                return DateFormat.is24HourFormat(getContext());
        }
    }
}
