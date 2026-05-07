package com.jaredrummler.android.colorpicker;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.KeyEventDispatcher;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import com.jaredrummler.android.colorpicker.ColorPaletteAdapter;
import com.jaredrummler.android.colorpicker.ColorPickerView;
import java.util.Arrays;
import java.util.Locale;

/* loaded from: classes19.dex */
public class ColorPickerDialog extends DialogFragment implements ColorPickerView.OnColorChangedListener, TextWatcher {
    static final int ALPHA_THRESHOLD = 165;
    private static final String ARG_ALLOW_CUSTOM = "allowCustom";
    private static final String ARG_ALLOW_PRESETS = "allowPresets";
    private static final String ARG_ALPHA = "alpha";
    private static final String ARG_COLOR = "color";
    private static final String ARG_COLOR_SHAPE = "colorShape";
    private static final String ARG_CUSTOM_BUTTON_TEXT = "customButtonText";
    private static final String ARG_DIALOG_TITLE = "dialogTitle";
    private static final String ARG_ID = "id";
    private static final String ARG_PRESETS = "presets";
    private static final String ARG_PRESETS_BUTTON_TEXT = "presetsButtonText";
    private static final String ARG_SELECTED_BUTTON_TEXT = "selectedButtonText";
    private static final String ARG_SHOW_COLOR_SHADES = "showColorShades";
    private static final String ARG_TYPE = "dialogType";
    public static final int[] MATERIAL_COLORS = {-769226, -1499549, -54125, -6543440, -10011977, -12627531, -14575885, -16537100, -16728876, -16738680, -11751600, -7617718, -3285959, -5317, -16121, -26624, -8825528, -10453621, -6381922};
    private static final String TAG = "ColorPickerDialog";
    public static final int TYPE_CUSTOM = 0;
    public static final int TYPE_PRESETS = 1;
    ColorPaletteAdapter adapter;
    int color;
    ColorPickerView colorPicker;
    ColorPickerDialogListener colorPickerDialogListener;
    int colorShape;
    private int customButtonStringRes;
    int dialogId;
    int dialogType;
    private boolean fromEditText;
    EditText hexEditText;
    ColorPanelView newColorPanel;
    private final View.OnTouchListener onPickerTouchListener = new View.OnTouchListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.1
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View v, MotionEvent event) {
            if (v == ColorPickerDialog.this.hexEditText || !ColorPickerDialog.this.hexEditText.hasFocus()) {
                return false;
            }
            ColorPickerDialog.this.hexEditText.clearFocus();
            InputMethodManager imm = (InputMethodManager) ColorPickerDialog.this.getActivity().getSystemService("input_method");
            imm.hideSoftInputFromWindow(ColorPickerDialog.this.hexEditText.getWindowToken(), 0);
            ColorPickerDialog.this.hexEditText.clearFocus();
            return true;
        }
    };
    int[] presets;
    private int presetsButtonStringRes;
    FrameLayout rootView;
    LinearLayout shadesLayout;
    boolean showAlphaSlider;
    boolean showColorShades;
    TextView transparencyPercText;
    SeekBar transparencySeekBar;

    /* loaded from: classes19.dex */
    public @interface DialogType {
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    @Override // androidx.fragment.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        int neutralButtonStringRes;
        this.dialogId = getArguments().getInt("id");
        this.showAlphaSlider = getArguments().getBoolean("alpha");
        this.showColorShades = getArguments().getBoolean(ARG_SHOW_COLOR_SHADES);
        this.colorShape = getArguments().getInt(ARG_COLOR_SHAPE);
        if (savedInstanceState == null) {
            this.color = getArguments().getInt("color");
            this.dialogType = getArguments().getInt(ARG_TYPE);
        } else {
            this.color = savedInstanceState.getInt("color");
            this.dialogType = savedInstanceState.getInt(ARG_TYPE);
        }
        this.rootView = new FrameLayout(requireActivity());
        if (this.dialogType == 0) {
            this.rootView.addView(createPickerView());
        } else if (this.dialogType == 1) {
            this.rootView.addView(createPresetsView());
        }
        int selectedButtonStringRes = getArguments().getInt(ARG_SELECTED_BUTTON_TEXT);
        if (selectedButtonStringRes == 0) {
            selectedButtonStringRes = C1545R.string.cpv_select;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity()).setView(this.rootView).setPositiveButton(selectedButtonStringRes, new DialogInterface.OnClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ColorPickerDialog.this.onColorSelected(ColorPickerDialog.this.color);
            }
        });
        int dialogTitleStringRes = getArguments().getInt(ARG_DIALOG_TITLE);
        if (dialogTitleStringRes != 0) {
            builder.setTitle(dialogTitleStringRes);
        }
        this.presetsButtonStringRes = getArguments().getInt(ARG_PRESETS_BUTTON_TEXT);
        this.customButtonStringRes = getArguments().getInt(ARG_CUSTOM_BUTTON_TEXT);
        if (this.dialogType == 0 && getArguments().getBoolean(ARG_ALLOW_PRESETS)) {
            neutralButtonStringRes = this.presetsButtonStringRes != 0 ? this.presetsButtonStringRes : C1545R.string.cpv_presets;
        } else if (this.dialogType == 1 && getArguments().getBoolean(ARG_ALLOW_CUSTOM)) {
            neutralButtonStringRes = this.customButtonStringRes != 0 ? this.customButtonStringRes : C1545R.string.cpv_custom;
        } else {
            neutralButtonStringRes = 0;
        }
        if (neutralButtonStringRes != 0) {
            builder.setNeutralButton(neutralButtonStringRes, (DialogInterface.OnClickListener) null);
        }
        return builder.create();
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        AlertDialog dialog = (AlertDialog) getDialog();
        dialog.getWindow().clearFlags(131080);
        dialog.getWindow().setSoftInputMode(4);
        Button neutralButton = dialog.getButton(-3);
        if (neutralButton != null) {
            neutralButton.setOnClickListener(new View.OnClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ColorPickerDialog.this.rootView.removeAllViews();
                    switch (ColorPickerDialog.this.dialogType) {
                        case 0:
                            ColorPickerDialog.this.dialogType = 1;
                            ((Button) v).setText(ColorPickerDialog.this.customButtonStringRes != 0 ? ColorPickerDialog.this.customButtonStringRes : C1545R.string.cpv_custom);
                            ColorPickerDialog.this.rootView.addView(ColorPickerDialog.this.createPresetsView());
                            return;
                        case 1:
                            ColorPickerDialog.this.dialogType = 0;
                            ((Button) v).setText(ColorPickerDialog.this.presetsButtonStringRes != 0 ? ColorPickerDialog.this.presetsButtonStringRes : C1545R.string.cpv_presets);
                            ColorPickerDialog.this.rootView.addView(ColorPickerDialog.this.createPickerView());
                            return;
                        default:
                            return;
                    }
                }
            });
        }
    }

    @Override // androidx.fragment.app.DialogFragment, android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        onDialogDismissed();
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle outState) {
        outState.putInt("color", this.color);
        outState.putInt(ARG_TYPE, this.dialogType);
        super.onSaveInstanceState(outState);
    }

    public void setColorPickerDialogListener(ColorPickerDialogListener colorPickerDialogListener) {
        this.colorPickerDialogListener = colorPickerDialogListener;
    }

    View createPickerView() {
        View contentView = View.inflate(getActivity(), C1545R.layout.cpv_dialog_color_picker, null);
        this.colorPicker = (ColorPickerView) contentView.findViewById(C1545R.id.cpv_color_picker_view);
        ColorPanelView oldColorPanel = (ColorPanelView) contentView.findViewById(C1545R.id.cpv_color_panel_old);
        this.newColorPanel = (ColorPanelView) contentView.findViewById(C1545R.id.cpv_color_panel_new);
        ImageView arrowRight = (ImageView) contentView.findViewById(C1545R.id.cpv_arrow_right);
        this.hexEditText = (EditText) contentView.findViewById(C1545R.id.cpv_hex);
        try {
            TypedValue value = new TypedValue();
            TypedArray typedArray = getActivity().obtainStyledAttributes(value.data, new int[]{android.R.attr.textColorPrimary});
            int arrowColor = typedArray.getColor(0, ViewCompat.MEASURED_STATE_MASK);
            typedArray.recycle();
            arrowRight.setColorFilter(arrowColor);
        } catch (Exception e) {
        }
        this.colorPicker.setAlphaSliderVisible(this.showAlphaSlider);
        oldColorPanel.setColor(getArguments().getInt("color"));
        this.colorPicker.setColor(this.color, true);
        this.newColorPanel.setColor(this.color);
        setHex(this.color);
        if (!this.showAlphaSlider) {
            this.hexEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        }
        this.newColorPanel.setOnClickListener(new View.OnClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (ColorPickerDialog.this.newColorPanel.getColor() == ColorPickerDialog.this.color) {
                    ColorPickerDialog.this.onColorSelected(ColorPickerDialog.this.color);
                    ColorPickerDialog.this.dismiss();
                }
            }
        });
        contentView.setOnTouchListener(this.onPickerTouchListener);
        this.colorPicker.setOnColorChangedListener(this);
        this.hexEditText.addTextChangedListener(this);
        this.hexEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.5
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    InputMethodManager imm = (InputMethodManager) ColorPickerDialog.this.getActivity().getSystemService("input_method");
                    imm.showSoftInput(ColorPickerDialog.this.hexEditText, 1);
                }
            }
        });
        return contentView;
    }

    @Override // com.jaredrummler.android.colorpicker.ColorPickerView.OnColorChangedListener
    public void onColorChanged(int newColor) {
        this.color = newColor;
        if (this.newColorPanel != null) {
            this.newColorPanel.setColor(newColor);
        }
        if (!this.fromEditText && this.hexEditText != null) {
            setHex(newColor);
            if (this.hexEditText.hasFocus()) {
                InputMethodManager imm = (InputMethodManager) getActivity().getSystemService("input_method");
                imm.hideSoftInputFromWindow(this.hexEditText.getWindowToken(), 0);
                this.hexEditText.clearFocus();
            }
        }
        this.fromEditText = false;
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable s) {
        int color;
        if (this.hexEditText.isFocused() && (color = parseColorString(s.toString())) != this.colorPicker.getColor()) {
            this.fromEditText = true;
            this.colorPicker.setColor(color, true);
        }
    }

    private void setHex(int color) {
        if (this.showAlphaSlider) {
            this.hexEditText.setText(String.format("%08X", Integer.valueOf(color)));
        } else {
            this.hexEditText.setText(String.format("%06X", Integer.valueOf(16777215 & color)));
        }
    }

    private int parseColorString(String colorString) throws NumberFormatException {
        int g;
        int r;
        int a;
        int b = 0;
        if (colorString.startsWith("#")) {
            colorString = colorString.substring(1);
        }
        if (colorString.length() == 0) {
            r = 0;
            a = 255;
            g = 0;
        } else {
            int r2 = colorString.length();
            if (r2 <= 2) {
                a = 255;
                r = 0;
                b = Integer.parseInt(colorString, 16);
                g = 0;
            } else {
                int r3 = colorString.length();
                if (r3 == 3) {
                    int r4 = Integer.parseInt(colorString.substring(0, 1), 16);
                    int g2 = Integer.parseInt(colorString.substring(1, 2), 16);
                    b = Integer.parseInt(colorString.substring(2, 3), 16);
                    g = g2;
                    a = 255;
                    r = r4;
                } else {
                    int a2 = colorString.length();
                    if (a2 == 4) {
                        a = 255;
                        int r5 = Integer.parseInt(colorString.substring(0, 2), 16);
                        r = 0;
                        b = Integer.parseInt(colorString.substring(2, 4), 16);
                        g = r5;
                    } else {
                        int r6 = colorString.length();
                        if (r6 == 5) {
                            int r7 = Integer.parseInt(colorString.substring(0, 1), 16);
                            int g3 = Integer.parseInt(colorString.substring(1, 3), 16);
                            b = Integer.parseInt(colorString.substring(3, 5), 16);
                            a = 255;
                            r = r7;
                            g = g3;
                        } else {
                            int a3 = colorString.length();
                            if (a3 == 6) {
                                a = 255;
                                r = Integer.parseInt(colorString.substring(0, 2), 16);
                                g = Integer.parseInt(colorString.substring(2, 4), 16);
                                b = Integer.parseInt(colorString.substring(4, 6), 16);
                            } else {
                                int r8 = colorString.length();
                                if (r8 == 7) {
                                    int a4 = Integer.parseInt(colorString.substring(0, 1), 16);
                                    int r9 = Integer.parseInt(colorString.substring(1, 3), 16);
                                    g = Integer.parseInt(colorString.substring(3, 5), 16);
                                    b = Integer.parseInt(colorString.substring(5, 7), 16);
                                    a = a4;
                                    r = r9;
                                } else {
                                    int a5 = colorString.length();
                                    if (a5 == 8) {
                                        int a6 = Integer.parseInt(colorString.substring(0, 2), 16);
                                        int r10 = Integer.parseInt(colorString.substring(2, 4), 16);
                                        int g4 = Integer.parseInt(colorString.substring(4, 6), 16);
                                        b = Integer.parseInt(colorString.substring(6, 8), 16);
                                        a = a6;
                                        r = r10;
                                        g = g4;
                                    } else {
                                        b = -1;
                                        g = -1;
                                        r = -1;
                                        a = -1;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return Color.argb(a, r, g, b);
    }

    View createPresetsView() {
        View contentView = View.inflate(getActivity(), C1545R.layout.cpv_dialog_presets, null);
        this.shadesLayout = (LinearLayout) contentView.findViewById(C1545R.id.shades_layout);
        this.transparencySeekBar = (SeekBar) contentView.findViewById(C1545R.id.transparency_seekbar);
        this.transparencyPercText = (TextView) contentView.findViewById(C1545R.id.transparency_text);
        GridView gridView = (GridView) contentView.findViewById(C1545R.id.gridView);
        loadPresets();
        if (this.showColorShades) {
            createColorShades(this.color);
        } else {
            this.shadesLayout.setVisibility(8);
            contentView.findViewById(C1545R.id.shades_divider).setVisibility(8);
        }
        this.adapter = new ColorPaletteAdapter(new ColorPaletteAdapter.OnColorSelectedListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.6
            @Override // com.jaredrummler.android.colorpicker.ColorPaletteAdapter.OnColorSelectedListener
            public void onColorSelected(int newColor) {
                if (ColorPickerDialog.this.color == newColor) {
                    ColorPickerDialog.this.onColorSelected(ColorPickerDialog.this.color);
                    ColorPickerDialog.this.dismiss();
                } else {
                    ColorPickerDialog.this.color = newColor;
                    if (ColorPickerDialog.this.showColorShades) {
                        ColorPickerDialog.this.createColorShades(ColorPickerDialog.this.color);
                    }
                }
            }
        }, this.presets, getSelectedItemPosition(), this.colorShape);
        gridView.setAdapter((ListAdapter) this.adapter);
        if (this.showAlphaSlider) {
            setupTransparency();
        } else {
            contentView.findViewById(C1545R.id.transparency_layout).setVisibility(8);
            contentView.findViewById(C1545R.id.transparency_title).setVisibility(8);
        }
        return contentView;
    }

    private void loadPresets() {
        int alpha = Color.alpha(this.color);
        this.presets = getArguments().getIntArray(ARG_PRESETS);
        if (this.presets == null) {
            this.presets = MATERIAL_COLORS;
        }
        boolean isMaterialColors = this.presets == MATERIAL_COLORS;
        this.presets = Arrays.copyOf(this.presets, this.presets.length);
        if (alpha != 255) {
            for (int i = 0; i < this.presets.length; i++) {
                int color = this.presets[i];
                int red = Color.red(color);
                int green = Color.green(color);
                int blue = Color.blue(color);
                this.presets[i] = Color.argb(alpha, red, green, blue);
            }
        }
        this.presets = unshiftIfNotExists(this.presets, this.color);
        int initialColor = getArguments().getInt("color");
        if (initialColor != this.color) {
            this.presets = unshiftIfNotExists(this.presets, initialColor);
        }
        if (isMaterialColors && this.presets.length == 19) {
            this.presets = pushIfNotExists(this.presets, Color.argb(alpha, 0, 0, 0));
        }
    }

    void createColorShades(int color) {
        int layoutResId;
        int[] colorShades = getColorShades(color);
        if (this.shadesLayout.getChildCount() != 0) {
            for (int i = 0; i < this.shadesLayout.getChildCount(); i++) {
                FrameLayout layout = (FrameLayout) this.shadesLayout.getChildAt(i);
                ColorPanelView cpv = (ColorPanelView) layout.findViewById(C1545R.id.cpv_color_panel_view);
                ImageView iv = (ImageView) layout.findViewById(C1545R.id.cpv_color_image_view);
                cpv.setColor(colorShades[i]);
                cpv.setTag(false);
                iv.setImageDrawable(null);
            }
            return;
        }
        int horizontalPadding = getResources().getDimensionPixelSize(C1545R.dimen.cpv_item_horizontal_padding);
        for (final int colorShade : colorShades) {
            if (this.colorShape == 0) {
                layoutResId = C1545R.layout.cpv_color_item_square;
            } else {
                layoutResId = C1545R.layout.cpv_color_item_circle;
            }
            View view = View.inflate(getActivity(), layoutResId, null);
            final ColorPanelView colorPanelView = (ColorPanelView) view.findViewById(C1545R.id.cpv_color_panel_view);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) colorPanelView.getLayoutParams();
            params.rightMargin = horizontalPadding;
            params.leftMargin = horizontalPadding;
            colorPanelView.setLayoutParams(params);
            colorPanelView.setColor(colorShade);
            this.shadesLayout.addView(view);
            colorPanelView.post(new Runnable() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.7
                @Override // java.lang.Runnable
                public void run() {
                    colorPanelView.setColor(colorShade);
                }
            });
            colorPanelView.setOnClickListener(new View.OnClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.8
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if ((v.getTag() instanceof Boolean) && ((Boolean) v.getTag()).booleanValue()) {
                        ColorPickerDialog.this.onColorSelected(ColorPickerDialog.this.color);
                        ColorPickerDialog.this.dismiss();
                        return;
                    }
                    ColorPickerDialog.this.color = colorPanelView.getColor();
                    ColorPickerDialog.this.adapter.selectNone();
                    for (int i2 = 0; i2 < ColorPickerDialog.this.shadesLayout.getChildCount(); i2++) {
                        FrameLayout layout2 = (FrameLayout) ColorPickerDialog.this.shadesLayout.getChildAt(i2);
                        ColorPanelView cpv2 = (ColorPanelView) layout2.findViewById(C1545R.id.cpv_color_panel_view);
                        ImageView iv2 = (ImageView) layout2.findViewById(C1545R.id.cpv_color_image_view);
                        boolean z = false;
                        iv2.setImageResource(cpv2 == v ? C1545R.drawable.cpv_preset_checked : 0);
                        if ((cpv2 == v && ColorUtils.calculateLuminance(cpv2.getColor()) >= 0.65d) || Color.alpha(cpv2.getColor()) <= ColorPickerDialog.ALPHA_THRESHOLD) {
                            iv2.setColorFilter(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.SRC_IN);
                        } else {
                            iv2.setColorFilter((ColorFilter) null);
                        }
                        if (cpv2 == v) {
                            z = true;
                        }
                        cpv2.setTag(Boolean.valueOf(z));
                    }
                }
            });
            colorPanelView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.9
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View v) {
                    colorPanelView.showHint();
                    return true;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onColorSelected(int color) {
        if (this.colorPickerDialogListener != null) {
            Log.w(TAG, "Using deprecated listener which may be remove in future releases");
            this.colorPickerDialogListener.onColorSelected(this.dialogId, color);
        } else {
            KeyEventDispatcher.Component activity = getActivity();
            if (activity instanceof ColorPickerDialogListener) {
                ((ColorPickerDialogListener) activity).onColorSelected(this.dialogId, color);
                return;
            }
            throw new IllegalStateException("The activity must implement ColorPickerDialogListener");
        }
    }

    private void onDialogDismissed() {
        if (this.colorPickerDialogListener != null) {
            Log.w(TAG, "Using deprecated listener which may be remove in future releases");
            this.colorPickerDialogListener.onDialogDismissed(this.dialogId);
        } else {
            KeyEventDispatcher.Component activity = getActivity();
            if (activity instanceof ColorPickerDialogListener) {
                ((ColorPickerDialogListener) activity).onDialogDismissed(this.dialogId);
            }
        }
    }

    private int shadeColor(int color, double percent) {
        String hex = String.format("#%06X", Integer.valueOf(color & 16777215));
        long f = Long.parseLong(hex.substring(1), 16);
        double t = percent < 0.0d ? 0.0d : 255.0d;
        double p = percent < 0.0d ? (-1.0d) * percent : percent;
        long R = f >> 16;
        long G = (f >> 8) & 255;
        long B = 255 & f;
        int alpha = Color.alpha(color);
        int red = (int) (Math.round((t - R) * p) + R);
        int green = (int) (Math.round((t - G) * p) + G);
        int blue = (int) (Math.round((t - B) * p) + B);
        return Color.argb(alpha, red, green, blue);
    }

    private int[] getColorShades(int color) {
        return new int[]{shadeColor(color, 0.9d), shadeColor(color, 0.7d), shadeColor(color, 0.5d), shadeColor(color, 0.333d), shadeColor(color, 0.166d), shadeColor(color, -0.125d), shadeColor(color, -0.25d), shadeColor(color, -0.375d), shadeColor(color, -0.5d), shadeColor(color, -0.675d), shadeColor(color, -0.7d), shadeColor(color, -0.775d)};
    }

    private void setupTransparency() {
        int progress = 255 - Color.alpha(this.color);
        this.transparencySeekBar.setMax(255);
        this.transparencySeekBar.setProgress(progress);
        int percentage = (int) ((progress * 100.0d) / 255.0d);
        this.transparencyPercText.setText(String.format(Locale.ENGLISH, "%d%%", Integer.valueOf(percentage)));
        this.transparencySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.jaredrummler.android.colorpicker.ColorPickerDialog.10
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress2, boolean fromUser) {
                int percentage2 = (int) ((progress2 * 100.0d) / 255.0d);
                ColorPickerDialog.this.transparencyPercText.setText(String.format(Locale.ENGLISH, "%d%%", Integer.valueOf(percentage2)));
                int alpha = 255 - progress2;
                for (int i = 0; i < ColorPickerDialog.this.adapter.colors.length; i++) {
                    int color = ColorPickerDialog.this.adapter.colors[i];
                    int red = Color.red(color);
                    int green = Color.green(color);
                    int blue = Color.blue(color);
                    ColorPickerDialog.this.adapter.colors[i] = Color.argb(alpha, red, green, blue);
                }
                ColorPickerDialog.this.adapter.notifyDataSetChanged();
                for (int i2 = 0; i2 < ColorPickerDialog.this.shadesLayout.getChildCount(); i2++) {
                    FrameLayout layout = (FrameLayout) ColorPickerDialog.this.shadesLayout.getChildAt(i2);
                    ColorPanelView cpv = (ColorPanelView) layout.findViewById(C1545R.id.cpv_color_panel_view);
                    ImageView iv = (ImageView) layout.findViewById(C1545R.id.cpv_color_image_view);
                    if (layout.getTag() == null) {
                        layout.setTag(Integer.valueOf(cpv.getBorderColor()));
                    }
                    int color2 = cpv.getColor();
                    int color3 = Color.argb(alpha, Color.red(color2), Color.green(color2), Color.blue(color2));
                    if (alpha <= ColorPickerDialog.ALPHA_THRESHOLD) {
                        cpv.setBorderColor(color3 | ViewCompat.MEASURED_STATE_MASK);
                    } else {
                        cpv.setBorderColor(((Integer) layout.getTag()).intValue());
                    }
                    if (cpv.getTag() != null && ((Boolean) cpv.getTag()).booleanValue()) {
                        if (alpha <= ColorPickerDialog.ALPHA_THRESHOLD) {
                            iv.setColorFilter(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.SRC_IN);
                        } else if (ColorUtils.calculateLuminance(color3) >= 0.65d) {
                            iv.setColorFilter(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.SRC_IN);
                        } else {
                            iv.setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                        }
                    }
                    cpv.setColor(color3);
                }
                int red2 = Color.red(ColorPickerDialog.this.color);
                int green2 = Color.green(ColorPickerDialog.this.color);
                int blue2 = Color.blue(ColorPickerDialog.this.color);
                ColorPickerDialog.this.color = Color.argb(alpha, red2, green2, blue2);
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private int[] unshiftIfNotExists(int[] array, int value) {
        boolean present = false;
        int length = array.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            int i2 = array[i];
            if (i2 != value) {
                i++;
            } else {
                present = true;
                break;
            }
        }
        if (!present) {
            int[] newArray = new int[array.length + 1];
            newArray[0] = value;
            System.arraycopy(array, 0, newArray, 1, newArray.length - 1);
            return newArray;
        }
        return array;
    }

    private int[] pushIfNotExists(int[] array, int value) {
        boolean present = false;
        int length = array.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            int i2 = array[i];
            if (i2 != value) {
                i++;
            } else {
                present = true;
                break;
            }
        }
        if (!present) {
            int[] newArray = new int[array.length + 1];
            newArray[newArray.length - 1] = value;
            System.arraycopy(array, 0, newArray, 0, newArray.length - 1);
            return newArray;
        }
        return array;
    }

    private int getSelectedItemPosition() {
        for (int i = 0; i < this.presets.length; i++) {
            if (this.presets[i] == this.color) {
                return i;
            }
        }
        return -1;
    }

    /* loaded from: classes19.dex */
    public static final class Builder {
        ColorPickerDialogListener colorPickerDialogListener;
        int dialogTitle = C1545R.string.cpv_default_title;
        int presetsButtonText = C1545R.string.cpv_presets;
        int customButtonText = C1545R.string.cpv_custom;
        int selectedButtonText = C1545R.string.cpv_select;
        int dialogType = 1;
        int[] presets = ColorPickerDialog.MATERIAL_COLORS;
        int color = ViewCompat.MEASURED_STATE_MASK;
        int dialogId = 0;
        boolean showAlphaSlider = false;
        boolean allowPresets = true;
        boolean allowCustom = true;
        boolean showColorShades = true;
        int colorShape = 1;

        Builder() {
        }

        public Builder setDialogTitle(int dialogTitle) {
            this.dialogTitle = dialogTitle;
            return this;
        }

        public Builder setSelectedButtonText(int selectedButtonText) {
            this.selectedButtonText = selectedButtonText;
            return this;
        }

        public Builder setPresetsButtonText(int presetsButtonText) {
            this.presetsButtonText = presetsButtonText;
            return this;
        }

        public Builder setCustomButtonText(int customButtonText) {
            this.customButtonText = customButtonText;
            return this;
        }

        public Builder setDialogType(int dialogType) {
            this.dialogType = dialogType;
            return this;
        }

        public Builder setPresets(int[] presets) {
            this.presets = presets;
            return this;
        }

        public Builder setColor(int color) {
            this.color = color;
            return this;
        }

        public Builder setDialogId(int dialogId) {
            this.dialogId = dialogId;
            return this;
        }

        public Builder setShowAlphaSlider(boolean showAlphaSlider) {
            this.showAlphaSlider = showAlphaSlider;
            return this;
        }

        public Builder setAllowPresets(boolean allowPresets) {
            this.allowPresets = allowPresets;
            return this;
        }

        public Builder setAllowCustom(boolean allowCustom) {
            this.allowCustom = allowCustom;
            return this;
        }

        public Builder setShowColorShades(boolean showColorShades) {
            this.showColorShades = showColorShades;
            return this;
        }

        public Builder setColorShape(int colorShape) {
            this.colorShape = colorShape;
            return this;
        }

        public ColorPickerDialog create() {
            ColorPickerDialog dialog = new ColorPickerDialog();
            Bundle args = new Bundle();
            args.putInt("id", this.dialogId);
            args.putInt(ColorPickerDialog.ARG_TYPE, this.dialogType);
            args.putInt("color", this.color);
            args.putIntArray(ColorPickerDialog.ARG_PRESETS, this.presets);
            args.putBoolean("alpha", this.showAlphaSlider);
            args.putBoolean(ColorPickerDialog.ARG_ALLOW_CUSTOM, this.allowCustom);
            args.putBoolean(ColorPickerDialog.ARG_ALLOW_PRESETS, this.allowPresets);
            args.putInt(ColorPickerDialog.ARG_DIALOG_TITLE, this.dialogTitle);
            args.putBoolean(ColorPickerDialog.ARG_SHOW_COLOR_SHADES, this.showColorShades);
            args.putInt(ColorPickerDialog.ARG_COLOR_SHAPE, this.colorShape);
            args.putInt(ColorPickerDialog.ARG_PRESETS_BUTTON_TEXT, this.presetsButtonText);
            args.putInt(ColorPickerDialog.ARG_CUSTOM_BUTTON_TEXT, this.customButtonText);
            args.putInt(ColorPickerDialog.ARG_SELECTED_BUTTON_TEXT, this.selectedButtonText);
            dialog.setArguments(args);
            return dialog;
        }

        public void show(FragmentActivity activity) {
            create().show(activity.getSupportFragmentManager(), "color-picker-dialog");
        }
    }
}
