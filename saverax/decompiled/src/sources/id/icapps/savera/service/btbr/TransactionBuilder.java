package id.icapps.savera.service.btbr;

import id.icapps.savera.service.btbr.actions.WaitAction;
import id.icapps.savera.service.btbr.actions.WriteAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class TransactionBuilder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TransactionBuilder.class);
    private boolean mQueued;
    private final Transaction mTransaction;

    public TransactionBuilder(String taskName) {
        this.mTransaction = new Transaction(taskName);
    }

    public TransactionBuilder write(byte[] data) {
        WriteAction action = new WriteAction(data);
        return add(action);
    }

    public TransactionBuilder wait(int millis) {
        WaitAction action = new WaitAction(millis);
        return add(action);
    }

    public TransactionBuilder add(BtBRAction action) {
        this.mTransaction.add(action);
        return this;
    }

    public void setCallback(SocketCallback callback) {
        this.mTransaction.setCallback(callback);
    }

    public void queue(BtBRQueue queue) {
        if (this.mQueued) {
            throw new IllegalStateException("This builder had already been queued. You must not reuse it.");
        }
        this.mQueued = true;
        queue.add(this.mTransaction);
    }

    public Transaction getTransaction() {
        return this.mTransaction;
    }
}
