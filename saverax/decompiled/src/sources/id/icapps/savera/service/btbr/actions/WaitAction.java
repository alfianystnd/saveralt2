package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;

/* loaded from: classes17.dex */
public class WaitAction extends PlainAction {
    private final int mMillis;

    public WaitAction(int millis) {
        this.mMillis = millis;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket socket) {
        try {
            Thread.sleep(this.mMillis);
            return true;
        } catch (InterruptedException e) {
            return false;
        }
    }
}
