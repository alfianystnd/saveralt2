package com.mobeta.android.dslv;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.preference.ListPreference;
import id.icapps.savera.C1661R;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes11.dex */
public class DragSortListPreference extends ListPreference {
    private final HashMap<CharSequence, Boolean> entryChecked;

    public HashMap<CharSequence, Boolean> getEntryChecked() {
        return this.entryChecked;
    }

    public DragSortListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setDialogLayoutResource(C1661R.layout.sort_list_array_dialog_preference);
        this.entryChecked = new HashMap<>();
    }

    public static CharSequence[] decodeValue(String input) {
        if (input == null) {
            return null;
        }
        if (input.equals("")) {
            return new CharSequence[0];
        }
        return input.split(",");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setValueAndEvent(String value) {
        if (callChangeListener(decodeValue(value))) {
            setValue(value);
        }
    }

    @Override // androidx.preference.ListPreference, androidx.preference.Preference
    protected Object onGetDefaultValue(TypedArray typedArray, int index) {
        return typedArray.getTextArray(index);
    }

    @Override // androidx.preference.Preference
    protected void onSetInitialValue(boolean restoreValue, Object rawDefaultValue) {
        CharSequence[] defaultValue;
        String value;
        if (rawDefaultValue == null) {
            defaultValue = new CharSequence[0];
        } else {
            defaultValue = (CharSequence[]) rawDefaultValue;
        }
        List<CharSequence> joined = Arrays.asList(defaultValue);
        String joinedDefaultValue = join(joined);
        if (restoreValue) {
            value = getPersistedString(joinedDefaultValue);
        } else {
            value = joinedDefaultValue;
        }
        setValueAndEvent(value);
    }

    public int getValueIndex(CharSequence item) {
        CharSequence[] entryValues = getEntryValues();
        for (int i = 0; i < entryValues.length; i++) {
            if (entryValues[i].equals(item)) {
                return i;
            }
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public CharSequence[] restoreEntries() {
        ArrayList<CharSequence> orderedList = new ArrayList<>();
        CharSequence[] values = decodeValue(getValue());
        for (CharSequence value : values) {
            orderedList.add(value);
            this.entryChecked.put(value, true);
        }
        for (CharSequence value2 : getEntryValues()) {
            if (!orderedList.contains(value2)) {
                orderedList.add(value2);
                this.entryChecked.put(value2, false);
            }
        }
        return (CharSequence[]) orderedList.toArray(new CharSequence[0]);
    }

    public int getValueTitleIndex(CharSequence item) {
        CharSequence[] entries = getEntries();
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].equals(item)) {
                return i;
            }
        }
        throw new IllegalStateException(((Object) item) + " not found in value title list");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String join(Iterable<?> iterable) {
        if (iterable == null) {
            return "";
        }
        Iterator<?> oIter = iterable.iterator();
        if (!oIter.hasNext()) {
            return "";
        }
        StringBuilder oBuilder = new StringBuilder(String.valueOf(oIter.next()));
        while (oIter.hasNext()) {
            oBuilder.append(",").append(oIter.next());
        }
        return oBuilder.toString();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void persistStringValue(String value) {
        persistString(value);
    }
}
