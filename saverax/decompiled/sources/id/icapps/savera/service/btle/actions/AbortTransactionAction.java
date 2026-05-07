package id.icapps.savera.service.btle.actions;

import android.bluetooth.BluetoothGatt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public abstract class AbortTransactionAction extends PlainAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbortTransactionAction.class);

    protected abstract boolean shouldAbort();

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean run(BluetoothGatt gatt) {
        if (shouldAbort()) {
            LOG.info("Aborting transaction because abort criteria met.");
            return false;
        }
        return true;
    }

    @Override // id.icapps.savera.service.btle.actions.PlainAction, id.icapps.savera.service.btle.BtLEAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName() + ": aborting? " + shouldAbort();
    }
}
