package id.icapps.savera.service.devices.miband.operations;

import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;

/* loaded from: classes17.dex */
public abstract class AbstractMiBandOperation<T extends AbstractBTLEDeviceSupport> extends AbstractBTLEOperation<T> {
    protected abstract void enableNeededNotifications(TransactionBuilder transactionBuilder, boolean z);

    protected abstract void enableOtherNotifications(TransactionBuilder transactionBuilder, boolean z);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractMiBandOperation(T support) {
        super(support);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void prePerform() throws IOException {
        super.prePerform();
        getDevice().setBusyTask("Operation starting...");
        TransactionBuilder builder = performInitialized("disabling some notifications");
        enableOtherNotifications(builder, false);
        enableNeededNotifications(builder, true);
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    public void operationFinished() {
        this.operationStatus = OperationStatus.FINISHED;
        if (getDevice() != null && getDevice().isConnected()) {
            unsetBusy();
            try {
                TransactionBuilder builder = performInitialized("reenabling disabled notifications");
                handleFinished(builder);
                builder.setCallback(null);
                builder.queue(getQueue());
            } catch (IOException ex) {
                C2505GB.toast(getContext(), "Error enabling Mi Band notifications, you may need to connect and disconnect", 1, 3, ex);
            }
        }
    }

    private void handleFinished(TransactionBuilder builder) {
        enableNeededNotifications(builder, false);
        enableOtherNotifications(builder, true);
    }
}
