package id.icapps.savera.service.btle;

import java.util.ArrayList;
import java.util.List;
import p010j$.util.DesugarCollections;

/* loaded from: classes11.dex */
public class Transaction extends AbstractTransaction {
    private GattCallback gattCallback;
    private final List<BtLEAction> mActions;
    private boolean modifyGattCallback;

    public Transaction(String taskName) {
        super(taskName);
        this.mActions = new ArrayList(4);
    }

    public void add(BtLEAction action) {
        this.mActions.add(action);
    }

    public List<BtLEAction> getActions() {
        return DesugarCollections.unmodifiableList(this.mActions);
    }

    public boolean isEmpty() {
        return this.mActions.isEmpty();
    }

    public void setCallback(GattCallback callback) {
        this.gattCallback = callback;
        this.modifyGattCallback = true;
    }

    public GattCallback getGattCallback() {
        return this.gattCallback;
    }

    public boolean isModifyGattCallback() {
        return this.modifyGattCallback;
    }

    @Override // id.icapps.savera.service.btle.AbstractTransaction
    public int getActionCount() {
        return this.mActions.size();
    }
}
