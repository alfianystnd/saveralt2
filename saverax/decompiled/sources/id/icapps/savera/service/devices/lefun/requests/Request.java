package id.icapps.savera.service.devices.lefun.requests;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.lefun.LefunConstants;
import id.icapps.savera.service.btle.AbstractBTLEOperation;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public abstract class Request extends AbstractBTLEOperation<LefunDeviceSupport> {
    protected TransactionBuilder builder;
    private Logger logger;
    protected boolean removeAfterHandling;

    public abstract byte[] createRequest();

    public abstract int getCommandId();

    /* JADX INFO: Access modifiers changed from: protected */
    public Request(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support);
        this.removeAfterHandling = true;
        this.logger = LoggerFactory.getLogger(getName());
        this.builder = builder;
    }

    public TransactionBuilder getTransactionBuilder() {
        return this.builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        BluetoothGattCharacteristic characteristic = getSupport().getCharacteristic(LefunConstants.UUID_CHARACTERISTIC_LEFUN_WRITE);
        this.builder.write(characteristic, createRequest());
        if (isSelfQueue()) {
            getSupport().performConnected(this.builder.getTransaction());
        }
    }

    public void handleResponse(byte[] data) {
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation, id.icapps.savera.service.btle.BTLEOperation
    public String getName() {
        Class thisClass = getClass();
        while (thisClass.isAnonymousClass()) {
            thisClass = thisClass.getSuperclass();
        }
        return thisClass.getSimpleName();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void log(String message) {
        this.logger.debug(message);
    }

    public boolean isSelfQueue() {
        return false;
    }

    public boolean expectsResponse() {
        return true;
    }

    public boolean shouldRemoveAfterHandling() {
        return this.removeAfterHandling;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void reportFailure(String message) {
        C2505GB.toast(getContext(), message, 0, 3);
    }
}
