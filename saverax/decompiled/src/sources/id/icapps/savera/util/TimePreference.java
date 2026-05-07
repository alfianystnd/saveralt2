package id.icapps.savera.util;

import android.content.Context;
import android.content.res.TypedArray;
import android.preference.DialogPreference;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TimePicker;
import com.google.android.material.timepicker.TimeModel;

/* loaded from: classes3.dex */
public class TimePreference extends DialogPreference {
    private int hour;
    private int minute;
    private TimePicker picker;

    public TimePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.hour = 0;
        this.minute = 0;
        this.picker = null;
    }

    @Override // android.preference.DialogPreference
    protected View onCreateDialogView() {
        this.picker = new TimePicker(getContext());
        this.picker.setIs24HourView(Boolean.valueOf(DateFormat.is24HourFormat(getContext())));
        this.picker.setPadding(0, 50, 0, 50);
        return this.picker;
    }

    @Override // android.preference.DialogPreference
    protected void onBindDialogView(View v) {
        super.onBindDialogView(v);
        this.picker.setCurrentHour(Integer.valueOf(this.hour));
        this.picker.setCurrentMinute(Integer.valueOf(this.minute));
    }

    @Override // android.preference.DialogPreference
    protected void onDialogClosed(boolean positiveResult) {
        super.onDialogClosed(positiveResult);
        if (positiveResult) {
            this.hour = this.picker.getCurrentHour().intValue();
            this.minute = this.picker.getCurrentMinute().intValue();
            String time = getTime24h();
            if (callChangeListener(time)) {
                persistString(time);
                updateSummary();
            }
        }
    }

    @Override // android.preference.Preference
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getString(index);
    }

    @Override // android.preference.Preference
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

    public void updateSummary() {
        if (DateFormat.is24HourFormat(getContext())) {
            setSummary(getTime24h());
        } else {
            setSummary(getTime12h());
        }
    }

    public String getTime24h() {
        return String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.hour)) + ":" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.minute));
    }

    public String getTime12h() {
        String suffix = this.hour < 12 ? " AM" : " PM";
        int h = this.hour > 12 ? this.hour - 12 : this.hour;
        return String.valueOf(h) + ":" + String.format(TimeModel.ZERO_LEADING_NUMBER_FORMAT, Integer.valueOf(this.minute)) + suffix;
    }
}
