package id.icapps.savera.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.NavUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.adapter.AppBlacklistAdapter;

/* loaded from: classes5.dex */
public class AppBlacklistActivity extends AbstractGBActivity {
    private AppBlacklistAdapter appBlacklistAdapter;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_appblacklist);
        RecyclerView appListView = (RecyclerView) findViewById(C1661R.id.appListView);
        appListView.setLayoutManager(new LinearLayoutManager(this));
        this.appBlacklistAdapter = new AppBlacklistAdapter(C1661R.layout.item_app_blacklist, this);
        appListView.setAdapter(this.appBlacklistAdapter);
        SearchView searchView = (SearchView) findViewById(C1661R.id.appListViewSearch);
        searchView.setIconifiedByDefault(false);
        searchView.setIconified(false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: id.icapps.savera.activities.AppBlacklistActivity.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                AppBlacklistActivity.this.appBlacklistAdapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(C1661R.menu.app_blacklist_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        if (itemId == C1661R.id.check_all_applications) {
            this.appBlacklistAdapter.checkAllApplications();
            return true;
        }
        if (itemId == C1661R.id.uncheck_all_applications) {
            this.appBlacklistAdapter.uncheckAllApplications();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
