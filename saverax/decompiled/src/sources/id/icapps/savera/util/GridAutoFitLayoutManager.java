package id.icapps.savera.util;

import android.content.Context;
import android.util.TypedValue;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/* loaded from: classes3.dex */
public class GridAutoFitLayoutManager extends GridLayoutManager {
    private static final int sColumnWidth = 200;
    private int mColumnWidth;
    private boolean mColumnWidthChanged;
    private int mWidth;
    private boolean mWidthChanged;

    public GridAutoFitLayoutManager(Context context, int columnWidth) {
        super(context, 1);
        this.mColumnWidthChanged = true;
        this.mWidthChanged = true;
        setColumnWidth(checkedColumnWidth(context, columnWidth));
    }

    public GridAutoFitLayoutManager(Context context, int columnWidth, int orientation, boolean reverseLayout) {
        super(context, 1, orientation, reverseLayout);
        this.mColumnWidthChanged = true;
        this.mWidthChanged = true;
        setColumnWidth(checkedColumnWidth(context, columnWidth));
    }

    private int checkedColumnWidth(Context context, int columnWidth) {
        if (columnWidth <= 0) {
            return (int) TypedValue.applyDimension(1, 200.0f, context.getResources().getDisplayMetrics());
        }
        return (int) TypedValue.applyDimension(1, columnWidth, context.getResources().getDisplayMetrics());
    }

    private void setColumnWidth(int newColumnWidth) {
        if (newColumnWidth > 0 && newColumnWidth != this.mColumnWidth) {
            this.mColumnWidth = newColumnWidth;
            this.mColumnWidthChanged = true;
        }
    }

    @Override // androidx.recyclerview.widget.GridLayoutManager, androidx.recyclerview.widget.LinearLayoutManager, androidx.recyclerview.widget.RecyclerView.LayoutManager
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        int totalSpace;
        int width = getWidth();
        int height = getHeight();
        if (width != this.mWidth) {
            this.mWidthChanged = true;
            this.mWidth = width;
        }
        if ((this.mColumnWidthChanged && this.mColumnWidth > 0 && width > 0 && height > 0) || this.mWidthChanged) {
            if (getOrientation() == 1) {
                totalSpace = (width - getPaddingRight()) - getPaddingLeft();
            } else {
                int totalSpace2 = getPaddingTop();
                totalSpace = (height - totalSpace2) - getPaddingBottom();
            }
            int spanCount = Math.max(1, totalSpace / this.mColumnWidth);
            setSpanCount(spanCount);
            this.mColumnWidthChanged = false;
            this.mWidthChanged = false;
        }
        super.onLayoutChildren(recycler, state);
    }
}
