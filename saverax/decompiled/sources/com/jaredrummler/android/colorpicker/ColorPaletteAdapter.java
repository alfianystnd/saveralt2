package com.jaredrummler.android.colorpicker;

import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public class ColorPaletteAdapter extends BaseAdapter {
    int colorShape;
    final int[] colors;
    final OnColorSelectedListener listener;
    int selectedPosition;

    /* loaded from: classes19.dex */
    interface OnColorSelectedListener {
        void onColorSelected(int i);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ColorPaletteAdapter(OnColorSelectedListener listener, int[] colors, int selectedPosition, int colorShape) {
        this.listener = listener;
        this.colors = colors;
        this.selectedPosition = selectedPosition;
        this.colorShape = colorShape;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.colors.length;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return Integer.valueOf(this.colors[position]);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            holder = new ViewHolder(parent.getContext());
            convertView = holder.view;
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.setup(position);
        return convertView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void selectNone() {
        this.selectedPosition = -1;
        notifyDataSetChanged();
    }

    /* loaded from: classes19.dex */
    private final class ViewHolder {
        ColorPanelView colorPanelView;
        ImageView imageView;
        int originalBorderColor;
        View view;

        ViewHolder(Context context) {
            int layoutResId;
            if (ColorPaletteAdapter.this.colorShape == 0) {
                layoutResId = C1545R.layout.cpv_color_item_square;
            } else {
                layoutResId = C1545R.layout.cpv_color_item_circle;
            }
            this.view = View.inflate(context, layoutResId, null);
            this.colorPanelView = (ColorPanelView) this.view.findViewById(C1545R.id.cpv_color_panel_view);
            this.imageView = (ImageView) this.view.findViewById(C1545R.id.cpv_color_image_view);
            this.originalBorderColor = this.colorPanelView.getBorderColor();
            this.view.setTag(this);
        }

        void setup(int position) {
            int color = ColorPaletteAdapter.this.colors[position];
            int alpha = Color.alpha(color);
            this.colorPanelView.setColor(color);
            this.imageView.setImageResource(ColorPaletteAdapter.this.selectedPosition == position ? C1545R.drawable.cpv_preset_checked : 0);
            if (alpha != 255) {
                if (alpha <= 165) {
                    this.colorPanelView.setBorderColor(color | ViewCompat.MEASURED_STATE_MASK);
                    this.imageView.setColorFilter(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.SRC_IN);
                } else {
                    this.colorPanelView.setBorderColor(this.originalBorderColor);
                    this.imageView.setColorFilter(-1, PorterDuff.Mode.SRC_IN);
                }
            } else {
                setColorFilter(position);
            }
            setOnClickListener(position);
        }

        private void setOnClickListener(final int position) {
            this.colorPanelView.setOnClickListener(new View.OnClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPaletteAdapter.ViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (ColorPaletteAdapter.this.selectedPosition != position) {
                        ColorPaletteAdapter.this.selectedPosition = position;
                        ColorPaletteAdapter.this.notifyDataSetChanged();
                    }
                    ColorPaletteAdapter.this.listener.onColorSelected(ColorPaletteAdapter.this.colors[position]);
                }
            });
            this.colorPanelView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.jaredrummler.android.colorpicker.ColorPaletteAdapter.ViewHolder.2
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View v) {
                    ViewHolder.this.colorPanelView.showHint();
                    return true;
                }
            });
        }

        private void setColorFilter(int position) {
            if (position == ColorPaletteAdapter.this.selectedPosition && ColorUtils.calculateLuminance(ColorPaletteAdapter.this.colors[position]) >= 0.65d) {
                this.imageView.setColorFilter(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.SRC_IN);
            } else {
                this.imageView.setColorFilter((ColorFilter) null);
            }
        }
    }
}
