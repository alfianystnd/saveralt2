package id.icapps.savera.service.btbr;

import java.util.ArrayList;
import java.util.List;
import p010j$.util.DesugarCollections;

/* loaded from: classes8.dex */
public class Transaction extends AbstractTransaction {
    private final List<BtBRAction> mActions;
    private SocketCallback socketCallback;

    public Transaction(String taskName) {
        super(taskName);
        this.mActions = new ArrayList(4);
    }

    public void add(BtBRAction action) {
        this.mActions.add(action);
    }

    public List<BtBRAction> getActions() {
        return DesugarCollections.unmodifiableList(this.mActions);
    }

    public boolean isEmpty() {
        return this.mActions.isEmpty();
    }

    public void setCallback(SocketCallback callback) {
        this.socketCallback = callback;
    }

    public SocketCallback getSocketCallback() {
        return this.socketCallback;
    }

    @Override // id.icapps.savera.service.btbr.AbstractTransaction
    public int getActionCount() {
        return this.mActions.size();
    }
}
