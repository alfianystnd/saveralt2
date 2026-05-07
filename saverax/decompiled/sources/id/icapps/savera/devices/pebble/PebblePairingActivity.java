package id.icapps.savera.devices.pebble;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import de.greenrobot.dao.query.Query;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.activities.discovery.DiscoveryActivityV2;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.DeviceDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class PebblePairingActivity extends AbstractGBActivity implements BondingInterface {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebblePairingActivity.class);
    private GBDeviceCandidate deviceCandidate;
    private boolean isPairing;
    private TextView message;
    private final BroadcastReceiver pairingReceiver = BondingUtil.getPairingReceiver(this);
    private final BroadcastReceiver bondingReceiver = BondingUtil.getBondingReceiver(this);

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_pebble_pairing);
        this.message = (TextView) findViewById(C1661R.id.pebble_pair_message);
        Intent intent = getIntent();
        intent.setExtrasClassLoader(GBDeviceCandidate.class.getClassLoader());
        this.deviceCandidate = (GBDeviceCandidate) intent.getParcelableExtra(DeviceCoordinator.EXTRA_DEVICE_CANDIDATE);
        String macAddress = null;
        if (this.deviceCandidate != null) {
            macAddress = this.deviceCandidate.getMacAddress();
        }
        if (macAddress == null) {
            Toast.makeText(this, getString(C1661R.string.message_cannot_pair_no_mac), 0).show();
            onBondingComplete(false);
            return;
        }
        BluetoothDevice btDevice = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(macAddress);
        if (btDevice == null) {
            C2505GB.toast(this, "No such Bluetooth Device: " + macAddress, 1, 3);
            onBondingComplete(false);
        } else {
            startBonding(btDevice);
        }
    }

    private void startBonding(BluetoothDevice btDevice) {
        this.isPairing = true;
        this.message.setText(getString(C1661R.string.pairing, new Object[]{btDevice.getAddress()}));
        if (BondingUtil.isLePebble(btDevice)) {
            if (!GBApplication.getPrefs().getBoolean("pebble_force_le", false)) {
                C2505GB.toast(this, "Please switch on \"Always prefer BLE\" option in Pebble settings before pairing you Pebble LE", 1, 3);
                onBondingComplete(false);
                return;
            }
            GBDevice device = getMatchingParentDeviceFromDBAndSetVolatileAddress(btDevice);
            if (device == null) {
                onBondingComplete(false);
                return;
            } else {
                registerBroadcastReceivers();
                BondingUtil.connectThenComplete(this, device);
                return;
            }
        }
        if (btDevice.getBondState() == 12 || btDevice.getBondState() == 11) {
            BondingUtil.connectThenComplete(this, this.deviceCandidate);
        } else {
            BondingUtil.tryBondThenComplete(this, this.deviceCandidate.getDevice(), this.deviceCandidate.getDevice().getAddress());
        }
    }

    private void stopBonding() {
        this.isPairing = false;
        BondingUtil.stopBluetoothBonding(this.deviceCandidate.getDevice());
    }

    private GBDevice getMatchingParentDeviceFromDBAndSetVolatileAddress(BluetoothDevice btDevice) {
        String expectedSuffix = btDevice.getName().replace("Pebble-LE ", "").replace("Pebble Time LE ", "");
        String expectedSuffix2 = expectedSuffix.substring(0, 2) + ":" + expectedSuffix.substring(2);
        LOG.info("Trying to find a Pebble with BT address suffix " + expectedSuffix2);
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                DeviceDao deviceDao = session.getDeviceDao();
                Query<Device> query = deviceDao.queryBuilder().where(DeviceDao.Properties.TypeName.m411eq("PEBBLE"), DeviceDao.Properties.Identifier.like(ActivitySummaryEntries.UNIT_PERCENTAGE + expectedSuffix2)).build();
                List<Device> devices = query.list();
                if (devices.size() == 0) {
                    C2505GB.toast("Please pair your non-LE Pebble before pairing the LE one", 0, 1);
                    onBondingComplete(false);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    return null;
                }
                if (devices.size() > 1) {
                    C2505GB.toast("Can not match this Pebble LE to a unique device", 0, 1);
                    onBondingComplete(false);
                    if (dbHandler != null) {
                        dbHandler.close();
                    }
                    return null;
                }
                GBDevice gbDevice = DeviceHelper.getInstance().toGBDevice(devices.get(0));
                gbDevice.setVolatileAddress(btDevice.getAddress());
                if (dbHandler != null) {
                    dbHandler.close();
                }
                return gbDevice;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getString(C1661R.string.error_retrieving_devices_database), 0, 3, e);
            onBondingComplete(false);
            return null;
        }
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void onBondingComplete(boolean success) {
        unregisterBroadcastReceivers();
        if (success) {
            startActivity(new Intent(this, (Class<?>) ControlCenterv2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
        } else {
            startActivity(new Intent(this, (Class<?>) DiscoveryActivityV2.class).setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL));
        }
        if (!BondingUtil.isLePebble(getCurrentTarget().getDevice()) && success) {
            BondingUtil.attemptToFirstConnect(getCurrentTarget().getDevice());
        }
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
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        BondingUtil.handleActivityResult(this, requestCode, resultCode, data);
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
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        registerBroadcastReceivers();
        super.onStart();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        registerBroadcastReceivers();
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        unregisterBroadcastReceivers();
        if (this.isPairing) {
            stopBonding();
        }
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        unregisterBroadcastReceivers();
        if (this.isPairing) {
            stopBonding();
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
        registerReceiver(this.bondingReceiver, new IntentFilter("android.bluetooth.device.action.BOND_STATE_CHANGED"));
    }

    @Override // id.icapps.savera.util.BondingInterface
    public Context getContext() {
        return this;
    }
}
