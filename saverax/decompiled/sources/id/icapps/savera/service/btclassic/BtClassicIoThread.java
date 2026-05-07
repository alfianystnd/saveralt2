package id.icapps.savera.service.btclassic;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.ParcelUuid;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketTimeoutException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public abstract class BtClassicIoThread extends GBDeviceIoThread {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BtClassicIoThread.class);
    private BluetoothAdapter mBtAdapter;
    private BluetoothSocket mBtSocket;
    private final AbstractSerialDeviceSupport mDeviceSupport;
    private InputStream mInStream;
    private boolean mIsConnected;
    private OutputStream mOutStream;
    private final GBDeviceProtocol mProtocol;
    private boolean mQuit;

    protected abstract byte[] parseIncoming(InputStream inputStream) throws IOException;

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public void quit() {
        this.mQuit = true;
        if (this.mBtSocket != null) {
            try {
                this.mBtSocket.close();
            } catch (IOException e) {
                LOG.error(e.getMessage());
            }
        }
    }

    public BtClassicIoThread(GBDevice gbDevice, Context context, GBDeviceProtocol deviceProtocol, AbstractSerialDeviceSupport deviceSupport, BluetoothAdapter btAdapter) {
        super(gbDevice, context);
        this.mBtAdapter = null;
        this.mBtSocket = null;
        this.mInStream = null;
        this.mOutStream = null;
        this.mQuit = false;
        this.mIsConnected = false;
        this.mProtocol = deviceProtocol;
        this.mDeviceSupport = deviceSupport;
        this.mBtAdapter = btAdapter;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    public synchronized void write(byte[] bytes) {
        if (bytes == null) {
            return;
        }
        if (this.mOutStream == null) {
            LOG.error("mOutStream is null");
            return;
        }
        LOG.debug("writing: {}", C2505GB.hexdump(bytes, 0, bytes.length));
        try {
            this.mOutStream.write(bytes);
            this.mOutStream.flush();
        } catch (IOException e) {
            LOG.error("Error writing.", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread, java.lang.Thread, java.lang.Runnable
    public void run() {
        this.mIsConnected = connect();
        if (!this.mIsConnected) {
            setUpdateState(GBDevice.State.NOT_CONNECTED);
            return;
        }
        this.mQuit = false;
        while (!this.mQuit) {
            LOG.info("Ready for a new message exchange.");
            try {
                GBDeviceEvent[] deviceEvents = this.mProtocol.decodeResponse(parseIncoming(this.mInStream));
                if (deviceEvents == null) {
                    LOG.info("unhandled message");
                } else {
                    for (GBDeviceEvent deviceEvent : deviceEvents) {
                        if (deviceEvent != null) {
                            this.mDeviceSupport.evaluateGBDeviceEvent(deviceEvent);
                        }
                    }
                }
            } catch (SocketTimeoutException e) {
                LOG.debug("socket timeout, we can't help but ignore this");
            } catch (IOException e2) {
                LOG.info(e2.getMessage());
                this.mIsConnected = false;
                this.mBtSocket = null;
                this.mInStream = null;
                this.mOutStream = null;
                LOG.info("Bluetooth socket closed, will quit IO Thread");
            }
        }
        this.mIsConnected = false;
        if (this.mBtSocket != null) {
            try {
                this.mBtSocket.close();
            } catch (IOException e3) {
                LOG.error(e3.getMessage());
            }
            this.mBtSocket = null;
        }
        setUpdateState(GBDevice.State.NOT_CONNECTED);
    }

    @Override // id.icapps.savera.service.serial.GBDeviceIoThread
    protected boolean connect() {
        GBDevice.State originalState = this.gbDevice.getState();
        setUpdateState(GBDevice.State.CONNECTING);
        try {
            BluetoothDevice btDevice = this.mBtAdapter.getRemoteDevice(this.gbDevice.getAddress());
            ParcelUuid[] uuids = btDevice.getUuids();
            if (uuids == null) {
                LOG.warn("Device provided no UUIDs to connect to, giving up: " + this.gbDevice);
                return false;
            }
            for (ParcelUuid uuid : uuids) {
                LOG.info("found service UUID " + uuid);
            }
            this.mBtSocket = btDevice.createRfcommSocketToServiceRecord(getUuidToConnect(uuids));
            this.mBtSocket.connect();
            this.mInStream = this.mBtSocket.getInputStream();
            this.mOutStream = this.mBtSocket.getOutputStream();
            setUpdateState(GBDevice.State.CONNECTED);
            initialize();
            return true;
        } catch (IOException e) {
            LOG.error("Server socket cannot be started.", (Throwable) e);
            setUpdateState(originalState);
            this.mInStream = null;
            this.mOutStream = null;
            this.mBtSocket = null;
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void initialize() {
        write(this.mProtocol.encodeSetTime());
        setUpdateState(GBDevice.State.INITIALIZED);
    }

    protected UUID getUuidToConnect(ParcelUuid[] uuids) {
        return uuids[0].getUuid();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setUpdateState(GBDevice.State state) {
        this.gbDevice.setState(state);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
    }
}
