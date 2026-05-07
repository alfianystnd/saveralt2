package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes3.dex */
public class SetDeviceStateAction extends PlainAction {
    private final Context context;
    private final GBDevice device;
    private final GBDevice.State deviceState;

    public SetDeviceStateAction(GBDevice device, GBDevice.State deviceState, Context context) {
        this.device = device;
        this.deviceState = deviceState;
        this.context = context;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        this.device.setState(this.deviceState);
        this.device.sendDeviceUpdateIntent(getContext(), GBDevice.DeviceUpdateSubject.DEVICE_STATE);
        return true;
    }

    public Context getContext() {
        return this.context;
    }

    @Override // id.icapps.savera.service.btle.actions.PlainAction, id.icapps.savera.service.btle.BtLEAction
    public String toString() {
        return super.toString() + " to " + this.deviceState;
    }
}
