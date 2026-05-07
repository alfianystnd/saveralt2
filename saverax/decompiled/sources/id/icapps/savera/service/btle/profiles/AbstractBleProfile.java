package id.icapps.savera.service.btle.profiles;

import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.content.Intent;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.AbstractGattCallback;
import id.icapps.savera.service.btle.BtLEQueue;
import id.icapps.savera.service.btle.TransactionBuilder;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import p010j$.util.DesugarCollections;

/* loaded from: classes5.dex */
public abstract class AbstractBleProfile<T extends AbstractBTLEDeviceSupport> extends AbstractGattCallback {
    private List<IntentListener> listeners = new ArrayList(1);
    private final T mSupport;

    public AbstractBleProfile(T support) {
        this.mSupport = support;
    }

    public void addListener(IntentListener listener) {
        if (listener != null && !this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
    }

    public boolean removeListener(IntentListener listener) {
        return this.listeners.remove(listener);
    }

    protected List<IntentListener> getListeners() {
        return DesugarCollections.unmodifiableList(this.listeners);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void notify(Intent intent) {
        for (IntentListener listener : this.listeners) {
            listener.notify(intent);
        }
    }

    public TransactionBuilder performInitialized(String taskName) throws IOException {
        TransactionBuilder builder = this.mSupport.performInitialized(taskName);
        builder.setCallback(this);
        return builder;
    }

    public Context getContext() {
        return this.mSupport.getContext();
    }

    protected GBDevice getDevice() {
        return this.mSupport.getDevice();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BluetoothGattCharacteristic getCharacteristic(UUID uuid) {
        return this.mSupport.getCharacteristic(uuid);
    }

    protected BtLEQueue getQueue() {
        return this.mSupport.getQueue();
    }

    public void enableNotify(TransactionBuilder builder, boolean enable) {
    }
}
