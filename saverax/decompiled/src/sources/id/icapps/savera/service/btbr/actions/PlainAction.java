package id.icapps.savera.service.btbr.actions;

import id.icapps.savera.service.btbr.BtBRAction;

/* loaded from: classes17.dex */
public abstract class PlainAction extends BtBRAction {
    @Override // id.icapps.savera.service.btbr.BtBRAction
    public boolean expectsResult() {
        return false;
    }

    @Override // id.icapps.savera.service.btbr.BtBRAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName();
    }
}
