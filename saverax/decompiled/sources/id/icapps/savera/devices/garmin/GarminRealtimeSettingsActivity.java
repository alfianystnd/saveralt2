package id.icapps.savera.devices.garmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.preference.PreferenceFragmentCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractSettingsActivityV2;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.util.function.Consumer;
import p010j$.util.Optional;
import p010j$.util.function.Consumer$CC;

/* loaded from: classes5.dex */
public class GarminRealtimeSettingsActivity extends AbstractSettingsActivityV2 {
    public static final String EXTRA_SCREEN_ID = "screenId";
    private GBDevice device;
    private int screenId;

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "GARMIN_REALTIME_SETTINGS_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return GarminRealtimeSettingsFragment.newInstance(this.device, this.screenId);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.screenId = getIntent().getIntExtra("screenId", GarminRealtimeSettingsFragment.ROOT_SCREEN_ID);
        super.onCreate(savedInstanceState);
        if (this.device == null || !this.device.isInitialized()) {
            C2505GB.toast(getString(C1661R.string.watch_not_connected), 0, 1);
            finish();
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(C1661R.menu.menu_garmin_realtime_settings, menu);
        return true;
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == C1661R.id.garmin_rt_debug_toggle) {
            getFragment().ifPresent(new Consumer() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsActivity$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((GarminRealtimeSettingsFragment) obj).toggleDebug();
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }
            });
            return true;
        }
        if (itemId == C1661R.id.garmin_rt_debug_share) {
            getFragment().ifPresent(new Consumer() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsActivity$$ExternalSyntheticLambda1
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((GarminRealtimeSettingsFragment) obj).shareDebug();
                }

                @Override // java.util.function.Consumer
                public /* synthetic */ Consumer andThen(Consumer consumer) {
                    return Consumer$CC.$default$andThen(this, consumer);
                }
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        getFragment().ifPresent(new Consumer() { // from class: id.icapps.savera.devices.garmin.GarminRealtimeSettingsActivity$$ExternalSyntheticLambda2
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((GarminRealtimeSettingsFragment) obj).refreshFromDevice();
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        });
    }

    private Optional<GarminRealtimeSettingsFragment> getFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment fragment = fragmentManager.findFragmentByTag("GARMIN_REALTIME_SETTINGS_FRAGMENT");
        if (fragment == null) {
            return Optional.empty();
        }
        if (fragment instanceof GarminRealtimeSettingsFragment) {
            return Optional.m816of((GarminRealtimeSettingsFragment) fragment);
        }
        return Optional.empty();
    }
}
