package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;

/* loaded from: classes3.dex */
public class WaitAction extends PlainAction {
    private final int mMillis;

    public WaitAction(int millis) {
        this.mMillis = millis;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        try {
            Thread.sleep(this.mMillis);
            return true;
        } catch (InterruptedException e) {
            return false;
        }
    }
}
