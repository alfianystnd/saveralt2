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
import id.icapps.savera.activities.ConfigureReminders;
import id.icapps.savera.entities.Reminder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes17.dex */
public class GBReminderListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private final Context mContext;
    private ArrayList<Reminder> reminderList;
    private boolean remindersHaveTime;

    public GBReminderListAdapter(Context context, boolean remindersHaveTime) {
        this.mContext = context;
        this.remindersHaveTime = remindersHaveTime;
    }

    public void setReminderList(List<Reminder> reminders) {
        this.reminderList = new ArrayList<>(reminders);
    }

    public ArrayList<Reminder> getReminderList() {
        return this.reminderList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(C1661R.layout.item_reminder, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        SimpleDateFormat format;
        final Reminder reminder = this.reminderList.get(position);
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBReminderListAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((ConfigureReminders) GBReminderListAdapter.this.mContext).configureReminder(reminder);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBReminderListAdapter.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                new MaterialAlertDialogBuilder(v.getContext()).setTitle(C1661R.string.reminder_delete_confirm_title).setMessage(C1661R.string.reminder_delete_confirm_description).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.adapter.GBReminderListAdapter.2.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int whichButton) {
                        ((ConfigureReminders) GBReminderListAdapter.this.mContext).deleteReminder(reminder);
                    }
                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                return true;
            }
        });
        holder.reminderMessage.setText(reminder.getMessage());
        Date time = reminder.getDate();
        if (this.remindersHaveTime) {
            format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        } else {
            format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        }
        int stringResId = 0;
        switch (reminder.getRepetition()) {
            case 0:
                stringResId = C1661R.string.reminder_time_once;
                break;
            case 1:
                stringResId = C1661R.string.reminder_time_every_day;
                break;
            case 2:
                stringResId = C1661R.string.reminder_time_every_week;
                break;
            case 3:
                stringResId = C1661R.string.reminder_time_every_month;
                break;
            case 4:
                stringResId = C1661R.string.reminder_time_every_year;
                break;
        }
        String reminderTimeText = this.mContext.getString(stringResId, format.format(time));
        holder.reminderTime.setText(reminderTimeText);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.reminderList.size();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView container;
        final TextView reminderMessage;
        final TextView reminderTime;

        ViewHolder(View view) {
            super(view);
            this.container = (MaterialCardView) view.findViewById(C1661R.id.card_view);
            this.reminderTime = (TextView) view.findViewById(C1661R.id.reminder_item_time);
            this.reminderMessage = (TextView) view.findViewById(C1661R.id.reminder_item_message);
        }
    }
}
