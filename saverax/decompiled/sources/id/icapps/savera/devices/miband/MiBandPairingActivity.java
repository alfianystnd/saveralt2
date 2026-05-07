package id.icapps.savera.devices.miband;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.discovery.DiscoveryActivityV2;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class MiBandPairingActivity extends AbstractGBActivity implements BondingInterface {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBandPairingActivity.class);
    private static final int REQ_CODE_USER_SETTINGS = 52;
    private GBDeviceCandidate deviceCandidate;
    private boolean isPairing;
    private TextView message;
    private final BroadcastReceiver pairingReceiver = BondingUtil.getPairingReceiver(this);
    private final BroadcastReceiver bondingReceiver = BondingUtil.getBondingReceiver(this);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        SharedPreferences sharedPrefs;
        String authKey;
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_mi_band_pairing);
        this.message = (TextView) findViewById(C1661R.id.miband_pair_message);
        this.deviceCandidate = (GBDeviceCandidate) getIntent().getParcelableExtra(DeviceCoordinator.EXTRA_DEVICE_CANDIDATE);
        if (this.deviceCandidate == null && savedInstanceState != null) {
            this.deviceCandidate = (GBDeviceCandidate) savedInstanceState.getParcelable(BondingUtil.STATE_DEVICE_CANDIDATE);
        }
        if (this.deviceCandidate == null) {
            Toast.makeText(this, getString(C1661R.string.message_cannot_pair_no_mac), 0).show();
            startActivity(new Intent(this, (Class<?>) DiscoveryActivityV2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
            finish();
            return;
        }
        DeviceCoordinator coordinator = DeviceHelper.getInstance().resolveCoordinator(this.deviceCandidate);
        GBDevice device = DeviceHelper.getInstance().toSupportedDevice(this.deviceCandidate);
        if (coordinator.getSupportedDeviceSpecificAuthenticationSettings() != null && ((authKey = (sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress())).getString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, null)) == null || authKey.isEmpty())) {
            SharedPreferences.Editor editor = sharedPrefs.edit();
            String randomAuthkey = RandomStringUtils.random(16, true, true);
            editor.putString(DeviceSettingsPreferenceConst.PREF_AUTH_KEY, randomAuthkey);
            editor.apply();
        }
        startPairing();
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
        if (requestCode == 52) {
            if (!MiBandCoordinator.hasValidUserInfo()) {
                C2505GB.toast(this, getString(C1661R.string.miband_pairing_using_dummy_userdata), 1, 2);
            }
            startPairing();
        }
        BondingUtil.handleActivityResult(this, requestCode, resultCode, data);
    }

    private void startPairing() {
        this.isPairing = true;
        this.message.setText(getString(C1661R.string.pairing, new Object[]{this.deviceCandidate}));
        new MaterialAlertDialogBuilder(getContext()).setCancelable(true).setTitle((CharSequence) getContext().getString(C1661R.string.discovery_pair_title, this.deviceCandidate.getName())).setMessage((CharSequence) getContext().getString(C1661R.string.discovery_pair_question)).setNegativeButton(C1661R.string.discovery_dont_pair, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.miband.MiBandPairingActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MiBandPairingActivity.this.m586x25392337(dialogInterface, i);
            }
        }).setPositiveButton((CharSequence) getContext().getString(C1661R.string.discovery_yes_pair), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.miband.MiBandPairingActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MiBandPairingActivity.this.m587x4e8d7878(this, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startPairing$0$id-icapps-savera-devices-miband-MiBandPairingActivity */
    public /* synthetic */ void m586x25392337(DialogInterface dialog, int which) {
        BondingUtil.attemptToFirstConnect(getCurrentTarget().getDevice());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$startPairing$1$id-icapps-savera-devices-miband-MiBandPairingActivity */
    public /* synthetic */ void m587x4e8d7878(BondingInterface thiz, DialogInterface dialog, int which) {
        BondingUtil.tryBondThenComplete(thiz, this.deviceCandidate.getDevice(), this.deviceCandidate.getMacAddress());
    }

    private void stopPairing() {
        this.isPairing = false;
        BondingUtil.stopBluetoothBonding(this.deviceCandidate.getDevice());
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void onBondingComplete(boolean success) {
        LOG.debug("pairingFinished: " + success);
        if (!this.isPairing) {
            return;
        }
        this.isPairing = false;
        if (success) {
            String macAddress = this.deviceCandidate.getMacAddress();
            BluetoothDevice device = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(macAddress);
            if (device != null && device.getBondState() == 10) {
                try {
                    DBHandler db = GBApplication.acquireDB();
                    try {
                        DaoSession daoSession = db.getDaoSession();
                        GBDevice gbDevice = DeviceHelper.getInstance().toSupportedDevice(this.deviceCandidate);
                        DBHelper.getDevice(gbDevice, daoSession);
                        gbDevice.sendDeviceUpdateIntent(this);
                        if (db != null) {
                            db.close();
                        }
                    } finally {
                    }
                } catch (Exception e) {
                    C2505GB.log("Error accessing database", 3, e);
                }
            }
            Intent intent = new Intent(this, (Class<?>) ControlCenterv2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            startActivity(intent);
        }
        finish();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public GBDeviceCandidate getCurrentTarget() {
        return this.deviceCandidate;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        registerBroadcastReceivers();
        super.onResume();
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
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        registerBroadcastReceivers();
        super.onStart();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        unregisterBroadcastReceivers();
        if (this.isPairing) {
            stopPairing();
        }
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        unregisterBroadcastReceivers();
        if (this.isPairing) {
            stopPairing();
        }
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
        AndroidUtils.safeUnregisterBroadcastReceiver(this, this.bondingReceiver);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void registerBroadcastReceivers() {
        LocalBroadcastManager.getInstance(this).registerReceiver(this.pairingReceiver, new IntentFilter(GBDevice.ACTION_DEVICE_CHANGED));
        ContextCompat.registerReceiver(this, this.bondingReceiver, new IntentFilter("android.bluetooth.device.action.BOND_STATE_CHANGED"), 2);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public Context getContext() {
        return this;
    }
}
