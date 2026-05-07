package id.icapps.savera.util.dialogs;

import android.R;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.preference.EditTextPreference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class MaterialEditTextPreferenceDialogFragment extends MaterialPreferenceDialogFragment {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MaterialEditTextPreferenceDialogFragment.class);
    private static final String SAVE_STATE_TEXT = "EditTextPreferenceDialogFragment.text";
    private EditText mEditText;
    private CharSequence mText;

    public static MaterialEditTextPreferenceDialogFragment newInstance(String key) {
        MaterialEditTextPreferenceDialogFragment fragment = new MaterialEditTextPreferenceDialogFragment();
        Bundle b = new Bundle(1);
        b.putString("key", key);
        fragment.setArguments(b);
        return fragment;
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment, androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            this.mText = getEditTextPreference().getText();
        } else {
            this.mText = savedInstanceState.getCharSequence(SAVE_STATE_TEXT);
        }
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment, androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(SAVE_STATE_TEXT, this.mText);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onBindDialogView(View view) {
        super.onBindDialogView(view);
        this.mEditText = (EditText) view.findViewById(R.id.edit);
        if (this.mEditText == null) {
            throw new IllegalStateException("Dialog view must contain an EditText with id @android:id/edit");
        }
        this.mEditText.requestFocus();
        this.mEditText.setText(this.mText);
        this.mEditText.setSelection(this.mEditText.getText().length());
        try {
            Method getOnBindEditTextListener = EditTextPreference.class.getDeclaredMethod("getOnBindEditTextListener", new Class[0]);
            getOnBindEditTextListener.setAccessible(true);
            EditTextPreference.OnBindEditTextListener listener = (EditTextPreference.OnBindEditTextListener) getOnBindEditTextListener.invoke(getEditTextPreference(), new Object[0]);
            if (listener != null) {
                listener.onBindEditText(this.mEditText);
            }
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            LOG.error("Error when using reflection to access EditTextPreference.getOnBindEditTextListener()", (Throwable) e);
        }
    }

    private EditTextPreference getEditTextPreference() {
        return (EditTextPreference) getPreference();
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    protected boolean needInputMethod() {
        return true;
    }

    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onDialogClosed(boolean positiveResult) {
        if (positiveResult) {
            String value = this.mEditText.getText().toString();
            EditTextPreference preference = getEditTextPreference();
            if (preference.callChangeListener(value)) {
                preference.setText(value);
            }
        }
    }
}
