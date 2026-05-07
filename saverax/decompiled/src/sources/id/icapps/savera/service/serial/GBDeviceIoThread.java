package id.icapps.savera.service.serial;

import android.content.Context;
import id.icapps.savera.impl.GBDevice;

/* loaded from: classes16.dex */
public abstract class GBDeviceIoThread extends Thread {
    private final Context context;
    protected final GBDevice gbDevice;

    public GBDeviceIoThread(GBDevice gbDevice, Context context) {
        this.gbDevice = gbDevice;
        this.context = context;
    }

    public Context getContext() {
        return this.context;
    }

    public GBDevice getDevice() {
        return this.gbDevice;
    }

    protected boolean connect() {
        return false;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
    }

    public synchronized void write(byte[] bytes) {
    }

    public void quit() {
    }
}
