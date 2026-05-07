package id.icapps.savera.activities;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NavUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.calendar.CalendarManager;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes5.dex */
public class CalBlacklistActivity extends AbstractGBActivity {
    private final String[] EVENT_PROJECTION = {"calendar_displayName", "account_name", "calendar_color"};
    private CalendarManager calendarManager;
    private ArrayList<Calendar> calendarsArrayList;
    private GBDevice gbDevice;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_calblacklist);
        ListView calListView = (ListView) findViewById(C1661R.id.calListView);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.calendarManager = new CalendarManager(this, this.gbDevice.getAddress());
        Uri uri = CalendarContract.Calendars.CONTENT_URI;
        if (ActivityCompat.checkSelfPermission(this, "android.permission.READ_CALENDAR") != 0) {
            C2505GB.toast(this, "Calendar permission not granted. Nothing to do.", 0, 2);
            return;
        }
        Cursor cur = getContentResolver().query(uri, this.EVENT_PROJECTION, null, null, null);
        try {
            this.calendarsArrayList = new ArrayList<>();
            while (cur != null) {
                if (!cur.moveToNext()) {
                    break;
                } else {
                    this.calendarsArrayList.add(new Calendar(cur.getString(0), cur.getString(1), cur.getInt(2)));
                }
            }
            if (cur != null) {
                cur.close();
            }
            ArrayAdapter<Calendar> calAdapter = new CalendarListAdapter(this, this.calendarsArrayList);
            calListView.setAdapter((ListAdapter) calAdapter);
            calListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.activities.CalBlacklistActivity.1
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> parent, View view, int i, long id2) {
                    Calendar item = (Calendar) CalBlacklistActivity.this.calendarsArrayList.get(i);
                    CheckBox selected = (CheckBox) view.findViewById(C1661R.id.item_checkbox);
                    CalBlacklistActivity.this.toggleEntry(view);
                    if (selected.isChecked()) {
                        CalBlacklistActivity.this.calendarManager.addCalendarToBlacklist(item.getUniqueString());
                    } else {
                        CalBlacklistActivity.this.calendarManager.removeFromCalendarBlacklist(item.getUniqueString());
                    }
                }
            });
        } catch (Throwable th) {
            if (cur != null) {
                try {
                    cur.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleEntry(View view) {
        TextView name = (TextView) view.findViewById(C1661R.id.calendar_name);
        CheckBox checked = (CheckBox) view.findViewById(C1661R.id.item_checkbox);
        name.setPaintFlags(name.getPaintFlags() ^ 16);
        checked.toggle();
    }

    /* loaded from: classes5.dex */
    class Calendar {
        private final String accountName;
        private final int color;
        private final String displayName;

        public Calendar(String displayName, String accountName, int color) {
            this.displayName = displayName;
            this.accountName = accountName;
            this.color = color;
        }

        public String getUniqueString() {
            return this.accountName + '/' + this.displayName;
        }
    }

    /* loaded from: classes5.dex */
    private class CalendarListAdapter extends ArrayAdapter<Calendar> {
        CalendarListAdapter(Context context, List<Calendar> calendars) {
            super(context, 0, calendars);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            Calendar item = getItem(position);
            if (view == null) {
                LayoutInflater inflater = (LayoutInflater) super.getContext().getSystemService("layout_inflater");
                view = inflater.inflate(C1661R.layout.item_cal_blacklist, parent, false);
            }
            View color = view.findViewById(C1661R.id.calendar_color);
            TextView name = (TextView) view.findViewById(C1661R.id.calendar_name);
            TextView ownerAccount = (TextView) view.findViewById(C1661R.id.calendar_owner_account);
            CheckBox checked = (CheckBox) view.findViewById(C1661R.id.item_checkbox);
            if ((CalBlacklistActivity.this.calendarManager.calendarIsBlacklisted(item.getUniqueString()) && !checked.isChecked()) || (!CalBlacklistActivity.this.calendarManager.calendarIsBlacklisted(item.getUniqueString()) && checked.isChecked())) {
                CalBlacklistActivity.this.toggleEntry(view);
            }
            color.setBackgroundColor(item.color);
            name.setText(item.displayName);
            ownerAccount.setText(item.accountName);
            return view;
        }
    }
}
