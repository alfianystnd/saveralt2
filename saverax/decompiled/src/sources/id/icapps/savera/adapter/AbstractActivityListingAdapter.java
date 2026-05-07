package id.icapps.savera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.R;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

/* loaded from: classes17.dex */
public abstract class AbstractActivityListingAdapter<T> extends RecyclerView.Adapter<AbstractActivityListingViewHolder<T>> {
    private final Context context;
    private OnItemClickListener onItemLongClickListener;
    private OnItemClickListener onItemSingleClickListener;
    private final BitSet selectedItems = new BitSet();
    private final List<T> items = new ArrayList();

    /* loaded from: classes17.dex */
    public interface OnItemClickListener {
        void onClick(int i);
    }

    public AbstractActivityListingAdapter(Context context) {
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener onItemSingleClickListener) {
        this.onItemSingleClickListener = onItemSingleClickListener;
    }

    public void setOnItemLongClickListener(OnItemClickListener onItemLongClickListener) {
        this.onItemLongClickListener = onItemLongClickListener;
    }

    public Context getContext() {
        return this.context;
    }

    public BitSet getSelectedItems() {
        return this.selectedItems;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.items.size();
    }

    public T getItem(int position) {
        return this.items.get(position);
    }

    public int getPosition(T item) {
        return this.items.indexOf(item);
    }

    public boolean isSelected(int position) {
        return this.selectedItems.get(position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        if (position == 0) {
            return 0;
        }
        return position == getItemCount() - 1 ? 1 : 2;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AbstractActivityListingViewHolder<T> onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case 1:
                return new EmptyViewHolder(LayoutInflater.from(getContext()).inflate(R.layout.activity_list_item, parent, false));
            default:
                throw new IllegalArgumentException("Unknown view type " + viewType);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(AbstractActivityListingViewHolder<T> holder, final int position) {
        holder.fill(position, getItem(position), isSelected(position));
        if (position > 0 && position < getItemCount() - 1) {
            if (this.onItemSingleClickListener != null) {
                holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AbstractActivityListingAdapter$$ExternalSyntheticLambda0
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        AbstractActivityListingAdapter.this.m642x1f7fb9de(position, view);
                    }
                });
            }
            if (this.onItemLongClickListener != null) {
                holder.itemView.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.AbstractActivityListingAdapter$$ExternalSyntheticLambda1
                    @Override // android.view.View.OnLongClickListener
                    public final boolean onLongClick(View view) {
                        return AbstractActivityListingAdapter.this.m643x4513c2df(position, view);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$0$id-icapps-savera-adapter-AbstractActivityListingAdapter, reason: not valid java name */
    public /* synthetic */ void m642x1f7fb9de(int position, View v) {
        this.onItemSingleClickListener.onClick(position);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$id-icapps-savera-adapter-AbstractActivityListingAdapter, reason: not valid java name */
    public /* synthetic */ boolean m643x4513c2df(int position, View v) {
        this.onItemLongClickListener.onClick(position);
        return true;
    }

    public List<T> getItems() {
        return this.items;
    }

    public void loadItems() {
    }

    public void setItems(List<T> items, boolean notify) {
        this.items.clear();
        this.items.addAll(items);
        this.selectedItems.clear();
        if (notify) {
            notifyDataSetChanged();
        }
    }

    public void setActivityKindFilter(int activityKind) {
    }

    public void setDateFromFilter(long date) {
    }

    public void setDateToFilter(long date) {
    }

    public void setNameContainsFilter(String name) {
    }

    public void setItemsFilter(List<Long> items) {
    }

    public void setDeviceFilter(long device) {
    }

    /* loaded from: classes17.dex */
    public static abstract class AbstractActivityListingViewHolder<T> extends RecyclerView.ViewHolder {
        public abstract void fill(int i, T t, boolean z);

        public AbstractActivityListingViewHolder(View itemView) {
            super(itemView);
        }
    }

    /* loaded from: classes17.dex */
    public class EmptyViewHolder extends AbstractActivityListingViewHolder<T> {
        final View rootView;

        public EmptyViewHolder(View itemView) {
            super(itemView);
            this.rootView = itemView;
        }

        @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.AbstractActivityListingViewHolder
        public void fill(int position, T item, boolean selected) {
            this.rootView.setVisibility(8);
        }
    }
}
