package id.icapps.savera.adapter;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.appmanager.AbstractAppManagerFragment;
import id.icapps.savera.impl.GBDeviceApp;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class GBDeviceAppAdapter extends RecyclerView.Adapter<AppViewHolder> {
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) GBDeviceAppAdapter.class);
    private final boolean allowReorder;
    private final List<GBDeviceApp> appList;
    private final int mLayoutId;
    private final AbstractAppManagerFragment mParentFragment;

    public List<GBDeviceApp> getAppList() {
        return this.appList;
    }

    public GBDeviceAppAdapter(List<GBDeviceApp> list, int layoutId, AbstractAppManagerFragment parentFragment, boolean reorder) {
        this.mLayoutId = layoutId;
        this.appList = list;
        this.mParentFragment = parentFragment;
        this.allowReorder = reorder;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int position) {
        return this.appList.get(position).getUUID().getLeastSignificantBits();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.appList.size();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(this.mLayoutId, parent, false);
        return new AppViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final AppViewHolder holder, int position) {
        String appVersionAuthor;
        final GBDeviceApp deviceApp = this.appList.get(position);
        if (deviceApp.getCreator().equals("") || deviceApp.getCreator().equals("(unknown)")) {
            appVersionAuthor = deviceApp.getVersion();
        } else {
            appVersionAuthor = GBApplication.getContext().getString(C1661R.string.appversion_by_creator, deviceApp.getVersion(), deviceApp.getCreator());
        }
        holder.mDeviceAppVersionAuthorLabel.setText(appVersionAuthor);
        if (deviceApp.isUpToDate()) {
            holder.mDeviceAppOutdated.setVisibility(8);
        } else {
            holder.mDeviceAppOutdated.setVisibility(0);
        }
        String appNameLabelText = deviceApp.getName();
        holder.mDeviceAppNameLabel.setText(appNameLabelText);
        Bitmap previewImage = deviceApp.getPreviewImage();
        holder.mPreviewImage.setImageBitmap(previewImage);
        if (previewImage == null) {
            holder.mPreviewImage.setVisibility(8);
        } else {
            holder.mPreviewImage.setVisibility(0);
        }
        switch (deviceApp.getType()) {
            case APP_GENERIC:
                holder.mDeviceImageView.setImageResource(C1661R.drawable.ic_watchapp);
                break;
            case APP_ACTIVITYTRACKER:
                holder.mDeviceImageView.setImageResource(C1661R.drawable.ic_activitytracker);
                break;
            case APP_SYSTEM:
                holder.mDeviceImageView.setImageResource(C1661R.drawable.ic_systemapp);
                break;
            case WATCHFACE:
                holder.mDeviceImageView.setImageResource(C1661R.drawable.ic_watchface);
                break;
            default:
                holder.mDeviceImageView.setImageResource(C1661R.drawable.ic_watchapp);
                break;
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAppAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                GBDeviceAppAdapter.this.mParentFragment.onItemClick(view, deviceApp);
            }
        });
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBDeviceAppAdapter.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                return GBDeviceAppAdapter.this.mParentFragment.openPopupMenu(view, deviceApp);
            }
        });
        holder.mDragHandle.setVisibility(this.allowReorder ? 0 : 8);
        holder.mDragHandle.setOnTouchListener(new View.OnTouchListener() { // from class: id.icapps.savera.adapter.GBDeviceAppAdapter.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                GBDeviceAppAdapter.this.mParentFragment.startDragging(holder);
                return true;
            }
        });
    }

    public void onItemMove(int from, int to) {
        Collections.swap(this.appList, from, to);
        notifyItemMoved(from, to);
    }

    /* loaded from: classes17.dex */
    public class AppViewHolder extends RecyclerView.ViewHolder {
        final TextView mDeviceAppNameLabel;
        final TextView mDeviceAppOutdated;
        final TextView mDeviceAppVersionAuthorLabel;
        final ImageView mDeviceImageView;
        final ImageView mDragHandle;
        final ImageView mPreviewImage;

        AppViewHolder(View itemView) {
            super(itemView);
            this.mDeviceAppVersionAuthorLabel = (TextView) itemView.findViewById(C1661R.id.item_details);
            this.mDeviceAppNameLabel = (TextView) itemView.findViewById(C1661R.id.item_name);
            this.mDeviceAppOutdated = (TextView) itemView.findViewById(C1661R.id.item_watchapp_outdated);
            this.mDeviceImageView = (ImageView) itemView.findViewById(C1661R.id.item_image);
            this.mDragHandle = (ImageView) itemView.findViewById(C1661R.id.drag_handle);
            this.mPreviewImage = (ImageView) itemView.findViewById(C1661R.id.item_preview_image);
        }
    }
}
