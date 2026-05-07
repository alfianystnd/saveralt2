package id.icapps.savera.capabilities.password;

import android.R;
import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class PasswordCapabilityImpl {
    public static final String PREF_PASSWORD = "pref_password";
    public static final String PREF_PASSWORD_ENABLED = "pref_password_enabled";

    /* loaded from: classes17.dex */
    public enum Mode {
        NONE,
        NUMBERS_4_DIGITS_0_TO_9,
        NUMBERS_4_DIGITS_1_TO_4,
        NUMBERS_6
    }

    public void registerPreferences(Context context, final Mode mode, DeviceSpecificSettingsHandler handler) {
        final EditTextPreference password;
        if (mode == Mode.NONE || (password = (EditTextPreference) handler.findPreference(PREF_PASSWORD)) == null) {
            return;
        }
        handler.addPreferenceHandlerFor(PREF_PASSWORD);
        handler.addPreferenceHandlerFor(PREF_PASSWORD_ENABLED);
        switch (mode.ordinal()) {
            case 1:
                password.setSummary(C1661R.string.prefs_password_4_digits_0_to_9_summary);
                break;
            case 2:
                password.setSummary(C1661R.string.prefs_password_4_digits_1_to_4_summary);
                break;
            case 3:
                password.setSummary(C1661R.string.prefs_password_6_digits_0_to_9_summary);
                break;
        }
        password.setOnBindEditTextListener(new EditTextPreference.OnBindEditTextListener() { // from class: id.icapps.savera.capabilities.password.PasswordCapabilityImpl.1
            @Override // androidx.preference.EditTextPreference.OnBindEditTextListener
            public void onBindEditText(EditText editText) {
                int expectedLength;
                List<InputFilter> inputFilters = new ArrayList<>();
                switch (mode.ordinal()) {
                    case 1:
                        password.setSummary(C1661R.string.prefs_password_4_digits_0_to_9_summary);
                        editText.setInputType(18);
                        expectedLength = 4;
                        break;
                    case 2:
                        password.setSummary(C1661R.string.prefs_password_4_digits_1_to_4_summary);
                        editText.setInputType(18);
                        expectedLength = 4;
                        inputFilters.add(new InputFilter_Digits_1to4());
                        break;
                    case 3:
                        password.setSummary(C1661R.string.prefs_password_6_digits_0_to_9_summary);
                        editText.setInputType(18);
                        expectedLength = 6;
                        break;
                    default:
                        editText.setInputType(129);
                        expectedLength = -1;
                        break;
                }
                if (expectedLength != -1) {
                    inputFilters.add(new InputFilter.LengthFilter(expectedLength));
                }
                editText.setSelection(editText.getText().length());
                editText.setFilters((InputFilter[]) inputFilters.toArray(new InputFilter[0]));
                editText.addTextChangedListener(new ExpectedLengthTextWatcher(editText, expectedLength));
            }
        });
    }

    /* loaded from: classes17.dex */
    private static class InputFilter_Digits_1to4 implements InputFilter {
        private InputFilter_Digits_1to4() {
        }

        @Override // android.text.InputFilter
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            for (int i = start; i < end; i++) {
                if (!Character.isDigit(source.charAt(i)) || source.charAt(i) < '1' || source.charAt(i) > '4') {
                    return "";
                }
            }
            return null;
        }
    }

    /* loaded from: classes17.dex */
    private static class ExpectedLengthTextWatcher implements TextWatcher {
        private final EditText editText;
        private final int expectedLength;

        private ExpectedLengthTextWatcher(EditText editText, int expectedLength) {
            this.editText = editText;
            this.expectedLength = expectedLength;
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            this.editText.getRootView().findViewById(R.id.button1).setEnabled(this.expectedLength == -1 || editable.length() == this.expectedLength);
        }
    }
}
