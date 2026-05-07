package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import id.icapps.savera.service.btle.BtLEAction;

/* loaded from: classes3.dex */
public class RequestConnectionPriorityAction extends BtLEAction {
    private int priority;

    public RequestConnectionPriorityAction(int priority) {
        super(null);
        this.priority = priority;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        return gatt.requestConnectionPriority(this.priority);
    }
}
