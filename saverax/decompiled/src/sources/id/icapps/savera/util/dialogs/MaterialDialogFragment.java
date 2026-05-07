package id.icapps.savera.util.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/* loaded from: classes4.dex */
public class MaterialDialogFragment extends DialogFragment {
    View theDialogView;

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireActivity());
        this.theDialogView = onCreateView(getLayoutInflater(), null, savedInstanceState);
        builder.setView(this.theDialogView);
        return builder.create();
    }

    @Override // androidx.fragment.app.Fragment
    public View getView() {
        return this.theDialogView;
    }
}
