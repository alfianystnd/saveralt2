package id.icapps.savera.util.preferences;

import android.R;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import id.icapps.savera.C1661R;

/* loaded from: classes11.dex */
public class MinMaxTextWatcher implements TextWatcher {
    private final boolean allowEmpty;
    private final EditText editText;
    private final int max;
    private final int min;

    public MinMaxTextWatcher(EditText editText, int min, int max) {
        this(editText, min, max, false);
    }

    public MinMaxTextWatcher(EditText editText, int min, int max, boolean allowEmpty) {
        this.editText = editText;
        this.min = min;
        this.max = max;
        this.allowEmpty = allowEmpty;
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
        if (TextUtils.isEmpty(editable.toString()) && this.allowEmpty) {
            this.editText.getRootView().findViewById(R.id.button1).setEnabled(true);
            return;
        }
        try {
            int val = Integer.parseInt(editable.toString());
            this.editText.getRootView().findViewById(R.id.button1).setEnabled(val >= this.min && val <= this.max);
            if (val < this.min) {
                this.editText.setError(this.editText.getContext().getString(C1661R.string.min_val, Integer.valueOf(this.min)));
            } else if (val > this.max) {
                this.editText.setError(this.editText.getContext().getString(C1661R.string.max_val, Integer.valueOf(this.max)));
            } else {
                this.editText.setError(null);
            }
        } catch (NumberFormatException e) {
            this.editText.getRootView().findViewById(R.id.button1).setEnabled(false);
        }
    }
}
