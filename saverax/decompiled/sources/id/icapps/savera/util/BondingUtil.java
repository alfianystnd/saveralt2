package id.icapps.savera.util;

import android.app.Activity;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class BondingUtil {
    private static final long DELAY_AFTER_BONDING = 1000;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BondingUtil.class);
    private static final int REQUEST_CODE = 1;
    public static final String STATE_DEVICE_CANDIDATE = "stateDeviceCandidate";

    public static BroadcastReceiver getPairingReceiver(final BondingInterface activity) {
        return new BroadcastReceiver() { // from class: id.icapps.savera.util.BondingUtil.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (GBDevice.ACTION_DEVICE_CHANGED.equals(intent.getAction())) {
                    GBDevice device = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    BondingUtil.LOG.debug("Pairing receiver: device changed: " + device);
                    if (BondingInterface.this.getMacAddress().equals(device.getAddress())) {
                        if (device.isInitialized()) {
                            BondingUtil.LOG.info("Device is initialized, finish things up");
                            BondingInterface.this.onBondingComplete(true);
                        } else if (device.isConnecting() || device.isInitializing()) {
                            BondingUtil.LOG.info("Still connecting/initializing device...");
                        }
                    }
                }
            }
        };
    }

    public static BroadcastReceiver getBondingReceiver(final BondingInterface bondingInterface) {
        return new BroadcastReceiver() { // from class: id.icapps.savera.util.BondingUtil.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.bluetooth.device.action.BOND_STATE_CHANGED".equals(intent.getAction())) {
                    BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    String bondingMacAddress = BondingInterface.this.getMacAddress();
                    BondingUtil.LOG.info("Bond state changed: " + device + ", state: " + device.getBondState() + ", expected address: " + bondingMacAddress);
                    if (bondingMacAddress != null && bondingMacAddress.equals(device.getAddress())) {
                        int bondState = intent.getIntExtra("android.bluetooth.device.extra.BOND_STATE", 10);
                        switch (bondState) {
                            case 10:
                                BondingUtil.LOG.info("Not bonded with " + device.getAddress() + ", attempting to connect anyway.");
                                if (BondingInterface.this.getAttemptToConnect()) {
                                    BondingUtil.attemptToFirstConnect(BondingInterface.this.getCurrentTarget().getDevice());
                                    return;
                                }
                                return;
                            case 11:
                                BondingUtil.LOG.info("Bonding in progress with " + device.getAddress());
                                return;
                            case 12:
                                BondingUtil.LOG.info("Bonded with " + device.getAddress());
                                if (!BondingUtil.isLePebble(device) && !BondingUtil.isPebble2(device) && BondingInterface.this.getAttemptToConnect()) {
                                    BondingUtil.attemptToFirstConnect(BondingInterface.this.getCurrentTarget().getDevice());
                                    return;
                                }
                                return;
                            default:
                                BondingUtil.LOG.warn("Unknown bond state for device " + device.getAddress() + ": " + bondState);
                                BondingInterface.this.onBondingComplete(false);
                                return;
                        }
                    }
                }
            }
        };
    }

    public static void attemptToFirstConnect(final BluetoothDevice candidate) {
        Looper mainLooper = Looper.getMainLooper();
        new Handler(mainLooper).postDelayed(new Runnable() { // from class: id.icapps.savera.util.BondingUtil.3
            @Override // java.lang.Runnable
            public void run() {
                GBApplication.deviceService().disconnect();
                GBDevice device = DeviceHelper.getInstance().toSupportedDevice(candidate);
                BondingUtil.connectToGBDevice(device);
            }
        }, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void connectToGBDevice(GBDevice device) {
        if (device != null) {
            GBApplication.deviceService(device).connect(true);
        } else {
            C2505GB.toast("Unable to connect, can't recognize the device type", 1, 3);
        }
    }

    public static void connectThenComplete(BondingInterface bondingInterface, GBDeviceCandidate deviceCandidate) {
        GBDevice device = DeviceHelper.getInstance().toSupportedDevice(deviceCandidate);
        connectThenComplete(bondingInterface, device);
    }

    public static void connectThenComplete(BondingInterface bondingInterface, GBDevice device) {
        C2505GB.toast(bondingInterface.getContext(), bondingInterface.getContext().getString(C1661R.string.discovery_trying_to_connect_to, device.getName()), 0, 1);
        GBApplication.deviceService(device).disconnect();
        GBApplication.deviceService(device).connect(true);
        bondingInterface.onBondingComplete(true);
    }

    public static void initiateCorrectBonding(final BondingInterface bondingInterface, final GBDeviceCandidate deviceCandidate, DeviceCoordinator coordinator) {
        int bondingStyle = coordinator.getBondingStyle();
        if (bondingStyle == 0 || bondingStyle == 4) {
            return;
        }
        if (bondingStyle == 2) {
            new MaterialAlertDialogBuilder(bondingInterface.getContext()).setCancelable(true).setTitle((CharSequence) bondingInterface.getContext().getString(C1661R.string.discovery_pair_title, deviceCandidate.getName())).setMessage((CharSequence) bondingInterface.getContext().getString(C1661R.string.discovery_pair_question)).setPositiveButton((CharSequence) bondingInterface.getContext().getString(C1661R.string.discovery_yes_pair), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.BondingUtil.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    BondingUtil.tryBondThenComplete(BondingInterface.this, deviceCandidate.getDevice(), deviceCandidate.getMacAddress());
                }
            }).setNegativeButton(C1661R.string.discovery_dont_pair, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.BondingUtil.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    BondingUtil.connectThenComplete(BondingInterface.this, deviceCandidate);
                }
            }).show();
        } else {
            tryBondThenComplete(bondingInterface, deviceCandidate.getDevice(), deviceCandidate.getMacAddress());
        }
        LOG.debug("Bonding initiated");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void bluetoothBond(BondingInterface context, BluetoothDevice device) {
        if (device.createBond()) {
            LOG.info("Bonding in progress...");
            return;
        }
        LOG.error(String.format(Locale.getDefault(), "Bonding failed immediately! %1$s (%2$s) %3$d", device.getName(), device.getAddress(), Integer.valueOf(device.getType())));
        BluetoothClass bluetoothClass = device.getBluetoothClass();
        if (bluetoothClass != null) {
            LOG.error(String.format(Locale.getDefault(), "BluetoothClass: %1$s", bluetoothClass.toString()));
        }
        if (device.getBondState() == 12) {
            LOG.warn("For some reason the device is already bonded, but let's try first connect");
            attemptToFirstConnect(context.getCurrentTarget().getDevice());
        } else if (device.getBondState() == 11) {
            LOG.warn("Device is still bonding after an error");
        } else {
            LOG.warn("Bonding failed immediately and no bond was made");
            C2505GB.toast(context.getContext(), context.getContext().getString(C1661R.string.discovery_bonding_failed_immediately, device.getName()), 0, 3);
        }
    }

    public static void handleActivityResult(BondingInterface bondingInterface, int requestCode, int resultCode, Intent data) {
        BluetoothDevice deviceToPair;
        if (Build.VERSION.SDK_INT >= 26 && requestCode == 1 && resultCode == -1 && (deviceToPair = (BluetoothDevice) data.getParcelableExtra("android.companion.extra.DEVICE")) != null) {
            if (bondingInterface.getCurrentTarget().getDevice().getAddress().equals(deviceToPair.getAddress())) {
                if (deviceToPair.getBondState() != 12) {
                    bluetoothBond(bondingInterface, bondingInterface.getCurrentTarget().getDevice());
                    return;
                } else {
                    bondingInterface.onBondingComplete(true);
                    return;
                }
            }
            bondingInterface.onBondingComplete(false);
        }
    }

    public static boolean isLePebble(BluetoothDevice device) {
        return (device.getType() == 3 || device.getType() == 2) && (device.getName().startsWith("Pebble-LE ") || device.getName().startsWith("Pebble Time LE "));
    }

    public static boolean isPebble2(BluetoothDevice device) {
        return device.getType() == 2 && device.getName().startsWith("Pebble ") && !device.getName().startsWith("Pebble Time LE ");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void companionDeviceManagerBond(BondingInterface bondingInterface, BluetoothDevice device, String macAddress) {
        BluetoothDeviceFilter deviceFilter = new BluetoothDeviceFilter.Builder().setAddress(macAddress).build();
        AssociationRequest pairingRequest = new AssociationRequest.Builder().addDeviceFilter(deviceFilter).setSingleDevice(true).build();
        CompanionDeviceManager manager = (CompanionDeviceManager) bondingInterface.getContext().getSystemService("companiondevice");
        LOG.debug(String.format("Searching for %s associations", macAddress));
        for (String association : manager.getAssociations()) {
            LOG.debug(String.format("Already associated with: %s", association));
            if (association.equals(macAddress)) {
                LOG.info("The device has already been bonded through CompanionDeviceManager, using regular");
                bluetoothBond(bondingInterface, device);
                return;
            }
        }
        LOG.debug("Starting association request");
        manager.associate(pairingRequest, getCompanionDeviceManagerCallback(bondingInterface), (Handler) null);
    }

    public static void stopBluetoothBonding(BluetoothDevice device) {
        try {
            device.getClass().getMethod("cancelBondProcess", new Class[0]).invoke(device, new Object[0]);
        } catch (Throwable th) {
        }
    }

    public static void handleDeviceBonded(BondingInterface bondingInterface, GBDeviceCandidate deviceCandidate) {
        if (deviceCandidate == null) {
            LOG.error("deviceCandidate was null! Can't handle bonded device!");
        } else {
            C2505GB.toast(bondingInterface.getContext(), bondingInterface.getContext().getString(C1661R.string.discovery_successfully_bonded, deviceCandidate.getName()), 0, 1);
            connectThenComplete(bondingInterface, deviceCandidate);
        }
    }

    public static void tryBondThenComplete(BondingInterface bondingInterface, BluetoothDevice device, String macAddress) {
        bondingInterface.registerBroadcastReceivers();
        int bondState = device.getBondState();
        if (bondState == 11) {
            C2505GB.toast(bondingInterface.getContext(), bondingInterface.getContext().getString(C1661R.string.pairing_in_progress, device.getName(), device.getAddress()), 1, 1);
            return;
        }
        boolean contextIsActivity = bondingInterface.getContext() instanceof Activity;
        if (bondState == 12) {
            C2505GB.toast(bondingInterface.getContext().getString(C1661R.string.pairing_already_bonded, device.getName(), device.getAddress()), 0, 1);
            if (Build.VERSION.SDK_INT >= 26 && !isPebble2(device) && contextIsActivity) {
                askCompanionPairing(bondingInterface, device, macAddress);
                return;
            } else {
                attemptToFirstConnect(bondingInterface.getCurrentTarget().getDevice());
                return;
            }
        }
        C2505GB.toast(bondingInterface.getContext(), bondingInterface.getContext().getString(C1661R.string.pairing_creating_bond_with, device.getName(), device.getAddress()), 1, 1);
        if (Build.VERSION.SDK_INT >= 26 && !isPebble2(device) && contextIsActivity) {
            askCompanionPairing(bondingInterface, device, macAddress);
        } else if (isPebble2(device)) {
            attemptToFirstConnect(device);
        } else {
            bluetoothBond(bondingInterface, device);
        }
    }

    private static void askCompanionPairing(final BondingInterface bondingInterface, final BluetoothDevice device, final String macAddress) {
        new MaterialAlertDialogBuilder(bondingInterface.getContext()).setTitle(C1661R.string.companion_pairing_request_title).setMessage(C1661R.string.companion_pairing_request_description).setPositiveButton(C1661R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.BondingUtil$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BondingUtil.companionDeviceManagerBond(BondingInterface.this, device, macAddress);
            }
        }).setNegativeButton(C1661R.string.f361no, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.util.BondingUtil$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BondingUtil.bluetoothBond(BondingInterface.this, device);
            }
        }).show();
    }

    private static CompanionDeviceManager.Callback getCompanionDeviceManagerCallback(final BondingInterface bondingInterface) {
        return new CompanionDeviceManager.Callback() { // from class: id.icapps.savera.util.BondingUtil.6
            @Override // android.companion.CompanionDeviceManager.Callback
            public void onFailure(CharSequence error) {
                BondingUtil.LOG.error("Bonding failed immediately: {}", error);
                C2505GB.toast(BondingInterface.this.getContext(), BondingInterface.this.getContext().getString(C1661R.string.discovery_bonding_failed_immediately), 0, 3);
            }

            @Override // android.companion.CompanionDeviceManager.Callback
            public void onDeviceFound(IntentSender chooserLauncher) {
                try {
                    ActivityCompat.startIntentSenderForResult((Activity) BondingInterface.this.getContext(), chooserLauncher, 1, null, 0, 0, 0, null);
                } catch (IntentSender.SendIntentException e) {
                    BondingUtil.LOG.error(e.toString());
                }
            }
        };
    }
}
