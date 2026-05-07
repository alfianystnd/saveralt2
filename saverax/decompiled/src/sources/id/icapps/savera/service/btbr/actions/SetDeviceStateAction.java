package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes17.dex */
public class SetDeviceStateAction extends PlainAction {
    private final Context context;
    private final GBDevice device;
    private final GBDevice.State deviceState;

    public SetDeviceStateAction(GBDevice device, GBDevice.State deviceState, Context context) {
        this.device = device;
        this.deviceState = deviceState;
        this.context = context;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket socket) {
        this.device.setState(this.deviceState);
        this.device.sendDeviceUpdateIntent(getContext(), GBDevice.DeviceUpdateSubject.DEVICE_STATE);
        return true;
    }

    public Context getContext() {
        return this.context;
    }

    @Override // id.icapps.savera.service.btbr.actions.PlainAction, id.icapps.savera.service.btbr.BtBRAction
    public String toString() {
        return super.toString() + " to " + this.deviceState;
    }
}
