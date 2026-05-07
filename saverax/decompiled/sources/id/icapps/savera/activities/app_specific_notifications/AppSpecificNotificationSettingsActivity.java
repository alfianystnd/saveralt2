package id.icapps.savera.activities.app_specific_notifications;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.adapter.AppSpecificNotificationSettingsAppListAdapter;
import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class AppSpecificNotificationSettingsActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppSpecificNotificationSettingsActivity.class);
    private AppSpecificNotificationSettingsAppListAdapter appListAdapter;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_app_specific_notification_settings);
        RecyclerView appListView = (RecyclerView) findViewById(C1661R.id.appListView);
        appListView.setLayoutManager(new LinearLayoutManager(this));
        GBDevice device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.appListAdapter = new AppSpecificNotificationSettingsAppListAdapter(C1661R.layout.item_app_specific_notification_app_list, this, device);
        appListView.setAdapter(this.appListAdapter);
        SearchView searchView = (SearchView) findViewById(C1661R.id.appListViewSearch);
        searchView.setIconifiedByDefault(false);
        searchView.setIconified(false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: id.icapps.savera.activities.app_specific_notifications.AppSpecificNotificationSettingsActivity.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                AppSpecificNotificationSettingsActivity.this.appListAdapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
