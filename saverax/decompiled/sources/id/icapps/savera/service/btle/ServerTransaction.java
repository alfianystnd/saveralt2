package id.icapps.savera.service.btle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import p010j$.util.DesugarCollections;

/* loaded from: classes11.dex */
public class ServerTransaction extends AbstractTransaction {
    private GattServerCallback gattCallback;
    private final List<BtLEServerAction> mActions;

    public ServerTransaction(String taskName) {
        super(taskName);
        this.mActions = new ArrayList(4);
    }

    public void add(BtLEServerAction action) {
        this.mActions.add(action);
    }

    public List<BtLEServerAction> getActions() {
        return DesugarCollections.unmodifiableList(this.mActions);
    }

    public boolean isEmpty() {
        return this.mActions.isEmpty();
    }

    @Override // id.icapps.savera.service.btle.AbstractTransaction
    public String toString() {
        return String.format(Locale.US, "%s: Transaction task: %s with %d actions", getCreationTime(), getTaskName(), Integer.valueOf(this.mActions.size()));
    }

    public void setCallback(GattServerCallback callback) {
        this.gattCallback = callback;
    }

    public GattServerCallback getGattCallback() {
        return this.gattCallback;
    }

    @Override // id.icapps.savera.service.btle.AbstractTransaction
    public int getActionCount() {
        return this.mActions.size();
    }
}
