package com.mobeta.android.dslv;

import android.R;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import androidx.preference.DialogPreference;
import androidx.preference.Preference;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mobeta.android.dslv.DragSortListView;
import id.icapps.savera.C1661R;
import id.icapps.savera.util.dialogs.MaterialListPreferenceDialogFragment;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes11.dex */
public class DragSortListPreferenceFragment extends MaterialListPreferenceDialogFragment implements DialogPreference.TargetFragment {
    protected ArrayAdapter<CharSequence> mAdapter;
    protected DragSortListView mListView;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onBindDialogView(View view) {
        super.onBindDialogView(view);
        this.mListView = (DragSortListView) view.findViewById(R.id.list);
        this.mAdapter = new ArrayAdapter<>(this.mListView.getContext(), C1661R.layout.list_item_checkable, C1661R.id.text);
        this.mListView.setAdapter((ListAdapter) this.mAdapter);
        this.mListView.setDropListener(new DragSortListView.DropListener() { // from class: com.mobeta.android.dslv.DragSortListPreferenceFragment.1
            @Override // com.mobeta.android.dslv.DragSortListView.DropListener
            public void drop(int from, int to) {
                CharSequence item = DragSortListPreferenceFragment.this.mAdapter.getItem(from);
                DragSortListPreferenceFragment.this.mAdapter.remove(item);
                DragSortListPreferenceFragment.this.mAdapter.insert(item, to);
                DragSortListPreferenceFragment.this.mListView.moveCheckState(from, to);
            }
        });
        DragSortListPreference dslp = (DragSortListPreference) getPreference();
        CharSequence[] entries = dslp.getEntries();
        CharSequence[] entryValues = dslp.getEntryValues();
        if (entries == null || entryValues == null || entries.length != entryValues.length) {
            throw new IllegalStateException("SortableListPreference requires an entries array and an entryValues array which are both the same length");
        }
        CharSequence[] restoredValues = ((DragSortListPreference) getPreference()).restoreEntries();
        int i = 0;
        for (CharSequence value : restoredValues) {
            int index = dslp.getValueIndex(value);
            if (index >= 0) {
                this.mAdapter.add(entries[index]);
                Boolean checked = dslp.getEntryChecked().get(value);
                if (checked != null && checked.equals(true)) {
                    this.mListView.setItemChecked(i, true);
                }
            }
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.util.dialogs.MaterialListPreferenceDialogFragment, id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onPrepareDialogBuilder(MaterialAlertDialogBuilder builder) {
    }

    @Override // id.icapps.savera.util.dialogs.MaterialListPreferenceDialogFragment, id.icapps.savera.util.dialogs.MaterialPreferenceDialogFragment
    public void onDialogClosed(boolean positiveResult) {
        DragSortListPreference dslp = (DragSortListPreference) getPreference();
        List<CharSequence> values = new ArrayList<>();
        CharSequence[] entryValues = dslp.getEntryValues();
        if (positiveResult && entryValues != null) {
            for (int i = 0; i < entryValues.length; i++) {
                String val = (String) this.mAdapter.getItem(i);
                boolean isChecked = this.mListView.isItemChecked(i);
                if (isChecked) {
                    values.add(entryValues[dslp.getValueTitleIndex(val)]);
                }
            }
            String value = DragSortListPreference.join(values);
            dslp.setValueAndEvent(value);
            dslp.persistStringValue(value);
        }
    }

    @Override // androidx.preference.DialogPreference.TargetFragment
    public Preference findPreference(CharSequence key) {
        return getPreference();
    }
}
