package id.icapps.savera.adapter;

import android.R;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ConfigureWorldClocks;
import id.icapps.savera.entities.WorldClock;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes17.dex */
public class GBWorldClockListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private final Context mContext;
    private ArrayList<WorldClock> worldClockList;

    public GBWorldClockListAdapter(Context context) {
        this.mContext = context;
    }

    public void setWorldClockList(List<WorldClock> worldClocks) {
        this.worldClockList = new ArrayList<>(worldClocks);
    }

    public ArrayList<WorldClock> getWorldClockList() {
        return this.worldClockList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(C1661R.layout.item_world_clock, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        final WorldClock worldClock = this.worldClockList.get(position);
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBWorldClockListAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((ConfigureWorldClocks) GBWorldClockListAdapter.this.mContext).configureWorldClock(worldClock);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBWorldClockListAdapter.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                new MaterialAlertDialogBuilder(v.getContext()).setTitle((CharSequence) v.getContext().getString(C1661R.string.world_clock_delete_confirm_title, worldClock.getLabel())).setMessage(C1661R.string.world_clock_delete_confirm_description).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBWorldClockListAdapter.2.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        ((ConfigureWorldClocks) GBWorldClockListAdapter.this.mContext).deleteWorldClock(worldClock);
                    }
                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                return true;
            }
        });
        holder.worldClockLabel.setText(worldClock.getLabel());
        holder.worldClockTimezone.setText(worldClock.getTimeZoneId());
        DateFormat df = new SimpleDateFormat("HH:mm", GBApplication.getLanguage());
        df.setTimeZone(DesugarTimeZone.getTimeZone(worldClock.getTimeZoneId()));
        holder.worldClockCurrentTime.setText(df.format(new Date()));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.worldClockList.size();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView container;
        final TextView worldClockCurrentTime;
        final TextView worldClockLabel;
        final TextView worldClockTimezone;

        ViewHolder(View view) {
            super(view);
            this.container = (MaterialCardView) view.findViewById(C1661R.id.card_view);
            this.worldClockTimezone = (TextView) view.findViewById(C1661R.id.world_clock_item_timezone);
            this.worldClockLabel = (TextView) view.findViewById(C1661R.id.world_clock_item_label);
            this.worldClockCurrentTime = (TextView) view.findViewById(C1661R.id.world_clock_current_time);
        }
    }
}
