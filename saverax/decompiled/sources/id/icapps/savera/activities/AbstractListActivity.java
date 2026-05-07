package id.icapps.savera.activities;

import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.adapter.AbstractActivityListingAdapter;
import java.util.List;

/* loaded from: classes5.dex */
public abstract class AbstractListActivity<T> extends AbstractGBActivity {
    private AbstractActivityListingAdapter<T> itemAdapter;
    private RecyclerView itemListView;

    public void setItemAdapter(AbstractActivityListingAdapter<T> itemAdapter) {
        this.itemAdapter = itemAdapter;
        this.itemListView.setAdapter(itemAdapter);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void refresh() {
        this.itemAdapter.loadItems();
    }

    public void setActivityKindFilter(int activityKind) {
        this.itemAdapter.setActivityKindFilter(activityKind);
    }

    public void setDateFromFilter(long date) {
        this.itemAdapter.setDateFromFilter(date);
    }

    public void setDateToFilter(long date) {
        this.itemAdapter.setDateToFilter(date);
    }

    public void setNameContainsFilter(String name) {
        this.itemAdapter.setNameContainsFilter(name);
    }

    public void setItemsFilter(List<Long> items) {
        this.itemAdapter.setItemsFilter(items);
    }

    public void setDeviceFilter(long device) {
        this.itemAdapter.setDeviceFilter(device);
    }

    public AbstractActivityListingAdapter<T> getItemAdapter() {
        return this.itemAdapter;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_list);
        this.itemListView = (RecyclerView) findViewById(C1661R.id.itemListView);
        this.itemListView.setLayoutManager(new LinearLayoutManager(this));
    }
}
