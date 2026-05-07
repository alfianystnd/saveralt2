package id.icapps.savera.service.btbr;

import id.icapps.savera.Logging;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.AbstractDeviceSupport;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;

/* loaded from: classes8.dex */
public abstract class AbstractBTBRDeviceSupport extends AbstractDeviceSupport implements SocketCallback {
    private final Logger logger;
    private BtBRQueue mQueue;
    private UUID mSupportedService = null;
    private int mBufferSize = 1024;

    public AbstractBTBRDeviceSupport(Logger logger) {
        this.logger = logger;
        if (logger == null) {
            throw new IllegalArgumentException("logger must not be null");
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        if (this.mQueue == null) {
            this.mQueue = new BtBRQueue(getBluetoothAdapter(), getDevice(), getContext(), this, getSupportedService(), getBufferSize());
        }
        return this.mQueue.connect();
    }

    public void disconnect() {
        if (this.mQueue != null) {
            this.mQueue.disconnect();
        }
    }

    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        return builder;
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
        if (this.mQueue != null) {
            this.mQueue.dispose();
            this.mQueue = null;
        }
    }

    public TransactionBuilder createTransactionBuilder(String taskName) {
        return new TransactionBuilder(taskName);
    }

    public void performConnected(Transaction transaction) throws IOException {
        if (!isConnected() && !connect()) {
            throw new IOException("2: Unable to connect to device: " + getDevice());
        }
        getQueue().add(transaction);
    }

    public BtBRQueue getQueue() {
        return this.mQueue;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addSupportedService(UUID aSupportedService) {
        this.mSupportedService = aSupportedService;
    }

    protected UUID getSupportedService() {
        return this.mSupportedService;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setBufferSize(int bufferSize) {
        this.mBufferSize = bufferSize;
    }

    protected int getBufferSize() {
        return this.mBufferSize;
    }

    public void logMessageContent(byte[] value) {
        this.logger.info("RECEIVED DATA WITH LENGTH: {}", value != null ? Integer.valueOf(value.length) : "(null)");
        Logging.logBytes(this.logger, value);
    }

    @Override // id.icapps.savera.service.btbr.SocketCallback
    public void onConnectionEstablished() {
        try {
            initializeDevice(createTransactionBuilder("Initializing device")).queue(getQueue());
        } catch (Exception ex) {
            GBDevice device = getDevice();
            if (device != null) {
                this.logger.error("Exception raised while initializing device {} (address {}), disconnecting", device.getName(), device.getAddress(), ex);
                device.setState(GBDevice.State.WAITING_FOR_RECONNECT);
                device.sendDeviceUpdateIntent(getContext());
                return;
            }
            this.logger.error("Exception raised while initializing unknown device", (Throwable) ex);
        }
    }
}
