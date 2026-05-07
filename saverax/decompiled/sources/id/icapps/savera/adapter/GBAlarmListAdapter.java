package id.icapps.savera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.ConfigureAlarms;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.util.DateTimeUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class GBAlarmListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private ArrayList<Alarm> alarmList;
    private final Context mContext;

    public GBAlarmListAdapter(Context context) {
        this.mContext = context;
    }

    public void setAlarmList(List<Alarm> alarms) {
        this.alarmList = new ArrayList<>(alarms);
    }

    public ArrayList<Alarm> getAlarmList() {
        return this.alarmList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateInDB(Alarm alarm) {
        DBHelper.store(alarm);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(C1661R.layout.item_alarm, parent, false);
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final ViewHolder holder, int position) {
        final Alarm alarm = this.alarmList.get(position);
        holder.alarmDayMonday.setChecked(alarm.getRepetition(1));
        holder.alarmDayTuesday.setChecked(alarm.getRepetition(2));
        holder.alarmDayWednesday.setChecked(alarm.getRepetition(4));
        holder.alarmDayThursday.setChecked(alarm.getRepetition(8));
        holder.alarmDayFriday.setChecked(alarm.getRepetition(16));
        holder.alarmDaySaturday.setChecked(alarm.getRepetition(32));
        holder.alarmDaySunday.setChecked(alarm.getRepetition(64));
        holder.container.setAlpha(alarm.getUnused() ? 0.5f : 1.0f);
        holder.isEnabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.adapter.GBAlarmListAdapter.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    alarm.setUnused(false);
                    holder.container.setAlpha(1.0f);
                }
                alarm.setEnabled(isChecked);
                GBAlarmListAdapter.this.updateInDB(alarm);
            }
        });
        holder.container.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.GBAlarmListAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ((ConfigureAlarms) GBAlarmListAdapter.this.mContext).configureAlarm(alarm);
            }
        });
        holder.container.setOnLongClickListener(new View.OnLongClickListener() { // from class: id.icapps.savera.adapter.GBAlarmListAdapter.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                alarm.setUnused(!alarm.getUnused());
                holder.container.setAlpha(alarm.getUnused() ? 0.5f : 1.0f);
                holder.isEnabled.setChecked(false);
                GBAlarmListAdapter.this.updateInDB(alarm);
                return true;
            }
        });
        holder.alarmTime.setText(DateTimeUtils.formatTime(alarm.getHour(), alarm.getMinute()));
        holder.isEnabled.setChecked(alarm.getEnabled());
        if (alarm.getSmartWakeup()) {
            holder.isSmartWakeup.setVisibility(0);
        } else {
            holder.isSmartWakeup.setVisibility(8);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.alarmList.size();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckedTextView alarmDayFriday;
        CheckedTextView alarmDayMonday;
        CheckedTextView alarmDaySaturday;
        CheckedTextView alarmDaySunday;
        CheckedTextView alarmDayThursday;
        CheckedTextView alarmDayTuesday;
        CheckedTextView alarmDayWednesday;
        TextView alarmTime;
        MaterialCardView container;
        MaterialSwitch isEnabled;
        TextView isSmartWakeup;

        ViewHolder(View view) {
            super(view);
            this.container = (MaterialCardView) view.findViewById(C1661R.id.card_view);
            this.alarmTime = (TextView) view.findViewById(C1661R.id.alarm_item_time);
            this.isEnabled = (MaterialSwitch) view.findViewById(C1661R.id.alarm_item_toggle);
            this.isSmartWakeup = (TextView) view.findViewById(C1661R.id.alarm_smart_wakeup);
            this.alarmDayMonday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_monday);
            this.alarmDayTuesday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_tuesday);
            this.alarmDayWednesday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_wednesday);
            this.alarmDayThursday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_thursday);
            this.alarmDayFriday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_friday);
            this.alarmDaySaturday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_saturday);
            this.alarmDaySunday = (CheckedTextView) view.findViewById(C1661R.id.alarm_item_sunday);
        }
    }
}
