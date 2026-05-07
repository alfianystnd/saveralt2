package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;

/* loaded from: classes3.dex */
public class FunctionAction extends PlainAction {
    private Function function;

    /* loaded from: classes3.dex */
    public interface Function {
        void apply(BluetoothGatt bluetoothGatt);
    }

    public FunctionAction(Function function) {
        this.function = function;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        this.function.apply(gatt);
        return true;
    }

    @Override // id.icapps.savera.service.btle.actions.PlainAction, id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return false;
    }
}
