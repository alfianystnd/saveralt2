package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import id.icapps.savera.service.btle.BtLEAction;

/* loaded from: classes3.dex */
public class RequestMtuAction extends BtLEAction {
    private int mtu;

    public RequestMtuAction(int mtu) {
        super(null);
        this.mtu = mtu;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        return gatt.requestMtu(this.mtu);
    }
}
