package id.icapps.savera.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public abstract class AbstractItemAdapter<T> extends ArrayAdapter<T> {
    public static final int SIZE_LARGE = 3;
    public static final int SIZE_MEDIUM = 2;
    public static final int SIZE_SMALL = 1;
    private int backgroundColor;
    private final Context context;
    private boolean horizontalAlignment;
    private final List<T> items;
    private int size;

    protected abstract String getDetails(T t);

    protected abstract int getIcon(T t);

    protected abstract String getName(T t);

    protected abstract Bitmap getPreview(T t);

    public AbstractItemAdapter(Context context) {
        this(context, new ArrayList());
    }

    public AbstractItemAdapter(Context context, List<T> items) {
        super(context, 0, items);
        this.size = 2;
        this.backgroundColor = 0;
        this.context = context;
        this.items = items;
    }

    public void setHorizontalAlignment(boolean horizontalAlignment) {
        this.horizontalAlignment = horizontalAlignment;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        T item = getItem(position);
        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) this.context.getSystemService("layout_inflater");
            if (this.horizontalAlignment) {
                view = inflater.inflate(C1661R.layout.item_with_details_horizontal, parent, false);
            } else {
                switch (this.size) {
                    case 1:
                        view = inflater.inflate(C1661R.layout.item_with_details_small, parent, false);
                        break;
                    default:
                        view = inflater.inflate(C1661R.layout.item_with_details, parent, false);
                        break;
                }
            }
        }
        ImageView iconView = (ImageView) view.findViewById(C1661R.id.item_image);
        TextView nameView = (TextView) view.findViewById(C1661R.id.item_name);
        TextView detailsView = (TextView) view.findViewById(C1661R.id.item_details);
        ImageView previewView = (ImageView) view.findViewById(C1661R.id.item_preview);
        nameView.setText(getName(item));
        detailsView.setText(getDetails(item));
        iconView.setImageResource(getIcon(item));
        iconView.setBackgroundColor(this.backgroundColor);
        previewView.setImageBitmap(getPreview(item));
        return view;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public int getSize() {
        return this.size;
    }

    public List<T> getItems() {
        return this.items;
    }

    public void loadItems() {
    }

    public void setItems(List<T> items, boolean notify) {
        this.items.clear();
        this.items.addAll(items);
        if (notify) {
            notifyDataSetChanged();
        }
    }
}
