package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic;

/* loaded from: classes12.dex */
public abstract class XiaomiConnectionSupport {
    public abstract boolean connect();

    public abstract void dispose();

    public abstract void onUploadProgress(int i, int i2, boolean z);

    public abstract void runOnQueue(String str, Runnable runnable);

    public abstract void sendCommand(String str, XiaomiProto.Command command);

    public abstract void sendDataChunk(String str, byte[] bArr, XiaomiCharacteristic.SendCallback sendCallback);

    public abstract void setContext(GBDevice gBDevice, BluetoothAdapter bluetoothAdapter, Context context);

    public void onAuthSuccess() {
    }

    public void setAutoReconnect(boolean enabled) {
    }
}
