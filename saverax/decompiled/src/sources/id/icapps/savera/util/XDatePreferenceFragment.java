package id.icapps.savera.util;

import android.content.Context;
import android.view.View;
import android.widget.DatePicker;
import androidx.preference.DialogPreference;
import androidx.preference.Preference;
import id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment;

/* loaded from: classes3.dex */
public class XDatePreferenceFragment extends MaterialPreferenceDialogFragment implements DialogPreference.TargetFragment {
    private DatePicker picker = null;

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    protected View onCreateDialogView(Context context) {
        this.picker = new DatePicker(context);
        this.picker.setPadding(0, 50, 0, 50);
        return this.picker;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onBindDialogView(View v) {
        super.onBindDialogView(v);
        XDatePreference pref = (XDatePreference) getPreference();
        this.picker.init(pref.getYear(), pref.getMonth() - 1, pref.getDay(), null);
        if (pref.getMinDate() != 0) {
            this.picker.setMinDate(pref.getMinDate());
        }
        if (pref.getMaxDate() != 0) {
            this.picker.setMaxDate(pref.getMaxDate());
        }
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onDialogClosed(boolean positiveResult) {
        if (!positiveResult) {
            return;
        }
        XDatePreference pref = (XDatePreference) getPreference();
        pref.setValue(this.picker.getYear(), this.picker.getMonth() + 1, this.picker.getDayOfMonth());
        String date = pref.getPrefValue();
        if (pref.callChangeListener(date)) {
            pref.persistStringValue(date);
            pref.updateSummary();
        }
    }

    @Override // androidx.preference.DialogPreference.TargetFragment
    public Preference findPreference(CharSequence key) {
        return getPreference();
    }
}
