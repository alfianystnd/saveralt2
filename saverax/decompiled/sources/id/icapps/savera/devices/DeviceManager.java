package id.icapps.savera.devices;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarCollections;

/* loaded from: classes3.dex */
public class DeviceManager {
    public static final String ACTION_DEVICES_CHANGED = "id.icapps.savera.devices.devicemanager.action.devices_changed";
    public static final String ACTION_REFRESH_DEVICELIST = "id.icapps.savera.devices.devicemanager.action.set_version";
    public static final String BLUETOOTH_DEVICE_ACTION_ALIAS_CHANGED = "android.bluetooth.device.action.ALIAS_CHANGED";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceManager.class);
    private final Context context;
    private final List<GBDevice> deviceList = new ArrayList();
    private List<GBDevice> selectedDevices = new ArrayList();
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.DeviceManager.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            switch (action.hashCode()) {
                case -1611344103:
                    if (action.equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 1038902782:
                    if (action.equals(DeviceManager.ACTION_REFRESH_DEVICELIST)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1174571750:
                    if (action.equals(DeviceManager.BLUETOOTH_DEVICE_ACTION_ALIAS_CHANGED)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 2047137119:
                    if (action.equals("android.bluetooth.device.action.NAME_CHANGED")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 2116862345:
                    if (action.equals("android.bluetooth.device.action.BOND_STATE_CHANGED")) {
                        c = 1;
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
                case 1:
                    DeviceManager.this.refreshPairedDevices();
                    return;
                case 2:
                case 3:
                    BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    String newName = intent.getStringExtra("android.bluetooth.device.extra.NAME");
                    if (device != null) {
                        DeviceManager.this.updateDeviceName(device, newName);
                        return;
                    }
                    return;
                case 4:
                    GBDevice dev = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                    if (dev.getAddress() != null) {
                        int index = DeviceManager.this.deviceList.indexOf(dev);
                        if (index >= 0) {
                            ((GBDevice) DeviceManager.this.deviceList.get(index)).copyFromDevice(dev);
                        } else {
                            DeviceManager.this.deviceList.add(dev);
                        }
                        if (dev.isInitialized()) {
                            try {
                                DBHandler dbHandler = GBApplication.acquireDB();
                                try {
                                    DBHelper.getDevice(dev, dbHandler.getDaoSession());
                                    if (dbHandler != null) {
                                        dbHandler.close();
                                    }
                                } finally {
                                }
                            } catch (Exception e) {
                            }
                        }
                    }
                    DeviceManager.this.updateSelectedDevice(dev);
                    DeviceManager.this.refreshPairedDevices();
                    return;
                default:
                    return;
            }
        }
    };

    public DeviceManager(Context context) {
        this.context = context;
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(ACTION_REFRESH_DEVICELIST);
        filterLocal.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        filterLocal.addAction("android.bluetooth.device.action.BOND_STATE_CHANGED");
        LocalBroadcastManager.getInstance(context).registerReceiver(this.mReceiver, filterLocal);
        IntentFilter filterGlobal = new IntentFilter();
        filterGlobal.addAction("android.bluetooth.device.action.NAME_CHANGED");
        filterGlobal.addAction(BLUETOOTH_DEVICE_ACTION_ALIAS_CHANGED);
        filterGlobal.addAction("android.bluetooth.device.action.BOND_STATE_CHANGED");
        ContextCompat.registerReceiver(context, this.mReceiver, filterGlobal, 2);
        refreshPairedDevices();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeviceName(BluetoothDevice device, String newName) {
        for (GBDevice dev : this.deviceList) {
            if (device.getAddress().equals(dev.getAddress()) && !dev.getName().equals(newName)) {
                dev.setName(newName);
                notifyDevicesChanged();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSelectedDevice(GBDevice dev) {
        this.selectedDevices.clear();
        for (GBDevice device : this.deviceList) {
            if (device.isInitialized()) {
                this.selectedDevices.add(device);
            }
        }
        C2505GB.updateNotification(this.selectedDevices, this.context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshPairedDevices() {
        Set<GBDevice> availableDevices = DeviceHelper.getInstance().getAvailableDevices(this.context);
        this.deviceList.retainAll(availableDevices);
        for (GBDevice availableDevice : availableDevices) {
            if (!this.deviceList.contains(availableDevice)) {
                this.deviceList.add(availableDevice);
            }
        }
        Collections.sort(this.deviceList, new Comparator<GBDevice>() { // from class: id.icapps.savera.devices.DeviceManager.2
            @Override // java.util.Comparator
            public int compare(GBDevice lhs, GBDevice rhs) {
                if (rhs.getStateOrdinal() - lhs.getStateOrdinal() == 0) {
                    return Collator.getInstance().compare(lhs.getAliasOrName(), rhs.getAliasOrName());
                }
                return rhs.getStateOrdinal() - lhs.getStateOrdinal();
            }
        });
        notifyDevicesChanged();
    }

    public List<GBDevice> getDevices() {
        return DesugarCollections.unmodifiableList(this.deviceList);
    }

    public GBDevice getDeviceByAddress(String address) {
        for (GBDevice device : this.deviceList) {
            if (device.getAddress().compareToIgnoreCase(address) == 0) {
                return device;
            }
        }
        return null;
    }

    public List<GBDevice> getSelectedDevices() {
        return this.selectedDevices;
    }

    private void notifyDevicesChanged() {
        LocalBroadcastManager.getInstance(this.context).sendBroadcast(new Intent(ACTION_DEVICES_CHANGED));
    }
}
