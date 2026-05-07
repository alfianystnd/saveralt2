package id.icapps.savera.service.btbr.actions;

import android.bluetooth.BluetoothSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public abstract class AbortTransactionAction extends PlainAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbortTransactionAction.class);

    protected abstract boolean shouldAbort();

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean run(BluetoothSocket socket) {
        if (shouldAbort()) {
            LOG.info("Aborting transaction because abort criteria met.");
            return false;
        }
        return true;
    }

    @Override // id.icapps.savera.service.btbr.actions.PlainAction, id.icapps.savera.service.btbr.BtBRAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName() + ": aborting? " + shouldAbort();
    }
}
