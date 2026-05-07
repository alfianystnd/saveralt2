package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothDevice;
import id.icapps.savera.service.btle.actions.ServerResponseAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class ServerTransactionBuilder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ServerTransactionBuilder.class);
    private boolean mQueued;
    private final ServerTransaction mTransaction;

    public ServerTransactionBuilder(String taskName) {
        this.mTransaction = new ServerTransaction(taskName);
    }

    public ServerTransactionBuilder writeServerResponse(BluetoothDevice device, int requestId, int status, int offset, byte[] data) {
        if (device == null) {
            LOG.warn("Unable to write to device: null");
            return this;
        }
        ServerResponseAction action = new ServerResponseAction(device, requestId, status, offset, data);
        return add(action);
    }

    public ServerTransactionBuilder add(BtLEServerAction action) {
        this.mTransaction.add(action);
        return this;
    }

    public void setCallback(GattServerCallback callback) {
        this.mTransaction.setCallback(callback);
    }

    public GattServerCallback getGattCallback() {
        return this.mTransaction.getGattCallback();
    }

    public void queue(BtLEQueue queue) {
        if (this.mQueued) {
            throw new IllegalStateException("This builder had already been queued. You must not reuse it.");
        }
        this.mQueued = true;
        queue.add(this.mTransaction);
    }

    public ServerTransaction getTransaction() {
        return this.mTransaction;
    }

    public String getTaskName() {
        return this.mTransaction.getTaskName();
    }
}
