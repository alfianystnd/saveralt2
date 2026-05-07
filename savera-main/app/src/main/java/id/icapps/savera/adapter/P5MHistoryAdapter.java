package id.icapps.savera.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.icapps.savera.R;
import id.icapps.savera.model.P5MHistoryItem;

public class P5MHistoryAdapter extends RecyclerView.Adapter<P5MHistoryAdapter.ViewHolder> {
    private final List<P5MHistoryItem> items;

    public P5MHistoryAdapter(List<P5MHistoryItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_p5m_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        P5MHistoryItem item = items.get(position);
        holder.tvDate.setText(item.getDateLabel());
        holder.tvScore.setText(item.getScoreLabel());
        holder.tvStatus.setText(item.getStatusLabel());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDate;
        final TextView tvScore;
        final TextView tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.p5m_history_date);
            tvScore = itemView.findViewById(R.id.p5m_history_score);
            tvStatus = itemView.findViewById(R.id.p5m_history_status);
        }
    }
}
