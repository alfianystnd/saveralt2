package id.icapps.savera.service.btbr.actions;

import id.icapps.savera.impl.GBDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class CheckInitializedAction extends AbortTransactionAction {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CheckInitializedAction.class);
    private final GBDevice device;

    public CheckInitializedAction(GBDevice gbDevice) {
        this.device = gbDevice;
    }

    @Override // id.icapps.savera.service.btbr.actions.AbortTransactionAction
    protected boolean shouldAbort() {
        boolean abort = this.device.isInitialized();
        if (abort) {
            LOG.info("Aborting device initialization, because already initialized: " + this.device);
        }
        return abort;
    }
}
