package id.icapps.savera.service;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.devices.EventHandler;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes14.dex */
public interface DeviceSupport extends EventHandler {
    boolean connect();

    boolean connectFirstTime();

    String customStringFilter(String str);

    void dispose();

    boolean getAutoReconnect();

    BluetoothAdapter getBluetoothAdapter();

    Context getContext();

    GBDevice getDevice();

    boolean getScanReconnect();

    boolean isConnected();

    void setAutoReconnect(boolean z);

    void setContext(GBDevice gBDevice, BluetoothAdapter bluetoothAdapter, Context context);

    void setScanReconnect(boolean z);

    boolean useAutoConnect();
}
