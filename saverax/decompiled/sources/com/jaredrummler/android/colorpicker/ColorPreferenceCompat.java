package com.jaredrummler.android.colorpicker;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

/* loaded from: classes19.dex */
public class ColorPreferenceCompat extends Preference implements ColorPickerDialogListener {
    private static final int SIZE_LARGE = 1;
    private static final int SIZE_NORMAL = 0;
    private boolean allowCustom;
    private boolean allowPresets;
    private int color;
    private int colorShape;
    private int dialogTitle;
    private int dialogType;
    private OnShowDialogListener onShowDialogListener;
    private int[] presets;
    private int previewSize;
    private boolean showAlphaSlider;
    private boolean showColorShades;
    private boolean showDialog;

    /* loaded from: classes19.dex */
    public interface OnShowDialogListener {
        void onShowColorPickerDialog(String str, int i);
    }

    public ColorPreferenceCompat(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.color = ViewCompat.MEASURED_STATE_MASK;
        init(attrs);
    }

    public ColorPreferenceCompat(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.color = ViewCompat.MEASURED_STATE_MASK;
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        setPersistent(true);
        TypedArray a = getContext().obtainStyledAttributes(attrs, C1545R.styleable.ColorPreference);
        this.showDialog = a.getBoolean(C1545R.styleable.ColorPreference_cpv_showDialog, true);
        this.dialogType = a.getInt(C1545R.styleable.ColorPreference_cpv_dialogType, 1);
        this.colorShape = a.getInt(C1545R.styleable.ColorPreference_cpv_colorShape, 1);
        this.allowPresets = a.getBoolean(C1545R.styleable.ColorPreference_cpv_allowPresets, true);
        this.allowCustom = a.getBoolean(C1545R.styleable.ColorPreference_cpv_allowCustom, true);
        this.showAlphaSlider = a.getBoolean(C1545R.styleable.ColorPreference_cpv_showAlphaSlider, false);
        this.showColorShades = a.getBoolean(C1545R.styleable.ColorPreference_cpv_showColorShades, true);
        this.previewSize = a.getInt(C1545R.styleable.ColorPreference_cpv_previewSize, 0);
        int presetsResId = a.getResourceId(C1545R.styleable.ColorPreference_cpv_colorPresets, 0);
        this.dialogTitle = a.getResourceId(C1545R.styleable.ColorPreference_cpv_dialogTitle, C1545R.string.cpv_default_title);
        if (presetsResId != 0) {
            this.presets = getContext().getResources().getIntArray(presetsResId);
        } else {
            this.presets = ColorPickerDialog.MATERIAL_COLORS;
        }
        if (this.colorShape == 1) {
            setWidgetLayoutResource(this.previewSize == 1 ? C1545R.layout.cpv_preference_circle_large : C1545R.layout.cpv_preference_circle);
        } else {
            setWidgetLayoutResource(this.previewSize == 1 ? C1545R.layout.cpv_preference_square_large : C1545R.layout.cpv_preference_square);
        }
        a.recycle();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.preference.Preference
    public void onClick() {
        super.onClick();
        if (this.onShowDialogListener != null) {
            this.onShowDialogListener.onShowColorPickerDialog((String) getTitle(), this.color);
        } else if (this.showDialog) {
            ColorPickerDialog dialog = ColorPickerDialog.newBuilder().setDialogType(this.dialogType).setDialogTitle(this.dialogTitle).setColorShape(this.colorShape).setPresets(this.presets).setAllowPresets(this.allowPresets).setAllowCustom(this.allowCustom).setShowAlphaSlider(this.showAlphaSlider).setShowColorShades(this.showColorShades).setColor(this.color).create();
            dialog.setColorPickerDialogListener(this);
            getActivity().getSupportFragmentManager().beginTransaction().add(dialog, getFragmentTag()).commitAllowingStateLoss();
        }
    }

    public FragmentActivity getActivity() {
        Context context = getContext();
        if (context instanceof FragmentActivity) {
            return (FragmentActivity) context;
        }
        if (context instanceof ContextWrapper) {
            Context baseContext = ((ContextWrapper) context).getBaseContext();
            if (baseContext instanceof FragmentActivity) {
                return (FragmentActivity) baseContext;
            }
        }
        throw new IllegalStateException("Error getting activity from context");
    }

    @Override // androidx.preference.Preference
    public void onAttached() {
        ColorPickerDialog fragment;
        super.onAttached();
        if (this.showDialog && (fragment = (ColorPickerDialog) getActivity().getSupportFragmentManager().findFragmentByTag(getFragmentTag())) != null) {
            fragment.setColorPickerDialogListener(this);
        }
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        ColorPanelView preview = (ColorPanelView) holder.itemView.findViewById(C1545R.id.cpv_preference_preview_color_panel);
        if (preview != null) {
            preview.setColor(this.color);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.preference.Preference
    public void onSetInitialValue(Object defaultValue) {
        super.onSetInitialValue(defaultValue);
        if (defaultValue instanceof Integer) {
            this.color = ((Integer) defaultValue).intValue();
            persistInt(this.color);
        } else {
            this.color = getPersistedInt(ViewCompat.MEASURED_STATE_MASK);
        }
    }

    @Override // androidx.preference.Preference
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return Integer.valueOf(a.getInteger(index, ViewCompat.MEASURED_STATE_MASK));
    }

    @Override // com.jaredrummler.android.colorpicker.ColorPickerDialogListener
    public void onColorSelected(int dialogId, int color) {
        saveValue(color);
    }

    @Override // com.jaredrummler.android.colorpicker.ColorPickerDialogListener
    public void onDialogDismissed(int dialogId) {
    }

    public void saveValue(int color) {
        this.color = color;
        persistInt(this.color);
        notifyChanged();
        callChangeListener(Integer.valueOf(color));
    }

    public int[] getPresets() {
        return this.presets;
    }

    public void setPresets(int[] presets) {
        this.presets = presets;
    }

    public void setOnShowDialogListener(OnShowDialogListener listener) {
        this.onShowDialogListener = listener;
    }

    public String getFragmentTag() {
        return "color_" + getKey();
    }
}
