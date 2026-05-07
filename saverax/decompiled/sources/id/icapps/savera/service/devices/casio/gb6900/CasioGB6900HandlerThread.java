package id.icapps.savera.service.devices.casio.gb6900;

import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class CasioGB6900HandlerThread extends GBDeviceIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CasioGB6900HandlerThread.class);
    private static final int TX_PERIOD = 60;
    private final CasioGB6900DeviceSupport mDeviceSupport;
    private boolean mQuit;
    private Calendar mTxTime;
    private final Object waitObject;

    public CasioGB6900HandlerThread(GBDevice gbDevice, Context context, CasioGB6900DeviceSupport deviceSupport) {
        super(gbDevice, context);
        this.waitObject = new Object();
        this.mTxTime = GregorianCalendar.getInstance();
        LOG.info("Initializing Casio Handler Thread");
        this.mQuit = false;
        this.mDeviceSupport = deviceSupport;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread, java.lang.Thread, java.lang.Runnable
    public void run() {
        this.mQuit = false;
        long waitTime = 60000;
        while (!this.mQuit) {
            if (waitTime > 0) {
                synchronized (this.waitObject) {
                    try {
                        this.waitObject.wait(waitTime);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            if (!this.mQuit) {
                GBDevice.State state = this.gbDevice.getState();
                if (state == GBDevice.State.NOT_CONNECTED || state == GBDevice.State.WAITING_FOR_RECONNECT) {
                    LOG.debug("Closing handler thread, state not connected or waiting for reconnect.");
                    quit();
                } else {
                    Calendar now = GregorianCalendar.getInstance();
                    if (now.compareTo(this.mTxTime) > 0) {
                        requestTxPowerLevel();
                    }
                    Calendar now2 = GregorianCalendar.getInstance();
                    waitTime = this.mTxTime.getTimeInMillis() - now2.getTimeInMillis();
                }
            } else {
                return;
            }
        }
    }

    public void requestTxPowerLevel() {
        try {
            this.mDeviceSupport.readTxPowerLevel();
        } catch (Exception e) {
        }
        this.mTxTime = GregorianCalendar.getInstance();
        this.mTxTime.add(13, 60);
        synchronized (this.waitObject) {
            this.waitObject.notify();
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public void quit() {
        LOG.info("CasioGB6900HandlerThread: Quit Handler Thread");
        this.mQuit = true;
        synchronized (this.waitObject) {
            this.waitObject.notify();
        }
    }
}
