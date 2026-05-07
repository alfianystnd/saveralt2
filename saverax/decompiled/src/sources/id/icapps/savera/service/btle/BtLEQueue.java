package id.icapps.savera.service.btle;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattServer;
import android.bluetooth.BluetoothGattServerCallback;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Logging;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.actions.WriteAction;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public final class BtLEQueue {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BtLEQueue.class);
    private final InternalGattCallback internalGattCallback;
    private final InternalGattServerCallback internalGattServerCallback;
    private volatile boolean mAbortServerTransaction;
    private volatile boolean mAbortTransaction;
    private boolean mAutoReconnect;
    private final BluetoothAdapter mBluetoothAdapter;
    private BluetoothGatt mBluetoothGatt;
    private BluetoothGattServer mBluetoothGattServer;
    private CountDownLatch mConnectionLatch;
    private final Context mContext;
    private volatile boolean mCrashed;
    private volatile boolean mDisposed;
    private final GBDevice mGbDevice;
    private final Set<BluetoothGattService> mSupportedServerServices;
    private BluetoothGattCharacteristic mWaitCharacteristic;
    private CountDownLatch mWaitForActionResultLatch;
    private CountDownLatch mWaitForServerActionResultLatch;
    private boolean scanReconnect;
    private final Object mGattMonitor = new Object();
    private final BlockingQueue<AbstractTransaction> mTransactions = new LinkedBlockingQueue();
    private volatile boolean mPauseTransaction = false;
    private boolean mImplicitGattCallbackModify = true;
    private boolean mSendWriteRequestResponse = false;
    private Thread dispatchThread = new Thread("Gadgetbridge GATT Dispatcher") { // from class: id.icapps.savera.service.btle.BtLEQueue.1
        /* JADX WARN: Multi-variable type inference failed */
        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            BtLEQueue.LOG.debug("Queue Dispatch Thread started.");
            while (!BtLEQueue.this.mDisposed && !BtLEQueue.this.mCrashed) {
                try {
                    AbstractTransaction abstractTransaction = (AbstractTransaction) BtLEQueue.this.mTransactions.take();
                    if (!BtLEQueue.this.isConnected()) {
                        BtLEQueue.LOG.debug("not connected, waiting for connection...");
                        BtLEQueue.this.internalGattCallback.reset();
                        BtLEQueue.this.mConnectionLatch = new CountDownLatch(1);
                        BtLEQueue.this.mConnectionLatch.await();
                        BtLEQueue.this.mConnectionLatch = null;
                    }
                    if (abstractTransaction instanceof ServerTransaction) {
                        ServerTransaction serverTransaction = (ServerTransaction) abstractTransaction;
                        BtLEQueue.this.internalGattServerCallback.setTransactionGattCallback(serverTransaction.getGattCallback());
                        BtLEQueue.this.mAbortServerTransaction = false;
                        Iterator<BtLEServerAction> it = serverTransaction.getActions().iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                break;
                            }
                            BtLEServerAction next = it.next();
                            if (BtLEQueue.this.mAbortServerTransaction) {
                                BtLEQueue.LOG.info("Aborting running server transaction");
                                break;
                            }
                            if (BtLEQueue.LOG.isDebugEnabled()) {
                                BtLEQueue.LOG.debug("About to run server action: " + next);
                            }
                            if (!next.run(BtLEQueue.this.mBluetoothGattServer)) {
                                BtLEQueue.LOG.error("Server action returned false: {}", next);
                                break;
                            } else if (next.expectsResult()) {
                                BtLEQueue.this.mWaitForServerActionResultLatch.await();
                                BtLEQueue.this.mWaitForServerActionResultLatch = null;
                                if (BtLEQueue.this.mAbortServerTransaction) {
                                    break;
                                }
                            }
                        }
                    }
                    if (abstractTransaction instanceof Transaction) {
                        Transaction transaction = (Transaction) abstractTransaction;
                        BtLEQueue.LOG.trace("Changing gatt callback for {}? {}", transaction.getTaskName(), Boolean.valueOf(transaction.isModifyGattCallback()));
                        if (BtLEQueue.this.mImplicitGattCallbackModify || transaction.isModifyGattCallback()) {
                            BtLEQueue.this.internalGattCallback.setTransactionGattCallback(transaction.getGattCallback());
                        }
                        BtLEQueue.this.mAbortTransaction = false;
                        Iterator<BtLEAction> it2 = transaction.getActions().iterator();
                        while (true) {
                            if (it2.hasNext()) {
                                BtLEAction next2 = it2.next();
                                if (BtLEQueue.this.mAbortTransaction) {
                                    BtLEQueue.LOG.info("Aborting running transaction");
                                    break;
                                }
                                while ((next2 instanceof WriteAction) && BtLEQueue.this.mPauseTransaction && !BtLEQueue.this.mAbortTransaction) {
                                    BtLEQueue.LOG.info("Pausing WriteAction");
                                    try {
                                        Thread.sleep(100L);
                                    } catch (Exception e) {
                                        BtLEQueue.LOG.info("Exception during pause: {}", (Throwable) e);
                                    }
                                }
                                BtLEQueue.this.mWaitCharacteristic = next2.getCharacteristic();
                                BtLEQueue.this.mWaitForActionResultLatch = new CountDownLatch(1);
                                if (BtLEQueue.LOG.isDebugEnabled()) {
                                    BtLEQueue.LOG.debug("About to run action: " + next2);
                                }
                                if (next2 instanceof GattListenerAction) {
                                    BtLEQueue.this.internalGattCallback.setTransactionGattCallback(((GattListenerAction) next2).getGattCallback());
                                }
                                if (!next2.run(BtLEQueue.this.mBluetoothGatt)) {
                                    BtLEQueue.LOG.error("Action returned false: {}", next2);
                                    break;
                                } else if (next2.expectsResult()) {
                                    BtLEQueue.this.mWaitForActionResultLatch.await();
                                    BtLEQueue.this.mWaitForActionResultLatch = null;
                                    if (BtLEQueue.this.mAbortTransaction) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                } catch (InterruptedException e2) {
                    BtLEQueue.this.mConnectionLatch = null;
                    BtLEQueue.LOG.debug("Thread interrupted");
                } catch (Throwable th) {
                    try {
                        BtLEQueue.LOG.error("Queue Dispatch Thread died", th);
                        BtLEQueue.this.mCrashed = true;
                        BtLEQueue.this.mConnectionLatch = null;
                    } finally {
                        BtLEQueue.this.mWaitForActionResultLatch = null;
                        BtLEQueue.this.mWaitCharacteristic = null;
                    }
                }
            }
            BtLEQueue.LOG.info("Queue Dispatch Thread terminated.");
        }
    };

    public BtLEQueue(BluetoothAdapter bluetoothAdapter, GBDevice gbDevice, GattCallback externalGattCallback, GattServerCallback externalGattServerCallback, Context context, Set<BluetoothGattService> supportedServerServices) {
        this.mBluetoothAdapter = bluetoothAdapter;
        this.mGbDevice = gbDevice;
        this.internalGattCallback = new InternalGattCallback(externalGattCallback);
        this.internalGattServerCallback = new InternalGattServerCallback(externalGattServerCallback);
        this.mContext = context;
        this.mSupportedServerServices = supportedServerServices;
        this.dispatchThread.start();
    }

    public void setAutoReconnect(boolean enable) {
        this.mAutoReconnect = enable;
    }

    public void setScanReconnect(boolean enable) {
        this.scanReconnect = enable;
    }

    public void setImplicitGattCallbackModify(boolean enable) {
        this.mImplicitGattCallbackModify = enable;
    }

    public void setSendWriteRequestResponse(boolean enable) {
        this.mSendWriteRequestResponse = enable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isConnected() {
        if (this.mGbDevice.isConnected()) {
            return true;
        }
        LOG.debug("isConnected(): current state = {}", this.mGbDevice.getState());
        return false;
    }

    public boolean connect() {
        this.mPauseTransaction = false;
        if (isConnected()) {
            LOG.warn("Ingoring connect() because already connected.");
            return false;
        }
        synchronized (this.mGattMonitor) {
            if (this.mBluetoothGatt != null) {
                LOG.info("connect() requested -- disconnecting previous connection: " + this.mGbDevice.getName());
                disconnect();
            }
        }
        LOG.info("Attempting to connect to {}", this.mGbDevice.getName());
        this.mBluetoothAdapter.cancelDiscovery();
        BluetoothDevice remoteDevice = this.mBluetoothAdapter.getRemoteDevice(this.mGbDevice.getAddress());
        if (!this.mSupportedServerServices.isEmpty()) {
            BluetoothManager bluetoothManager = (BluetoothManager) this.mContext.getSystemService("bluetooth");
            if (bluetoothManager == null) {
                LOG.error("Error getting bluetoothManager");
                return false;
            }
            this.mBluetoothGattServer = bluetoothManager.openGattServer(this.mContext, this.internalGattServerCallback);
            if (this.mBluetoothGattServer == null) {
                LOG.error("Error opening Gatt Server");
                return false;
            }
            for (BluetoothGattService service : this.mSupportedServerServices) {
                this.mBluetoothGattServer.addService(service);
            }
        }
        synchronized (this.mGattMonitor) {
            if (GBApplication.isRunningMarshmallowOrLater()) {
                this.mBluetoothGatt = remoteDevice.connectGatt(this.mContext, false, this.internalGattCallback, 2);
            } else {
                this.mBluetoothGatt = remoteDevice.connectGatt(this.mContext, false, this.internalGattCallback);
            }
        }
        boolean result = this.mBluetoothGatt != null;
        if (result) {
            setDeviceConnectionState(GBDevice.State.CONNECTING);
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDeviceConnectionState(final GBDevice.State newState) {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: id.icapps.savera.service.btle.BtLEQueue$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                BtLEQueue.this.m678xcc600aee(newState);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$setDeviceConnectionState$0$id-icapps-savera-service-btle-BtLEQueue, reason: not valid java name */
    public /* synthetic */ void m678xcc600aee(GBDevice.State newState) {
        LOG.debug("new device connection state: {}", newState);
        this.mGbDevice.setState(newState);
        this.mGbDevice.sendDeviceUpdateIntent(this.mContext, GBDevice.DeviceUpdateSubject.CONNECTION_STATE);
    }

    public void disconnect() {
        synchronized (this.mGattMonitor) {
            LOG.debug("disconnect()");
            BluetoothGatt gatt = this.mBluetoothGatt;
            if (gatt != null) {
                this.mBluetoothGatt = null;
                LOG.info("Disconnecting BtLEQueue from GATT device");
                gatt.disconnect();
                gatt.close();
                setDeviceConnectionState(GBDevice.State.NOT_CONNECTED);
            }
            this.mPauseTransaction = false;
            BluetoothGattServer gattServer = this.mBluetoothGattServer;
            if (gattServer != null) {
                this.mBluetoothGattServer = null;
                gattServer.clearServices();
                gattServer.close();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDisconnected(int status) {
        LOG.debug("handleDisconnected: {}", Integer.valueOf(status));
        this.internalGattCallback.reset();
        this.mTransactions.clear();
        this.mPauseTransaction = false;
        this.mAbortTransaction = true;
        this.mAbortServerTransaction = true;
        if (this.mWaitForActionResultLatch != null) {
            this.mWaitForActionResultLatch.countDown();
        }
        if (this.mWaitForServerActionResultLatch != null) {
            this.mWaitForServerActionResultLatch.countDown();
        }
        setDeviceConnectionState(GBDevice.State.NOT_CONNECTED);
        if (this.mBluetoothGatt != null && !maybeReconnect()) {
            disconnect();
        }
    }

    private boolean maybeReconnect() {
        if (!this.mAutoReconnect || this.mBluetoothGatt == null) {
            return false;
        }
        if (this.scanReconnect) {
            LOG.info("Waiting for BLE scan before attempting reconnection...");
            setDeviceConnectionState(GBDevice.State.WAITING_FOR_SCAN);
            return true;
        }
        LOG.info("Enabling automatic ble reconnect...");
        boolean result = this.mBluetoothGatt.connect();
        this.mPauseTransaction = false;
        if (result) {
            setDeviceConnectionState(GBDevice.State.WAITING_FOR_RECONNECT);
        }
        return result;
    }

    public void setPaused(boolean paused) {
        this.mPauseTransaction = paused;
    }

    public void dispose() {
        if (this.mDisposed) {
            return;
        }
        this.mDisposed = true;
        disconnect();
        this.dispatchThread.interrupt();
        this.dispatchThread = null;
    }

    public void add(Transaction transaction) {
        LOG.debug("about to add: {}", transaction);
        if (!transaction.isEmpty()) {
            this.mTransactions.add(transaction);
        }
    }

    public void abortCurrentTransaction() {
        this.mAbortTransaction = true;
        if (this.mWaitForActionResultLatch != null) {
            this.mWaitForActionResultLatch.countDown();
        }
    }

    public void add(ServerTransaction transaction) {
        LOG.debug("about to add: {}", transaction);
        if (!transaction.isEmpty()) {
            this.mTransactions.add(transaction);
        }
    }

    public void insert(Transaction transaction) {
        LOG.debug("about to insert: {}", transaction);
        if (!transaction.isEmpty()) {
            List<AbstractTransaction> tail = new ArrayList<>(this.mTransactions.size() + 2);
            tail.addAll(this.mTransactions);
            this.mTransactions.clear();
            this.mTransactions.add(transaction);
            this.mTransactions.addAll(tail);
        }
    }

    public void clear() {
        this.mTransactions.clear();
    }

    public List<BluetoothGattService> getSupportedGattServices() {
        if (this.mBluetoothGatt == null) {
            LOG.warn("BluetoothGatt is null => no services available.");
            return Collections.emptyList();
        }
        return this.mBluetoothGatt.getServices();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkCorrectGattInstance(BluetoothGatt gatt, String where) {
        if (gatt != this.mBluetoothGatt && this.mBluetoothGatt != null) {
            LOG.warn("Ignoring event from wrong BluetoothGatt instance: {}; {}", where, gatt);
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkCorrectBluetoothDevice(BluetoothDevice device) {
        if (!device.getAddress().equals(this.mGbDevice.getAddress())) {
            LOG.warn("Ignoring request from wrong Bluetooth device: {}", device.getAddress());
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes11.dex */
    public final class InternalGattCallback extends BluetoothGattCallback {
        private final GattCallback mExternalGattCallback;
        private GattCallback mTransactionGattCallback;

        public InternalGattCallback(GattCallback externalGattCallback) {
            this.mExternalGattCallback = externalGattCallback;
        }

        public void setTransactionGattCallback(GattCallback callback) {
            this.mTransactionGattCallback = callback;
        }

        private GattCallback getCallbackToUse() {
            if (this.mTransactionGattCallback != null) {
                return this.mTransactionGattCallback;
            }
            return this.mExternalGattCallback;
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            BtLEQueue.LOG.debug("connection state change, newState: {}{}", Integer.valueOf(newState), getStatusString(status));
            synchronized (BtLEQueue.this.mGattMonitor) {
                if (BtLEQueue.this.mBluetoothGatt == null) {
                    BtLEQueue.this.mBluetoothGatt = gatt;
                }
            }
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "connection state event")) {
                return;
            }
            if (status != 0) {
                BtLEQueue.LOG.warn("connection state event with error status {}", Integer.valueOf(status));
            }
            switch (newState) {
                case 0:
                    BtLEQueue.LOG.info("Disconnected from GATT server.");
                    BtLEQueue.this.handleDisconnected(status);
                    return;
                case 1:
                    BtLEQueue.LOG.info("Connecting to GATT server...");
                    BtLEQueue.this.setDeviceConnectionState(GBDevice.State.CONNECTING);
                    return;
                case 2:
                    BtLEQueue.LOG.info("Connected to GATT server.");
                    BtLEQueue.this.setDeviceConnectionState(GBDevice.State.CONNECTED);
                    List<BluetoothGattService> cachedServices = gatt.getServices();
                    if (cachedServices == null || cachedServices.isEmpty()) {
                        BtLEQueue.LOG.info("Attempting to start service discovery");
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: id.icapps.savera.service.btle.BtLEQueue.InternalGattCallback.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (BtLEQueue.this.mBluetoothGatt != null) {
                                    BtLEQueue.this.mBluetoothGatt.discoverServices();
                                }
                            }
                        });
                        return;
                    } else {
                        BtLEQueue.LOG.info("Using cached services, skipping discovery");
                        onServicesDiscovered(gatt, 0);
                        return;
                    }
                default:
                    return;
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "services discovered: " + getStatusString(status))) {
                return;
            }
            if (status != 0) {
                BtLEQueue.LOG.warn("onServicesDiscovered received: {}", Integer.valueOf(status));
                return;
            }
            if (getCallbackToUse() != null) {
                getCallbackToUse().onServicesDiscovered(gatt);
            }
            if (BtLEQueue.this.mConnectionLatch != null) {
                BtLEQueue.this.mConnectionLatch.countDown();
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            BtLEQueue.LOG.debug("characteristic write: {}{}", characteristic.getUuid(), getStatusString(status));
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "characteristic write")) {
                return;
            }
            if (getCallbackToUse() != null) {
                getCallbackToUse().onCharacteristicWrite(gatt, characteristic, status);
            }
            checkWaitingCharacteristic(characteristic, status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            super.onMtuChanged(gatt, mtu, status);
            BtLEQueue.LOG.debug("mtu changed to {}{}", Integer.valueOf(mtu), getStatusString(status));
            if (getCallbackToUse() != null) {
                getCallbackToUse().onMtuChanged(gatt, mtu, status);
            }
            if (BtLEQueue.this.mWaitForActionResultLatch != null) {
                BtLEQueue.this.mWaitForActionResultLatch.countDown();
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            BtLEQueue.LOG.debug("characteristic read: {}{}{}", characteristic.getUuid(), getStatusString(status), status == 0 ? ": " + Logging.formatBytes(characteristic.getValue()) : "");
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "characteristic read")) {
                return;
            }
            if (getCallbackToUse() != null) {
                try {
                    getCallbackToUse().onCharacteristicRead(gatt, characteristic, status);
                } catch (Throwable ex) {
                    BtLEQueue.LOG.error("onCharacteristicRead: {}", ex.getMessage(), ex);
                }
            }
            checkWaitingCharacteristic(characteristic, status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            BtLEQueue.LOG.debug("descriptor read: {}{}", descriptor.getUuid(), getStatusString(status));
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "descriptor read")) {
                return;
            }
            if (getCallbackToUse() != null) {
                try {
                    getCallbackToUse().onDescriptorRead(gatt, descriptor, status);
                } catch (Throwable ex) {
                    BtLEQueue.LOG.error("onDescriptorRead failed", ex);
                }
            }
            checkWaitingCharacteristic(descriptor.getCharacteristic(), status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            BtLEQueue.LOG.debug("descriptor write: {}{}", descriptor.getUuid(), getStatusString(status));
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "descriptor write")) {
                return;
            }
            if (getCallbackToUse() != null) {
                try {
                    getCallbackToUse().onDescriptorWrite(gatt, descriptor, status);
                } catch (Throwable ex) {
                    BtLEQueue.LOG.error("onDescriptorWrite failed", ex);
                }
            }
            checkWaitingCharacteristic(descriptor.getCharacteristic(), status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            if (BtLEQueue.LOG.isDebugEnabled()) {
                String content = Logging.formatBytes(characteristic.getValue());
                BtLEQueue.LOG.debug("characteristic changed: {} value: {}", characteristic.getUuid(), content);
            }
            if (!BtLEQueue.this.checkCorrectGattInstance(gatt, "characteristic changed")) {
                return;
            }
            if (getCallbackToUse() == null) {
                BtLEQueue.LOG.info("No gatt callback registered, ignoring characteristic change");
                return;
            }
            try {
                getCallbackToUse().onCharacteristicChanged(gatt, characteristic);
            } catch (Throwable ex) {
                BtLEQueue.LOG.error("onCharacteristicChanged failed", ex);
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onReadRemoteRssi(BluetoothGatt gatt, int rssi, int status) {
            BtLEQueue.LOG.debug("remote rssi: {}{}", Integer.valueOf(rssi), getStatusString(status));
            if (BtLEQueue.this.checkCorrectGattInstance(gatt, "remote rssi") && getCallbackToUse() != null) {
                try {
                    getCallbackToUse().onReadRemoteRssi(gatt, rssi, status);
                } catch (Throwable ex) {
                    BtLEQueue.LOG.error("onReadRemoteRssi failed", ex);
                }
            }
        }

        private void checkWaitingCharacteristic(BluetoothGattCharacteristic characteristic, int status) {
            if (status != 0) {
                if (characteristic != null) {
                    BtLEQueue.LOG.debug("failed btle action, aborting transaction: {}{}", characteristic.getUuid(), getStatusString(status));
                }
                BtLEQueue.this.mAbortTransaction = true;
            }
            if (characteristic == null || BtLEQueue.this.mWaitCharacteristic == null || !characteristic.getUuid().equals(BtLEQueue.this.mWaitCharacteristic.getUuid())) {
                if (BtLEQueue.this.mWaitCharacteristic != null) {
                    BtLEQueue.LOG.error("checkWaitingCharacteristic: mismatched characteristic received: {}", (characteristic == null || characteristic.getUuid() == null) ? "(null)" : characteristic.getUuid().toString());
                }
            } else if (BtLEQueue.this.mWaitForActionResultLatch != null) {
                BtLEQueue.this.mWaitForActionResultLatch.countDown();
            }
        }

        private String getStatusString(int status) {
            return status == 0 ? " (success)" : " (failed: " + status + ")";
        }

        public void reset() {
            if (BtLEQueue.LOG.isDebugEnabled()) {
                BtLEQueue.LOG.debug("internal gatt callback set to null");
            }
            this.mTransactionGattCallback = null;
        }
    }

    /* loaded from: classes11.dex */
    private final class InternalGattServerCallback extends BluetoothGattServerCallback {
        private final GattServerCallback mExternalGattServerCallback;
        private GattServerCallback mTransactionGattCallback;

        public InternalGattServerCallback(GattServerCallback externalGattServerCallback) {
            this.mExternalGattServerCallback = externalGattServerCallback;
        }

        public void setTransactionGattCallback(GattServerCallback callback) {
            this.mTransactionGattCallback = callback;
        }

        private GattServerCallback getCallbackToUse() {
            if (this.mTransactionGattCallback != null) {
                return this.mTransactionGattCallback;
            }
            return this.mExternalGattServerCallback;
        }

        @Override // android.bluetooth.BluetoothGattServerCallback
        public void onConnectionStateChange(BluetoothDevice device, int status, int newState) {
            BtLEQueue.LOG.debug("gatt server connection state change, newState: {}{}", Integer.valueOf(newState), getStatusString(status));
            if (BtLEQueue.this.checkCorrectBluetoothDevice(device) && status != 0) {
                BtLEQueue.LOG.warn("gatt server connection state event with error status {}", Integer.valueOf(status));
            }
        }

        private String getStatusString(int status) {
            return status == 0 ? " (success)" : " (failed: " + status + ")";
        }

        @Override // android.bluetooth.BluetoothGattServerCallback
        public void onCharacteristicReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattCharacteristic characteristic) {
            if (BtLEQueue.this.checkCorrectBluetoothDevice(device)) {
                BtLEQueue.LOG.debug("characteristic read request: {} characteristic: {}", device.getAddress(), characteristic.getUuid());
                if (getCallbackToUse() != null) {
                    getCallbackToUse().onCharacteristicReadRequest(device, requestId, offset, characteristic);
                }
            }
        }

        @Override // android.bluetooth.BluetoothGattServerCallback
        public void onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
            if (BtLEQueue.this.checkCorrectBluetoothDevice(device)) {
                BtLEQueue.LOG.debug("characteristic write request: {} characteristic: {}", device.getAddress(), characteristic.getUuid());
                boolean success = false;
                if (getCallbackToUse() != null) {
                    success = getCallbackToUse().onCharacteristicWriteRequest(device, requestId, characteristic, preparedWrite, responseNeeded, offset, value);
                }
                if (responseNeeded && BtLEQueue.this.mSendWriteRequestResponse) {
                    BtLEQueue.this.mBluetoothGattServer.sendResponse(device, requestId, success ? 0 : 257, 0, new byte[0]);
                }
            }
        }

        @Override // android.bluetooth.BluetoothGattServerCallback
        public void onDescriptorReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattDescriptor descriptor) {
            if (BtLEQueue.this.checkCorrectBluetoothDevice(device)) {
                BtLEQueue.LOG.debug("onDescriptorReadRequest: {}", device.getAddress());
                if (getCallbackToUse() != null) {
                    getCallbackToUse().onDescriptorReadRequest(device, requestId, offset, descriptor);
                }
            }
        }

        @Override // android.bluetooth.BluetoothGattServerCallback
        public void onDescriptorWriteRequest(BluetoothDevice device, int requestId, BluetoothGattDescriptor descriptor, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
            if (BtLEQueue.this.checkCorrectBluetoothDevice(device)) {
                BtLEQueue.LOG.debug("onDescriptorWriteRequest: {}", device.getAddress());
                boolean success = false;
                if (getCallbackToUse() != null) {
                    success = getCallbackToUse().onDescriptorWriteRequest(device, requestId, descriptor, preparedWrite, responseNeeded, offset, value);
                }
                if (responseNeeded && BtLEQueue.this.mSendWriteRequestResponse) {
                    BtLEQueue.this.mBluetoothGattServer.sendResponse(device, requestId, success ? 0 : 257, 0, new byte[0]);
                }
            }
        }
    }
}
