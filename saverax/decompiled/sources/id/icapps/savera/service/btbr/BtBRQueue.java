package id.icapps.savera.service.btbr;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public final class BtBRQueue {
    public static final int HANDLER_SUBJECT_CONNECT = 0;
    public static final int HANDLER_SUBJECT_PERFORM_TRANSACTION = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BtBRQueue.class);
    private BluetoothAdapter mBtAdapter;
    private final int mBufferSize;
    private final SocketCallback mCallback;
    private final Context mContext;
    private volatile boolean mDisposed;
    private final GBDevice mGbDevice;
    private final UUID mService;
    private final Handler mWriteHandler;
    private BluetoothSocket mBtSocket = null;
    private final HandlerThread mWriteHandlerThread = new HandlerThread("Write Thread", 10);
    private Thread readThread = new Thread("Read Thread") { // from class: id.icapps.savera.service.btbr.BtBRQueue.1
        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            byte[] buffer = new byte[BtBRQueue.this.mBufferSize];
            BtBRQueue.LOG.debug("Read thread started, entering loop");
            while (!BtBRQueue.this.mDisposed) {
                try {
                    int nRead = BtBRQueue.this.mBtSocket.getInputStream().read(buffer);
                    if (nRead != -1) {
                        BtBRQueue.LOG.debug("Received {} bytes: {}", Integer.valueOf(nRead), C2505GB.hexdump(buffer, 0, nRead));
                        try {
                            BtBRQueue.this.mCallback.onSocketRead(Arrays.copyOf(buffer, nRead));
                        } catch (Throwable ex) {
                            BtBRQueue.LOG.error("Failed to process received bytes in onSocketRead callback: ", ex);
                        }
                    } else {
                        throw new IOException("End of stream");
                    }
                } catch (IOException ex2) {
                    BtBRQueue.LOG.error("IO exception while reading message from socket, breaking out of read thread: ", (Throwable) ex2);
                }
            }
            BtBRQueue.LOG.debug("Exited read thread loop, disconnecting");
            GBApplication.deviceService(BtBRQueue.this.mGbDevice).disconnect();
        }
    };

    public BtBRQueue(BluetoothAdapter btAdapter, GBDevice gbDevice, Context context, SocketCallback socketCallback, UUID supportedService, int bufferSize) {
        this.mBtAdapter = null;
        this.mBtAdapter = btAdapter;
        this.mGbDevice = gbDevice;
        this.mContext = context;
        this.mCallback = socketCallback;
        this.mService = supportedService;
        this.mBufferSize = bufferSize;
        this.mWriteHandlerThread.start();
        LOG.debug("Write handler thread is prepared, creating write handler");
        this.mWriteHandler = new Handler(this.mWriteHandlerThread.getLooper()) { // from class: id.icapps.savera.service.btbr.BtBRQueue.2
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case 0:
                        try {
                            BtBRQueue.this.mBtSocket.connect();
                            BtBRQueue.LOG.info("Connected to RFCOMM socket for {}", BtBRQueue.this.mGbDevice.getName());
                            BtBRQueue.this.setDeviceConnectionState(GBDevice.State.CONNECTED);
                            BtBRQueue.this.readThread.setName(String.format(Locale.ENGLISH, "Read Thread for %s", BtBRQueue.this.mGbDevice.getName()));
                            BtBRQueue.this.mWriteHandlerThread.setName(String.format(Locale.ENGLISH, "Write Thread for %s", BtBRQueue.this.mGbDevice.getName()));
                            BtBRQueue.this.readThread.start();
                            BtBRQueue.this.onConnectionEstablished();
                            return;
                        } catch (IOException e) {
                            BtBRQueue.LOG.error("IO exception while establishing socket connection: ", (Throwable) e);
                            BtBRQueue.this.setDeviceConnectionState(GBDevice.State.NOT_CONNECTED);
                            return;
                        }
                    case 1:
                        try {
                            if (!BtBRQueue.this.isConnected()) {
                                BtBRQueue.LOG.debug("Not connected, updating device state to WAITING_FOR_RECONNECT");
                                BtBRQueue.this.setDeviceConnectionState(GBDevice.State.WAITING_FOR_RECONNECT);
                                return;
                            }
                            if (!(msg.obj instanceof Transaction)) {
                                BtBRQueue.LOG.error("msg.obj is not an instance of Transaction");
                                return;
                            }
                            Transaction transaction = (Transaction) msg.obj;
                            for (BtBRAction action : transaction.getActions()) {
                                if (BtBRQueue.LOG.isDebugEnabled()) {
                                    BtBRQueue.LOG.debug("About to run action: {}", action);
                                }
                                if (action.run(BtBRQueue.this.mBtSocket)) {
                                    BtBRQueue.LOG.debug("Action ok: {}", action);
                                } else {
                                    BtBRQueue.LOG.error("Action returned false, cancelling further actions in transaction: {}", action);
                                    return;
                                }
                            }
                            return;
                        } catch (Throwable ex) {
                            BtBRQueue.LOG.error("IO Write Thread died: " + ex.getMessage(), ex);
                            return;
                        }
                    default:
                        BtBRQueue.LOG.warn("Unhandled write handler message {}", Integer.valueOf(msg.what));
                        return;
                }
            }
        };
    }

    public boolean connect() {
        if (isConnected()) {
            LOG.warn("Ignoring connect() because already connected.");
            return false;
        }
        LOG.info("Attempting to connect to {} ({})", this.mGbDevice.getName(), this.mGbDevice.getAddress());
        this.mBtAdapter.cancelDiscovery();
        GBDevice.State originalState = this.mGbDevice.getState();
        setDeviceConnectionState(GBDevice.State.CONNECTING);
        try {
            BluetoothDevice btDevice = this.mBtAdapter.getRemoteDevice(this.mGbDevice.getAddress());
            this.mBtSocket = btDevice.createRfcommSocketToServiceRecord(this.mService);
            LOG.debug("Socket created, connecting in handler");
            this.mWriteHandler.sendMessageAtFrontOfQueue(this.mWriteHandler.obtainMessage(0));
            return true;
        } catch (IOException e) {
            LOG.error("Unable to connect to RFCOMM endpoint: ", (Throwable) e);
            setDeviceConnectionState(originalState);
            this.mBtSocket = null;
            return false;
        }
    }

    protected void onConnectionEstablished() {
        this.mCallback.onConnectionEstablished();
    }

    public void disconnect() {
        if (this.mWriteHandlerThread.isAlive()) {
            this.mWriteHandlerThread.quit();
        }
        if (this.mBtSocket != null && this.mBtSocket.isConnected()) {
            try {
                this.mBtSocket.close();
            } catch (IOException e) {
                LOG.error("IO exception while closing socket in disconnect(): ", (Throwable) e);
            }
        }
        this.mBtSocket = null;
        setDeviceConnectionState(GBDevice.State.NOT_CONNECTED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isConnected() {
        return this.mGbDevice.isConnected() && this.mBtSocket != null && this.mBtSocket.isConnected();
    }

    public void add(Transaction transaction) {
        LOG.debug("Adding transaction to looper message queue: {}", transaction);
        if (!transaction.isEmpty()) {
            this.mWriteHandler.obtainMessage(1, transaction).sendToTarget();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDeviceConnectionState(GBDevice.State newState) {
        LOG.debug("New device connection state: " + newState);
        this.mGbDevice.setState(newState);
        this.mGbDevice.sendDeviceUpdateIntent(this.mContext, GBDevice.DeviceUpdateSubject.CONNECTION_STATE);
    }

    public void dispose() {
        if (this.mDisposed) {
            return;
        }
        this.mDisposed = true;
        disconnect();
        if (this.readThread != null && this.readThread.isAlive()) {
            this.readThread.interrupt();
            this.readThread = null;
        }
    }
}
