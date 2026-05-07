package id.icapps.savera.model;

import android.content.Context;
import id.icapps.savera.adapter.ActivitySummariesAdapter;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.impl.GBDevice;
import java.util.List;

/* loaded from: classes15.dex */
public class ActivitySummaryItems {
    private int current_position = 0;
    ActivitySummariesAdapter itemsAdapter;

    public ActivitySummaryItems(Context context, GBDevice device, int activityKindFilter, long dateFromFilter, long dateToFilter, String nameContainsFilter, long deviceFilter, List itemsFilter) {
        this.itemsAdapter = new ActivitySummariesAdapter(context, device, activityKindFilter, dateFromFilter, dateToFilter, nameContainsFilter, deviceFilter, itemsFilter);
    }

    public BaseActivitySummary getItem(int position) {
        if (position == 0) {
            return null;
        }
        this.current_position = position;
        return this.itemsAdapter.getItem(position);
    }

    public int getPosition(BaseActivitySummary item) {
        return this.itemsAdapter.getPosition(item);
    }

    public BaseActivitySummary getNextItem() {
        if (this.current_position + 2 < this.itemsAdapter.getItemCount()) {
            this.current_position++;
            return this.itemsAdapter.getItem(this.current_position);
        }
        return null;
    }

    public BaseActivitySummary getPrevItem() {
        if (this.current_position - 1 >= 1) {
            this.current_position--;
            return this.itemsAdapter.getItem(this.current_position);
        }
        return null;
    }
}
