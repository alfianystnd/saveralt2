package id.icapps.savera.activities.appmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.core.app.NavUtils;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractFragmentPagerAdapter;
import id.icapps.savera.activities.AbstractGBFragmentActivity;
import id.icapps.savera.activities.FwAppInstallerActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.FileUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class AppManagerActivity extends AbstractGBFragmentActivity {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppManagerActivity.class);
    private List<String> enabledTabsList;
    private int READ_REQUEST_CODE = 42;
    private GBDevice mGBDevice = null;

    public GBDevice getGBDevice() {
        return this.mGBDevice;
    }

    @Override // id.icapps.savera.activities.AbstractGBFragmentActivity, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_fragmentappmanager);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.mGBDevice = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
        }
        if (this.mGBDevice == null) {
            throw new IllegalArgumentException("Must provide a device when invoking this activity");
        }
        DeviceCoordinator coordinator = this.mGBDevice.getDeviceCoordinator();
        this.enabledTabsList = new ArrayList();
        if (coordinator.supportsCachedAppManagement(this.mGBDevice)) {
            this.enabledTabsList.add("cache");
        }
        if (coordinator.supportsInstalledAppManagement(this.mGBDevice)) {
            this.enabledTabsList.add("apps");
        }
        if (coordinator.supportsWatchfaceManagement(this.mGBDevice)) {
            this.enabledTabsList.add("watchfaces");
        }
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab);
        if (fab == null) {
            throw new AssertionError();
        }
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.appmanager.AppManagerActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
                intent.addCategory("android.intent.category.OPENABLE");
                intent.setType("*/*");
                AppManagerActivity.this.startActivityForResult(intent, AppManagerActivity.this.READ_REQUEST_CODE);
            }
        });
        ViewPager viewPager = (ViewPager) findViewById(C1661R.id.appmanager_pager);
        if (viewPager != null) {
            viewPager.setAdapter(getPagerAdapter());
        }
    }

    @Override // id.icapps.savera.activities.AbstractGBFragmentActivity
    protected AbstractFragmentPagerAdapter createFragmentPagerAdapter(FragmentManager fragmentManager) {
        return new SectionsPagerAdapter(fragmentManager);
    }

    public static synchronized void deleteFromAppOrderFile(String filename, UUID uuid) {
        synchronized (AppManagerActivity.class) {
            ArrayList<UUID> uuids = getUuidsFromFile(filename);
            uuids.remove(uuid);
            rewriteAppOrderFile(filename, uuids);
        }
    }

    /* loaded from: classes5.dex */
    public class SectionsPagerAdapter extends AbstractFragmentPagerAdapter {
        SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // androidx.fragment.app.FragmentStatePagerAdapter
        public Fragment getItem(int position) {
            char c;
            String str = (String) AppManagerActivity.this.enabledTabsList.get(position);
            switch (str.hashCode()) {
                case -93988281:
                    if (str.equals("watchfaces")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 3000946:
                    if (str.equals("apps")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 94416770:
                    if (str.equals("cache")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    return new AppManagerFragmentCache();
                case 1:
                    return new AppManagerFragmentInstalledApps();
                case 2:
                    return new AppManagerFragmentInstalledWatchfaces();
                default:
                    return null;
            }
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return AppManagerActivity.this.enabledTabsList.toArray().length;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int position) {
            char c;
            String str = (String) AppManagerActivity.this.enabledTabsList.get(position);
            switch (str.hashCode()) {
                case -93988281:
                    if (str.equals("watchfaces")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 3000946:
                    if (str.equals("apps")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 94416770:
                    if (str.equals("cache")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    return AppManagerActivity.this.getString(C1661R.string.appmanager_cached_watchapps_watchfaces);
                case 1:
                    return AppManagerActivity.this.getString(C1661R.string.appmanager_installed_watchapps);
                case 2:
                    return AppManagerActivity.this.getString(C1661R.string.appmanager_installed_watchfaces);
                default:
                    return super.getPageTitle(position);
            }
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

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void rewriteAppOrderFile(String filename, List<UUID> uuids) {
        BufferedWriter out;
        synchronized (AppManagerActivity.class) {
            try {
                out = new BufferedWriter(new FileWriter(FileUtils.getExternalFilesDir() + "/" + filename));
            } catch (IOException e) {
                LOG.warn("can't write app order to file!");
            }
            try {
                for (UUID uuid : uuids) {
                    out.write(uuid.toString());
                    out.newLine();
                }
                out.close();
            } catch (Throwable th) {
                try {
                    out.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
    }

    public static synchronized void addToAppOrderFile(String filename, UUID uuid) {
        synchronized (AppManagerActivity.class) {
            ArrayList<UUID> uuids = getUuidsFromFile(filename);
            if (!uuids.contains(uuid)) {
                uuids.add(uuid);
                rewriteAppOrderFile(filename, uuids);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized ArrayList<UUID> getUuidsFromFile(String filename) {
        ArrayList<UUID> uuids;
        synchronized (AppManagerActivity.class) {
            uuids = new ArrayList<>();
            try {
                BufferedReader in = new BufferedReader(new FileReader(FileUtils.getExternalFilesDir() + "/" + filename));
                while (true) {
                    try {
                        String line = in.readLine();
                        if (line == null) {
                            break;
                        }
                        uuids.add(UUID.fromString(line));
                    } catch (Throwable th) {
                        try {
                            in.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                in.close();
            } catch (IOException e) {
                LOG.warn("could not read sort file");
            }
        }
        return uuids;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        super.onActivityResult(requestCode, resultCode, resultData);
        if (requestCode == this.READ_REQUEST_CODE && resultCode == -1) {
            Intent startIntent = new Intent(this, (Class<?>) FwAppInstallerActivity.class);
            startIntent.setAction("android.intent.action.VIEW");
            startIntent.setDataAndType(resultData.getData(), null);
            startActivity(startIntent);
        }
    }
}
