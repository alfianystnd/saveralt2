package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes17.dex */
public class SetDeviceBusyAction extends PlainAction {
    private final String busyTask;
    private final Context context;
    private final GBDevice device;

    public SetDeviceBusyAction(GBDevice device, String busyTask, Context context) {
        this.device = device;
        this.busyTask = busyTask;
        this.context = context;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket socket) {
        this.device.setBusyTask(this.busyTask);
        this.device.sendDeviceUpdateIntent(this.context);
        return true;
    }

    @Override // id.icapps.savera.service.btbr.actions.PlainAction, id.icapps.savera.service.btbr.BtBRAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getName() + ": " + this.busyTask;
    }
}
