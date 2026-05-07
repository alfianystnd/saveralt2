package id.icapps.savera.util.preferences;

import android.text.TextUtils;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;

/* loaded from: classes11.dex */
public final class GBSimpleSummaryProvider implements Preference.SummaryProvider<EditTextPreference> {
    private final String defaultText;
    private final int templateString;

    public GBSimpleSummaryProvider(String defaultText) {
        this(defaultText, 0);
    }

    public GBSimpleSummaryProvider(String defaultText, int templateString) {
        this.defaultText = defaultText;
        this.templateString = templateString;
    }

    @Override // androidx.preference.Preference.SummaryProvider
    public CharSequence provideSummary(EditTextPreference preference) {
        if (TextUtils.isEmpty(preference.getText())) {
            return this.defaultText;
        }
        return this.templateString != 0 ? preference.getContext().getString(this.templateString, preference.getText()) : preference.getText();
    }
}
