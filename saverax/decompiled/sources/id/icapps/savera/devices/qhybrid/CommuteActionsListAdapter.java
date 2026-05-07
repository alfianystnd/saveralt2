package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import java.util.Collections;
import java.util.List;

/* loaded from: classes13.dex */
public class CommuteActionsListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private ItemClickListener mClickListener;
    private List<String> mData;
    private LayoutInflater mInflater;
    private CommuteActionsActivity parentActivity;

    /* loaded from: classes13.dex */
    public interface ItemClickListener {
        void onItemClick(View view, int i);
    }

    public CommuteActionsListAdapter(Context context, List<String> data) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.parentActivity = (CommuteActionsActivity) context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = this.mInflater.inflate(C1661R.layout.fossil_hr_row_commute_action, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        String line = this.mData.get(position);
        holder.mTextView.setText(line);
        holder.mDragHandle.setOnTouchListener(new View.OnTouchListener() { // from class: id.icapps.savera.devices.qhybrid.CommuteActionsListAdapter.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                CommuteActionsListAdapter.this.parentActivity.startDragging(holder);
                return true;
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mData.size();
    }

    public void onItemMove(int from, int to) {
        Collections.swap(this.mData, from, to);
        notifyItemMoved(from, to);
    }

    /* loaded from: classes13.dex */
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView mDragHandle;
        TextView mTextView;

        ViewHolder(View itemView) {
            super(itemView);
            this.mTextView = (TextView) itemView.findViewById(C1661R.id.fossil_hr_row_commute_action);
            this.mDragHandle = (ImageView) itemView.findViewById(C1661R.id.drag_handle);
            itemView.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (CommuteActionsListAdapter.this.mClickListener != null) {
                CommuteActionsListAdapter.this.mClickListener.onItemClick(view, getAdapterPosition());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getItem(int id2) {
        return this.mData.get(id2);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }
}
