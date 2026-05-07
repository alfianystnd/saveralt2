package id.icapps.savera.service.devices.huami;

import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation;

/* loaded from: classes9.dex */
public abstract class AbstractHuamiOperation extends AbstractMiBandOperation<HuamiSupport> {
    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractHuamiOperation(HuamiSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableOtherNotifications(TransactionBuilder builder, boolean enable) {
    }
}
