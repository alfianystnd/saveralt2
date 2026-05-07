package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes3.dex */
public class SetDeviceBusyAction extends PlainAction {
    private final String busyTask;
    private final Context context;
    private final GBDevice device;

    public SetDeviceBusyAction(GBDevice device, String busyTask, Context context) {
        this.device = device;
        this.busyTask = busyTask;
        this.context = context;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        this.device.setBusyTask(this.busyTask);
        this.device.sendDeviceUpdateIntent(this.context);
        return true;
    }

    @Override // id.icapps.savera.service.btle.actions.PlainAction, id.icapps.savera.service.btle.BtLEAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getName() + ": " + this.busyTask;
    }
}
