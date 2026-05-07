package id.icapps.savera.devices.lenovo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.discovery.DiscoveryActivityV2;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class LenovoWatchPairingActivity extends AbstractGBActivity implements BondingInterface {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LenovoWatchPairingActivity.class);
    private GBDeviceCandidate deviceCandidate;
    private TextView message;
    private final BroadcastReceiver pairingReceiver = BondingUtil.getPairingReceiver(this);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_watch9_pairing);
        this.message = (TextView) findViewById(C1661R.id.watch9_pair_message);
        Intent intent = getIntent();
        this.deviceCandidate = (GBDeviceCandidate) intent.getParcelableExtra(DeviceCoordinator.EXTRA_DEVICE_CANDIDATE);
        if (this.deviceCandidate == null && savedInstanceState != null) {
            this.deviceCandidate = (GBDeviceCandidate) savedInstanceState.getParcelable(BondingUtil.STATE_DEVICE_CANDIDATE);
        }
        if (this.deviceCandidate == null) {
            Toast.makeText(this, getString(C1661R.string.message_cannot_pair_no_mac), 0).show();
            startActivity(new Intent(this, (Class<?>) DiscoveryActivityV2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
            finish();
            return;
        }
        startPairing(this.deviceCandidate);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable(BondingUtil.STATE_DEVICE_CANDIDATE, this.deviceCandidate);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.deviceCandidate = (GBDeviceCandidate) savedInstanceState.getParcelable(BondingUtil.STATE_DEVICE_CANDIDATE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        BondingUtil.handleActivityResult(this, requestCode, resultCode, data);
    }

    private void startPairing(GBDeviceCandidate deviceCandidate) {
        this.message.setText(getString(C1661R.string.pairing, new Object[]{deviceCandidate}));
        registerBroadcastReceivers();
        BondingUtil.connectThenComplete(this, deviceCandidate);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void onBondingComplete(boolean success) {
        startActivity(new Intent(this, (Class<?>) ControlCenterv2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
        finish();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public GBDeviceCandidate getCurrentTarget() {
        return this.deviceCandidate;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public String getMacAddress() {
        return this.deviceCandidate.getDevice().getAddress();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public boolean getAttemptToConnect() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        registerBroadcastReceivers();
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        registerBroadcastReceivers();
        super.onStart();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        unregisterBroadcastReceivers();
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        unregisterBroadcastReceivers();
        super.onStop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void unregisterBroadcastReceivers() {
        AndroidUtils.safeUnregisterBroadcastReceiver(LocalBroadcastManager.getInstance(this), this.pairingReceiver);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void registerBroadcastReceivers() {
        LocalBroadcastManager.getInstance(this).registerReceiver(this.pairingReceiver, new IntentFilter(GBDevice.ACTION_DEVICE_CHANGED));
    }

    @Override // id.icapps.savera.util.BondingInterface
    public Context getContext() {
        return this;
    }
}
