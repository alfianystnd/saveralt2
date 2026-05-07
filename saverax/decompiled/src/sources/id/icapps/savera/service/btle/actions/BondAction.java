package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BondingInterface;
import id.icapps.savera.util.BondingUtil;

/* loaded from: classes3.dex */
public class BondAction extends PlainAction implements BondingInterface {
    private String mMacAddress;
    private final BroadcastReceiver pairingReceiver = BondingUtil.getPairingReceiver(this);
    private final BroadcastReceiver bondingReceiver = BondingUtil.getBondingReceiver(this);

    @Override // id.icapps.savera.util.BondingInterface
    public void onBondingComplete(boolean success) {
        unregisterBroadcastReceivers();
    }

    @Override // id.icapps.savera.util.BondingInterface
    public GBDeviceCandidate getCurrentTarget() {
        return null;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public String getMacAddress() {
        return this.mMacAddress;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public boolean getAttemptToConnect() {
        return false;
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void unregisterBroadcastReceivers() {
        AndroidUtils.safeUnregisterBroadcastReceiver(LocalBroadcastManager.getInstance(GBApplication.getContext()), this.pairingReceiver);
        AndroidUtils.safeUnregisterBroadcastReceiver(GBApplication.getContext(), this.bondingReceiver);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public void registerBroadcastReceivers() {
        LocalBroadcastManager.getInstance(GBApplication.getContext()).registerReceiver(this.pairingReceiver, new IntentFilter(GBDevice.ACTION_DEVICE_CHANGED));
        ContextCompat.registerReceiver(getContext(), this.bondingReceiver, new IntentFilter("android.bluetooth.device.action.BOND_STATE_CHANGED"), 2);
    }

    @Override // id.icapps.savera.util.BondingInterface
    public Context getContext() {
        return GBApplication.getContext();
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        this.mMacAddress = gatt.getDevice().getAddress();
        BondingUtil.tryBondThenComplete(this, gatt.getDevice(), gatt.getDevice().getAddress());
        return true;
    }
}
