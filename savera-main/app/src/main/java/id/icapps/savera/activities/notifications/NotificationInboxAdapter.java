package id.icapps.savera.activities.notifications;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.icapps.savera.R;

public class NotificationInboxAdapter extends RecyclerView.Adapter<NotificationInboxAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(NotificationInboxItem item);
    }

    private final List<NotificationInboxItem> items = new ArrayList<>();
    private final OnItemClickListener onItemClickListener;

    public NotificationInboxAdapter(final OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setItems(final List<NotificationInboxItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        final View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification_inbox, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        final NotificationInboxItem item = items.get(position);
        holder.bind(item, onItemClickListener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvSummary;
        private final TextView tvMeta;
        private final TextView tvUnread;

        ViewHolder(@NonNull final View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNotificationTitle);
            tvSummary = itemView.findViewById(R.id.tvNotificationSummary);
            tvMeta = itemView.findViewById(R.id.tvNotificationMeta);
            tvUnread = itemView.findViewById(R.id.tvNotificationUnread);
        }

        void bind(final NotificationInboxItem item, final OnItemClickListener listener) {
            if (item.hasCompactAttendanceFields()) {
                String nrp = TextUtils.isEmpty(item.nrp) ? "-" : item.nrp;
                tvTitle.setText("NRP: " + nrp);
                tvSummary.setText("Jam In: "
                        + (TextUtils.isEmpty(item.jamIn) ? "-" : item.jamIn)
                        + "  |  Jam Out: "
                        + (TextUtils.isEmpty(item.jamOut) ? "-" : item.jamOut));
            } else {
                tvTitle.setText(TextUtils.isEmpty(item.title) ? "Notifikasi" : item.title);

                String summary = TextUtils.isEmpty(item.message) ? "-" : item.message;
                if (summary.length() > 140) {
                    summary = summary.substring(0, 140) + "...";
                }
                tvSummary.setText(summary);
            }

            final String kind = TextUtils.isEmpty(item.kind) ? "info" : item.kind;
            final String createdAt = TextUtils.isEmpty(item.createdAt) ? "-" : item.createdAt;
            tvMeta.setText(kind + " | " + createdAt);
            tvUnread.setVisibility(item.isUnread() ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
