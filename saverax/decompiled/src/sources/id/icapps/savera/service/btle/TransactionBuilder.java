package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.actions.BondAction;
import id.icapps.savera.service.btle.actions.FunctionAction;
import id.icapps.savera.service.btle.actions.NotifyAction;
import id.icapps.savera.service.btle.actions.ReadAction;
import id.icapps.savera.service.btle.actions.RequestConnectionPriorityAction;
import id.icapps.savera.service.btle.actions.RequestMtuAction;
import id.icapps.savera.service.btle.actions.WaitAction;
import id.icapps.savera.service.btle.actions.WriteAction;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class TransactionBuilder {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TransactionBuilder.class);
    private boolean mQueued;
    private final Transaction mTransaction;

    public TransactionBuilder(String taskName) {
        this.mTransaction = new Transaction(taskName);
    }

    public TransactionBuilder read(BluetoothGattCharacteristic characteristic) {
        if (characteristic == null) {
            LOG.warn("Unable to read characteristic: null");
            return this;
        }
        ReadAction action = new ReadAction(characteristic);
        return add(action);
    }

    public TransactionBuilder write(BluetoothGattCharacteristic characteristic, byte[] data) {
        if (characteristic == null) {
            LOG.warn("Unable to write characteristic: null");
            return this;
        }
        WriteAction action = new WriteAction(characteristic, data);
        return add(action);
    }

    public TransactionBuilder writeChunkedData(BluetoothGattCharacteristic characteristic, byte[] data, int chunkSize) {
        int start = 0;
        while (start < data.length) {
            int end = start + chunkSize;
            if (end > data.length) {
                end = data.length;
            }
            WriteAction action = new WriteAction(characteristic, Arrays.copyOfRange(data, start, end));
            add(action);
            start += chunkSize;
        }
        return this;
    }

    public TransactionBuilder requestMtu(int mtu) {
        return add(new RequestMtuAction(mtu));
    }

    public TransactionBuilder requestConnectionPriority(int priority) {
        return add(new RequestConnectionPriorityAction(priority));
    }

    public TransactionBuilder bond() {
        BondAction action = new BondAction();
        return add(action);
    }

    public TransactionBuilder notify(BluetoothGattCharacteristic characteristic, boolean enable) {
        if (characteristic == null) {
            LOG.warn("Unable to notify characteristic: null");
            return this;
        }
        NotifyAction action = createNotifyAction(characteristic, enable);
        return add(action);
    }

    protected NotifyAction createNotifyAction(BluetoothGattCharacteristic characteristic, boolean enable) {
        return new NotifyAction(characteristic, enable);
    }

    public TransactionBuilder wait(int millis) {
        WaitAction action = new WaitAction(millis);
        return add(action);
    }

    public TransactionBuilder run(FunctionAction.Function function) {
        return add(new FunctionAction(function));
    }

    public TransactionBuilder add(BtLEAction action) {
        this.mTransaction.add(action);
        return this;
    }

    public void setCallback(GattCallback callback) {
        this.mTransaction.setCallback(callback);
    }

    public GattCallback getGattCallback() {
        return this.mTransaction.getGattCallback();
    }

    public void queue(BtLEQueue queue) {
        if (this.mQueued) {
            throw new IllegalStateException("This builder had already been queued. You must not reuse it.");
        }
        this.mQueued = true;
        queue.add(this.mTransaction);
    }

    public Transaction getTransaction() {
        return this.mTransaction;
    }

    public String getTaskName() {
        return this.mTransaction.getTaskName();
    }
}
