package id.icapps.savera.util;

import android.content.Context;
import android.view.View;
import android.widget.TimePicker;
import androidx.preference.DialogPreference;
import androidx.preference.Preference;
import id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment;

/* loaded from: classes3.dex */
public class XTimePreferenceFragment extends MaterialPreferenceDialogFragment implements DialogPreference.TargetFragment {
    private TimePicker picker = null;

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    protected View onCreateDialogView(Context context) {
        this.picker = new TimePicker(context);
        this.picker.setIs24HourView(Boolean.valueOf(((XTimePreference) getPreference()).is24HourFormat()));
        this.picker.setPadding(0, 50, 0, 50);
        return this.picker;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onBindDialogView(View v) {
        super.onBindDialogView(v);
        XTimePreference pref = (XTimePreference) getPreference();
        this.picker.setCurrentHour(Integer.valueOf(pref.hour));
        this.picker.setCurrentMinute(Integer.valueOf(pref.minute));
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onDialogClosed(boolean positiveResult) {
        if (positiveResult) {
            XTimePreference pref = (XTimePreference) getPreference();
            pref.hour = this.picker.getCurrentHour().intValue();
            pref.minute = this.picker.getCurrentMinute().intValue();
            String time = pref.getTime24h();
            if (pref.callChangeListener(time)) {
                pref.persistStringValue(time);
                pref.updateSummary();
            }
        }
    }

    @Override // androidx.preference.DialogPreference.TargetFragment
    public Preference findPreference(CharSequence key) {
        return getPreference();
    }
}
