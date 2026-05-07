package id.icapps.savera.service.devices.miband;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.actions.AbortTransactionAction;

/* loaded from: classes9.dex */
public class CheckAuthenticationNeededAction extends AbortTransactionAction {
    private final GBDevice mDevice;

    public CheckAuthenticationNeededAction(GBDevice device) {
        this.mDevice = device;
    }

    @Override // id.icapps.savera.service.btle.actions.AbortTransactionAction
    protected boolean shouldAbort() {
        switch (this.mDevice.getState()) {
            case AUTHENTICATION_REQUIRED:
            case AUTHENTICATING:
                return true;
            default:
                return false;
        }
    }
}
