package id.icapps.savera.service.btle.actions;

import id.icapps.savera.service.btle.BtLEAction;

/* loaded from: classes3.dex */
public abstract class PlainAction extends BtLEAction {
    public PlainAction() {
        super(null);
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public boolean expectsResult() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.BtLEAction
    public String toString() {
        return getCreationTime() + ": " + getClass().getSimpleName();
    }
}
