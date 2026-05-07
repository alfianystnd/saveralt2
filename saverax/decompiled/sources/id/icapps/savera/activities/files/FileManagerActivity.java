package id.icapps.savera.activities.files;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class FileManagerActivity extends AbstractGBActivity implements MenuProvider {
    public static final String EXTRA_PATH = "path";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FileManagerActivity.class);
    private SearchView searchView;

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onMenuClosed(Menu menu) {
        MenuProvider.CC.$default$onMenuClosed(this, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public /* synthetic */ void onPrepareMenu(Menu menu) {
        MenuProvider.CC.$default$onPrepareMenu(this, menu);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        File directory;
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_file_manager);
        addMenuProvider(this);
        RecyclerView fileListView = (RecyclerView) findViewById(C1661R.id.fileListView);
        fileListView.setLayoutManager(new LinearLayoutManager(this));
        if (getIntent().hasExtra(EXTRA_PATH)) {
            directory = new File(getIntent().getStringExtra(EXTRA_PATH));
        } else {
            try {
                directory = FileUtils.getExternalFilesDir();
            } catch (IOException e) {
                C2505GB.toast("Failed to list external files dir", 1, 3);
                LOG.error("Failed to list external files dir", (Throwable) e);
                finish();
                return;
            }
        }
        if (!directory.isDirectory()) {
            C2505GB.toast("Not a directory", 1, 3);
            finish();
            return;
        }
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(directory.getName());
        }
        final FileManagerAdapter appListAdapter = new FileManagerAdapter(this, directory);
        fileListView.setAdapter(appListAdapter);
        this.searchView = (SearchView) findViewById(C1661R.id.fileListSearchView);
        this.searchView.setIconifiedByDefault(false);
        this.searchView.setVisibility(8);
        this.searchView.setIconified(false);
        this.searchView.setQuery("", false);
        this.searchView.clearFocus();
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: id.icapps.savera.activities.files.FileManagerActivity.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                appListAdapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    @Override // androidx.core.view.MenuProvider
    public void onCreateMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(C1661R.menu.menu_file_manager, menu);
    }

    @Override // androidx.core.view.MenuProvider
    public boolean onMenuItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId != C1661R.id.file_manager_search) {
            return false;
        }
        this.searchView.setVisibility(0);
        this.searchView.requestFocus();
        this.searchView.setIconified(true);
        this.searchView.setIconified(false);
        return true;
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
