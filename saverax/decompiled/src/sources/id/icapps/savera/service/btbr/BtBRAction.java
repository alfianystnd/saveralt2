package id.icapps.savera.service.btbr;

import android.bluetooth.BluetoothSocket;
import id.icapps.savera.util.DateTimeUtils;
import java.util.Date;

/* loaded from: classes8.dex */
public abstract class BtBRAction {
    private final long creationTimestamp = System.currentTimeMillis();

    public abstract boolean expectsResult();

    public abstract boolean run(BluetoothSocket bluetoothSocket);

    /* JADX INFO: Access modifiers changed from: protected */
    public String getCreationTime() {
        return DateTimeUtils.formatDateTime(new Date(this.creationTimestamp));
    }

    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName();
    }
}
